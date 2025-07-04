package com.topos.esim.service.test;

import com.topos.esim.common.exception.BizException;
import com.topos.esim.service.chain.util.Web3jClient;
import com.topos.esim.service.kms.KmsResponse;
import com.topos.esim.service.kms.KmsService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.web3j.crypto.Hash;
import org.web3j.crypto.Sign;
import org.web3j.utils.Numeric;

import javax.annotation.Resource;
import java.math.BigInteger;
import java.security.SignatureException;

@SpringBootTest(classes = TestApplication.class, value = "spring.profiles.active=test")
public class KmsServiceTest {
    @Resource
    private KmsService kmsService;


    @Test
    public void testKmsService() {
        String keyId = "2ylbao95rcP3sLQSTQZP6t9TYWP";
        String planText = "0xfe9fb97307ddf23bc6786b6af043aa115e623e856ac2c959aacd7933b224a313";
        KmsResponse kmsResponse = kmsService.signRequest(keyId, planText);

        if(kmsResponse.getStatus() != KmsResponse.Status.SUCCESS ){
            throw new BizException("KMS sign request error");
        }
        String sign = kmsResponse.getSignature();

        Sign.SignatureData signatureData = null;
        try {
            signatureData = Sign.signatureDataFromHex(sign);
        } catch (SignatureException e) {
            throw new BizException("recover signature data error");
        }

        int v = new BigInteger(1, signatureData.getV()).intValue();
        byte[] r = signatureData.getR();
        byte[] s = signatureData.getS();

        System.out.println("sign data v: " + v);
        System.out.println("sign data r: " + Numeric.toHexString(r));
        System.out.println("sign data s: " + Numeric.toHexString(s));

    }
}
