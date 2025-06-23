package com.topos.esim.api.task;


import com.topos.esim.common.SystemConfig;
import com.topos.esim.common.exception.SubmitFailedCauseOderIdExist;
import com.topos.esim.dao.entity.EsimProduct;
import com.topos.esim.dao.entity.Orders;
import com.topos.esim.service.OrderService;
import com.topos.esim.service.ProductService;
import com.topos.esim.service.chain.impl.ReusableStandardCollateralPaymentContractImpl;
import com.topos.esim.service.openapi.OpenApiService;
import com.topos.esim.service.openapi.request.CreateEsimOrderRequest;
import com.topos.esim.service.openapi.request.OrderLine;
import com.topos.esim.service.openapi.response.CreatePurchaseOrderResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;

@Slf4j
@Component
public class SubmitChannelTask {
    @Resource
    private OrderService orderService;


    @Resource
    private ProductService productService;

    @Resource
    private OpenApiService openApiService;

    @Resource
    private SystemConfig systemConfig;


    @Autowired
    private ReusableStandardCollateralPaymentContractImpl reusableStandardCollateralPaymentContractImpl;

    @Scheduled(initialDelayString = "${SubmitChannelTask.initDelay}", fixedDelayString = "${SubmitChannelTask.fixedDelay}")
    public void submitChannel() {

        log.debug("开始SubmitChannelTask");
        //List<Orders> ordersList = orderService.listByStatus(Orders.Status.PREPAY_SUCCESS, Orders.Status.SUBMIT_FAIL);
        List<Orders> ordersList = orderService.listByStatus(Orders.Status.PREPAY_SUCCESS);

        log.debug("一共有：{}订单需要提交到充值服务", ordersList.size());
        if(ordersList.isEmpty()) {
            return;
        }

        List<Orders> submitSuccessList = new ArrayList<>();
        List<Orders> submitFailedList = new ArrayList<>();

        for(Orders orders : ordersList){
            try {
                EsimProduct esimProduct = productService.findEsimProductByProductCode(orders.getProductCode());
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

                submitSuccessList.add(orders);
            }catch (SubmitFailedCauseOderIdExist e) {
                log.error("订单重复提交，需要退款，orderId: {}", orders.getId());
                orders.setStatus(Orders.Status.RECHARGE_FAIL);
                orders.setStatusDesc(StringUtils.substring(e.getMessage(), 0, 255));
                submitFailedList.add(orders);
            }catch (Exception e) {
                log.error("call open openapi(create_purchase_order) failed", e);
                orders.setStatus(Orders.Status.SUBMIT_FAIL);
                if (StringUtils.length(e.getMessage()) > 256) {
                    orders.setStatusDesc(StringUtils.substring(e.getMessage(), 0, 255));
                } else {
                    orders.setStatusDesc(e.getMessage());
                }
                submitFailedList.add(orders);
            }
        }

        if(!submitSuccessList.isEmpty()){
            orderService.batchUpdate4submitSuccess(submitSuccessList);
        }
        if(!submitFailedList.isEmpty()){
            orderService.batchUpdate4submitFailed(submitFailedList);
        }

    }
}
