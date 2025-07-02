DROP
    DATABASE IF EXISTS `esim_topup`;

-- 全量SQL脚本
CREATE
    DATABASE IF NOT EXISTS `esim_topup` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE
    `esim_topup`;


-- 国家表，这个要先用SQL初始化数据
DROP TABLE IF EXISTS `country`;
CREATE TABLE `country`
(
    `id`           int          NOT NULL AUTO_INCREMENT COMMENT 'id',
    `country_code` varchar(2)   NOT NULL COMMENT '国家的2位标准ISO缩写',
    `country_name` varchar(128) NOT NULL COMMENT '国家名称',
    `alias`        varchar(256) NOT NULL COMMENT '国家别称,多个别称用,隔开,不需区分大小写。产品name中的国家名称和产品属性中的国家不一致，解析网络信息用。比如Spain,Espana;Republic of Lithuania,Lithuania',
    PRIMARY KEY (`id`),
    UNIQUE KEY (`country_name`)
) COMMENT '国家表';


-- 产品
DROP TABLE IF EXISTS `origin_product`;
CREATE TABLE `origin_product`
(
    `id`                     int          NOT NULL AUTO_INCREMENT COMMENT 'id',
    `name`                   varchar(128) NOT NULL COMMENT '产品名称',
    `product_code`           varchar(128) NOT NULL COMMENT 'example: 93c398f7-735d-4b37-8c54-9278292c29a3',
    `product_type`           varchar(128) NOT NULL COMMENT '产品类别, OTA卡 ota-card, eSim卡 esim-card, OTA套餐 data, eSim套餐 esim, 延长卡的有效期 effective_date',
    `description_sale`       varchar(256) NOT NULL COMMENT '销售说明',
    `website_description`    text COMMENT '产品详情',
    `photos_link`            varchar(256) NOT NULL COMMENT '产品图片下载链接, 会下载一个压缩包',
    `off_shelve`             boolean      NOT NULL default false COMMENT '产品下架, 为true时表示供应商不再售卖此产品',
    `required_uid`           boolean      NOT NULL default false COMMENT '是否需要UID, 表示套餐产品是否需要卡才能用',
    `accessory_data_product` varchar(256) NOT NULL COMMENT '卡可以充值的套餐，JSON列表',
    `create_time`            timestamp    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`            timestamp    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY (`product_code`)
) COMMENT '产品';


-- 产品属性
DROP TABLE IF EXISTS `origin_product_attribute`;
CREATE TABLE `origin_product_attribute`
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
DROP TABLE IF EXISTS `origin_product_parameter`;
CREATE TABLE `origin_product_parameter`
(
    `product_code` varchar(128) NOT NULL COMMENT '产品编号，example: 93c398f7-735d-4b37-8c54-9278292c29a3',
    `code`         varchar(128) NOT NULL COMMENT '属性编号，example: billing_period',
    `name`         varchar(256) NULL COMMENT '属性名称，example: 计费周期',
    `value`        varchar(512) NULL COMMENT '属性值，example: 30',
    PRIMARY KEY (`product_code`, `code`)
) COMMENT '产品参数';

-- 售卖产品变体
DROP TABLE IF EXISTS `origin_variant`;
CREATE TABLE `origin_variant`
(
    `id`           int            NOT NULL AUTO_INCREMENT COMMENT 'id',
    `product_code` varchar(128)   NOT NULL COMMENT '变体所属产品编号',
    `variant_name` varchar(256)   NULL COMMENT '产品变体名称，example: Americas 10 countries-3G/4G-3GB, 128kbps+eSIM Carrier of 90 days',
    `variant_code` varchar(128)   NOT NULL COMMENT '产品变体编号，example: 93c398f7-735d-4b37-8c54-9278292c29a3',
    `supply_price` decimal(20,4)  NOT NULL DEFAULT 0.00 COMMENT '供应商价格, example: 9.9',
    `currency`     varchar(10)    NOT NULL COMMENT '币别，目前支持USD 同一个产品下的变体，币种要一致。',
    `off_shelve`   boolean        NOT NULL default false COMMENT '变体下架, 为true时表示供应商不再售卖此变体',
    `create_time`  timestamp      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`  timestamp      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY (`variant_code`),
    INDEX (`product_code`)
) COMMENT '售卖产品变体';


-- 售卖产品变体属性
DROP TABLE IF EXISTS `origin_variant_attribute`;
CREATE TABLE `origin_variant_attribute`
(
    `variant_code` varchar(128) NOT NULL COMMENT '产品变体编号，example: 93c398f7-735d-4b37-8c54-9278292c29a3',
    `code`         varchar(128) NOT NULL COMMENT '属性编号，example: billing_period',
    `name`         varchar(256) NOT NULL COMMENT '属性名称，example: 计费周期',
    `value`        varchar(128) NOT NULL COMMENT '属性值，example: 30',
    PRIMARY KEY (`variant_code`, `code`)
) COMMENT '售卖产品变体属性';


-- 供应商表(yml不需要配置供应商)
DROP TABLE IF EXISTS `supplier`;
CREATE TABLE `supplier`
(
    `id`            int       NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `supplier_name` varchar(128)  NOT NULL COMMENT '供应商名称',
    `access_url`    varchar(128)  NOT NULL COMMENT '供应商接口访问地址',
    `access_id`     varchar(128) COMMENT '供应商分配给esim-topup服务的接口访问access_id',
    `access_key`    varchar(128) COMMENT '供应商分配给esim-topup服务的接口访问access_key',
    `callback_access_id`     varchar(128) COMMENT 'esim-topup服务给供应商回调的access_id',
    `callback_access_key`    varchar(128) COMMENT 'esim-topup服务给供应商回调的access_key',
    `create_time`   timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY (`supplier_name`)
) comment '供应商表';

-- 网络信息表（包含当前的同步的块高）
DROP TABLE IF EXISTS `network`;
CREATE TABLE `network`
(
    `id`                int          NOT NULL AUTO_INCREMENT COMMENT 'id',
    `name`              varchar(64)  NOT NULL COMMENT '区块链网络名称',
    `http_rpc`          varchar(128) NOT NULL COMMENT 'rcp地址',
    `chain_id`          bigint       NOT NULL COMMENT '链id',
    `symbol`            varchar(6)   NOT NULL COMMENT '货币符号',
    `sync_block_number` bigint       NOT NULL COMMENT '当前已同步的块高',
    `topup_contract`     varchar(42) COMMENT '充值合约地址',
    `create_time`       timestamp    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`       timestamp    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY (`name`)
) COMMENT '网络信息表';


-- KMS账户表
DROP TABLE IF EXISTS `kms_account`;
CREATE TABLE `kms_account`
(
    `id`                int       NOT NULL AUTO_INCREMENT COMMENT 'id',
    `kms_key_id`        varchar(64)  NOT NULL COMMENT 'KMS key id',
    `address`           varchar(42)  NOT NULL COMMENT '账户地址',
    `create_time`       timestamp    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`       timestamp    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY (`kms_key_id`),
    UNIQUE KEY (`address`)
) COMMENT 'KMS账户表';


-- 充值合约支持的token配置表
DROP TABLE IF EXISTS `token`;
CREATE TABLE `token`
(
    `id`          int         NOT NULL AUTO_INCREMENT COMMENT 'ID，注意：在充值合约中，支持的token是用uint8标识的。刚好可以应用此ID',
    `network_id`  int         NOT NULL COMMENT 'network.id',
    `name`        varchar(16) NOT NULL COMMENT 'TOKEN名称，如：USDC',
    `symbol`      varchar(6)  NOT NULL COMMENT 'TOKEN符号',
    `decimals`    int(2)      NOT NULL COMMENT 'TOKEN小数位数',
    `contract`    varchar(42) COMMENT 'TOKEN合约地址',
    `create_time` timestamp   NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` timestamp   NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY (`name`)
) COMMENT '充值合约支持的token配置表';

-- 商户表
DROP TABLE IF EXISTS `merchant`;
CREATE TABLE `merchant`
(
    `merchant_id`    varchar(40) NOT NULL COMMENT '商户id，可以是UUID',
    `merchant_name`  varchar(128) NOT NULL COMMENT '商户名称，如：TopWallet, KuCoin',
    `enable`      boolean NOT NULL default  false COMMENT '是否允许接入, true / false',
    `description`  varchar(256) COMMENT '说明',
    `email` varchar(256) COMMENT 'email地址',
    `phone` varchar(256) COMMENT '联系电话',
    `create_time` timestamp   NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` timestamp   NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`merchant_id`),
    UNIQUE KEY (`merchant_name`)
) COMMENT '接入商户表';

-- 商户密钥配置
DROP TABLE IF EXISTS `merchant_key`;
CREATE TABLE `merchant_key`
(
    `id`                       int          NOT NULL AUTO_INCREMENT COMMENT 'id',
    `merchant_id`              varchar(40)          NOT NULL COMMENT 'merchant.merchant_id',
    `merchant_public_key`      varchar(1024) NOT NULL COMMENT 'PKCS#8格式的2024位长度，商户提供的RAS公钥，用于esim-topup对请求数据的验签',
    `esim_private_key`         text NOT NULL COMMENT 'PKCS#8格式的2024位长度，esim-topup的RAS私钥，用于esim-topup对响应数据的签名,以及回调商户时对请求数据的签名',
    `create_time`              timestamp    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`              timestamp    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY (`merchant_id`)
) COMMENT '接入商户密钥配置';


-- 商户的预付费账户
DROP TABLE IF EXISTS `merchant_prepay_account`;
CREATE TABLE `merchant_prepay_account`
(
    `id`             int       NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `merchant_id`         varchar(40)        NOT NULL COMMENT 'merchant.merchant_id',
    `token_id`       int       NOT NULL COMMENT 'token.id',
    `kms_key_id`     varchar(30) COMMENT '商户的预付费账户的KMS_id',
    `prepay_address` varchar(42) COMMENT '商户的预付费账户',
    `create_time`    timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`    timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY (`merchant_id`, `token_id`)
) comment '商户的预付费账户';



-- 商品（目前只有esim商品）
DROP TABLE IF EXISTS `esim_product`;
CREATE TABLE `esim_product`
(
    `id`                  int            NOT NULL COMMENT 'ID' AUTO_INCREMENT,
    `product_code`        varchar(32)    NOT NULL COMMENT 'origin_variant_code的MD5',
    `supplier_id`         int            NOT NULL COMMENT '供应商ID,supplier.id',
    `origin_product_code` varchar(40)    NOT NULL COMMENT '原始product_code，example: 93c398f7-735d-4b37-8c54-9278292c29a3',
    `origin_variant_code` varchar(40)    NOT NULL COMMENT '原始variant_code，example: 93c398f7-735d-4b37-8c54-9278292c29a3',
    `product_name`        varchar(128)   NULL COMMENT '商品名称：区域（国家名称）+ dataSize + days + PlanType，从origin_product/origin_variant中解析出来',
    `supply_price`        decimal(20, 4) NOT NULL DEFAULT 0.00 COMMENT '供应商价格, example: 9.9',
    `currency`            varchar(10)    NOT NULL COMMENT '商品结算币种，example：USD',
    `days`                int(6) COMMENT '天数, 从origin_variant_attribute中, example: 10',
    `plan_type`           varchar(16)    NOT NULL COMMENT '套餐类型,从origin_product_parameter来: Total, Daily',
    `data_size`           varchar(16)    NOT NULL COMMENT '数据流量,从origin_product_parameter来, example：10240，单位：MB',
    `mcc`                 varchar(256) COMMENT 'MCC,从origin_product_parameter来',
    `throttled_speed`     varchar(32) COMMENT '流量用完后，网络的限速,从origin_product.website_description中解析而来，example:128kbps',
    `off_shelve`          boolean        NOT NULL default false COMMENT '产品下架, 从origin_product来。为true时表示不再售卖此产品',
    `create_time`         timestamp      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`         timestamp      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY (`product_code`),
    INDEX (`origin_product_code`),
    INDEX (`origin_variant_code`)
) COMMENT '商品表，如以后需临售其他类型商品，则另外建立相应表';


-- 商品国家关系表
DROP TABLE IF EXISTS `product_country`;
CREATE TABLE `product_country`
(
    `id`           int            NOT NULL AUTO_INCREMENT COMMENT 'id',
    `origin_product_code` varchar(40)    NOT NULL COMMENT '原始product_code，example: 93c398f7-735d-4b37-8c54-9278292c29a3',
    `product_type`    varchar(16) NOT NULL COMMENT '商品类别, 目前固定：esim',
    `country_code`    varchar(2)  NOT NULL COMMENT '国家2位ISO代码，从origin_product_parameter来',
    `country_name`    varchar(64) NOT NULL COMMENT '国家名称，根据country_code,从country.name来',
    `provider`        varchar(64) COMMENT '运营商, 从origin_product.website_description中解析而来(配合country.alias)，example：ChinaMobile',
    `network`         varchar(24) COMMENT '网络类型，从origin_product.website_description中解析而来(配合country.alias)，example: 3G/4G/5G',
    `hotspot_sharing` boolean COMMENT '是否支持网络共享，从origin_product.website_description中解析Hotspot sharing:support而来(配合country.alias)，',
    `apn`             varchar(64) COMMENT 'APN，从origin_product.website_description中解析而来(配合country.alias)，example: cmhk',
    PRIMARY KEY (`id`),
    UNIQUE KEY (`origin_product_code`, `country_code`)
) COMMENT '商品国家关系表';


-- 商户的上架商品表
DROP TABLE IF EXISTS `merchant_product`;
CREATE TABLE `merchant_product`
(
    `id`           int            NOT NULL AUTO_INCREMENT COMMENT 'id',
    `merchant_id`       varchar(40)            NOT NULL COMMENT '商户ID',
    `product_code`  varchar(32)           NOT NULL COMMENT 'esim_product.product_code',
    `product_type` varchar(16)    NOT NULL COMMENT '商品类别, 目前固定：esim',
    `retail_price` decimal(20, 4) NOT NULL DEFAULT 0.00 COMMENT '应用端零售价格, example: 9.9，必须>=supply_price',
    `off_shelve`   boolean        NOT NULL default false COMMENT '产品下架,为true时表示商户不再支持售卖此产品',
    PRIMARY KEY (`id`),
    UNIQUE KEY (`merchant_id`, `product_code`, `product_type`),
    INDEX (`product_code`)
) COMMENT '商户的上架商品表，确定每个商户能售卖的商品；加入product_type，是为了以后方便扩展其他类型商品';


-- 商品订单，一个订单一个ESIM商品，也就是一个套餐
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders`
(
    `id`                int            NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `order_ref`         varchar(36)    NOT NULL COMMENT '订单对外编号',
    `merchant_id`       varchar(40)            NOT NULL COMMENT '商户ID',
    `merchant_order_ref`     varchar(64)    NOT NULL COMMENT '商户的订单编号',
    `from_account`      varchar(42) COMMENT '下单的账户地址',
    `product_code`       varchar(32)            NOT NULL COMMENT 'esim_product.product_code',
    `product_type`      varchar(16)    NOT NULL COMMENT '商品类别, 固定esim。',
    `currency`          varchar(20) COMMENT '下单的商品币种，来自esim_product.currency',
    `retail_price`      decimal(20, 4) NOT NULL DEFAULT 0.00 COMMENT '应用端临售价格, 冗余，记录下单时的接入应用临售价格，example: 9.9，必须>=supply_price',
    `qty`               int            NOT NULL DEFAULT 1 COMMENT '购买数量，缺省：1',
    `retail_amount`     decimal(20, 4) NOT NULL DEFAULT 0.00 COMMENT '应用端临售金额小计, example: 26.9',
    `supply_price`      decimal(20, 4) NOT NULL DEFAULT 0.00 COMMENT '供应商价格, 冗余，记录下单时的渠道价格，example: 9.9',
    `supply_amount`     decimal(20, 4) NOT NULL DEFAULT 0.00 COMMENT '供应商金额小计, example: 19.9',
    `contract_order_id` varchar(66) COMMENT '充值合约返回的订单号(bytes32)',
    `create_tx_hash`    varchar(66) COMMENT '下单交易hash',
    `settle_tx_hash`    varchar(66) COMMENT '结算交易hash',
    `refund_tx_hash`    varchar(66) COMMENT '退款交易hash',
    `status`            varchar(64)    NOT NULL COMMENT '订单内部跟踪状态: INIT, PREPAY_SUCCESS, PREPAY_FAIL, SUBMIT_SUCCESS, SUBMIT_FAIL, RECHARGE_SUCCESS, RECHARGE_FAIL, CALL_COMPLETE, COMPLETE_FAIL, CALL_CANCEL, CANCEL_FAIL, COMPLETED, CANCELED',
    `status_desc`       varchar(256) COMMENT '状态描述，比如失败原因',
    `callback_url`      varchar(256) COMMENT '订单状态变更回调接口',
    `query_supplier_times`  int NOT NULL DEFAULT 0 COMMENT '查询供应商订单状态次数',
    `data_version`          int NOT NULL DEFAULT 0 COMMENT '数据版本',
    `create_time`       timestamp      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`       timestamp      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',

    PRIMARY KEY (`id`),
    UNIQUE KEY (`order_ref`),
    UNIQUE KEY (`merchant_id`, `merchant_order_ref`),
    UNIQUE KEY (`contract_order_id`),
    INDEX (`product_code`),
    INDEX (`status`),
    INDEX (`create_tx_hash`),
    INDEX (`settle_tx_hash`),
    INDEX (`refund_tx_hash`),
    INDEX (`query_supplier_times`),
    INDEX (`data_version`)
) COMMENT '商品订单，一个订单一个ESIM商品，也就是一个套餐';

DROP TABLE IF EXISTS `faulty_orders`;
CREATE TABLE `faulty_order`
(
    `id`             int          NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `order_id`       int          NOT NULL COMMENT '订单ID',
    `current_status` varchar(64)  NOT NULL COMMENT '当前状态',
    `next_status`    varchar(64)  NOT NULL COMMENT '下一个状态',
    `description`    varchar(256) NOT NULL COMMENT '描述',
    `create_time`    timestamp    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`    timestamp    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX (`order_id`)
) COMMENT '异常订单表';




-- 订单的ESIM卡的激活二维码
DROP TABLE IF EXISTS `order_qrcode`;
CREATE TABLE `order_qrcode`
(
    `id`             int       NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `order_id`       int       NOT NULL COMMENT 'orders.id',
    `qrcode_url`     varchar(256) COMMENT '一个包含所有二维码的页面',
    `qrcode_content` varchar(512) COMMENT '二维码内容, 用于生成二维码图片',
    `valid_time`     varchar(19) COMMENT '有效时间(0时区)，套餐二维码生成后，需要在此时间内激活。example: 2025-04-13 16:42:01',
    `create_time`    timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`    timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY (`order_id`)
) COMMENT '订单的ESIM卡的激活二维码';


-- 订单的ESIM卡套餐信息
DROP TABLE IF EXISTS `order_plan`;
CREATE TABLE `order_plan`
(
    `id`            int       NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `order_id`      int       NOT NULL COMMENT 'orders.id',
    `plan_id`       varchar(64) COMMENT '套餐编号',
    `buy_date`      varchar(19)  NOT NULL COMMENT '购买时间(0时区)。example: 2025-04-13 16:42:01',
    `active_time`   varchar(19) COMMENT '购买时间(0时区)。example: 2025-04-13 16:42:01',
    `expiry_time`   varchar(19) COMMENT '购买时间(0时区)。example: 2025-04-13 16:42:01',
    `data_size`     varchar(64) COMMENT '总流量(MB)',
    `used_size`     varchar(64) COMMENT '已用流量(MB)',
    `leftover_size` varchar(64) COMMENT '剩余流量(MB)',
    `plan_state`    varchar(16) COMMENT '套餐状态: waiting-待就绪, no_active-待激活, actived-已激活, stoped-已关闭',
    `create_time`   timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY (`order_id`)
) COMMENT '订单的ESIM卡套餐信息';

-- 订单状态通知记录表：
-- <br/>PROCESSING：处理中  <br/>FAILED_PAY_FAILED：失败（支付失败，无需退款） <br/>FAILED_REFUNDING：失败（退款中） <br/>FAILED_REFUNDED：失败（完成退款） <br/>SUCCESS：成功
-- 接入端也可以主动pull轮询订单的状态
-- 两个线程，一个用select for update锁定N条条记录，那么另一个线程也用这个SQL，就会被阻塞

DROP TABLE IF EXISTS `orders_result_notify`;
CREATE TABLE `orders_result_notify`
(
    `id`            int         NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `order_id`      int         NOT NULL COMMENT 'orders.id',
    `type`          varchar(10) NOT NULL COMMENT '通知类型：order',
    `status`        varchar(18) NOT NULL COMMENT '需要通知的订单状态,通知类型=order时：FAILED_PAY_FAILED：失败（支付失败，无需退款）<br/>FAILED_REFUNDED：失败（完成退款） <br/>SUCCESS',
    `notify_result` varchar(18) NOT NULL DEFAULT 0 COMMENT '通知状态, TOBE=未通知, DONE=已通知, IGNORE=忽略',
    `retry_times`   int         NOT NULL DEFAULT 0 COMMENT '通知次数',
    `create_time`   timestamp   NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   timestamp   NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY (`order_id`, `type`, `status`),
    INDEX (`notify_result`)
) COMMENT '订单状态通知记录表';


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
