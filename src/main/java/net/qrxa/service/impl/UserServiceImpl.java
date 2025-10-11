package net.qrxa.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.cache.service.ResourceCacheService;
import net.qrxa.framework.common.constants.SystemConstants;
import net.qrxa.framework.common.enums.ErrorCode;
import net.qrxa.framework.common.security.entity.LoginUser;
import net.qrxa.framework.common.security.utils.SecurityUtils;
import net.qrxa.framework.common.utils.IP2RegionUtils;
import net.qrxa.framework.common.utils.IpUtils;
import net.qrxa.framework.common.utils.ServiceAssert;
import net.qrxa.framework.config.mybatis.service.impl.BaseServiceImpl;
import net.qrxa.mapper.RoleMapper;
import net.qrxa.mapper.UserMapper;
import net.qrxa.model.dto.UpdateEmailDTO;
import net.qrxa.model.dto.UpdatePasswordDto;
import net.qrxa.model.dto.UserDTO;
import net.qrxa.model.entity.Role;
import net.qrxa.model.entity.User;
import net.qrxa.model.entity.UserRole;
import net.qrxa.model.enums.Status;
import net.qrxa.model.request.RegisterRequest;
import net.qrxa.service.RoleService;
import net.qrxa.service.UserRoleService;
import net.qrxa.service.UserService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户服务实现类
 * 提供用户管理相关的业务逻辑实现
 * 
 * @date 2024/01/01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends BaseServiceImpl<UserMapper, User> implements UserService {

    private final RoleMapper roleMapper;
    private final RoleService roleService;
    private final UserRoleService userRoleService;
    private final ResourceCacheService resourceCacheService;


    /**
     * 根据id查询昵称
     *
     * @param id
     * @return
     */
    @Override
    public String getNicknameById(Long id) {
        LambdaQueryWrapper<User> queryWrapper = Wrappers.lambdaQuery(User.class).select(User::getNickname).eq(User::getId, id);
        User one = getOne(queryWrapper);
        return one.getNickname();
    }

    /**
     * 根据昵称查询用户列表
     *
     * @param nickname 昵称
     * @return 用户列表
     */
    @Override
    public List<User> listByNickname(String nickname) {
        return list(Wrappers.lambdaQuery(User.class).select(User::getId, User::getNickname, User::getAvatar).like(StrUtil.isNotBlank(nickname), User::getNickname, nickname));
    }

    @Override
    public Map<Long, String> nicknameByIds(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return new HashMap<>();
        }
        List<User> list = list(Wrappers.lambdaQuery(User.class).select(User::getId, User::getNickname).in(User::getId, ids));
        if (CollUtil.isEmpty(list)) {
            return new HashMap<>();
        }
        Map<Long, String> result = list.stream().collect(Collectors.toMap(User::getId, User::getNickname));
        return result;
    }

    @Override
    public Map<Long, String> nameByIds(Collection<Long> ids) {
        if (CollUtil.isEmpty(ids)){
            return new HashMap<>();
        }
        List<User> list = list(Wrappers.lambdaQuery(User.class).select(User::getId, User::getUsername).in(User::getId, ids));
        if (CollUtil.isEmpty(list)){
            return new HashMap<>();
        }
        Map<Long, String> result = list.stream().collect(Collectors.toMap(User::getId, User::getUsername));
        return result;
    }

    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户信息
     */
    @Cacheable(value = "userCache", key = "#username")
    @Override
    public User getByUsername(String username) {
        ServiceAssert.notEmpty(username, "用户名不能为空");
        return getOne(Wrappers.<User>lambdaQuery()
                .eq(User::getUsername, username));
    }

    public User getByPhone(String phone) {
        ServiceAssert.notEmpty(phone, "手机号不能为空");
        return getOne(Wrappers.<User>lambdaQuery()
                .eq(User::getPhone, phone));
    }

    /**
     * 分页查询用户列表
     *
     * @param page 分页对象
     * @param user 查询条件
     * @return 分页结果
     */
    @Override
    public Page<User> pageUsers(Page<User> page, User user) {
        LambdaQueryWrapper<User> wrapper = Wrappers.lambdaQuery();
        if (Objects.nonNull(user)) {
            wrapper.like(StrUtil.isNotBlank(user.getUsername()), User::getUsername, user.getUsername())
                    .like(StrUtil.isNotBlank(user.getNickname()), User::getNickname, user.getNickname())
                    .like(StrUtil.isNotBlank(user.getEmail()), User::getEmail, user.getEmail())
                    .like(StrUtil.isNotBlank(user.getPhone()), User::getPhone, user.getPhone())
                    .eq(Objects.nonNull(user.getStatus()), User::getStatus, user.getStatus())
                    .eq(Objects.nonNull(user.getGender()), User::getGender, user.getGender())
                    .orderByDesc(User::getId);
        }
        return page(page, wrapper);
    }

    @Override
    public List<Role> getUserRoles(Long userId) {
        ServiceAssert.notNull(userId, "用户ID不能为空");
        return roleMapper.selectRolesByUserId(userId);
    }

    /**
     * 用户注册
     * 包括密码加密和状态初始化
     *
     * @param registerRequest 用户信息
     * @return 注册后的用户信息
     */
    @Override
    @Transactional
    public void register(RegisterRequest registerRequest) {
        ServiceAssert.notNull(registerRequest, "用户信息不能为空");
        ServiceAssert.notEmpty(registerRequest.getUsername(), "用户名不能为空");
        ServiceAssert.notEmpty(registerRequest.getPassword(), "密码不能为空");

        // 校验邮箱是否已经注册
        ServiceAssert.state(Objects.isNull(getByEmail(registerRequest.getEmail())), ErrorCode.INFO_ALREADY_EXISTS.code(), "邮箱已注册");
        // 检查用户名是否存在
        ServiceAssert.isNull(getByUsername(registerRequest.getUsername()), "用户名已存在");
        // 创建用户对象
        User user = new User();
        user.setNickname(registerRequest.getNickname());
        user.setUsername(registerRequest.getUsername());
        user.setPassword(SecurityUtils.getPasswordEncoder().encode(registerRequest.getPassword()));
        user.setEmail(registerRequest.getEmail());
        // 设置默认值 - 注册后默认为启用状态
        user.setStatus(Status.ENABLED);
        // 保存用户
        ServiceAssert.state(save(user), "用户注册失败");

        // 分配默认角色ROLE_COMMON
        boolean roleAssigned = roleService.assignRoleByCode(user.getId(), SystemConstants.ROLE_COMMON);
        if (!roleAssigned) {
            log.warn("用户[{}]分配默认角色[{}]失败", user.getUsername(), SystemConstants.ROLE_COMMON);
        }
        
        // 记录注册日志
        log.info("用户[{}]注册成功，IP: {}", user.getUsername(), IpUtils.getIpAddr());
    }

    /**
     * 根据用户ID获取用户详情DTO
     *
     * @param id 用户ID，用于查询用户信息
     * @return UserDTO 包含用户详细信息的DTO对象
     */
    @Override
    public UserDTO getUserById(Long id) {
        // 根据用户ID查询用户信息
        User user = getById(id);
        // 确保用户存在，如果不存在则抛出异常
        ServiceAssert.notNull(user, "用户不存在");

        // 创建用户DTO对象
        UserDTO userDTO = new UserDTO();
        // 将用户实体类属性复制到DTO中，排除密码和状态字段
        BeanUtil.copyProperties(user, userDTO, "password", "status");
        // 设置用户最后一次登录的地区信息
        userDTO.setLastLoginRegion(IP2RegionUtils.getCity(user.getLastLoginIp()));

        // 获取用户角色ID列表
        List<Long> roleIds = userRoleService.lambdaQuery()
                .select(UserRole::getRoleId)
                .eq(UserRole::getUserId, id)
                .list()
                .stream()
                .map(UserRole::getRoleId)
                .collect(Collectors.toList());
        // 根据角色ID列表查询角色信息，并设置到用户DTO中
        List<Role> roles = roleService.list(Wrappers.lambdaQuery(Role.class).select(Role::getName).in(Role::getId, roleIds));
        userDTO.setRoles(roles);
        // 返回用户DTO对象
        return userDTO;
    }

    @Override
    @Transactional
    public void saveUser(UserDTO userDTO) {
        ServiceAssert.notNull(userDTO, "用户信息不能为空");
        ServiceAssert.notEmpty(userDTO.getUsername(), "用户名不能为空");
        ServiceAssert.notEmpty(userDTO.getPassword(), "密码不能为空");

        // 检查用户名是否存在
        ServiceAssert.isNull(
            getByUsername(userDTO.getUsername()),
            "用户名已存在"
        );
        
        User user = new User();
        BeanUtil.copyProperties(userDTO, user);
        
        // 设置默认值
        user.setPassword(SecurityUtils.getPasswordEncoder().encode(user.getPassword()));
        ServiceAssert.state(save(user), ErrorCode.OPERATION_FAILURE.code(),"添加失败");
    }

    @Override
    @Transactional
    public void updateUser(UserDTO userDTO) {
        ServiceAssert.notNull(userDTO, "用户信息不能为空");
        ServiceAssert.notNull(userDTO.getId(), "用户ID不能为空");

        User existUser = getById(userDTO.getId());
        ServiceAssert.notNull(existUser,"用户不存在");
        
        User user = new User();
        user.setId(userDTO.getId());
        user.setNickname(userDTO.getNickname());
        user.setGender(userDTO.getGender());
        // 设置版本号，用于乐观锁控制
        user.setVersion(existUser.getVersion());

        ServiceAssert.state(updateById(user), ErrorCode.OPERATION_FAILURE.code(),"数据已被他人修改，请刷新后重试");
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        // 删除用户角色关联
        userRoleService.lambdaUpdate()
                .eq(UserRole::getUserId, id)
                .remove();
        ServiceAssert.state(removeById(id), "删除用户失败");
    }

    @Override
    @Transactional
    public void updateStatus(Long id, Status status) {
        // 不能修改自己的状态
        ServiceAssert.isFalse(
                Objects.equals(id, SecurityUtils.getCurrentUserId()),
                "不能修改自己的状态"
        );

        // 不能禁用超级管理员
        User user = getById(id);
        // 检查用户是否存在
        ServiceAssert.notNull(user, "用户不存在");
        // 不能禁用超级管理员
        ServiceAssert.isFalse(userRoleService.hasRole(id, SystemConstants.ROLE_ADMIN_ID), "不能禁用超级管理员");
        ServiceAssert.notNull(id, "用户ID不能为空");
        ServiceAssert.notNull(status, "状态不能为空");
        user.setStatus(status);
        ServiceAssert.state(updateById(user), "更新用户状态失败");
    }

    /**
     * 分配角色 需要触发清除缓存
     * 先删除原有角色，再添加新角色
     * 使用事务确保操作的原子性
     * 
     * 1. 验证用户是否存在
     * 2. 验证角色是否都存在
     * 3. 使用批量操作替代单条删除和插入
     *
     * @param userId 用户ID
     * @param roleIds 角色ID列表
     */
    @Override
    @Transactional
    public void assignRoles(Long userId, List<Long> roleIds) {
        ServiceAssert.notNull(userId, "用户ID不能为空");
        ServiceAssert.notNull(roleIds, "角色列表不能为空");

        // 验证用户是否存在
        User user = getById(userId);
        ServiceAssert.notNull(user, "用户不存在");

        // 如果存在旧数据，则删除
        if (userRoleService.lambdaQuery().eq(UserRole::getUserId, userId).count() > 0){
            ServiceAssert.state(
                    userRoleService.lambdaUpdate()
                            .eq(UserRole::getUserId, userId)
                            .remove(),
                    "删除原有角色失败"
            );
        }
        // 批量插入新数据
        if (CollUtil.isNotEmpty(roleIds)){
            // 验证角色是否都存在
            List<Role> roles = roleMapper.selectBatchIds(roleIds);
            ServiceAssert.isTrue(
                    roles.size() == roleIds.size(),
                    "存在无效的角色ID"
            );
            List<UserRole> userRoles = roleIds.stream()
                    .map(roleId -> new UserRole(userId, roleId))
                    .collect(Collectors.toList());
            ServiceAssert.state(
                    userRoleService.saveBatch(userRoles),
                    "保存用户角色失败"
            );
        }
        // 更新缓存
        resourceCacheService.doCacheAll();
    }

    /**
     * 更新用户最后一次登录的IP地址
     *
     * @param username 用户名，用于识别用户
     * @param ip 新的登录IP地址，需要更新到数据库中
     */
    @Override
    public void updateLastLoginIp(String username, String ip) {
        // 使用Lambda表达式构建更新条件和更新内容，选择性更新用户表中的最后登录IP字段
        LambdaUpdateWrapper<User> updateWrapper = Wrappers.lambdaUpdate(User.class)
                        .eq(User::getUsername, username)
                        .set(User::getLastLoginIp, ip)
                        .set(User::getLastLoginTime, new Date());
        ServiceAssert.state(update(updateWrapper), "更新登录IP失败");
    }

    /**
     * 重写更新密码方法
     * 该方法用于处理用户密码更新请求，确保只有在当 前用户存在且验证了旧密码正确性的前提下才能设置新密码
     * 使用事务确保操作的原子性，即要么全部操作成功，要么全部失败
     *
     * @param request 包含用户ID、旧密码和新密码的请求对象
     */
    @Override
    @Transactional
    public void updatePassword(UpdatePasswordDto request) {
        // 确保请求参数不为空，以便进行后续操作
        ServiceAssert.notNull(request, "请求参数不能为空");
        // 确保用户ID不为空，这是查询用户和更新密码所必需的
        ServiceAssert.notNull(request.getUserId(), "用户ID不能为空");
        // 确保旧密码不为空，需要验证旧密码的正确性
        ServiceAssert.notEmpty(request.getOldPassword(), "原密码不能为空");
        // 确保新密码不为空，这是更新操作的目标
        ServiceAssert.notEmpty(request.getNewPassword(), "新密码不能为空");

        // 验证新密码不能与旧密码相同，以增强安全性
        ServiceAssert.isFalse(
                Objects.equals(request.getOldPassword(), request.getNewPassword()),
            "新密码不能与原密码相同"
        );

        // 根据用户ID获取用户信息，为后续的旧密码验证和新密码设置做准备
        User user = getById(request.getUserId());
        // 确保用户存在，避免对不存在的用户执行密码更新操作
        ServiceAssert.notNull(user, "用户不存在");

        // 验证旧密码，确保前用户有权更改密码
        ServiceAssert.isTrue(
                SecurityUtils.getPasswordEncoder().matches(request.getOldPassword(), user.getPassword()),
            "原密码错误"
        );

        // 验证密码强度，确保新密码符合安全要求
//        validatePasswordStrength(request.getNewPassword());

        // 使用乐观锁更新，确保并发操作下数据的一致性
        ServiceAssert.state(
                update(Wrappers.lambdaUpdate(User.class)
                .eq(User::getId, request.getUserId())
                .eq(User::getVersion, user.getVersion())
                        .set(User::getPassword, SecurityUtils.getPasswordEncoder().encode(request.getNewPassword()))),
                "更新密码失败"
        );
    }

    /**
     * 验证密码强度
     *
     * 此方法用于确保用户设置的密码符合基本的安全要求它检查密码是否满足以下条件：
     * 1. 最小长度为8个字符
     * 2. 至少包含一个大写字母
     * 3. 至少包含一个小写字母
     * 4. 至少包含一个数字
     * 5. 至少包含一个特殊字符
     *
     * 如果密码不符合上述任一条件，则抛出服务异常指示密码强度不足
     *
     * @param password 待验证的密码字符串
     */
    private void validatePasswordStrength(String password) {
        // 验证密码长度是否至少为8位
        ServiceAssert.isTrue(
            password.length() >= 8,
            "密码长度不能小于8位"
        );

        // 验证密码是否至少包含一个大写字母
        ServiceAssert.isTrue(
            password.matches(".*[A-Z].*"),
            "密码必须包含大写字母"
        );

        // 验证密码是否至少包含一个小写字母
        ServiceAssert.isTrue(
            password.matches(".*[a-z].*"),
            "密码必须包含小写字母"
        );

        // 验证密码是否至少包含一个数字
        ServiceAssert.isTrue(
            password.matches(".*\\d.*"),
            "密码必须包含数字"
        );

        // 验证密码是否至少包含一个特殊字符
        ServiceAssert.isTrue(
            password.matches(".*[!@#$%^&*()].*"),
            "密码必须包含特殊字符"
        );
    }

    /**
     * 获取用户认证信息
     * 实现用户认证逻辑，包括：
     * 1. 用户基本信息验证
     * 2. 用户状态检查
     * 3. 用户权限获取
     *
     * @param username 用户名
     * @return Spring Security用户详情对象
     * @throws UsernameNotFoundException 用户不存在时抛出此异常
     */
    @Override
    public UserDetails getUserByUsername(String username) throws UsernameNotFoundException {
        // 参数校验
        ServiceAssert.notEmpty(username, "用户名不能为空");

        // 查询用户
        User user = getByUsername(username);

        // 用户不存在，抛出Spring Security标准异常
        if (Objects.isNull(user)){
            throw new UsernameNotFoundException("用户不存在");
        }
        // 检查账号状态
        ServiceAssert.isTrue(
            user.getStatus().equals(Status.ENABLED),
            "账号已被禁用"
        );

        // 获取用户关联的角色
        List<Role> roles = getUserRoles(user.getId());
        LoginUser loginUser = new LoginUser();
        // 设置登录用户属性
        BeanUtil.copyProperties(user, loginUser);
        // 设置登录用户角色
        loginUser.setRoles(roles.stream().map(Role::getCode).collect(Collectors.toSet()));

        return loginUser;
    }

    @Override
    public void uploadAvatar(String avatarUrl, Long userId) {
        // 验证参数
        ServiceAssert.notNull(userId, "用户ID不能为空");
        ServiceAssert.hasText(avatarUrl, "头像URL不能为空");
        
        // 更新用户头像
        boolean updated = update(Wrappers.lambdaUpdate(User.class)
            .eq(User::getId, userId)
            .set(User::getAvatar, avatarUrl));
        
        ServiceAssert.isTrue(updated, "更新用户头像失败");
    }

    @Override
    public void resetPassword(Long userId, String newPassword) {
        // 验证参数
        ServiceAssert.notNull(userId, "用户ID不能为空");
        ServiceAssert.notEmpty(newPassword, "新密码不能为空");

        // 获取用户信息
        User user = getById(userId);
        ServiceAssert.notNull(user, "用户不存在");

        // 更新密码
        LambdaUpdateWrapper<User> updateWrapper = Wrappers.lambdaUpdate(User.class).set(User::getPassword, SecurityUtils.getPasswordEncoder().encode(newPassword)).eq(User::getId, user.getId()).eq(User::getVersion, user.getVersion());
        ServiceAssert.state(update(updateWrapper), "重置密码失败");
    }

    @Override
    public User getByEmailOrPhone(String account) {
        ServiceAssert.notEmpty(account, "账号不能为空");
        return getOne(Wrappers.<User>lambdaQuery()
                .eq(User::getEmail, account)
                .or()
                .eq(User::getPhone, account));
    }

    @Override
    public User getByEmail(String email) {
        return getOne(Wrappers.lambdaQuery(User.class)
                .eq(User::getEmail, email));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(String email, String newPassword) {
        // 查询用户
        User user = getByEmail(email);
        ServiceAssert.state(Objects.nonNull(user), "用户不存在");
        // 更新密码
        LambdaUpdateWrapper<User> updateWrapper = Wrappers.lambdaUpdate(User.class).set(User::getPassword, SecurityUtils.getPasswordEncoder().encode(newPassword)).eq(User::getId, user.getId()).eq(User::getVersion, user.getVersion());
        ServiceAssert.state(update(updateWrapper), "重置密码失败");
        log.info("用户[{}]重置密码成功", email);
    }

    @Override
    @Transactional
    public void updateEmail(UpdateEmailDTO updateEmailDTO) {
        ServiceAssert.notNull(updateEmailDTO, "请求参数不能为空");
        ServiceAssert.notNull(updateEmailDTO.getUserId(), "用户ID不能为空");
        ServiceAssert.notEmpty(updateEmailDTO.getOldEmail(), "原邮箱不能为空");
        ServiceAssert.notEmpty(updateEmailDTO.getNewEmail(), "新邮箱不能为空");
        
        // 验证新邮箱不能与旧邮箱相同
        ServiceAssert.isFalse(
                Objects.equals(updateEmailDTO.getOldEmail(), updateEmailDTO.getNewEmail()),
            "新邮箱不能与原邮箱相同"
        );
        
        // 检查用户是否存在
        User user = getById(updateEmailDTO.getUserId());
        ServiceAssert.notNull(user, "用户不存在");
        
        // 验证旧邮箱是否正确
        ServiceAssert.isTrue(
                Objects.equals(updateEmailDTO.getOldEmail(), user.getEmail()),
            "原邮箱不正确"
        );
        
        // 检查新邮箱是否已被使用
        User existUser = getByEmail(updateEmailDTO.getNewEmail());
        ServiceAssert.isTrue(
                existUser == null || Objects.equals(existUser.getId(), updateEmailDTO.getUserId()),
            "该邮箱已被其他用户使用"
        );
        
        // 使用乐观锁更新，确保并发操作下数据的一致性
        ServiceAssert.state(
                update(
                        Wrappers.lambdaUpdate(User.class)
                                .eq(User::getId, updateEmailDTO.getUserId())
                                .eq(User::getVersion, user.getVersion())
                                .set(User::getEmail, updateEmailDTO.getNewEmail())
                ),
                "更新邮箱失败"
        );
    }
}