# rcs-v3-sdk 使用说明

AGV/RCS v3 低耦合 Java SDK，提供地图同步、货架绑定、任务创建/继续/取消/优先级和通用请求，不依赖 WMS 业务代码。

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
        <artifactId>agv-sdk</artifactId>
        <version>1.0.6</version>
    </dependency>
</dependencies>
```

## 2. 配置

```yaml
agv:
  base-url: http://192.168.2.34:8182/rcms/services/rest/hikRpcService   # AGV/RCS 对接地址
  map-code: MAP001                                                     # 地图简称，仅 syncMapDatas 使用
  connect-timeout: 5s
  request-timeout: 30s
  headers:                                                             # 可选，附加请求头
    Authorization: your-token
  api:
    enabled: false                                                     # 是否开启 jar 自带的 REST 接口
    base-path: /business/agv                                           # REST 接口路径前缀
```

说明：

- `base-url` 只需要写到 RCS 服务根路径，SDK 会自动拼接 `genAgvSchedulingTask` 等方法路径。
- `map-code` 只在 `syncMapDatas` 中作为 `mapShortName` 使用；只发任务时可以不配。
- v3 SDK 没有跳过 SSL 校验的开关，`base-url` 使用 HTTPS 时需要保证证书受 JVM 信任且域名匹配。

## 3. 快速开始

Spring Boot 项目直接注入 `AgvClient`：

```java
import com.zwznkj.rcs.v3.sdk.AgvClient;
import com.zwznkj.rcs.v3.sdk.AgvResult;
import com.zwznkj.rcs.v3.sdk.dto.AgvCreateTaskDTO;
import com.zwznkj.rcs.v3.sdk.dto.AgvPositionDTO;

import java.util.Arrays;

@Service
public class AgvTaskService {

    private final AgvClient agvClient;

    public AgvTaskService(AgvClient agvClient) {
        this.agvClient = agvClient;
    }

    public AgvResult<Void> createTask() {
        AgvCreateTaskDTO task = new AgvCreateTaskDTO();
        task.setTaskCode("TASK-001");
        task.setTaskTyp("TPL");
        task.setPriority("5");
        task.setAgvCode("AGV01");
        task.setPodCode("POD01");
        task.setPositionCodePath(Arrays.asList(
                new AgvPositionDTO("P1", "1"),
                new AgvPositionDTO("P2", "1")));

        return agvClient.createTask(task);
    }
}
```

非 Spring 项目可以手动创建：

```java
AgvClient agvClient = new DefaultAgvClient(
        AgvClientConfig.builder("http://192.168.2.34:8182/rcms/services/rest/hikRpcService")
                .mapCode("MAP001")
                .connectTimeout(Duration.ofSeconds(5))
                .requestTimeout(Duration.ofSeconds(30))
                .build());
```

## 4. 接口说明

`AgvClient` 提供以下方法：

| 方法 | 说明 |
|---|---|
| `createTask(AgvCreateTaskDTO)` | 创建任务 |
| `queryTaskStatus(AgvQueryTaskStatusDTO)` | 查询任务状态 |
| `cancelTask(AgvCancelTaskDTO)` | 取消任务 |
| `continueTask(AgvContinueTaskDTO)` | 继续任务 |
| `priorityTask(AgvPriorityTaskDTO)` | 调整任务优先级 |
| `bindShelf(AgvBindShelfDTO)` | 储位货架绑定/解绑 |
| `syncMapDatas(AgvSyncMapDTO)` | 地图位置信息同步 |
| `commonRequest(String, Map)` | 通用请求，按方法名透传 |

### 4.1 创建任务

```java
AgvCreateTaskDTO task = new AgvCreateTaskDTO();
task.setTaskCode("TASK-001");          // 可选，建议唯一
task.setTaskTyp("TPL");                // 必填，RCS 任务模板
task.setPriority("5");                 // 可选，为空不发送
task.setAgvCode("AGV01");              // 可选，为空由 RCS 分配
task.setPodCode("POD01");              // 可选，货架/料车编号
task.setPositionCodePath(Arrays.asList(
        new AgvPositionDTO("P1", "1"),
        new AgvPositionDTO("P2", "1"))); // 必填，至少一个

AgvResult<Void> result = agvClient.createTask(task);
```

字段说明：

| 字段 | 必填 | 说明 |
|---|---|---|
| `taskTyp` | 是 | 任务类型/模板编码，取值以 RCS 配置为准 |
| `positionCodePath` | 是 | 路径点位列表，顺序即执行顺序 |
| `taskCode` | 否 | 任务号，不传由 RCS 生成 |
| `priority` | 否 | 任务优先级，空字符串不会发送 |
| `agvCode` | 否 | 指定 AGV，空字符串不会发送 |
| `podCode` | 否 | 货架/料车编号，空字符串不会发送 |

`AgvPositionDTO.type` 的具体取值按 RCS 任务模板约定填写，例如取货点、放货点、起点、终点，以现场配置为准。

### 4.2 取消任务

```java
AgvCancelTaskDTO request = new AgvCancelTaskDTO();
request.setAgvTaskCodeCancel("TASK-001");   // 必填，对应创建时的 taskCode

AgvResult<Void> result = agvClient.cancelTask(request);
```

### 4.3 继续任务

```java
AgvContinueTaskDTO request = new AgvContinueTaskDTO();
request.setAgvTaskCode("TASK-001");         // 必填，对应 RCS 的 taskCode

AgvResult<Void> result = agvClient.continueTask(request);
```

### 4.4 调整任务优先级

```java
AgvPriorityTaskDTO request = new AgvPriorityTaskDTO();
request.setAgvTaskCodePriority("TASK-001");      // 必填，任务号
request.setAgvTaskLevelPriority("3");            // 必填，调整后的优先级

AgvResult<Void> result = agvClient.priorityTask(request);
```

### 4.5 储位货架绑定/解绑

```java
AgvBindShelfDTO request = new AgvBindShelfDTO();
request.setAgvCode("P1");        // 必填，储位/位置码，对应 RCS positionCode
request.setItemCarNo("POD01");   // 必填，货架编号，对应 RCS podCode
request.setIsBind("Y");          // 必填，Y=绑定，N=解绑

AgvResult<Void> result = agvClient.bindShelf(request);
```

`isEmptyShelf`、`onlineType`、`abnormalType`、`itemModelCode`、`itemQty` 为兼容旧接口保留，当前不参与 RCS 请求。

### 4.6 地图位置信息同步

```java
AgvSyncMapDTO request = new AgvSyncMapDTO();
request.setAgvAreaCode("04");        // 可选，库区编号
request.setAgvRoadwayCode("R01");    // 可选，巷道编号

AgvResult<List<AgvDictItem>> result = agvClient.syncMapDatas(request);
```

- `agvAreaCode` 和 `agvRoadwayCode` 至少传一个。
- 两个都不传时接口直接返回空列表。
- 同时传时以巷道编号为准。
- 返回的 `AgvDictItem` 包含 `label` 和 `value`。

### 4.7 通用请求

```java
Map<String, Object> params = new HashMap<>();
// 按业务需要放入参数

AgvResult<Object> result = agvClient.commonRequest("queryTaskStatus", params);
```

`methodName` 会直接拼到 `base-url` 后面并透传给 AGV 调度系统。

### 4.8 查询任务状态

按任务号查询，支持批量：

```java
AgvQueryTaskStatusDTO request = new AgvQueryTaskStatusDTO();
request.setTaskCodes(Arrays.asList("TASK-001", "TASK-002"));

AgvResult<List<AgvTaskStatusDTO>> result = agvClient.queryTaskStatus(request);
```

按 AGV 查询：

```java
AgvQueryTaskStatusDTO request = new AgvQueryTaskStatusDTO();
request.setAgvCode("AGV01");

AgvResult<List<AgvTaskStatusDTO>> result = agvClient.queryTaskStatus(request);
```

说明：

- `taskCodes` 与 `agvCode` 只能传其中之一。
- 批量查询只能使用 `taskCodes`。
- 两个字段都为空时接口返回参数错误。

返回的 `AgvTaskStatusDTO` 字段：

| 字段 | 说明 |
|---|---|
| `taskCode` | 任务单编号 |
| `taskStatus` | 1-已创建，2-正在执行，5-取消完成，9-已结束，10-被打断 |
| `agvCode` | AGV 编号，任务分配车后有值 |
| `taskTyp` | 任务类型 |

## 5. 可选 REST 接口

`agv.api.enabled=true` 后，jar 会自动注册以下接口，路径前缀由 `agv.api.base-path` 控制：

| 方法 | 路径 |
|---|---|
| POST | `/business/agv/syncMapDatas` |
| POST | `/business/agv/commonRequest/{methodName}` |
| POST | `/business/agv/bindShelf` |
| POST | `/business/agv/createTask` |
| POST | `/business/agv/queryTaskStatus` |
| POST | `/business/agv/continueTask` |
| POST | `/business/agv/cancelTask` |
| POST | `/business/agv/priorityTask` |

请求示例：

```json
// POST /business/agv/queryTaskStatus
{
  "taskCodes": ["TASK-001", "TASK-002"]
}
```

```json
// POST /business/agv/cancelTask
{
  "agvTaskCodeCancel": "TASK-001"
}
```

```json
// POST /business/agv/continueTask
{
  "agvTaskCode": "TASK-001"
}
```

```json
// POST /business/agv/priorityTask
{
  "agvTaskCodePriority": "TASK-001",
  "agvTaskLevelPriority": "3"
}
```

```json
// POST /business/agv/bindShelf
{
  "agvCode": "P1",
  "itemCarNo": "POD01",
  "isBind": "Y"
}
```

## 6. 返回结构与异常

所有接口返回 `AgvResult<T>`：

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {},
  "success": true
}
```

- `code=200`、`success=true` 表示成功。
- AGV 业务失败时返回 `code=500`，`msg` 为 AGV 返回的错误信息。
- 网络异常会返回 `code=500`，`msg` 以 `AGV接口请求失败:` 开头。

## 7. 常见问题

### 7.1 只发任务需要配 `map-code` 吗

不需要。`map-code` 只在 `syncMapDatas` 中使用。

### 7.2 创建任务时哪些字段可以为空

`priority`、`agvCode`、`podCode` 都可以为空，SDK 不会把空字符串发送给 RCS。`taskTyp` 和 `positionCodePath` 必填。

### 7.3 访问 HTTPS 报证书错误

v3 SDK 没有跳过证书校验的开关，需要保证：

- `base-url` 的域名与证书 SAN 一致；
- 服务端下发完整证书链；
- JVM 信任对应 CA。

## 8. 版本记录

| 版本 | 说明 |
|---|---|
| 1.0.0 | 初始版本，地图同步、绑定、任务创建/继续/取消/优先级、通用请求 |
| 1.0.1 | 修正创建任务起点/终点参数解析，新增自定义 `taskCode` |
| 1.0.2 | `priority`、`agvCode`、`podCode` 支持为空 |
| 1.0.3 | 包名迁移到 `com.zwznkj.rcs.v3.sdk`，自动装配改为无条件注册并给出配置提示 |
| 1.0.4 | 补充 DTO 字段注释并发布 sources jar |
| 1.0.5 | 失败时透传 AGV 真实错误并打印完整响应日志 |
| 1.0.6 | 新增 `queryTaskStatus` 查询任务状态接口 |
