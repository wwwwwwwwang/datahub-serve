package net.qrxa.framework.common.storage.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.PositiveOrZero;

/**
 * 分片上传请求
 *
 * @author qrxa
 */
@Data
@Schema(description = "分片上传请求")
public class ChunkUploadRequest {

    @Schema(description = "上传任务ID", required = true, example = "a1b2c3d4e5f6")
    @NotBlank(message = "上传任务ID不能为空")
    private String uploadId;

    @Schema(description = "分片索引(从0开始)", required = true, example = "0")
    @NotNull(message = "分片索引不能为空")
    @PositiveOrZero(message = "分片索引必须大于等于0")
    private Integer chunkIndex;

    @Schema(description = "分片文件", required = true)
    @NotNull(message = "分片文件不能为空")
    private MultipartFile chunk;
}
