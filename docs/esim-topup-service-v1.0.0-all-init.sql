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


insert into `area` (`id`, `name`, cn_name)
values (1, 'Europe', '欧洲'),
       (2, 'Asia', '亚洲'),
       (3, 'Latin America', '拉美'),
       (4, 'Middle East', '中东'),
       (5, 'Northern America', '北美');

insert into `country` (`area_id`, `iso`, `name`, cn_name)
values (1, 'AD', '安道尔', 'Andorra'),
       (1, 'AL', '阿尔巴尼亚', 'Albania'),
       (1, 'AM', '亚美尼亚', 'Armenia'),
       (1, 'AT', '奥地利', 'Austria'),
       (1, 'AX', '奥兰群岛', 'Åland Islands'),
       (1, 'BA', '波斯尼亚和黑塞哥维那', 'Bosnia and Herzegovina'),
       (1, 'BE', '比利时', 'Belgium'),
       (1, 'BG', '保加利亚', 'Bulgaria'),
       (1, 'BY', '阿塞拜疆', 'Azerbaijan'),
       (1, 'CH', '瑞士', 'Switzerland'),
       (1, 'CY', '塞浦路斯', 'Cyprus'),
       (1, 'CZ', '捷克', 'Czech Republic'),
       (1, 'DE', '德国', 'Germany'),
       (1, 'DK', '丹麦', 'Denmark'),
       (1, 'EE', '爱沙尼亚', 'Estonia'),
       (1, 'ES', '西班牙', 'Spain'),
       (1, 'FI', '芬兰', 'Finland'),
       (1, 'FO', '法罗群岛', 'Faroe Islands'),
       (1, 'FR', '法国', 'France'),
       (1, 'GB', '英国', 'United Kingdom'),
       (1, 'GI', '直布罗陀', 'Gibraltar'),
       (1, 'GL', '格陵兰', 'Greenland'),
       (1, 'GR', '希腊', 'Greece'),
       (1, 'HR', '克罗地亚', 'Croatia'),
       (1, 'HU', '匈牙利', 'Hungary'),
       (1, 'IE', '爱尔兰', 'Ireland'),
       (1, 'IS', '冰岛', 'Iceland'),
       (1, 'IT', '意大利', 'Italy'),
       (1, 'LI', '列支敦士登', 'Liechtenstein'),
       (1, 'LT', '立陶宛', 'Lithuania'),
       (1, 'LU', '卢森堡', 'Luxembourg'),
       (1, 'LV', '拉脱维亚', 'Latvia'),
       (1, 'MD', '摩尔多瓦', 'Moldova'),
       (1, 'ME', '黑山', 'Montenegro'),
       (1, 'MK', '北马其顿', 'North Macedonia'),
       (1, 'MT', '马耳他', 'Malta'),
       (1, 'MU', '毛里求斯', 'Mauritius'),
       (1, 'NL', '荷兰', 'Netherlands'),
       (1, 'NO', '挪威', 'Norway'),
       (1, 'PL', '波兰', 'Poland'),
       (1, 'PT', '葡萄牙', 'Portugal'),
       (1, 'RO', '罗马尼亚', 'Romania'),
       (1, 'RS', '塞尔维亚', 'Serbia'),
       (1, 'RU', '俄罗斯', 'Russia'),
       (1, 'SE', '瑞典', 'Sweden'),
       (1, 'SI', '斯洛文尼亚', 'Slovenia'),
       (1, 'SJ', '斯瓦尔巴群岛和扬马延岛', 'Svalbard and Jan Mayen'),
       (1, 'SK', '斯洛伐克', 'Slovakia'),
       (1, 'SM', '圣马力诺', 'San Marino'),
       (1, 'TR', '土耳其', 'Turkey'),
       (1, 'UA', '乌克兰', 'Ukraine'),
       (1, 'VA', '梵蒂冈', 'Vatican City'),
       (1, 'XK', '科索沃', 'Kosovo'),


    #亚洲国家（除了中东）
       (2, 'AF', '阿富汗', 'Afghanistan'),
       (2, 'BD', '孟加拉国', 'Bangladesh'),
       (2, 'BT', '不丹', 'Bhutan'),
       (2, 'BN', '文莱', 'Brunei'),
       (2, 'KH', '柬埔寨', 'Cambodia'),
       (2, 'CN', '中国', 'China'),
       (2, 'GE', '格鲁吉亚', 'Georgia'),
       (2, 'ID', '印度尼西亚', 'Indonesia'),
       (2, 'IN', '印度', 'India'),
       (2, 'JP', '日本', 'Japan'),
       (2, 'KZ', '哈萨克斯坦', 'Kazakhstan'),
       (2, 'KG', '吉尔吉斯斯坦', 'Kyrgyzstan'),
       (2, 'LA', '老挝', 'Laos'),
       (2, 'MO', '中国澳门', 'Macao'),          # 中国特别行政区，非国家
       (2, 'HK', '中国香港', 'Hong Kong'),      # 中国特别行政区，非国家
       (2, 'MY', '马来西亚', 'Malaysia'),
       (2, 'MN', '蒙古', 'Mongolia'),
       (2, 'MM', '缅甸', 'Myanmar'),
       (2, 'NP', '尼泊尔', 'Nepal'),
       (2, 'PK', '巴基斯坦', 'Pakistan'),
       (2, 'PH', '菲律宾', 'Philippines'),
       (2, 'KR', '韩国', 'South Korea'),
       (2, 'SG', '新加坡', 'Singapore'),
       (2, 'LK', '斯里兰卡', 'Sri Lanka'),
       (2, 'TH', '泰国', 'Thailand'),
       (2, 'TJ', '塔吉克斯坦', 'Tajikistan'),
       (2, 'TL', '东帝汶', 'Timor-Leste'),
       (2, 'TM', '土库曼斯坦', 'Turkmenistan'),
       (2, 'TW', '中国台湾', 'Taiwan'),         # 中国省份，非国家
       (2, 'UZ', '乌兹别克斯坦', 'Uzbekistan'),
       (2, 'VN', '越南', 'Vietnam'),

       #拉美
       (3, 'AR', '阿根廷', 'Argentina'),
       (3, 'BO', '玻利维亚', 'Bolivia'),
       (3, 'BR', '巴西', 'Brazil'),
       (3, 'CL', '智利', 'Chile'),
       (3, 'CO', '哥伦比亚', 'Colombia'),
       (3, 'CR', '哥斯达黎加', 'Costa Rica'),
       (3, 'CU', '古巴', 'Cuba'),
       (3, 'DO', '多米尼加共和国', 'Dominican Republic'),
       (3, 'EC', '厄瓜多尔', 'Ecuador'),
       (3, 'GT', '危地马拉', 'Guatemala'),
       (3, 'HN', '洪都拉斯', 'Honduras'),
       (3, 'HT', '海地', 'Haiti'),
       (3, 'JM', '牙买加', 'Jamaica'),
       (3, 'MX', '墨西哥', 'Mexico'),
       (3, 'NI', '尼加拉瓜', 'Nicaragua'),
       (3, 'PA', '巴拿马', 'Panama'),
       (3, 'PE', '秘鲁', 'Peru'),
       (3, 'PY', '巴拉圭', 'Paraguay'),
       (3, 'SV', '萨尔瓦多', 'El Salvador'),
       (3, 'SR', '苏里南', 'Suriname'),
       (3, 'TT', '特立尼达和多巴哥', 'Trinidad and Tobago'),
       (3, 'UY', '乌拉圭', 'Uruguay'),
       (3, 'VE', '委内瑞拉', 'Venezuela'),
       # 中东国家，已排除
       (4, 'IR', '伊朗', 'Iran'),               # 部分区域可能被归类为中东
       (4, 'IQ', '伊拉克', 'Iraq'),             # 中东国家，已排除
       (4, 'JO', '约旦', 'Jordan'),             # 中东国家，已排除
       (4, 'LB', '黎巴嫩', 'Lebanon'),          # 中东国家，已排除
       (4, 'QA', '卡塔尔', 'Qatar'),            # 中东国家，已排除
       (4, 'SA', '沙特阿拉伯', 'Saudi Arabia'), # 中东国家，已排除
       (4, 'SY', '叙利亚', 'Syria'),            # 中东国家，已排除
       (4, 'YE', '也门', 'Yemen'),

       (5, 'BM', '百慕大', 'Bermuda'),          # 英国海外领土
       (5, 'CA', '加拿大', 'Canada'),
       (5, 'US', '美国', 'United States');


# 配置 TopWallet接入访问api-key / api-secret
INSERT INTO `esim_topup`.`app_config` (`api_key`, `app_name`, `api_secret`, `prepaid_address`, `call_back_url`)
VALUES ('5c0092efa8cbbd374c12a4cc4498cf7377ac2dd304151bf67c441cdbb43299c3', 'TopWallet', '9b64e33854751ac86ebd032573564a4e921100d04e6b8d73a4888c9cfe913616', '', NULL);

# 配置 OpenApi接入访问api-key / api-secret
INSERT INTO `esim_topup`.`app_config` (`api_key`, `app_name`, `api_secret`, `prepaid_address`, `call_back_url`)
VALUES ('c17d38da-359f-4daa-9ed4-cb5ccfe601fb', 'OpenApi', 'f4f27059-329a-47cb-ac5b-ddc485448e36', '', NULL);

# 开发测试时，配置一个testApp 用kms的密钥对，其中密钥地址，配置到prepaidAddress
INSERT INTO `esim_topup`.`app_config` (`api_key`, `app_name`, `api_secret`, `prepaid_address`, `call_back_url`)
VALUES ('a815c245fdf09bb11fef666bb0c3f55eb5b7d21cbfe1176193e0ef3dd1dc7724', 'testApp', '35e1fa3a92533aa251bf2588b0ead910acbae22a7b3d2d2ce21ed0f82aa62e0a', '0x82b935a78ed0b85949f146be984c48cde3acdd52', NULL);

