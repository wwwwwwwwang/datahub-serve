# 文件存储模块 API 文档

> 提供文件上传下载功能，支持普通上传和大文件分片上传（断点续传）

**基础路径**: `/storage`

---

## 统一响应格式

所有接口统一返回以下 JSON 结构：

```typescript
interface Result<T> {
  code: number;      // 状态码，200 表示成功
  message: string;   // 返回消息
  data: T;           // 业务数据
  traceId: string;   // 请求链路ID
}
```

---

## 一、基本文件操作

### 1.1 上传文件

适用于小文件直接上传。

| 属性 | 值 |
|------|-----|
| **URL** | `POST /storage/upload/{code}` |
| **Content-Type** | `multipart/form-data` |

**路径参数**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `code` | string | ✅ | 业务代码，如 `model`、`avatar`、`dataset` |

**请求体**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `file` | File | ✅ | 上传的文件 |

**响应示例**

```json
{
  "code": 200,
  "message": "上传成功",
  "data": "/storage/model/2024/06/25/abc123.zip",
  "traceId": "a1b2c3d4e5f6"
}
```

---

### 1.2 下载文件

| 属性 | 值 |
|------|-----|
| **URL** | `GET /storage/download` |
| **响应类型** | 文件流 (Binary) |

**查询参数**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `path` | string | ✅ | 文件路径（上传接口返回的路径） |

**请求示例**

```
GET /storage/download?path=/storage/model/2024/06/25/abc123.zip
```

---

## 二、分片上传（支持断点续传）

适用于大文件上传，支持断点续传。

### 上传流程

```mermaid
sequenceDiagram
    participant C as 前端
    participant S as 服务端
    
    C->>C: 1. 计算文件 MD5
    C->>S: 2. 初始化上传任务
    S-->>C: 返回 uploadId + 已上传分片
    
    loop 上传每个分片
        C->>C: 3. 切割分片
        C->>S: 4. 上传分片
        S-->>C: 上传成功
    end
    
    C->>S: 5. 合并分片
    S-->>C: 返回最终文件路径
```

---

### 2.1 初始化分片上传

初始化上传任务。如果存在相同 MD5 的未完成任务，则返回已有任务（断点续传）。

| 属性 | 值 |
|------|-----|
| **URL** | `POST /storage/chunk/init` |
| **Content-Type** | `application/json` |
| **限流** | 10 次/分钟 |

**请求体**

```typescript
interface ChunkUploadInitRequest {
  fileMd5: string;   // 文件 MD5 值（32位十六进制）
  fileName: string;  // 原始文件名
  fileSize: number;  // 文件总大小（字节）
  code: string;      // 业务代码
}
```

**请求示例**

```json
{
  "fileMd5": "d41d8cd98f00b204e9800998ecf8427e",
  "fileName": "example.zip",
  "fileSize": 104857600,
  "code": "model"
}
```

**响应体**

```typescript
interface ChunkUploadInitResponse {
  uploadId: string;           // 上传任务ID
  chunkSize: number;          // 分片大小（字节），默认 5MB
  totalChunks: number;        // 总分片数
  uploadedChunks: number[];   // 已上传的分片索引（用于断点续传）
  resumed: boolean;           // 是否为续传任务
}
```

**响应示例**

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "uploadId": "a1b2c3d4e5f6",
    "chunkSize": 5242880,
    "totalChunks": 20,
    "uploadedChunks": [0, 1, 2],
    "resumed": true
  }
}
```

---

### 2.2 上传分片

上传单个分片文件。

| 属性 | 值 |
|------|-----|
| **URL** | `POST /storage/chunk/upload` |
| **Content-Type** | `multipart/form-data` |
| **限流** | 200 次/分钟 |

**请求体**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `uploadId` | string | ✅ | 上传任务ID |
| `chunkIndex` | number | ✅ | 分片索引（从 0 开始） |
| `chunk` | File | ✅ | 分片文件 |

**响应示例**

```json
{
  "code": 200,
  "message": "操作成功",
  "data": null
}
```

---

### 2.3 合并分片

合并所有已上传的分片，生成最终文件。

| 属性 | 值 |
|------|-----|
| **URL** | `POST /storage/chunk/merge/{uploadId}` |
| **限流** | 10 次/分钟 |

**路径参数**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `uploadId` | string | ✅ | 上传任务ID |

**响应示例**

```json
{
  "code": 200,
  "message": "合并成功",
  "data": "/storage/model/2024/06/25/abc123.zip"
}
```

---

### 2.4 获取上传进度

获取上传任务的进度信息。

| 属性 | 值 |
|------|-----|
| **URL** | `GET /storage/chunk/progress/{uploadId}` |

**路径参数**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `uploadId` | string | ✅ | 上传任务ID |

**响应体**

```typescript
interface UploadTask {
  uploadId: string;           // 上传任务ID
  fileMd5: string;            // 文件 MD5
  fileName: string;           // 原始文件名
  fileSize: number;           // 文件总大小（字节）
  chunkSize: number;          // 分片大小（字节）
  totalChunks: number;        // 总分片数
  uploadedChunks: number[];   // 已上传的分片索引
  code: string;               // 业务代码
  userId: number;             // 上传用户ID
  createTime: string;         // 创建时间 (ISO 8601)
}
```

**响应示例**

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {
    "uploadId": "a1b2c3d4e5f6",
    "fileMd5": "d41d8cd98f00b204e9800998ecf8427e",
    "fileName": "example.zip",
    "fileSize": 104857600,
    "chunkSize": 5242880,
    "totalChunks": 20,
    "uploadedChunks": [0, 1, 2, 3, 4],
    "code": "model",
    "userId": 1001,
    "createTime": "2024-06-25T10:30:00Z"
  }
}
```

---

### 2.5 取消上传

取消上传任务，清理临时文件。

| 属性 | 值 |
|------|-----|
| **URL** | `DELETE /storage/chunk/cancel/{uploadId}` |

**路径参数**

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `uploadId` | string | ✅ | 上传任务ID |

**响应示例**

```json
{
  "code": 200,
  "message": "操作成功",
  "data": null
}
```

---

## 三、前端实现参考

### 3.1 计算文件 MD5

```javascript
import SparkMD5 from 'spark-md5';

async function calculateMD5(file) {
  return new Promise((resolve, reject) => {
    const spark = new SparkMD5.ArrayBuffer();
    const reader = new FileReader();
    const chunkSize = 2097152; // 2MB per chunk
    let currentChunk = 0;
    const chunks = Math.ceil(file.size / chunkSize);

    reader.onload = (e) => {
      spark.append(e.target.result);
      currentChunk++;
      if (currentChunk < chunks) {
        loadNext();
      } else {
        resolve(spark.end());
      }
    };

    reader.onerror = reject;

    function loadNext() {
      const start = currentChunk * chunkSize;
      const end = Math.min(start + chunkSize, file.size);
      reader.readAsArrayBuffer(file.slice(start, end));
    }

    loadNext();
  });
}
```

### 3.2 分片上传完整示例

```javascript
async function uploadLargeFile(file, code) {
  // 1. 计算 MD5
  const fileMd5 = await calculateMD5(file);
  
  // 2. 初始化上传
  const initRes = await fetch('/storage/chunk/init', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      fileMd5,
      fileName: file.name,
      fileSize: file.size,
      code
    })
  }).then(r => r.json());
  
  const { uploadId, chunkSize, totalChunks, uploadedChunks } = initRes.data;
  
  // 3. 上传分片（跳过已上传的）
  for (let i = 0; i < totalChunks; i++) {
    if (uploadedChunks.includes(i)) continue; // 断点续传：跳过已上传
    
    const start = i * chunkSize;
    const end = Math.min(start + chunkSize, file.size);
    const chunk = file.slice(start, end);
    
    const formData = new FormData();
    formData.append('uploadId', uploadId);
    formData.append('chunkIndex', i);
    formData.append('chunk', chunk);
    
    await fetch('/storage/chunk/upload', {
      method: 'POST',
      body: formData
    });
    
    console.log(`上传进度: ${((i + 1) / totalChunks * 100).toFixed(1)}%`);
  }
  
  // 4. 合并分片
  const mergeRes = await fetch(`/storage/chunk/merge/${uploadId}`, {
    method: 'POST'
  }).then(r => r.json());
  
  return mergeRes.data; // 返回文件路径
}

// 使用示例
const filePath = await uploadLargeFile(file, 'model');
```

---

## 四、错误码参考

| 错误码 | 说明 |
|--------|------|
| 200 | 操作成功 |
| 400 | 请求参数错误 |
| 401 | 未授权 |
| 403 | 无权访问（任务归属其他用户） |
| 404 | 上传任务不存在 |
| 429 | 请求频率超限 |
| 500 | 服务器内部错误 |

---

## 五、服务端配置说明

以下是服务端 `storage` 模块的完整配置，前端开发时可参考这些配置封装上传组件。

### 5.1 完整配置 (YAML)

```yaml
qrxa:
  # 文件上传配置
  storage:
    location: /mnt/datahub/storage           # 文件存储根目录
    url: http://datahub.foolcoder.com        # 文件访问 URL 前缀
    fileMaxSize: 20                          # 普通上传单文件最大大小(MB)，建议10-20MB，超过建议分片上传
    
    # 分片上传配置（前端建议：文件 ≥ 10MB 时使用分片上传，< 10MB 使用普通上传）
    chunk:
      enabled: true                          # 是否启用分片上传功能
      chunk-size: 5                          # 分片大小(MB)，建议5-10MB
      temp-dir: chunks                       # 临时分片存储目录
      expire-hours: 24                       # 上传任务过期时间(小时)
      max-file-size: 500                     # 分片上传单文件最大大小(MB)
      cleanup-cron: "0 0 2 * * ?"            # 定时清理任务（每天凌晨2:00）
    
    # 业务代码定义
    code:
      avatar: avatar                         # 用户头像
      app: app                               # APP文件
      model: model                           # 检测模型文件
      detect: detect                         # 检测图片
      userFeedback: userFeedback             # 用户反馈图片
      dateItem: dateItem                     # 数据项图片
    
    # 目录配置（每个业务代码的详细配置）
    directorys:
      # 用户头像配置
      - code: avatar
        directory: user/${date,'yyyyMM'}     # 存储目录规则
        cover: false                         # 是否覆盖同名文件
        fileSuffix: bmp,jpg,png,tif,gif,pcx,tga,exif,fpx,svg,psd,cdr,pcd,dxf,ufo,eps,ai,raw,WMF,webp,jpeg
      
      # APP文件配置
      - code: app
        directory: user/${date,'yyyyMM'}
        cover: false
        fileSuffix: bmp,jpg,png,tif,gif,pcx,tga,exif,fpx,svg,psd,cdr,pcd,dxf,ufo,eps,ai,raw,WMF,webp,jpeg,apk
      
      # AI模型文件配置（注意：最大200MB）
      - code: model
        fileMaxSize: 200                     # 覆盖全局配置，模型文件最大200MB
        directory: user/${date,'yyyyMM'}
        cover: false
        fileSuffix: bin,safetensors,pt,pth,onnx,tflite,h5,pb
      
      # 检测图片配置
      - code: detect
        directory: user/${date,'yyyyMM'}
        cover: false
        fileSuffix: bmp,jpg,png,tif,gif,pcx,tga,exif,fpx,svg,psd,cdr,pcd,dxf,ufo,eps,ai,raw,WMF,webp,jpeg
      
      # 用户反馈图片配置
      - code: userFeedback
        directory: user/${date,'yyyyMM'}
        cover: false
        fileSuffix: bmp,jpg,png,tif,gif,pcx,tga,exif,fpx,svg,psd,cdr,pcd,dxf,ufo,eps,ai,raw,WMF,webp,jpeg
      
      # 数据项图片配置
      - code: dateItem
        directory: user/${date,'yyyyMM'}
        cover: false
        fileSuffix: bmp,jpg,png,tif,gif,pcx,tga,exif,fpx,svg,psd,cdr,pcd,dxf,ufo,eps,ai,raw,WMF,webp,jpeg
```

### 5.2 前端组件封装参考配置

```typescript
// storage.config.ts

/**
 * 文件存储配置常量
 */
export const STORAGE_CONFIG = {
  /** 文件访问 URL 前缀 */
  baseUrl: 'http://datahub.foolcoder.com',
  
  /** 普通上传最大文件大小 (字节) */
  maxFileSize: 20 * 1024 * 1024, // 20MB
  
  /** 分片上传配置 */
  chunk: {
    enabled: true,
    /** 分片大小 (字节) - 注意：以服务端返回为准 */
    chunkSize: 5 * 1024 * 1024, // 5MB
    /** 分片上传支持的最大文件大小 (字节) */
    maxFileSize: 500 * 1024 * 1024, // 500MB
    /** 上传任务过期时间 (小时) */
    expireHours: 24,
    /** 建议使用分片上传的阈值 */
    threshold: 10 * 1024 * 1024, // 10MB
  },
} as const;

/**
 * 业务代码类型
 */
export type StorageCode = 'avatar' | 'app' | 'model' | 'detect' | 'userFeedback' | 'dateItem';

/**
 * 各业务代码的配置
 */
export const CODE_CONFIG: Record<StorageCode, {
  label: string;
  maxSize: number;
  accept: string;
  extensions: string[];
}> = {
  avatar: {
    label: '用户头像',
    maxSize: 20 * 1024 * 1024,
    accept: 'image/*',
    extensions: ['bmp', 'jpg', 'png', 'tif', 'gif', 'svg', 'webp', 'jpeg'],
  },
  app: {
    label: 'APP文件',
    maxSize: 20 * 1024 * 1024,
    accept: 'image/*,.apk',
    extensions: ['bmp', 'jpg', 'png', 'gif', 'svg', 'webp', 'jpeg', 'apk'],
  },
  model: {
    label: 'AI模型文件',
    maxSize: 200 * 1024 * 1024, // 200MB
    accept: '.bin,.safetensors,.pt,.pth,.onnx,.tflite,.h5,.pb',
    extensions: ['bin', 'safetensors', 'pt', 'pth', 'onnx', 'tflite', 'h5', 'pb'],
  },
  detect: {
    label: '检测图片',
    maxSize: 20 * 1024 * 1024,
    accept: 'image/*',
    extensions: ['bmp', 'jpg', 'png', 'tif', 'gif', 'svg', 'webp', 'jpeg'],
  },
  userFeedback: {
    label: '用户反馈图片',
    maxSize: 20 * 1024 * 1024,
    accept: 'image/*',
    extensions: ['bmp', 'jpg', 'png', 'tif', 'gif', 'svg', 'webp', 'jpeg'],
  },
  dateItem: {
    label: '数据项图片',
    maxSize: 20 * 1024 * 1024,
    accept: 'image/*',
    extensions: ['bmp', 'jpg', 'png', 'tif', 'gif', 'svg', 'webp', 'jpeg'],
  },
};

/**
 * 判断是否应使用分片上传
 */
export function shouldUseChunkUpload(fileSize: number): boolean {
  return STORAGE_CONFIG.chunk.enabled && fileSize >= STORAGE_CONFIG.chunk.threshold;
}

/**
 * 校验文件
 */
export function validateFile(file: File, code: StorageCode): { valid: boolean; error?: string } {
  const config = CODE_CONFIG[code];
  
  // 检查文件大小
  const maxSize = shouldUseChunkUpload(file.size) 
    ? STORAGE_CONFIG.chunk.maxFileSize 
    : config.maxSize;
    
  if (file.size > maxSize) {
    return { 
      valid: false, 
      error: `文件大小超过限制 (最大 ${maxSize / 1024 / 1024}MB)` 
    };
  }
  
  // 检查文件扩展名
  const ext = file.name.split('.').pop()?.toLowerCase();
  if (!ext || !config.extensions.includes(ext)) {
    return { 
      valid: false, 
      error: `不支持的文件格式，允许: ${config.extensions.join(', ')}` 
    };
  }
  
  return { valid: true };
}
```

### 5.3 配置速查表

| code | 用途 | 最大大小 | 允许格式 |
|------|------|---------|---------|
| `avatar` | 用户头像 | 20 MB | 图片格式 |
| `app` | APP 文件 | 20 MB | 图片 + apk |
| `model` | AI 模型 | **200 MB** | bin, safetensors, pt, pth, onnx, tflite, h5, pb |
| `detect` | 检测图片 | 20 MB | 图片格式 |
| `userFeedback` | 用户反馈 | 20 MB | 图片格式 |
| `dateItem` | 数据项 | 20 MB | 图片格式 |

> [!IMPORTANT]
> - 普通上传：文件 < 10MB
> - 分片上传：文件 ≥ 10MB（最大支持 500MB）
> - `model` 业务代码的 `fileMaxSize` 覆盖了全局配置，允许上传 200MB 的模型文件

---

## 六、注意事项

1. **任务过期**: 上传任务默认 24 小时后自动过期，临时文件将被清理
2. **分片大小**: 默认 5MB，由服务端控制，前端需按返回的 `chunkSize` 切割文件
3. **并发控制**: 建议分片上传并发数不超过 3-5 个
4. **用户隔离**: 上传任务绑定用户，其他用户无法操作
5. **MD5 计算**: 必须使用整个文件计算 MD5，用于断点续传识别
