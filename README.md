# esim-topup-service（esim充值服务）



一、本项目提供API接入服务,可以给TopWallet用户提供esim充值服务。

二、本项目会需要在PlatON链上部署相关的充值智能合约

三、本项目会监听链上充值合约的业务事件

四、最终的esim充值服务，是有合作方提供的。本服务会调用提供商的API接口，来为用户提供查询支持国家/esim充值套餐/esim充值下单/查询结果等操作

五、根据esim充值的最终结果，本服务会调用充值合约进行结算，或者退款

六、最初的esim充值请求发起方，如果提供了回调接口，本服务会在有了最终结果时，回调通知发起方

七、部署的智能合约，需要一个manager角色的账户，可以用yml中esim-topup系统内置的钱包账户

## TopWallet接入流程
1. 有esim-topup service分配 api-key / api-secret (可以生成两个UUID)
2. 钱包签名EIP-3009的receiveAuthorization，以及待签名数据的SHA-3摘要(KECCAK-256算法)
3. 调用esim-topup api
4. 有esim-topup系统内置钱包发起esim充值合约的调用

## 交易所接入流程
1. 虽然目前没有交易所接入的需求，但是本服务也可以支持交易所接入

##  接入的费用
TopWallet/交易所接入后，交易上链的LAT费用都有esim-topup服务负担。接入方，只需要负责esim套餐费。


## 接口说明
参考 [接口文档](./docs/esim-topup接口文档.md)

或通过配置application.yml中如下参数，来允许访问在线文档，访问的路径是：http://host:port/esim-topup-service/swagger-ui/index.html
```yaml
# 是否提供API DOC文档访问
swagger3:
  enable: true
```

## 编译
JDK version: 17.0+

命令行：./gradlew.bat -x test clean build

目标文件：essim-api/build/libs/esim-api.jar


## 部署准备：

### KMS的准备(由运营人员，在KMS的控制台操作)

- 为esim-topup服务创建一对 AccessKey ID /AccessKey Secret。需配置到esim-topup的yml配置文件中，作为系统内置账户，需要承担发送充值交易、结算交易、退款交易上链时的LAT手续费,因此，需要预先充值LAT。


```json

# kms配置
kms:
  config:
    access_key_id: "3a3a239779024ff8bb961962820e5151"
    access_key_secret: "Ki86pRHpdjnjTyoIfQIjCwXLeji9pV0WMfyfNPPNBK8="
    # kms host
    host: http://10.2.8.108:8080F
    # KMS签名接口地址
    sign_path: /api/v1/keys/{key_id}/sign
    account_list:
      # esim-topup系统内置账户
      - name: system
        # keyId
        key-id: 2uZdsy0r7Pjxkj0sYqyGEVExUCg
        # 地址
        address: "0xc9e9a0ebc9237b77d52936a66bf95d43acf8bb00"

```  

### 为接入方准备api key / api secret

- TopWallet

 TopWallet是我们的服务接入方
 

- openApi
  openApi需要回调esim服务，推送相关数据，因此也算是个接入方。


为这两个接入方，各生成一对api-key/api-secret，并配置到 ./doc/esim-topup-service-v1.0.0-all-init.sql中的初始化脚本的app_config表中。
</br>

生成api-key/api-secret 需要满足的条件是：
</br>
每个接入的api-key/api-secret都是唯一的，因此可以用随机数/随机字符串/RAS公私钥等方式来生成，简单的话就是UUID。建议api-key 32个字符，api-secret 64个字符。


### 为esim-topup的yml配置文件中的敏感信息准备一个加密密码
在yml配置文件中，比如数据库链接密码，或者上面提到的KMS配置中的AccessKey Secret等，可以用JASYPT命令行工具加密后，再配置到yml文件中。
这里需要记住这个加密密码，后面在启动esim-topup服务时，需要输入。

### 其他的配置
请参考application.yml中的具体说明



## 部署
- 执行 docs/esim-topup-service-v1.0.0-all.sql
- 执行 docs/esim-topup-service-v1.0.0-all-init.sql
- copy发布目录的 docs/manage.sh到esim-topup服务部署目录
- copy发布目录的 esim-api.jar到esim-topup服务部署目录
- copy发布目录的 applicaton.yml到esim-topup服务部署目录的子目录config/application-prod.yml
- 修改config/application-prod.yml中的各配置项
- 执行 ./manage.sh prod start，并按提示输入JASYPT加密密码



## TopWallet模拟测试
### 总体步骤
- 备接口参数（包括header参数）
  
1. 按照接口文档中具体接口，组成待摘要的原始数据，比如：${apikey}${nonce}${timestamp}

2. 用docs/sign-tool.jar这个小工具，对接口原始数据用hmac256算法计算摘要，作为header中signature的值

 
- 调用接口(以getCountry接口为例)
```shell
curl http://192.168.16.109:40020/esim-topup-service/esim/getCountry -XPOST -H "Content-Type:application/json" -H "api-key:0x_api_key" -H "nonce:13" -H "timestamp:1741766198587" -H "signature: 0x7002e8e6fc4b10b2681c0edc29814bae9435bcf196fd8d7de092225160e1c162" 

```
### 如果测试下单接口，接口数据中需要一个签名，作为授权给esim充值合约调用EIP-3009合约的transferWithAuthorization(...)方法的调用数据
1. 按时间情况，准备transferWithAuthorization(...)方法中需要的参数
2. 用docs/sign-tool.jar这个小工具，准备授权数据

- 调用接口(以getCountry接口为例)
```shell
curl http://192.168.16.109:40020/esim-topup-service/esim/order/create -XPOST -d '{
  "country_iso": "CN",
  "receive_authorization": "0x000000000000000000000000d4ca549fcdd2430c0c93134cd0d7cd8424fa7e05000000000000000000000000954879cc1b0c9731ae1b8305a1a0f9155cfaa69e00000000000000000000000000000000000000000000000000000000058b114000000000000000000000000000000000000000000000000000000196d721e16000000000000000000000000000000000000000000000000000000196d72b0920f7aa0b06d4e2b956512e8eec67e554a60323d38e565b465b2cd85db53668cbb5000000000000000000000000000000000000000000000000000000000000001b10d6d86d7e36b07654b038e3390512c3eeed6987572e9758b940f8cb2cfaddf01d229276e17299c9bbd28f6afd668a644268b0afed6bbc7cf7bbe442c292e9e9",
  "variant_list": [
    {
      "variant_code": "93c398f7-735d-4b37-8c54-9278292c29a3",
      "quantity": 1
    }
  ]
}'

-H "Content-Type:application/json" -H "api-key:0x_api_key" -H "nonce:13" -H "timestamp:1741766198587" -H "signature: 0x7002e8e6fc4b10b2681c0edc29814bae9435bcf196fd8d7de092225160e1c162" 

```

### 小工具sign-tool使用方法

进入工具所在路径

#### 对消息用hmac256算法计算摘要
java -cp ./sign-tool.jar platon.common.tools.SignTool hmac256 --key 35e1fa3a92533aa251bf2588b0ead910acbae22a7b3d2d2ce21ed0f82aa62e0a --message test

结果：

7002e8e6fc4b10b2681c0edc29814bae9435bcf196fd8d7de092225160e1c162

其中：

- --key 35e1fa3a92533aa251bf2588b0ead910acbae22a7b3d2d2ce21ed0f82aa62e0a

这个摘要key，一般是指接入方的api-key

- --message test

这个message需要参考接口文档，需要调用哪个接口，就按那个接口的规范，组成待摘要的数据


#### 对实现EIP-3009协议的合约的transferWithAuthorization(...)方法，进行签名，以便其他合约用此签名调用EIP-3009的transferWithAuthorization(...)方法
java -cp ./sign-tool.jar platon.common.tools.SignTool eip3009 --isPlaton true --private 93054438409200907033496997450434703692907768010865446243996371515953236378607 --contract 0x954879cC1b0C9731ae1B8305A1a0F9155CFaa69E  --amount 93000000 --validAfter 1747366044000  --validBefore 1747366644000

结果：

0x000000000000000000000000d4ca549fcdd2430c0c93134cd0d7cd8424fa7e05000000000000000000000000954879cc1b0c9731ae1b8305a1a0f9155cfaa69e00000000000000000000000000000000000000000000000000000000058b114000000000000000000000000000000000000000000000000000000196d721e16000000000000000000000000000000000000000000000000000000196d72b09200a0d189f5350f855e71771a6a674af1b88ac2245a2e1df51ee51e960ca88c9ad000000000000000000000000000000000000000000000000000000000000001c774b32ec3adbf704799ed40543ca83cfa8382b38c1cdfa3e1c649fe389e87df31993e421a8ec33f0e77aaec3e666ce652781610075a21f4dbc1ec93c6f796d2b

其中：
- --isPlaton true
表示是PlatON主网，如果是开发网，则是false

- --private 709fc72483926e589e92e80410ff5630c1cdbae3c9f9855bbf6b17b67ac45eec

表示此私钥做的授权签名，私钥是16进制字符串

- --contract 0xC01b812734F6E662b7bAFdfbfA86e643FF2b49C7

表示授权给此合约(指链上的esim合约地址)

- --amount 93000000

表示授权转账数量是：93000000

- --validAfter 1747366044000

表示授权的有效起始时间戳（2025-05-16 11:27:24）

- --validBefore 1747366644000

表示授权的有效结束时间戳（2025-05-16 11:37:24）