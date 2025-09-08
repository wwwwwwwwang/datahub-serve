//package net.qrxa.framework.common.onnx;
//
///**
// * @ClassName YoloV5DetectionService
// * @Desc YoloV5目标检测服务
// * @Author wangjian
// * @Date 2025/9/8 11:46
// * @Version 1.0
// **/
//import ai.onnxruntime.*;
//import lombok.Data;
//import lombok.extern.slf4j.Slf4j;
//import net.qrxa.framework.common.exception.base.ServiceException;
//import org.bytedeco.javacpp.Loader;
//import org.bytedeco.javacpp.indexer.FloatIndexer;
//import org.bytedeco.opencv.global.opencv_core;
//import org.bytedeco.opencv.global.opencv_imgcodecs;
//import org.bytedeco.opencv.global.opencv_imgproc;
//import org.bytedeco.opencv.opencv_core.Mat;
//import org.bytedeco.opencv.opencv_core.Point;
//import org.bytedeco.opencv.opencv_core.Scalar;
//import org.bytedeco.opencv.opencv_core.Size;
//import org.springframework.stereotype.Service;
//
//import javax.annotation.PostConstruct;
//import java.nio.FloatBuffer;
//import java.util.*;
//
//@Slf4j
//@Service
//public class CocciDiaPredictService {
//
//    /** YOLOv5模型默认输入尺寸 */
//    private static final int DEFAULT_INPUT_SIZE = 640;
//    /** 默认置信度阈值，低于此值的检测框将被过滤 */
//    private static final float DEFAULT_CONF_THRESHOLD = 0.25f;
//    /** 默认IoU阈值，用于非极大值抑制(NMS)去除重叠检测框 */
//    private static final float DEFAULT_IOU_THRESHOLD = 0.45f;
//
//    @PostConstruct
//    public void init() {
//        try {
//            Loader.load(opencv_core.class); // 加载 OpenCV
//            log.info("OpenCV 初始化成功");
//        } catch (Exception e) {
//            log.error("OpenCV 初始化失败", e);
//            throw new RuntimeException("OpenCV 初始化失败", e);
//        }
//    }
//
//    /**
//     * 执行目标检测
//     * @param modelPath 模型文件路径
//     * @param imagePath 输入图像路径
//     * @return
//     */
//    public String detect(String modelPath, String imagePath) {
//        // 解析imagePath获取文件名和后缀 将文件名加上result构成outputPath
//        String outputPath = imagePath.substring(0, imagePath.lastIndexOf(".")) + "_result" + imagePath.substring(imagePath.lastIndexOf("."));
//        // 调用detect方法
//        return detect(modelPath, imagePath, outputPath, DEFAULT_CONF_THRESHOLD, DEFAULT_IOU_THRESHOLD);
//    }
//
//    /**
//     * 执行目标检测
//     *
//     * @param modelPath 模型文件路径
//     * @param imagePath 输入图像路径
//     * @param outputPath 输出图像路径
//     * @return 检测结果列表
//     * @throws Exception 检测异常
//     */
//    public String detect(String modelPath, String imagePath, String outputPath) throws Exception {
//        return detect(modelPath, imagePath, outputPath, DEFAULT_CONF_THRESHOLD, DEFAULT_IOU_THRESHOLD);
//    }
//
//    /**
//     * 执行目标检测
//     *
//     * @param modelPath 模型文件路径
//     * @param imagePath 输入图像路径
//     * @param outputPath 输出图像路径
//     * @param confThreshold 置信度阈值
//     * @param iouThreshold IoU阈值
//     * @return 检测结果列表
//     */
//    public String detect(String modelPath, String imagePath, String outputPath,
//                                        float confThreshold, float iouThreshold) {
//        log.info("开始执行目标检测 - 模型: {}, 图像: {}, 检测结果：{}", modelPath, imagePath, outputPath);
//
//        try (OrtEnvironment env = OrtEnvironment.getEnvironment();
//             OrtSession session = env.createSession(modelPath, new OrtSession.SessionOptions())) {
//
//            // 读取图片
//            Mat img = opencv_imgcodecs.imread(imagePath);
//            if (Objects.isNull(img) || img.empty()) {
//                throw new ServiceException("读取图片失败: " + imagePath);
//            }
//            int imgWidth = img.cols();
//            int imgHeight = img.rows();
//            log.info("原图大小: {}x{}", imgWidth, imgHeight);
//
//            // 图像预处理
//            float[] chw = preprocessImage(img, DEFAULT_INPUT_SIZE);
//
//            // 构造输入 tensor
//            OnnxTensor inputTensor = OnnxTensor.createTensor(env,
//                    FloatBuffer.wrap(chw),
//                    new long[]{1, 3, DEFAULT_INPUT_SIZE, DEFAULT_INPUT_SIZE});
//
//            // 推理
//            OrtSession.Result result = session.run(Collections.singletonMap("images", inputTensor));
//            log.info("模型输出数量: {}", result.size());
//
//            float[][][] output = (float[][][]) result.get(0).getValue(); // shape [1, N, 6]
//            log.info("输出维度: [1,{},{}]", output[0].length, output[0][0].length);
//
//            // 后处理 + NMS
//            List<float[]> detections = postprocess(output[0], imgWidth, imgHeight,
//                    DEFAULT_INPUT_SIZE, confThreshold, iouThreshold);
//            log.info("最终检测框数量: {}", detections.size());
//
//            // 绘制检测框并构建结果
//            for (float[] det : detections) {
//                int x1 = Math.max(0, (int) det[0]);
//                int y1 = Math.max(0, (int) det[1]);
//                int x2 = Math.min(imgWidth - 1, (int) det[2]);
//                int y2 = Math.min(imgHeight - 1, (int) det[3]);
//                float conf = det[4];
//                int cls = (int) det[5];
//
//                log.debug("绘制检测框: cls={}, conf={:.3f}, 坐标=[{},{},{},{}]", cls, conf, x1, y1, x2, y2);
//
//                // 绘制矩形框
//                opencv_imgproc.rectangle(img, new Point(x1, y1), new Point(x2, y2),
//                        new Scalar(0, 0, 255, 0), 2, 0, 0);
//
//                // 添加标签
//                opencv_imgproc.putText(img,
//                        String.format("cls:%d conf:%.2f", cls, conf),
//                        new Point(x1, Math.max(10, y1 - 5)),
//                        opencv_imgproc.FONT_HERSHEY_SIMPLEX,
//                        0.5,
//                        new Scalar(0, 255, 0, 0),
//                        1, 0, false);
//            }
//
//            // 保存结果
//            if (outputPath != null && !outputPath.trim().isEmpty()) {
//                opencv_imgcodecs.imwrite(outputPath, img);
//                log.info("检测完成，结果已保存到：{}", outputPath);
//            }
//            return outputPath;
//        } catch (OrtException e) {
//            throw new ServiceException("检测失败",e);
//        }
//    }
//
//    /**
//     * 图像预处理
//     */
//    private float[] preprocessImage(Mat img, int inputSize) {
//        // 调整图像尺寸
//        Mat resized = new Mat();
//        opencv_imgproc.resize(img, resized, new Size(inputSize, inputSize));
//
//        // BGR -> RGB，归一化
//        Mat floatMat = new Mat();
//        resized.convertTo(floatMat, opencv_core.CV_32F, 1.0 / 255.0, 0.0);
//        opencv_imgproc.cvtColor(floatMat, floatMat, opencv_imgproc.COLOR_BGR2RGB);
//
//        // HWC -> 数组
//        float[] hwc = new float[3 * inputSize * inputSize];
//        FloatIndexer indexer = floatMat.createIndexer();
//        try {
//            for (int y = 0; y < inputSize; y++) {
//                for (int x = 0; x < inputSize; x++) {
//                    float r = indexer.get(y, x, 0);
//                    float g = indexer.get(y, x, 1);
//                    float b = indexer.get(y, x, 2);
//                    int base = (y * inputSize + x) * 3;
//                    hwc[base + 0] = r;
//                    hwc[base + 1] = g;
//                    hwc[base + 2] = b;
//                }
//            }
//        } finally {
//            indexer.release();
//        }
//
//        // HWC -> CHW
//        return hwc2chw(hwc, inputSize, inputSize);
//    }
//
//    /**
//     * HWC -> CHW 格式转换
//     */
//    private float[] hwc2chw(float[] hwc, int h, int w) {
//        float[] chw = new float[hwc.length];
//        int cStride = h * w;
//        for (int i = 0; i < h; i++) {
//            for (int j = 0; j < w; j++) {
//                for (int c = 0; c < 3; c++) {
//                    chw[c * cStride + i * w + j] = hwc[i * w * 3 + j * 3 + c];
//                }
//            }
//        }
//        return chw;
//    }
//
//    /**
//     * 后处理 + NMS
//     */
//    private List<float[]> postprocess(float[][] preds, int imgW, int imgH, int inputSize,
//                                      float confThreshold, float iouThreshold) {
//        List<float[]> boxes = new ArrayList<>();
//
//        // 计算缩放比例
//        float scaleX = (float) imgW / inputSize;
//        float scaleY = (float) imgH / inputSize;
//
//        for (float[] pred : preds) {
//            float objConf = pred[4];
//            int cls = argmax(Arrays.copyOfRange(pred, 5, pred.length));
//            float clsConf = pred[5 + cls];
//            float conf = objConf * clsConf;
//            if (conf < confThreshold) continue;
//
//            // YOLOv5输出的坐标是相对于输入尺寸(640x640)的像素坐标
//            // 需要转换回原图尺寸
//            float cx = pred[0] * scaleX;
//            float cy = pred[1] * scaleY;
//            float w  = pred[2] * scaleX;
//            float h  = pred[3] * scaleY;
//
//            float x1 = cx - w / 2;
//            float y1 = cy - h / 2;
//            float x2 = cx + w / 2;
//            float y2 = cy + h / 2;
//
//            // 确保坐标在图像范围内
//            x1 = Math.max(0, Math.min(imgW - 1, x1));
//            y1 = Math.max(0, Math.min(imgH - 1, y1));
//            x2 = Math.max(0, Math.min(imgW - 1, x2));
//            y2 = Math.max(0, Math.min(imgH - 1, y2));
//
//            boxes.add(new float[]{x1, y1, x2, y2, conf, cls});
//        }
//
//        log.debug("过滤前检测框数量: {}", boxes.size());
//
//        // NMS
//        boxes.sort((a, b) -> Float.compare(b[4], a[4]));
//        List<float[]> keep = new ArrayList<>();
//        boolean[] removed = new boolean[boxes.size()];
//
//        for (int i = 0; i < boxes.size(); i++) {
//            if (removed[i]) continue;
//            float[] a = boxes.get(i);
//            keep.add(a);
//            for (int j = i + 1; j < boxes.size(); j++) {
//                if (removed[j]) continue;
//                float[] b = boxes.get(j);
//                if (iou(a, b) > iouThreshold) {
//                    removed[j] = true;
//                }
//            }
//        }
//
//        log.debug("NMS 后检测框数量: {}", keep.size());
//        for (float[] det : keep) {
//            log.debug("检测框: cls={}, conf={:.3f}, 坐标=[{:.1f},{:.1f},{:.1f},{:.1f}]",
//                    (int) det[5], det[4], det[0], det[1], det[2], det[3]);
//        }
//
//        return keep;
//    }
//
//    /**
//     * 计算IoU
//     */
//    private float iou(float[] a, float[] b) {
//        float x1 = Math.max(a[0], b[0]);
//        float y1 = Math.max(a[1], b[1]);
//        float x2 = Math.min(a[2], b[2]);
//        float y2 = Math.min(a[3], b[3]);
//
//        float w = Math.max(0, x2 - x1);
//        float h = Math.max(0, y2 - y1);
//        float inter = w * h;
//
//        float areaA = (a[2] - a[0]) * (a[3] - a[1]);
//        float areaB = (b[2] - b[0]) * (b[3] - b[1]);
//
//        return inter / (areaA + areaB - inter);
//    }
//
//    /**
//     * 获取数组最大值索引
//     */
//    private int argmax(float[] arr) {
//        int idx = 0;
//        float max = arr[0];
//        for (int i = 1; i < arr.length; i++) {
//            if (arr[i] > max) {
//                max = arr[i];
//                idx = i;
//            }
//        }
//        return idx;
//    }
//
//    /**
//     * 检测结果
//     */
//    @Data
//    public static class DetectionItemResult {
//        /**
//         * 检测图片路径
//         */
//        private String imgPath;
//        /**
//         * 检测图片结果路径
//         */
//        private String resultPath;
//        /**
//         * 检测结果项
//         */
//    }
//
//
//    // 测试用的main方法，实际使用时应该通过依赖注入获取service实例
//    public static void main(String[] args)  {
//        CocciDiaPredictService service = new CocciDiaPredictService();
//        service.init();
//
//        String modelPath = "E:/Desktop/model/best/best.onnx";
//        String imagePath = "E:/Desktop/model/best/test.jpg";
//        String outputPath = "E:/Desktop/model/best/result.jpg";
//
//        String result = service.detect(modelPath, imagePath);
//
//        log.info("检测完成，检测结果：{} ", result);
//    }
//}