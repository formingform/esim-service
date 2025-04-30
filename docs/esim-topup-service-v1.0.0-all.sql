DROP
    DATABASE IF EXISTS `esim_topup`;

-- 全量SQL脚本
CREATE
    DATABASE IF NOT EXISTS `esim_topup` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE
    `esim_topup`;


-- 区域表，这个要先用SQL初始化数据
DROP TABLE IF EXISTS `area`;
CREATE TABLE `area`
(
    `id`      int          NOT NULL AUTO_INCREMENT COMMENT 'id',
    `name`    varchar(128) NOT NULL COMMENT '区域名称,欧洲、亚洲、拉美、中东、北美等',
    `cn_name` varchar(128) NOT NULL COMMENT '国家名称中文',
    PRIMARY KEY (`id`),
    UNIQUE KEY (`name`)
) COMMENT '区域表';


-- 国家表，这个要先用SQL初始化数据
DROP TABLE IF EXISTS `country`;
CREATE TABLE `country`
(
    `id`      int          NOT NULL AUTO_INCREMENT COMMENT 'id',
    `area_id` varchar(128) NOT NULL COMMENT '所在区域id',
    `iso`     varchar(3)   NOT NULL COMMENT '国家的标准缩写',
    `name`    varchar(128) NOT NULL COMMENT '国家名称',
    `cn_name` varchar(128) NOT NULL COMMENT '国家名称中文',
    PRIMARY KEY (`id`),
    UNIQUE KEY (`name`)
) COMMENT '国家表';


-- 产品
DROP TABLE IF EXISTS `product`;
CREATE TABLE `product`
(
    `id`                     int          NOT NULL AUTO_INCREMENT COMMENT 'id',
    `name`                   varchar(128) NOT NULL COMMENT '产品名称',
    `product_code`           varchar(128) NOT NULL COMMENT 'example: 93c398f7-735d-4b37-8c54-9278292c29a3',
    `product_type`           varchar(128) NOT NULL COMMENT '产品类别, OTA卡 ota-card, eSim卡 esim-card, OTA套餐 data, eSim套餐 esim, 延长卡的有效期 effective_date',
    `description_sale`       varchar(256) NOT NULL COMMENT '销售说明',
    `website_description`    varchar(256) NOT NULL COMMENT '产品详情',
    `photos_link`            varchar(256) NOT NULL COMMENT '产品图片下载链接, 会下载一个压缩包',
    `off_shelve`             boolean      NOT NULL default false COMMENT '产品下架, 为true时表示供应商不再售卖此产品',
    `required_uid`           boolean      NOT NULL default false COMMENT '是否需要UID, 表示套餐产品是否需要卡才能用',
    `accessory_data_product` varchar(256) NOT NULL COMMENT '卡可以充值的套餐，JSON列表',
    `create_time`            timestamp    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`            timestamp    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY (`product_code`)
) COMMENT '产品';

-- 卡可以充值的套餐
DROP TABLE IF EXISTS `accessory_data_product`;
CREATE TABLE `accessory_data_product`
(
    `product_code`                varchar(128) NOT NULL COMMENT 'example: 93c398f7-735d-4b37-8c54-9278292c29a3',
    `accessory_data_product_code` varchar(128) NOT NULL COMMENT '卡可以充值的套餐. 注意这些是product_code, 先用这个产品编号通过获取产品信息接口获取变体编号, 创建采购订单时再用变体编号下单',
    PRIMARY KEY (`product_code`, `accessory_data_product_code`)
) COMMENT '卡可以充值的套餐';


-- 产品属性
DROP TABLE IF EXISTS `product_attribute`;
CREATE TABLE `product_attribute`
(
    `product_code` varchar(128) NOT NULL COMMENT '产品编号，example: 93c398f7-735d-4b37-8c54-9278292c29a3',
    `code`         varchar(128) NOT NULL COMMENT '属性编号，example: billing_period',
    `name`         varchar(256) NULL COMMENT '属性名称，example: 计费周期',
    `values`       varchar(256) NULL COMMENT '属性值，example: [1,2,3]',
    PRIMARY KEY (`product_code`, `code`)
) COMMENT '产品属性';


-- 产品参数
-- 产品参数. 套餐产品有套餐大小, 套餐类型, 适用国家, 国家代码, MCC 5个参数.
-- 套餐类型为Total时表示时间段内总共可用多少流量, 为Daily时表示每天可用多少流量. 比如适用国家为中国,日本, 国家代码为CN;JP, 表示中国的代码是CN, 日本的代码是JP. MCC的值为 456,789;689, 表示中国的MCC是456,789. 日本的MCC是689
-- 注意：第三方返回的code=‘country_code'时，把value中的;分割符号替换成,，方便使用FIND_IN_SET函数查询。
DROP TABLE IF EXISTS `product_parameter`;
CREATE TABLE `product_parameter`
(
    `product_code` varchar(128) NOT NULL COMMENT '产品编号，example: 93c398f7-735d-4b37-8c54-9278292c29a3',
    `code`         varchar(128) NOT NULL COMMENT '属性编号，example: billing_period',
    `name`         varchar(256) NULL COMMENT '属性名称，example: 计费周期',
    `value`        varchar(128) NULL COMMENT '属性值，example: 30',
    PRIMARY KEY (`product_code`, `code`)
) COMMENT '产品参数';

-- 售卖产品变体
DROP TABLE IF EXISTS `variant`;
CREATE TABLE `variant`
(
    `id`           int            NOT NULL AUTO_INCREMENT COMMENT 'id',
    `product_code` varchar(128)   NOT NULL COMMENT '变体所属产品编号',
    `variant_name` varchar(256)   NULL COMMENT '产品变体名称，example: Americas 10 countries-3G/4G-3GB, 128kbps+eSIM Carrier of 90 days',
    `variant_code` varchar(128)   NOT NULL COMMENT '产品变体编号，example: 93c398f7-735d-4b37-8c54-9278292c29a3',
    `supply_price` decimal(20, 4) NOT NULL DEFAULT 0.00 COMMENT '供应商价格, example: 9.9',
    `currency`     varchar(10)    NOT NULL COMMENT '币别，目前支持USD 同一个产品下的变体，币种要一致。',
    `create_time`  timestamp      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`  timestamp      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY (`variant_code`),
    INDEX (`product_code`)
) COMMENT '售卖产品变体';


-- 售卖产品变体属性
DROP TABLE IF EXISTS `variant_attribute`;
CREATE TABLE `variant_attribute`
(
    `variant_code` varchar(128) NOT NULL COMMENT '产品变体编号，example: 93c398f7-735d-4b37-8c54-9278292c29a3',
    `code`         varchar(128) NOT NULL COMMENT '属性编号，example: billing_period',
    `name`         varchar(256) NOT NULL COMMENT '属性名称，example: 计费周期',
    `value`        varchar(128) NOT NULL COMMENT '属性值，example: 30',
    PRIMARY KEY (`variant_code`, `code`)
) COMMENT '售卖产品变体属性';


-- 网络信息表（包含当前的同步的块高）
DROP TABLE IF EXISTS `network`;
CREATE TABLE `network`
(
    `id`                 int          NOT NULL AUTO_INCREMENT COMMENT 'id',
    `name`               varchar(64)  NOT NULL COMMENT '区块链网络名称',
    `http_rpc`           varchar(128) NOT NULL COMMENT 'rcp地址',
    `chain_id`           bigint       NOT NULL COMMENT '链id',
    `symbol`             varchar(64)  NOT NULL COMMENT '货币符号',
    `scan_url`           varchar(128) NOT NULL COMMENT '区块浏览器',
    `compatibility_eth`  int(1)       NOT NULL default 1 COMMENT '0-不兼容，1-兼容',
    `sync_block_number`  bigint       NOT NULL COMMENT '当前已同步的块高',
    `chain_block_number` bigint       NOT NULL COMMENT '当前链上的块高',
    `topup_contract`     varchar(42) COMMENT '充值合约地址',
    `usdt_contract`      varchar(42) COMMENT 'USDT合约地址',
    `create_time`        timestamp    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`        timestamp    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`)
) COMMENT '网络信息表';


-- 接入应用配置
DROP TABLE IF EXISTS `app_config`;
CREATE TABLE `app_config`
(
    `api_key`         varchar(256) NOT NULL COMMENT 'MD5-hmacsha256密钥公钥HEX',
    `app_name`        varchar(256) NOT NULL COMMENT '调用应用名称，如KuCoin交易所应用, TopWallet手机钱包应用',
    `api_secret`      varchar(256) NOT NULL COMMENT 'MD5-hmacsha256密钥私钥HEX',
    `prepaid_address` varchar(42)  NOT NULL COMMENT '渠道预付费账户',
    `call_back_url`   varchar(512) COMMENT '结果回调通知地址，如果没有配置，则不用回调',
    PRIMARY KEY (`api_key`),
    UNIQUE KEY (`app_name`)
) COMMENT '接入应用配置';


-- 业务合作渠道商
DROP TABLE IF EXISTS `partner`;
CREATE TABLE `partner`
(
    `id`                     int          NOT NULL COMMENT 'ID' AUTO_INCREMENT,
    `name`                   varchar(256) NOT NULL COMMENT '合作渠道商名称',
    `access_id`              varchar(256) NOT NULL COMMENT '访问ID',
    `access_key`             varchar(256) NOT NULL COMMENT '访问密钥',
    `access_base_url`        varchar(256) NOT NULL COMMENT '访问的base_url',
    `usdt_recipient_address` varchar(42)  NOT NULL COMMENT 'USDT收款地址',
    `usdc_recipient_address` varchar(42)  NOT NULL COMMENT 'USDC收款地址',
    `call_back_url`          varchar(512) COMMENT '结果回调通知地址，如果没有配置，则不用回调',
    PRIMARY KEY (`id`),
    UNIQUE KEY (`name`)
) COMMENT '业务合作渠道商';

-- 业务合作渠道商api
DROP TABLE IF EXISTS `partner_api`;
CREATE TABLE `partner_api`
(
    `id`         int          NOT NULL COMMENT 'ID' AUTO_INCREMENT,
    `partner_id` int          NOT NULL COMMENT '合作渠道商ID',
    `api_name`   varchar(256) NOT NULL COMMENT 'api名称',
    `api_url`    varchar(256) NOT NULL COMMENT 'api URL',
    PRIMARY KEY (`id`)
) COMMENT '业务合作渠道商api';


-- 充值订单
DROP TABLE IF EXISTS `esim_order`;
CREATE TABLE `esim_order`
(
    `id`                int            NOT NULL COMMENT 'ID' AUTO_INCREMENT,
    `api_key`           varchar(64)    NOT NULL COMMENT '接入用户API_KEY',
    `nonce`             varchar(64)    NOT NULL COMMENT '客户端发起请求的唯一值，防止重放。可以是时间戳,随机数，订单号',
    `from_account`      varchar(42) COMMENT '发起充值的账户地址',
    `currency`          varchar(20) COMMENT '充值币种',
    `country_iso`       varchar(4)     NOT NULL COMMENT '国家代码',
    `contract_order_id` varchar(66) COMMENT 'topup合约返回的订单号(bytes32)',
    `create_tx_hash`    varchar(66) COMMENT '下单交易hash',
    `settle_tx_hash`    varchar(66) COMMENT '结算交易hash',
    `refund_tx_hash`    varchar(66) COMMENT '退款交易hash',
    `variant_code`      varchar(64)    NOT NULL COMMENT '产品变体代码',
    `supply_price`      decimal(20, 4) NOT NULL DEFAULT 0.00 COMMENT '供应商价格, example: 9.9',
    `qty`               int            NOT NULL DEFAULT 1 COMMENT '购买数量',
    `amount`            decimal(20, 4) NOT NULL DEFAULT 0.00 COMMENT '金额小计, example: 19.9',
    `status`            varchar(64)    NOT NULL COMMENT '订单状态 INIT, PREPAID, SUBMITTED, RECHARGE_SUCCESS, RECHARGE_FAIL, CALL_COMPLETE, CALL_CANCEL, COMPLETED, CANCELED',
    `status_desc`       varchar(256) COMMENT '订单状态描述',
    `notify_status`     Boolean                 DEFAULT 0 COMMENT '通知状态',
    `create_time`       timestamp      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`       timestamp      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY (`api_key`, `nonce`),
    UNIQUE KEY (`contract_order_id`),
    INDEX (`status`)
) COMMENT '充值订单';

-- 充值订单明细(暂时不用,不支持一个订单,多个变体)
DROP TABLE IF EXISTS `esim_order_line`;
CREATE TABLE `esim_order_line`
(
    `id`             int            NOT NULL COMMENT 'ID' AUTO_INCREMENT,
    `esim_order_id`  int            NOT NULL COMMENT 'esim_order.id',
    `variant_code`   varchar(64)    NOT NULL COMMENT '产品变体代码',
    `supply_price`   decimal(20, 4) NOT NULL DEFAULT 0.00 COMMENT '供应商价格, example: 9.9',
    `currency`       varchar(10)    NOT NULL COMMENT '币别, example: CNY。不是固定的, 看我方销售人员和你们的沟通, 会给你方定个支付币别, 返回的就是这个支付币别',
    `qty`            int            NOT NULL DEFAULT 1 COMMENT '购买数量',
    `amount`         decimal(20, 4) NOT NULL DEFAULT 0.00 COMMENT '金额小计, example: 19.9',
    `create_tx_hash` varchar(66) COMMENT '下单交易hash',
    `settle_tx_hash` varchar(66) COMMENT '结算交易hash',
    `refund_tx_hash` varchar(66) COMMENT '退款交易hash',
    `status`         varchar(64)    NOT NULL COMMENT '订单状态 INIT, PREPAID, SUBMITTED, RECHARGE_SUCCESS, RECHARGE_FAIL, CALL_COMPLETE, CALL_CANCEL, COMPLETED, CANCELED',
    `status_desc`    varchar(256) COMMENT '订单状态描述',
    PRIMARY KEY (`id`)
) COMMENT '充值订单明细';


-- 购买的套餐的激活二维码
DROP TABLE IF EXISTS `order_qrcode`;
CREATE TABLE `order_qrcode`
(
    `esim_order_id`  int         NOT NULL COMMENT 'esim_order.id',
    `uid`            varchar(64) COMMENT '卡uid',
    `plan_id`        varchar(64) COMMENT '套餐编号',
    `qrcode_url`     varchar(256) COMMENT '一个包含所有二维码的页面',
    `qrcode_content` varchar(512) COMMENT '二维码内容, 用于生成二维码图片',
    `apn`            varchar(64),
    `pin`            varchar(64),
    `puk`            varchar(64),
    `valid_time`     varchar(19) COMMENT 'example: 2025-04-13 16:42:01',
    `status`         varchar(16) COMMENT '套餐状态: waiting-待就绪, 表示套餐还未进入可激活状态; no_active-待激活, 表示套餐已进入可激活状态; actived-已激活; stoped-已关闭; succeed-交易成功',
    `create_time`    timestamp   NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`    timestamp   NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`esim_order_id`)
) COMMENT '购买的套餐的激活二维码';