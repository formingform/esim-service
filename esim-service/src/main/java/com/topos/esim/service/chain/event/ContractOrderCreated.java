package com.topos.esim.service.chain.event;

import lombok.Data;

import java.math.BigInteger;

@Data
public class ContractOrderCreated {
    private String contractOrderId;
    private String uniqueID;
    private String tokenContract;
    private String from;
    private String to;
    private BigInteger amount;
    private String metadata;
    private long timestamp;
}
