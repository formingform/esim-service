package com.topos.esim.service.eventbus;

import com.google.common.eventbus.Subscribe;
import com.topos.esim.common.eventbus.EventBusListener;
import com.topos.esim.dao.entity.EsimOrder;
import com.topos.esim.service.EsimOrderService;
import com.topos.esim.service.eventbus.event.SubmitSuccessEsimOrder;
import com.topos.esim.service.openapi.OpenApiService;
import com.topos.esim.service.openapi.request.GetSaleOrderStatusRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;


@Component
@EventBusListener
@Slf4j
public class EsimOrderSubscriber {

    @Resource
    private OpenApiService openApiService;

    @Resource
    private EsimOrderService esimOrderService;

    /**
     * 向openApi下单后，需要等待一定时间，才能得到openApi的处理结果。
     * 事件订阅的处理方式：
     * 方式1：
     *  来一个事件，就执行一次。并且，线程一开始，就sleep一段时间t（因为openApi处理需要事件），然后再查询结果，如果结果还是在处理中，则把此订单继续触发相同事件。（相当于一个间隔时间为t的定时任务）
     * 方式2：
     *  来第一个事件时，启动一个计时器t，在此时间内，只收集订阅的事件，而暂时不处理，到计时器结束，则一起查询订单结果。如果有些订单的结果还在处理中，则把此订单继续触发相同事件。（这也是相当于一个间隔时间为t的定时任务）
     *
     * 所以，这种不是即时有处理结果的，不适用事件总线来处理。继续沿用定时任务的方式来处理。
     *
     *
     * @param submitSuccessEsimOrder
     */
    @Subscribe
    public void processSubmitSuccessEsimOrder(SubmitSuccessEsimOrder submitSuccessEsimOrder) {

        GetSaleOrderStatusRequest request = new GetSaleOrderStatusRequest();
        request.setCustomer_order_ref(Collections.singletonList(String.valueOf(submitSuccessEsimOrder.getId())));

        List<com.topos.esim.service.openapi.response.SaleOrder> saleOrderList = openApiService.getSaleOrderStatus(request);

        if(saleOrderList == null || saleOrderList.isEmpty()){
            return;
        }
        com.topos.esim.service.openapi.response.SaleOrder saleOrder = saleOrderList.get(0);

        if(saleOrder!=null && saleOrder.getOrder_lines()!=null && saleOrder.getOrder_lines().size()==1) {
            if (saleOrder.getOrder_lines().get(0) != null){
                if ("delivered".equalsIgnoreCase(saleOrder.getOrder_lines().get(0).getStatus()) ) { //成功
                    esimOrderService.updateStatus(Long.parseLong(saleOrder.getCustomer_order_ref()), EsimOrder.Status.RECHARGE_SUCCESS);

                } else if ("cancel".equalsIgnoreCase(saleOrder.getOrder_lines().get(0).getStatus())) { //充值失败
                    esimOrderService.updateStatus(Long.parseLong(saleOrder.getCustomer_order_ref()), EsimOrder.Status.RECHARGE_FAIL);
                }
            }
        }

    }
}
