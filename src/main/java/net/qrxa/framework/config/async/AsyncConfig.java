package net.qrxa.framework.config.async;

import lombok.extern.slf4j.Slf4j;
import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.OperatingSystemMXBean;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * 异步任务配置
 * 提供全局异步任务执行器配置
 */
@Slf4j
@EnableAsync
@Configuration
public class AsyncConfig implements AsyncConfigurer {

    /**
     * 获取CPU核心数
     */
    private int getCpuCores() {
        return Runtime.getRuntime().availableProcessors();
    }

    /**
     * 获取系统负载情况
     * 返回值范围从0到1.0，值越大表示负载越高
     */
    private double getSystemLoad() {
        OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
        double systemLoad = osBean.getSystemLoadAverage();

        // 如果系统负载不可用（如Windows系统返回-1），则使用CPU使用率作为替代
        if (systemLoad < 0) {
            // 使用内存使用率作为负载指标
            MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
            long usedMemory = memoryBean.getHeapMemoryUsage().getUsed() + memoryBean.getNonHeapMemoryUsage().getUsed();
            long maxMemory = memoryBean.getHeapMemoryUsage().getMax() + memoryBean.getNonHeapMemoryUsage().getMax();

            // 计算内存使用率（如果maxMemory为-1，则使用默认值0.5）
            return maxMemory > 0 ? (double) usedMemory / maxMemory : 0.5;
        }

        // 将系统负载标准化为0-1范围（相对于CPU核心数）
        return Math.min(1.0, systemLoad / getCpuCores());
    }

    /**
     * 智能计算IO密集型任务的核心线程数
     * 公式: CPU核心数 * (1 + 等待时间/计算时间)
     * 邮件发送等IO密集型任务的等待时间远大于计算时间，这里取等待时间/计算时间 ≈ 8
     * 同时考虑系统当前负载，在高负载时适当减少线程数
     */
    private int calculateCorePoolSize() {
        int cpuCores = getCpuCores();
        double loadFactor = 1.0 - getSystemLoad(); // 负载因子，负载越高该值越小

        // 基础线程数：CPU核心数 * (1 + 8)，乘以负载因子（最少0.5）
        int baseThreadCount = cpuCores * 9;
        int adjustedThreadCount = (int) Math.ceil(baseThreadCount * Math.max(0.5, loadFactor));

        // 确保至少有2个线程
        return Math.max(2, adjustedThreadCount);
    }

    /**
     * 计算最大线程数，通常为核心线程数的2倍
     */
    private int calculateMaxPoolSize(int corePoolSize) {
        return Math.max(corePoolSize, corePoolSize * 2);
    }

    /**
     * 计算队列容量，通常为最大线程数的5倍
     */
    private int calculateQueueCapacity(int maxPoolSize) {
        return maxPoolSize * 5;
    }

    /**
     * 创建通用异步任务执行器
     * 适用于各种IO密集型任务，如邮件发送、远程API调用、文件处理等
     * 线程池参数会根据服务器配置自动计算最优值
     *
     * @return 线程池执行器
     */
    @Bean("taskExecutor")
    public Executor taskExecutor() {
        // 智能计算线程池参数
        int corePoolSize = calculateCorePoolSize();
        int maxPoolSize = calculateMaxPoolSize(corePoolSize);
        int queueCapacity = calculateQueueCapacity(maxPoolSize);
        int keepAliveSeconds = 60; // 线程空闲时间（秒）
        int awaitTerminationSeconds = 60; // 等待终止的超时时间（秒）
        String threadNamePrefix = "task-"; // 线程名前缀

        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        // 核心线程数
        executor.setCorePoolSize(corePoolSize);
        // 最大线程数
        executor.setMaxPoolSize(maxPoolSize);
        // 队列容量
        executor.setQueueCapacity(queueCapacity);
        // 线程名前缀
        executor.setThreadNamePrefix(threadNamePrefix);
        // 线程存活时间(秒)
        executor.setKeepAliveSeconds(keepAliveSeconds);
        // 允许核心线程超时
        executor.setAllowCoreThreadTimeOut(true);
        // 拒绝策略：由调用线程处理
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        // 等待所有任务完成后再关闭线程池
        executor.setWaitForTasksToCompleteOnShutdown(true);
        // 等待终止的超时时间(秒)
        executor.setAwaitTerminationSeconds(awaitTerminationSeconds);

        // 记录系统状态和线程池配置
        double systemLoad = getSystemLoad();
        int cpuCores = getCpuCores();
        log.info("初始化异步任务线程池 - CPU核心数:{}, 系统负载:{}, 核心线程数:{}, 最大线程数:{}, 队列容量:{}",
            cpuCores, String.format("%.2f", systemLoad), corePoolSize, maxPoolSize, queueCapacity);

        executor.initialize();
        return executor;
    }

    /**
     * 配置异步方法执行的默认线程池
     * 如果@Async注解没有指定线程池，将使用此方法返回的线程池
     */
    @Override
    public Executor getAsyncExecutor() {
        return taskExecutor();
    }

    /**
     * 处理异步方法执行时的未捕获异常
     */
    @Override
    public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return (ex, method, params) -> {
            log.error("异步任务执行异常 - 方法[{}], 参数[{}]", method.getName(), params, ex);
        };
    }
}