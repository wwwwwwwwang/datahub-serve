package net.qrxa.framework.common.storage.service;


import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 文件上传接口
 *
 * @author
 * @date 2017-12-14-上午10:45
 */
public interface FileStorage {
    /**
     * 上传文件
     * @param multipartFile 文件
     * @param code 配置文件配置code
     * @return
     */
    String upload(MultipartFile multipartFile,String code);
    /**
     * 下载文件
     * @param response
     * @param destPath 路径
     * @return
     */
     void download(HttpServletResponse response, String destPath) throws IOException;

    /**
     * 删除文件
     * @param path 路径
     * @return
     */
    Boolean deleteFile(String path);


}