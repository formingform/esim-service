package com.topos.esim.api.task;

import lombok.extern.slf4j.Slf4j;


/**
 * 不需要单独一个查询套餐激活二维码的任务。
 * 在QuerychannelTask任务中，查询订单状态时，如果成功，会返回套餐二维码的内容
 *
 */
@Slf4j
//@Component
public class QueryChannelQrCodeTask {
    /*@Resource
    private EsimOrderService esimOrderService;

    @Resource
    private OpenApiService openApiService;

    @Scheduled(initialDelayString = "${QueryChannelTask.initDelay}", fixedDelayString = "${QueryChannelTask.fixedDelay}")
    public void queryChannel() {
        log.debug("开始QueryChannelQrCodeTask");
        List<EsimOrder> esimOrderList = esimOrderService.listByStatus(EsimOrder.Status.RECHARGE_SUCCESS);

        log.debug("一共有：{}订单需要查询激活二维码", esimOrderList.size());

        if(esimOrderList.isEmpty()){
            return;
        }

        List<String> orderIdList = esimOrderList.stream().map(esimOrder -> String.valueOf(esimOrder.getId())).toList();
        GetSaleOrderEsimQrcodeRequest request = new GetSaleOrderEsimQrcodeRequest();
        request.setCustomer_order_ref(String.join(",", orderIdList));

        List<com.topos.esim.service.openapi.response.SaleOrderEsimQrcode> saleOrderEsimQrcodeList = openApiService.getSaleOrderEsimQrcode(request);

        List<OrderQrcode> qrcodeList = new ArrayList<OrderQrcode>();

        if(!saleOrderEsimQrcodeList.isEmpty()){
            for(com.topos.esim.service.openapi.response.SaleOrderEsimQrcode qrcodeResponse : saleOrderEsimQrcodeList){
                OrderQrcode orderQrcode = new OrderQrcode();
                orderQrcode.setEsimOrderId(Long.parseLong(qrcodeResponse.getCustomer_order_ref()));
                orderQrcode.setQrcodeUrl(qrcodeResponse.getQrcode_url());
                    if(!qrcodeResponse.getQrcode().isEmpty() && qrcodeResponse.getQrcode().get(0) != null) {
                        Qrcode qrcode = qrcodeResponse.getQrcode().get(0);
                        orderQrcode.setUid(qrcode.getUid());
                        orderQrcode.setPlanId(qrcode.getPlan_id());
                        orderQrcode.setQrcodeContent(qrcode.getQrCodeContent());
                        orderQrcode.setApn(qrcode.getApn());
                        orderQrcode.setPuk(qrcode.getPuk());
                        orderQrcode.setValidTime(qrcode.getValidTime());
                        orderQrcode.setStatus(qrcode.getState());
                    }

            }
        }

        if(!qrcodeList.isEmpty()){
            esimOrderService.saveOrderQrCode(qrcodeList);
        }
    }*/
}
