package com.topos.esim.service.chain;

import com.topos.esim.service.chain.wrapper.EIP3009;

public interface EIP3009Contract {
    EIP3009 load(int netWorkId, String contractAddress);
}
