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


## 本地模拟测试
不管是生产环境还是开发测试环境，如果需要本地模拟测试esim充值，参考mobile topup充值中的交易所接入，我们通过配置一个测试用KMS账户：dev，来模拟TopWallet用户，在收到充值请求后，签署EIP-3009授权转账的签名。

## 部署准备：

### KMS的准备(由运营人员，在KMS的控制台操作)
esim-topup需要访问KMS服务，因此：
1. 为esim-topup服务创建一对 AccessKey ID /AccessKey Secret。需配置到esim-topup的yml配置文件中
2. 为esim-topup服务创建2对KMS账户，用于esim-topup服务的系统内置账户。需要配置到esim-topup的yml配置文件中（，否则，不需要配置）。涉及到的配置项目参考：
```json

# kms配置
kms:
  config:
    access_key_id: "3a3a239779024ff8bb961962820e5151"
    access_key_secret: "Ki86pRHpdjnjTyoIfQIjCwXLeji9pV0WMfyfNPPNBK8="
    # kms host
    host: http://10.2.8.108:8080
    # KMS签名接口地址
    sign_path: /api/v1/keys/{key_id}/sign
    account_list:
      # esim-topup系统内置账户
      - name: system
        # keyId
        key-id: 2uZdsy0r7Pjxkj0sYqyGEVExUCg
        # 地址
        address: "0xc9e9a0ebc9237b77d52936a66bf95d43acf8bb00"
      # dev 的账户（本地模拟测试用）
      - name: dev
        # KeyId
        key-id: 2uZdqE0QmXy1PVXDqCLros8yAmz
        # 地址
        address: "0x82b935a78ed0b85949f146be984c48cde3acdd52"
```  
其中:
- esim-topup系统内置账户，需要承担发送充值交易、结算交易、退款交易上链时的LAT手续费,因此，需要预先充值LAT。
- 如果配置了本地模拟测试用dev账户，则需要先充值USDT。



### 为接入方准备api key / api secret
目前，如果需要本地模拟测试esim充值，则有3个接入方：TopWallet，openApi，和dev；否则，只有2个接入方：TopWallet，openApi。
</br>

其中，TopWallet是我们的服务接入方，openApi是为了接受推送数据，dev是本地模拟TopWallet用户来测试esim充值用。
</br>

为每个接入方，生成一对api-key/api-secret，并配置到 ./doc/esim-topup-service-v1.0.0-all-init.sql中的初始化脚本的app_config表中。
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

## 本地模拟测试具体方法
开发测试需要配置dev接入方，由于需要对请求参数做HmacSHA256签名，因此doc文档中提供一个小工具：docs/hmac-cmd-tool.jar（hmac-cmd-tool.jar的执行，也需要JDK 17+）。使用方法：
1. 首先需要知道分配给dev接入方的api key / api secret。
2. 然后根据接口文档中的说明，把需要签名的请求参数准备好，比如：request data = ${apikey}${nonce}${timestamp}
3. 进入 hmac-cmd-tool.jar所在目录，执行：java -cp ./hmac-cmd-tool.jar platon.common.HmacCmdTool -K '${api secret}' -M '${request data}'，就得到了请求参数的签名(注意命令行参数K/M的值，需要用单引号，或者双引号包括起来)，把此签名作为CURL命令中的header参数signature的值，如：
 
```shell
curl http://192.168.16.109:40020/esim-topup-service/esim/order/create -XPOST -d '{
"country_iso": "CN",
"variant_list": [{
"quantity": 1,
"variant_code": "93c398f7-735d-4b37-8c54-9278292c29a3, 93c398f7-735d-4b37-8c54-9278292c29a3"
}]
}'  -H "Content-Type:application/json" -H "api-key:0x_api_key" -H "nonce:13" -H "timestamp:1741766198587" -H "signature: 0x7002e8e6fc4b10b2681c0edc29814bae9435bcf196fd8d7de092225160e1c162" 

```

