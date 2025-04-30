package com.topos.esim.service.chain.event;

import lombok.Data;

@Data
public class ContractOrderCanceled {
    private String contractOrderId;
    private String caller;
    private long timestamp;
    private String txHash;
}
