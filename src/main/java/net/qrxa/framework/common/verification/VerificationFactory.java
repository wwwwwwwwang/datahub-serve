package net.qrxa.framework.common.verification;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.model.enums.VerificationCodeType;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.List;

/**
 * 验证码工厂类
 * 根据类型获取不同的验证码服务实现
 * 
 * @author qrxa
 * @date 2024/01/01
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class VerificationFactory {
    
    private final List<CodeVerificationService> verificationServices;
    private final Map<VerificationCodeType, CodeVerificationService> serviceMap = new HashMap<>();
    
    /**
     * 初始化服务映射
     * 在所有依赖注入完成后执行
     */
    public void init() {
        for (CodeVerificationService service : verificationServices) {
            serviceMap.put(service.getType(), service);
            log.info("注册验证码服务: {}", service.getType().getDesc());
        }
    }
    
    /**
     * 根据类型获取验证码服务
     * 
     * @param type 验证码类型
     * @return 验证码服务实现
     */
    public CodeVerificationService getService(VerificationCodeType type) {
        if (serviceMap.isEmpty()) {
            init();
        }
        
        CodeVerificationService service = serviceMap.get(type);
        if (service == null) {
            log.warn("未找到类型为[{}]的验证码服务", type.getDesc());
        }
        
        return service;
    }
    
    /**
     * 根据类型名称获取验证码服务
     * 
     * @param typeName 验证码类型名称（email, sms, captcha等）
     * @return 验证码服务实现
     */
    public CodeVerificationService getService(String typeName) {
        try {
            VerificationCodeType type = VerificationCodeType.valueOf(typeName.toUpperCase());
            return getService(type);
        } catch (IllegalArgumentException e) {
            log.warn("未知的验证码类型名称: {}", typeName);
            return null;
        }
    }
} 