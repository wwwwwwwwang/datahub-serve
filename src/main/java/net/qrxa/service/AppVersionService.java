package net.qrxa.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import net.qrxa.framework.config.mybatis.service.BaseService;
import net.qrxa.model.entity.AppVersion;
import net.qrxa.model.enums.Platform;
import net.qrxa.model.enums.VersionStatus;
import net.qrxa.model.request.AppVersionCreateRequest;
import net.qrxa.model.request.AppVersionQueryRequest;
import net.qrxa.model.request.AppVersionUpdateRequest;
import net.qrxa.model.response.AppVersionCheckResponse;
import net.qrxa.model.response.AppVersionResponse;

/**
 * 应用版本管理服务接口
 * 提供应用版本管理相关的业务操作
 * 包括基本的CRUD操作
 *
 * @date 2024/01/01
 */
public interface AppVersionService extends BaseService<AppVersion> {

    /**
     * 分页查询应用版本列表
     * 支持多条件查询
     *
     * @param page         分页对象
     * @param queryRequest 查询条件
     * @return 分页结果
     */
    Page<AppVersion> pageAppVersions(Page<AppVersion> page, AppVersionQueryRequest queryRequest);

    /**
     * 获取应用版本详情
     *
     * @param id 版本ID
     * @return 版本详情
     */
    AppVersionResponse getAppVersionById(Long id);

    /**
     * 新增应用版本
     *
     * @param createRequest 版本创建请求
     */
    void saveAppVersion(AppVersionCreateRequest createRequest);

    /**
     * 更新应用版本信息
     *
     * @param updateRequest 版本更新请求
     */
    void updateAppVersion(AppVersionUpdateRequest updateRequest);

    /**
     * 删除应用版本
     *
     * @param id 版本ID
     */
    void deleteAppVersion(Long id);

    /**
     * 更新应用版本状态
     *
     * @param id     版本ID
     * @param status 新状态
     */
    void updateStatus(Long id, VersionStatus status);

    /**
     * APP版本检测
     *
     * @param platform       平台类型
     * @param currentVersion 当前版本号
     * @return 版本检测结果
     */
    AppVersionCheckResponse checkVersion(Platform platform, String currentVersion);
}