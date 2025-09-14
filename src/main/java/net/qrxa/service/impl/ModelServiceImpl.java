package net.qrxa.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.qrxa.framework.common.enums.ErrorCode;
import net.qrxa.framework.common.onnx.entity.ModelResult;
import net.qrxa.framework.common.onnx.service.ClassificationService;
import net.qrxa.framework.common.onnx.service.DetectionService;
import net.qrxa.framework.common.openai.entity.Message;
import net.qrxa.framework.common.openai.service.OpenAiService;
import net.qrxa.framework.common.storage.properties.StorageProperties;
import net.qrxa.framework.common.utils.ServiceAssert;
import net.qrxa.framework.config.mybatis.service.impl.BaseServiceImpl;
import net.qrxa.mapper.ModelMapper;
import net.qrxa.model.entity.Model;
import net.qrxa.model.enums.DataType;
import net.qrxa.model.enums.ModelStatus;
import net.qrxa.model.request.ModelCreateRequest;
import net.qrxa.model.request.ModelQueryRequest;
import net.qrxa.model.request.ModelUpdateRequest;
import net.qrxa.model.request.SaveDetectLogRequest;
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
 * @date 2024/01/01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ModelServiceImpl extends BaseServiceImpl<ModelMapper, Model> implements ModelService {

    /**
     * 目标检测服务
     */
    private final DetectionService detectionService;

    /**
     * 分类检测服务
     */
    private final ClassificationService classificationService;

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
     * 模型检测
     *
     * @param modelId   模型ID
     * @param imagePath 图片路径
     * @return
     */
    @Override
    public ModelResult<?> detect(Long modelId, String imagePath) {
        // 校验模型是否存在
        Model model = getById(modelId);
        ServiceAssert.notNull(model, "模型不存在");
        ServiceAssert.state(Objects.equals(model.getStatus(), ModelStatus.ONLINE), "模型未上线");

        // 根据模型的返回值类型决定调用哪个服务
        ModelResult<?> result = null;
        if (Objects.equals(model.getOutputType(), DataType.STRING)) {
            // 执行分类检测
            result = classificationService.classify(model.getPath(), imagePath);
        } else if (Objects.equals(model.getOutputType(), DataType.IMAGE)) {
            // 执行目标检测
            result = detectionService.detect(model.getPath(), imagePath);
        }

        // 检测记录保存已改为前端手动触发，此处不再自动保存
        
        return result;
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
                    .eq(Objects.nonNull(queryRequest.getOutputType()), Model::getOutputType, queryRequest.getOutputType())
                    .eq(Objects.nonNull(queryRequest.getStatus()), Model::getStatus, queryRequest.getStatus())
                    .like(StrUtil.isNotBlank(queryRequest.getFeatures()), Model::getFeatures, queryRequest.getFeatures())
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
        model.setId(updateRequest.getId());
        model.setName(updateRequest.getName());
        model.setPath(updateRequest.getPath());
        model.setDescription(updateRequest.getDescription());
        model.setInputType(updateRequest.getInputType());
        model.setOutputType(updateRequest.getOutputType());
        model.setSystemPrompt(updateRequest.getSystemPrompt());
        model.setImagePrompt(updateRequest.getImagePrompt());
        model.setStatus(updateRequest.getStatus());
        model.setFeatures(updateRequest.getFeatures());
        model.setVersion(existModel.getVersion());

        ServiceAssert.state(updateById(model), ErrorCode.OPERATION_FAILURE.code(), "数据已被他人修改，请刷新后重试");
        log.info("模型[{}]更新成功", model.getName());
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

        ServiceAssert.state(removeById(id), ErrorCode.OPERATION_FAILURE.code(), "删除失败");
        log.info("模型[{}]删除成功", model.getName());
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
    @Transactional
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
                    saveRequest.getResultImagePath()
            );
            log.info("检测记录保存成功 - 模型[{}], 图片[{}]", model.getName(), saveRequest.getImgPath());
        } catch (Exception e) {
            log.error("保存检测记录失败 - 模型[{}], 图片[{}]", model.getName(), saveRequest.getImgPath(), e);
            throw new RuntimeException("保存检测记录失败", e);
        }
    }
}
