package net.qrxa.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @ClassName ChatController
 * @Desc
 * @Author wangjian
 * @Date 2025/9/8 13:57
 * @Version 1.0
 **/
@Tag(name = "大模型调用", description = "提供大模型调用等相关接口")
@Slf4j
@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
public class ChatController {


}
