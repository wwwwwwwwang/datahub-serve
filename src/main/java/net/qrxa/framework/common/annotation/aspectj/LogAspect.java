package net.qrxa.framework.common.annotation.aspectj;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.annotation.Log;
import net.qrxa.framework.common.filter.TraceIdFilter;
import net.qrxa.framework.common.security.entity.LoginUser;
import net.qrxa.framework.common.security.utils.SecurityUtils;
import net.qrxa.framework.common.utils.IP2RegionUtils;
import net.qrxa.framework.common.utils.ServletUtils;
import net.qrxa.model.entity.OperationLog;
import net.qrxa.model.enums.BusinessType;
import net.qrxa.model.enums.OperationLogStatus;
import net.qrxa.service.OperationLogService;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.jetbrains.annotations.NotNull;
import org.slf4j.MDC;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.validation.BindingResult;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Date;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class LogAspect {

    private final OperationLogService operationLogService;

    /**
     * 处理完请求后执行
     *
     * @param joinPoint 切点
     */
    @AfterReturning(pointcut = "@annotation(controllerLog)", returning = "jsonResult")
    public void doAfterReturning(JoinPoint joinPoint, Log controllerLog, Object jsonResult) {
        handleLog(joinPoint, controllerLog, null, jsonResult);
    }

    /**
     * 拦截异常操作
     *
     * @param joinPoint 切点
     * @param e 异常
     */
    @AfterThrowing(value = "@annotation(controllerLog)", throwing = "e")
    public void doAfterThrowing(JoinPoint joinPoint, Log controllerLog, Exception e) {
        handleLog(joinPoint, controllerLog, e, null);
    }

    protected void handleLog(final JoinPoint joinPoint, Log controllerLog, final Exception e, Object jsonResult) {
        try {
            OperationLog operLog = new OperationLog();
            operLog.setStatus(Objects.nonNull(e) ? OperationLogStatus.ERROR : OperationLogStatus.SUCCESS);
            operLog.setErrorMsg(Objects.nonNull(e) ? StrUtil.sub(e.getMessage(), 0, 2000) : "");
            
            // 设置方法名称
            String className = joinPoint.getTarget().getClass().getName();
            String methodName = joinPoint.getSignature().getName();
            operLog.setMethod(className + "." + methodName + "()");
            
            // 设置请求方式
            HttpServletRequest request = ServletUtils.getRequest();
            operLog.setRequestMethod(request.getMethod());
            operLog.setRequestUrl(request.getRequestURI());
            
            // 处理设置注解上的参数
            getControllerMethodDescription(joinPoint, controllerLog, operLog, jsonResult);
            
            // 获取当前登录用户信息
            LoginUser loginUser = null;
            String username = "未登录用户";
            String roles = "未登录";
            try {
                loginUser = SecurityUtils.getCurrentUser();
                if (Objects.nonNull(loginUser)) {
                    username = loginUser.getUsername();
                    roles = loginUser.getRoles().stream()
                            .collect(Collectors.joining(","));
                }
            } catch (Exception err) {
                log.debug("获取用户信息失败: {}", err.getMessage());
            }
            
            // 设置操作人员
            operLog.setOperName(username);
            
            // 记录操作日志，包含用户角色信息
            log.info("[{}] 用户:{} 角色:{} 操作:{} URL:{} 方法:{} 参数:{} 状态:{}",
                    MDC.get(TraceIdFilter.TRACE_ID),
                    operLog.getOperName(),
                    roles,
                    operLog.getTitle(),
                    operLog.getRequestUrl(),
                    operLog.getMethod(),
                    operLog.getRequestParam(),
                    operLog.getStatus() == OperationLogStatus.SUCCESS ? "成功" : "失败"
            );
            
            operLog.setOperIp(ServletUtils.getClientIP());
            // TODO: 设置操作地点，可以通过IP地址解析
            operLog.setOperLocation(IP2RegionUtils.getCity(operLog.getOperIp()));

            // 操作时间
            operLog.setOperTime(new Date());
            
            // 设置链路ID
            operLog.setTraceId(MDC.get(TraceIdFilter.TRACE_ID));
            
            // 保存数据库
            operationLogService.asyncSaveOperationLog(operLog);
        } catch (Exception exp) {
            log.error("异常信息:{}", exp.getMessage());
            exp.printStackTrace();
        }
    }

    /**
     * 获取注解中对方法的描述信息
     */
    private void getControllerMethodDescription(JoinPoint joinPoint, Log log, OperationLog operLog, Object jsonResult) {
        // 设置action动作
        operLog.setBusinessType(log.businessType());
        // 设置标题
        operLog.setTitle(log.title());
        // 设置操作类别
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        // 获取方法对象
        Method method = signature.getMethod();
        // 获取方法上的注解
        Annotation[] annotations = method.getAnnotations();
        // 找到PostMapping, PutMapping, DeleteMapping
        for (Annotation annotation : annotations) {
            BusinessType businessType = getBusinessType(annotation);
            if (Objects.nonNull(businessType)) {
                operLog.setBusinessType(businessType);
                break;
            }
        }
        operLog.setOperatorType(log.operatorType());
        // 是否需要保存request，参数和值
        if (log.isSaveRequestData()) {
            // 获取参数的信息，传入到数据库中。
            setRequestValue(joinPoint, operLog);
        }
        // 是否需要保存response，参数和值
        if (log.isSaveResponseData() && Objects.nonNull(jsonResult)) {
            operLog.setResponseResult(StrUtil.sub(JSONUtil.toJsonStr(jsonResult), 0, 2000));
        }
    }

    @NotNull
    private static BusinessType getBusinessType(Annotation annotation) {
        BusinessType businessType = null;
        if (annotation instanceof org.springframework.web.bind.annotation.PostMapping) {
            businessType = BusinessType.INSERT;
        } else if (annotation instanceof org.springframework.web.bind.annotation.PutMapping) {
            businessType = BusinessType.UPDATE;
        } else if (annotation instanceof org.springframework.web.bind.annotation.DeleteMapping) {
            businessType = BusinessType.DELETE;
        }
        return businessType;
    }

    /**
     * 获取请求的参数，放到log中
     */
    private void setRequestValue(JoinPoint joinPoint, OperationLog operLog) {
        // 获取请求方法
        String requestMethod = operLog.getRequestMethod();
        // 构建参数字符串
        StringBuilder params = new StringBuilder();
        
        // 获取请求对象
        HttpServletRequest request = ServletUtils.getRequest();
        
        // 解析路径变量（对所有请求类型）
        String requestURI = request.getRequestURI();
        String contextPath = request.getContextPath();
        String path = requestURI.substring(contextPath.length());
        if (path.contains("/")) {
            String[] pathSegments = path.split("/");
            // 从第三段开始可能是路径参数（前两段通常是上下文路径和资源类型）
            if (pathSegments.length > 3) {
                StringBuilder pathParams = new StringBuilder();
                for (int i = 3; i < pathSegments.length; i++) {
                    if (StrUtil.isNotEmpty(pathSegments[i])) {
                        pathParams.append(pathSegments[i]).append(",");
                    }
                }
                if (pathParams.length() > 0) {
                    pathParams.deleteCharAt(pathParams.length() - 1);
                    params.append("PathVariables=[").append(pathParams).append("]");
                }
            }
        }
        
        // 处理请求参数
        if (HttpMethod.PUT.name().equals(requestMethod) || HttpMethod.POST.name().equals(requestMethod)) {
            // 获取请求体参数
            Object[] args = joinPoint.getArgs();
            if (Objects.nonNull(args) && args.length > 0) {
                String bodyParams = argsArrayToString(args);
                if (StrUtil.isNotEmpty(bodyParams)) {
                    if (params.length() > 0) {
                        params.append(", ");
                    }
                    params.append("RequestBody=").append(bodyParams);
                }
            }
        }
        
        // 获取查询参数（对所有请求类型）
        Map<String, String[]> parameterMap = request.getParameterMap();
        if (!parameterMap.isEmpty()) {
            StringBuilder urlParams = new StringBuilder();
            parameterMap.forEach((key, values) -> {
                if (Objects.nonNull(values) && values.length > 0) {
                    urlParams.append(key).append("=");
                    if (values.length == 1) {
                        urlParams.append(values[0]);
                    } else {
                        urlParams.append(JSONUtil.toJsonStr(values));
                    }
                    urlParams.append("&");
                }
            });
            if (urlParams.length() > 0) {
                urlParams.deleteCharAt(urlParams.length() - 1);
                if (params.length() > 0) {
                    params.append(", ");
                }
                params.append("Parameters={").append(urlParams).append("}");
            }
        }
        
        // 只有当参数非空时才设置
        if (params.length() > 0) {
            operLog.setRequestParam(StrUtil.sub(params.toString(), 0, 2000));
        }
    }

    /**
     * 参数拼装
     */
    private String argsArrayToString(Object[] paramsArray) {
        if (Objects.isNull(paramsArray) || paramsArray.length == 0) {
            return "";
        }

        StringBuilder params = new StringBuilder();
        for (Object param : paramsArray) {
            if (Objects.nonNull(param) && !isFilterObject(param)) {
                try {
                    String jsonStr = JSONUtil.toJsonStr(param);
                    // 如果已经是JSON格式且不为空对象，直接添加
                    if ((jsonStr.startsWith("{") && !jsonStr.equals("{}")) 
                            || (jsonStr.startsWith("[") && !jsonStr.equals("[]"))) {
                        params.append(jsonStr);
                        params.append(",");
                    } else if (!jsonStr.equals("{}") && !jsonStr.equals("[]")) {
                        // 非JSON格式且非空，添加引号
                        params.append("\"").append(jsonStr).append("\"");
                        params.append(",");
                    }
                } catch (Exception e) {
                    log.error("参数格式化异常", e);
                }
            }
        }
        
        // 删除最后一个逗号
        if (params.length() > 0) {
            params.deleteCharAt(params.length() - 1);
        }
        
        return params.toString();
    }

    /**
     * 判断是否需要过滤的对象。
     */
    @SuppressWarnings("rawtypes")
    public boolean isFilterObject(final Object o) {
        Class<?> clazz = o.getClass();
        if (clazz.isArray()) {
            return clazz.getComponentType().isAssignableFrom(MultipartFile.class);
        } else if (Collection.class.isAssignableFrom(clazz)) {
            Collection collection = (Collection) o;
            for (Object value : collection) {
                return value instanceof MultipartFile;
            }
        } else if (Map.class.isAssignableFrom(clazz)) {
            Map map = (Map) o;
            for (Object value : map.entrySet()) {
                Map.Entry entry = (Map.Entry) value;
                return entry.getValue() instanceof MultipartFile;
            }
        }
        return o instanceof MultipartFile || o instanceof HttpServletRequest || o instanceof HttpServletResponse
                || o instanceof BindingResult;
    }
} 