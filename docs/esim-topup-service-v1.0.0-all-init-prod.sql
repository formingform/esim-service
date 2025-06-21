# 指定数据库
USE `esim_topup`;


# 配置对接的PlatON链信息
# http_rpc: 链的rpc地址 https://samurai.platon.network
# chain_id：链ID
# sync_block_number: 链的当前块高
# topup_contract: esim充值合约地址

-- 配置PlatON链信息
INSERT INTO `network` (`id`, `name`, `http_rpc`, `chain_id`, `symbol`, `sync_block_number`, `topup_contract`) VALUES (1, 'PlatON开发网', 'https://devnet2openapi.platon.network/rpc', 2206132, 'LAT', 81177048, '0xC01b812734F6E662b7bAFdfbfA86e643FF2b49C7');

# 初始化KMS账户表
INSERT INTO `kms_account` (`kms_key_id`, `address`) VALUES ('2uZdsy0r7Pjxkj0sYqyGEVExUCg', '0xc9e9a0ebc9237b77d52936a66bf95d43acf8bb00');


# 配置供应商(OPEN API)信息
# access_url: 供应商接口地址(测试环境：http://sg.runnto.com:40768/openapi/v3/   生产环境：http://openapi.qiaolinkj.top/openapi/v3/)
# access_id：供应商给esim的access id
# access_key：供应商给esim的access key（需DES加密）
# callback_access_id：esim给供应商的回调用access id
# callback_access_key：esim给供应商的回调用access key（需DES加密）
-- 供应商初始化
insert into `supplier` (`id`, `supplier_name`, `access_url`, `access_id`, `access_key`, `callback_access_id`, `callback_access_key`) values (1, 'OpenAPI_PROD', 'http://openapi.qiaolinkj.top/openapi/v3/', '2ac42943-1189-4406-adcd-423bbdce5098', 'kRk9tkqV+FadnMM9qCFD0ne0BkzWExItksFd6R5QfGcKymXlesKPUw==', 'c17d38da-359f-4daa-9ed4-cb5ccfe601fb', 'RuHWD9SSh/hBNZv9Qjdv01lLwqE4ysEwEbcsMBlzE68xU0bwz8n7Aw==');

# 配置TOKEN，配置完成后，token.ID(1和2，要配置到充值合约中)
# network_id: 参考network表中的初始化ID
# name：USDT或者USDC
# symbol：USDT或者USDC
# decimals: 精度
# contract：token合约地址
-- token初始化
INSERT INTO `token` (`id`, `network_id`, `name`, `symbol`, `decimals`, `contract`) VALUES (1, 1, 'USDT', 'USDT',  6, '0x877149B4428A731fF08A301103EBFB7BE7ad4183');
INSERT INTO `token` (`id`, `network_id`, `name`, `symbol`, `decimals`, `contract`) VALUES (2, 1, 'USDC', 'USDC',  6,'0xb9c7Ea17e70Ca9F4BfF7F1c11D8AE1deBb2c5fCF');

-- 国家标准ISO2位代码初始化
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (1, 'AF', 'Afghanistan', 'AF,Afghanistan');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (2, 'AX', 'Aland Islands', 'AX,Aland Islands');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (3, 'AL', 'Albania', 'AL,Albania');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (4, 'DZ', 'Algeria', 'DZ,Algeria');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (5, 'AS', 'American Samoa', 'AS,American Samoa');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (6, 'AD', 'Andorra', 'AD,Andorra');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (7, 'AO', 'Angola', 'AO,Angola');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (8, 'AI', 'Anguilla', 'AI,Anguilla');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (9, 'AQ', 'Antarctica', 'AQ,Antarctica');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (10, 'AG', 'Antigua and Barbuda', 'AG,Antigua and Barbuda');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (11, 'AR', 'Argentina', 'AR,Argentina');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (12, 'AM', 'Armenia', 'AM,Armenia');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (13, 'AW', 'Aruba', 'AW,Aruba');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (14, 'AU', 'Australia', 'AU,Australia');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (15, 'AT', 'Austria', 'AT,Austria');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (16, 'AZ', 'Azerbaijan', 'AZ,Azerbaijan');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (17, 'BS', 'Bahamas', 'BS,Bahamas');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (18, 'BH', 'Bahrain', 'BH,Bahrain');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (19, 'BD', 'Bangladesh', 'BD,Bangladesh');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (20, 'BB', 'Barbados', 'BB,Barbados');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (21, 'BY', 'Belarus', 'BY,Belarus');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (22, 'BE', 'Belgium', 'BE,Belgium');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (23, 'BZ', 'Belize', 'BZ,Belize');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (24, 'BJ', 'Benin', 'BJ,Benin');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (25, 'BM', 'Bermuda', 'BM,Bermuda');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (26, 'BT', 'Bhutan', 'BT,Bhutan');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (27, 'BO', 'Bolivia', 'BO,Bolivia');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (28, 'BA', 'Bosnia and Herzegovina', 'BA,Bosnia and Herzegovina');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (29, 'BW', 'Botswana', 'BW,Botswana');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (30, 'BV', 'Bouvet Island', 'BV,Bouvet Island');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (31, 'BR', 'Brazil', 'BR,Brazil');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (32, 'IO', 'British Indian Ocean Territory', 'IO,British Indian Ocean Territory');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (33, 'VG', 'British Virgin Islands', 'VG,British Virgin Islands');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (34, 'BN', 'Brunei', 'BN,Brunei');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (35, 'BG', 'Bulgaria', 'BG,Bulgaria');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (36, 'BF', 'Burkina Faso', 'BF,Burkina Faso');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (37, 'BI', 'Burundi', 'BI,Burundi');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (38, 'KH', 'Cambodia', 'KH,Cambodia');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (39, 'CM', 'Cameroon', 'CM,Cameroon');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (40, 'CA', 'Canada', 'CA,Canada');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (41, 'CV', 'Cape Verde', 'CV,Cape Verde');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (42, 'KY', 'Cayman Islands', 'KY,Cayman Islands');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (43, 'CF', 'Central African Republic', 'CF,Central African Republic');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (44, 'TD', 'Chad', 'TD,Chad');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (45, 'CL', 'Chile', 'CL,Chile');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (46, 'CN', 'China', 'CN,China,中国');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (47, 'CX', 'Christmas Island', 'CX,Christmas Island');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (48, 'CC', 'Cocos (Keeling) Islands', 'CC,Cocos (Keeling) Islands');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (49, 'CO', 'Colombia', 'CO,Colombia');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (50, 'KM', 'Comoros', 'KM,Comoros');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (51, 'CG', 'Congo (Brazzaville)', 'CG,Congo (Brazzaville)');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (52, 'CD', 'Congo, (Kinshasa)', 'CD,Congo, (Kinshasa)');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (53, 'CK', 'Cook Islands', 'CK,Cook Islands');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (54, 'CR', 'Costa Rica', 'CR,Costa Rica');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (55, 'CI', 'Côte d,Ivoire', 'CI,Côte d,Ivoire');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (56, 'HR', 'Croatia', 'HR,Croatia');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (57, 'CU', 'Cuba', 'CU,Cuba');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (58, 'CY', 'Cyprus', 'CY,Cyprus');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (59, 'CZ', 'Czech', 'CZ,Czech,Czech Republic,The Czech Republic,Czechia');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (60, 'DK', 'Denmark', 'DK,Denmark');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (61, 'DJ', 'Djibouti', 'DJ,Djibouti');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (62, 'DM', 'Dominica', 'DM,Dominica');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (63, 'DO', 'Dominican', 'DO,Dominican,Dominican Republic');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (64, 'EC', 'Ecuador', 'EC,Ecuador');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (65, 'EG', 'Egypt', 'EG,Egypt');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (66, 'SV', 'El Salvador', 'SV,El Salvador,Salvador');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (67, 'GQ', 'Equatorial Guinea', 'GQ,Equatorial Guinea');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (68, 'ER', 'Eritrea', 'ER,Eritrea');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (69, 'EE', 'Estonia', 'EE,Estonia');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (70, 'ET', 'Ethiopia', 'ET,Ethiopia');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (71, 'FK', 'Falkland Islands (Malvinas)', 'FK,Falkland Islands (Malvinas)');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (72, 'FO', 'Faroe Islands', 'FO,Faroe Islands');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (73, 'FJ', 'Fiji', 'FJ,Fiji');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (74, 'FI', 'Finland', 'FI,Finland');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (75, 'FR', 'France', 'FR,France');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (76, 'GF', 'French Guiana', 'GF,French Guiana');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (77, 'PF', 'French Polynesia', 'PF,French Polynesia');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (78, 'TF', 'French Southern Territories', 'TF,French Southern Territories');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (79, 'GA', 'Gabon', 'GA,Gabon');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (80, 'GM', 'Gambia', 'GM,Gambia');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (81, 'GE', 'Georgia', 'GE,Georgia');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (82, 'DE', 'Germany', 'DE,Germany');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (83, 'GH', 'Ghana', 'GH,Ghana');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (84, 'GI', 'Gibraltar', 'GI,Gibraltar');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (85, 'GR', 'Greece', 'GR,Greece');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (86, 'GL', 'Greenland', 'GL,Greenland');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (87, 'GD', 'Grenada', 'GD,Grenada');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (88, 'GP', 'Guadeloupe', 'GP,Guadeloupe');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (89, 'GU', 'Guam', 'GU,Guam');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (90, 'GT', 'Guatemala', 'GT,Guatemala');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (91, 'GG', 'Guernsey', 'GG,Guernsey');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (92, 'GN', 'Guinea', 'GN,Guinea');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (93, 'GW', 'Guinea - Bissau', 'GW,Guinea - Bissau');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (94, 'GY', 'Guyana', 'GY,Guyana');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (95, 'HT', 'Haiti', 'HT,Haiti');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (96, 'HM', 'Heard and McDonald Islands', 'HM,Heard and McDonald Islands');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (97, 'VA', 'Holy See (Vatican City State)', 'VA,Holy See (Vatican City State)');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (98, 'HN', 'Honduras', 'HN,Honduras');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (99, 'HU', 'Hungary', 'HU,Hungary');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (100, 'IS', 'Iceland', 'IS,Iceland');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (101, 'IN', 'India', 'IN,India');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (102, 'ID', 'Indonesia', 'ID,Indonesia');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (103, 'IR', 'Iran, Islamic Republic of', 'IR,Iran, Islamic Republic of');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (104, 'IQ', 'Iraq', 'IQ,Iraq');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (105, 'IE', 'Ireland', 'IE,Ireland,Republic of Ireland');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (106, 'IM', 'Isle of Man', 'IM,Isle of Man');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (107, 'IL', 'Israel', 'IL,Israel');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (108, 'IT', 'Italy', 'IT,Italy');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (109, 'JM', 'Jamaica', 'JM,Jamaica');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (110, 'JP', 'Japan', 'JP,Japan,日本');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (111, 'JE', 'Jersey', 'JE,Jersey');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (112, 'JO', 'Jordan', 'JO,Jordan');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (113, 'KZ', 'Kazakhstan', 'KZ,Kazakhstan');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (114, 'KE', 'Kenya', 'KE,Kenya');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (115, 'KI', 'Kiribati', 'KI,Kiribati');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (116, 'KP', 'Korea (North)', 'KP,Korea (North),N.Korea');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (117, 'KR', 'Korea (South)', 'KR,Korea (South),S.Korea,韩国');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (118, 'KW', 'Kuwait', 'KW,Kuwait');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (119, 'KG', 'Kyrgyzstan', 'KG,Kyrgyzstan');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (120, 'LA', 'Lao PDR', 'LA,Lao PDR');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (121, 'LV', 'Latvia', 'LV,Latvia');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (122, 'LB', 'Lebanon', 'LB,Lebanon');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (123, 'LS', 'Lesotho', 'LS,Lesotho');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (124, 'LR', 'Liberia', 'LR,Liberia');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (125, 'LY', 'Libya', 'LY,Libya');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (126, 'LI', 'Liechtenstein', 'LI,Liechtenstein');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (127, 'LT', 'Lithuania', 'LT,Lithuania,Republic of Lithuania');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (128, 'LU', 'Luxembourg', 'LU,Luxembourg');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (130, 'MG', 'Madagascar', 'MG,Madagascar');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (131, 'MW', 'Malawi', 'MW,Malawi');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (132, 'MY', 'Malaysia', 'MY,Malaysia,马来西亚');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (133, 'MV', 'Maldives', 'MV,Maldives');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (134, 'ML', 'Mali', 'ML,Mali');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (135, 'MT', 'Malta', 'MT,Malta');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (136, 'MH', 'Marshall Islands', 'MH,Marshall Islands');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (137, 'MQ', 'Martinique', 'MQ,Martinique');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (138, 'MR', 'Mauritania', 'MR,Mauritania');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (139, 'MU', 'Mauritius', 'MU,Mauritius');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (140, 'YT', 'Mayotte', 'YT,Mayotte');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (141, 'MX', 'Mexico', 'MX,Mexico');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (142, 'FM', 'Micronesia, Federated States of', 'FM,Micronesia, Federated States of');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (143, 'MD', 'Moldova', 'MD,Moldova');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (144, 'MC', 'Monaco', 'MC,Monaco');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (145, 'MN', 'Mongolia', 'MN,Mongolia');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (146, 'ME', 'Montenegro', 'ME,Montenegro');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (147, 'MS', 'Montserrat', 'MS,Montserrat');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (148, 'MA', 'Morocco', 'MA,Morocco');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (149, 'MZ', 'Mozambique', 'MZ,Mozambique');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (150, 'MM', 'Myanmar', 'MM,Myanmar');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (151, 'NA', 'Namibia', 'NA,Namibia');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (152, 'NR', 'Nauru', 'NR,Nauru');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (153, 'NP', 'Nepal', 'NP,Nepal');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (154, 'NL', 'Netherlands', 'NL,Netherlands');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (155, 'AN', 'Netherlands Antilles', 'AN,Netherlands Antilles');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (156, 'NC', 'New Caledonia', 'NC,New Caledonia');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (157, 'NZ', 'New Zealand', 'NZ,New Zealand');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (158, 'NI', 'Nicaragua', 'NI,Nicaragua');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (159, 'NE', 'Niger', 'NE,Niger');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (160, 'NG', 'Nigeria', 'NG,Nigeria');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (161, 'NU', 'Niue', 'NU,Niue');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (162, 'NF', 'Norfolk Island', 'NF,Norfolk Island');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (163, 'MP', 'Northern Mariana Islands', 'MP,Northern Mariana Islands');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (164, 'NO', 'Norway', 'NO,Norway');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (165, 'OM', 'Oman', 'OM,Oman');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (166, 'PK', 'Pakistan', 'PK,Pakistan');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (167, 'PW', 'Palau', 'PW,Palau');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (168, 'PS', 'Palestinian Territory', 'PS,Palestinian Territory');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (169, 'PA', 'Panama', 'PA,Panama');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (170, 'PG', 'Papua New Guinea', 'PG,Papua New Guinea');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (171, 'PY', 'Paraguay', 'PY,Paraguay');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (172, 'PE', 'Peru', 'PE,Peru');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (173, 'PH', 'Philippines', 'PH,Philippines');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (174, 'PN', 'Pitcairn', 'PN,Pitcairn');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (175, 'PL', 'Poland', 'PL,Poland');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (176, 'PT', 'Portugal', 'PT,Portugal');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (177, 'PR', 'Puerto Rico', 'PR,Puerto Rico');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (178, 'QA', 'Qatar', 'QA,Qatar');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (179, 'RE', 'Réunion', 'RE,Réunion');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (180, 'RO', 'Romania', 'RO,Romania');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (181, 'RU', 'Russian Federation', 'RU,Russian Federation');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (182, 'RW', 'Rwanda', 'RW,Rwanda');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (183, 'BL', 'Saint Barthélemy', 'BL,Saint Barthélemy');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (184, 'SH', 'Saint Helena', 'SH,Saint Helena');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (185, 'KN', 'Saint Kitts and Nevis', 'KN,Saint Kitts and Nevis');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (186, 'LC', 'Saint Lucia', 'LC,Saint Lucia');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (187, 'MF', 'Saint - Martin (French part)', 'MF,Saint - Martin (French part)');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (188, 'PM', 'Saint Pierre and Miquelon', 'PM,Saint Pierre and Miquelon');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (189, 'VC', 'Saint Vincent and the Grenadines', 'VC,Saint Vincent and the Grenadines');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (190, 'WS', 'Samoa', 'WS,Samoa');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (191, 'SM', 'San Marino', 'SM,San Marino');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (192, 'ST', 'Sao Tome and Principe', 'ST,Sao Tome and Principe');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (193, 'SA', 'Saudi Arabia', 'SA,Saudi Arabia');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (194, 'SN', 'Senegal', 'SN,Senegal');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (195, 'RS', 'Serbia', 'RS,Serbia');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (196, 'SC', 'Seychelles', 'SC,Seychelles');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (197, 'SL', 'Sierra Leone', 'SL,Sierra Leone');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (198, 'SG', 'Singapore', 'SG,Singapore,新加坡');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (199, 'SK', 'Slovakia', 'SK,Slovakia');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (200, 'SI', 'Slovenia', 'SI,Slovenia');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (201, 'SB', 'Solomon Islands', 'SB,Solomon Islands');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (202, 'SO', 'Somalia', 'SO,Somalia');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (203, 'ZA', 'South Africa', 'ZA,South Africa');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (204, 'SS', 'South Sudan', 'SS,South Sudan');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (205, 'ES', 'Spain', 'ES,Spain,Espana');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (206, 'LK', 'Sri Lanka', 'LK,Sri Lanka');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (207, 'SD', 'Sudan', 'SD,Sudan');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (208, 'SR', 'Suriname', 'SR,Suriname');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (209, 'SJ', 'Svalbard and Jan Mayen', 'SJ,Svalbard and Jan Mayen');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (210, 'SZ', 'Swaziland', 'SZ,Swaziland');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (211, 'SE', 'Sweden', 'SE,Sweden');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (212, 'CH', 'Switzerland', 'CH,Switzerland');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (213, 'SY', 'Syrian Arab Republic', 'SY,Syrian Arab Republic');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (214, 'TW', 'Taiwan, Province of China', 'TW,Taiwan, Province of China,Taiwan (China)');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (215, 'TJ', 'Tajikistan', 'TJ,Tajikistan');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (216, 'TZ', 'Tanzania', 'TZ,Tanzania');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (217, 'TH', 'Thailand', 'TH,Thailand,泰国');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (218, 'TL', 'Timor - Leste', 'TL,Timor - Leste');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (219, 'TG', 'Togo', 'TG,Togo');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (220, 'TK', 'Tokelau', 'TK,Tokelau');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (221, 'TO', 'Tonga', 'TO,Tonga');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (222, 'TT', 'Trinidad and Tobago', 'TT,Trinidad and Tobago');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (223, 'TN', 'Tunisia', 'TN,Tunisia');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (224, 'TR', 'Turkey', 'TR,Turkey');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (225, 'TM', 'Turkmenistan', 'TM,Turkmenistan');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (226, 'TC', 'Turks and Caicos Islands', 'TC,Turks and Caicos Islands');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (227, 'TV', 'Tuvalu', 'TV,Tuvalu');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (228, 'UG', 'Uganda', 'UG,Uganda');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (229, 'UA', 'Ukraine', 'UA,Ukraine');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (230, 'AE', 'United Arab Emirates', 'AE,United Arab Emirates');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (231, 'GB', 'United Kingdom', 'GB,United Kingdom,England');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (232, 'US', 'United States', 'US,United States,USA,U.S.A');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (233, 'UY', 'Uruguay', 'UY,Uruguay');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (234, 'UZ', 'Uzbekistan', 'UZ,Uzbekistan');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (235, 'VU', 'Vanuatu', 'VU,Vanuatu');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (236, 'VA', 'Vatican City State (Holy See)', 'VA,Vatican City State (Holy See)');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (237, 'VE', 'Venezuela', 'VE,Venezuela');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (238, 'VN', 'Vietnam', 'VN,Vietnam');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (239, 'VI', 'Virgin Islands (U.S.)', 'VI,Virgin Islands (U.S.)');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (240, 'WF', 'Wallis and Futuna', 'WF,Wallis and Futuna');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (241, 'EH', 'Western Sahara', 'EH,Western Sahara');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (242, 'YE', 'Yemen', 'YE,Yemen');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (243, 'ZM', 'Zambia', 'ZM,Zambia');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (244, 'ZW', 'Zimbabwe', 'ZW,Zimbabwe');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (245, 'HK', 'Hong Kong', 'HK,Hong Kong,Hong Kong (China),香港(中华人民共和国)');
INSERT INTO `country` (`id`, `country_code`, `country_name`, `alias`) VALUES (246, 'MO', 'Macao', 'MO,Macao,Macau (China),澳门(中华人民共和国)');
