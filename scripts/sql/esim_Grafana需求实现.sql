-- 供应商产品/变体，发生变化告警
-- 此SQL将会返回变体最近修改的时间戳（秒），如果此时间戳发生变化，说明供应商最近推送了产品/变体数据（新增/修改）
select unix_timestamp(max(update_time)) as latest_update_timestamp
from origin_variant;


-- 6.1 概览：
-- 产品总数, 供应商变体总数
select p.product_count, v.varian_count
from (
select count(1) as product_count from esim_product
) p,
(
select count(1) as varian_count from origin_variant
) v

-- 产品 Daily/Total类型总数占比
select ep.plan_type, count(ep.product_code) as product_count
from esim_product ep 
where ep.plan_type = 'Daily' or ep.plan_type = 'Total'
group by ep.plan_type

-- 产品 上架 vs 下架占比
select ep.off_shelve, count(ep.product_code) as product_count
from esim_product ep 
group by ep.off_shelve;


-- 6.1 库存表：产品Code| 产品名称 | 变体名称|变体Code|数据大小 | 天数 | 类型 | 支持国家 | 描述 |  库存状态

select pp.product_code, pp.product_name, vv.variant_name, vv.variant_code, vv.supply_price, pp.data_size, vv.days, pp.plan_type, pp.country, pp.website_description, vv.off_shelve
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

select ep.product_code, ep.product_name, ep.supply_price, ep.data_size, ep.days, ep.plan_type, c.support_countries, c.website_description, ep.origin_variant_code, ep.off_shelve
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
-- 说明，其中的INTERVAL 7 DAY，表示统计最近7天的数据
-- 每日订单量趋势（折线图）,Grafana只需要有数据的就可以，无需构造每天记录
select DATE_FORMAT(DATE_ADD(create_time, INTERVAL 8 HOUR), '%Y-%m-%d') as order_day, count(1) as order_count
from orders
WHERE DATE_FORMAT(create_time, '%Y-%m-%d') > DATE_SUB(CURRENT_DATE, INTERVAL 7 DAY)
group by order_day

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
-- 订单表：订单日期 | 订单ID |  | 客户ID | 产品ID |产品名称 | 订单状态 | 售卖价格（商户价格） | 支付价格（实际付款）| 成本价格（渠道价格）|变体Code|是否有二维码
-- 说明：支付价格（实际付款），没有这个东西
select date_format(o.create_time,'%Y-%m-%d') as order_day, o.order_ref, o.merchant_id, o.product_code, p.product_name, o.`status`, o.retail_price, o.supply_price, p.origin_variant_code as variant_code, ifnull(qr.has_qrcode, false)
from orders o
join esim_product p on o.product_code = p.product_code
left join (
    select order_id, qrcode_content is not null AND TRIM(qrcode_content) <> '' as has_qrcode
    from order_qrcode
) qr on o.id = qr.order_id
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

-- 6.5 告警
-- 订单累计支付 每达1000就需要告警？

-- 重复下单不成功次数，或者时间超过多少
-- 查询订单状态是: 提交失败，并且订单创建时间是15分钟前，或者提交重试超过20次
select count(1)
from orders
where status ='SUBMIT_FAIL' and (create_time < DATE_ADD(NOW(), INTERVAL -15 MINUTE) or submit_supplier_times > 20 );

-- 重复查询订单状态次数，或者时间超过多少
-- 查询订单状态是：提交成功，并且订单创建时间是30分钟前，或者查询订单状态重试超过20次
select count(1)
from orders
where status ='SUBMIT_SUCCESS' and (create_time < DATE_ADD(NOW(), INTERVAL -30 MINUTE) or query_supplier_times > 20 );

-- 订单成功，但是没有qrcode
-- 如果 no_qrcode_count  > 0, 则告警
SELECT count(1) as no_qrcode_count
FROM orders o
WHERE o.status = 'COMPLETED'
AND NOT EXISTS ( SELECT 1 FROM order_qrcode oq WHERE o.id = oq.order_id);

-- 单点故障需要告警 （进程宕机告警，自动重启脚本）