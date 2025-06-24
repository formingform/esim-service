package com.topos.esim.service;

import com.topos.esim.common.exception.BizException;
import com.topos.esim.dao.entity.KmsAccount;
import com.topos.esim.dao.mapper.KmsAccountMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class KmsAccountService {
    private LinkedBlockingQueue<KmsAccount> kmsAccountQueue = null;

    @Resource
    private KmsAccountMapper accountMapper;

    public void initKmsAccountService() {
        List<KmsAccount> kmsAccountList = accountMapper.listAll();
        kmsAccountQueue = new LinkedBlockingQueue<>(kmsAccountList.size());
        kmsAccountQueue.addAll(kmsAccountList);

    }
    public KmsAccount acquireKmsAccount() {
        KmsAccount account = null;
        try {
            account = this.kmsAccountQueue.poll(20, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("Failed to select kms account");
        }
        if (account == null) {
            log.error("cannot acquire KMS account");
            throw new BizException("cannot acquire KMS account");
        }

        return account;
    }

    public void releaseKmsAccount(KmsAccount account) {
        addKmsAccount(account);
    }

    public void addKmsAccount(KmsAccount account) {
        try {
            this.kmsAccountQueue.offer(account);
        } catch (Exception e) {
            log.error("Failed to add kms account to queue", e);
            throw new BizException();
        }
    }

}
