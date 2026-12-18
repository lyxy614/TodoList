# TodoList

一个基于 Spring Boot + MySQL 的 TodoList 后端项目，提供用户注册/登录、个人资料管理、待办增删改查，以及可在浏览器中操作的简单页面。项目使用 Session 登录鉴权，接口统一返回 `Result` 结构，并提供 JUnit 自动化测试与 Apifox 接口文档/场景用例。

- 仓库：<https://github.com/lyxy614/TodoList>
- 页面入口：<http://localhost:8080/todolist/>
- 接口前缀：`http://localhost:8080/todolist/api`

## 功能

- 用户：注册、登录、退出；密码使用 BCrypt 哈希存储；登录状态保存在服务端 Session 中。
- 个人资料：查看自己的信息、修改邮箱、修改密码（改密成功会销毁当前 Session）。
- 待办：创建、列表、详情、修改、修改完成状态、删除；页面提供“全部 / 未完成 / 已完成”筛选，对应 API 的 `isComplete` 参数。
- 数据隔离：所有待办查询/修改/删除都带当前登录用户的 `user_id` 条件；访问他人数据返回 404。
- 统一响应：`{ "code": 数字, "message": "提示", "data": 数据 }`，`code` 等于 HTTP 状态码。
- 参数校验：`@Valid` + `@NotBlank/@Email/@Size/@Min/@Max` 等；异常由全局异常处理器统一转换为 `Result`。
- 前端：原生 HTML/CSS/JS 简单页面，包含登录/注册、待办列表、个人资料。
- 文档与用例：`docs/openapi.json`（OpenAPI 3.1）以及三个 Apifox CLI 场景文件。

## 运行环境要求

本项目为**本机运行**，不依赖 Docker。运行环境要求如下（括号内为本项目实测环境）：

| 项目 | 要求 | 说明 |
| --- | --- | --- |
| 操作系统 | Windows 10/11（本项目在 Windows 11 验证） | Linux/macOS 使用相同版本组件即可，命令按平台调整 |
| JDK | Java 17 及以上（本机 JDK 25；pom 编译目标 17） | 用 `java -version`、`javac -version` 检查 |
| Maven | 3.9.x（本机 3.9.11） | 用 `mvn -v` 检查；首次构建需要联网下载依赖 |
| MySQL | 8.0.x（本机 8.0.44），3306 端口 | 需要 MySQL 服务运行；客户端 `mysql` 需在 PATH 中 |
| 数据库账号 | 具备 `todo_db`、`todo_test` 的建库、建表和 CRUD 权限 | 示例值 `DB_USERNAME=root`；密码通过环境变量提供，不写入仓库 |
| 端口 | 8080（应用）、3306（MySQL） | 运行前确认端口未被占用 |
| 浏览器 | 现代浏览器（Edge/Chrome 等） | 页面地址 `http://localhost:8080/todolist/` |
| Apifox / Apifox CLI（可选） | 仅运行 `docs/` 下接口文档/场景用例时需要；CLI 需要 Node.js >= 16 | 不影响应用运行和 JUnit 测试 |

环境检查（PowerShell）：

```powershell
java -version
mvn -v
mysql --version
Get-Service *mysql*
Test-NetConnection localhost -Port 3306
```

如果 `mysql` 不在 PATH 中，使用 MySQL 安装目录下 `bin\mysql.exe` 的完整路径，或把该目录加入 PATH。

## 技术栈

| 组件 | 版本 / 说明 |
| --- | --- |
| JDK | 运行环境 JDK 25；`pom.xml` 的 `java.version` 为 17（编译目标 17） |
| Spring Boot | 3.5.16 |
| MyBatis-Plus | 3.5.18（`mybatis-plus-spring-boot3-starter`，并引入 BOM） |
| MySQL | 8.0.44，字符集 `utf8mb4` / `utf8mb4_0900_ai_ci` |
| Maven | 3.9.11 |
| 其他依赖 | Lombok、`spring-boot-starter-web`、`spring-boot-starter-validation`、`spring-boot-starter-test`、`spring-security-crypto`、`mysql-connector-j`、`mybatis-plus-jsqlparser` |

## 目录结构

```text
TodoList/
├── pom.xml
├── README.md
├── db/
│   ├── init.sql                 # 开发库 todo_db：建库、建 users/todos 表
│   └── init_test.sql            # 测试库 todo_test：内容相同，只改库名
├── docs/
│   ├── openapi.json             # Apifox 导出的 OpenAPI 3.1 接口定义
│   ├── 注册-登录-个人信息-待办增删改查-退出后再访问.apifox-cli.json
│   ├── 未登录访问受保护接口.apifox-cli.json
│   └── 越权访问他人数据.apifox-cli.json
├── src/main/java/com/example/todolist/
│   ├── TodoListApplication.java
│   ├── auth/AuthInterceptor.java           # 从 Session 取 userId，未登录返回 401
│   ├── common/Result.java                  # 统一响应体
│   ├── common/exception/BusinessException.java
│   ├── config/PasswordConfig.java          # BCryptPasswordEncoder Bean
│   ├── config/InterceptorConfig.java       # 拦截 /api/**，放行注册/登录
│   ├── controller/UserController.java      # 认证、个人资料、改密码
│   ├── controller/TodoController.java      # 待办六个接口
│   ├── dto/request/                        # RegisterRequest、LoginRequest、TodoRequest 等
│   ├── dto/response/                       # UserResponse、TodoResponse
│   ├── entity/                             # User、Todo
│   ├── mapper/                             # UserMapper、TodoMapper（BaseMapper）
│   ├── service/                            # UserService、TodoService 及其 Impl
│   └── handler/                            # GlobalExceptionHandler、MyMetaObjectHandler
├── src/main/resources/
│   ├── application.yaml                    # 激活 dev profile
│   ├── application-dev.yaml                # 端口、context-path、数据源
│   └── static/                             # 登录/待办/资料页面、css、js
├── src/test/java/com/example/todolist/
│   ├── UserAuthTest.java
│   ├── TodoApiTest.java
│   ├── AccessControlTest.java
│   └── support/TestSupport.java + TestSupportConfig.java
└── src/test/resources/application-test.yaml
```

## 快速开始

### 0. 启动 MySQL（已在运行可跳过）

本项目不使用 Docker，MySQL 是本机服务。Windows 下服务名通常为 `MySQL80`（以 `Get-Service *mysql*` 的结果为准）：

```powershell
Get-Service *mysql*
Start-Service MySQL80      # 管理员 PowerShell；也可以用 net start MySQL80
Test-NetConnection localhost -Port 3306
```

Linux（systemd）可用 `sudo systemctl start mysql`；按实际服务名调整。

### 1. 初始化数据库

Windows 下建议在项目根目录、用 `cmd` 执行重定向脚本（PowerShell 不支持 `<` 重定向）：

```powershell
# 开发库（应用运行使用）
cmd /c "mysql -u root -p --default-character-set=utf8mb4 < db\init.sql"

# 测试库（执行 JUnit 测试需要）
cmd /c "mysql -u root -p --default-character-set=utf8mb4 < db\init_test.sql"
```

`init.sql` 会创建 `todo_db` 并建 `users`、`todos` 两张表；`init_test.sql` 会创建 `todo_test`，表结构相同。脚本使用 `IF NOT EXISTS`，不会删除已有数据。

### 2. 配置环境变量

`application-dev.yaml` 和 `application-test.yaml` 都通过环境变量读取数据库账号密码：

```powershell
$env:DB_USERNAME='root'
$env:DB_PASSWORD='你的数据库密码'
```

在 IDEA 中运行/测试时，可以在 Run Configuration 的 Environment variables 里设置这两个值。仓库中不保存真实密码。

主要配置：

- `application.yaml`：`spring.profiles.active: dev`
- `application-dev.yaml`：端口 `8080`，`server.servlet.context-path: /todolist`，连接 `todo_db`
- `src/test/resources/application-test.yaml`：连接 `todo_test`，关闭 MyBatis SQL 日志

### 3. 启动

```powershell
# 使用 Maven
mvn spring-boot:run
```

或在 IDEA 中运行 `com.example.todolist.TodoListApplication`。启动后：

- 页面：<http://localhost:8080/todolist/>
- 接口：`http://localhost:8080/todolist/api/...`

打包运行：

```powershell
# mvn clean package 会运行测试；若只想构建，可加 -DskipTests
mvn clean package -DskipTests
java -jar target\demo-0.0.1-SNAPSHOT.jar
```

> `mvn clean package` 不带 `-DskipTests` 时会执行 JUnit 测试，需要先按“运行测试”一节准备好 `todo_test` 和数据库环境变量，否则构建会在测试阶段失败。

### 4. 停止

- 停止应用：在 `mvn spring-boot:run` 或 `java -jar` 的终端按 `Ctrl+C`；IDEA 中点击 Stop。停止后用 `Test-NetConnection localhost -Port 8080` 确认端口释放。
- 停止 MySQL（Windows，需要管理员权限的 PowerShell 或 cmd）：

```powershell
Stop-Service MySQL80      # 或 net stop MySQL80
# 需要再次使用数据库时：
Start-Service MySQL80     # 或 net start MySQL80
```

正常停止应用和 MySQL **不会删除 `todo_db` 中的数据**；再次启动并登录后，已有用户和待办仍可使用。不要用 `DROP DATABASE` 来“停止”。

## 接口说明

### 通用约定

- 请求/响应均为 `application/json`（除登录接口响应中的 `Set-Cookie`）。
- 统一响应：

```json
{ "code": 200, "message": "操作提示", "data": {} }
```

`code` 与 HTTP 状态码保持一致：成功为 200/201，失败为 400/401/404/409/500 等；错误时 `data` 为 `null`。

- 登录鉴权：登录成功后，Tomcat 在响应头下发 `Set-Cookie: JSESSIONID=...`；浏览器后续请求自动携带该 Cookie。拦截器保护 `/api/**`，只放行 `POST /api/auth/register` 和 `POST /api/auth/login`；未登录返回 `401 {"code":401,"message":"请先登录","data":null}`。
- 时间字段使用 ISO-8601 字符串，例如 `2026-12-15T10:00:00`。
- 待办 `status`：`0` 未完成，`1` 已完成。

### 接口列表

| 方法 | 路径 | 需要登录 | 请求体 / 参数 | 成功响应 |
| --- | --- | --- | --- | --- |
| POST | `/api/auth/register` | 否 | `{username, email?, password}`，username 3–20、password 6–20、email 可选 | 201，data 为 UserResponse |
| POST | `/api/auth/login` | 否 | `{username, password}` | 200，data 为 UserResponse，并下发 Session Cookie |
| POST | `/api/auth/logout` | 是 | 无 | 200，data 为 null |
| GET | `/api/user/me` | 是 | 无 | 200，data 为 UserResponse |
| PUT | `/api/user/me` | 是 | `{email}`（email 可为空） | 200，data 为 UserResponse |
| PUT | `/api/user/me/password` | 是 | `{oldPassword, newPassword}` | 200，data 为 null；成功后当前 Session 失效 |
| GET | `/api/todos` | 是 | 可选查询参数 `isComplete=true/false` | 200，data 为 TodoResponse 数组 |
| POST | `/api/todos` | 是 | `{title, content?, startTime?, endTime?}`，title 必填且最多 100 字符 | 201，data 为 TodoResponse |
| GET | `/api/todos/{id}` | 是 | 路径参数 id | 200，data 为 TodoResponse |
| PUT | `/api/todos/{id}` | 是 | `{title, content?, startTime?, endTime?}` | 200，data 为 TodoResponse |
| PATCH | `/api/todos/{id}/status` | 是 | `{status: 0 或 1}` | 200，data 为 TodoResponse |
| DELETE | `/api/todos/{id}` | 是 | 无 | 200，data 为 null |

说明：

- 待办的 `id` 通过 URL 路径传入；用户身份 `userId` 由拦截器从 Session 解析，不接受客户端在请求中传入。
- 所有 Todo 的查询、更新、删除 SQL 都带 `user_id` 条件；访问不存在的待办或他人的待办返回 404。
- 参数校验失败、JSON 格式错误、路径参数类型错误等返回 400；未登录返回 401；注册用户名重复返回 409。
- 完整请求/响应示例见 [docs/openapi.json](docs/openapi.json)。

### 一次登录与待办调用示例（curl）

```powershell
# 注册（示例账号；请使用自己的用户名/密码）
curl.exe -i -X POST http://localhost:8080/todolist/api/auth/register `
  -H "Content-Type: application/json" `
  -d '{"username":"demo_user","email":"demo@example.com","password":"DemoPass123"}'

# 登录并保存 Cookie 到 cookies.txt
curl.exe -c cookies.txt -X POST http://localhost:8080/todolist/api/auth/login `
  -H "Content-Type: application/json" `
  -d '{"username":"demo_user","password":"DemoPass123"}'

# 带 Cookie 查询待办
curl.exe -b cookies.txt http://localhost:8080/todolist/api/todos
```

> 上面是示例值；实际使用自己注册的账号，不要把真实登录凭据提交到仓库或文档。PowerShell 中 JSON 引号容易被吞掉时，可以把请求体写进文件，用 `-d @body.json`。

## 数据库设计

`db/init.sql`（开发库 `todo_db`）与 `db/init_test.sql`（测试库 `todo_test`）包含：

- `users`：`id`（自增主键）、`name`（唯一索引 `uk_name`）、`email`（可空）、`password`（BCrypt 哈希）、`register_time`（默认当前时间）。
- `todos`：`id`（自增主键）、`title`、`content`（默认空串）、`status`（默认 0）、`user_id`（外键指向 `users.id`，`ON DELETE RESTRICT`）、`start_time`/`end_time`（可空）、`create_time`、`update_time`。
- 所有表使用 InnoDB、`utf8mb4`。

密码只保存哈希，不保存明文；响应 DTO `UserResponse` 不包含密码字段。

## 运行测试

测试使用 `todo_test` 库，不碰开发库；三个测试类都带 `@Transactional`，测试数据会回滚。

前置条件：

1. 已执行 `db/init_test.sql` 创建 `todo_test`；
2. 已设置 `DB_USERNAME`、`DB_PASSWORD`（测试 profile 读取这两个环境变量）；
3. 不需要先启动应用（测试使用 MockMvc，不经过真实 Tomcat）。

运行：

```powershell
mvn clean test
```

最近一次执行结果（2026-12-14）：

```text
UserAuthTest         Tests run: 10, Failures: 0, Errors: 0, Skipped: 0
TodoApiTest          Tests run: 4,  Failures: 0, Errors: 0, Skipped: 0
AccessControlTest    Tests run: 1,  Failures: 0, Errors: 0, Skipped: 0
```

共 15 个用例，全部通过。`mvn clean` 会清理旧的测试报告；测试报告位于 `target/surefire-reports/`。

测试覆盖：

- 注册成功/重复注册/参数校验；登录成功/密码错误；退出后 Session 失效；
- 查看/修改邮箱、修改密码、改密后旧密码失效、新密码可登录；
- 待办创建、列表、详情、更新、改状态、删除、删除后再查 404；
- 未登录访问受保护接口返回 401；
- 用户隔离与越权：B 不能读/改/删 A 的待办，操作后 A 的数据保持不变。

## Apifox 接口文档与场景用例

### 文件

- `docs/openapi.json`：OpenAPI 3.1，Apifox「项目设置 → 导出数据」导出。包含全部 12 个接口、参数、请求体、响应示例及 400/401/404/409 等响应说明。
- `docs/注册-登录-个人信息-待办增删改查-退出后再访问.apifox-cli.json`（主流程场景）
- `docs/未登录访问受保护接口.apifox-cli.json`（未登录场景）
- `docs/越权访问他人数据.apifox-cli.json`（越权场景）

### 导入

1. 在 Apifox 新建项目，导入 `docs/openapi.json`；
2. 环境变量设置 `baseUrl = http://localhost:8080/todolist` （`docs` 中的路径是 `/api/...`，与 `servers` 拼起来正好是完整地址）；
3. **鉴权使用 Cookie 管理器**：先调 `POST /api/auth/login`，响应中的 `Set-Cookie: JSESSIONID=...` 会被自动保存，后续请求自动携带。Apifox 的 API Key 鉴权组件只支持 Header/Query，不支持 Cookie，因此没有用 API Key 组件模拟 Session 登录；
4. 测未登录接口前清掉 Cookie 管理器中的 `JSESSIONID`；测越权需要两个账号先后登录；场景用例中采用了前置脚本处理并安排好了步骤顺序，已经测试过这两种场景。
5. 接口文档中的 `JSESSIONID` cookie 参数用于说明鉴权，运行时由 Cookie 管理器自动携带，不需要手填真实会话值。

### 使用 Apifox CLI 运行场景

需要 Node.js（>=16）和 Apifox CLI：

```powershell
npm install -g apifox-cli
```

先启动本应用并确保数据库可用，然后在项目根目录运行：

```powershell
apifox run "docs\注册-登录-个人信息-待办增删改查-退出后再访问.apifox-cli.json" -r cli,html,json
apifox run "docs\未登录访问受保护接口.apifox-cli.json" -r cli,html,json
apifox run "docs\越权访问他人数据.apifox-cli.json" -r cli,html,json
```

运行后会在当前目录生成 `apifox-reports/`（HTML/JSON 测试报告；已在 `.gitignore` 中忽略，可重新生成）。

最近一次 CLI 运行结果（2026-12-15）：

| 场景 | 步骤数 | 断言数 | 失败 |
| --- | --- | --- | --- |
| 主流程（注册→登录→资料→改密→登录→待办增删改查→退出） | 13 | 21 | 0 |
| 未登录访问受保护接口 | 10 | 10 | 0 |
| 越权访问他人数据 | 8 | 12 | 0 |

说明：CLI 导出的离线场景文件已不含真实会话值/真实邮箱和真实账号凭据；示例值均为占位示例。CLI 文件中带有 `responseValidate` 项目设置，但契约测试是否拦截由 Apifox CLI 决定；JUnit 仍是自动化回归的主要依据。


## 已知问题与未完成内容

- **Bonus 未做**：待办排序、分页、截止时间等 Bonus 功能未实现；列表筛选已实现（页面按钮 + API 的 `isComplete` 参数）。
- **Docker 未做**：本轮 Docker 为选学，未提供 Dockerfile/compose。
- **OpenAPI 文档小缺口**：`GET/DELETE /api/todos/{id}` 的路径参数类型错误 400 未单独列出；`components` 中保留了两个由数据库导入的表模型 `User`/`Todo`（接口未引用它们），不影响接口调用。
- **测试环境依赖 MySQL**：`mvn test` 需要本机 `todo_test` 库和环境变量，没有使用 H2 等内存数据库。
- 未实现用户删除/注销账号功能；因此没有用户删除后的数据清理策略（外键为 `ON DELETE RESTRICT`）。
