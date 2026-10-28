# rcs-v4-sdk 使用说明

RCS v4 低耦合 Java SDK，封装任务下发、任务取消、任务继续、货架绑定/解绑和通用请求，不依赖 WMS 业务代码。

## 环境要求

- JDK 17
- Spring Boot 2.x / 3.x（可选，仅自动装配和自带 REST 接口需要）

## 1. 引入依赖

```xml
<repositories>
    <repository>
        <id>gitlab-maven</id>
        <url>https://zwznkj.net:913/api/v4/projects/3/packages/maven</url>
    </repository>
</repositories>

<dependencies>
    <dependency>
        <groupId>com.wms.agv</groupId>
        <artifactId>rcs-v4-sdk</artifactId>
        <version>1.0.3</version>
    </dependency>
</dependencies>
```

## 2. 配置

```yaml
rcs:
  base-url: https://192.168.2.240/rcs/rtas/   # RCS 对接地址
  version: "4.3"                              # RCS 协议版本，对应 X-lr-version
  insecure-skip-verify: false                 # 是否跳过 SSL 证书/主机名校验，仅测试环境使用
  connect-timeout: 5s
  request-timeout: 30s
  headers:                                    # 可选，附加请求头
    Authorization: your-token
  api:
    enabled: false                            # 是否开启 jar 自带的 REST 接口
    base-path: /api/v1/agv                    # REST 接口路径前缀
```

说明：

- `base-url` 只需要写到 RCS 服务根路径，SDK 会自动拼接 `api/robot/controller/...`。
- 如果 RCS 使用自签证书或证书域名与访问地址不一致，测试环境可设置 `insecure-skip-verify: true`。生产环境应使用受信任的证书。
- 开启 `insecure-skip-verify` 后，SDK 会打印一条 WARN 日志。

## 3. 快速开始

Spring Boot 项目直接注入 `RcsClient`：

```java
import com.zwznkj.rcs.v4.sdk.RcsClient;
import com.zwznkj.rcs.v4.sdk.RcsResult;
import com.zwznkj.rcs.v4.sdk.dto.RouteNode;
import com.zwznkj.rcs.v4.sdk.dto.SubmitTaskRequest;

import java.util.Arrays;

@Service
public class RcsTaskService {

    private final RcsClient rcsClient;

    public RcsTaskService(RcsClient rcsClient) {
        this.rcsClient = rcsClient;
    }

    public RcsResult<Object> submitTask() {
        SubmitTaskRequest request = new SubmitTaskRequest();
        request.setTaskType("PF-LMR-COMMON");
        request.setRobotTaskCode("TASK-001");
        request.setTargetRoute(Arrays.asList(
                new RouteNode("SITE", "P1"),
                new RouteNode("SITE", "P2")));

        return rcsClient.submitTask(request);
    }
}
```

非 Spring 项目可以手动创建：

```java
RcsClient rcsClient = new DefaultRcsClient(
        RcsClientConfig.builder("https://192.168.2.240/rcs/rtas/")
                .version("4.3")
                .insecureSkipVerify(true)
                .build());
```

## 4. 接口说明

`RcsClient` 提供以下方法：

| 方法 | 说明 |
|---|---|
| `submitTask(SubmitTaskRequest)` | 任务下发 |
| `cancelTask(CancelTaskRequest)` | 任务取消 |
| `continueTask(ContinueTaskRequest)` | 任务继续执行 |
| `bindCarrier(RackBindingRequest)` | 货架（载具）与站点绑定 |
| `unbindCarrier(RackUnBindingRequest)` | 货架（载具）解绑 |
| `commonRequest(RcsApi, Map)` | 按枚举调用 RCS 接口 |
| `commonRequest(String, Map)` | 按接口编码调用 RCS 接口 |

### 4.1 任务下发

```java
SubmitTaskRequest request = new SubmitTaskRequest();
request.setTaskType("PF-LMR-COMMON");          // 必填，RCS 任务模板
request.setRobotTaskCode("TASK-001");          // 可选，建议唯一
request.setRobotType("ROBOTS");                // 可选，默认 ROBOTS
request.setRobotCode(Arrays.asList("ROBOT-01")); // 可选，不传由 RCS 分配
request.setTargetRoute(Arrays.asList(
        new RouteNode("SITE", "P1"),
        new RouteNode("SITE", "P2")));          // 必填，至少一个

RcsResult<Object> result = rcsClient.submitTask(request);
```

字段说明：

| 字段 | 必填 | 说明 |
|---|---|---|
| `taskType` | 是 | 任务模板名，取值以 RCS 配置为准 |
| `targetRoute` | 是 | 路径节点列表，顺序即执行顺序 |
| `robotType` | 否 | 机器人类型，默认 `ROBOTS` |
| `robotCode` | 否 | 指定机器人编码，支持 `[]`、单个字符串、空字符串；为空时不发送 |
| `robotTaskCode` | 否 | 任务单号，建议传唯一值，便于取消/继续/追踪 |

`RouteNode.type` 常见取值：`ZONE`、`SITE`、`STORAGE`、`MAT_LABEL`、`CARRIER`、`STACK`、`STACK_LABEL`、`CHANNEL`、`CARRIER_TYPE`、`BIN_TYPE`、`AREA_STATION`、`MIX_CONDITION`、`PILE_COUNT`、`EQPT`、`PTL_WALL`、`DEGREE`、`MULTI_BIN_GROUP`。具体以现场 RCS 版本为准。

### 4.2 任务取消

```java
CancelTaskRequest request = new CancelTaskRequest();
request.setRobotTaskCode("TASK-001");   // 必填，对应下发时的 robotTaskCode
request.setCancelType("DROP");          // 可选，默认 DROP

RcsResult<Object> result = rcsClient.cancelTask(request);
```

### 4.3 任务继续

```java
ContinueTaskRequest request = new ContinueTaskRequest();
request.setTriggerType("TASK");         // 必填：SITE / CARRIER / ROBOT / TASK
request.setTriggerCode("TASK-001");     // 必填，与 triggerType 对应

RcsResult<Object> result = rcsClient.continueTask(request);
```

`triggerType` 说明：

| 取值 | triggerCode 含义 |
|---|---|
| `SITE` | 站点编号 |
| `CARRIER` | 载具/货架编号 |
| `ROBOT` | 车号 |
| `TASK` | 任务链编号 |

### 4.4 货架绑定

```java
RackBindingRequest request = new RackBindingRequest();
request.setCarrierCode("POD01");   // 必填，货架编码
request.setSiteCode("P1");         // 必填，储位地标码

RcsResult<Object> result = rcsClient.bindCarrier(request);
```

### 4.5 货架解绑

```java
RackUnBindingRequest request = new RackUnBindingRequest();
request.setCarrierCode("POD01");   // 必填，货架编码

RcsResult<Object> result = rcsClient.unbindCarrier(request);
```

### 4.6 通用请求

```java
Map<String, Object> params = new HashMap<>();
// 按业务需要放入 RCS 参数

RcsResult<Object> result = rcsClient.commonRequest(RcsApi.SUBMIT_TASK, params);
// 也可以直接传接口编码
RcsResult<Object> result2 = rcsClient.commonRequest("AGV_submitTask", params);
```

已注册的接口编码：

| 枚举 | 接口编码 | 路径 |
|---|---|---|
| `SUBMIT_TASK` | `AGV_submitTask` | `api/robot/controller/task/submit` |
| `CANCEL_TASK` | `AGV_cancelTask` | `api/robot/controller/task/cancel` |
| `CONTINUE_TASK` | `AGV_continueTask` | `api/robot/controller/task/extend/continue` |
| `BIND_CARRIER` | `AGV_bindCarrier` | `api/robot/controller/carrier/bind` |
| `UNBIND_CARRIER` | `AGV_unbindCarrier` | `api/robot/controller/carrier/unbind` |

## 5. 可选 REST 接口

`rcs.api.enabled=true` 后，jar 会自动注册以下接口，路径前缀由 `rcs.api.base-path` 控制：

| 方法 | 路径 |
|---|---|
| POST | `/api/v1/agv/commonRequest/{methodName}` |
| POST | `/api/v1/agv/task/submit` |
| POST | `/api/v1/agv/task/cancel` |
| POST | `/api/v1/agv/task/continue` |
| POST | `/api/v1/agv/rack/bind` |
| POST | `/api/v1/agv/rack/unbind` |

请求示例：

```json
// POST /api/v1/agv/task/cancel
{
  "robotTaskCode": "TASK-001",
  "cancelType": "DROP"
}
```

```json
// POST /api/v1/agv/task/continue
{
  "triggerType": "TASK",
  "triggerCode": "TASK-001"
}
```

```json
// POST /api/v1/agv/rack/bind
{
  "carrierCode": "POD01",
  "siteCode": "P1"
}
```

## 6. 返回结构与异常

所有接口返回 `RcsResult<T>`：

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {},
  "success": true
}
```

- `code=200`、`success=true` 表示成功。
- RCS 业务失败时返回 `code=500`，`msg` 为 RCS 返回的错误信息。
- 网络异常、HTTP 4xx/5xx 会抛出 `RcsException`。
- RCS 业务失败时 SDK 会打印多行 ERROR 日志，包含 `code`、`message` 和原始 `response`。

## 7. 常见问题

### 7.1 访问 IP 报 PKIX / 主机名不匹配

RCS 证书通常签发给域名，直接用 IP 访问会校验失败。测试环境可以：

```yaml
rcs:
  base-url: https://192.168.2.240/rcs/rtas/
  insecure-skip-verify: true
```

生产环境建议让 RCS 使用受信任证书，并保证访问地址与证书域名一致，然后关闭该开关。

### 7.2 nginx 返回 405 Not Allowed

确认 `base-url` 指向的是 RCS 服务，而不是 nginx 的跳转页。例如 `https://zwznkj.net/rcs/rtas/` 可能只是跳转页，真实 RCS 入口是 `https://192.168.2.240/rcs/rtas/`。

### 7.3 `robotCode` 传空字符串报 JSON 解析错误

SDK 已兼容 `""`、单个字符串和数组三种写法，空字符串会按空列表处理，不会发送给 RCS。

## 8. 版本记录

| 版本 | 说明 |
|---|---|
| 1.0.0 | 初始版本，任务下发/取消/继续、货架绑定/解绑、通用请求 |
| 1.0.1 | 兼容 `robotCode` 空字符串、单值、数组 |
| 1.0.2 | 新增 `insecure-skip-verify`，支持内网自签/域名不匹配证书 |
| 1.0.3 | RCS 错误日志改为多行输出 |
