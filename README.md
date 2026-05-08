# 高校选课管理系统示例（Spring Boot）

基于 Spring Boot 3.x 的选课记录导入、去重排序、分类与检索示例工程，内置 H2 内存库与静态前端页面。

## 环境要求

- **JDK 17**（与 `pom.xml` 中 `java.version` 一致）
- **Maven 3.6+**（命令行启动时需要；使用 IntelliJ IDEA 时可改用 IDE 自带 Maven）
- 默认占用端口 **8080**，若被占用请修改 `src/main/resources/application.properties` 中的 `server.port`

## 方式一：IntelliJ IDEA 启动（推荐）

1. 启动 IDEA，选择 **打开** 或 **Open**，选中本项目的 **`pom.xml`**，以 **Maven 项目** 方式导入。
2. 等待 Maven 依赖下载完成（右下角进度结束）。
3. 确认项目 SDK 为 **17**：`File` → `Project Structure` → `Project` → `SDK`。
4. 在左侧找到主类：  
   `src/main/java/com/university/enrollment/EnrollmentApplication.java`
5. 右键该文件 → **Run 'EnrollmentApplication'**，或点击类名旁的绿色运行按钮。
6. 控制台出现类似 `Started EnrollmentApplication` 即启动成功。

## 方式二：命令行启动

在项目根目录（包含 `pom.xml` 的目录）执行：

```bash
mvn spring-boot:run
```

首次执行会下载依赖，耗时可能较长。启动成功后同样可访问下方地址。

若提示找不到 `mvn`，请将 Maven 的 `bin` 目录加入系统 `PATH`，或使用 IDEA 内置 Terminal 中配置的 Maven。

## 启动后如何访问

| 用途 | 地址 |
|------|------|
| **Web 前端**（CSV 导入与检索页） | http://localhost:8080/ |
| **选课 API** | `POST http://localhost:8080/api/enrollments/import`（JSON body：`{"csv":"..."}`）<br>`GET http://localhost:8080/api/enrollments?q=关键词`（`q` 可选） |
| **H2 控制台**（调试数据库，可选） | http://localhost:8080/h2-console |

连接 H2 时建议填写：

- **JDBC URL**：`jdbc:h2:mem:enrollment`
- **用户名**：`sa`
- **密码**：留空

## 前端操作简述

1. 浏览器打开 http://localhost:8080/
2. 在文本框中粘贴 CSV，每行格式示例：`S000001,C000001,Java程序设计,专业课`（第四列课程类型可省略，由后端推断）
3. 点击 **提交到后端** 完成导入与回显；使用 **检索** / **显示全部** 查询已入库数据

## 仅编译不运行

```bash
mvn clean compile
```

## 常见问题

- **端口被占用**：修改 `application.properties` 中 `server.port`，例如改为 `8081`，前端与 API 根路径不变，仅端口变化。
- **JDK 版本不对**：须使用 Java 17；在终端执行 `java -version` 检查。
- **源码目录异常**：请以 Maven 标准目录 `src/main/java` 为准；若旧模块将顶层 `src` 标为源码根导致冲突，可在 IDEA 的模块设置中排除或仅保留 Maven 约定路径。

## 项目结构（简要）

- `src/main/java`：后端（Controller / Service / Entity / Repository 等）
- `src/main/resources/static`：前端静态资源（`index.html`、`css`、`js`）
- `src/main/resources/application.properties`：应用与数据源配置
