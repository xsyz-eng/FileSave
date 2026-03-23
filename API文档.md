# FileSave 项目 API 文档

## 项目概述

FileSave 是一个基于 Spring Boot 3.5.7 的文件存储服务项目，类似于阿里云 OSS 云存储服务的简化版。项目提供文件的上传、下载、存储管理等功能，支持分片上传、访问控制等特性。

## 技术栈

- **后端框架**：Spring Boot 3.5.7
- **数据持久化**：MyBatis Plus
- **数据库**：MySQL
- **缓存**：Redis
- **安全**：Spring Security

## API 基础信息

- **基础路径**：`http://localhost:9000/api`
- **认证方式**：
  - Bearer Token：在请求头中添加 `Authorization: Bearer {token}`
  - HMAC-SHA256 签名：使用访问密钥和密钥进行签名验证

## 目录结构

- [认证相关 API](#认证相关-api)
- [桶管理 API](#桶管理-api)
- [文件上传 API](#文件上传-api)
- [文件下载 API](#文件下载-api)
- [访问控制 API](#访问控制-api)
- [跨域配置 API](#跨域配置-api)
- [后台管理 API](#后台管理-api)

## 认证相关 API

### 登录控制器 (LoginController)

| API 路径 | 方法 | 功能描述 | 请求体 (JSON) | 成功响应 |
|---------|------|----------|--------------|----------|
| `/api/auth/register` | POST | 用户注册 | `{"username": "用户名", "password": "密码"}` | `{"code": 0, "msg": "success", "data": {"id": 1, "username": "用户名", "accessKey": "访问密钥", "secretKey": "密钥", "createdAt": "创建时间"}}` |
| `/api/auth/login` | POST | 用户登录 | `{"username": "用户名", "password": "密码"}` | `{"code": 0, "msg": "success", "token": "认证令牌"}` |

## 桶管理 API

### 桶控制器 (BucketsController)

| API 路径 | 方法 | 功能描述 | 请求体 (JSON) | 成功响应 |
|---------|------|----------|--------------|----------|
| `/api/user/buckets/list` | GET | 获取用户的桶列表 | N/A | `{"code": 0, "msg": "success", "list": [{"id": 1, "name": "桶名称", "ownerId": 1, "createdAt": "创建时间"}]}` |
| `/api/user/buckets/info` | GET | 获取桶信息 | N/A | `{"code": 0, "msg": "success", "data": {"id": 1, "name": "桶名称", "ownerId": 1, "createdAt": "创建时间"}}` |
| `/api/user/buckets/save` | POST | 创建桶 | `{"name": "桶名称", "policy": "桶策略"}` | `{"code": 0, "msg": "success"}` |
| `/api/user/buckets/update` | POST | 更新桶信息 | `{"id": 1, "name": "新桶名称", "policy": "新桶策略"}` | `{"code": 0, "msg": "success"}` |
| `/api/user/buckets/deleteBatch` | POST | 批量删除桶 | `[1, 2, 3]` (桶ID数组) | `{"code": 0, "msg": "success"}` |
| `/api/user/buckets/deleteBatch` | GET | 删除桶 | N/A | `{"code": 0, "msg": "success"}` |

## 文件上传 API

### 上传控制器 (UploadController)

| API 路径 | 方法 | 功能描述 | 请求体 | 成功响应 |
|---------|------|----------|--------|----------|
| `/api/upload/{bucketsId}` | POST | 简单文件上传 | `multipart/form-data` 形式，包含 `uploadFile` 文件字段 | `{"code": 0, "msg": "success", "data": "文件下载URL"}` |
| `/api/upload/` | POST | 创建分片上传ID | `{"bucket_name": "桶名称", "object_key": "文件路径/文件名", "total_parts": 10, "content_type": "文件类型", "metadata": "元数据"}` | `{"code": 0, "msg": "success", "uploadId": "上传ID"}` |
| `/api/upload/{upload_id}/parts/{part_number}` | POST | 上传分片 | `multipart/form-data` 形式，包含 `uploadFile` 文件字段 | `{"code": 0, "msg": "success", "etag": "分片ETag"}` |
| `/api/upload/{upload_id}/complete` | POST | 完成分片上传，合并分片 | N/A | `{"code": 0, "msg": "success", "location": "文件存储位置", "etag": "文件ETag"}` |
| `/api/upload/{upload_id}/parts` | GET | 列出分片 | N/A | `{"code": 0, "msg": "success", "parts": [{"partNumber": 1, "etag": "分片ETag", "size": 1048576}]}` |
| `/api/upload/{upload_id}` | DELETE | 删除分片上传 | N/A | `{"code": 0, "msg": "upload aborted"}` |

## 文件下载 API

### 下载控制器 (DownloadController)

| API 路径 | 方法 | 功能描述 | 请求参数 | 成功响应 |
|---------|------|----------|----------|----------|
| `/api/download` | GET | 下载文件 | `filePath`: 文件路径<br>`bucketsId`: 桶ID | 文件流 |

## 访问控制 API

### ACL 控制器 (AclController)

| API 路径 | 方法 | 功能描述 | 请求体 (JSON) | 成功响应 |
|---------|------|----------|--------------|----------|
| `/api/acl/rules/create` | POST | 创建ACL规则 | `{"resourceType": "object", "resourceId": 1, "granteeType": "user", "granteeId": 2, "permission": "READ"}` | `{"code": 0, "msg": "保存成功", "data": {"id": 1, "resourceType": "object", "resourceId": 1, "granteeType": "user", "granteeId": 2, "permission": "READ"}}` |
| `/api/acl/rules/{id}/update` | POST | 更新ACL规则 | `{"resourceType": "object", "resourceId": 1, "granteeType": "user", "granteeId": 2, "permission": "FULL_CONTROL"}` | `{"code": 0, "msg": "更新成功", "data": {"id": 1, "resourceType": "object", "resourceId": 1, "granteeType": "user", "granteeId": 2, "permission": "FULL_CONTROL"}}` |
| `/api/acl/rules/{id}/delete` | POST | 删除ACL规则 | N/A | `{"code": 0, "msg": "success"}` |
| `/api/acl/rules/delete/batch` | POST | 批量删除ACL规则 | `["1", "2", "3"]` (规则ID数组) | `{"code": 0, "msg": "success"}` |
| `/api/acl/rules/list` | GET | 获取ACL规则列表 | `resourceType`: 资源类型<br>`resourceId`: 资源ID<br>`granteeType`: 授权类型<br>`granteeId`: 授权ID | `{"code": 0, "msg": "success", "data": [{"id": 1, "resourceType": "object", "resourceId": 1, "granteeType": "user", "granteeId": 2, "permission": "READ"}]}` |
| `/api/acl/rules/{id}` | GET | 获取单个ACL规则详情 | N/A | `{"code": 0, "msg": "success", "data": {"id": 1, "resourceType": "object", "resourceId": 1, "granteeType": "user", "granteeId": 2, "permission": "READ"}}` |

## 跨域配置 API

### 跨域配置控制器 (CorsConfigsController)

| API 路径 | 方法 | 功能描述 | 请求体 (JSON) | 成功响应 |
|---------|------|----------|--------------|----------|
| `/api/corsconfigs/list` | POST | 获取桶的跨域配置 | N/A | `{"code": 0, "msg": "success", "data": [{"id": 1, "bucketId": 1, "allowedOrigins": "*", "allowedMethods": "GET,POST,PUT,DELETE", "allowedHeaders": "*", "maxAgeSeconds": 3600}]}` |
| `/api/corsconfigs/modify` | POST | 修改跨域配置 | `{"id": 1, "bucketId": 1, "allowedOrigins": "*", "allowedMethods": "GET,POST,PUT,DELETE", "allowedHeaders": "*", "maxAgeSeconds": 3600}` | `{"code": 0, "msg": "success"}` |
| `/api/corsconfigs/add` | POST | 添加跨域配置 | `{"bucketId": 1, "allowedOrigins": "*", "allowedMethods": "GET,POST,PUT,DELETE", "allowedHeaders": "*", "maxAgeSeconds": 3600}` | `{"code": 0, "msg": "success"}` |
| `/api/corsconfigs/delete/{corsConfigs_id}` | POST | 删除跨域配置 | N/A | `{"code": 0, "msg": "success"}` |
| `/api/corsconfigs/deleteAll` | POST | 删除桶的所有跨域配置 | N/A | `{"code": 0, "msg": "success"}` |

## 后台管理 API

### ACL规则控制器 (AclRulesController)

| API 路径 | 方法 | 功能描述 | 请求体 (JSON) | 成功响应 |
|---------|------|----------|--------------|----------|
| `/api/aclrules/list` | GET | 获取ACL规则列表 | `page`: 页码<br>`limit`: 每页数量 | `{"code": 0, "msg": "success", "page": {"total": 10, "size": 10, "current": 1, "records": [{"id": 1, "resourceType": "object", "resourceId": 1, "granteeType": "user", "granteeId": 2, "permission": "READ"}]}}` |
| `/api/aclrules/info/{id}` | GET | 获取ACL规则详情 | N/A | `{"code": 0, "msg": "success", "aclRules": {"id": 1, "resourceType": "object", "resourceId": 1, "granteeType": "user", "granteeId": 2, "permission": "READ"}}` |
| `/api/aclrules/save` | POST | 保存ACL规则 | `{"resourceType": "object", "resourceId": 1, "granteeType": "user", "granteeId": 2, "permission": "READ"}` | `{"code": 0, "msg": "success"}` |
| `/api/aclrules/update` | POST | 更新ACL规则 | `{"id": 1, "resourceType": "object", "resourceId": 1, "granteeType": "user", "granteeId": 2, "permission": "FULL_CONTROL"}` | `{"code": 0, "msg": "success"}` |
| `/api/aclrules/delete` | POST | 删除ACL规则 | `[1, 2, 3]` (规则ID数组) | `{"code": 0, "msg": "success"}` |

### 审计日志控制器 (AuditLogController)

| API 路径 | 方法 | 功能描述 | 请求体 (JSON) | 成功响应 |
|---------|------|----------|--------------|----------|
| `/api/auditlog/list` | GET | 获取审计日志列表 | `page`: 页码<br>`limit`: 每页数量 | `{"code": 0, "msg": "success", "page": {"total": 10, "size": 10, "current": 1, "records": [{"id": 1, "userId": 1, "action": "UPLOAD", "resourceType": "object", "resourceId": 1, "createdAt": "操作时间"}]}}` |
| `/api/auditlog/info/{id}` | GET | 获取审计日志详情 | N/A | `{"code": 0, "msg": "success", "auditLog": {"id": 1, "userId": 1, "action": "UPLOAD", "resourceType": "object", "resourceId": 1, "createdAt": "操作时间"}}` |
| `/api/auditlog/save` | POST | 保存审计日志 | `{"userId": 1, "action": "UPLOAD", "resourceType": "object", "resourceId": 1}` | `{"code": 0, "msg": "success"}` |
| `/api/auditlog/update` | POST | 更新审计日志 | `{"id": 1, "userId": 1, "action": "UPLOAD", "resourceType": "object", "resourceId": 1}` | `{"code": 0, "msg": "success"}` |
| `/api/auditlog/delete` | POST | 删除审计日志 | `[1, 2, 3]` (日志ID数组) | `{"code": 0, "msg": "success"}` |

### 分片上传控制器 (MultipartUploadsController)

| API 路径 | 方法 | 功能描述 | 请求体 (JSON) | 成功响应 |
|---------|------|----------|--------------|----------|
| `/api/multipartuploads/list` | GET | 获取分片上传任务列表 | `page`: 页码<br>`limit`: 每页数量 | `{"code": 0, "msg": "success", "page": {"total": 10, "size": 10, "current": 1, "records": [{"id": 1, "uploadId": "上传ID", "bucketId": 1, "objectKey": "文件路径/文件名", "uploaderId": 1, "status": "PENDING", "createdAt": "创建时间"}]}}` |
| `/api/multipartuploads/info/{id}` | GET | 获取分片上传任务详情 | N/A | `{"code": 0, "msg": "success", "multipartUploads": {"id": 1, "uploadId": "上传ID", "bucketId": 1, "objectKey": "文件路径/文件名", "uploaderId": 1, "status": "PENDING", "createdAt": "创建时间"}}` |
| `/api/multipartuploads/save` | POST | 保存分片上传任务 | `{"bucketId": 1, "objectKey": "文件路径/文件名", "uploaderId": 1, "totalParts": 10, "partSize": 1048576}` | `{"code": 0, "msg": "success", "uploadId": "上传ID"}` |
| `/api/multipartuploads/update` | POST | 更新分片上传任务 | `{"id": 1, "status": "COMPLETED"}` | `{"code": 0, "msg": "success"}` |
| `/api/multipartuploads/delete` | POST | 删除分片上传任务 | `[1, 2, 3]` (任务ID数组) | `{"code": 0, "msg": "success"}` |

### 对象控制器 (ObjectsController)

| API 路径 | 方法 | 功能描述 | 请求体 (JSON) | 成功响应 |
|---------|------|----------|--------------|----------|
| `/api/objects` | GET | 获取桶中的对象列表 | `bucket_id`: 桶ID | `{"code": 0, "msg": "success", "data": [{"id": 1, "bucketId": 1, "objectsKey": "文件路径/文件名", "storageLocation": "存储位置", "size": 1048576, "etag": "文件ETag", "createdAt": "创建时间"}]}` |
| `/api/objects/{id}` | GET | 获取对象详情 | N/A | `{"code": 0, "msg": "success", "data": {"id": 1, "bucketId": 1, "objectsKey": "文件路径/文件名", "storageLocation": "存储位置", "size": 1048576, "etag": "文件ETag", "createdAt": "创建时间"}}` |
| `/api/objects/list` | GET | 获取对象列表 | `page`: 页码<br>`limit`: 每页数量 | `{"code": 0, "msg": "success", "page": {"total": 10, "size": 10, "current": 1, "records": [{"id": 1, "bucketId": 1, "objectsKey": "文件路径/文件名", "storageLocation": "存储位置", "size": 1048576, "etag": "文件ETag", "createdAt": "创建时间"}]}}` |
| `/api/objects/save` | POST | 保存对象 | `{"bucketId": 1, "objectsKey": "文件路径/文件名", "storageLocation": "存储位置", "size": 1048576, "etag": "文件ETag"}` | `{"code": 0, "msg": "success"}` |
| `/api/objects/update` | POST | 更新对象 | `{"id": 1, "objectsKey": "新文件路径/文件名"}` | `{"code": 0, "msg": "success"}` |
| `/api/objects/delete` | POST | 删除对象 | `[1, 2, 3]` (对象ID数组) | `{"code": 0, "msg": "success"}` |

### 预签名URL控制器 (PresignedUrlsController)

| API 路径 | 方法 | 功能描述 | 请求体 (JSON) | 成功响应 |
|---------|------|----------|--------------|----------|
| `/api/presignedurls/list` | GET | 获取预签名URL列表 | `page`: 页码<br>`limit`: 每页数量 | `{"code": 0, "msg": "success", "page": {"total": 10, "size": 10, "current": 1, "records": [{"id": 1, "bucketId": 1, "objectKey": "文件路径/文件名", "url": "预签名URL", "expiresAt": "过期时间", "createdAt": "创建时间"}]}}` |
| `/api/presignedurls/info/{id}` | GET | 获取预签名URL详情 | N/A | `{"code": 0, "msg": "success", "presignedUrls": {"id": 1, "bucketId": 1, "objectKey": "文件路径/文件名", "url": "预签名URL", "expiresAt": "过期时间", "createdAt": "创建时间"}}` |
| `/api/presignedurls/save` | POST | 保存预签名URL | `{"bucketId": 1, "objectKey": "文件路径/文件名", "url": "预签名URL", "expiresAt": "过期时间"}` | `{"code": 0, "msg": "success"}` |
| `/api/presignedurls/update` | POST | 更新预签名URL | `{"id": 1, "url": "新预签名URL", "expiresAt": "新过期时间"}` | `{"code": 0, "msg": "success"}` |
| `/api/presignedurls/delete` | POST | 删除预签名URL | `[1, 2, 3]` (URL ID数组) | `{"code": 0, "msg": "success"}` |

### 上传分片控制器 (UploadPartsController)

| API 路径 | 方法 | 功能描述 | 请求体 (JSON) | 成功响应 |
|---------|------|----------|--------------|----------|
| `/api/uploadparts/list` | GET | 获取上传分片列表 | `page`: 页码<br>`limit`: 每页数量 | `{"code": 0, "msg": "success", "page": {"total": 10, "size": 10, "current": 1, "records": [{"id": 1, "uploadId": "上传ID", "partNumber": 1, "storageLocation": "存储位置", "etag": "分片ETag", "size": 1048576, "createdAt": "创建时间"}]}}` |
| `/api/uploadparts/info/{id}` | GET | 获取上传分片详情 | N/A | `{"code": 0, "msg": "success", "uploadParts": {"id": 1, "uploadId": "上传ID", "partNumber": 1, "storageLocation": "存储位置", "etag": "分片ETag", "size": 1048576, "createdAt": "创建时间"}}` |
| `/api/uploadparts/save` | POST | 保存上传分片 | `{"uploadId": "上传ID", "partNumber": 1, "storageLocation": "存储位置", "etag": "分片ETag", "size": 1048576}` | `{"code": 0, "msg": "success"}` |
| `/api/uploadparts/update` | POST | 更新上传分片 | `{"id": 1, "etag": "新分片ETag"}` | `{"code": 0, "msg": "success"}` |
| `/api/uploadparts/delete` | POST | 删除上传分片 | `[1, 2, 3]` (分片ID数组) | `{"code": 0, "msg": "success"}` |

### 用户控制器 (UsersController)

| API 路径 | 方法 | 功能描述 | 请求体 (JSON) | 成功响应 |
|---------|------|----------|--------------|----------|
| `/api/users/list` | GET | 获取用户列表 | `page`: 页码<br>`limit`: 每页数量 | `{"code": 0, "msg": "success", "data": {"total": 10, "size": 10, "current": 1, "records": [{"id": 1, "username": "用户名", "accessKey": "访问密钥", "secretKey": "密钥", "createdAt": "创建时间"}]}}` |
| `/api/users/info/{id}` | GET | 获取用户详情 | N/A | `{"code": 0, "msg": "success", "users": {"id": 1, "username": "用户名", "accessKey": "访问密钥", "secretKey": "密钥", "createdAt": "创建时间"}}` |
| `/api/users/save` | POST | 保存用户 | `{"username": "用户名", "passwordHash": "密码哈希", "accessKey": "访问密钥", "secretKey": "密钥"}` | `{"code": 0, "msg": "success"}` |
| `/api/users/update` | POST | 更新用户 | `{"id": 1, "username": "新用户名"}` | `{"code": 0, "msg": "success"}` |
| `/api/users/delete` | POST | 删除用户 | `[1, 2, 3]` (用户ID数组) | `{"code": 0, "msg": "success"}` |

## 认证与授权

### Token 认证

1. **获取 Token**：通过 `/api/auth/login` 接口登录获取 Token
2. **使用 Token**：在请求头中添加 `Authorization: Bearer {token}`
3. **Token 有效期**：30分钟，每次请求会自动续期

### HMAC-SHA256 签名认证

1. **准备参数**：
   - `X-Access-Key`：访问密钥
   - `X-Timestamp`：当前时间戳（秒）
   - `X-Signature`：签名
2. **构建签名字符串**：
   ```
   {HTTP方法}\n{请求路径}\n{时间戳}\n{请求体}
   ```
3. **计算签名**：使用 HMAC-SHA256 算法，以密钥为密钥，对签名字符串进行签名
4. **验证签名**：服务器会验证签名的有效性和时间戳的新鲜度

## 错误响应格式

所有 API 错误响应都遵循以下格式：

```json
{
  "code": 错误码,
  "msg": "错误消息"
}
```

## 常见错误码

| 错误码 | 错误消息 | 描述 |
|-------|---------|------|
| 401 | Missing or invalid Authorization header | 缺少或无效的 Authorization 头 |
| 401 | Invalid or expired token | Token 无效或已过期 |
| 403 | 没有权限 | 用户没有操作权限 |
| 500 | 服务器异常 | 服务器内部错误 |
| 自定义 | 具体错误消息 | 根据具体业务逻辑返回的错误消息 |

## 示例请求

### 用户注册

```bash
curl -X POST http://localhost:9000/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username": "test", "password": "123456"}'
```

### 上传文件

```bash
curl -X POST http://localhost:9000/api/upload/1 \
  -H "Authorization: Bearer {token}" \
  -F "uploadFile=@/path/to/file.txt"
```

### 分片上传

1. **创建上传ID**：
   ```bash
   curl -X POST http://localhost:9000/api/upload/ \
     -H "Authorization: Bearer {token}" \
     -H "Content-Type: application/json" \
     -d '{"bucketId": 1, "objectKey": "test/file.txt", "totalParts": 2, "partSize": 1048576}'
   ```

2. **上传分片**：
   ```bash
   curl -X POST http://localhost:9000/api/upload/{upload_id}/parts/1 \
     -H "Authorization: Bearer {token}" \
     -F "uploadFile=@/path/to/part1.txt"
   ```

3. **完成上传**：
   ```bash
   curl -X POST http://localhost:9000/api/upload/{upload_id}/complete \
     -H "Authorization: Bearer {token}"
   ```

## 总结

FileSave 项目提供了完整的文件存储服务 API，包括用户认证、桶管理、文件上传下载、访问控制等功能。API 设计遵循 RESTful 风格，使用标准的 HTTP 方法和状态码。通过本文档，您可以了解如何使用这些 API 来实现文件存储服务的各种功能。

如需更多详细信息，请参考项目的源代码和相关文档。