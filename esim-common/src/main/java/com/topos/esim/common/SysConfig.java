package com.topos.esim.common;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author Administrator
 */
@Data
@Component
@ConfigurationProperties(prefix = "system.config")
public class SysConfig {

    private int callChainReceiptTimes;

    /**
     * 充值合约部署的网络id,默认platon网络id=1
     */
    private Integer chainNetworkId = 1;


    //1   ->   USDT
    //2   ->   USDC
    private Integer tokenType = 1;

    // 充话费充值合约结算时，token的收款人，此账户有8hexa提供给充值渠道,后续充值渠道可以通过8hexa体现.
    private String recipient;

    //话费充值交易有效期，单位：秒。（这个在topWallet接入时，没有作用）
    private Integer expireIn = 3600;

    // EIP 3009方法签名
    // 0xd099cc98ef71107a616c4f0f941f04c322d8e254fe26b3c6668db87aae413de8
    /*bytes32 constant ReceiveWithAuthorizationTypeHash = keccak256(
        "ReceiveWithAuthorization(address from,address to,uint256 value,uint256 validAfter,uint256 validBefore,bytes32 nonce)"
    );*/
    private String receiveWithAuthorizationTypeHash = "0xd099cc98ef71107a616c4f0f941f04c322d8e254fe26b3c6668db87aae413de8";



    private List<String> supportEsimProductType;
}
