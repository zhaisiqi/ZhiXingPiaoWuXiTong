# ZhiXingPiaoWuXiTong

智行票务系统是一个前后端分离的票务业务练习项目，仓库中包含后端服务、用户端前端和管理端前端三个部分。

## 目录说明

```text
ZhiXingPiaoWuXiTong/
├─ train/       后端 Java 服务
├─ vue_web/     用户端前端
├─ vue_admin/   管理端前端
└─ README.md
```

## train 后端服务

`train` 是基于 Spring Boot 和 Spring Cloud 的后端项目，使用 Maven 多模块结构。

主要模块：

- `gateWay`：网关服务，统一转发前端请求，默认端口 `8000`。
- `train_member`：会员服务，负责登录、乘车人、用户车票等功能，默认端口 `8001`。
- `business`：核心业务服务，负责车站、车次、座位、余票、订单、秒杀令牌等功能，默认端口 `8002`。
- `batch`：定时任务服务，负责每日车次、车票等批处理任务，默认端口 `8003`。
- `common`：公共模块，存放通用返回结果、异常处理、JWT、上下文等代码。
- `generator`：代码生成相关模块。

后端涉及的中间件主要包括 MySQL、Redis、Nacos、RocketMQ、Seata、Sentinel 等。真实配置文件没有上传，仓库中提供了 `application-example.properties` 和 `bootstrap-example.properties` 作为参考。

启动前需要根据示例配置创建本地配置文件，例如：

```text
application.properties
bootstrap.properties
```

后端启动方式：

```bash
cd train
mvn clean install
```

然后分别启动这些 Spring Boot 应用：

```text
gateWay
train_member
business
batch
```

## vue_web 用户端前端

`vue_web` 是面向普通用户的前端项目，主要功能包括：

- 用户登录
- 乘车人管理
- 车票查询
- 下单购票
- 我的订单 / 我的车票

启动方式：

```bash
cd vue_web
npm install
npm run serve
```

默认启动端口：

```text
http://localhost:9000
```

真实环境配置没有上传，可参考：

```text
.env.dev.example
.env.prod.example
```

## vue_admin 管理端前端

`vue_admin` 是后台管理端项目，主要功能包括：

- 车站管理
- 车次管理
- 车厢管理
- 座位管理
- 每日车次 / 每日余票管理
- 订单管理
- 定时任务管理

启动方式：

```bash
cd vue_admin
npm install
npm run serve
```

默认启动端口：

```text
http://localhost:9001
```

真实环境配置没有上传，可参考：

```text
.env.dev.example
.env.prod.example
```

## 配置说明

本仓库不会上传真实配置、密码、环境变量和构建产物。常见忽略内容包括：

```text
node_modules/
dist/
target/
.env.dev
.env.prod
application.properties
bootstrap.properties
```

如果需要在本地运行，请根据 example 文件自行创建真实配置文件。