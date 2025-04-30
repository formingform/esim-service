package com.topos.esim.api.task;

import com.topos.esim.common.SysConfig;
import com.topos.esim.dao.entity.EsimOrder;
import com.topos.esim.service.EsimOrderService;
import com.topos.esim.service.chain.ReusableStandardCollateralPaymentContract;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
public class CallbackContractTask {
    @Resource
    private EsimOrderService esimOrderService;

    @Resource
    private ReusableStandardCollateralPaymentContract reusableStandardCollateralPaymentContract;

    @Resource
    private SysConfig sysConfig;

    @Scheduled(initialDelayString = "${CallbackContractTask.initDelay}", fixedDelayString = "${CallbackContractTask.fixedDelay}")
    public void callComplete() {

        log.debug("开始CallbackContractTask");
        List<EsimOrder> esimOrderList = esimOrderService.list4callbackContract();

        log.debug("一共有：{}充值结果需要回调充值合约", esimOrderList.size());
        if(esimOrderList.isEmpty()) {
            return;
        }

        List<EsimOrder> callCompleteSuccessList = new ArrayList<EsimOrder>();
        List<EsimOrder> callCancelSuccessList = new ArrayList<EsimOrder>();
        for(EsimOrder esimOrder : esimOrderList){
            try {
                if (EsimOrder.Status.RECHARGE_SUCCESS == esimOrder.getStatus()) {
                    BigInteger tokenAmount = esimOrder.getAmount().movePointRight(6).toBigInteger();
                    String txHash = reusableStandardCollateralPaymentContract.complete(esimOrder.getContractOrderId(), sysConfig.getRecipient(), tokenAmount);
                    esimOrder.setStatus(EsimOrder.Status.CALL_COMPLETE);
                    esimOrder.setSettleTxHash(txHash);
                    callCompleteSuccessList.add(esimOrder);
                } else {
                    String txHash = reusableStandardCollateralPaymentContract.cancel(esimOrder.getContractOrderId());
                    esimOrder.setStatus(EsimOrder.Status.CALL_CANCEL);
                    esimOrder.setRefundTxHash(txHash);
                    callCancelSuccessList.add(esimOrder);
                }
            }catch (Exception e){
                log.error("failed to callback esim topup contract", e);
            }
        }

        if(!callCompleteSuccessList.isEmpty()){
            esimOrderService.batchUpdate4callCompleteSuccess(callCompleteSuccessList);
        }
        if(!callCancelSuccessList.isEmpty()){
            esimOrderService.batchUpdate4callCancelSuccess(callCancelSuccessList);
        }
    }
}
