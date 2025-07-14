package com.topos.esim.api.task;


import com.topos.esim.common.SystemConfig;
import com.topos.esim.common.exception.SupplierCreateOrderFailed;
import com.topos.esim.common.exception.SupplierOrderExist;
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
import java.math.BigDecimal;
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
        List<Orders> ordersList = orderService.listByStatus(Orders.Status.PREPAY_SUCCESS, Orders.Status.SUBMIT_FAIL);

        log.debug("一共有：{}订单需要提交到供应商", ordersList.size());
        if(ordersList.isEmpty()) {
            return;
        }

        List<Orders> submitSuccessList = new ArrayList<>();
        List<Orders> submitFailedList = new ArrayList<>();

        for(Orders orders : ordersList){
            try {
                EsimProduct esimProduct = productService.findEsimProductByProductCode(orders.getProductCode());
                CreateEsimOrderRequest request = new CreateEsimOrderRequest();
                request.setCustomer_order_ref(orders.getOrderRef());
                request.setPayment_method("prepaid");

                OrderLine orderLine = new OrderLine();
                orderLine.setCustomer_order_line_ref(orders.getOrderRef());
                orderLine.setProduct_code(esimProduct.getOriginVariantCode());
                orderLine.setProduct_uom_qty(orders.getQty());

                request.setOrder_lines(Collections.singletonList(orderLine));

                CreatePurchaseOrderResponse response = openApiService.createPurchaseOrder(request);
                if(response.getWallet_balance().compareTo(systemConfig.getMinEsimBalanceAtSupplier()) < 0){
                    log.warn("Warning: The wallet balance of eSIM at the supplier is less than {}!", systemConfig.getMinEsimBalanceAtSupplier());
                }

                if(response.getAmount_total()!=null && response.getAmount_total().compareTo(BigDecimal.ZERO)>0 && response.getAmount_total().compareTo(orders.getSupplyAmount())!=0){
                    log.warn("supply price may be changed, productCode:{}, supplyAmount:{}, supplyAmount synced:{}", orders.getProductCode(), orders.getSupplyAmount(), response.getAmount_total());
                    orders.setSupplyAmount(response.getAmount_total());
                }

                orders.setStatus(Orders.Status.SUBMIT_SUCCESS);
                orders.setStatusDesc("");
                submitSuccessList.add(orders);
            }catch (SupplierOrderExist e) {
                log.error("供应商订单已经存在，无需重复提交 orderId: {}", orders.getId());
                orders.setRetailAmount(orders.getRetailPrice().multiply(new BigDecimal(orders.getQty())));
                orders.setStatus(Orders.Status.SUBMIT_SUCCESS);
                orders.setStatusDesc("");
                submitSuccessList.add(orders);
            }catch (SupplierCreateOrderFailed e) {
                log.error("供应商创建订单失败，需要退款，orderId: {}", orders.getId());
                orders.setStatus(Orders.Status.RECHARGE_FAIL);
                orders.setStatusDesc(StringUtils.substring(e.getMessage(), 0, 255));
                submitFailedList.add(orders);
            }catch (Exception e) {
                log.error("向供应商提交订单异常，需重试", e);
                orders.setStatus(Orders.Status.SUBMIT_FAIL);
                orders.setStatusDesc(StringUtils.substring(e.getMessage(), 0, 255));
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
