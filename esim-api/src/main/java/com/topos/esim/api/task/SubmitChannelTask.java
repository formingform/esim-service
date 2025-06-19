package com.topos.esim.api.task;


import com.topos.esim.common.SystemConfig;
import com.topos.esim.common.exception.BizException;
import com.topos.esim.common.exception.SubmitFailedCauseOderIdExist;
import com.topos.esim.dao.entity.EsimProduct;
import com.topos.esim.dao.entity.Orders;
import com.topos.esim.service.OrderService;
import com.topos.esim.service.ProductService;
import com.topos.esim.service.openapi.OpenApiService;
import com.topos.esim.service.openapi.request.CreateEsimOrderRequest;
import com.topos.esim.service.openapi.request.OrderLine;
import com.topos.esim.service.openapi.response.CreatePurchaseOrderResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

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

    private Map<Long, Integer> submitMap = new HashMap();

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
                if(submitMap.containsKey(orders.getId())){
                    submitMap.put(orders.getId(), submitMap.get(orders.getId()) + 1);
                }else{
                    submitMap.put(orders.getId(), 1);
                }

                if(submitMap.get(orders.getId()) > systemConfig.getSubmitRetryTimes()){
                    if(systemConfig.isRefundIfSubmitFailed()) {
                        orders.setStatus(Orders.Status.RECHARGE_FAIL);
                        orders.setStatusDesc("auto refund cause submit failed");
                    }else{
                        orders.setStatus(Orders.Status.SUBMIT_FAIL);
                        orders.setStatusDesc("reach retry times");
                    }
                    submitFailedList.add(orders);
                }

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

                submitSuccessList.add(orders);
            }catch (SubmitFailedCauseOderIdExist e){
                //单号重复，准备退款
                orders.setStatus(Orders.Status.RECHARGE_FAIL);
                orders.setStatusDesc("auto refund cause duplicate order id");
                submitFailedList.add(orders);

/*            }catch (BizException e){
                orders.setStatus(Orders.Status.SUBMIT_FAIL);
                if(StringUtils.length(e.getMessage())>256){
                    orders.setStatusDesc(StringUtils.substring(e.getMessage(), 0, 255));
                }else{
                    orders.setStatusDesc(e.getMessage());
                }
                submitFailedList.add(orders);*/
            }catch (Exception e){
                log.error("call open openapi(create_purchase_order) failed", e);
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
