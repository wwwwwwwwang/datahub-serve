package net.qrxa.framework.config.redis.manager;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 通用缓存管理器
 * 提供类型安全的Redis缓存操作
 * <p>
 * 核心功能:
 * 1. 泛型支持,类型安全
 * 2. 灵活的过期时间
 * 3. 统一的异常处理
 * 4. 完善的日志记录
 *
 * @author qrxa
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GenericCacheManager {

    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 保存单个对象到缓存
     *
     * @param key     缓存键
     * @param value   缓存值
     * @param timeout 过期时间
     * @param unit    时间单位
     * @param <T>     值类型
     */
    public <T> void set(String key, T value, long timeout, TimeUnit unit) {
        try {
            redisTemplate.opsForValue().set(key, value, timeout, unit);
            log.debug("保存缓存成功: key={}, type={}, ttl={}{}",
                    key, value.getClass().getSimpleName(), timeout, unit);
        } catch (Exception e) {
            log.error("保存缓存失败: key={}", key, e);
            throw new RuntimeException("缓存保存失败: " + e.getMessage(), e);
        }
    }

    /**
     * 保存单个对象(使用分钟作为单位)
     */
    public <T> void set(String key, T value, long minutes) {
        set(key, value, minutes, TimeUnit.MINUTES);
    }

    /**
     * 获取单个对象
     *
     * @param key   缓存键
     * @param clazz 期望的类型
     * @param <T>   值类型
     * @return 缓存值, 不存在或已过期则返回null
     */
    public <T> T get(String key, Class<T> clazz) {
        try {
            Object value = redisTemplate.opsForValue().get(key);

            if (value == null) {
                log.debug("缓存不存在或已过期: key={}", key);
                return null;
            }

            // 类型检查
            if (clazz.isInstance(value)) {
                @SuppressWarnings("unchecked")
                T result = (T) value;
                log.debug("获取缓存成功: key={}, type={}", key, clazz.getSimpleName());
                return result;
            }

            log.error("缓存类型不匹配: key={}, expected={}, actual={}",
                    key, clazz.getName(), value.getClass().getName());
            throw new IllegalStateException("缓存数据类型不匹配");

        } catch (Exception e) {
            log.error("获取缓存失败: key={}", key, e);
            return null;
        }
    }

    /**
     * 获取List类型的缓存
     *
     * @param key          缓存键
     * @param elementClass List元素的类型
     * @param <T>          元素类型
     * @return List缓存值
     */
    @SuppressWarnings("unchecked")
    public <T> List<T> getList(String key, Class<T> elementClass) {
        try {
            Object value = redisTemplate.opsForValue().get(key);

            if (value == null) {
                log.debug("缓存不存在或已过期: key={}", key);
                return null;
            }

            if (value instanceof List<?>) {
                List<?> list = (List<?>) value;

                // 空列表直接返回
                if (list.isEmpty()) {
                    return (List<T>) list;
                }

                // 检查第一个元素类型
                Object first = list.get(0);
                if (elementClass.isInstance(first)) {
                    log.debug("获取List缓存成功: key={}, size={}, elementType={}",
                            key, list.size(), elementClass.getSimpleName());
                    return (List<T>) list;
                }

                log.error("List元素类型不匹配: key={}, expected={}, actual={}",
                        key, elementClass.getName(), first.getClass().getName());
                throw new IllegalStateException("缓存List元素类型不匹配");
            }

            log.error("缓存类型不是List: key={}, actual={}", key, value.getClass().getName());
            throw new IllegalStateException("缓存数据类型不是List");

        } catch (Exception e) {
            log.error("获取List缓存失败: key={}", key, e);
            return null;
        }
    }

    /**
     * 删除缓存
     *
     * @param key 缓存键
     * @return true=删除成功, false=key不存在
     */
    public boolean delete(String key) {
        try {
            Boolean result = redisTemplate.delete(key);
            log.debug("删除缓存: key={}, deleted={}", key, result);
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            log.error("删除缓存失败: key={}", key, e);
            return false;
        }
    }

    /**
     * 批量删除缓存
     *
     * @param keys 缓存键集合
     * @return 删除的数量
     */
    public long delete(Set<String> keys) {
        try {
            Long count = redisTemplate.delete(keys);
            log.debug("批量删除缓存: count={}", count);
            return count != null ? count : 0;
        } catch (Exception e) {
            log.error("批量删除缓存失败: keys={}", keys, e);
            return 0;
        }
    }

    /**
     * 检查缓存是否存在
     *
     * @param key 缓存键
     * @return true=存在, false=不存在
     */
    public boolean exists(String key) {
        try {
            Boolean exists = redisTemplate.hasKey(key);
            return Boolean.TRUE.equals(exists);
        } catch (Exception e) {
            log.error("检查缓存存在性失败: key={}", key, e);
            return false;
        }
    }

    /**
     * 获取缓存剩余过期时间(秒)
     *
     * @param key 缓存键
     * @return 剩余秒数, -1=key不存在, -2=key没有设置过期时间
     */
    public Long getExpire(String key) {
        try {
            return redisTemplate.getExpire(key, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("获取缓存过期时间失败: key={}", key, e);
            return -1L;
        }
    }

    /**
     * 设置缓存过期时间
     *
     * @param key     缓存键
     * @param timeout 过期时间
     * @param unit    时间单位
     * @return true=设置成功, false=设置失败
     */
    public boolean expire(String key, long timeout, TimeUnit unit) {
        try {
            Boolean result = redisTemplate.expire(key, timeout, unit);
            return Boolean.TRUE.equals(result);
        } catch (Exception e) {
            log.error("设置缓存过期时间失败: key={}", key, e);
            return false;
        }
    }

    /**
     * 递增操作(原子性)
     *
     * @param key   缓存键
     * @param delta 增量
     * @return 递增后的值
     */
    public Long increment(String key, long delta) {
        try {
            return redisTemplate.opsForValue().increment(key, delta);
        } catch (Exception e) {
            log.error("递增操作失败: key={}, delta={}", key, delta, e);
            throw new RuntimeException("缓存递增失败", e);
        }
    }

    /**
     * 递减操作(原子性)
     *
     * @param key   缓存键
     * @param delta 减量
     * @return 递减后的值
     */
    public Long decrement(String key, long delta) {
        try {
            return redisTemplate.opsForValue().decrement(key, delta);
        } catch (Exception e) {
            log.error("递减操作失败: key={}, delta={}", key, delta, e);
            throw new RuntimeException("缓存递减失败", e);
        }
    }

    // ==================== 扩展功能 (兼容RedisCache) ====================

    /**
     * 保存单个对象(不设置过期时间)
     *
     * @param key   缓存键
     * @param value 缓存值
     * @param <T>   值类型
     */
    public <T> void set(String key, T value) {
        try {
            redisTemplate.opsForValue().set(key, value);
            log.debug("保存缓存成功(永久): key={}, type={}", key, value.getClass().getSimpleName());
        } catch (Exception e) {
            log.error("保存缓存失败: key={}", key, e);
            throw new RuntimeException("缓存保存失败: " + e.getMessage(), e);
        }
    }

    /**
     * 保存对象并设置过期时间(支持int类型的timeout参数)
     * 兼容RedisCache的API签名
     *
     * @param key     缓存键
     * @param value   缓存值
     * @param timeout 过期时间
     * @param unit    时间单位
     * @param <T>     值类型
     */
    public <T> void setCacheObject(String key, T value, int timeout, TimeUnit unit) {
        set(key, value, (long) timeout, unit);
    }

    /**
     * 获取单个对象(泛型版本,自动类型推断)
     *
     * @param key 缓存键
     * @param <T> 值类型
     * @return 缓存值, 不存在或已过期则返回null
     */
    @SuppressWarnings("unchecked")
    public <T> T get(String key) {
        try {
            return (T) redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.error("获取缓存失败: key={}", key, e);
            return null;
        }
    }

    /**
     * 检查缓存是否存在(兼容RedisCache的hasKey方法)
     *
     * @param key 缓存键
     * @return true=存在, false=不存在
     */
    public Boolean hasKey(String key) {
        return exists(key);
    }

    // ==================== 分布式锁支持 ====================

    /**
     * 尝试获取分布式锁
     *
     * <p>使用Redis的SETNX命令实现分布式锁，自动设置过期时间防止死锁。
     *
     * <h4>使用场景</h4>
     * <ul>
     *   <li>并发控制：防止多个线程同时修改同一资源</li>
     *   <li>任务调度：确保定时任务只在一个实例上执行</li>
     *   <li>库存扣减：防止超卖</li>
     * </ul>
     *
     * <h4>使用示例</h4>
     * <pre>
     * String lockKey = "lock:order:123";
     * if (cacheManager.tryLock(lockKey, "1", 5, TimeUnit.SECONDS)) {
     *     try {
     *         // 执行需要加锁的业务逻辑
     *         processOrder(orderId);
     *     } finally {
     *         cacheManager.releaseLock(lockKey);
     *     }
     * } else {
     *     // 获取锁失败，可以选择重试或返回错误
     *     throw new RuntimeException("操作繁忙，请稍后重试");
     * }
     * </pre>
     *
     * @param key     锁的键（建议使用业务相关的唯一标识，如：lock:order:123）
     * @param value   锁的值（通常使用"1"或UUID）
     * @param timeout 锁的超时时间（防止死锁，建议3-10秒）
     * @param unit    时间单位
     * @return true=获取锁成功, false=锁已被其他线程持有
     */
    public boolean tryLock(String key, String value, long timeout, TimeUnit unit) {
        try {
            Boolean result = redisTemplate.opsForValue().setIfAbsent(key, value, timeout, unit);
            boolean locked = Boolean.TRUE.equals(result);
            log.debug("尝试获取分布式锁: key={}, result={}", key, locked);
            return locked;
        } catch (Exception e) {
            log.error("获取分布式锁失败: key={}", key, e);
            return false;
        }
    }

    /**
     * 释放分布式锁
     *
     * <p>使用Lua脚本确保只删除当前线程持有的锁，防止误删其他线程的锁。
     *
     * <h4>安全机制</h4>
     * <ul>
     *   <li>原子性校验：使用Lua脚本确保"检查-删除"操作的原子性</li>
     *   <li>所有权验证：只有锁的值匹配时才删除</li>
     *   <li>防止误删：避免删除其他线程在锁超时后重新获取的锁</li>
     * </ul>
     *
     * <h4>使用示例</h4>
     * <pre>
     * String lockKey = "lock:order:123";
     * String lockValue = UUID.randomUUID().toString();
     * if (cacheManager.tryLock(lockKey, lockValue, 5, TimeUnit.SECONDS)) {
     *     try {
     *         // 执行业务逻辑
     *         processOrder(orderId);
     *     } finally {
     *         cacheManager.releaseLock(lockKey, lockValue);  // 传入相同的lockValue
     *     }
     * }
     * </pre>
     *
     * <h4>为什么需要校验锁的值？</h4>
     * <pre>
     * 场景：防止锁误删
     *   时刻T1: 线程A获取锁，value="uuid-A"，超时5秒
     *   时刻T5: 线程A执行超时（6秒），锁自动过期
     *   时刻T6: 线程B获取同一个锁，value="uuid-B"
     *   时刻T7: 线程A执行完毕，调用releaseLock()
     *
     * 无校验版本（有BUG）:
     *   → 线程A直接删除锁
     *   → 线程B的锁被误删！
     *
     * 校验版本（安全）:
     *   → Lua脚本检查: "uuid-A" != "uuid-B"
     *   → 不删除，返回false
     *   → 线程B的锁保持完整
     * </pre>
     *
     * @param key   锁的键
     * @param value 锁的值（必须与tryLock时使用的值一致）
     * @return true=释放成功, false=锁不存在、已过期或值不匹配
     */
    public boolean releaseLock(String key, String value) {
        try {
            // Lua脚本：原子性地检查值并删除
            // KEYS[1] = 锁的键
            // ARGV[1] = 锁的值
            // 返回：1=删除成功，0=值不匹配或key不存在
            String script =
                "if redis.call('get', KEYS[1]) == ARGV[1] then " +
                "    return redis.call('del', KEYS[1]) " +
                "else " +
                "    return 0 " +
                "end";

            Long result = redisTemplate.execute(
                new org.springframework.data.redis.core.script.DefaultRedisScript<>(script, Long.class),
                java.util.Collections.singletonList(key),
                value
            );

            boolean released = result != null && result == 1;
            log.debug("释放分布式锁: key={}, value={}, result={}", key, value, released);
            return released;

        } catch (Exception e) {
            log.error("释放分布式锁失败: key={}, value={}", key, value, e);
            return false;
        }
    }
}

