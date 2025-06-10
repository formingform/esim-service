package com.topos.esim.service;

import com.alibaba.fastjson2.JSON;
import com.topos.esim.common.pojo.OrderResult;
import com.topos.esim.dao.entity.Orders;
import com.topos.esim.dao.mapper.OrdersMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class NotifyService {
    @Resource
    private OrdersMapper ordersMapper;


    @Resource
    private RestTemplate restTemplate;

    //需要配置spring.task.execution.pool
    @Async
    public void notifyCaller(){
        /*List<Orders> tobeNotfidyList = ordersMapper.list4notify();
        this.doNotify(tobeNotfidyList);*/
    }


    //需要配置spring.task.execution.pool
    @Async
    public void notifyCaller(List<String> finishSuccessContractOrderIdList, List<String> prepayFailTxHashList,  List<String> settleFailTxHashList, List<String> refundFailTxHashList){
        if(finishSuccessContractOrderIdList.isEmpty() && prepayFailTxHashList.isEmpty() && settleFailTxHashList.isEmpty() && refundFailTxHashList.isEmpty() ) {
           return;
        }

        /*List<Orders> tobeNotfidyList = new ArrayList<>();

        if(!finishSuccessContractOrderIdList.isEmpty()) {
            tobeNotfidyList.addAll(ordersMapper.list4notifyFinishSuccess(finishSuccessContractOrderIdList));
        }

        if(!prepayFailTxHashList.isEmpty()) {
            tobeNotfidyList.addAll(ordersMapper.list4notifyPrepayFail(prepayFailTxHashList));
        }


        if(!settleFailTxHashList.isEmpty()) {
            tobeNotfidyList.addAll(ordersMapper.list4notifySettleFail(settleFailTxHashList));
        }

        if(!refundFailTxHashList.isEmpty()) {
            tobeNotfidyList.addAll(ordersMapper.list4notifyRefundFail(refundFailTxHashList));
        }
*/
        //this.doNotify(tobeNotfidyList);
    }


    private void doNotify(List<Orders> tobeNotfidyList){
        if(!tobeNotfidyList.isEmpty()) {
            log.debug("共有：{}记录需要通知回调", tobeNotfidyList.size());
            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            List<Orders> notifiedList = new ArrayList<>();

            tobeNotfidyList.parallelStream().forEach(order -> {
                OrderResult result = Converter.convert2OrderResult(order);
                // 创建请求实体
                HttpEntity<OrderResult> request = new HttpEntity<>(result, headers);
                String url = (String)order.getField("callbackUrl");
                try {
                    String response = restTemplate.postForObject(url, request, String.class);
                    log.debug("回调通知成功,URL:{}, data:{}, 响应：{}", url, JSON.toJSONString(result), response);
                    notifiedList.add(order);
                }catch (Exception e){
                    log.error("回调通知失败,URL:{}, data:{}", url, JSON.toJSONString(result), e);
                }
            });

            /*if(!notifiedList.isEmpty() ) {
                ordersMapper.batchUpdate4notify(notifiedList);
            }*/
        }
    }

}
