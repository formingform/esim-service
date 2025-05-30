package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.EsimOrder;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author joey
* @description 针对表【esim_order(充值订单)】的数据库操作Mapper
* @createDate 2025-03-03 18:32:36
* @Entity com.topos.topup.dao.entity.EsimOrder
*/
public interface EsimOrderMapper {

    int deleteByPrimaryKey(Long id);

    int insert(EsimOrder record);

    int insertSelective(EsimOrder record);

    EsimOrder selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(EsimOrder record);

    int updateByPrimaryKey(EsimOrder record);



    void batchUpdate4prepaid(@Param("prepaidList") List<EsimOrder> prepaidList);
    void batchUpdate4prepayFail(@Param("prepayFailList")List<EsimOrder> prepayFailList);

    void batchUpdate4completed(@Param("completedList") List<EsimOrder> completedList);

    void batchUpdate4completeFail(@Param("completeFailList") List<EsimOrder> completeFailList);

    void batchUpdate4canceled(@Param("canceledList") List<EsimOrder> canceledList);
    void batchUpdate4cancelFail(@Param("cancelFailList") List<EsimOrder> cancelFailList);


    List<EsimOrder> listByStatus(@Param("status")EsimOrder.Status status);

    void batchUpdate4submit(@Param("submittedList") List<EsimOrder> esimOrderList);

    void batchUpdate4rechargeResult(@Param("rechargeResultList")List<EsimOrder> rechargeResultList);

    /**
     * 查询需要回到充值合约的记录
     * status = 'RECHARGE_SUCCESS' OR status = 'RECHARGE_FAIL'
     *
     * todo: 是否需要加上： OR status = 'COMPLETE_FAIL'  OR status = 'CANCEL_FAIL'？ 是否会带来重复结算/退款，是否有潜在问题？
     * @return
     */
    List<EsimOrder> list4callbackContract();

    void batchUpdate4callbackContractSuccess(@Param("callbackContractSuccessList")List<EsimOrder> callbackContractSuccessList);

    List<EsimOrder> list4notify();

    List<EsimOrder> list4notifyFinishSuccess(@Param("finishSuccessContractOrderIdList")List<String> finishSuccessContractOrderIdList);

    List<EsimOrder> list4notifyPrepayFail(@Param("prepayFailTxHashList")List<String> prepayFailTxHashList);

    List<EsimOrder> list4notifySettleFail(@Param("settleFailTxHashList")List<String> settleFailTxHashList);

    List<EsimOrder> list4notifyRefundFail(@Param("refundFailTxHashList")List<String> refundFailTxHashList);

    void batchUpdate4notify(@Param("notifyOrderList")List<EsimOrder> esimOrderList);

    EsimOrder findByNonce(@Param("apiKey")String apiKey, @Param("nonce")String nonce);

    /**
     * 如果有@Param注解，则.xml中需要使用注解中的名字；否则，可以用xml中用“list”来表明
     * @param callCompleteSuccessList
     */
    void batchUpdate4callCompleteSuccess(@Param("callCompleteSuccessList")List<EsimOrder> callCompleteSuccessList);

    void batchUpdate4callCancelSuccess(@Param("callCancelSuccessList")List<EsimOrder> callCancelSuccessList);

    void updateStatus(@Param("id")long id, @Param("status")EsimOrder.Status status);

    List<EsimOrder> listOrder(@Param("orderIdList")List<Long> orderIdList);

    EsimOrder findBySettleTxHash(@Param("settleTxHash")String settleTxHash);
}
