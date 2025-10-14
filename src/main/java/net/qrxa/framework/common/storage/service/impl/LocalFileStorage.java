package net.qrxa.framework.common.storage.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.img.Img;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.file.FileNameUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.enums.ErrorCode;
import net.qrxa.framework.common.exception.UploadFileException;
import net.qrxa.framework.common.exception.base.ServiceException;
import net.qrxa.framework.common.storage.properties.FileProperties;
import net.qrxa.framework.common.storage.properties.StorageProperties;
import net.qrxa.framework.common.storage.service.FileStorage;
import net.qrxa.framework.common.utils.ServiceAssert;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.attribute.PosixFilePermission;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * 本地文件存储服务实现类
 * 提供文件上传、下载等功能
 *
 * @author
 * @date 2017-12-14-上午10:52
 */
@Slf4j
@RequiredArgsConstructor
public class LocalFileStorage implements FileStorage {
    private final StorageProperties storageProperties;

    /**
     * 上传文件到指定的业务代码目录
     *
     * @param multipartFile 要上传的文件
     * @param code 业务代码，用于确定存储目录和文件限制
     * @return 文件相对路径
     * @throws UploadFileException 当文件验证失败、存储路径未配置、目录未配置或文件已存在时抛出
     */
    @Override
    public String upload(MultipartFile multipartFile, String code) {
        // 文件基本验证
        ServiceAssert.notNull(multipartFile, "上传文件为空");

        // 通用校验：业务代码、存储位置、文件大小和类型
        validateFileWithCode(
            code,
            multipartFile.getOriginalFilename(),
            multipartFile.getSize()
        );

        // 获取业务代码对应的目录
        FileProperties properties = validateBusinessCode(code);
        String directory = properties.getParseDirectory();
        String uploadPath = File.separator + directory;

        uploadPath += File.separator + IdUtil.fastUUID() + "." + FileNameUtil.extName(multipartFile.getOriginalFilename());
        //创建文件路径
        String destPath = storageProperties.getLocation() + uploadPath;
        File dest = new File(destPath);
        //判断文件是否已经存在
        ServiceAssert.state(!dest.exists(), "文件已经存在");
        File parentFile = dest.getParentFile();
        if (!parentFile.exists()) {
            parentFile.mkdirs();
        }
        try {
            /**
             * 需要压缩
             */
            Float accuracy=properties.getAccuracy();
            if (properties.getCompress()&&accuracy!=null&&accuracy<1) {
                Img.from(multipartFile.getInputStream()).setQuality(accuracy).write(dest);
            } else {
                if(properties.getEncrypt()!=null&&properties.getEncrypt()&&StrUtil.isNotBlank(properties.getEncryptKey())){
                    encryptWrite( multipartFile, properties, dest);
                }else{
                    /**保存文件*/
                    multipartFile.transferTo(dest);
                }
            }
            /** 改变文件的权限（仅Linux/Unix系统）**/
            if (!FileUtil.isWindows()) {
                try {
                    // 使用Java NIO设置文件权限 (644 = rw-r--r--)
                    File destFile = new File(destPath);
                    if (destFile.exists()) {
                        Set<PosixFilePermission> permissions = new HashSet<>();
                        // 所有者权限
                        permissions.add(PosixFilePermission.OWNER_READ);
                        permissions.add(PosixFilePermission.OWNER_WRITE);
                        // 群组权限
                        permissions.add(PosixFilePermission.GROUP_READ);
                        // 其他用户权限
                        permissions.add(PosixFilePermission.OTHERS_READ);

                        Files.setPosixFilePermissions(destFile.toPath(), permissions);
                    }
                } catch (Exception e) {
                    log.warn("设置文件权限失败: {}", e.getMessage());
                    // 不中断文件上传过程，仅记录警告
                }
            }
        } catch (IOException e) {
            log.error("IOException",e);
            throw new UploadFileException("上传失败");
        }

        return uploadPath;
    }

    /**
     * 通用的文件校验方法，检查业务代码、文件大小和类型
     *
     * @param code 业务代码
     * @param filename 文件名，用于校验文件类型
     * @param fileSize 文件大小(字节)
     * @throws ServiceException 当业务代码不存在、文件大小或类型不符合要求时抛出
     */
    private void validateFileWithCode(String code, String filename, Long fileSize) {
        // 校验业务代码
        ServiceAssert.hasText(code, "业务代码不能为空");

        // 校验存储位置
        validateStorageLocation();

        // 验证业务代码并获取配置
        FileProperties properties = validateBusinessCode(code);

        // 获取配置的文件大小限制
        Long fileMinSize = properties.getFileMinSize();
        Long fileMaxSize = properties.getFileMaxSize();

        // 如果配置中设置了覆盖全局配置
        if (properties.getCover()) {
            if (Objects.isNull(fileMinSize)) {
                fileMinSize = storageProperties.getFileMinSize();
            }
            if (Objects.isNull(fileMaxSize)) {
                fileMaxSize = storageProperties.getFileMaxSize();
            }
        }

        // 校验文件大小
        validateFileSize(fileSize, fileMinSize, fileMaxSize);

        // 获取配置的文件类型限制
        String fileSuffix = properties.getFileSuffix();
        if (properties.getCover() && StrUtil.isBlank(fileSuffix)) {
            fileSuffix = storageProperties.getFileSuffix();
        }

        // 校验文件类型
        validateFileType(filename, fileSuffix);
    }

    /**
     * 下载文件并写入HTTP响应
     *
     * @param response HTTP响应对象，用于写入文件内容
     * @param destPath 文件路径，格式为 "/业务代码/文件名"
     * @throws IOException 当读取或写入文件时发生IO错误
     * @throws ServiceException 当文件不存在时抛出
     * @throws UploadFileException 当业务代码未配置时抛出
     */
    @Override
    public void download(HttpServletResponse response,String destPath) throws IOException {
        String code= StrUtil.subBetween(destPath,File.separator,File.separator);
        ServiceAssert.notNull(code, ErrorCode.ILLEGAL_ARGUMENT.desc());
        FileProperties properties = storageProperties.getFilePropertiesByCode(code);
        ServiceAssert.notNull(properties, "code:" + code + "未配置");
        String location = storageProperties.getLocation();
        File dest = new File(location+destPath);
        ServiceAssert.state(dest.exists(), "文件不存在");
        byte[] bytes=FileUtil.readBytes(dest);
        if(properties.getEncrypt()!=null&&properties.getEncrypt()&&StrUtil.isNotBlank(properties.getEncryptKey())){
            bytes= SecureUtil.aes(properties.getEncryptKey().getBytes()).decrypt(bytes);
        }
        String fileName = StringUtils.substringAfterLast(destPath, File.separator);
        response.reset();
        response.setHeader("Content-Disposition", "attachment; filename=\""+fileName+"\"");
        response.addHeader("Content-Length", "" + bytes.length);
        response.setContentType("application/octet-stream; charset=UTF-8");
        IoUtil.write(response.getOutputStream(), true, bytes);
    }

    /**
     * 使用AES算法加密文件内容并写入目标文件
     *
     * @param multipartFile 要加密的文件
     * @param properties 文件配置属性，包含加密密钥
     * @param dest 目标文件
     * @throws IOException 当读取或写入文件时发生IO错误
     */
    private void encryptWrite(MultipartFile multipartFile, FileProperties properties,File dest) throws IOException {
        byte[] bytes= SecureUtil.aes(properties.getEncryptKey().getBytes()).encrypt(multipartFile.getInputStream());
        FileUtil.writeBytes(bytes,dest);
    }

    /**
     * 删除指定路径的文件
     *
     * @param path 文件的完整路径
     * @return 删除成功返回true，否则返回false
     */
    @Override
    public Boolean deleteFile(String path) {
        File file = new File(path);
        if (file.exists() && file.isFile()) {
            boolean delete = file.delete();
            if (delete) {
                return true;
            } else {
                log.info("--------------文件删除失败");
                return false;
            }
        } else {
            log.info("--------------文件不存在或者不是文件");
            return false;
        }
    }

    /**
     * 校验存储路径是否已配置
     *
     * @return 配置的存储路径
     * @throws ServiceException 当存储路径未配置时抛出
     */
    private String validateStorageLocation() {
        String location = storageProperties.getLocation();
        ServiceAssert.hasText(location, "上传文件未配置存储路径");

        // 检查路径是否存在，如果不存在则创建
        File locationDir = new File(location);
        if (!locationDir.exists()) {
            boolean created = locationDir.mkdirs();
            ServiceAssert.state(created, "无法创建存储路径: " + location);
        }

        return location;
    }

    /**
     * 校验业务代码配置是否正确
     *
     * @param code 业务代码
     * @return 对应的文件配置属性
     * @throws ServiceException 当业务代码未配置或目录未配置时抛出
     */
    private FileProperties validateBusinessCode(String code) {
        ServiceAssert.state(CollUtil.isNotEmpty(storageProperties.getDirectorys()), "未配置任何文件目录");

        FileProperties properties = storageProperties.getFilePropertiesByCode(code);
        ServiceAssert.notNull(properties, "未找到业务代码为 " + code + " 的配置");

        String directory = properties.getParseDirectory();
        ServiceAssert.hasText(directory, "业务代码 " + code + " 未配置上传目录");

        return properties;
    }

    /**
     * 校验文件大小是否在允许范围内
     *
     * @param fileSize 文件大小(字节)
     * @param minSize 最小限制(MB)，可为null表示无限制
     * @param maxSize 最大限制(MB)，可为null表示无限制
     * @throws ServiceException 当文件大小不符合限制时抛出
     */
    private void validateFileSize(Long fileSize, Long minSize, Long maxSize) {
        // 检查文件最小大小
        if (Objects.nonNull(minSize) && minSize != 0) {
            ServiceAssert.state(fileSize >= minSize * 1024L * 1024L, "上传文件不符合文件最小限制");
        }

        // 检查文件最大大小
        if (Objects.nonNull(maxSize) && maxSize != 0) {
            ServiceAssert.state(fileSize <= maxSize * 1024L * 1024L, "上传文件不符合文件最大限制");
        }
    }

    /**
     * 校验文件类型是否在允许列表中
     *
     * @param filename 文件名
     * @param fileSuffix 允许的文件后缀(逗号分隔)，可为null或空表示允许所有类型
     * @throws ServiceException 当文件类型不在允许列表中时抛出
     */
    private void validateFileType(String filename, String fileSuffix) {
        if (StrUtil.isNotBlank(fileSuffix)) {
            List<String> uploadExtensions = StrUtil.split(fileSuffix, ",");
            String extName = FileNameUtil.extName(filename.toLowerCase());
            ServiceAssert.state(uploadExtensions.contains(extName), "上传文件类型错误");
        }
    }
}
