package com.topos.esim.service.chain.event;

import lombok.Data;

@Data
public class ContractOrderCompleted {
    private String contractOrderId;
    private String caller;
    private String receipt;
    private long timestamp;

    private String txHash;
}
