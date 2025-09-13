package net.qrxa.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.annotation.Log;
import net.qrxa.framework.common.onnx.CocciDiaPredictService;
import net.qrxa.framework.common.onnx.entity.DetectResult;
import net.qrxa.framework.config.web.controller.BaseController;
import net.qrxa.framework.config.web.protocol.Result;
import net.qrxa.model.enums.BusinessType;
import net.qrxa.model.request.DetectRequest;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @ClassName OnnxController
 * @Desc
 * @Author wangjian
 * @Date 2025/9/8 13:57
 * @Version 1.0
 **/
@Tag(name = "模型检测", description = "提供模型检测等相关接口")
@Slf4j
@RestController
@RequestMapping("/onnx")
@RequiredArgsConstructor
public class OnnxController extends BaseController{

    private final CocciDiaPredictService cocciDiaPredictService;

    @Log(title = "模型检测", businessType = BusinessType.OTHER)
    @Operation(summary = "模型检测")
    @PostMapping("/detect")
    public Result<DetectResult> detect(@RequestBody DetectRequest detectRequest) {
        DetectResult result = cocciDiaPredictService.detect(detectRequest.getModelPath(), detectRequest.getImgPath());
        return success(result);
    }
}
