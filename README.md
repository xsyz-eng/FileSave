
# FileSave - 云存储服务系统

##以下为AI基于项目生成

## 1. 项目简介

FileSave是一个基于Spring Boot 3.5.7开发的云存储服务系统，类似于阿里云OSS，提供了文件存储、桶管理、分片上传、访问控制和跨域配置等功能。

- **轻量级单体应用**：采用单体架构，部署简单，易于维护
- **完整的存储功能**：支持文件上传、下载、管理，以及桶的创建和管理
- **安全可靠**：实现了基于JWT和HMAC-SHA256的认证机制
- **高性能**：支持大文件分片上传，提高传输效率
- **灵活的访问控制**：支持细粒度的访问控制列表（ACL）
- **跨域支持**：提供完整的CORS配置功能

## 2. 技术栈

### 后端技术
- **Spring Boot 3.5.7**：应用框架
- **MyBatis Plus**：ORM框架
- **Redis**：缓存
- **MySQL**：数据库
- **Spring Security**：安全框架
- **JWT**：认证令牌
- **HMAC-SHA256**：签名认证

### 前端技术
- **HTML5/CSS3**：页面结构和样式
- **JavaScript**：交互逻辑
- **Bootstrap 5**：UI框架
- **jQuery**：DOM操作和AJAX请求
- **Font Awesome**：图标库

## 3. 系统架构

### 3.1 后端架构
- **控制器层**：处理HTTP请求，包括认证、桶管理、文件管理、上传、访问控制和跨域配置
- **服务层**：实现业务逻辑
- **数据访问层**：与数据库交互
- **拦截器**：处理认证和请求属性
- **过滤器**：处理CORS和请求缓存
- **异常处理器**：统一处理异常

### 3.2 前端架构
- **单页面应用**：使用HTML、CSS和JavaScript构建
- **模块化设计**：将功能拆分为多个JavaScript模块
- **响应式布局**：适配不同屏幕尺寸
- **AJAX交互**：与后端API进行异步通信

## 4. 核心功能

### 4.1 用户认证
- 登录/注册功能
- JWT令牌管理
- HMAC-SHA256签名认证

### 4.2 桶管理
- 创建桶
- 列出用户的所有桶
- 删除桶

### 4.3 文件管理
- 上传文件（简单上传和分片上传）
- 下载文件
- 列出桶中的文件
- 删除文件

### 4.4 分片上传
- 支持大文件分片上传
- 上传进度显示
- 上传终止功能
- 分片合并

### 4.5 访问控制
- 创建访问控制规则
- 管理访问控制规则
- 基于资源类型和授权类型的细粒度控制

### 4.6 跨域配置
- 为桶配置CORS规则
- 支持多个允许的源、方法和头
- 配置最大缓存时间

## 5. API文档

### 5.1 认证接口
| API路径 | 方法 | 功能描述 | 请求体 (JSON) | 成功响应 |
|---------|------|----------|--------------|----------|
| `/api/auth/login` | POST | 用户登录 | `{"username": "用户名", "password": "密码"}` | `{"code": 0, "msg": "success", "token": "JWT令牌"}` |
| `/api/auth/register` | POST | 用户注册 | `{"username": "用户名", "password": "密码"}` | `{"code": 0, "msg": "success"}` |

### 5.2 桶管理接口
| API路径 | 方法 | 功能描述 | 请求体 (JSON) | 成功响应 |
|---------|------|----------|--------------|----------|
| `/api/user/buckets/list` | GET | 获取用户的桶列表 | N/A | `{"code": 0, "msg": "success", "list": [{"id": 1, "name": "桶名称", "createdAt": "创建时间"}]}` |
| `/api/user/buckets/save` | POST | 创建桶 | `{"name": "桶名称", "policy": "桶策略"}` | `{"code": 0, "msg": "success"}` |
| `/api/user/buckets/delete` | POST | 删除桶 | `{"bucketName": "桶名称"}` | `{"code": 0, "msg": "success"}` |
| `/api/user/buckets/info` | GET | 获取桶信息 | `bucketId` (查询参数) | `{"code": 0, "msg": "success", "data": {"id": 1, "name": "桶名称"}}` |

### 5.3 文件管理接口
| API路径 | 方法 | 功能描述 | 请求体 (JSON) | 成功响应 |
|---------|------|----------|--------------|----------|
| `/api/objects` | GET | 获取桶中的文件列表 | `bucket_id` (查询参数) | `{"code": 0, "msg": "success", "data": [{"id": 1, "objectsKey": "文件路径", "size": 1024, "createdAt": "创建时间"}]}` |
| `/api/objects/delete` | POST | 删除文件 | `[1, 2, 3]` (文件ID数组) | `{"code": 0, "msg": "success"}` |
| `/api/download` | GET | 下载文件 | `filePath` 和 `bucketsId` (查询参数) | 文件流 |

### 5.4 上传接口
| API路径 | 方法 | 功能描述 | 请求体 | 成功响应 |
|---------|------|----------|--------|----------|
| `/api/upload/{bucketId}` | POST | 简单上传 | multipart/form-data | `{"code": 0, "msg": "success"}` |
| `/api/upload/` | POST | 创建分片上传任务 | `{"bucket_name": "桶名称", "object_key": "对象键", "total_parts": 10, "content_type": "文件类型"}` | `{"code": 0, "msg": "success", "uploadId": "上传ID"}` |
| `/api/upload/{uploadId}/parts/{partNumber}` | POST | 上传分片 | multipart/form-data | `{"code": 0, "msg": "success"}` |
| `/api/upload/{uploadId}/complete` | POST | 完成上传 | N/A | `{"code": 0, "msg": "success"}` |
| `/api/upload/{uploadId}/cancel` | POST | 终止上传 | N/A | `{"code": 0, "msg": "success"}` |

### 5.5 访问控制接口
| API路径 | 方法 | 功能描述 | 请求体 (JSON) | 成功响应 |
|---------|------|----------|--------------|----------|
| `/api/acl/rules/create` | POST | 创建ACL规则 | `{"resourceType": "bucket", "resourceId": 1, "granteeType": "user", "granteeId": 1, "permission": "READ"}` | `{"code": 0, "msg": "success"}` |
| `/api/acl/rules/list` | GET | 获取ACL规则列表 | N/A | `{"code": 0, "msg": "success", "data": [{"id": 1, "resourceType": "bucket", "resourceId": 1, "granteeType": "user", "granteeId": 1, "permission": "READ"}]}` |
| `/api/acl/rules/{ruleId}/delete` | POST | 删除ACL规则 | N/A | `{"code": 0, "msg": "success"}` |

### 5.6 跨域配置接口
| API路径 | 方法 | 功能描述 | 请求体 (JSON) | 成功响应 |
|---------|------|----------|--------------|----------|
| `/api/corsconfigs/list` | POST | 获取CORS配置列表 | `{"bucketName": "桶名称"}` | `{"code": 0, "msg": "success", "data": [{"id": 1, "allowedOrigins": "*", "allowedMethods": "GET,POST", "allowedHeaders": "*", "maxAgeSeconds": 3600}]}` |
| `/api/corsconfigs/add` | POST | 添加CORS配置 | `{"bucketName": "桶名称", "allowedOrigins": "*", "allowedMethods": "GET,POST", "allowedHeaders": "*", "maxAgeSeconds": 3600}` | `{"code": 0, "msg": "success"}` |
| `/api/corsconfigs/delete/{configId}` | POST | 删除CORS配置 | N/A | `{"code": 0, "msg": "success"}` |

## 6. 前端功能

### 6.1 控制台
- 显示总桶数、总文件数和存储空间使用情况
- 显示最近上传的文件列表

### 6.2 桶管理
- 列出用户的所有桶
- 创建新桶
- 删除桶
- 查看桶中的文件

### 6.3 文件上传
- 简单上传：支持单个文件上传
- 分片上传：支持大文件上传，显示上传进度，支持上传终止

### 6.4 文件管理
- 列出桶中的文件
- 下载文件
- 删除文件

### 6.5 访问控制
- 创建访问控制规则
- 管理访问控制规则
- 删除访问控制规则

### 6.6 跨域配置
- 为桶添加跨域配置
- 管理跨域配置
- 删除跨域配置

## 7. 项目结构

### 7.1 后端结构
```
Save/
├── src/
│   ├── main/
│   │   ├── java/com/xsyz/modules/generator/
│   │   │   ├── app/             # 控制器
│   │   │   ├── config/          # 配置
│   │   │   ├── controller/      # 控制器
│   │   │   ├── dao/             # 数据访问
│   │   │   ├── entity/           # 实体类
│   │   │   ├── exception/        # 异常类
│   │   │   ├── filter/           # 过滤器
│   │   │   ├── interceptor/      # 拦截器
│   │   │   ├── service/          # 服务层
│   │   │   ├── utils/            # 工具类
│   │   │   └── SaveApplication.java  # 应用入口
│   │   └── resources/
│   │       ├── static/           # 静态资源
│   │       ├── templates/        # 模板
│   │       └── application.yml   # 配置文件
└── pom.xml                        # Maven配置
```

### 7.2 前端结构
```
Save/src/main/resources/static/
├── css/
│   └── style.css                 # 样式文件
├── js/
│   ├── main.js                   # 主脚本
│   ├── auth.js                   # 认证脚本
│   ├── buckets.js                # 桶管理脚本
│   ├── upload.js                 # 上传脚本
│   ├── files.js                  # 文件管理脚本
│   └── acl-cors.js               # 访问控制和跨域配置脚本
└── index.html                    # 主页面
```

## 8. 部署与运行

### 8.1 环境要求
- JDK 17+
- MySQL 5.7+
- Redis 6.0+

### 8.2 配置
1. 修改 `application.yml` 文件中的数据库和Redis配置
2. 确保数据库已创建并初始化

### 8.3 运行
- 开发环境：`mvn spring-boot:run`
- 生产环境：`mvn clean package` 然后运行生成的jar文件

### 8.4 访问
- 前端地址：`http://localhost:9000/api/index.html`
- API基础路径：`http://localhost:9000/api`

## 9. 总结

FileSave是一个功能完整的云存储服务系统，提供了类似于阿里云OSS的核心功能，包括文件存储、桶管理、分片上传、访问控制和跨域配置。系统采用Spring Boot 3.5.7开发，前端使用HTML、CSS、JavaScript、Bootstrap和jQuery构建，具有良好的用户界面和交互体验。

系统的核心优势在于：
- 轻量级架构，部署简单
- 完整的存储功能
- 安全可靠的认证机制
- 高性能的分片上传
- 灵活的访问控制
- 完善的跨域支持

FileSave可以作为个人或小型团队的文件存储解决方案，也可以作为学习Spring Boot和前端开发的参考项目。
