package net.qrxa.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.enums.ErrorCode;
import net.qrxa.framework.common.utils.ServiceAssert;
import net.qrxa.framework.config.mybatis.service.impl.BaseServiceImpl;
import net.qrxa.mapper.AppVersionMapper;
import net.qrxa.model.entity.AppVersion;
import net.qrxa.model.enums.Platform;
import net.qrxa.model.enums.VersionStatus;
import net.qrxa.model.request.AppVersionCreateRequest;
import net.qrxa.model.request.AppVersionQueryRequest;
import net.qrxa.model.request.AppVersionUpdateRequest;
import net.qrxa.model.response.AppVersionCheckResponse;
import net.qrxa.model.response.AppVersionResponse;
import net.qrxa.service.AppVersionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

/**
 * 应用版本管理服务实现类
 * 提供应用版本管理相关的业务逻辑实现
 *
 * @date 2024/01/01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AppVersionServiceImpl extends BaseServiceImpl<AppVersionMapper, AppVersion> implements AppVersionService {

    /**
     * 分页查询应用版本列表
     *
     * @param page         分页对象
     * @param queryRequest 查询条件
     * @return 分页结果
     */
    @Override
    public Page<AppVersion> pageAppVersions(Page<AppVersion> page, AppVersionQueryRequest queryRequest) {
        LambdaQueryWrapper<AppVersion> wrapper = Wrappers.lambdaQuery();
        if (Objects.nonNull(queryRequest)) {
            wrapper.eq(Objects.nonNull(queryRequest.getPlatform()), AppVersion::getPlatform, queryRequest.getPlatform())
                    .like(StrUtil.isNotBlank(queryRequest.getAppVersion()), AppVersion::getAppVersion, queryRequest.getAppVersion())
                    .eq(Objects.nonNull(queryRequest.getStatus()), AppVersion::getStatus, queryRequest.getStatus())
                    .orderByDesc(AppVersion::getId);
        }
        return page(page, wrapper);
    }

    /**
     * 根据版本ID获取应用版本详情
     *
     * @param id 版本ID
     * @return 版本详情
     */
    @Override
    public AppVersionResponse getAppVersionById(Long id) {
        AppVersion version = getById(id);
        ServiceAssert.notNull(version, "版本不存在");

        AppVersionResponse versionResponse = new AppVersionResponse();
        BeanUtil.copyProperties(version, versionResponse);
        return versionResponse;
    }

    /**
     * 新增应用版本
     *
     * @param createRequest 版本创建请求
     */
    @Override
    @Transactional
    public void saveAppVersion(AppVersionCreateRequest createRequest) {
        ServiceAssert.notNull(createRequest, "版本信息不能为空");
        ServiceAssert.notNull(createRequest.getPlatform(), "平台类型不能为空");
        ServiceAssert.notEmpty(createRequest.getAppVersion(), "版本号不能为空");
        ServiceAssert.notEmpty(createRequest.getMinSupportedVersion(), "最低支持版本号不能为空");
        ServiceAssert.notEmpty(createRequest.getDownloadUrl(), "下载地址不能为空");

        // 检查版本号是否已存在
        AppVersion existVersion = getOne(Wrappers.<AppVersion>lambdaQuery()
                .eq(AppVersion::getPlatform, createRequest.getPlatform())
                .eq(AppVersion::getAppVersion, createRequest.getAppVersion()));
        ServiceAssert.isNull(existVersion, "该平台版本号已存在");

        AppVersion version = new AppVersion();
        BeanUtil.copyProperties(createRequest, version);

        ServiceAssert.state(save(version), ErrorCode.OPERATION_FAILURE.code(), "添加失败");
        log.info("版本[{}]创建成功", version.getAppVersion());
    }

    /**
     * 更新应用版本信息
     *
     * @param updateRequest 版本更新请求
     */
    @Override
    @Transactional
    public void updateAppVersion(AppVersionUpdateRequest updateRequest) {
        ServiceAssert.notNull(updateRequest, "版本信息不能为空");
        ServiceAssert.notNull(updateRequest.getId(), "版本ID不能为空");

        AppVersion existVersion = getById(updateRequest.getId());
        ServiceAssert.notNull(existVersion, "版本不存在");

        // 如果更新了版本号，检查新版本号是否已存在
        if (StrUtil.isNotBlank(updateRequest.getAppVersion()) &&
                !Objects.equals(updateRequest.getAppVersion(), existVersion.getAppVersion())) {
            AppVersion versionModel = getOne(Wrappers.<AppVersion>lambdaQuery()
                    .eq(AppVersion::getPlatform, existVersion.getPlatform())
                    .eq(AppVersion::getAppVersion, updateRequest.getAppVersion()));
            ServiceAssert.isNull(versionModel, "该平台版本号已存在");
        }

        AppVersion version = new AppVersion();
        version.setId(updateRequest.getId());
        version.setPlatform(updateRequest.getPlatform());
        version.setAppVersion(updateRequest.getAppVersion());
        version.setMinSupportedVersion(updateRequest.getMinSupportedVersion());
        version.setDownloadUrl(updateRequest.getDownloadUrl());
        version.setForceUpdate(updateRequest.getForceUpdate());
        version.setReleaseNotes(updateRequest.getReleaseNotes());
        version.setStatus(updateRequest.getStatus());
        version.setPublishTime(updateRequest.getPublishTime());
        version.setRollbackVersion(updateRequest.getRollbackVersion());
        version.setVersion(existVersion.getVersion());

        ServiceAssert.state(updateById(version), ErrorCode.OPERATION_FAILURE.code(), "数据已被他人修改，请刷新后重试");
        log.info("版本[{}]更新成功", version.getAppVersion());
    }

    /**
     * 删除应用版本
     *
     * @param id 版本ID
     */
    @Override
    @Transactional
    public void deleteAppVersion(Long id) {
        ServiceAssert.notNull(id, "版本ID不能为空");

        AppVersion version = getById(id);
        ServiceAssert.notNull(version, "版本不存在");

        ServiceAssert.state(removeById(id), ErrorCode.OPERATION_FAILURE.code(), "删除失败");
        log.info("版本[{}]删除成功", version.getAppVersion());
    }

    /**
     * 更新应用版本状态
     *
     * @param id     版本ID
     * @param status 新状态
     */
    @Override
    @Transactional
    public void updateStatus(Long id, VersionStatus status) {
        ServiceAssert.notNull(id, "版本ID不能为空");
        ServiceAssert.notNull(status, "版本状态不能为空");

        AppVersion version = getById(id);
        ServiceAssert.notNull(version, "版本不存在");

        // 检查状态是否发生变化
        if (Objects.equals(version.getStatus(), status)) {
            log.info("版本[{}]状态已经是[{}]，无需更新", version.getAppVersion(), status.getDesc());
            return;
        }

        AppVersion updateVersion = new AppVersion();
        updateVersion.setId(id);
        updateVersion.setStatus(status);
        updateVersion.setVersion(version.getVersion());

        ServiceAssert.state(updateById(updateVersion), ErrorCode.OPERATION_FAILURE.code(), "状态更新失败");
        log.info("版本[{}]状态更新为[{}]成功", version.getAppVersion(), status.getDesc());
    }

    /**
     * APP版本检测
     *
     * @param platform       平台类型
     * @param currentVersion 当前版本号
     * @return 版本检测结果
     */
    @Override
    public AppVersionCheckResponse checkVersion(Platform platform, String currentVersion) {
        ServiceAssert.notNull(platform, "平台类型不能为空");
        ServiceAssert.notEmpty(currentVersion, "当前版本号不能为空");

        // 获取该平台最新的上线版本
        AppVersion latestVersion = getOne(Wrappers.<AppVersion>lambdaQuery()
                .eq(AppVersion::getPlatform, platform)
                .eq(AppVersion::getStatus, VersionStatus.ONLINE)
                .orderByDesc(AppVersion::getPublishTime)
                .last("LIMIT 1"));

        AppVersionCheckResponse response = new AppVersionCheckResponse();

        if (Objects.isNull(latestVersion)) {
            // 没有找到上线版本
            response.setHasNewVersion(false);
            response.setForceUpdate(false);
            response.setMessage("暂无可用版本");
            return response;
        }

        // 比较版本号
        boolean hasNewVersion = compareVersions(currentVersion, latestVersion.getAppVersion()) < 0;
        boolean needForceUpdate = Objects.nonNull(latestVersion.getMinSupportedVersion()) &&
                compareVersions(currentVersion, latestVersion.getMinSupportedVersion()) < 0;

        response.setHasNewVersion(hasNewVersion);
        response.setForceUpdate(needForceUpdate);
        response.setLatestVersion(latestVersion.getAppVersion());
        response.setMinSupportedVersion(latestVersion.getMinSupportedVersion());
        response.setDownloadUrl(latestVersion.getDownloadUrl());
        response.setReleaseNotes(latestVersion.getReleaseNotes());

        if (hasNewVersion) {
            response.setMessage(needForceUpdate ? "发现新版本，需要强制更新" : "发现新版本，建议更新");
        } else {
            response.setMessage("当前已是最新版本");
        }

        log.info("版本检测 - 平台[{}], 当前版本[{}], 最新版本[{}], 需要更新[{}]", 
                platform.getDesc(), currentVersion, latestVersion.getAppVersion(), hasNewVersion);

        return response;
    }

    /**
     * 比较版本号
     * 支持 x.y 格式的版本号比较
     *
     * @param version1 版本号1
     * @param version2 版本号2
     * @return 比较结果：负数表示version1 < version2，0表示相等，正数表示version1 > version2
     */
    private int compareVersions(String version1, String version2) {
        if (Objects.equals(version1, version2)) {
            return 0;
        }

        if (StrUtil.isBlank(version1) || StrUtil.isBlank(version2)) {
            return StrUtil.isBlank(version1) ? -1 : 1;
        }

        try {
            // 解析版本号 x.y 格式
            String[] parts1 = version1.split("\\.");
            String[] parts2 = version2.split("\\.");

            // 确保两个版本号都有主版本号和次版本号
            if (parts1.length < 2 || parts2.length < 2) {
                log.warn("版本号格式不正确: version1={}, version2={}", version1, version2);
                return version1.compareTo(version2);
            }

            // 比较主版本号
            int major1 = Integer.parseInt(parts1[0]);
            int major2 = Integer.parseInt(parts2[0]);

            if (major1 != major2) {
                return Integer.compare(major1, major2);
            }

            // 主版本号相同，比较次版本号
            int minor1 = Integer.parseInt(parts1[1]);
            int minor2 = Integer.parseInt(parts2[1]);

            return Integer.compare(minor1, minor2);

        } catch (NumberFormatException e) {
            log.warn("版本号解析失败: version1={}, version2={}, error={}", version1, version2, e.getMessage());
            // 解析失败时使用字符串比较
            return version1.compareTo(version2);
        }
    }
}