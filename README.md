# device-api 设备运维管理接口

基于 Spring Boot 的设备管理 REST 接口服务，提供设备的新增、删除、修改、分页查询能力，是全栈项目「设备运维与能耗监控平台」的后端部分。

## 技术栈

| 组件 | 版本 |
| --- | --- |
| JDK | 17 |
| Spring Boot | 4.2.0 |
| MySQL | 8.0 |
| 数据访问 | JdbcTemplate |
| 参数校验 | Spring Validation |

## 已实现功能

- 设备分页查询（支持页码、每页条数）
- 按 id 查询单条设备
- 新增设备（设备编号唯一）
- 修改设备
- 删除设备
- 请求参数校验（非空、长度限制）
- 统一响应格式 `Result<T>`
- 全局异常处理（参数校验失败、编号重复、服务器异常）
- 跨域配置（允许前端开发服务器 localhost:5173 访问）

## 接口列表

统一返回格式：

```json
{
  "code": 200,
  "message": "ok",
  "data": null
}
```

`code` 为 200 表示成功，其余为失败，失败原因在 `message` 中。

| 方法 | 路径 | 说明 | 请求参数 |
| --- | --- | --- | --- |
| GET | /devices | 分页查询设备 | `page` 页码，默认 1；`size` 每页条数，默认 10 |
| GET | /devices/{id} | 按 id 查询设备 | 路径参数 id |
| POST | /devices | 新增设备 | 请求体 JSON |
| PUT | /devices/{id} | 修改设备 | 路径参数 id + 请求体 JSON |
| DELETE | /devices/{id} | 删除设备 | 路径参数 id |

分页接口返回结构：

```json
{
  "code": 200,
  "message": "ok",
  "data": {
    "total": 12,
    "list": [
      {
        "id": 1,
        "deviceNo": "D001",
        "name": "空压机",
        "status": "运行"
      }
    ]
  }
}
```

新增与修改的请求体：

```json
{
  "deviceNo": "D006",
  "name": "冷却塔",
  "status": "运行"
}
```

字段约束：`deviceNo` 必填、最长 32 位、全表唯一；`name` 必填、最长 50 位；`status` 必填、最长 10 位，取值为 运行 / 停机 / 维修。

## 快速启动

### 1. 准备数据库

```sql
CREATE DATABASE IF NOT EXISTS device_db DEFAULT CHARSET utf8mb4;

USE device_db;

CREATE TABLE device (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  device_no VARCHAR(32) NOT NULL UNIQUE,
  name VARCHAR(50) NOT NULL,
  status VARCHAR(10) NOT NULL DEFAULT '停机',
  created_time DATETIME DEFAULT CURRENT_TIMESTAMP
);
```

### 2. 配置数据库密码

`src/main/resources/application.yml` 中的密码使用环境变量，不在代码中保存明文：

```yaml
spring:
  datasource:
    url: jdbc:mysql://127.0.0.1:3306/device_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai&characterEncoding=utf8
    username: root
    password: ${DB_PASSWORD}
```

启动前需要设置环境变量 `DB_PASSWORD` 为你的数据库密码。

Windows PowerShell（当前窗口临时生效）：

```powershell
$env:DB_PASSWORD='你的数据库密码'
```

Windows 永久生效（设置后需重启终端和 IDE）：

```powershell
[Environment]::SetEnvironmentVariable('DB_PASSWORD','你的数据库密码','User')
```

在 IntelliJ IDEA 中运行时，也可以在「运行配置 → 环境变量」中填写 `DB_PASSWORD=你的数据库密码`。

### 3. 启动服务

方式一，IDE 中运行 `DeviceApiApplication`。

方式二，命令行：

```bash
mvn spring-boot:run
```

方式三，打包后运行：

```bash
mvn clean package
java -jar target/device-api-0.0.1-SNAPSHOT.jar
```

服务默认端口 8080，启动后访问 `http://localhost:8080/devices?page=1&size=5` 即可看到分页数据。

## 目录结构

```
src/main/java/com/changchun/device_api
├── DeviceApiApplication.java    启动类
├── DeviceController.java        设备接口
├── DeviceRequest.java           新增/修改请求体与校验规则
├── Device.java                  设备实体
├── Result.java                  统一响应体
├── PageResult.java              分页响应体
├── GlobalExceptionHandler.java  全局异常处理
└── WebConfig.java               跨域配置
```

## 关联仓库

前端项目：https://github.com/shenjinzhao/dev-api-front

## 说明

项目当前使用 JdbcTemplate 直接操作数据库，用于完整理解 HTTP 接口、参数校验、异常处理和 SQL 执行流程。后续会逐步引入 Service 分层与 MyBatis-Plus。
