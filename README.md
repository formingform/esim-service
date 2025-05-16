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

```  

### 为接入方准备api key / api secret

- TopWallet

 TopWallet是我们的服务接入方，openApi是为了，dev是本地模拟TopWallet用户来测试esim充值用。
 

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


