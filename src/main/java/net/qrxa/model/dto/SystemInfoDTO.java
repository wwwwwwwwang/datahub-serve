package net.qrxa.model.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.Builder;

@Data
@Builder
@Schema(description = "系统信息")
public class SystemInfoDTO {

    @Schema(description = "操作系统名称")
    private String osName;
    
    @Schema(description = "操作系统版本")
    private String osVersion;
    
    @Schema(description = "系统架构")
    private String osArch;
    
    @Schema(description = "CPU核心数")
    private Integer cpuCores;
    
    @Schema(description = "CPU使用率")
    private Double cpuUsage;
    
    @Schema(description = "总内存(GB)")
    private Double totalMemory;
    
    @Schema(description = "已用内存(GB)")
    private Double usedMemory;
    
    @Schema(description = "内存使用率")
    private Double memoryUsage;
    
    @Schema(description = "JVM总内存(MB)")
    private Double jvmTotalMemory;
    
    @Schema(description = "JVM已用内存(MB)")
    private Double jvmUsedMemory;
    
    @Schema(description = "JVM内存使用率")
    private Double jvmMemoryUsage;
    
    @Schema(description = "磁盘总空间(GB)")
    private Double diskTotal;
    
    @Schema(description = "磁盘已用空间(GB)")
    private Double diskUsed;
    
    @Schema(description = "磁盘使用率")
    private Double diskUsage;
    
    @Schema(description = "服务器启动时间")
    private String serverStartTime;
    
    @Schema(description = "JDK版本")
    private String jdkVersion;
} 