package com.topos.esim.api.task;


import com.topos.esim.common.SystemConfig;
import com.topos.esim.common.exception.*;
import com.topos.esim.dao.entity.MerchantProduct;
import com.topos.esim.dao.entity.Orders;
import com.topos.esim.service.MerchantService;
import com.topos.esim.service.OrderService;
import com.topos.esim.service.openapi.OpenApiService;
import com.topos.esim.service.openapi.request.CreateEsimOrderRequest;
import com.topos.esim.service.openapi.request.OrderLine;
import com.topos.esim.service.openapi.response.CreatePurchaseOrderResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class SubmitChannelTask {
    @Resource
    private OrderService orderService;

    @Resource
    private MerchantService merchantService;

    @Resource
    private OpenApiService openApiService;

    @Resource
    private SystemConfig systemConfig;

    @Resource
    private ThreadPoolTaskExecutor threadPoolExecutor;

    private CountDownLatch countDownLatch;


    @Scheduled(initialDelayString = "${SubmitChannelTask.initDelay}", fixedDelayString = "${SubmitChannelTask.fixedDelay}")
    public void submitChannel() {

        log.debug("开始SubmitChannelTask");
        //todo: 不需要判断是否下架。万一供应商已经下架，也可以正常退款。那下次用户又购买时，如果供应商没有推送库存下架，那还是会重复相同的现象：用户可以下单，但是又失败。
        List<Orders> ordersList = orderService.listTopByStatus(systemConfig.getTaskBatchSize(), Orders.Status.PREPAY_SUCCESS, Orders.Status.SUBMIT_FAIL);

        log.debug("一共有：{}订单需要提交到供应商", ordersList.size());
        if(ordersList.isEmpty()) {
            return;
        }

        StopWatch stopWatch = new StopWatch("SubmitChannelTaskWatch");

        List<Orders> submitSuccessList = new ArrayList<>();
        List<Orders> submitFailedList = new ArrayList<>();

        countDownLatch = new CountDownLatch(ordersList.size());

        for(Orders orders : ordersList){

            try{
                stopWatch.start("to execute orderID:" + orders.getId());
                threadPoolExecutor.execute(new OrdersConsumer(orders));
                stopWatch.stop();
            } catch (java.util.concurrent.RejectedExecutionException e) {
                //如果任务被拒绝，则休息一段时间后，重新把此消息加入数据队列（不是任务队列）
                log.warn("线程池工作任务队列已满，当前向供应商下单的任务orderId:{}被丢弃，并暂停向线程池工作队列提交新的任务", orders.getId());
                try {
                    TimeUnit.SECONDS.sleep(2);
                } catch (InterruptedException ex) {
                    log.error(ex.getMessage(), ex);
                } finally {
                    //任务被丢弃，也需要countDown
                    countDownLatch.countDown();
                }

            }
            /*try {
                EsimProduct esimProduct = productService.findEsimProductByProductCode(orders.getProductCode());
                CreateEsimOrderRequest request = new CreateEsimOrderRequest();
                request.setCustomer_order_ref(orders.getOrderRef());
                request.setPayment_method("prepaid");

                OrderLine orderLine = new OrderLine();
                orderLine.setCustomer_order_line_ref(orders.getOrderRef());
                orderLine.setProduct_code(esimProduct.getOriginVariantCode());
                orderLine.setProduct_uom_qty(orders.getQty());

                request.setOrder_lines(Collections.singletonList(orderLine));

                String watchTask = "watchTask create orderID:" + orders.getId();
                stopWatch.start(watchTask);
                CreatePurchaseOrderResponse response = openApiService.createPurchaseOrder(request);
                stopWatch.stop();
                if(response.getWallet_balance().compareTo(systemConfig.getMinEsimBalanceAtSupplier()) < 0){
                    log.warn("Warning: The account balance of eSIM at the supplier is approaching the warning value!");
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
            }*/
        }

        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }


        log.debug(stopWatch.prettyPrint());

        /*if(!submitSuccessList.isEmpty()){
            orderService.batchUpdate4submitSuccess(submitSuccessList);
        }
        if(!submitFailedList.isEmpty()){
            orderService.batchUpdate4submitFailed(submitFailedList);
        }*/

    }


    class OrdersConsumer implements Runnable {
        private final Orders orders;

        public OrdersConsumer(Orders orders) {
            this.orders = orders;
        }

        @Override
        public void run() {
            try {

                //提交次数+1
                orders.setSubmitSupplierTimes(orders.getSubmitSupplierTimes() + 1);

                //检查商户是否还没下架
                MerchantProduct merchantProduct = merchantService.checkMerchantProductDetailByMerchantIdAndProductCode(orders.getMerchantId(), orders.getProductCode());

                //检查供应商产品的实时价格
                BigDecimal latestSupplyPrice = openApiService.getProductPrice(merchantProduct.getEsimProduct().getOriginVariantCode());
                int result = latestSupplyPrice.compareTo(merchantProduct.getRetailPrice());
                if (result > 0) {
                    log.error("订单失败, orderId:{}，供应商处的实时价格: {}， 高于系统零售价格:{}", orders.getId(), latestSupplyPrice, merchantProduct.getRetailPrice());
                    throw new LowRetailPrice();
                }

                CreateEsimOrderRequest request = new CreateEsimOrderRequest();
                request.setCustomer_order_ref(orders.getOrderRef());
                request.setPayment_method("prepaid");

                OrderLine orderLine = new OrderLine();
                orderLine.setCustomer_order_line_ref(orders.getOrderRef());
                orderLine.setProduct_code(merchantProduct.getEsimProduct().getOriginVariantCode());
                orderLine.setProduct_uom_qty(orders.getQty());

                request.setOrder_lines(Collections.singletonList(orderLine));


                CreatePurchaseOrderResponse response = openApiService.createPurchaseOrder(request);

                if (response.getWallet_balance().compareTo(systemConfig.getMinEsimBalanceAtSupplier()) < 0) {
                    log.warn("Warning: The account balance of eSIM at the supplier is approaching the warning value!");
                }

                if (response.getAmount_total() != null && response.getAmount_total().compareTo(BigDecimal.ZERO) > 0 && response.getAmount_total().compareTo(orders.getSupplyAmount()) != 0) {
                    log.warn("supply price may be changed, productCode:{}, supplyAmount:{}, supplyAmount synced:{}", orders.getProductCode(), orders.getSupplyAmount(), response.getAmount_total());
                    orders.setSupplyAmount(response.getAmount_total());
                }

                orders.setStatus(Orders.Status.SUBMIT_SUCCESS);
                orders.setStatusDesc("");
            }catch (LowRetailPrice e){
                log.error("供应商实时价格，高于系统零售价格。订单失败，需要退款，orderId: {}", orders.getId());
                orders.setStatus(Orders.Status.RECHARGE_FAIL);
                orders.setStatusDesc("供应商实时价格，高于系统零售价格");
            }catch (ProductNotFound e){
                log.error("商户的商品不存在或已经下架，需要退款，orderId: {}", orders.getId());
                orders.setStatus(Orders.Status.RECHARGE_FAIL);
                orders.setStatusDesc("商户的商品不存在或已经下架");
            }catch (SupplierOrderExist e) {
                log.error("供应商订单已经存在，无需重复提交 orderId: {}", orders.getId());
                orders.setRetailAmount(orders.getRetailPrice().multiply(new BigDecimal(orders.getQty())));
                orders.setStatus(Orders.Status.SUBMIT_SUCCESS);
                orders.setStatusDesc("");

            }catch (SupplierCreateOrderFailed e) {
                log.error("供应商创建订单失败，需要退款，orderId: {}", orders.getId());
                orders.setStatus(Orders.Status.RECHARGE_FAIL);
                orders.setStatusDesc(StringUtils.substring(e.getMessage(), 0, 255));

            }catch (Exception e) {
                log.error("向供应商提交订单异常，需重试", e);
                orders.setStatus(Orders.Status.SUBMIT_FAIL);
                orders.setStatusDesc(StringUtils.substring(e.getMessage(), 0, 255));
            } finally {
                //只更新一个表
                try {
                    orderService.update(orders);
                }catch (Throwable e){
                    log.error("SubmitChannelTask保存数据出错", e);
                }
                countDownLatch.countDown();
            }
        }
    }
}
