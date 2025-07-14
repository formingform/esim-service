# esim-topup-service（esim充值服务）

一、本项目提供API接入服务,可以给TopWallet用户提供esim充值服务。

二、本项目会需要在PlatON链上部署相关的充值智能合约

三、本项目会监听链上充值合约的业务事件

四、最终的esim充值服务，是有合作方提供的。本服务会调用提供商的API接口，来为用户提供查询支持国家/esim充值套餐/esim充值下单/查询结果等操作

五、根据esim充值的最终结果，本服务会调用充值合约进行结算，或者退款

六、最初的esim充值请求发起方，如果提供了回调接口，本服务会在有了最终结果时，回调通知发起方

七、部署的智能合约，需要一个manager角色的账户，可以用yml中esim-topup系统内置的钱包账户

## 商户接入准备
1. 商户生成一对RSA密钥（2048位），并把公钥提供给esim服务。（base64编码）
2. 从esim服务索要一个RAS公钥（base64编码）

##  商户接入的费用
商户接入接入后，发生的上链费用都有esim服务负担。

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

目标文件：esim-api/build/libs/esim-api.jar




## 部署准备：

### 系统内账户概览

![account_map.png](account_map.png)

### 收款人账号准备

准备一个收款人账号，订单的收入，将转入此账号。此账号需配置在application.yml(order_settle_recipient) 和 充值合约中。

### 准备一个DES加密用密码，长度必须是8个字符，后续涉及的DES密码，都是同一个

###  KMS的准备(由运营人员，在KMS的控制台操作)
 esim服务需要接入KMS服务，申请访问KMS RPC服务的AccessKey ID /AccessKey Secret

  - 系统内置账户

    1. esim服务系统内置账户，需要承担发送充值交易、结算交易、退款交易上链时的LAT手续费,因此，需要预先充值LAT

    为esim服务申请一个或多个内部账户，记录下：kms key id 和 账户地址。通过修改esim-topup-service-v1.0.0-all-init.sql，存放到kms_account表中.

    2. 这些内置账户，需要配置到充值合约的manager里，因为只有manager的账户才能调用充值合约的结算/退款方法。

在docs/esim-topup-service-v1.0.0-all-init.sql中配置 kms_account表记录。
  
  - 预付费商户账户
    预付费商户接入后，需要在此预付费账户上预存USDC/USDT，不同TOKEN预存到同一个账户地址。后续通过管理接口，配置到merchant_prepay_account表


###  供应商相关（目前只有OPEN API)
#### 供应商提供给esim服务一对access id /access key
   此access id/ access key，是esim服务访问供应商接口需要的。系统启动后，通过调用管理接口，完成初始化供应商。

#### 为供应商准备一对access id /access key
   此access id/ access key 是作为供应商访问esim服务准备的。
   系统启动后，在通过调用管理接口，完成初始化供应商后，将会得到供应商回调的access id / access key，把此信息通知供应商。
#### 为供应商提供esim服务的回调接口地址: https://host:port/esim-topup-service/esim/sync
   此回调地址是供应商主动推送数据给esim时需要，需要通知供应商
### 获取供应商出口IP
   此IP，可以配置到esim服务的nginx的IP白名单


#### 准备服务配置文件，修改发布文件：scripts/deploy/application-prod.yml
  - 修改数据库相关信息（数据库访问密码，用sign_tool加密后，配置到yml中
  - 修改服务端口
  - 修改KMS配置（用sing_tool加密AccessKey Secret后，配置到yml中）

#### 准备数据库脚本：修改发布文件：docs/esim-topup-servi ce-v1.0.0-all.sql
  - 修改数据名
#### 准备数据库脚本：修改发布文件：docs/esim-topup-service-v1.0.0-all-init.sql
  - 修改数据库名
  - 参考SQL中的说明，根据实际情况，修改相关初始化数据
 
#### 把esim-topup-service-v1.0.0-all-init.sql配置的token ID（1,2, 分别对应USDT, USDC），配置到充值合约（ReusableStandardCollateralPaymentV1）中
- 修改数据库名
- 修改商户ID

## 部署
- copy发布目录的 scripts/deploy/manage.sh到esim-topup服务部署目录
- copy发布目录的 esim-api.jar到esim-topup服务部署目录
- 把修改后的application-prod.yml，copy到esim-topup服务部署目录的子目录config
- 执行修改后的 docs/esim-topup-service-v1.0.0-all.sql
- 执行修改后的 docs/esim-topup-service-v1.0.0-all-init.sql
- 执行 ./manage.sh prod start，并按提示输入DES密码

### 部署后，访问管理接口继续配置
需要把管理接口在nginx中单独配置，配置允许访问的IP白名单, 管理接口的路径如下：

http://ip:port/esim-topup-service/esim/manage/

#### 初始化供应商
1. 编辑docs/supplier-init-template.json，准备初始化供应商的JSON数据。注意供应商有测试环境/生产环境之分。
   在命令行执行：
```shell
curl -X POST http://host:port/esim-topup-service/esim/manage/initSupplier -H "Content-Type: application/json" -d @./supplier-init-template.json
```
执行后，供应商提供的access key将会以DES加密后的形式保存到供应商表，并得到响应，需要把响应中的，callbackAccessId / callbackAccessKey 提供给供应商。
```json
{
	"msg": "SUCCESS",
	"code": 0,
	"data": {
		"supplierName": "OpenApi",
		"callbackAccessId": "890671b8-ff8c-4bc5-9ced-7c8029ecded4",
		"callbackAccessKey": "373fd446-6a96-4ac4-8582-f2e0eb827763"
	}
}
```


2. 同步供应商得产品数据
    在命令行执行，将会全量同步供应商得产品信息到esim_product产品表
```shell
curl -X POST http://host:port/esim-topup-service/esim/manage/syncSupplierData 
```

#### 查询esim在供应商处的余额
在命令行执行：
```shell
curl -X POST http://host:port/esim-topup-service/esim/manage/getWalletBalance
```
执行后，得到如下响应，data返回的就是余额
```json
{
	"msg": "SUCCESS",
	"code": 0,
	"data": 82964.47
}
```



#### 接入商户
 
1. 编辑docs/merchant-init-template.json，准备初始化商户的JSON数据
   编辑时，需要esim服务为每个商户生成一个商户ID（可以是UUID，或者按一定规则生成，不重复, 如:mid-00001）

   在命令行执行：
```shell
curl -X POST http://host:port/esim-topup-service/esim/manage/initMerchant -H "Content-Type: application/json" -d @./merchant-init-template.json
```

2. 编辑docs/merchant-key-template.json，准备初始化商户相关的KEY的JSON数据
  
每个商户和esim服务之间，各自生成一对RAS密钥（2048位），并各自保存自己的私钥，并把公钥互相交换

生成RASK私钥，可以参考[README_signTool.md](./docs/README_signTool.md)

编辑docs/merchant-key-template.json，把商户公钥，esim私钥信息填入
   
在命令行执行。执行完后，esim私钥将会以DES加密后的形式保存于商户表

```shell
curl -X POST http://host:port/esim-topup-service/esim/manage/setMerchantKey -H "Content-Type: application/json" -d @./merchant-key-template.json
``` 

3. 编辑docs/merchant-prepay-account-template.json，准备初始化商户相关的预付费账户的JSON数据
   在命令行执行：
```shell
curl -X POST http://host:port/esim-topup-service/esim/manage/setMerchantPrepayAccount -H "Content-Type: application/json" -d @./merchant-prepay-account-template.json
``` 

4. 导出现有库存（未下架的）数据，作为商户上架的模板文件
   在命令行执行：
```shell
curl -o esip_product.csv http://192.168.16.109:40020/esim-topup-service/esim/manage/exportEsimProduct
``` 

    
即可下载库存数据模板（默认文件名是esim_product.csv)，文件编码是UTF-8，某些软件打开，中文可能有乱码。可以用文本编辑器打开后再保存的方法试试。



5. 打开导出的csv文件，在merchant id列，填入商户ID，在需要上架的商品的retail price中，填入上架价格。把不想上架的商品行删除，或者把商品行的off shelve填入：true。编辑完成后，就可以上架商品。
   在命令行执行：（替换csv文件路径）
```shell
 curl -X POST http://host:port/esim-topup-service/esim/manage/putOnMerchantProduct -F "file=@./my_product.csv"
``` 


### 工具sign-tool使用方法

进入工具所在路径


#### 为ESIM服务生成对应商户的RSA密钥对，用于对返回商户的消息进行签名，或者对推送到商户的消息进行签名
在命令行执行，其中的merchantId，只是作为密钥生成时的seed
```shell
java -cp ./sign-tool.jar platon.common.tools.SignTool generateRsaKeys --merchantId custom_merchantId_001
```

结果：

```shell
merchantId:
custom_merchantId_001

public key(Base64):
MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAoDsQ/OsFTdnmP4O4Zp4IoOKv/pm+FXknGRx07kVgZcM5Vmn22MhnxEL/5hgPa09VzjCxNHDQI26RdUo2p3ZPN/GMeHi3rNl7LQ1Y1E1QSIVWUYv2T84Ag1YSA1WcRkEWrJHwtcWaeva7fbQ8tifIvTbBOQT7XhW3nLAODohicMUBGqS40LpjelDMndeEa0vceNmC3diwRILzK3Oihjaq8mUfJp7bt56Qfw1FFMiZjrJ8zSovVoAgaEEZtMmanoo7gIYf5e0j7O/Zxu3HQ4fHHNU/o49Ja6whz2CXmDUFC45YbvDEONEaQn4KBkYoBbuWDkkKa23EIua5iDXH/btzPQIDAQAB

private key(Base64):
MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQCgOxD86wVN2eY/g7hmngig4q/+mb4VeScZHHTuRWBlwzlWafbYyGfEQv/mGA9rT1XOMLE0cNAjbpF1Sjandk838Yx4eLes2XstDVjUTVBIhVZRi/ZPzgCDVhIDVZxGQRaskfC1xZp69rt9tDy2J8i9NsE5BPteFbecsA4OiGJwxQEapLjQumN6UMyd14RrS9x42YLd2LBEgvMrc6KGNqryZR8mntu3npB/DUUUyJmOsnzNKi9WgCBoQRm0yZqeijuAhh/l7SPs79nG7cdDh8cc1T+jj0lrrCHPYJeYNQULjlhu8MQ40RpCfgoGRigFu5YOSQprbcQi5rmINcf9u3M9AgMBAAECggEAB5QA6m6vePO2kafy7iWIyRqCPON8FkC9N5E9Otyx9wt77X6ZqRNCDHSnwjPpR3JrNOiKz60LPGBucD1C5vov5niIjn+/yM9zZYQqq0XUfM2TnCE8vyBXgrQCKkFftgHo5t9dzVcLxpzfQrjQy0OymTewUqL4mYX47Gf2OOaR6KfmwxbBaBUgn4yRnF2YbJAKfAdWjmh0syd6ZQbU8k8HGohFwAxlct2c0Xgtb3RlbOkBjEB3ts9bNPHOtCltOO1SWuW4WPuy//2RmHeyrQZgAyo6rGcrs6h161iWnE2cmbMTAWcDnywg/jQxiWo/HuZ8UrOTkn4VCtIO18WSAtHOIQKBgQDXVvKRQx8R7AS8viypGKqteR5JlWqap0Ia+uUowBGIwU+FVuLnzditVFjriWssAi5PJf6ZT56VnS6XKQWNHTXZIjBc3HJwBTUs6bghXdtWr+j5JfhBITDEWuw4ooyVpor+/yv9JUIKfn1yxXQqAAp7BVCYS7uohtiNlsYwRHfA3QKBgQC+fEXz603itcRZvmEyBGzNgeWWGIFRxDHCtWL8iFyWX2oxVz+OW9dFgZPdW1aHFC+RCaqg9EkB8QBa5ASiov0vdAefpLhru1uldlaDu+RIKKCNVGH3JYsHy7LHiyFyZ3StA7WiQm36EJAvKjVB+enpB+s6qiXmCwlf7ZM1KNcl4QKBgAHmMGl7kBCWZkxL2RT8tLSm9s9rU+9dPkYCpHbBiuYL3mmspH+q3xhYQBiDs8BFnKbyDNbJTvq+0iRfJj9iXJE3rfmDsDawtRFaVldk/oQ7NPDNluzsIAP7UU4GkPrY5yzsjzTCWVzCVNToTOf57B29pEJTmKoZ1lsZU1IlqHC5AoGBALTimiMI/csdxLlcGjw/C3sTsQsZdiRJZN97E+avLwz0yojUS1xKRmCQrfN0OvTG7GyUe12g3HtlemrVQLmYgUlAq8SjzSUwo9S6TWmHUT5cpinPScBB/IaIntryee6D474wWZkd8AWZGPJQ6IYgZkmN5Yit7pNHQ72+gx3mDHjBAoGASZvf+tPgw++Z3OSOzPBvVojYTwPPIQC7N3LC4h4yG3ayi6/KcYIx9+EQIY7e+GRzZsyDpa2IokpCetpXhbJLdZsZGCrdPczF3mqZHPZ+Kmx0WlKOkqx1FpHpfxgG0pZSSD2YuYOG2ZnR0IRxzyaavHlfyNnX2MC43vTyJtoc1AY=

```

#### 模拟供应商对发送JSON数据签名

假设供应商的私钥(Base64)：
```shell
MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQCMUU2+lSCWAtRW912sDLAA/4GUxR/2UHrenss9K4RTayF1PBpppqat4ThriDFSkh0nXqlZ8N5kvzED+rLz17cI8AjM9zwN/lFNBAIYGaZMFkKBVp6xc7ACYuyQ8FVssiXc87nOniuZFsLwAS4qa+ClH3Gp1e0ypR40MSY54x475jnpMLzBuzmLCiLzZClwvKAfOIvUJP18B0eBHsg9NMzUq/9wfX+gXMa9is7iwr/Qm/yumfHIdbqjHMpUG+MVqQnxkVXQ4VjmpQVNrWPeVhTqOHgJ9zarkBnwgvP53VOIPPFRP4Otsxtjqr1cZXsxa1vr/y7gRK4oPdYeVJ9okpXBAgMBAAECggEAJausNha+NVfUHvbxIIAVfmcaKFEVyCCKJBs4kBcPQv/3bwxwQN37UKIu7fuV1keg6RFqYNmgMyb7J0jWY02N96nNiw1zA4S72fPSBhtYwIOXXjbdiuF2puVdAnprTK+1J5ENWLGxHbv1IM8IUF4+5MXA06o5sIeQyM1LKG5XjxfVvLgHvFJGB843+XhFFcH2Dikmc0FM9dJs4FONyHt452i6J5d0DRvpCoKHIxi7LI6c6ddGWFirSNcxcK87BBKOK4b05eedp/MmfArbhbruuEqGiizOrvbacmReWYtyhAhLVNuB7bQHfzrua95RbVZxFx68LpJk4g9hNm2ApoRgKwKBgQDAJuB3V0kcAbYAvtxKuUu+bhg8kyAbdw2zs6//NnB2BTCuhi3E9k7Sb7bRnDWTwzOtDGiqxJWYeV1RwLVpURJPAkaGZP5nybYlP+kt7t1iOjw2mDYFFPCJBfh1BpgR/YFYlPRUSbCSEbrnWitflnq1fbxWUpt2SjjRFKdiAXK6TwKBgQC68TgIEWC3Ohmq6g2Rs/hYR6hUIwrcHD/SZnLomXL2bPvKqkDkssVAx60Sv+Sirn5eimwdajhTjYv1vJa/6LkBqT1Jf3pVby/kkZlaS2u98EkYvr2uk4JSZgWzqK7SmxFkhyUWzE/syZFpWinozTgvrhKbtyCdvz4WjTDosUN67wKBgH8z/VrjrKFevJbHwtuwyOS6y06mcxXbfXWeGX+REWf/zZdrejcue0Wx8MvYZlt4WOhRE6Ug2IuEpHNvaGjc44rsTbXAe+5HSU5lfb8LpwDU3nGh1/kLQKTlD/Kgt+EI+iyjBxAZbEt2c02ekqIH4xnsr9ZRf1sSjYRT8O7fWIzfAoGBAIkqq1lIHvXyXJkK6W/qZKOp2Hn7yGEfHTktUM0YosDr0IixCbKE9bUFjhl+0a0IadLGsHOY18F+z548hURE51Kvsjd2oPWFAtgseSBGzMRuRcQxWI56z5nUIATmFXiUrVtcyjsDKPXuJJLvxGZ8Bej+ScsVwInepBj5+lQSlRfjAoGAXaerzIC4Y0ivM6rze+VroJR8ByhjuFU8oX8NBJDA7c5WnwR+l9pGviISqwxqs6MjSqXfxLZjHSxHFCeB6UNFpcZmZ0Y9OC9ro03iJkjT2aqkoJbXbhvNtSCiATog96Is1CTVBYb+PxvwLb4bqBHdgSAuYxoO8ef6Qq1pnyzDvsA=
```
假设发送的JSON：
```json
{
  "productCode": "e82e29dd-8fa0-41eb-ad86-db0e0bee6de0"
}
```

签名命令，注意要把JSON用单引号前后引起来。
```shell
java -cp ./sign-tool.jar platon.common.tools.SignTool sign --text '{
"productCode": "e82e29dd-8fa0-41eb-ad86-db0e0bee6de0"
}' --priKey MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQCMUU2+lSCWAtRW912sDLAA/4GUxR/2UHrenss9K4RTayF1PBpppqat4ThriDFSkh0nXqlZ8N5kvzED+rLz17cI8AjM9zwN/lFNBAIYGaZMFkKBVp6xc7ACYuyQ8FVssiXc87nOniuZFsLwAS4qa+ClH3Gp1e0ypR40MSY54x475jnpMLzBuzmLCiLzZClwvKAfOIvUJP18B0eBHsg9NMzUq/9wfX+gXMa9is7iwr/Qm/yumfHIdbqjHMpUG+MVqQnxkVXQ4VjmpQVNrWPeVhTqOHgJ9zarkBnwgvP53VOIPPFRP4Otsxtjqr1cZXsxa1vr/y7gRK4oPdYeVJ9okpXBAgMBAAECggEAJausNha+NVfUHvbxIIAVfmcaKFEVyCCKJBs4kBcPQv/3bwxwQN37UKIu7fuV1keg6RFqYNmgMyb7J0jWY02N96nNiw1zA4S72fPSBhtYwIOXXjbdiuF2puVdAnprTK+1J5ENWLGxHbv1IM8IUF4+5MXA06o5sIeQyM1LKG5XjxfVvLgHvFJGB843+XhFFcH2Dikmc0FM9dJs4FONyHt452i6J5d0DRvpCoKHIxi7LI6c6ddGWFirSNcxcK87BBKOK4b05eedp/MmfArbhbruuEqGiizOrvbacmReWYtyhAhLVNuB7bQHfzrua95RbVZxFx68LpJk4g9hNm2ApoRgKwKBgQDAJuB3V0kcAbYAvtxKuUu+bhg8kyAbdw2zs6//NnB2BTCuhi3E9k7Sb7bRnDWTwzOtDGiqxJWYeV1RwLVpURJPAkaGZP5nybYlP+kt7t1iOjw2mDYFFPCJBfh1BpgR/YFYlPRUSbCSEbrnWitflnq1fbxWUpt2SjjRFKdiAXK6TwKBgQC68TgIEWC3Ohmq6g2Rs/hYR6hUIwrcHD/SZnLomXL2bPvKqkDkssVAx60Sv+Sirn5eimwdajhTjYv1vJa/6LkBqT1Jf3pVby/kkZlaS2u98EkYvr2uk4JSZgWzqK7SmxFkhyUWzE/syZFpWinozTgvrhKbtyCdvz4WjTDosUN67wKBgH8z/VrjrKFevJbHwtuwyOS6y06mcxXbfXWeGX+REWf/zZdrejcue0Wx8MvYZlt4WOhRE6Ug2IuEpHNvaGjc44rsTbXAe+5HSU5lfb8LpwDU3nGh1/kLQKTlD/Kgt+EI+iyjBxAZbEt2c02ekqIH4xnsr9ZRf1sSjYRT8O7fWIzfAoGBAIkqq1lIHvXyXJkK6W/qZKOp2Hn7yGEfHTktUM0YosDr0IixCbKE9bUFjhl+0a0IadLGsHOY18F+z548hURE51Kvsjd2oPWFAtgseSBGzMRuRcQxWI56z5nUIATmFXiUrVtcyjsDKPXuJJLvxGZ8Bej+ScsVwInepBj5+lQSlRfjAoGAXaerzIC4Y0ivM6rze+VroJR8ByhjuFU8oX8NBJDA7c5WnwR+l9pGviISqwxqs6MjSqXfxLZjHSxHFCeB6UNFpcZmZ0Y9OC9ro03iJkjT2aqkoJbXbhvNtSCiATog96Is1CTVBYb+PxvwLb4bqBHdgSAuYxoO8ef6Qq1pnyzDvsA=

```
得到签名：
```shell
MkfIbBEGWEfyHtwqzLBJr/4D50KOsB2qGodY9b+2IB5Xt5TjWt3HpyXv02wgQouy2FRFxuDlWc6w5FWPfm6n0thIjdjEAVBDJSxYS4jq94o1/gU9kHtiHuBVxqccsFPVtSf3Ki07ewsEcGhtf4K0sTrtaPRKbA2A8HsMetuL59gf+Ebii6YTOGp9ENE6GXtbGluUZYYOc9M8M3wTUKI1KAUjZSh1m4AhRQM7S7TH24PO7JvJa33u8UOpviY0kdlmIvEFL6dAmJPMCLQ8S1p98BI42hWzd0S7S4qIFg9GCWmwxdW5OVzL6759gxTuj43G3nVlNZK1rgOqZ/0uornNzQ==
```




#### ESIM服务的RSA私钥、供应商分配给ESIM服务的access key, 以及ESIM服务分配给供应商的access key，在数据库表中存储之前，需要用DES加密并Base64编码后存储

```shell
java -cp ./sign-tool.jar platon.common.tools.SignTool encryptByDES --text esim_priKeyBase64 --desPassword myPassword_LengthAtLeast8
```

结果：

```shell
encrypted text:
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

```



#### 对消息用hmac256算法计算摘要
```shell
java -cp ./sign-tool.jar platon.common.tools.SignTool hmac256 --key 35e1fa3a92533aa251bf2588b0ead910acbae22a7b3d2d2ce21ed0f82aa62e0a --message test
```


结果：

7002e8e6fc4b10b2681c0edc29814bae9435bcf196fd8d7de092225160e1c162

其中：

- --key 35e1fa3a92533aa251bf2588b0ead910acbae22a7b3d2d2ce21ed0f82aa62e0a

这个摘要key，一般是指接入方的api-key

- --message test

这个message需要参考接口文档，需要调用哪个接口，就按那个接口的规范，组成待摘要的数据


#### 对实现EIP-3009协议的合约的transferWithAuthorization(...)方法，进行签名，以便其他合约用此签名调用EIP-3009的transferWithAuthorization(...)方法
```shell
java -cp ./sign-tool.jar platon.common.tools.SignTool eip3009 --private 93054438409200907033496997450434703692907768010865446243996371515953236378607 --contract 0x954879cC1b0C9731ae1B8305A1a0F9155CFaa69E  --amount 93000000 --validAfter 1747366044000  --validBefore 1747366644000
```


结果：

0x000000000000000000000000d4ca549fcdd2430c0c93134cd0d7cd8424fa7e05000000000000000000000000954879cc1b0c9731ae1b8305a1a0f9155cfaa69e00000000000000000000000000000000000000000000000000000000058b114000000000000000000000000000000000000000000000000000000196d721e16000000000000000000000000000000000000000000000000000000196d72b09200a0d189f5350f855e71771a6a674af1b88ac2245a2e1df51ee51e960ca88c9ad000000000000000000000000000000000000000000000000000000000000001c774b32ec3adbf704799ed40543ca83cfa8382b38c1cdfa3e1c649fe389e87df31993e421a8ec33f0e77aaec3e666ce652781610075a21f4dbc1ec93c6f796d2b

其中：

- --private 93054438409200907033496997450434703692907768010865446243996371515953236378607

表示此私钥做的授权签名

- --contract 0x954879cC1b0C9731ae1B8305A1a0F9155CFaa69E

表示授权给此合约

- --amount 93000000

表示授权转账数量是：93000000

- --validAfter 1747366044000

表示授权的有效起始时间戳（2025-05-16 11:27:24）

- --validBefore 1747366644000

表示授权的有效结束时间戳（2025-05-16 11:37:24）