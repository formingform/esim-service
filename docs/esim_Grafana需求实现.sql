CREATE or REPLACE VIEW view_number100
as
select 0 AS n union
select 1 union
select 2 union
select 3 union
select 4 union
select 5 union
select 6 union
select 7 union
select 8 union
select 9 union
select 10 union
select 11 union
select 12 union
select 13 union
select 14 union
select 15 union
select 16 union
select 17 union
select 18 union
select 19 union
select 20 union
select 21 union
select 22 union
select 23 union
select 24 union
select 25 union
select 26 union
select 27 union
select 28 union
select 29 union
select 30 union
select 31 union
select 32 union
select 33 union
select 34 union
select 35 union
select 36 union
select 37 union
select 38 union
select 39 union
select 40 union
select 41 union
select 42 union
select 43 union
select 44 union
select 45 union
select 46 union
select 47 union
select 48 union
select 49 union
select 50 union
select 51 union
select 52 union
select 53 union
select 54 union
select 55 union
select 56 union
select 57 union
select 58 union
select 59 union
select 60 union
select 61 union
select 62 union
select 63 union
select 64 union
select 65 union
select 66 union
select 67 union
select 68 union
select 69 union
select 70 union
select 71 union
select 72 union
select 73 union
select 74 union
select 75 union
select 76 union
select 77 union
select 78 union
select 79 union
select 80 union
select 81 union
select 82 union
select 83 union
select 84 union
select 85 union
select 86 union
select 87 union
select 88 union
select 89 union
select 90 union
select 91 union
select 92 union
select 93 union
select 94 union
select 95 union
select 96 union
select 97 union
select 98 union
select 99 union
select 100;


-- 供应商产品/变体，发生变化告警
-- 此SQL将会返回变体最近修改的时间戳（秒），如果此时间戳发生变化，说明供应商最近推送了产品/变体数据（新增/修改）
select unix_timestamp(max(update_time)) as latest_update_timestamp
from origin_variant;


-- 6.1 概览：
-- 库存产品,变体总数
select p.product_count, v.varian_count
from (
select count(1) as product_count from origin_product
) p,
(
select count(1) as varian_count from origin_variant
) v;

-- 库存product Daily/Total类型总数占比
select opp.value as plan_type, count(op.product_code) as product_count
from origin_product op 
join origin_product_parameter opp on op.product_code = opp.product_code
where opp.code='plan_type' and (opp.value = 'Daily' || opp.value = 'Total')
group by opp.value;


-- 库存product Daily/Total类型总数占比
select opp.value as plan_type, count(op.product_code) as product_count
from origin_product op 
join origin_product_parameter opp on op.product_code = opp.product_code
where opp.code='plan_type' and (opp.value = 'Daily' || opp.value = 'Total')
group by opp.value;

-- 库存variant Daily/Total类型总数占比
-- select opp.value as plan_type, count(ov.product_code) as product_count
-- from origin_variant ov 
-- join origin_product_parameter opp on ov.product_code = opp.product_code
-- where opp.code='plan_type' and (opp.value = 'Daily' || opp.value = 'Total')
-- group by opp.value


-- 库存product 上架 vs 下架占比
select op.off_shelve, count(op.product_code) as product_count
from origin_product op 
group by op.off_shelve;


-- 6.1 库存表：产品Code| 产品名称 | 变体名称|变体Code|数据大小 | 天数 | 类型 | 支持国家 | 描述 |  库存状态

select pp.product_code, pp.product_name, vv.variant_name, vv.variant_code, pp.data_size, vv.days, pp.plan_type, pp.country, pp.website_description, vv.off_shelve
from (
  SELECT p.id as product_id, p.name as product_name, p.product_code, p.product_type, p.website_description, pa.days, pm1.country, pm2.data_size, pm3.plan_type 
  FROM `origin_product` p

  join (
    select p.product_code,  pa.values as days
    from origin_product p, origin_product_attribute pa
    where pa.product_code = p.product_code and pa.code='billing_period'
  ) pa on p.product_code = pa.product_code

  join(
    select p.product_code, pm.value as country
    from origin_product p, origin_product_parameter pm
    where pm.product_code = p.product_code and pm.code='country'
  ) pm1 on p.product_code = pm1.product_code

  join(
    select p.product_code, pm.value as data_size
    from origin_product p, origin_product_parameter pm
    where pm.product_code = p.product_code and pm.code='data_size'
  ) pm2 on p.product_code = pm2.product_code
  join(
    select p.product_code, pm.value as plan_type
    from origin_product p, origin_product_parameter pm
    where pm.product_code = p.product_code and pm.code='plan_type'
  ) pm3 on p.product_code = pm3.product_code
) pp
join (
  select p.id as product_id, v.product_code, v.id as variant_id, v.variant_name,v.variant_code,v.supply_price,v.currency, va.days, v.off_shelve
  from origin_variant v 
  join (
    SELECT va.variant_code, cast(va.value as SIGNED) as days
    from origin_variant_attribute va 
    join origin_variant v on va.variant_code = v.variant_code and va.code ='billing_period'
  ) va on v.variant_code = va.variant_code 
  join origin_product p on p.product_code = v.product_code
) vv on pp.product_id = vv.product_id

order by pp.plan_type, pp.product_id, vv.days;



-- 6.1 产品表：产品ID | 产品名称 | 数据大小 | 天数 | 类型 | 支持国家 | 描述 | 变体ID | 库存状态（渠道上下架）

select ep.product_code, ep.product_name,  ep.data_size, ep.days, ep.plan_type, c.support_countries, c.website_description, ep.origin_variant_code, ep.off_shelve
from esim_product ep 
join (
  select op.product_code, opp.value as support_countries, op.website_description
  from origin_product op 
  join origin_product_parameter opp on op.product_code = opp.product_code
  where opp.code= 'country'
) c on ep.origin_product_code = c.product_code;



-- 6.2 订单 
-- 订单概览表：总订单数、成功 vs 失败订单比例（饼图），每日订单量趋势（折线图），产品维度销量排行（Top10 产品）

select t1.total, t2.success_total, t3.fail_total
from (
  select count(1) as total
  from orders
) t1,
(
  select count(1) as success_total
  from orders
  where status = 'COMPLETED'
) t2,
(
  select count(1) as fail_total
  from orders
  where status IN ('CANCELED', 'COMPLETE_FAIL', 'CANCEL_FAIL', 'PREPAY_FAIL', 'RECHARGE_FAIL')
) t3;
 
-- 6.2 订单 
-- 每日订单量趋势（折线图）
-- 说明，其中的7表示最近7填
SELECT date_format(t_day.order_day,'%Y-%m-%d') as order_day, ifnull(t_order.order_count,0) as order_count 
FROM (
  SELECT DATE_ADD(CURRENT_DATE, INTERVAL n - 7 + 1 DAY) as order_day
  FROM (SELECT n from view_number100 limit 0, 7) t_num
) t_day
left join(
  select DATE_FORMAT( create_time, '%Y-%m-%d') as order_day, count(1) as order_count
  from orders
  group by DATE_FORMAT(create_time, '%Y-%m-%d')
) t_order on t_day.order_day = t_order.order_day
order by t_day.order_day;

-- 6.2 订单 
-- 产品维度销量排行（Top10 产品）
select ep.product_name, ep.product_code, ov.variant_name, ov.variant_code, t.order_count
from (
  select product_code, count(1) as order_count
  from orders
  group by product_code
  order by order_count desc
  limit 0, 10
) t 
join esim_product ep on t.product_code = ep.product_code
join origin_variant ov on ep.origin_variant_code = ov.variant_code;


-- 6.2 订单
-- 订单表：订单日期 | 订单ID |  | 客户ID | 产品ID |产品名称 | 订单状态 | 售卖价格（商户价格） | 支付价格（实际付款）| 成本价格（渠道价格）|变体Code|
-- 说明：支付价格（实际付款），没有这个东西
select date_format(o.create_time,'%Y-%m-%d') as order_day, o.order_ref, o.merchant_id, o.product_code, p.product_name, o.`status`, o.retail_price, o.supply_price, p.origin_variant_code as variant_code
from orders o 
join esim_product p on o.product_code = p.product_code
order by order_day;


-- 6.3 客户视图（暂时只有topwallet，没有预充显示0）
-- 客户表：客户ID | 客户名 | 地址 | 余额 | 授权产品数（上架的）
-- 余额需要根据商户的预存款地址，上链查询
select m.merchant_id, m.merchant_name, m.email, m.phone, t.product_count
from merchant m
join (
  select mp.merchant_id, count(1) as product_count
  from merchant_product mp
  join esim_product ep on mp.product_code = ep.product_code and ep.off_shelve = false and mp.off_shelve = false
  group by mp.merchant_id
) t on m.merchant_id = t.merchant_id;


-- 客户上架表：客户ID | 产品ID | 产品名称 | 售卖价格|成本价格
select mp.merchant_id, mp.product_code, ep.product_name, mp.retail_price, ep.supply_price
from merchant_product mp
join esim_product ep on mp.product_code = ep.product_code and ep.off_shelve = false and mp.off_shelve = false
order by mp.merchant_id, mp.product_code;


-- 6.4 资金视图（有钱包地址的把地址写入备注）**
-- 收入钱包余额（USDT）、合约余额（USDT）: 上链查询

-- 总收入（所有成功订单售卖价格统计）、总净利润（总收入-所有成功订单成本价格统计）
select sum(retail_price) as in_total, sum(supply_price) as out_total, (sum(retail_price) - sum(supply_price)) as profit_total
from orders
where status = 'COMPLETED';


-- 6.4 每日收入、每日利润
select date_format(create_time,'%Y-%m-%d') order_day, sum(retail_price) as in_total, sum(supply_price) as out_total, (sum(retail_price) - sum(supply_price)) as profit_total
from orders
where status = 'COMPLETED'
group by date_format(create_time,'%Y-%m-%d') 
order by order_day;
