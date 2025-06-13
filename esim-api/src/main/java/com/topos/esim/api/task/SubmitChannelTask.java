package com.topos.esim.api.task;

import com.topos.esim.common.exception.BizException;
import com.topos.esim.dao.entity.EsimProduct;
import com.topos.esim.dao.entity.Orders;
import com.topos.esim.service.OrderService;
import com.topos.esim.service.ProductService;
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
    private OrderService orderService;


    @Resource
    private ProductService productService;

    @Resource
    private OpenApiService openApiService;

    @Scheduled(initialDelayString = "${SubmitChannelTask.initDelay}", fixedDelayString = "${SubmitChannelTask.fixedDelay}")
    public void submitChannel() {

        log.debug("开始SubmitChannelTask");
        List<Orders> ordersList = orderService.listByStatus(Orders.Status.PREPAY_SUCCESS, Orders.Status.SUBMIT_FAIL);

        log.debug("一共有：{}订单需要提交到充值服务", ordersList.size());
        if(ordersList.isEmpty()) {
            return;
        }

        List<Orders> submitList = new ArrayList<>();

        for(Orders orders : ordersList){
            try {

                EsimProduct esimProduct = productService.findEsimProductByProductId(orders.getProductId());

                CreateEsimOrderRequest request = new CreateEsimOrderRequest();
                request.setCustomer_order_ref(String.valueOf(orders.getId()));
                request.setPayment_method("prepaid");

                OrderLine orderLine = new OrderLine();
                orderLine.setCustomer_order_line_ref(String.valueOf(orders.getId()));
                orderLine.setProduct_code(esimProduct.getOriginVariantCode());
                orderLine.setProduct_uom_qty(orders.getQty());

                request.setOrder_lines(Collections.singletonList(orderLine));


                CreatePurchaseOrderResponse response = openApiService.createPurchaseOrder(request);

                orders.setSupplyAmount(response.getAmount_total());
                orders.setStatus(Orders.Status.SUBMIT_SUCCESS);

                submitList.add(orders);
            }catch (BizException e){
                orders.setStatus(Orders.Status.SUBMIT_FAIL);
                submitList.add(orders);
            }catch (Exception e){

                log.error("call open openapi(create_purchase_order) failed", e);
            }
        }

        if(!submitList.isEmpty()){
            orderService.batchUpdate4submit(submitList);
        }

    }
}
