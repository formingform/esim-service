package com.topos.esim.service.chain.util;

import lombok.extern.slf4j.Slf4j;
import net.osslabz.evm.abi.decoder.AbiDecoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.InputStream;


@Slf4j
@Configuration
public class AbiDecoderHelper {

    @Bean
    public AbiDecoder abiDecoder()  {
        try {
            //读取JAR包内的文件，从JAR根目录读取（路径以 / 开头）
            InputStream abiInput = this.getClass().getResourceAsStream("/abi/ReusableStandardCollateralPaymentV1.abi");
            return new AbiDecoder(abiInput);
        } catch (Exception e) {
            log.error("加载话费充值合约的abi文件：/abi/ReusableStandardCollateralPaymentV1.abi 出错", e);
            throw new RuntimeException(e);
        }
    }

}
