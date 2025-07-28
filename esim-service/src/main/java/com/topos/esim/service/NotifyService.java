package com.topos.esim.service;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.topos.esim.common.CipherUtils;
import com.topos.esim.common.SystemConfig;
import com.topos.esim.dao.entity.MerchantKey;
import com.topos.esim.dao.entity.Orders;
import com.topos.esim.dao.entity.OrdersResultNotify;
import com.topos.esim.dao.entity.RichOrders;
import com.topos.esim.dao.mapper.MerchantKeyMapper;
import com.topos.esim.dao.mapper.MerchantMapper;
import com.topos.esim.dao.mapper.OrdersMapper;
import com.topos.esim.dao.mapper.OrdersResultNotifyMapper;
import com.topos.esim.service.pojo.OrderStatusPojo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import javax.annotation.Resource;
import java.util.*;

@Slf4j
@Component
public class NotifyService {
    @Resource
    private OrdersMapper ordersMapper;


    @Resource
    private OrdersResultNotifyMapper ordersResultNotifyMapper;


    @Resource
    private RestTemplate restTemplate;
    @Autowired
    private MerchantKeyMapper merchantKeyMapper;
    @Autowired
    private SystemConfig systemConfig;


    /**
     * 返回订单的最后一个通知状态
     * @param merchantId
     * @param merchantOrderRef
     * @return
     */
    public List<RichOrders> listRichOrderWithQrCodeAndLatestStatus(String merchantId, List<String> merchantOrderRef) {
        return ordersMapper.listRichOrderWithQrCodeAndLatestStatus(merchantId, merchantOrderRef);
    }


    public List<RichOrders> listRichOrderWithQrCodeAndLatestStatusToNotify() {
        return ordersMapper.listRichOrderWithQrCodeAndLatestStatusToNotify();
    }

    @Transactional
    public void notifyMerchant(List<RichOrders> richOrderList){
        /*richOrderList.sort(
                Comparator
                        .comparing(Orders::getMerchantId)
                        .thenComparing(Orders::getCallbackUrl)
        );*/

        String curMerchantId = "";
        String curCallbackUrl = "";

        List<RichOrders> groupedOrderList = new ArrayList<>();

        for(RichOrders richOrder : richOrderList){
            if(curMerchantId.equals(richOrder.getMerchantId())){
                if(curCallbackUrl.equals(richOrder.getCallbackUrl())){
                    groupedOrderList.add(richOrder);
                }else{
                    this.notifyMerchantGroupedOrders(groupedOrderList, curMerchantId, curCallbackUrl);

                    groupedOrderList.clear();
                    groupedOrderList.add(richOrder);

                    curCallbackUrl = richOrder.getCallbackUrl();
                }
            }else{
                this.notifyMerchantGroupedOrders(groupedOrderList, curMerchantId, curCallbackUrl);

                groupedOrderList.clear();
                groupedOrderList.add(richOrder);

                curMerchantId = richOrder.getMerchantId();
                curCallbackUrl = richOrder.getCallbackUrl();

            }
        }

        this.notifyMerchantGroupedOrders(groupedOrderList, curMerchantId, curCallbackUrl);

    }

    @Transactional
    public void notifyMerchantGroupedOrders(List<RichOrders> richOrderList, String curMerchantId, String callbackUrl) {
        if(richOrderList == null || richOrderList.isEmpty()){
            return;
        }

        MerchantKey curMerchantKey = merchantKeyMapper.findMerchantKeyByMerchantId(curMerchantId);

        List<OrderStatusPojo> orderStatusPojoList = richOrderList.stream().map(OrderStatusPojo::convertFromDynamicFields).toList();
        ObjectMapper mapper = new ObjectMapper();
        mapper.setSerializationInclusion(JsonInclude.Include.NON_EMPTY);

        try {
            String jsonText = mapper.writeValueAsString(orderStatusPojoList);
            String signBase64 = CipherUtils.signByPrivateKey(jsonText, CipherUtils.decryptByDES(curMerchantKey.getEsimPrivateKey(), systemConfig.getDesPassword()));



            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON_UTF8);
            headers.set("signature", signBase64);
            headers.set("merchant-id", curMerchantId);

            //HttpEntity<List<OrderStatusPojo>> request = new HttpEntity<>(orderStatusPojoList, headers);
            HttpEntity<String> request = new HttpEntity<>(jsonText, headers);

            //String response = restTemplate.postForObject(callbackUrl, request, String.class);
            ResponseEntity<String>  responseEntity  = restTemplate.postForEntity(callbackUrl, request, String.class);
            log.debug("回调通知成功,URL:{}, data:{}, 响应：{}", callbackUrl, jsonText, responseEntity.getBody());

            this.updateOrderNotifyResult(richOrderList);
        }catch (Exception e){
            log.error("回调通知失败,URL:{}", callbackUrl, e);
        }
     }

    @Transactional
    public void updateOrderNotifyResult(List<RichOrders> richOrderList){
        for (RichOrders richOrder : richOrderList) {
            updateOrderNotifyResult(richOrder);
        }
    }

    @Transactional
    public void updateOrderNotifyResult(RichOrders richOrder){
        ordersResultNotifyMapper.updateByOrderIdAndMaxNotifyId(richOrder.getId(), richOrder.getMaxNotifyId());
    }

    @Transactional
    public void insertBatch(List<OrdersResultNotify> ordersResultNotifyList) {
        if(CollectionUtils.isNotEmpty(ordersResultNotifyList)) {
            ordersResultNotifyMapper.insertBatch(ordersResultNotifyList);
        }
    }

    public void insert(OrdersResultNotify ordersResultNotify) {
        ordersResultNotifyMapper.insert(ordersResultNotify);
    }
}
