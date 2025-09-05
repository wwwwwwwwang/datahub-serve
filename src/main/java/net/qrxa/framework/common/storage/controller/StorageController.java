package net.qrxa.framework.common.storage.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.storage.service.FileStorage;

import net.qrxa.framework.config.web.controller.BaseController;
import net.qrxa.framework.config.web.protocol.Result;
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
@Tag(name = "文件管理", description = "提供文件上传下载功能")
@RestController
@RequestMapping("/storage")
@RequiredArgsConstructor
public class StorageController extends BaseController {

    private final FileStorage fileStorage;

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


}