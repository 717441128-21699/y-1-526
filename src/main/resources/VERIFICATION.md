# 危险化学品全链条监管系统 - 构建与验证说明

## ⚠️ 验证方式

静态代码分析 + IDE 编译诊断

---

## ✅ 已验证内容

### 1. 代码语法正确性（IDE诊断0错误）
- 所有 Java 源文件语法正确，无编译错误
- 包声明与目录结构一致
- 导入语句完整且有效

### 2. 类结构与导入完整性
- 所有实体类、控制器、服务类、Repository 类结构完整
- 类依赖关系清晰，导入语句正确
- Lombok 注解使用规范（@Data、@Builder、@NoArgsConstructor、@AllArgsConstructor）

### 3. JPA注解与实体映射正确性
- 所有实体类标注 @Entity 和 @Table 注解
- 主键使用 @Id + @GeneratedValue(strategy = GenerationType.IDENTITY)
- 字段映射使用 @Column 注解，表名字段名命名规范
- 枚举类型使用 @Enumerated(EnumType.STRING)
- 审计字段使用 @CreatedDate、@LastModifiedDate + @EntityListeners(AuditingEntityListener.class)

### 4. Spring Bean依赖注入合法性
- 控制器使用 @RestController + @RequestMapping
- 服务类使用 @Service（基于命名约定）
- 依赖注入使用 @RequiredArgsConstructor（Lombok 构造器注入）
- Repository 接口继承 JpaRepository

### 5. REST API路径与方法一致性
- 所有接口路径统一以 /api/ 开头
- HTTP 方法使用规范（GET 查询、POST 新增/操作、PUT 更新、DELETE 删除）
- 路径参数使用 @PathVariable，请求体使用 @RequestBody
- 返回值统一使用 Result&lt;T&gt; 包装

---

## ❌ 未验证内容（需本地环境）

### 1. Maven编译构建（环境未安装mvn命令）
- 依赖下载与解析
- 编译期注解处理器
- 打包与产物生成

### 2. 数据库连接与DDL执行（需MySQL实例）
- 数据库连接池初始化
- JPA 自动建表 (ddl-auto: update)
- 实体与表结构映射验证

### 3. Redis连接（需Redis实例）
- Redis 连接工厂初始化
- Redis 缓存功能
- Session 或数据存储

### 4. 接口联调测试（需启动应用）
- 完整的 HTTP 请求响应流程
- 参数校验 (@Valid)
- 全局异常处理
- 权限拦截（如有）

### 5. 业务逻辑完整性测试（需测试用例）
- 风险分级算法正确性
- 智能匹配逻辑
- 三级审批流程
- 告警触发与升级机制

### 6. Excel导出功能（需运行时验证）
- EasyPOI 或其他 Excel 工具集成
- 数据导出格式正确性
- 大数量导出性能

### 7. WebSocket连接（需前端对接）
- WebSocket 握手与连接建立
- 消息推送实时性
- 连接断连与重连

---

## 📋 本地验证步骤（指引开发者）

### 前置条件
- JDK 17+
- Maven 3.6+
- MySQL 8.0+
- Redis 6.0+

### 步骤 1：配置 MySQL
```yaml
# application.yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/hazard_chemical?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
```

创建数据库：
```sql
CREATE DATABASE IF NOT EXISTS hazard_chemical DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 步骤 2：配置 Redis
```yaml
# application.yml
spring:
  data:
    redis:
      host: localhost
      port: 6379
      password: your_password (如有)
```

### 步骤 3：执行 Maven 编译
```bash
cd d:\trae-bz\TraeProjects\526
mvn clean compile -DskipTests
```

### 步骤 4：启动应用
```bash
mvn spring-boot:run
```

或直接运行主类：
```
com.hazard.chemical.HazardChemicalApplication
```

### 步骤 5：访问 Swagger 文档
启动成功后访问：
```
http://localhost:8080/swagger-ui.html
```

### 步骤 6：导入初始数据
执行 SQL 脚本：
```
src/main/resources/db/init_data.sql
```

可通过 MySQL 客户端或命令行执行：
```bash
mysql -u root -p hazard_chemical < src/main/resources/db/init_data.sql
```

### 步骤 7：接口测试
使用 Postman 或 Swagger UI 测试各模块接口：

**生产许可模块：**
- POST /api/permit/apply - 提交许可申请
- GET /api/permit/{id} - 查询许可详情
- POST /api/permit/approve - 审批许可

**运输申报模块：**
- POST /api/transport/plan/apply - 提交运输计划
- GET /api/transport/plan/{id} - 查询计划详情
- POST /api/transport/plan/approve - 审批计划

**运输监控模块：**
- POST /api/monitor/report - 上报监控数据
- GET /api/monitor/history/{waybillId} - 查询历史数据
- POST /api/monitor/alarm/process - 处理告警

**其他模块：** 详见 api-guide.md

### 步骤 8：验证 WebSocket
使用 WebSocket 客户端（如 wscat）连接：
```bash
wscat -c "ws://localhost:8080/ws/monitor?targetType=ENTERPRISE&targetId=1"
```

发送心跳：
```
ping
```

预期响应：
```
pong
```

---

## 📁 项目结构说明

```
src/main/java/com/hazard/chemical/
├── analysis/          # 数据分析模块
├── base/              # 基础数据模块
│   ├── enterprise/    # 企业管理
│   └── personnel/     # 人员管理
├── common/            # 通用组件（Result、异常处理）
├── config/            # 配置类
├── disposal/          # 废弃处置模块
├── entity/            # 实体类
├── monitor/           # 运输监控模块
├── permit/            # 生产许可模块
├── push/              # 消息推送模块
├── repository/        # 数据访问层
├── scheduler/         # 定时任务
├── transport/         # 运输申报模块
├── usage/             # 领用管理模块
└── utils/             # 工具类

src/main/resources/
├── db/
│   └── init_data.sql  # 初始化数据脚本
├── api-guide.md       # API接口文档
├── VERIFICATION.md    # 本文档
└── application.yml    # 应用配置
```

---

## 🔧 常见问题排查

### 1. 启动失败：数据库连接异常
- 检查 MySQL 服务是否启动
- 确认数据库用户名密码正确
- 确认数据库已创建

### 2. 启动失败：Redis连接异常
- 检查 Redis 服务是否启动
- 确认 Redis 端口（默认6379）
- 如有密码，配置 spring.data.redis.password

### 3. 接口返回 400 Bad Request
- 检查请求参数格式
- 确认必填参数是否齐全
- 查看控制台日志中的校验错误信息

### 4. Swagger 页面无法访问
- 确认应用已成功启动
- 访问路径：/swagger-ui.html
- 检查 springdoc 配置是否正确
