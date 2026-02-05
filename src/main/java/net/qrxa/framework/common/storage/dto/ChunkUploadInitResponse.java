package net.qrxa.framework.common.storage.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

/**
 * 分片上传初始化响应
 *
 * @author qrxa
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "分片上传初始化响应")
public class ChunkUploadInitResponse {

    @Schema(description = "上传任务ID", example = "a1b2c3d4e5f6")
    private String uploadId;

    @Schema(description = "分片大小(字节)", example = "5242880")
    private Long chunkSize;

    @Schema(description = "总分片数", example = "20")
    private Integer totalChunks;

    @Schema(description = "已上传的分片索引集合（用于断点续传）")
    private Set<Integer> uploadedChunks;

    @Schema(description = "是否为续传任务", example = "false")
    private Boolean resumed;
}
