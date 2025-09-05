package net.qrxa.framework.common.utils;

import lombok.extern.slf4j.Slf4j;
import org.lionsoul.ip2region.xdb.Searcher;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.util.FileCopyUtils;

import javax.annotation.PostConstruct;
import java.io.InputStream;

@Slf4j
@Component
public class IP2RegionUtils {

    private static Searcher searcher;

    @PostConstruct
    public void init() {
        try {
            // 加载IP2Region.xdb文件
            ClassPathResource resource = new ClassPathResource("ip2region.xdb");
            InputStream inputStream = resource.getInputStream();
            byte[] dbBytes = FileCopyUtils.copyToByteArray(inputStream);
            // 创建查询对象
            searcher = Searcher.newWithBuffer(dbBytes);
            log.info("IP2Region初始化成功");
        } catch (Exception e) {
            log.error("IP2Region初始化失败", e);
        }
    }

    /**
     * 解析IP地址
     * @param ip IP地址
     * @return 地区信息（格式：国家|区域|省份|城市|ISP）
     */
    public static String parseIp(String ip) {
        try {
            if (searcher == null) {
                return "";
            }
            // IPv6本地回环地址处理
            if ("0:0:0:0:0:0:0:1".equals(ip)) {
                ip = "127.0.0.1";
            }
            return searcher.search(ip);
        } catch (Exception e) {
            log.error("IP地址解析失败: {}", ip, e);
            return "";
        }
    }

    /**
     * 获取省份信息
     * @param ip IP地址
     * @return 省份名称
     */
    public static String getProvince(String ip) {
        String region = parseIp(ip);
        if (region.isEmpty()) {
            return "";
        }
        String[] parts = region.split("\\|");
        return parts.length >= 3 ? parts[2] : "";
    }

    /**
     * 获取城市信息
     * @param ip IP地址
     * @return 城市名称
     */
    public static String getCity(String ip) {
        String region = parseIp(ip);
        if (region.isEmpty()) {
            return "";
        }
        String[] parts = region.split("\\|");
        return parts.length >= 4 ? parts[3] : "";
    }
} 