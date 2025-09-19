package net.qrxa.framework.common.utils;

import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.constants.SystemConstants;
import net.qrxa.model.dto.SystemInfoDTO;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.HardwareAbstractionLayer;
import oshi.software.os.FileSystem;
import oshi.software.os.OSFileStore;
import oshi.software.os.OperatingSystem;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 系统信息工具类
 * 提供获取系统信息的工具方法
 */
@Slf4j
@UtilityClass
public class SystemInfoUtils {
    
    private static final DecimalFormat df = new DecimalFormat("#.##");
    private static final int GB = 1024 * 1024 * 1024;
    private static final int MB = 1024 * 1024;
    private static final String CACHE_KEY = "system:info";

    /**
     * 获取系统信息
     * 使用Redis缓存减少系统开销，缓存时间为10分钟
     * @return 系统信息DTO
     */
    public SystemInfoDTO getSystemInfo() {
        RedisCache redisCache = SpringUtils.getBean(RedisCache.class);
        
        // 尝试从缓存获取
        SystemInfoDTO info = redisCache.getCacheObject(CACHE_KEY);
        if (info != null) {
            log.debug("从Redis缓存中获取系统信息");
            return info;
        }
        
        // 缓存不存在，重新获取系统信息
        log.info("开始获取系统信息");
        SystemInfo si = new SystemInfo();
        HardwareAbstractionLayer hal = si.getHardware();
        OperatingSystem os = si.getOperatingSystem();
        
        info = SystemInfoDTO.builder()
                .osName(os.getFamily())
                .osVersion(os.getVersionInfo().getVersion())
                .osArch(os.getBitness() + "位")
                .cpuCores(getCpuCores(hal))
                .cpuUsage(getCpuUsage(hal))
                .totalMemory(getMemoryInfo(hal).get("totalMemory"))
                .usedMemory(getMemoryInfo(hal).get("usedMemory"))
                .memoryUsage(getMemoryInfo(hal).get("memoryUsage"))
                .jvmTotalMemory(getJvmMemoryInfo().get("jvmTotalMemory"))
                .jvmUsedMemory(getJvmMemoryInfo().get("jvmUsedMemory"))
                .jvmMemoryUsage(getJvmMemoryInfo().get("jvmMemoryUsage"))
                .diskTotal(getDiskInfo().get("diskTotal"))
                .diskUsed(getDiskInfo().get("diskUsed"))
                .diskUsage(getDiskInfo().get("diskUsage"))
                .serverStartTime(getServerStartTime())
                .jdkVersion(System.getProperty("java.version"))
                .build();
                
        // 将结果存入缓存
        redisCache.setCacheObject(CACHE_KEY, info, SystemConstants.CacheConstants.SYSTEM_INFO_CACHE_TIMEOUT, TimeUnit.MINUTES);
        log.info("系统信息已更新到Redis缓存");
        
        return info;
    }
    
    /**
     * 获取CPU核心数
     */
    private int getCpuCores(HardwareAbstractionLayer hal) {
        return hal.getProcessor().getLogicalProcessorCount();
    }
    
    /**
     * 获取CPU使用率
     */
    private double getCpuUsage(HardwareAbstractionLayer hal) {
        CentralProcessor processor = hal.getProcessor();
        long[] prevTicks = processor.getSystemCpuLoadTicks();
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        double cpuUsage = processor.getSystemCpuLoadBetweenTicks(prevTicks) * 100;
        return Double.parseDouble(df.format(cpuUsage));
    }
    
    /**
     * 获取内存信息
     */
    private java.util.Map<String, Double> getMemoryInfo(HardwareAbstractionLayer hal) {
        GlobalMemory memory = hal.getMemory();
        double totalMemory = memory.getTotal() / (double) GB;
        double usedMemory = (memory.getTotal() - memory.getAvailable()) / (double) GB;
        double memoryUsage = usedMemory / totalMemory * 100;
        
        java.util.Map<String, Double> result = new java.util.HashMap<>();
        result.put("totalMemory", Double.parseDouble(df.format(totalMemory)));
        result.put("usedMemory", Double.parseDouble(df.format(usedMemory)));
        result.put("memoryUsage", Double.parseDouble(df.format(memoryUsage)));
        return result;
    }
    
    /**
     * 获取JVM内存信息
     */
    private java.util.Map<String, Double> getJvmMemoryInfo() {
        MemoryMXBean memoryMXBean = ManagementFactory.getMemoryMXBean();
        double jvmTotalMemory = memoryMXBean.getHeapMemoryUsage().getMax() / (double) MB;
        double jvmUsedMemory = memoryMXBean.getHeapMemoryUsage().getUsed() / (double) MB;
        double jvmMemoryUsage = jvmUsedMemory / jvmTotalMemory * 100;
        
        java.util.Map<String, Double> result = new java.util.HashMap<>();
        result.put("jvmTotalMemory", Double.parseDouble(df.format(jvmTotalMemory)));
        result.put("jvmUsedMemory", Double.parseDouble(df.format(jvmUsedMemory)));
        result.put("jvmMemoryUsage", Double.parseDouble(df.format(jvmMemoryUsage)));
        return result;
    }
    
    /**
     * 获取磁盘信息
     */
    private java.util.Map<String, Double> getDiskInfo() {
        SystemInfo si = new SystemInfo();
        FileSystem fileSystem = si.getOperatingSystem().getFileSystem();
        List<OSFileStore> fsArray = fileSystem.getFileStores();
        long totalSpace = 0;
        long usedSpace = 0;
        for (OSFileStore fs : fsArray) {
            totalSpace += fs.getTotalSpace();
            usedSpace += (fs.getTotalSpace() - fs.getUsableSpace());
        }
        double diskTotal = totalSpace / (double) GB;
        double diskUsed = usedSpace / (double) GB;
        double diskUsage = diskUsed / diskTotal * 100;
        
        java.util.Map<String, Double> result = new java.util.HashMap<>();
        result.put("diskTotal", Double.parseDouble(df.format(diskTotal)));
        result.put("diskUsed", Double.parseDouble(df.format(diskUsed)));
        result.put("diskUsage", Double.parseDouble(df.format(diskUsage)));
        return result;
    }
    
    /**
     * 获取服务器启动时间
     */
    private String getServerStartTime() {
        long startTime = ManagementFactory.getRuntimeMXBean().getStartTime();
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(startTime));
    }
} 