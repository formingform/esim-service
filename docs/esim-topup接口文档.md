
## 接入说明
所有请求都必须是POST请求，http-header必须有如下参数：

| header参数  | 属性类型      | 是否必须 | 示例                                                                                                                                             |
|:----------|:----------|:-----|:-----------------------------------------------------------------------------------------------------------------------------------------------|
| api-key   | String    | 必须   | 每个接入的api-key                                                                                                                                   |
| nonce     | String      | 必须   | 每个接入方的每次请求的nonce需要唯一，可以是时间戳，订单号，UUID等                                                                                                          |
| timestamp | long      |必须| 每个请求的时间戳(毫秒），esim-topup将会和服务端系统时间做比较，相差太大（大于5分钟）将认为是非法请求                                                                                       |
| signature | String |必须| 请求的HmacSHA256签名，签名规则如下：<br/>api-key + timestamp + nonce + request_param1 + request_param2...<br/>具体request_param参数,参考具体接口说明.注意:如果某些参数是空,则用空串连接 |


## 接口说明

### 查询支持的国家代码
- 请求路径: /getCountry
- 请求消息：N/A
- header signature签名数据：api-key + timestamp + nonce
- 响应消息：
```json
{
    "code": 0,
    "data": [
      {
        "id": 1,
        "iso": "CN",
        "name": "China",
        "cnName": "中国"
      }
    ],
    "msg": ""
}
```



### 查询充值套餐
- 请求路径： /getProduct
- 请求消息: GetProductRequest

|属性名称|属性类型| 是否必须             | 示例 |
|:-----|:-----|:-----------------|:---|
|country_iso|String| 可选，如果不输入，则查询所有产品 | CN |


- header signature签名数据：api-key + timestamp + nonce + country_iso

示例：
```json
{"country_iso":"CN"}
```
- 响应消息:
```json
{
    "code": 0,
    "data": [
      {
        "accessoryDataProduct": "['xxx', 'xxx']",
        "accessoryDataProductList": [
          "string"
        ],
        "createTime": "2025-04-30T07:28:01.073Z",
        "descriptionSale": "string",
        "dynamicFields": {},
        "id": 1,
        "name": "Pelita 1000MB总量型测试套餐1",
        "offShelve": true,
        "photosLink": "http://cloud.simmesh.com/s/7QMpkgng2iMaN9E/download",
        "productAttributes": [
          {
            "code": "billing_period",
            "name": "计费周期",
            "productCode": "93c398f7-735d-4b37-8c54-9278292c29a3",
            "valueList": [
              "string"
            ],
            "values": "[1,2,3]"
          }
        ],
        "productCode": "93c398f7-735d-4b37-8c54-9278292c29a3",
        "productParameters": [
          {
            "code": "string",
            "dynamicFields": {},
            "name": "string",
            "productCode": "string",
            "value": "string"
          }
        ],
        "productType": "esim",
        "requiredUid": true,
        "updateTime": "2025-04-30T07:28:01.073Z",
        "variants": [
          {
            "createTime": "2025-04-30T07:28:01.073Z",
            "currency": "CNY",
            "dynamicFields": {},
            "id": 1,
            "productCode": "93c398f7-735d-4b37-8c54-9278292c29a3",
            "supplyPrice": 9.9,
            "updateTime": "2025-04-30T07:28:01.073Z",
            "variantAttributes": [
              {
                "code": "billing_period",
                "name": "计费周期",
                "value": "30",
                "variantCode": "93c398f7-735d-4b37-8c54-9278292c29a3"
              }
            ],
            "variantCode": "93c398f7-735d-4b37-8c54-9278292c29a3",
            "variantName": "Americas 10 countries-3G/4G-3GB, 128kbps+eSIM Carrier of 90 days"
          }
        ],
        "websiteDescription": "*本产品不限流量，每日高速流量1GB，之后降速为128kbps <br>*支持热点分享 <br>*本产品覆盖的国家地区及网络运营商如下：<br>中国运营商为China Mobile，网络为4G/5G，APN：plus.4g 身份验证类型：CHAPss, APN类型：ai,sms233；"
      }
    ],
    "msg": ""
}
```

### 查询USDT余额
- 请求路径： /getUSDTBalance
- 请求消息： GetUSDTBalanceRequest

 | 属性名称               |属性类型| 是否必须 | 示例        |
 |:-------------------|:-----|:-----|:----------|
 | address |String| 必须| 0x012.... |

- header signature签名数据：api-key + timestamp + nonce + address

示例：
```json
{"address":"0x01"}
```

- 响应消息:
```json
{
    "code": 0,
    "data": "694.30000",
    "msg": ""
}
```
其中，data: "694.30000"，就是USDT余额，精确到小数点6位

### 下单充值
- 请求路径： /order/create
- 请求消息： CreateOrderRequest

TopWallet发起的充值

|属性名称| 属性类型   | 是否必须 | 示例                                                                                  |
 |:-----|:-------|:-----|:------------------------------------------------------------------------------------|
|country_iso| String | 必须   | KH                                                                                  |
|variant_list| PurchaseVariant | 必须   | ```[{"variant_code": "93c398f7-735d-4b37-8c54-9278292c29a3", "quantity": 1}]```     |
|receive_authorization| String | 必须   | 调用EIP3009协议合约中的transferWithAuthorization(...)的授权签名, 需要TopWallet准备此签名 |

预付费方发起的充值

|属性名称| 属性类型   | 是否必须 | 示例                                                                              |
|:-----|:-------|:-----|:--------------------------------------------------------------------------------|
|country_iso| String | 必须   | KH                                                                              |
|beneficial_account| String | 必须   | 最终受益人账户地址,用于交易所等接入方的预付费充值场景                                                     |
|variant_list| PurchaseVariant | 必须   | ```[{"variant_code": "93c398f7-735d-4b37-8c54-9278292c29a3", "quantity": 1}]``` |


PurchaseVariant结构参数说明

 |属性名称| 属性类型   |是否必须| 示例                                   |
 |:-----|:-------|:-----|:-------------------------------------|
 |variant_code| string |必须| 93c398f7-735d-4b37-8c54-9278292c29a3 |   
 |quantity| int    |必须|  1                                   |


- header signature签名数据：api-key + timestamp + nonce + country_iso + beneficial_account + variantCode1 + quantity1 + variantCode2 + quantity2... + receiveAuthorization

receiveAuthorization进一步说明：
这个请求参数，对于拥有钱包私钥的调用方来说，需要自己准备，按照EIP3009协议的receiveWithAuthorization(...)方法，准备授权签名数据。

from: 钱包地址
to: 充值合约地址
validAfter / validBefore，有效时间戳（单位要和链上时间戳单位相同：PlatON是毫秒）
nonce：对from来说，必须是唯一的，调用方可以维护一个钱包地址为基础的自增ID，或者UUID
v,r,s: ECDSA签名后的V, R, S

参考合约方法receiveWithAuthorization():
```json
/**
 * @notice Receive a transfer with a signed authorization from the payer
 * @dev This has an additional check to ensure that the payee's address matches
 * the caller of this function to prevent front-running attacks. (See security
 * considerations)
 * @param from          Payer's address (Authorizer)
 * @param to            Payee's address
 * @param value         Amount to be transferred
 * @param validAfter    The time after which this is valid (unix time)
 * @param validBefore   The time before which this is valid (unix time)
 * @param nonce         Unique nonce
 * @param v             v of the signature
 * @param r             r of the signature
 * @param s             s of the signature
 */
function receiveWithAuthorization(
    address from,
    address to,
    uint256 value,
    uint256 validAfter,
    uint256 validBefore,
    bytes32 nonce,
    uint8 v,
    bytes32 r,
    bytes32 s
) external;
```


示例：
```json
{
  "country_iso": "CN",
  "receive_authorization": "0x00012",
  "variant_list": [
    {
      "variant_code": "93c398f7-735d-4b37-8c54-9278292c29a3",
      "quantity": 1
    }
  ]
}
```


- 响应消息:
```json
{
    "code": 0,
    "data": 1234,
    "msg": ""
}
```
其中，data: 1234是esim-topup的订单号


### 查询充值结果
- 请求路径： /order/getResult
- 请求消息： GetOrderResultRequest

| 属性名称                 | 属性类型 |是否必须| 示例                  |
|:---------------------|:-----|:-----|:--------------------|
| order_id              | LONG |必须| 订单编号列表：[1234, 1235] |
- 签名数据：api-key + timestamp + nonce + id1,id2,id3...
  例子：
```json
{"order_id": [10]}
```



- 响应消息：
```json
{
	"code": 0,
	"data": {
      [
          "order_id": 10,
          "amount": "40.50",
          "country_iso": "CN",
          "beneficial_account": "0x0102",
          "create_time": 1735715690000,
          "currency": "USDT",    
          "qrcodeContent": "string",
          "status": "SUCCESS",
          "tx_hash": "0xc531291e1ac091c82765a84de5609aaa55f6735bc6ba24251e81accd04078e9a"
      ]
    },
	"msg": ""
}
```
其中， status取值：
- ON_PROCESSING:充值中
- FAILED_ON_PREPAY:失败（预扣款失败）
- FAILED_AND_REFUND_REQUIRED:失败（退款失败）这种情况需重新退款
- FAILED:失败（退款成功）
- SUCCESS_AND_SETTLE_REQUIRED:成功（结算失败）这种情况需重新结算
- SUCCESS:成功（结算成功）

其中， 只有当status=SUCCESS时,qrcodeContent才有值

### 充值结果回调接口
接入方，除了主动轮询订单结果，还可以启动一个服务供esim-topup回调，通知的数据接口参考：order/getResult接口。
如果是有回调接口，则告知esim-topup，做必要的配置。


