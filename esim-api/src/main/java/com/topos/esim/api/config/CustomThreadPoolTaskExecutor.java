package com.topos.esim.api.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

@Configuration
public class CustomThreadPoolTaskExecutor {

    // 线程池核心参数配置
    @Value("${system.config.custom_thread_pool.core_pool_size:2}")
    private int corePoolSize;

    @Value("${system.config.custom_thread_pool.max_pool_size:5}")
    private int maxPoolSize;

    @Value("${system.config.custom_thread_pool.keep_alive_time:600}")
    private int keepAliveTime;

    @Value("${system.config.custom_thread_pool.task_queue_capacity:100}")
    private int taskQueueCapacity;


    @Bean("threadPoolExecutor")
    public Executor customThreadPoolExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        //核心线程池大小
        executor.setCorePoolSize(corePoolSize);
        //最大线程数
        executor.setMaxPoolSize(maxPoolSize);
        //队列容量
        executor.setQueueCapacity(taskQueueCapacity);
        //活跃时间
        executor.setKeepAliveSeconds(keepAliveTime);
        //线程名字前缀
        executor.setThreadNamePrefix("CustomThreadPool_");
        // 拒绝策略
        executor.setRejectedExecutionHandler(
                new ThreadPoolExecutor.AbortPolicy() //这是默认的拒绝策略。当任务被拒绝时，会抛出RejectedExecutionException异常
        );
        // 停机是否等待任务
        executor.setWaitForTasksToCompleteOnShutdown(true);
        // 停机等待任务的最大时长
        executor.setAwaitTerminationSeconds(keepAliveTime);

        executor.initialize();
        return executor;
    }

}
