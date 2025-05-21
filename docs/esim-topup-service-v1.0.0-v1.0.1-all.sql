
USE `esim_topup`;

ALTER TABLE `esim_topup`.`product`
    MODIFY COLUMN `website_description` varchar(1024) NOT NULL COMMENT '产品详情' AFTER `description_sale`;