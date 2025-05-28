
USE `esim_topup`;

ALTER TABLE `esim_topup`.`product`
    MODIFY COLUMN `website_description` varchar(1024) NOT NULL COMMENT '产品详情' AFTER `description_sale`;


ALTER TABLE `esim_topup`.`app_config`
    ADD COLUMN `kms_key_id` varchar(64) NULL COMMENT 'prepaid_address在KMS的key_id' AFTER `prepaid_address`;

ALTER TABLE `esim_topup`.`esim_order`
    ADD COLUMN `beneficial_account` varchar(64) NULL COMMENT '最终受益人账户' AFTER `from_account`;