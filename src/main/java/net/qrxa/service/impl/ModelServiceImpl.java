package net.qrxa.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.enums.ErrorCode;
import net.qrxa.framework.common.inference.entity.InferenceResult;
import net.qrxa.framework.common.inference.service.ModelInferenceService;
import net.qrxa.framework.common.openai.entity.Message;
import net.qrxa.framework.common.openai.service.OpenAiService;
import net.qrxa.framework.common.storage.properties.StorageProperties;
import net.qrxa.framework.common.utils.ServiceAssert;
import net.qrxa.framework.config.mybatis.service.impl.BaseServiceImpl;
import net.qrxa.mapper.ModelMapper;
import net.qrxa.model.entity.Model;
import net.qrxa.model.enums.DataType;
import net.qrxa.model.enums.ModelStatus;
import net.qrxa.model.enums.TranslatorType;
import net.qrxa.framework.common.inference.utils.ModelInspector;
import net.qrxa.model.request.ModelCreateRequest;
import net.qrxa.model.request.ModelQueryRequest;
import net.qrxa.model.request.ModelUpdateRequest;
import net.qrxa.model.request.DetectRequest;
import net.qrxa.model.request.SaveDetectLogRequest;
import net.qrxa.model.response.ModelParseResponse;
import net.qrxa.model.response.ModelResponse;
import net.qrxa.service.ModelCheckLogService;
import net.qrxa.service.ModelService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * 模型服务实现类
 * 提供模型管理相关的业务逻辑实现
 * 
 * 使用 DJL (Deep Java Library) 作为统一的模型推理引擎
 *
 * @date 2024/01/01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ModelServiceImpl extends BaseServiceImpl<ModelMapper, Model> implements ModelService {

    /**
     * DJL 推理服务
     */
    private final ModelInferenceService modelInferenceService;

    /**
     * 模型检测记录服务
     */
    private final ModelCheckLogService modelCheckLogService;

    /**
     * OpenAI服务
     */
    private final OpenAiService openAiService;

    /**
     * 存储配置
     */
    private final StorageProperties storageProperties;

    /**
     * AI检测
     *
     * @param modelId   模型ID
     * @param imagePath 图片路径
     * @return 检测结果
     */
    @Override
    public String chat(Long modelId, String imagePath) {
        // 校验模型是否存在
        Model model = getById(modelId);
        ServiceAssert.notNull(model, "模型不存在");
        ServiceAssert.state(Objects.equals(model.getStatus(), ModelStatus.ONLINE), "模型未上线");
        // AI检测参数
        Message message = new Message();
        // 补全图片路径
        message.setImageUrl(storageProperties.getFileUrl(imagePath));
        // 补全系统提示词
        message.setSystemPrompt(model.getSystemPrompt());
        // 补全图片提示词
        message.setImagePrompt(model.getImagePrompt());
        // AI检测
        return openAiService.chat(message);
    }



    /**
     * 模型检测 (DJL 推理) - 支持动态参数覆盖
     *
     * @param request 检测请求
     * @return 检测结果
     */
    @Override
    public Object detect(DetectRequest request) {
        // 校验模型是否存在
        Model model = getById(request.getModelId());
        ServiceAssert.notNull(model, "模型不存在");
        ServiceAssert.state(Objects.equals(model.getStatus(), ModelStatus.ONLINE), "模型未上线");

        // 如果未配置 translatorType，根据 outputType 自动推断 (优先于复制)
        if (model.getTranslatorType() == null) {
            TranslatorType inferredType = inferTranslatorType(model);
            model.setTranslatorType(inferredType);
            log.info("自动推断 translatorType: model={}, outputType={} -> translatorType={}",
                    model.getName(), model.getOutputType(), inferredType);
        }

        // 检查是否有动态参数覆盖
        boolean hasOverrides = request.getConfThreshold() != null
                || request.getNmsThreshold() != null
                || StrUtil.isNotBlank(request.getInputMean())
                || StrUtil.isNotBlank(request.getInputStd());

        if (hasOverrides) {
            // 创建模型副本以应用覆盖参数
            Model overrideModel = new Model();
            BeanUtil.copyProperties(model, overrideModel);

            // 应用参数覆盖
            if (request.getConfThreshold() != null) {
                overrideModel.setConfThreshold(request.getConfThreshold());
            }
            if (request.getNmsThreshold() != null) {
                overrideModel.setNmsThreshold(request.getNmsThreshold());
            }
            if (StrUtil.isNotBlank(request.getInputMean())) {
                overrideModel.setInputMean(request.getInputMean());
                log.debug("覆盖归一化均值: {}", request.getInputMean());
            }
            if (StrUtil.isNotBlank(request.getInputStd())) {
                overrideModel.setInputStd(request.getInputStd());
                log.debug("覆盖归一化标准差: {}", request.getInputStd());
            }
            
            // 使用覆盖后的模型进行推理
            model = overrideModel;
        }

        log.info("使用 DJL 推理服务: model={}, translatorType={}, conf={}, nms={}", 
                model.getName(), model.getTranslatorType(), model.getConfThreshold(), model.getNmsThreshold());
        
        InferenceResult<?> result = modelInferenceService.predict(model, request.getImgPath());

        if (!result.isSuccess()) {
            log.error("DJL 推理失败: {}", result.getErrorMessage());
            throw new RuntimeException("模型推理失败: " + result.getErrorMessage());
        }

        return result;
    }

    /**
     * 根据 outputType 推断 translatorType
     * 
     * @param model 模型实体
     * @return 推断的 translatorType
     */
    private TranslatorType inferTranslatorType(Model model) {
        if (Objects.equals(model.getOutputType(), DataType.STRING)) {
            // 字符串输出 -> 分类任务
            return TranslatorType.CLASSIFICATION;
        } else if (Objects.equals(model.getOutputType(), DataType.IMAGE)) {
            // 图像输出 -> 目标检测任务 (默认使用 YOLO_V8)
            return TranslatorType.YOLO_V8;
        } else {
            // 其他情况使用原始输出
            return TranslatorType.RAW;
        }
    }

    /**
     * 分页查询模型列表
     *
     * @param page         分页对象
     * @param queryRequest 查询条件
     * @return 分页结果
     */
    @Override
    public Page<Model> pageModels(Page<Model> page, ModelQueryRequest queryRequest) {
        LambdaQueryWrapper<Model> wrapper = Wrappers.lambdaQuery();
        if (Objects.nonNull(queryRequest)) {
            wrapper.like(StrUtil.isNotBlank(queryRequest.getName()), Model::getName, queryRequest.getName())
                    .eq(Objects.nonNull(queryRequest.getInputType()), Model::getInputType, queryRequest.getInputType())
                    .eq(Objects.nonNull(queryRequest.getOutputType()), Model::getOutputType,
                            queryRequest.getOutputType())
                    .eq(Objects.nonNull(queryRequest.getStatus()), Model::getStatus, queryRequest.getStatus())
                    .like(StrUtil.isNotBlank(queryRequest.getFeatures()), Model::getFeatures,
                            queryRequest.getFeatures())
                    .eq(Objects.nonNull(queryRequest.getTranslatorType()), Model::getTranslatorType,
                            queryRequest.getTranslatorType())
                    .orderByDesc(Model::getId);
        }
        return page(page, wrapper);
    }

    /**
     * 根据模型ID获取模型详情
     *
     * @param id 模型ID
     * @return 模型详情
     */
    @Override
    public ModelResponse getModelById(Long id) {
        Model model = getById(id);
        ServiceAssert.notNull(model, "模型不存在");

        ModelResponse modelResponse = new ModelResponse();
        BeanUtil.copyProperties(model, modelResponse);
        return modelResponse;
    }

    /**
     * 新增模型
     *
     * @param createRequest 模型创建请求
     */
    @Override
    @Transactional
    public void saveModel(ModelCreateRequest createRequest) {
        ServiceAssert.notNull(createRequest, "模型信息不能为空");
        ServiceAssert.notEmpty(createRequest.getName(), "模型名称不能为空");
        ServiceAssert.notEmpty(createRequest.getPath(), "模型路径不能为空");
        ServiceAssert.notNull(createRequest.getInputType(), "模型输入类型不能为空");
        ServiceAssert.notNull(createRequest.getOutputType(), "模型输出类型不能为空");

        // 检查模型名称是否已存在
        Model existModel = getOne(Wrappers.<Model>lambdaQuery().eq(Model::getName, createRequest.getName()));
        ServiceAssert.isNull(existModel, "模型名称已存在");

        // 检查模型路径是否已存在
        existModel = getOne(Wrappers.<Model>lambdaQuery().eq(Model::getPath, createRequest.getPath()));
        ServiceAssert.isNull(existModel, "模型路径已存在");

        Model model = new Model();
        BeanUtil.copyProperties(createRequest, model);

        ServiceAssert.state(save(model), ErrorCode.OPERATION_FAILURE.code(), "添加失败");
        log.info("模型[{}]创建成功", model.getName());
    }

    /**
     * 更新模型信息
     *
     * @param updateRequest 模型更新请求
     */
    @Override
    @Transactional
    public void updateModel(ModelUpdateRequest updateRequest) {
        ServiceAssert.notNull(updateRequest, "模型信息不能为空");
        ServiceAssert.notNull(updateRequest.getId(), "模型ID不能为空");

        Model existModel = getById(updateRequest.getId());
        ServiceAssert.notNull(existModel, "模型不存在");

        // 如果更新了模型名称，检查新名称是否已存在
        if (StrUtil.isNotBlank(updateRequest.getName()) &&
                !Objects.equals(updateRequest.getName(), existModel.getName())) {
            Model nameModel = getOne(Wrappers.<Model>lambdaQuery().eq(Model::getName, updateRequest.getName()));
            ServiceAssert.isNull(nameModel, "模型名称已存在");
        }

        // 如果更新了模型路径，检查新路径是否已存在
        if (StrUtil.isNotBlank(updateRequest.getPath()) &&
                !Objects.equals(updateRequest.getPath(), existModel.getPath())) {
            Model pathModel = getOne(Wrappers.<Model>lambdaQuery().eq(Model::getPath, updateRequest.getPath()));
            ServiceAssert.isNull(pathModel, "模型路径已存在");
        }

        Model model = new Model();
        BeanUtil.copyProperties(updateRequest, model);
        model.setVersion(existModel.getVersion());

        if (updateById(model)) {
            // 更新成功后，清除模型缓存，确保下次推理时使用新的配置 (如 translator类型、labels等)
            modelInferenceService.evictModelCache(model);
            log.info("模型[{}]更新成功，已清除推理缓存", model.getName());
        } else {
            throw new RuntimeException("数据已被他人修改，请刷新后重试");
        }
    }

    /**
     * 删除模型
     *
     * @param id 模型ID
     */
    @Override
    @Transactional
    public void deleteModel(Long id) {
        ServiceAssert.notNull(id, "模型ID不能为空");

        Model model = getById(id);
        ServiceAssert.notNull(model, "模型不存在");

        if (removeById(id)) {
            // 删除成功后，清除模型缓存
            modelInferenceService.evictModelCache(model);
            log.info("模型[{}]删除成功，已清除推理缓存", model.getName());
        } else {
            throw new RuntimeException("删除失败");
        }
    }

    /**
     * 更新模型状态
     *
     * @param id     模型ID
     * @param status 新状态
     */
    @Override
    @Transactional
    public void updateStatus(Long id, ModelStatus status) {
        ServiceAssert.notNull(id, "模型ID不能为空");
        ServiceAssert.notNull(status, "模型状态不能为空");

        Model model = getById(id);
        ServiceAssert.notNull(model, "模型不存在");

        // 检查状态是否发生变化
        if (Objects.equals(model.getStatus(), status)) {
            log.info("模型[{}]状态已经是[{}]，无需更新", model.getName(), status.getDesc());
            return;
        }

        Model updateModel = new Model();
        updateModel.setId(id);
        updateModel.setStatus(status);
        updateModel.setVersion(model.getVersion());

        ServiceAssert.state(updateById(updateModel), ErrorCode.OPERATION_FAILURE.code(), "状态更新失败");
        log.info("模型[{}]状态更新为[{}]成功", model.getName(), status.getDesc());
    }

    /**
     * 获取所有上线模型列表
     * 用于检测页面选择模型
     *
     * @return 上线模型列表
     */
    @Override
    public List<Model> getOnlineModels() {
        LambdaQueryWrapper<Model> wrapper = Wrappers.lambdaQuery();
        wrapper.eq(Model::getStatus, ModelStatus.ONLINE)
                .orderByDesc(Model::getId);

        List<Model> models = list(wrapper);
        log.info("获取上线模型列表，共{}个模型", models.size());
        return models;
    }

    /**
     * 手动保存检测记录
     * 由前端触发保存检测记录
     *
     * @param saveRequest 保存检测记录请求
     */
    @Override
    public void saveDetectLog(SaveDetectLogRequest saveRequest) {
        ServiceAssert.notNull(saveRequest, "保存请求不能为空");
        ServiceAssert.notNull(saveRequest.getModelId(), "模型ID不能为空");
        ServiceAssert.notEmpty(saveRequest.getImgPath(), "检测图片路径不能为空");
        ServiceAssert.notEmpty(saveRequest.getDetectResult(), "检测结果不能为空");

        // 校验模型是否存在
        Model model = getById(saveRequest.getModelId());
        ServiceAssert.notNull(model, "模型不存在");

        try {
            // 保存检测记录
            modelCheckLogService.recordModelCheckLog(
                    model.getName(),
                    model.getPath(),
                    saveRequest.getImgPath(),
                    saveRequest.getDetectResult(),
                    saveRequest.getResultImagePath());
            log.info("检测记录保存成功 - 模型[{}], 图片[{}]", model.getName(), saveRequest.getImgPath());
        } catch (Exception e) {
            log.error("保存检测记录失败 - 模型[{}], 图片[{}]", model.getName(), saveRequest.getImgPath(), e);
            throw new RuntimeException("保存检测记录失败", e);
        }
    }

    /**
     * 解析模型文件
     *
     * @param modelPath 模型文件路径 (相对路径)
     * @return 模型解析结果
     */
    @Override
    public ModelParseResponse parseModel(String modelPath) {
        // 构建绝对路径
        String fullPath = storageProperties.getLocation() + modelPath;
        
        // 调用 Inspector 解析
        ModelInspector.InspectionResult result = ModelInspector.inspect(fullPath);
        
        // 构建响应
        return new ModelParseResponse()
                .setInputWidth(result.getWidth())
                .setInputHeight(result.getHeight())
                .setClassCount(result.getClassCount())
                .setRecommendedTranslatorType(result.getType())
                .setWarningMessages(result.getWarnings())
                .setInputShapeDesc(result.getInputShape())
                .setOutputShapeDesc(result.getOutputShape())
                .setLabels(result.getLabels());
    }
}
