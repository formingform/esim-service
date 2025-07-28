package com.topos.esim.service.chain;

import com.topos.esim.service.chain.event.ContractOrderCanceled;
import com.topos.esim.service.chain.event.ContractOrderCompleted;
import com.topos.esim.service.chain.event.ContractOrderCreated;
import org.web3j.protocol.core.methods.response.TransactionReceipt;

import java.math.BigInteger;

public interface ReusableStandardCollateralPaymentContract {
    Boolean isSupportedToken(int tokenId);

    String create(String userAddress, int tokenId, BigInteger amount, long expire, String metadata, byte[] receiveAuthorization);

    String complete(Long orderId, String contractOrderId, String recipient, BigInteger amount) ;

    String cancel(String contractOrderId) ;

    ContractOrderCreated getContractOrderCreatedEvent(TransactionReceipt transactionReceipt);

    ContractOrderCompleted getContractOrderCompletedEvent(TransactionReceipt transactionReceipt);

    ContractOrderCanceled getContractOrderCanceledEvent(TransactionReceipt transactionReceipt);

}
