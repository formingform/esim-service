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



    Orders selectByPrimaryKey(Long id);



    int updateByPrimaryKey(Orders record);

    Orders findOrderByMerchantIdAndMerchantOrderRef(@Param("merchantId") String merchantId, @Param("merchantOrderRef") String merchantOrderRef);

    void batchUpdate4rechargeCallbackResult(@Param("rechargeResultList")List<Orders> rechargeResultList);
    void batchUpdate4rechargeQuerySupplierResult(@Param("rechargeResultList")List<Orders> rechargeResultList);

    List<Orders> listByStatus(Orders.Status... statusList);
    List<Orders> listTopByStatus(@Param("top")int top, @Param("statusArray")Orders.Status... status);

    List<Orders> listByIds(@Param("orderIdList")List<Long> orderIdList);

    List<Orders> listByRefs(@Param("orderRefList") List<String> orderRefList);

    void batchUpdate4callCompleteSuccess(@Param("callCompleteSuccessList") List<Orders> callCompleteSuccessList);

    void batchUpdate4callCancelSuccess(@Param("callCancelSuccessList") List<Orders> callCancelSuccessList);

    void batchUpdate4submitSuccess(@Param("submitSuccessList")List<Orders> submitSuccessList);
    void batchUpdate4submitFailed(@Param("submitFailedList")List<Orders> submitFailedList);

    List<RichOrders> listRichOrderWithQrCodeAndLatestStatusToNotify();

    List<RichOrders> listRichOrderWithQrCodeAndLatestStatus(@Param("merchantId")String merchantId, @Param("merchantOrderRefList")List<String> merchantOrderRefList);

    Orders findByCreateTxHash(@Param("createTxHash") String createTxHash);


    Orders findBySettleTxHash(@Param("settleTxHash")String settleTxHash);

    Orders findByRefundTxHash(@Param("refundTxHash")String refundTxHash);

    void updateQuerySupplierTimes(@Param("orderList")List<Orders> orderList);


    void batchUpdate(@Param("orderList")List<Orders> orderList);

    Orders findByMerchantIdAndMerchantOrderRef(@Param("merchantId")String merchantId, @Param("merchantOrderRef")String merchantOrderRef);


}
