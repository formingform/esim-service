# 指定数据库
USE `esim_topup `;

# 配置对接的PlatON链信息。
# http_rpc: 链的rpc地址 https://samurai.platon.network
# chain_id：链ID
# scan_url：链浏览器地址
# compatibility_eth：链启动时，是否兼容ETH
# sync_block_number: 链的当前块高。
# chain_block_number: 链的当前块高
INSERT INTO `network` (`id`, `name`, `http_rpc`, `chain_id`, `symbol`, `scan_url`, `usdt_contract`, `topup_contract`, `compatibility_eth`, `sync_block_number`, `chain_block_number`, `create_time`, `update_time`)
VALUES (1, 'PlatON开发网', 'https://devnet2openapi.platon.network/rpc', 2206132, 'LAT', 'https://devnet2scan.platon.network', '0x877149B4428A731fF08A301103EBFB7BE7ad4183', '0xC01b812734F6E662b7bAFdfbfA86e643FF2b49C7', 1, 81177048, 81177048, '2024-07-24 03:08:37', '2024-10-09 10:11:09');


insert into `country` (`iso`, `name`, cn_name)
values ('AD', '安道尔', 'Andorra'),
       ('AL', '阿尔巴尼亚', 'Albania'),
       ('AM', '亚美尼亚', 'Armenia'),
       ('AT', '奥地利', 'Austria'),
       ('AX', '奥兰群岛', 'Åland Islands'),
       ('BA', '波斯尼亚和黑塞哥维那', 'Bosnia and Herzegovina'),
       ('BE', '比利时', 'Belgium'),
       ('BG', '保加利亚', 'Bulgaria'),
       ('BY', '阿塞拜疆', 'Azerbaijan'),
       ('CH', '瑞士', 'Switzerland'),
       ('CY', '塞浦路斯', 'Cyprus'),
       ('CZ', '捷克', 'Czech Republic'),
       ('DE', '德国', 'Germany'),
       ('DK', '丹麦', 'Denmark'),
       ('EE', '爱沙尼亚', 'Estonia'),
       ('ES', '西班牙', 'Spain'),
       ('FI', '芬兰', 'Finland'),
       ('FO', '法罗群岛', 'Faroe Islands'),
       ('FR', '法国', 'France'),
       ('GB', '英国', 'United Kingdom'),
       ('GI', '直布罗陀', 'Gibraltar'),
       ('GL', '格陵兰', 'Greenland'),
       ('GR', '希腊', 'Greece'),
       ('HR', '克罗地亚', 'Croatia'),
       ('HU', '匈牙利', 'Hungary'),
       ('IE', '爱尔兰', 'Ireland'),
       ('IS', '冰岛', 'Iceland'),
       ('IT', '意大利', 'Italy'),
       ('LI', '列支敦士登', 'Liechtenstein'),
       ('LT', '立陶宛', 'Lithuania'),
       ('LU', '卢森堡', 'Luxembourg'),
       ('LV', '拉脱维亚', 'Latvia'),
       ('MD', '摩尔多瓦', 'Moldova'),
       ('ME', '黑山', 'Montenegro'),
       ('MK', '北马其顿', 'North Macedonia'),
       ('MT', '马耳他', 'Malta'),
       ('MU', '毛里求斯', 'Mauritius'),
       ('NL', '荷兰', 'Netherlands'),
       ('NO', '挪威', 'Norway'),
       ('PL', '波兰', 'Poland'),
       ('PT', '葡萄牙', 'Portugal'),
       ('RO', '罗马尼亚', 'Romania'),
       ('RS', '塞尔维亚', 'Serbia'),
       ('RU', '俄罗斯', 'Russia'),
       ('SE', '瑞典', 'Sweden'),
       ('SI', '斯洛文尼亚', 'Slovenia'),
       ('SJ', '斯瓦尔巴群岛和扬马延岛', 'Svalbard and Jan Mayen'),
       ('SK', '斯洛伐克', 'Slovakia'),
       ('SM', '圣马力诺', 'San Marino'),
       ('TR', '土耳其', 'Turkey'),
       ('UA', '乌克兰', 'Ukraine'),
       ('VA', '梵蒂冈', 'Vatican City'),
       ('XK', '科索沃', 'Kosovo'),


    #亚洲国家（除了中东）
       ('AF', '阿富汗', 'Afghanistan'),
       ('BD', '孟加拉国', 'Bangladesh'),
       ('BT', '不丹', 'Bhutan'),
       ('BN', '文莱', 'Brunei'),
       ('KH', '柬埔寨', 'Cambodia'),
       ('CN', '中国', 'China'),
       ('GE', '格鲁吉亚', 'Georgia'),
       ('ID', '印度尼西亚', 'Indonesia'),
       ('IN', '印度', 'India'),
       ('JP', '日本', 'Japan'),
       ('KZ', '哈萨克斯坦', 'Kazakhstan'),
       ('KG', '吉尔吉斯斯坦', 'Kyrgyzstan'),
       ('LA', '老挝', 'Laos'),
       ('MO', '中国澳门', 'Macao'),          # 中国特别行政区，非国家
       ('HK', '中国香港', 'Hong Kong'),      # 中国特别行政区，非国家
       ('MY', '马来西亚', 'Malaysia'),
       ('MN', '蒙古', 'Mongolia'),
       ('MM', '缅甸', 'Myanmar'),
       ('NP', '尼泊尔', 'Nepal'),
       ('PK', '巴基斯坦', 'Pakistan'),
       ('PH', '菲律宾', 'Philippines'),
       ('KR', '韩国', 'South Korea'),
       ('SG', '新加坡', 'Singapore'),
       ('LK', '斯里兰卡', 'Sri Lanka'),
       ('TH', '泰国', 'Thailand'),
       ('TJ', '塔吉克斯坦', 'Tajikistan'),
       ('TL', '东帝汶', 'Timor-Leste'),
       ('TM', '土库曼斯坦', 'Turkmenistan'),
       ('TW', '中国台湾', 'Taiwan'),         # 中国省份，非国家
       ('UZ', '乌兹别克斯坦', 'Uzbekistan'),
       ('VN', '越南', 'Vietnam'),

       #拉美
       ('AR', '阿根廷', 'Argentina'),
       ('BO', '玻利维亚', 'Bolivia'),
       ('BR', '巴西', 'Brazil'),
       ('CL', '智利', 'Chile'),
       ('CO', '哥伦比亚', 'Colombia'),
       ('CR', '哥斯达黎加', 'Costa Rica'),
       ('CU', '古巴', 'Cuba'),
       ('DO', '多米尼加共和国', 'Dominican Republic'),
       ('EC', '厄瓜多尔', 'Ecuador'),
       ('GT', '危地马拉', 'Guatemala'),
       ('HN', '洪都拉斯', 'Honduras'),
       ('HT', '海地', 'Haiti'),
       ('JM', '牙买加', 'Jamaica'),
       ('MX', '墨西哥', 'Mexico'),
       ('NI', '尼加拉瓜', 'Nicaragua'),
       ('PA', '巴拿马', 'Panama'),
       ('PE', '秘鲁', 'Peru'),
       ('PY', '巴拉圭', 'Paraguay'),
       ('SV', '萨尔瓦多', 'El Salvador'),
       ('SR', '苏里南', 'Suriname'),
       ('TT', '特立尼达和多巴哥', 'Trinidad and Tobago'),
       ('UY', '乌拉圭', 'Uruguay'),
       ('VE', '委内瑞拉', 'Venezuela'),
       # 中东国家，已排除
       ('IR', '伊朗', 'Iran'),               # 部分区域可能被归类为中东
       ('IQ', '伊拉克', 'Iraq'),             # 中东国家，已排除
       ('JO', '约旦', 'Jordan'),             # 中东国家，已排除
       ('LB', '黎巴嫩', 'Lebanon'),          # 中东国家，已排除
       ('QA', '卡塔尔', 'Qatar'),            # 中东国家，已排除
       ('SA', '沙特阿拉伯', 'Saudi Arabia'), # 中东国家，已排除
       ('SY', '叙利亚', 'Syria'),            # 中东国家，已排除
       ('YE', '也门', 'Yemen'),

       ('BM', '百慕大', 'Bermuda'),          # 英国海外领土
       ('CA', '加拿大', 'Canada'),
       ('US', '美国', 'United States');

# 配置 TopWallet接入访问api-key / api-secret
INSERT INTO `esim_topup`.`app_config` (`api_key`, `app_name`, `api_secret`, `prepaid_address`, `call_back_url`)
VALUES ('64df7cba-8a8a-48b5-9751-cdcfe19b3cc5', 'TopWallet', 'c9db44b4-da40-4ad7-8d8c-0aae238598f0', '', NULL);

# 配置 OpenApi接入访问api-key / api-secret
INSERT INTO `esim_topup`.`app_config` (`api_key`, `app_name`, `api_secret`, `prepaid_address`, `call_back_url`)
VALUES ('c17d38da-359f-4daa-9ed4-cb5ccfe601fb', 'OpenApi', 'f4f27059-329a-47cb-ac5b-ddc485448e36', '', NULL);

# 开发测试时，配置一个testApp 用kms的密钥对，其中密钥地址，配置到prepaidAddress
INSERT INTO `esim_topup`.`app_config` (`api_key`, `app_name`, `api_secret`, `prepaid_address`, `call_back_url`)
VALUES ('a815c245fdf09bb11fef666bb0c3f55eb5b7d21cbfe1176193e0ef3dd1dc7724', 'testApp', '35e1fa3a92533aa251bf2588b0ead910acbae22a7b3d2d2ce21ed0f82aa62e0a', '0x82b935a78ed0b85949f146be984c48cde3acdd52', NULL);

