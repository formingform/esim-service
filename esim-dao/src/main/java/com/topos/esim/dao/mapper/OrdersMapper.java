package com.topos.esim.dao.mapper;

import com.topos.esim.dao.entity.Orders;
import com.topos.esim.dao.entity.RichOrders;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author joey
* @description 针对表【orders(商品订单，一个订单一个ESIM商品，也就是一个套餐)】的数据库操作Mapper
* @createDate 2025-06-11 14:59:07
* @Entity com.topos.esim.dao.entity.Orders
*/
public interface OrdersMapper {

    int deleteByPrimaryKey(Long id);

    int insert(Orders record);

    int insertSelective(Orders record);

    Orders selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(Orders record);

    int updateByPrimaryKey(Orders record);

    Orders findOrderByMerchantIdAndMerchantOrderRef(@Param("merchantId") String merchantId, @Param("merchantOrderRef") String merchantOrderRef);

    void batchUpdate4rechargeResult(@Param("rechargeResultList")List<Orders> rechargeResultList);


    void batchUpdate4prepaySuccess(@Param("prepaySuccessList") List<Orders> prepaySuccessList);
    void batchUpdate4prepayFail(@Param("prepayFailList")List<Orders> prepayFailList);

    void batchUpdate4completed(@Param("completedList") List<Orders> completedList);
    void batchUpdate4completeFail(@Param("completeFailList") List<Orders> completeFailList);

    void batchUpdate4canceled(@Param("canceledList") List<Orders> canceledList);
    void batchUpdate4cancelFail(@Param("cancelFailList") List<Orders> cancelFailList);

    List<Orders> listByStatus(Orders.Status... statusList);

    void batchUpdate4callCompleteSuccess(@Param("callCompleteSuccessList") List<Orders> callCompleteSuccessList);

    void batchUpdate4callCancelSuccess(@Param("callCancelSuccessList") List<Orders> callCancelSuccessList);

    void batchUpdate4submitSuccess(@Param("submitSuccessList")List<Orders> submitSuccessList);
    void batchUpdate4submitFailed(@Param("submitFailedList")List<Orders> submitFailedList);

    List<RichOrders> listRichOrderWithQrCodeAndLatestStatusToNotify();

    List<RichOrders> listRichOrderWithQrCodeAndLatestStatus(@Param("merchantId")String merchantId, @Param("merchantOrderRefList")List<String> merchantOrderRefList);

    Orders findByCreateTxHash(@Param("createTxHash") String createTxHash);


    Orders findBySettleTxHash(@Param("settleTxHash")String settleTxHash);

    Orders findByRefundTxHash(@Param("refundTxHash")String refundTxHash);

    void batchUpdate4rechargeFail(@Param("rechargeFailOrderIdList")List<Long> rechargeFailOrderIdList);
}
