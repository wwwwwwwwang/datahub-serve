package net.qrxa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import net.qrxa.framework.config.mybatis.service.BaseService;
import net.qrxa.model.dto.UpdateEmailDTO;
import net.qrxa.model.dto.UpdatePasswordDto;
import net.qrxa.model.dto.UserDTO;
import net.qrxa.model.entity.Role;
import net.qrxa.model.entity.User;
import net.qrxa.model.enums.Status;
import net.qrxa.model.request.RegisterRequest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.multipart.MultipartFile;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 用户服务接口
 * 提供用户管理相关的业务操作
 * 包括用户的CRUD、认证和角色分配
 * 
 * @date 2024/01/01
 */
public interface UserService extends BaseService<User> {

    /**
     * 根据id查询昵称
     *
     * @param id
     * @return
     */
    String getNicknameById(Long id);

    /**
     * 根据昵称查询用户列表
     * @param nickname 昵称
     * @return 用户列表
     */
    List<User> listByNickname(String nickname);

    /**
     * 根据用户ID列表查询用户名称
     * @param ids
     * @return
     */
    Map<Long,String> nameByIds(Collection<Long> ids);

    Map<Long, String> nicknameByIds(Collection<Long> ids);

    /**
     * 根据用户名查询用户
     * 用于用户登录和认证
     *
     * @param username 用户名
     * @return 用户信息
     */
    User getByUsername(String username);

    /**
     * 分页查询用户列表
     * 支持多条件查询
     *
     * @param page 分页对象
     * @param user 查询条件
     * @return 分页结果
     */
    Page<User> pageUsers(Page<User> page, User user);

    /**
     * 获取用户的角色列表
     *
     * @param userId 用户ID
     * @return 角色列表
     */
    List<Role> getUserRoles(Long userId);

    /**
     * 用户注册
     * 包括密码加密和状态初始化
     *
     * @param registerRequest 用户信息
     * @return 注册后的用户信息
     */
    void register(RegisterRequest registerRequest);

    /**
     * 获取用户详情
     * 包含用户基本信息和角色信息
     *
     * @param id 用户ID
     * @return 用户详情DTO
     */
    UserDTO getUserById(Long id);

    /**
     * 新增用户
     * 包括基本信息保存和角色分配
     *
     * @param userDTO 用户信息DTO
     * @return 是否成功
     */
    void saveUser(UserDTO userDTO);

    /**
     * 更新用户信息
     * 包括基本信息更新和角色更新
     *
     * @param userDTO 用户信息DTO
     * @return 是否成功
     */
    void updateUser(UserDTO userDTO);

    /**
     * 删除用户
     * 同时删除用户角色关联
     *
     * @param id 用户ID
     * @return 是否成功
     */
    boolean deleteUser(Long id);

    /**
     * 修改用户状态
     *
     * @param id 用户ID
     * @param status 状态
     * @return 是否成功
     */
    boolean updateStatus(Long id, Status status);

    /**
     * 分配用户角色
     * 先删除原有角色，再添加新角色
     *
     * @param userId 用户ID
     * @param roleIds 角色ID列表
     * @return 是否成功
     */
    boolean assignRoles(Long userId, List<Long> roleIds);

    /**
     * 更新用户最后登录IP
     *
     * @param username 用户名
     * @param ip 登录IP
     * @return 是否成功
     */
    boolean updateLastLoginIp(String username, String ip);

    /**
     * 更新密码
     * 同时重置凭证过期状态
     *
     * @param request 密码更新请求
     * @return 是否成功
     */
    boolean updatePassword(UpdatePasswordDto request);

    /**
     * 获取用户认证信息
     * 包括：
     * 1. 用户基本信息验证
     * 2. 用户状态检查
     * 3. 用户权限获取
     *
     * @param username 用户名
     * @return Spring Security用户详情对象
     * @throws UsernameNotFoundException 用户不存在时抛出此异常
     */
    UserDetails getUserByUsername(String username) throws UsernameNotFoundException;

    /**
     * 设置用户头像
     * @param avatarUrl 头像URL地址
     * @param userId 用户id
     */
    void uploadAvatar(String avatarUrl, Long userId);

    /**
     * 重置密码
     * @param userId 用户ID
     * @param newPassword 新密码
     * @return 是否成功
     */
    void resetPassword(Long userId, String newPassword);

    /**
     * 根据邮箱或手机号查询用户
     * @param account 邮箱或手机号
     * @return 用户信息
     */
    User getByEmailOrPhone(String account);

    /**
     * 根据邮箱查询用户
     * @param email 邮箱
     * @return 用户信息
     */
    User getByEmail(String email);

    /**
     * 重置密码
     * @param email 邮箱
     * @param newPassword 新密码
     */
    void resetPassword(String email, String newPassword);

    /**
     * 更新用户邮箱
     * @param updateEmailDTO 更换邮箱参数
     * @return 是否成功
     */
    boolean updateEmail(UpdateEmailDTO updateEmailDTO);
} 