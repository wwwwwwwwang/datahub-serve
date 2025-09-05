package net.qrxa.framework.common.storage.properties;

import lombok.Data;
import net.qrxa.framework.common.utils.TemplateUtils;

/**
 * 文件配置
 */
@Data
public class FileProperties {
    /** 文件code**/
    private String code;
    /** 是否加密，设置了压缩则不会加密**/
    private Boolean encrypt=false;
    /** 加密key**/
    private String encryptKey;
    /** 存储目录**/
    private String directory;
    /** 文件最小容量 单位M**/
    private Long fileMinSize;
    /** 文件最大容量 单位M**/
    private Long fileMaxSize;
    /** 文件允许后缀 用,分割**/
    private String fileSuffix;
    /** 当fileMinSize、fileMaxSize、fileSuffix为空时是否覆盖StorageProperties的配置 默认覆盖**/
    private Boolean cover=true;
    /** 是否需要压缩，图片文件才设置**/
    private Boolean compress=false;

    /** 精度,递归压缩的比率**/
    private Float accuracy;

    public String getParseDirectory() {
        String d= TemplateUtils.parse(directory);
        return d;
    }
}
