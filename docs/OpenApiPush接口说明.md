
## 接入说明

所有请求都必须是POST请求，http-header必须有如下参数：

| header参数  | 属性类型      | 是否必须 | 示例                                                                                                                           |
|:----------|:----------|:-----|:-----------------------------------------------------------------------------------------------------------------------------|
| api-key   | String    | 必须   | 每个接入的api-key                                                                                                                 |
| nonce     | String      | 必须   | 每个接入方的每次请求的nonce需要唯一，可以是时间戳，订单号，UUID等                                                                                        |
| timestamp | long      |必须| 每个请求的时间戳(毫秒），esim-topup将会和服务端系统时间做比较，相差太大（大于5分钟）将认为是非法请求                                                                     |
| signature | String |必须| 请求的HmacSHA256签名，签名规则如下：<br/>api-key + timestamp + nonce + request_param1 + request_param2...<br/>具体request_param1...参考具体接口说明 |

- 分配给OPEN-API的api-key：c17d38da-359f-4daa-9ed4-cb5ccfe601fb

- 分配给OPEN-API的api-secret：f4f27059-329a-47cb-ac5b-ddc485448e36

## 接口说明

### 接收openApi的推送数据
请求路径: /esim/sync
- 请求消息：SyncData

| 属性名称   |属性类型| 是否必须 | 示例                                                                                                                          |
|:-------|:-----|:-----|:----------------------------------------------------------------------------------------------------------------------------|
| action |String| 必须| 必须是其中之一：<br/>accept_product_info_from_internal<br/>accept_product_price_from_internal<br/>accept_order_status_from_internal |
| data   |String| 必须| 推送的数据                                                                                                                       |

- header signature签名数据：api-key + timestamp + nonce + action + data
  示例：
```json
{
  "action": "accept_product_price_from_internal",
  "data": "[{\"product_code\":\"93c398f7-735d-4b37-8c54-9278292c29a3\",\"price\":9.9,\"currency\":\"CNY\"}]"
}
```


- 响应消息:
```json
{
    "status": "ok",
    "message": "操作成功"
}
```
