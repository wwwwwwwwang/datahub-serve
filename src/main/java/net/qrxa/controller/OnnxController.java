package net.qrxa.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.annotation.Log;
//import net.qrxa.framework.common.onnx.CocciDiaPredictService;
import net.qrxa.framework.config.web.controller.BaseController;
import net.qrxa.framework.config.web.protocol.Result;
import net.qrxa.model.enums.BusinessType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @ClassName OnnxController
 * @Desc
 * @Author wangjian
 * @Date 2025/9/8 13:57
 * @Version 1.0
 **/
@Tag(name = "认证管理", description = "提供登录、注册等认证相关接口")
@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class OnnxController extends BaseController{

//    private final CocciDiaPredictService cocciDiaPredictService;

    @Log(title = "模型检测", businessType = BusinessType.OTHER)
    @Operation(summary = "模型检测")
    @GetMapping("/detect/{modelPath}/{imgPath}")
    public Result<Void> detect(@PathVariable String modelPath, @PathVariable String imgPath) {
//        String result = cocciDiaPredictService.detect(modelPath, imgPath);
//        return Result.buildSuccess(result);
        return Result.buildSuccess();
    }
}
