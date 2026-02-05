package net.qrxa.framework.common.storage.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.annotation.RateLimiter;
import net.qrxa.framework.common.storage.dto.ChunkUploadInitRequest;
import net.qrxa.framework.common.storage.dto.ChunkUploadInitResponse;
import net.qrxa.framework.common.storage.dto.ChunkUploadRequest;
import net.qrxa.framework.common.storage.entity.UploadTask;
import net.qrxa.framework.common.storage.service.ChunkUploadService;
import net.qrxa.framework.common.storage.service.FileStorage;

import net.qrxa.framework.config.web.controller.BaseController;
import net.qrxa.framework.config.web.protocol.Result;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * 文件存储控制器
 *
 * @author qrxa
 * @date 2024/06/25
 */
@Slf4j
@Tag(name = "文件管理", description = "提供文件上传下载功能，支持普通上传和大文件分片上传")
@RestController
@RequestMapping("/storage")
@RequiredArgsConstructor
public class StorageController extends BaseController {

    private final FileStorage fileStorage;
    private final ChunkUploadService chunkUploadService;

    // ------------------ 基本文件上传下载 ------------------

    @Operation(summary = "上传文件")
    @PostMapping("/upload/{code}")
    public Result<String> upload(
            @Parameter(description = "文件")
            @RequestParam("file") MultipartFile file,
            @PathVariable String code) {
        String filePath = fileStorage.upload(file, code);
        return success("上传成功", filePath);
    }

    @Operation(summary = "下载文件")
    @GetMapping(value = "/download")
    @Parameter(name = "path", description = "文件路径", required = true, in = ParameterIn.QUERY)
    public void download(HttpServletResponse response, String path) throws IOException {
        fileStorage.download(response, path);
    }

    // ------------------ 分片上传（支持断点续传） ------------------

    @Operation(summary = "初始化分片上传", description = "初始化上传任务，返回uploadId和分片信息。如果存在相同MD5的未完成任务，则返回已有任务（断点续传）")
    @RateLimiter(key = "chunk:init", time = 60, count = 10)
    @PostMapping("/chunk/init")
    public Result<ChunkUploadInitResponse> initChunkUpload(@Validated @RequestBody ChunkUploadInitRequest request) {
        ChunkUploadInitResponse response = chunkUploadService.initUpload(request);
        return Result.buildSuccess(response);
    }

    @Operation(summary = "上传分片", description = "上传单个分片文件")
    @RateLimiter(key = "chunk:upload", time = 60, count = 200)
    @PostMapping("/chunk/upload")
    public Result<Void> uploadChunk(@Validated @ModelAttribute ChunkUploadRequest request) {
        chunkUploadService.uploadChunk(request.getUploadId(), request.getChunkIndex(), request.getChunk());
        return Result.buildSuccess();
    }

    @Operation(summary = "合并分片", description = "合并所有已上传的分片，生成最终文件")
    @RateLimiter(key = "chunk:merge", time = 60, count = 10)
    @PostMapping("/chunk/merge/{uploadId}")
    public Result<String> mergeChunks(
            @Parameter(description = "上传任务ID") @PathVariable String uploadId) {
        String path = chunkUploadService.mergeChunks(uploadId);
        return success("合并成功", path);
    }

    @Operation(summary = "获取上传进度", description = "获取上传任务的进度信息")
    @GetMapping("/chunk/progress/{uploadId}")
    public Result<UploadTask> getChunkProgress(
            @Parameter(description = "上传任务ID") @PathVariable String uploadId) {
        UploadTask task = chunkUploadService.getUploadProgress(uploadId);
        return Result.buildSuccess(task);
    }

    @Operation(summary = "取消上传", description = "取消上传任务，清理临时文件")
    @DeleteMapping("/chunk/cancel/{uploadId}")
    public Result<Void> cancelChunkUpload(
            @Parameter(description = "上传任务ID") @PathVariable String uploadId) {
        chunkUploadService.cancelUpload(uploadId);
        return Result.buildSuccess();
    }
}