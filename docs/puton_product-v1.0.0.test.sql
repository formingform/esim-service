# 指定数据库
USE `esim_topup`;


-- 上架商品临时表
DROP TABLE IF EXISTS `temp`;
CREATE TABLE `temp`
(
    `origin_variant_code` varchar(40) NOT NULL COMMENT '原始variant_code，example: 93c398f7-735d-4b37-8c54-9278292c29a3',
    `retail_price` decimal(20, 4) NOT NULL DEFAULT 0.00 COMMENT '应用端零售价格, example: 9.9，必须>=supply_price',
    PRIMARY KEY (`origin_variant_code`)
) COMMENT '上架商品临时表';

-- 初始化商品临售价格(测试环境），商品价格=供应商价格+10%
insert into temp (origin_variant_code, retail_price)
select ep.origin_variant_code, round(ep.supply_price * 1.1, 2) as retail_price
from esim_product ep
where ep.off_shelve = 0;

# merchant_id：预先生成的商户id
-- 上架商户的商品
TRUNCATE TABLE merchant_product;

insert into merchant_product (merchant_id, product_code, product_type, retail_price, off_shelve)
select 'eip3009_kHxy1m', em.product_code, 'esim', t.retail_price, false
from esim_product em
join temp t on em.origin_variant_code = t.origin_variant_code;



--  删除临时库
DROP TABLE IF EXISTS `temp`;