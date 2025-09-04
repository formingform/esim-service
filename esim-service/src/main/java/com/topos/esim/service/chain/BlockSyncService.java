package com.topos.esim.service.chain;


/**
 * 改成直接查询交易回执，用线程池和队列来处理受关注的交易的回执。
 * refer to:  com.topos.esim.service.ChainTransactionService
 */
import com.topos.esim.common.SystemConfig;
import com.topos.esim.dao.entity.Network;
import com.topos.esim.service.NetworkService;
import com.topos.esim.service.chain.util.Web3jClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameter;
import org.web3j.protocol.core.methods.response.EthBlock;
import org.web3j.protocol.core.methods.response.EthBlockNumber;

import javax.annotation.Resource;
import java.io.IOException;
import java.math.BigInteger;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

@Slf4j
@Service
@Deprecated
public class BlockSyncService {

    @Resource
    private NetworkService networkService;

    @Resource
    private TxLogProcessService txLogProcessService;

    @Resource
    private Web3jClient web3jClient;
    @Autowired
    private SystemConfig systemConfig;

    /*@Async
    public void startSync() throws Exception {
        Network network = networkService.findAllCompatibilityEth().get(0);
        long startBlockNumber = network.getSyncBlockNumber() + 1;
        while (true) {
            try {
                log.info("process start blockNumber = {}", startBlockNumber);
                processBlock(network, startBlockNumber);
                log.info("process end blockNumber = {}", startBlockNumber);
                startBlockNumber++;
            } catch (Exception e) {
                log.error("process end blockNumber = " + startBlockNumber, e);
                TimeUnit.SECONDS.sleep(5);
            }
        }
    }

    public void processBlock(Network network, long startBlockNumber) throws IOException, InterruptedException {
        EthBlock.Block ethBlock = getBlock(network.getId(), startBlockNumber);
        txLogProcessService.process(network.getId(), ethBlock);
        networkService.updateSyncBlockNumber(network.getId(), startBlockNumber, startBlockNumber);
    }*/


    /**
     * 保证取到区块才返回
     * @param networkId
     * @param bn
     * @return
     * @throws IOException
     * @throws InterruptedException
     */
    public EthBlock.Block getBlock(Integer networkId, long bn) throws IOException, InterruptedException {
        while (true) {
            EthBlock ethBlock = web3jClient.getWeb3j(networkId).ethGetBlockByNumber(DefaultBlockParameter.valueOf(BigInteger.valueOf(bn)), true).send();
            EthBlock.Block block = ethBlock.getBlock();
            if (Objects.nonNull(block)) {
                return block;
            } else {
                TimeUnit.SECONDS.sleep(1);
            }
        }
    }


    /**
     * 获取链上大大块高
     *
     * @param networkId networkId
     * @return 异常
     */
    private long getChainBlockNumber(Integer networkId) {
        try {
            return web3jClient.getWeb3j(networkId).ethBlockNumber().send().getBlockNumber().longValue();
        } catch (IOException e) {
            log.error("Get block number error:{}", e.getMessage(), e);
            return 0;
        }
    }



    class GetBlockSupplier implements Supplier<EthBlock.Block> {

        private Web3j web3j;
        private long blockNumber;;

        public GetBlockSupplier(Web3j web3j, long blockNumber) {
            this.web3j = web3j;
            this.blockNumber = blockNumber;
        }

        public EthBlock.Block get() {
            while (true) {
                try {
                    EthBlock ethBlock = web3j.ethGetBlockByNumber(DefaultBlockParameter.valueOf(BigInteger.valueOf(blockNumber)), true).send();
                    EthBlock.Block block = ethBlock.getBlock();
                    if (Objects.nonNull(block)) {
                        return block;
                    } else {
                        TimeUnit.SECONDS.sleep(1);
                    }
                }catch (Throwable e) {
                    log.error("get block：{} error", blockNumber, e);
                    try {
                        TimeUnit.SECONDS.sleep(1);
                    } catch (InterruptedException ex) {
                        throw new RuntimeException(ex);
                    }
                }

            }
        }
    }


    private static volatile boolean start = true;
    private static final int batch_step = 10;

    public void startSync(){

        Network network = web3jClient.getNetWorkById(systemConfig.getNetworkId());
        //Network network = networkService.findAllCompatibilityEth().get(0);

        long startBlockNumber = network.getSyncBlockNumber() + 1;
        LinkedBlockingQueue<EthBlock.Block> blockQueue = new LinkedBlockingQueue<>(batch_step * 10);

        Thread t_producer = new Thread(new Producer(network, startBlockNumber, blockQueue), "BlockProducer");
        t_producer.setUncaughtExceptionHandler(new ProducerExceptionHandler());
        t_producer.start();

        Thread t_consumer = new Thread(new Consumer(network, blockQueue), "BlockConsumer");
        t_consumer.setUncaughtExceptionHandler(new ConsumerExceptionHandler());
        t_consumer.start();
    }



    class Producer implements Runnable {
        private Long startBlock;
        private final LinkedBlockingQueue<EthBlock.Block> blockQueue;
        private final Network network;

        CompletableFuture<EthBlock.Block>[] completableFutureArray = new CompletableFuture[batch_step];

        public Producer(Network network, Long startBlock, LinkedBlockingQueue<EthBlock.Block> blockQueue) {
            this.network = network;
            this.startBlock = startBlock;
            this.blockQueue = blockQueue;
        }


        public void run_old() {
            log.info("=========区块生产者启动=========");

            while (start){
                try {
                EthBlock.Block ethBlock = getBlock(network.getId(), startBlock);
                if (!ethBlock.getTransactions().isEmpty()) {
                    log.debug("生产一个有交易记录的区块：{}", ethBlock.getNumber().toString());
                    blockQueue.add(ethBlock);
                }
                startBlock = startBlock + 1;
                }catch (Exception e){
                    throw new RuntimeException(e);
                }
            }

        }


        private boolean shouldBatchFetch(Web3j web3j){
            try{
                EthBlockNumber ethBlockNumber = web3j.ethBlockNumber().send();
                if( ethBlockNumber.getBlockNumber().longValue() - startBlock > 200) {
                    return true;
                }
            } catch (IOException e) {
                log.error("get latest block number", e);
            }
            return false;
        }

        @Override
        public void run() {
            log.info("=========区块生产者启动=========");
            Web3j web3j = web3jClient.getWeb3j(network.getId());

            boolean batchFetch = shouldBatchFetch(web3j);

            while (start){
                try {
                    if(batchFetch){
                        log.debug("获取区块信息:{} - {}", startBlock, startBlock + batch_step - 1);
                        for (int i = 0; i < batch_step; i++) {
                            completableFutureArray[i] = CompletableFuture.supplyAsync(new GetBlockSupplier(web3j, startBlock + i));
                        }


                        for (int i = 0; i < batch_step; i++) {
                            EthBlock.Block ethBlock = completableFutureArray[i].get();
                            if (!ethBlock.getTransactions().isEmpty()) {
                                log.debug("生产一个有交易记录的区块：{}", ethBlock.getNumber().toString());
                                blockQueue.add(ethBlock);
                            }
                        }

                        startBlock = startBlock + batch_step;
                        //重试是否可以batch
                        batchFetch = shouldBatchFetch(web3j);
                    }else{
                        log.debug("获取区块信息:{}", startBlock);
                        EthBlock.Block block = new GetBlockSupplier(web3j, startBlock).get();

                        //EthBlock ethBlock = web3j.ethGetBlockByNumber(DefaultBlockParameter.valueOf(BigInteger.valueOf(startBlock)), true).send();
                        //EthBlock.Block block = ethBlock.getBlock();
                        if (Objects.nonNull(block)) {
                            if (!block.getTransactions().isEmpty()) {
                                log.debug("生产一个有交易记录的区块：{}", block.getNumber().toString());
                                blockQueue.add(block);
                            }
                            startBlock  = startBlock + 1;
                        }else{
                            log.warn("获取区块信息出错：{}，稍等重试", startBlock);
                            try {
                                TimeUnit.SECONDS.sleep(2);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }
                    }
                }catch (Exception e){
                    throw new RuntimeException(e);
                }
            }

            log.warn("<<<<<<区块生产者退出>>>>>>");

        }
    }

    class ProducerExceptionHandler implements Thread.UncaughtExceptionHandler {
        @Override
        public void uncaughtException(Thread t, Throwable e) {
            log.warn("区块生产者异常", e);
            start = false;
        }
    }


    class Consumer implements Runnable {
        private final LinkedBlockingQueue<EthBlock.Block> blockQueue;
        private final Network network;
        public Consumer(Network network, LinkedBlockingQueue<EthBlock.Block> blockQueue) {
            this.network = network;
            this.blockQueue = blockQueue;
        }

        //private int emptyCount = 0;
        public void run() {
            log.info("=========区块消费者启动=========");
            while (start) {
                EthBlock.Block ethBlock = null;
                try {
                    ethBlock = blockQueue.take();
                    log.debug("消费区块：{}", ethBlock.getNumber().toString());

                    txLogProcessService.process(network.getId(), ethBlock);
                    log.debug("完成消费区块：{}", ethBlock.getNumber().toString());
                } catch (Throwable e) {
                    log.error("处理区块：{}异常", ethBlock.getNumber(), e);
                    throw new RuntimeException();
                }
            }
            log.warn("<<<<<<区块消费者退出>>>>>>");
        }
    }

    class ConsumerExceptionHandler implements Thread.UncaughtExceptionHandler {
        @Override
        public void uncaughtException(Thread t, Throwable e) {
            log.warn("区块消费者异常", e);
            start = false;
        }
    }


}
