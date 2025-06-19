## ESIM充值服务接口文档

| 版本    | 日期         | 说明    |
|:------|:---------- |:------|
| 1.0.0 | 2025-06-06 | 初始版本 |

## 接入准备
1. 商户准备一对RSA私密钥，私钥需商户自己保存，把公钥提交给esim-topup服务，用于商户对请求JSON数据的签名和esim-topup服务的验签。
2. esim-topup服务准备一对RSA密钥，私钥esim-topup服务保存，把公钥提交给商户，用于esim-topup服务对响应JSON数据的签名和商户的验签。

## 接口总体要求

- 接口只接受通过POST方法提交的JSON参数，请求的HTTP-header必须有如下几个参数：

| header参数     | 属性类型   | 是否必须 | 示例                                                           |
|:-------------|:------ |:---- |:-------------------------------------------------------------|
| Content-Type | String | 必须   | application/json;charset=UTF-8                               |
| merchant-id  | String | 必须   | 商户id                                                         |
| timestamp    | long   | 必须   | 每个请求的UNIX时间戳(毫秒），esim-topup将会和服务端系统时间做比较，相差太大（大于5分钟）将认为是非法请求 |
| signature    | String | 必须   | 商户对请求JSON数据包的签名（算法：SHA256withRSA）                            |

计算signature的示例：

```java
 @Test
public void test() throws Exception {
    String priKey = "MIIEvQIBADANBgkqhkiG9w0BAQEFAASCBKcwggSjAgEAAoIBAQCgOxD86wVN2eY/g7hmngig4q/+mb4VeScZHHTuRWBlwzlWafbYyGfEQv/mGA9rT1XOMLE0cNAjbpF1Sjandk838Yx4eLes2XstDVjUTVBIhVZRi/ZPzgCDVhIDVZxGQRaskfC1xZp69rt9tDy2J8i9NsE5BPteFbecsA4OiGJwxQEapLjQumN6UMyd14RrS9x42YLd2LBEgvMrc6KGNqryZR8mntu3npB/DUUUyJmOsnzNKi9WgCBoQRm0yZqeijuAhh/l7SPs79nG7cdDh8cc1T+jj0lrrCHPYJeYNQULjlhu8MQ40RpCfgoGRigFu5YOSQprbcQi5rmINcf9u3M9AgMBAAECggEAB5QA6m6vePO2kafy7iWIyRqCPON8FkC9N5E9Otyx9wt77X6ZqRNCDHSnwjPpR3JrNOiKz60LPGBucD1C5vov5niIjn+/yM9zZYQqq0XUfM2TnCE8vyBXgrQCKkFftgHo5t9dzVcLxpzfQrjQy0OymTewUqL4mYX47Gf2OOaR6KfmwxbBaBUgn4yRnF2YbJAKfAdWjmh0syd6ZQbU8k8HGohFwAxlct2c0Xgtb3RlbOkBjEB3ts9bNPHOtCltOO1SWuW4WPuy//2RmHeyrQZgAyo6rGcrs6h161iWnE2cmbMTAWcDnywg/jQxiWo/HuZ8UrOTkn4VCtIO18WSAtHOIQKBgQDXVvKRQx8R7AS8viypGKqteR5JlWqap0Ia+uUowBGIwU+FVuLnzditVFjriWssAi5PJf6ZT56VnS6XKQWNHTXZIjBc3HJwBTUs6bghXdtWr+j5JfhBITDEWuw4ooyVpor+/yv9JUIKfn1yxXQqAAp7BVCYS7uohtiNlsYwRHfA3QKBgQC+fEXz603itcRZvmEyBGzNgeWWGIFRxDHCtWL8iFyWX2oxVz+OW9dFgZPdW1aHFC+RCaqg9EkB8QBa5ASiov0vdAefpLhru1uldlaDu+RIKKCNVGH3JYsHy7LHiyFyZ3StA7WiQm36EJAvKjVB+enpB+s6qiXmCwlf7ZM1KNcl4QKBgAHmMGl7kBCWZkxL2RT8tLSm9s9rU+9dPkYCpHbBiuYL3mmspH+q3xhYQBiDs8BFnKbyDNbJTvq+0iRfJj9iXJE3rfmDsDawtRFaVldk/oQ7NPDNluzsIAP7UU4GkPrY5yzsjzTCWVzCVNToTOf57B29pEJTmKoZ1lsZU1IlqHC5AoGBALTimiMI/csdxLlcGjw/C3sTsQsZdiRJZN97E+avLwz0yojUS1xKRmCQrfN0OvTG7GyUe12g3HtlemrVQLmYgUlAq8SjzSUwo9S6TWmHUT5cpinPScBB/IaIntryee6D474wWZkd8AWZGPJQ6IYgZkmN5Yit7pNHQ72+gx3mDHjBAoGASZvf+tPgw++Z3OSOzPBvVojYTwPPIQC7N3LC4h4yG3ayi6/KcYIx9+EQIY7e+GRzZsyDpa2IokpCetpXhbJLdZsZGCrdPczF3mqZHPZ+Kmx0WlKOkqx1FpHpfxgG0pZSSD2YuYOG2ZnR0IRxzyaavHlfyNnX2MC43vTyJtoc1AY=";

    String pubKey = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAoDsQ/OsFTdnmP4O4Zp4IoOKv/pm+FXknGRx07kVgZcM5Vmn22MhnxEL/5hgPa09VzjCxNHDQI26RdUo2p3ZPN/GMeHi3rNl7LQ1Y1E1QSIVWUYv2T84Ag1YSA1WcRkEWrJHwtcWaeva7fbQ8tifIvTbBOQT7XhW3nLAODohicMUBGqS40LpjelDMndeEa0vceNmC3diwRILzK3Oihjaq8mUfJp7bt56Qfw1FFMiZjrJ8zSovVoAgaEEZtMmanoo7gIYf5e0j7O/Zxu3HQ4fHHNU/o49Ja6whz2CXmDUFC45YbvDEONEaQn4KBkYoBbuWDkkKa23EIua5iDXH/btzPQIDAQAB";

    String plain = "abc-123";

    String sign = signByPrivateKey(plain, priKey);
    System.out.println("sign:" + sign);

    boolean verifyResult = verifyByPublicKey(plain, sign, pubKey);
    System.out.println("verifyResult:" + verifyResult);
}



public static String signByPrivateKey(byte[] data, byte[] priKey) throws Exception {
  //创建PKCS8编码密钥规范
  PKCS8EncodedKeySpec pkcs8KeySpec = new PKCS8EncodedKeySpec(priKey);
  //返回转换指定算法的KeyFactory对象
  KeyFactory keyFactory = KeyFactory.getInstance("RSA");
  //根据PKCS8编码密钥规范产生私钥对象
  PrivateKey privateKey = keyFactory.generatePrivate(pkcs8KeySpec);
  //用指定算法产生签名对象Signature
  Signature signature = Signature.getInstance("SHA256withRSA");
  //用私钥初始化签名对象Signature
  signature.initSign(privateKey);
  //将待签名的数据传送给签名对象(须在初始化之后)
  signature.update(data);
  //返回签名结果字节数组
  byte[] sign = signature.sign();
  //返回Base64编码后的字符串
  return Base64.getEncoder().encodeToString(sign);
}


public static String signByPrivateKey(String plainData, String privateKeyBase64) throws Exception {
  return signByPrivateKey(plainData.getBytes(StandardCharsets.UTF_8), Base64.getDecoder().decode(privateKeyBase64));
}

public static boolean verifyByPublicKey(byte[] data, byte[] sign, byte[] pubKey) throws Exception {
  //返回转换指定算法的KeyFactory对象
  KeyFactory keyFactory = KeyFactory.getInstance("RSA");
  //创建X509编码密钥规范
  X509EncodedKeySpec x509KeySpec = new X509EncodedKeySpec(pubKey);
  //根据X509编码密钥规范产生公钥对象
  PublicKey publicKey = keyFactory.generatePublic(x509KeySpec);
  //用指定算法产生签名对象Signature
  Signature signature = Signature.getInstance("SHA256withRSA");
  //用公钥初始化签名对象,用于验证签名
  signature.initVerify(publicKey);
  //更新签名内容
  signature.update(data);
  //得到验证结果
  return signature.verify(sign);
}


public static boolean verifyByPublicKey(String plainData, String signBase64, String pubKeyBase64) throws Exception {
  return verifyByPublicKey(plainData.getBytes(StandardCharsets.UTF_8), Base64.getDecoder().decode(signBase64), Base64.getDecoder().decode(pubKeyBase64));
}
```


- 接口响应都是JSON数据，响应的HTTP-header有如下几个参数：

| header参数     | 属性类型   | 是否必须 | 示例                                        |
|:-------------|:------ |:---- |:------------------------------------------|
| Content-Type | String | 必须   | application/json;charset=UTF-8            |
| merchant-id  | String | 必须   | 商户id                                      |
| signature    | String | 必须   | esim-topup对响应JSON数据包的签名（算法：SHA256withRSA） |

计算signature的示例：
```java
  String privateKey = "rsa-private-key";
        
  String responseJson = 
          "{\n" +
          "    \"code\": 0,\n" +
          "    \"msg\": \"\",\n" +
          "    \"data\": {\n" +
          "        \"total\": 2,\n" +
          "        \"pageNo\": 1,\n" +
          "        \"pageSize\": 20,\n" +
          "        \"rows\": [\n" +
          "            {\n" +
          "                \"countryCode\": \"CN\",\n" +
          "                \"countryName\": \"China\"\n" +
          "            },\n" +
          "            {\n" +
          "                \"countryCode\": \"SG\",\n" +
          "                \"countryName\": \"Singapore\"\n" +
          "            }\n" +
          "        ]\n" +
          "    }\n" +
          "}";
   String signature = Base64Utils.encode(RSAUtils.SHA256withRSA(privateKey, responseJson.getBytes(StandardCharsets.UTF_8)));
```


## 接口介绍

### 查询支持的国家信息列表

- 请求路径: /esim/listCountry

- 请求参数：
  
  | 属性名称     | 属性类型 | 是否必须 | 说明                      |
  |:-------- |:---- |:---- |:------------------------|
  | pageNo   | int  | 必须   | 页码(从1开始)。example：1      |
  | pageSize | int  | 必须   | 每页大小(最大1000)。example：20 |

- 请求参数示例：
  
  ```json
  {
    "pageNo": 1, 
    "pageSize": 20
  }
  ```

- 响应参数

| 属性名称 | 属性类型   | 是否必须 | 说明                             |
|:---- |:------ |:---- |:-------------------------------|
| code | int    | 必须   | 0：成功；其他：异常                     |
| msg  | string | 必须   | code=0时，msg=""；code=其他时，表示异常信息 |
| data | Paging | 可选   | code=0时，返回的分页JSON对象            |

Paging

| 属性名称  | 属性类型      | 是否必须 | 说明                         |
|:----- |:--------- |:---- |:---------------------------|
| total | int       | 必须   | 记录总数                       |
| pageNo | int       | 必须   | 页码                         |
| pageSize | int       | 必须   | 每页大小                       |
| rows  | Country[] | 必须   | total=0时，返回空数组，返回的国家JSON对象 |

Country

| 属性名称        | 属性类型   | 是否必须 | 说明             |
|:----------- |:------ |:---- |:---------------|
| countryCode | string | 必须   | 国家代码，ISO标准2位代码 |
| countryName | string | 必须   | 国家名称           |

响应示例：

```json
{
  "code": 0,
  "msg": "",
  "data": {
    "total": 2,
    "pageNo": 1, 
    "pageSize": 20, 
    "rows": [
      {
        "countryCode": "CN",
        "countryName": "China"
      },
      {
        "countryCode": "SG",
        "countryName": "Singapore"
      }
    ]
  }
}
```




### 查询单个商品信息

- 请求路径： /esim/findProduct
- 请求参数：


| 属性名称        | 属性类型   | 是否必须 | 示例                       |
|:------------|:------ |:-----|:-------------------------|
| productCode | string | 必须   | 商品编码                  |


- 请求参数示例：

  ```json
  {
    "productCode": "93c398f7-735d-4b37-8c54-9278292c29a3"
  }
  ```


- 响应参数

| 属性名称 | 属性类型    | 是否必须 | 说明                             |
|:---- |:--------|:---- |:-------------------------------|
| code | int     | 必须   | 0：成功；其他：异常                     |
| msg  | string     | 必须   | code=0时，msg=""；code=其他时，表示异常信息 |
| data | Product | 可选   | code=0时，返回的产品JSON对象            |

Product

| 属性名称               | 属性类型               | 是否必须 | 说明                 |
|:-------------------|:-------------------|:---- |:-------------------|
| productCode        | string             | 必须   | 商品编码               |
| productName        | string             | 必须   | 商品名称               |
| currency           | string             | 必须   | 币种，目前支持：USDC       |
| retailPrice        | number             | 必须   | 价格                 |
| days               | int                | 必须   | 天数                 |
| dataSize           | string             | 必须   | 流量，单位：MB           |
| planType           | string             | 必须   | 套餐类型，Total / Daily |
| throttledSpeed     | string             | 必须   | 流量用完后的限速           |
| supportedCountries | SupportedCountry[] | 必须   | 产品支持的国家JSON对象      |

SupportedCountry

| 属性名称           | 属性类型    | 是否必须 | 说明                     |
|:-------------- |:------- |:---- |:-----------------------|
| countryCode    | string  | 必须   | 国家代码，ISO标准2位代码         |
| countryName    | string  | 必须   | 国家名称                   |
| provider       | string  | 必须   | 运营商名称                  |
| network        | string  | 必须   | 网络，如：4G/5G             |
| hotspotSharing | boolean | 必须   | 是否支持热点分享, true / false |
| apn            | string  | 必须   | APN                    |


- 响应示例:

  ```json
  {
  
    "code": 0,
    "msg": "",
    "data": {
      "productCode": "93c398f7-735d-4b37-8c54-9278292c29a3",
      "productName": "欧洲 15天  5G",
      "currency": "USDC",
      "retailPrice": 12.99,
      "dataSize": "10240",
      "days": 10,
      "planType": "Total",
      "throttledSpeed": "128kbps",
      "supportedCountries": 
      [
        {
          "countryCode": "CN",
          "countryName": "China",
          "provider": "ChinaMobile",
          "network": "3G/4G/5G",
          "hotspotSharing": true,
          "apn": "internet"
        },
        {
          "countryCode": "SG",
          "countryName": "Singapore",
          "provider": "SIMBA",
          "network": "4G/5G",
          "hotspotSharing": true,
          "apn": "mobile.three.com.hk"
        }
      ]
    }
  }
  ```


### 查询上架商品的概要数据

- 请求路径： /esim/listProductSummary
- 请求参数： 空的JSON

- 请求参数示例：

  ```json
  {}
  ```

- 响应参数

| 属性名称 | 属性类型           | 是否必须 | 说明                             |
|:---- |:---------------|:---- |:-------------------------------|
| code | int            | 必须   | 0：成功；其他：异常                     |
| msg  | string         | 必须   | code=0时，msg=""；code=其他时，表示异常信息 |
| data | ProductSummary | 可选   |           |

ProductSummary

| 属性名称         | 属性类型      | 是否必须 | 说明     |
|:-------------|:----------|:---- |:-------|
| countryCode  | string    | 必须   | 国家代码   |
| productCount | int       | 必须   | 上架产品数量 |


- 响应示例:

  ```json
  {
  
    "code": 0,
    "msg": "SUCCESS",
    "data": [
        {
          "countryCode": "CN",
          "productCount": 3
        },
        {
          "countryCode": "HK",
          "productCount": 5
        }
      ]
  }
  ```
  

### 查询上架商品列表

- 请求路径： /esim/listProduct
- 请求参数：

| 属性名称        | 属性类型   | 是否必须                | 示例                        |
|:----------- |:------ |:------------------- |:--------------------------|
| countryCode | string | 可选，如果不输入，则查询所有的上架产品 | 国家代码，ISO标准2位代码            |
| pageNo      | int    | 必须                  | 页码(从1开始)。example：1        |
| pageSize    | int    | 必须                  | 每页大小(最大1000)。 example：20 |

- 请求参数示例：
  
  ```json
  {
    "countryCode": "CN", 
    "pageNo": 1, 
    "pageSize":  20
  }
  ```

- 响应参数

| 属性名称 | 属性类型   | 是否必须 | 说明                             |
|:---- |:------ |:---- |:-------------------------------|
| code | int    | 必须   | 0：成功；其他：异常                     |
| msg  | string    | 必须   | code=0时，msg=""；code=其他时，表示异常信息 |
| data | Paging | 可选   | code=0时，返回的分页JSON对象            |

Paging

| 属性名称  | 属性类型      | 是否必须 | 说明          |
|:----- |:--------- |:---- |:----------- |
| total | int       | 必须   | 记录总数        |
| pageNo | int       | 必须   | 页码                         |
| pageSize | int       | 必须   | 每页大小                       |
| rows  | Product[] | 必须   | 返回的商品JSON对象 |

Product

| 属性名称               | 属性类型               | 是否必须 | 说明                 |
|:------------------ |:------------------ |:-----|:-------------------|
| productCode        | string             | 必须   | 商品编码               |
| productName        | string             | 必须   | 商品名称               |
| currency           | string             | 必须   | 币种，目前支持：USDC       |
| retailPrice        | number             | 必须   | 价格                 |
| days               | int                | 必须   | 天数                 |
| dataSize           | string             | 必须   | 流量，单位：MB           |
| planType           | string             | 必须   | 套餐类型，Total / Daily |
| throttledSpeed     | string             | 可选   | 流量用完后的限速           |
| supportedCountries | SupportedCountry[] | 必须   | 产品支持的国家JSON对象      |

SupportedCountry

| 属性名称           | 属性类型    | 是否必须 | 说明                     |
|:-------------- |:------- |:---- |:-----------------------|
| countryCode    | string  | 必须   | 国家代码，ISO标准2位代码         |
| countryName    | string  | 必须   | 国家名称                   |
| provider       | string  | 可选   | 运营商名称                  |
| network        | string  | 可选   | 网络，如："4G/5G"           |
| hotspotSharing | boolean | 可选   | 是否支持热点分享， true / false |
| apn            | string  | 可选   | APN                    |

- 响应示例:
  
  ```json
  {
  
  "code": 0,
  "msg": "",
  "data": {
    "total": 1,
    "pageNo": 1, 
    "pageSize": 20, 
    "rows": [
      {
        "productCode": "93c398f7-735d-4b37-8c54-9278292c29a3",
        "productName": "欧洲 15天  5G",
        "currency": "USDC",
        "retailPrice": 12.99,
        "dataSize": "10240",
        "days": 10,
        "planType": "Total",
        "throttledSpeed": "128kbps",
        "supportedCountries": 
        [
          {
            "countryCode": "CN",
            "countryName": "China",
            "provider": "ChinaMobile",
            "network": "3G/4G/5G",
            "hotspotSharing": true,
            "apn": "internet"
          },
          {
            "countryCode": "SG",
            "countryName": "Singapore",
            "provider": "SIMBA",
            "network": "4G/5G",
            "hotspotSharing": true,
            "apn": "mobile.three.com.hk"
          }
        ]
      }
    ]
  }
  }
  ```

### 下单

- 请求路径： /esim/order/create
- 请求参数： 

| 属性名称                 | 属性类型   | 是否必须 | 说明                                                                                                                                             |
|:---------------------|:------ |:---- |:-----------------------------------------------------------------------------------------------------------------------------------------------|
| merchantOrderRef          | string | 必须   | 商户的订单编号，每个商户的每个订单必须唯一                                                                                                                          |
| payCurrency          | string | 必须   | 支付币种(大小写敏感），目前支持：USDC                                                                                                                          |
| payType              | string | 必须   | 支付方式(大小写敏感），目前支持：PREPAY（预付费）/ EIP3009（钱包模式）                                                                                                    |
| productCode          | string | 必须   | 商品编码                                                                                                                                           |
| receiveAuthorization | string | 可选   | 当payType=EIP3009，必须。是由app端生成的，用于充值合约调用token合约（支持EIP3009协议）的transferWithAuthorization(...)方法时的input data， 是0x开头的hex字符串<br/>当payType=Prepay时，为空。 |
| callBackUrl          |string| 可选| 订单状态的回调地址                                                                                                                                      |

  
  
  请求参数示例：
  
  ```json
  {
    "merchantOrderRef": "merchantOrderId_001",
    "payCurrency": "USDC",
    "payType": "PREPAY",
    "productCode": "93c398f7-735d-4b37-8c54-9278292c29a3",
    "callBackUrl": "http://host:port/receiveOrderStatus"
  }
  ```

计算receiveAuthorization的示例
```java
@Test
public void test_receiveWithAuthorizationCallData(){
	// EIP 3009方法签名，是个固定值
	// 0xd099cc98ef71107a616c4f0f941f04c322d8e254fe26b3c6668db87aae413de8
	/*bytes32 constant ReceiveWithAuthorizationTypeHash = keccak256(
		"ReceiveWithAuthorization(address from,address to,uint256 value,uint256 validAfter,uint256 validBefore,bytes32 nonce)"
	);*/
	String receiveWithAuthorizationTypeHash = "0xd099cc98ef71107a616c4f0f941f04c322d8e254fe26b3c6668db87aae413de8";

	//充值合约地址，不同链有不同的充值合约地址
	String topupPaymentContract = "0xC01b812734F6E662b7bAFdfbfA86e643FF2b49C7";	

	//授权金额
	BigInteger tokenAmount = new BigInteger("1400000");
		
	//有效时间起止时间戳（毫秒），表示这个授权，只能在此时间内有效
	long beforeTime = 1750147156735;
	long expireTime = beforeTime + 3600 * 1000;

	//不要超过byte32
	byte[] nonceBytes = Numeric.hexStringToByteArray(Hash.sha3(UUID.randomUUID().toString()));

	//授权TOKEN对应合约中的domainSeparator，需要调用TOKEN合约的方法：DOMAIN_SEPARATOR得到
	// USDT
    // byte[] domainSeparator = "0xaf564c490f135441f01a99785e8913f6abf9e2a8bdbb84676cd27ba5fdafb830";
    // USDC
    byte[] domainSeparator = "0x0b3c2e8e9fe065d798f07fd8a7a10a3c8122490c5fd5e0370eb0a757968ec1a8";



  String abiEncoded =
			encode(
					new Bytes32(Numeric.hexStringToByteArray(receiveWithAuthorizationTypeHash)),
					new Address(fromAddress),
					new Address(topupPaymentContract),
					new Uint256(tokenAmount),
					new Uint256(beforeTime),
					new Uint256(expireTime),
					new Bytes32(nonceBytes));

	String hash = Hash.sha3(abiEncoded);
	byte[] hashBytes = Numeric.hexStringToByteArray(hash);


	String abiEncodePacked =
			encodePacked(
					new Utf8String("\u0019\u0001"),
					new Bytes32(domainSeparatorHex),
					new Bytes32(hashBytes));
	String packedHash = Hash.sha3(abiEncodePacked);


	// 钱包私钥
    String priKey = "e62248374af86aa480f9..............4fbda885a201488257b0a17";
	
	//加载钱包私钥
	Credentials credentials = Credentials.create(priKey);

	//签名
	Sign.SignatureData signatureData = Sign.signPrefixedMessage(packedHash, credentials.getEcKeyPair());
			
	int v = new BigInteger(1, signatureData.getV()).intValue();
	byte[] r = signatureData.getR();
	byte[] s = signatureData.getS();

	String receiveWithAuthorizationCallData = "0x" +
			encode(
					new Address(fromAddress),
					new Address(topupPaymentContract),
					new Uint256(tokenAmount),
					new Uint256(beforeTime),
					new Uint256(expireTime),
					new Bytes32(nonceBytes),
					new Uint8(v),
					new Bytes32(r),
					new Bytes32(s));

	return Numeric.hexStringToByteArray(receiveWithAuthorizationCallData);	

}


public static String encode(Type... values) {
	StringBuilder builder = new StringBuilder();
	for (Type value : values) {
		builder.append(TypeEncoder.encode(value));
	}
	return builder.toString();
}


public static String encodePacked(Type... values) {
	StringBuilder builder = new StringBuilder();
	for (Type value : values) {
		builder.append(removePadding(TypeEncoder.encode(value), value));
	}
	return builder.toString();
}



public static String removePadding(String encodedValue, Type parameter) {
	if (parameter instanceof NumericType) {
		return !(parameter instanceof Ufixed) && !(parameter instanceof Fixed) ? encodedValue.substring(64 - ((NumericType)parameter).getBitSize() / 4, 64) : encodedValue;
	} else if (parameter instanceof Address) {
		return encodedValue.substring(64 - ((Address)parameter).toUint().getBitSize() / 4, 64);
	} else if (parameter instanceof Bool) {
		return encodedValue.substring(62, 64);
	} else if (parameter instanceof Bytes) {
		return encodedValue.substring(0, ((BytesType)parameter).getValue().length * 2);
	} else if (parameter instanceof Utf8String) {
		int length = ((Utf8String)parameter).getValue().getBytes(StandardCharsets.UTF_8).length;
		return encodedValue.substring(64, 64 + length * 2);
	} else if (parameter instanceof DynamicBytes) {
		return encodedValue.substring(64, 64 + ((DynamicBytes)parameter).getValue().length * 2);
	} else {
		throw new UnsupportedOperationException("Type cannot be encoded: " + parameter.getClass());
	}
}
```



- 响应参数

| 属性名称 | 属性类型         | 是否必须 | 说明                             |
|:---- |:------------ |:---- |:------------------------------ |
| code | int          | 必须   | 0：成功；其他：异常                     |
| msg  | string          | 必须   | code=0时，msg=""；code=其他时，表示异常信息 |
| data | CreatedOrder | 可选   | code=0时，返回的创建的订单JSON对象         |

CreatedOrder

| 属性名称           | 属性类型   | 是否必须 | 说明                    |
|:---------------|:------ |:---- |:----------------------|
| merchantOrderRef    | string | 必须   | 商户的订单编号              |
| retailPrice    | number | 必须   | 商品单价                  |
| retailCurrency | string | 必须   | 商品定价的token类型：USDC |

- 响应示例：
  
  ```json
  {
    "code": 0,
    "msg": "",
    "data": {
      "merchantOrderRef": "merchantOrderRef_001",
      "retailPrice": 123.99,
      "retailCurrency": "USDC"
    }
  }
  ```

### 查询订单状态

- 请求路径： /esim/order/getStatus
- 请求参数：

| 属性名称        | 属性类型     | 是否必须 | 示例        |
|:----------- |:---------|:---- |:----------|
| merchantOrderRef | string[] | 必须   | 商户的订单编号数组 |

- 请求参数示例：
  
  ```json
  {
    "merchantOrderRef": ["merchantOrderRef_001", "merchantOrderRef_002"]
  }
  ```

- 响应参数：

| 属性名称 | 属性类型          | 是否必须 | 说明                                                 |
|:---- |:--------------|:---- |:---------------------------------------------------|
| code | int           | 必须   | 0：成功；其他：异常                                         |
| msg  | string        | 必须   | code=0时，msg=""；code=其他时，表示异常信息                     |
| data | OrderStatus[] | 可选   | code=0时，订单状态JSON对象，不存在的merchantOrderRef将不会返回订单状态对象 |

OrderStatus

| 属性名称         | 属性类型   | 是否必须 | 说明                                                                                                                                             |
|:-------------|:------ |:---- |:-----------------------------------------------------------------------------------------------------------------------------------------------|
| merchantOrderRef  | string | 必须   | 商户的订单编号                                                                                                                                        |
| status       | string | 必须   | 订单状态：    <br/>PROCESSING：处理中  <br/>FAILED_PAY_FAILED：失败（支付失败，无需退款） <br/>FAILED_REFUNDING：失败（退款中） <br/>FAILED_REFUNDED：失败（完成退款） <br/>SUCCESS：成功 |
| description  | string | 可选   | 描述...                                                                                                                                          |
| createTime   | string | 可选   | 订单创建时间（0时区），yyyy-MM-dd'T'HH:mm:ss                                                                                                                                   |
| finishTime   | string | 可选   | 订单结束时间（0时区），yyyy-MM-dd'T'HH:mm:ss， 当status = FAILED_PAY_FAILED / SUCCESS / FAILED_REFUNDED 时订单结束，才有此值                                          |
| createTxHash | string | 可选   | 链上转账交易hash                                                                                                                                     |
| refundTxHash | string | 可选   | 链上退款交易hash                                                                                                                                     |
| qrcode       | QrCode | 可选   | status=SUCCESS时， 订单中ESIM卡的二维码JSON对象                                                                                                            |

QrCode

| 属性名称          | 属性类型   | 是否必须 | 说明                                                                                |
|:------------- |:------ |:-----|:----------------------------------------------------------------------------------|
| qrcodeContent | string | 必须   | esim卡激活信息，如：LPA:1$SECSMSMINIAPP.EASTCOMPEACE.COM$5C330855515E4E71912FCBBA7ECFF852 |
| validTime     | string | 可选   | 激活信息的有效期（0时区）如："2025-04-13 16:42:01"                                              |

- 响应示例：
  
  ```json
  {
    "code": 0,
    "msg": "",
    "data": [{
      "merchantOrderRef": "merchantOrderRef_001",
      "status": "SUCCESS",
      "description": "xxx",
      "createTxHash": "0xc531291e1ac091c82765a84de5609aaa55f6735bc6ba24251e81accd04078e9a",
      "createTime": "2025-06-18T08:23:23",
      "qrcode": {
        "qrcodeContent": "LPA:1$SECSMSMINIAPP.EASTCOMPEACE.COM$5C330855515E4E71912FCBBA7ECFF852",
        "validTime": "2025-04-13 16:42:01"
      } 
    }]
  }
  ```

### 查询套餐状态

- 请求路径： /esim/order/getPlanStatus
- 请求参数：

| 属性名称        | 属性类型   | 是否必须 | 示例       |
|:----------- |:------ |:---- |:-------- |
| merchantOrderRef | string | 必须   | 商户的订单编号 |

- 请求参数示例：
  
  ```json
  {
    "merchantOrderRef": "merchantOrderRef_001"
  }
  ```

- 响应参数：

| 属性名称 | 属性类型       | 是否必须 | 说明                             |
|:---- |:---------- |:---- |:------------------------------ |
| code | int        | 必须   | 0：成功；其他：异常                     |
| msg  | string        | 必须   | code=0时，msg=""；code=其他时，表示异常信息 |
| data | PlanStatus | 可选   | code=0时，返回的套餐状态JSON对象          |

PlanStatus

| 属性名称         | 属性类型   | 是否必须 | 说明                                                                                    |
|:------------ |:------ |:---- |:--------------------------------------------------------------------------------------|
| merchantOrderRef  | string | 必须   | 商户的订单编号                                                                               |
| planState    | string | 必须   | 套餐状态: waiting-待就绪， no_active-待激活， actived-已激活， stoped-已关闭                             |
| activeTime   | string | 必须   | 激活时间（0时区）, example: 2024-08-01 12:00:00                                               |
| expiryTime   | string | 必须   | 关闭时间（0时区）. 如果套餐还未关闭, 此字段值为预计关闭时间， 如果套餐已经关闭， 此字段值为实际关闭时间， example: 2024-08-31 12:00:00 |
| dataSize     | string | 必须   | 总流量(MB)，example: 1024                                                                 |
| usedSize     | string | 必须   | 已用流量                                                                                  |
| leftoverSize | string | 必须   | 剩余流量                                                                                  |

- 响应示例：
  
  ```json
  {
    "code": 0,
    "msg": "",
    "data": {
      "merchantOrderRef": "merchantOrderRef_0021",
      "planState": "actived",
      "activeTime": "2024-08-01 12:00:00 ",
      "expiryTime": "2024-08-31 12:00:00",
      "dataSize": "10240",
      "usedSize": "0.00",
      "leftoverSize": "10240"
    }
  }
  ```

### 查询预付费余额

- 请求路径： /getBalance
- 请求参数： 

| 属性名称     | 属性类型   | 是否必须 | 示例           |
|:-------- |:------ |:---- |:-------------|
| currency | string | 必须   | 币种，目前支持：USDC |

- 请求参数示例：
  
  ```json
  {
    "currency": "USDC"
  }
  ```

- 响应参数：

| 属性名称 | 属性类型    | 是否必须 | 说明                             |
|:---- |:------- |:---- |:------------------------------ |
| code | int     | 必须   | 0：成功；其他：异常                     |
| msg  | string     | 必须   | code=0时，msg=""；code=其他时，表示异常信息 |
| data | Balance | 可选   | code=0时，返回的余额JSON对象            |

Balance

| 属性名称    | 属性类型   | 是否必须 | 说明  |
|:------- |:------ |:---- |:--- |
| balance | string | 必须   | 余额  |

- 响应示例:
  
  ```json
  {
    "code": 0,
    "msg": "",
    "data": {
      "balance": "421.3000000"
    }
  }
  ```

## 接口响应的code说明


| code返回值 | 说明          |
|:--------|:------------|
| 0       | 成功          |
| 1001    | 余额不足        |
| 1002    | 支付币种和商品不符   |
| 1003    | 商品没有找到      |
| 1004    | 订单  没有找到    |
| 1005    | 商户预付费账户没有找到 |
| 1006    | Token尚未支持   |
| 1007    | 订单的套餐没有找到   |
| 1008    | 商户没有找到      |
| 1009    | 商户不可用       |
| 其他      | 其他错误        |


## esim主动推送服务
### 订单状态变更回调接口

商户，除了可以主动轮询订单的结果，还可以在下单请求参数中，填写callBackUrl，以便esim-topup回调。回调商户时，将用esim-topup服务的私钥对JONS数据进行签名。

- 请求路径： 商户下单请求中填写的callBackUrl
- 回调请求参数：

-- header 参数

| header参数     | 属性类型   | 是否必须 | 示例                                          |
|:-------------|:------ |:---- |:--------------------------------------------|
| Content-Type | String | 必须   | application/json;charset=UTF-8              |
| signature    | String | 必须   | esim-topup服务对推送JSON数据包的签名（算法：SHA256withRSA） |

-- body 参数

| 属性名称 | 属性类型         | 是否必须 | 说明              |
|:-----|:-------------|:---- |:----------------|
| N/A  | OrderStatus[] | 必须   | OrderStatus的数组 |


OrderStatus

| 属性名称         | 属性类型   | 是否必须 | 说明                                                                                                                                                                                                                                                  |
|:-------------|:------ |:---- |:----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| merchantOrderRef  | string | 必须   | 商户的订单编号                                                                                                                                                                                                                                            |
| status       | string | 必须   | 订单状态：  <br/>PROCESSING：处理中  <br/>FAILED_PAY_FAILED：失败（支付失败，无需退款） <br/>FAILED_REFUNDING：失败（退款中） <br/>FAILED_REFUNDED：失败（完成退款） <br/>SUCCESS：成功  |
| description  | string | 可选   | 描述...                                                                                                                                                                                                                                               |
| createTime   | string | 可选   | 订单创建时间（0时区）                                                                                                                                                                                                                                         |
| finishTime   | string | 可选   | 订单结束时间（0时区），当status = FAILED_PAY_FAILED / SUCCESS / FAILED_REFUNDED 时订单结束，才有此值                                                                                                                                                                                  |
| createTxHash | string | 可选   | 链上转账交易hash                                                                                                                                                                                                                                          |
| refundTxHash | string | 可选   | 链上退款交易hash                                                                                                                                                                                                                                          |
| qrcode       | QrCode | 可选   | status=SUCCESS时， 订单中ESIM卡的二维码JSON对象                                                                                                                                                                                                                 |

QrCode

| 属性名称          | 属性类型   | 是否必须 | 说明                                                                                |
|:------------- |:------ |:---- |:----------------------------------------------------------------------------------|
| qrcodeContent | string | 必须   | esim卡激活信息，如：LPA:1$SECSMSMINIAPP.EASTCOMPEACE.COM$5C330855515E4E71912FCBBA7ECFF852 |
| validTime     | string | 必须   | 激活信息的有效期（0时区），如："2025-04-13 16:42:01"                                             |

- 请求参数示例：

  ```json
  [
    {
      "merchantOrderRef": "merchantOrderRef_0021",
      "status": "SUCCESS",
      "description": "xxx",
      "createTxHash": "0xc531291e1ac091c82765a84de5609aaa55f6735bc6ba24251e81accd04078e9a",
      "qrcode": {
        "qrcodeContent": "LPA:1$SECSMSMINIAPP.EASTCOMPEACE.COM$5C330855515E4E71912FCBBA7ECFF852",
        "validTime": "2025-04-13 16:42:01"
      }
    }
  ]
  ```

- 响应参数：

| 属性名称 | 属性类型   | 是否必须 | 说明                             |
|:---- |:-------|:---- |:------------------------------ |
| code | int    | 必须   | 0：成功；其他：异常                     |
| msg  | string | 必须   | code=0时，msg=""；code=其他时，表示异常信息 |

- 响应示例:

  ```json
  {
    "code": 0,
    "msg": ""
  }
  ```