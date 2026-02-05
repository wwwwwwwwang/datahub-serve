package net.qrxa.framework.common.storage.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;

/**
 * 分片上传初始化请求
 *
 * @author qrxa
 */
@Data
@Schema(description = "分片上传初始化请求")
public class ChunkUploadInitRequest {

    @Schema(description = "文件MD5值，用于断点续传和文件校验", required = true, example = "d41d8cd98f00b204e9800998ecf8427e")
    @NotBlank(message = "文件MD5不能为空")
    private String fileMd5;

    @Schema(description = "原始文件名", required = true, example = "example.zip")
    @NotBlank(message = "文件名不能为空")
    private String fileName;

    @Schema(description = "文件总大小(字节)", required = true, example = "104857600")
    @NotNull(message = "文件大小不能为空")
    @Positive(message = "文件大小必须大于0")
    private Long fileSize;

    @Schema(description = "业务代码，对应storage配置中的code", required = true, example = "model")
    @NotBlank(message = "业务代码不能为空")
    private String code;
}
