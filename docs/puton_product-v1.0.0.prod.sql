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

-- 初始化商品临售价格（生产环境)
insert into temp(`origin_variant_code`, `retail_price`) values ('3d376bb1-535b-4a66-9a41-9a85971567c9', 1.29  );
insert into temp(`origin_variant_code`, `retail_price`) values ('182f298a-e719-44bd-9604-6ce0203ef293', 1.90  );
insert into temp(`origin_variant_code`, `retail_price`) values ('17962259-86c7-4cfd-a4f7-4629336e9ea9', 2.90  );
insert into temp(`origin_variant_code`, `retail_price`) values ('cdb16f0d-584e-48a5-b93d-9079e0973715', 3.90  );
insert into temp(`origin_variant_code`, `retail_price`) values ('aed290ab-72c4-4a5d-982e-bb17c7d01060', 4.90  );
insert into temp(`origin_variant_code`, `retail_price`) values ('b88d3931-4da8-4660-98cc-ee5d140cd16d', 5.90  );
insert into temp(`origin_variant_code`, `retail_price`) values ('ec96fcd7-e7cb-453b-a617-58aefb2700d6', 6.90  );
insert into temp(`origin_variant_code`, `retail_price`) values ('162288c5-7c39-414d-b763-cad6c73d44e0', 7.90  );
insert into temp(`origin_variant_code`, `retail_price`) values ('14b04fd3-6f2b-4dcd-a5bc-1726074de107', 8.90  );
insert into temp(`origin_variant_code`, `retail_price`) values ('d78f5ee1-739e-4f19-a150-82a7894a1e24', 9.90  );
insert into temp(`origin_variant_code`, `retail_price`) values ('7f35adb7-f827-4427-9eaf-78eff1f63af9', 11.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('5756696e-b9f8-4078-86cd-576b6d340fc8', 13.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('a8d7936b-8057-4885-9412-3eb59f814615', 2.90  );
insert into temp(`origin_variant_code`, `retail_price`) values ('02dfb3d4-7944-4a7b-a64d-475c1b1591ef', 3.90  );
insert into temp(`origin_variant_code`, `retail_price`) values ('820f5de5-8a06-4793-b7c5-4b620f122e8f', 4.90  );
insert into temp(`origin_variant_code`, `retail_price`) values ('0614a223-0ccc-4423-9e37-127a9f39b2fe', 5.90  );
insert into temp(`origin_variant_code`, `retail_price`) values ('934746e7-9c3d-44eb-9b7d-a55dae0086af', 6.90  );
insert into temp(`origin_variant_code`, `retail_price`) values ('21930abe-15b0-441d-b805-abf64a2642e9', 8.90  );
insert into temp(`origin_variant_code`, `retail_price`) values ('baa95b39-513f-4175-9c35-564c4b899ebc', 9.90  );
insert into temp(`origin_variant_code`, `retail_price`) values ('d126e8ef-6d76-4d31-97b7-9f561db8334e', 10.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('b14dd97d-4eab-4588-80d0-9a4ff5165a75', 12.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('a1beaa8c-5680-4762-a9db-dea06db1e895', 14.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('035301f3-ef1f-4582-a9c1-4b1aa6dcbd4a', 17.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('9dcee142-39b9-4bf1-a295-158f3a4b10a8', 20.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('a92979d1-1472-4d6c-8af8-c918ab2efa61', 2.90  );
insert into temp(`origin_variant_code`, `retail_price`) values ('edbb3232-21ce-498c-876c-0a5d9f214a61', 4.90  );
insert into temp(`origin_variant_code`, `retail_price`) values ('48f2d4fb-d412-41ae-954b-0bbee62e9574', 6.90  );
insert into temp(`origin_variant_code`, `retail_price`) values ('67a9427d-60fc-40d5-b5f2-908ffc08644d', 8.90  );
insert into temp(`origin_variant_code`, `retail_price`) values ('7931d90e-e06b-4ef8-9234-ce1e7b674670', 10.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('808a1742-3042-4741-85b5-31972659db85', 12.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('bab6925d-86cf-468f-aa48-e7998ebab6d0', 14.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('54383f0d-988b-402e-b2f1-36e08f5b4666', 16.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('388db335-9f6e-410f-af55-73e70efecd3a', 18.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('b31c3189-bf60-4640-b682-966f178d55c3', 20.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('6cb6d316-e738-4b7d-bdf0-d906a42c65dd', 24.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('2b4b0d11-0966-422a-b009-e90261bbd2c2', 30.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('1facc41d-7409-4807-aa21-fd48596107fc', 14.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('ac395ad6-b21d-41e8-bbef-e4cb4990afb3', 16.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('d360b745-8b9d-44cf-a6c0-ab2ac3f2ba2c', 18.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('8fb299d5-d22c-4fa3-b532-62eec3cc564c', 20.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('85d13870-1a2b-48a3-93ba-62e8903845d3', 23.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('6c888dcb-b14e-4a93-95d7-28a531594163', 25.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('9b0b7fba-6f05-4216-b65e-4189ea966275', 28.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('84c1db0c-452d-4c52-859b-9f3623f76f68', 31.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('9eba4b2e-e4bf-4751-b513-e4be321a4d82', 34.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('8e635186-cac2-41ad-a071-015f8dc2c105', 37.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('2f3ce804-4326-4ee0-922e-7c95637d4f3a', 42.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('8a821b54-bba9-4ef5-bd89-d1c599464a8a', 49.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('5b17223b-d9a7-44c0-82a1-ef894a83e913', 5.90  );
insert into temp(`origin_variant_code`, `retail_price`) values ('13d06a97-0e9c-4c76-b715-377df18d4711', 9.90  );
insert into temp(`origin_variant_code`, `retail_price`) values ('f3910ae4-5331-4e46-ad33-5446822c0df6', 13.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('f4e46af1-53c6-40b5-92ca-0aedf5f37408', 17.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('26397256-4562-4fb7-8a61-a7b00e928e04', 21.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('0c012508-8b61-4864-bfd1-54071bd47d92', 25.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('8be11193-dd0a-4b31-84ba-a1966bed0825', 29.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('892925c9-3cfa-483c-aa11-1582ddf1ee9a', 33.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('0e965639-eabf-4c7f-9117-1d3714cf1b95', 37.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('be450605-c677-4b85-a8af-a352099b6560', 41.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('fc1d3b0f-b581-49c3-b26a-6380e3769539', 45.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('d5ebe2aa-b10e-40fd-856c-3d3f5c572893', 49.90 );
insert into temp(`origin_variant_code`, `retail_price`) values ('c71df0ce-3601-429e-83fc-7a80f9588fe5', 62.90 );

insert into temp(`origin_variant_code`, `retail_price`) values ('692a8d4b-d6b4-4453-9d67-1eabe8c7eb67', 11.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('1d820f0a-b9f5-4bec-8736-626bf4a07bbb', 12.2 );
insert into temp(`origin_variant_code`, `retail_price`) values ('6cf8a480-d30c-48d7-b239-a0bc1ed5309f', 20.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('ba06591c-bfc9-42ef-887a-a1920cfdfc87', 23.5 );
insert into temp(`origin_variant_code`, `retail_price`) values ('1e2ea989-3c3c-4dcd-9aa2-64ae6ac0478c', 6.5 );
insert into temp(`origin_variant_code`, `retail_price`) values ('aad68c7a-52bf-41cc-b96b-08f1db169769', 6.9 );
insert into temp(`origin_variant_code`, `retail_price`) values ('b9db6a6a-cddb-469a-a429-a794704dc1d4', 17.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('fbbb92d4-b07a-411e-89c8-ef3d96b7003e', 22.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('15cb59c4-0596-482a-aa31-40198a2442ba', 29.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('1125bfcf-9424-4787-9357-1982930d4921', 35.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('7ba98f74-4683-4c88-9898-30186990c8a0', 6.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('32e64c80-718d-4653-b5f7-a5b60d514217', 7.4 );
insert into temp(`origin_variant_code`, `retail_price`) values ('79f57d85-84f8-4a7e-9c8b-df5b3d94a3f5', 9.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('063763fe-d21b-4dc3-9c48-d33d8a4fb2f7', 11.5 );
insert into temp(`origin_variant_code`, `retail_price`) values ('b3139828-8e52-44d3-bf78-dfc2e036ea6b', 16.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('69646169-36ef-4984-bb5d-07ef3cb04620', 21.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('5e856d6b-ed93-4ecd-be45-2e860ef49884', 29.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('ffccd464-a918-41d4-84c5-4581beba584c', 35.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('89ae620f-7adc-4495-b319-671d061125d3', 5.2 );
insert into temp(`origin_variant_code`, `retail_price`) values ('6503d4ff-704f-4231-b584-1425faf916fc', 7.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('1ac7d047-2483-4598-8ca1-a31716e18957', 9.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('945a4a19-725d-4af2-9447-cfc9c5bb3d80', 11.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('b639e403-d701-4874-8fdd-a73fa86ce499', 12.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('e0cbbcf7-488e-46e5-a626-991878959ee6', 15.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('41474f74-bce9-45f3-ac12-23c1644a6d4c', 22.5 );
insert into temp(`origin_variant_code`, `retail_price`) values ('fc20e015-8a9c-45ba-a006-a72f46b0b70e', 27.5 );
insert into temp(`origin_variant_code`, `retail_price`) values ('eb1bb7eb-3cde-423d-a53b-a25dcf18e238', 4.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('a97c0770-39c3-4404-9d7f-6c7ce63ea49c', 5.5 );
insert into temp(`origin_variant_code`, `retail_price`) values ('d29589c0-028c-44ce-b114-3cd32c9871f7', 6.5 );
insert into temp(`origin_variant_code`, `retail_price`) values ('9fb6617e-9198-43ec-92d1-2dae2f2eeb88', 8.5 );
insert into temp(`origin_variant_code`, `retail_price`) values ('d766de31-76ff-41e7-9f26-0b60c5c63400', 11.5 );
insert into temp(`origin_variant_code`, `retail_price`) values ('d4122950-8b34-40c3-80f1-ea2650a34ce2', 13.5 );
insert into temp(`origin_variant_code`, `retail_price`) values ('05ecda23-4440-4978-8184-e4dfe23114a0', 22.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('efef5976-9c60-42ca-973f-ad9511ae6555', 23.9 );
insert into temp(`origin_variant_code`, `retail_price`) values ('f4c25cc8-e3c0-49f3-b532-35797cc4a9c0', 4.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('7dc01d1c-07f1-4a22-aaf9-6472b40424d5', 5.2 );
insert into temp(`origin_variant_code`, `retail_price`) values ('e0c61ecd-9873-4e73-b692-5c66bbc02429', 5.8 );
insert into temp(`origin_variant_code`, `retail_price`) values ('a17aa28c-34c5-4a80-ba30-1eb409956aa5', 8.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('e13c2b2a-b058-48d1-8a62-644d31d049ff', 12.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('9913f063-a076-4392-a97a-2ded310ffb51', 16.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('52f1fca0-e36e-41d2-9664-40f49b9aadd8', 19.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('7c7a7b15-3d2a-488c-8c30-feeeddd32530', 23.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('9c98b51c-5b0d-4917-bb62-fd50739ae458', 6.2 );
insert into temp(`origin_variant_code`, `retail_price`) values ('1be03783-39e5-479d-aad5-684d88095422', 7.3 );
insert into temp(`origin_variant_code`, `retail_price`) values ('0452dc98-9131-454e-855a-54ffa555d5ae', 8.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('a240d9de-0725-49d6-9df4-3f06b75545c1', 10.3 );
insert into temp(`origin_variant_code`, `retail_price`) values ('1a3b9063-e474-4830-9799-11a5f133a873', 9.6 );
insert into temp(`origin_variant_code`, `retail_price`) values ('f2d06d06-c7c0-4986-bee7-6a92a5460422', 12.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('2643a3c6-e026-4387-a201-5f0c18841f5e', 16.4 );
insert into temp(`origin_variant_code`, `retail_price`) values ('1ad56528-a938-47ea-9b42-afa8d9d8a48c', 19.5 );
insert into temp(`origin_variant_code`, `retail_price`) values ('a18126e7-b124-46ec-ac97-210178258906', 3.4 );
insert into temp(`origin_variant_code`, `retail_price`) values ('0e7f8f72-9a17-46c5-acec-679b6a0a2705', 4.8 );
insert into temp(`origin_variant_code`, `retail_price`) values ('8ebcb619-3a2f-4fdb-b11f-61ce14d229e7', 5.5 );
insert into temp(`origin_variant_code`, `retail_price`) values ('e0b1e497-8f1d-4b26-9519-d8a461cf896e', 7.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('31d0c183-274c-48ee-bcc7-d3bfd00b6462', 32.5 );
insert into temp(`origin_variant_code`, `retail_price`) values ('4ebf3d6e-8c96-48c8-ac33-fa94fe15dad6', 37.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('1853cd7e-b238-4d67-9f7f-adc5e9714859', 17.5 );
insert into temp(`origin_variant_code`, `retail_price`) values ('8ed7e2a5-51c9-4199-a0eb-0cd5fc158dee', 19.5 );
insert into temp(`origin_variant_code`, `retail_price`) values ('521b9109-f5c3-4e2e-8ce5-0157bf08cd79', 11.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('3724db2f-0d21-49cb-8d77-ba0886077bf2', 14.5 );
insert into temp(`origin_variant_code`, `retail_price`) values ('1e853a69-dfd3-48aa-afa1-81fcfd301cc6', 18.5 );
insert into temp(`origin_variant_code`, `retail_price`) values ('451ddf1a-900d-463c-a74a-d989de4d719a', 24.5 );
insert into temp(`origin_variant_code`, `retail_price`) values ('b816e1b5-a3a4-498f-82d2-11737d441426', 4.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('c6565380-498f-4a7d-8e4e-0aa740ac7ca5', 5.5 );
insert into temp(`origin_variant_code`, `retail_price`) values ('8c5ddbe8-e902-4a4d-9db6-ed5d1d4eba9d', 6.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('6e6d4012-26e3-4fab-9197-60ab3e12540b', 8.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('31aa1a6f-f2f9-465a-bc59-6df57cce3ecf', 14.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('1f8856c1-e0b0-437a-8b63-b2127ea9dbf3', 16.5 );
insert into temp(`origin_variant_code`, `retail_price`) values ('6b8a463b-4939-4917-ab74-4c63e7f3be36', 24.5 );
insert into temp(`origin_variant_code`, `retail_price`) values ('5df72f35-a54e-4879-b327-220b4d02c381', 28.5 );
insert into temp(`origin_variant_code`, `retail_price`) values ('73558f57-6ed5-43b5-a9e8-ad6ae341e954', 5.2 );
insert into temp(`origin_variant_code`, `retail_price`) values ('d890e61c-9305-4ca1-9c98-0f6aa2064b82', 6.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('371fb7e3-632a-43c3-abd2-5daadf1f2b78', 7.5 );
insert into temp(`origin_variant_code`, `retail_price`) values ('b5a12fb5-d9ed-4d6e-8f51-ea703f5238eb', 9.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('4bec2e84-1710-443c-b891-f02726e63f10', 9.5 );
insert into temp(`origin_variant_code`, `retail_price`) values ('dc08a52a-07a4-47a2-b8f2-787782589399', 12.5 );
insert into temp(`origin_variant_code`, `retail_price`) values ('045b674b-b283-4a6b-bc0d-2f3f157cdb9d', 17.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('212909ed-7e69-4847-a675-3d8fd36ffe9e', 21.3 );
insert into temp(`origin_variant_code`, `retail_price`) values ('4d24b35e-af86-45b5-ab65-b5d75a245fed', 4.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('aba7e6df-dbb9-44ca-8a58-cac4465dcb6b', 5.0 );
insert into temp(`origin_variant_code`, `retail_price`) values ('3fd20d39-88e6-4c32-ae5b-904ae7672ab0', 5.6 );
insert into temp(`origin_variant_code`, `retail_price`) values ('4faff367-415b-464b-9c35-96035433080b', 7.0 );

# merchant_id：预先生成的商户id
-- 上架商户的商品
insert into merchant_product (merchant_id, product_id, product_type, retail_price, off_shelve)
select 'eip3009_kHxy1m', em.id, 'esim', t.retail_price, false
from esim_product em
join temp t on em.origin_variant_code = t.origin_variant_code;


--  删除临时库
DROP TABLE IF EXISTS `temp`;