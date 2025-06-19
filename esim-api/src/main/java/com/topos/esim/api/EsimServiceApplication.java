package com.topos.esim.api;

import com.topos.esim.common.JUnitTestUtils;
import com.topos.esim.service.KmsAccountService;
import com.topos.esim.service.NotifyService;
import com.topos.esim.service.OriginProductService;
import com.topos.esim.service.SysManager;
import com.topos.esim.service.chain.BlockSyncService;
import com.topos.esim.service.kms.KmsService;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.TimeZone;

@Slf4j
@SpringBootApplication
@MapperScan("com.topos.esim.dao.mapper")
@ComponentScan(value = "com.topos.esim")
@EnableAsync
@EnableScheduling
@EnableTransactionManagement
public class EsimServiceApplication implements ApplicationRunner {

    @Resource
    private SysManager sysManager;

    @Resource
    private BlockSyncService blockSyncService;

    @Resource
    private OriginProductService originProductService;
    @Resource
    private KmsAccountService kmsAccountService;


    @Resource
    private NotifyService notifyService;

    public static void main(String[] args) {
        log.info("EsimServiceApplication start......");
        SpringApplication.run(EsimServiceApplication.class, args);
    }

    @PostConstruct
    void setupUTC_TimeZone(){
        log.info("setup project time zone to UTC.");
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @Autowired
    private ApplicationContext applicationContext;

    // 假设在执行ToposTopupServiceApplication时，附带了参数，如：
    // java -jar topos-topup-service.jar --param=test,
    // 则可以通过args获取到
    @Override
    public void run(ApplicationArguments args) throws Exception {
        // 初始化链相关服务
        sysManager.initChainModel();

        // 初始化链相关服务
        originProductService.initData();
        //初始化同步区块
        if (JUnitTestUtils.isRunningTest()) {
            return;
        }
        blockSyncService.startSync();

        kmsAccountService.initKmsAccountService();
    }
}
