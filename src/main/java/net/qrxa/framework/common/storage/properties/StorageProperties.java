package net.qrxa.framework.common.storage.properties;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 本地存储属性配置
 *
 * @author
 * @date 2017-12-19
 */
/**RefreshScope 是spring cloud提供的一种特殊的scope实现，用来实现配置、实例热加载*/
/**读取配置中心的配置*/
@Data
@Slf4j
@ConfigurationProperties(prefix = "qrxa.storage")
public class StorageProperties {
    /**
     * 存储位置
     */
    private String location;
    /**
     * 文件访问链接
     */
    private String url;
    /**
     * 文件最小容量 单位M
     */
    private Long fileMinSize;
    /**
     * 文件最大容量 单位M
     */
    private Long fileMaxSize;
    /**
     * 文件允许后缀 用,分割
     */
    private String fileSuffix;
    /**
     * 存储目录 key:业务名称 value:目录
     */
    private List<FileProperties> directorys = new ArrayList<>();

    /**
     * 获取文件访问路径
     * @param path 文件路径
     * @return
     */
    public String getFileUrl(String path){
        if(StrUtil.isBlank(path)){
            return null;
        }
        path="storage"+path.replace(location,"");
        return url+ FileUtil.normalize("/"+path);
    }

    /**
     * 使用Code获取文件配置
     * @param code
     * @return
     */
    public FileProperties getFilePropertiesByCode(String code){
        return this.getDirectorys().stream().filter(fileProperties -> Objects.equals(code, fileProperties.getCode())).findAny().orElse(null);
    }
    /**
     * 使用Code获取文件存储位置
     * @param code
     * @return
     */
    public String getFileDirectoryByCode(String code){
        FileProperties fileProperties=getFilePropertiesByCode(code);
        if(fileProperties!=null&& StrUtil.isNotBlank(fileProperties.getDirectory())){
            String directory=fileProperties.getParseDirectory();
            File file=new File(this.getLocation()+File.separator+ directory);
            if(file.isAbsolute()&&!file.exists()){
                file.mkdirs();
            }
            return directory;
        }
        return null;
    }

}
