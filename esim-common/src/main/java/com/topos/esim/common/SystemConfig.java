package com.topos.esim.common;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;

/**
 * @author Administrator
 */
@Data
@Component
@ConfigurationProperties(prefix = "system.config")
@Slf4j
public class SystemConfig implements InitializingBean {

    //网络ID，是NETWORK表中主键，注意和初始化SQL脚本中一致。一般不用修改
    private Integer networkId = 1;

    private String tempEoaAddress;

    //从供应商处查询订单状态，最多重试多少次
    private int querySupplierMaxTimes;

    //向供应商提交订单重试次数，如果达到后仍然没有提交成功（非重复提交的情况下），则可以退款
    private int submitSupplierMaxTimes;

    //向供应商提交订单，失败次数超过此配置，认为提交失败，此后订单是否自动退款，true：自动退款；false：仅把订单标记为SUBMIT_FAIL
    private boolean autoRefundIfSubmitFailAndNotExist = true;

    // 充值合约结算时，token的收款人，
    private String orderSettleRecipient;

    //充值订单下单后，订单结算有效期，单位：秒。
    private Integer orderSettleExpireInSeconds = 3600;

    // EIP 3009方法签名
    // 0xd099cc98ef71107a616c4f0f941f04c322d8e254fe26b3c6668db87aae413de8
    /*bytes32 constant ReceiveWithAuthorizationTypeHash = keccak256(
        "ReceiveWithAuthorization(address from,address to,uint256 value,uint256 validAfter,uint256 validBefore,bytes32 nonce)"
    );*/
    private String receiveWithAuthorizationTypeHash = "0xd099cc98ef71107a616c4f0f941f04c322d8e254fe26b3c6668db87aae413de8";


    //系统数据库中敏感信息加密时的DES密码
    private String desPassword;

    //向供应商提交订单，失败次数超过此配置，认为提交失败（但是不退款）
    //private int submitRetryTimes = 5;




    //重置合约调用的gas price
    private String gasPrice = "10000000000";
    //重置合约调用的gas price
    public BigInteger getGasPrice(){
        if(null == gasPrice){
            return null;
        }
        return new BigInteger(gasPrice);
    }

    //重置合约调用的gas limit
    private String gasLimit = "1000000";
    public BigInteger getGasLimit(){
        if(null == gasLimit){
            return null;
        }
        return new BigInteger(gasLimit);
    }


    //模拟供应商，提供挡板暑假
    private boolean mockSupplier = false;


    // 定时任务处理记录的批量大小
    private int timestampDiffSeconds = 300;

    // 定时任务处理记录的批量大小
    private int taskBatchSize = 100;

    //esim在供应商的余额低于此配置值，则日志警告（有监控监听并报警），缺省是1000
    private BigDecimal minEsimBalanceAtSupplier = new BigDecimal(1000);


    public BigDecimal getGasPriceMakeupPercent(){
        return new BigDecimal("0.05");
    }


    @Override
    public void afterPropertiesSet() throws Exception {
        if(!JUnitTestUtils.isRunningTest()){
            log.info("Loading password from stdin");
            BufferedReader reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
            desPassword = reader.readLine();
            reader.close();
        }

    }
}
