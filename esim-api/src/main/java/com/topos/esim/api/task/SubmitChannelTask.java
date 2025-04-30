package com.topos.esim.api.task;

import com.topos.esim.common.exception.BizException;
import com.topos.esim.dao.entity.EsimOrder;
import com.topos.esim.service.EsimOrderService;
import com.topos.esim.service.openapi.OpenApiService;
import com.topos.esim.service.openapi.request.CreateEsimOrderRequest;
import com.topos.esim.service.openapi.request.OrderLine;
import com.topos.esim.service.openapi.response.CreatePurchaseOrderResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
@Slf4j
@Component
public class SubmitChannelTask {
    @Resource
    private EsimOrderService esimOrderService;

    @Resource
    private OpenApiService openApiService;

    @Scheduled(initialDelayString = "${SubmitChannelTask.initDelay}", fixedDelayString = "${SubmitChannelTask.fixedDelay}")
    public void submitChannel() {

        log.debug("开始SubmitChannelTask");
        List<EsimOrder> esimOrderList = esimOrderService.listByStatus(EsimOrder.Status.PREPAID);

        log.debug("一共有：{}订单需要提交到充值服务", esimOrderList.size());
        if(esimOrderList.isEmpty()) {
            return;
        }

        List<EsimOrder> submitList = new ArrayList<>();

        for(EsimOrder esimOrder : esimOrderList){
            try {

                CreateEsimOrderRequest request = new CreateEsimOrderRequest();
                request.setCustomer_order_ref(String.valueOf(esimOrder.getId()));
                request.setPayment_method("prepaid");

                OrderLine orderLine = new OrderLine();
                orderLine.setCustomer_order_line_ref(String.valueOf(esimOrder.getId()));
                orderLine.setProduct_code(esimOrder.getVariantCode());
                orderLine.setProduct_uom_qty(esimOrder.getQty());

                request.setOrder_lines(Collections.singletonList(orderLine));


                CreatePurchaseOrderResponse response = openApiService.createPurchaseOrder(request);

                esimOrder.setCurrency(response.getCurrency());
                esimOrder.setAmount(response.getAmount_total());
                esimOrder.setStatus(EsimOrder.Status.SUBMIT_SUCCESS);

                submitList.add(esimOrder);
            }catch (BizException e){
                esimOrder.setStatus(EsimOrder.Status.SUBMIT_FAIL);
                submitList.add(esimOrder);
            }catch (Exception e){

                log.error("call open openapi(create_purchase_order) failed", e);
            }
        }

        if(!submitList.isEmpty()){
            esimOrderService.batchUpdate4submit(submitList);
        }

    }
}
