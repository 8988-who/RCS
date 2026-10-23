# rcs-v3-sdk使用方法

## 引依赖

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
        <version>1.0.4</version>
    </dependency>
</dependencies>
```

## 写配置

```yml
agv:
  base-url: http://192.168.2.34:8182/rcms/services/rest/hikRpcService   #rcs对接地址
```

## 使用

```java
public class Test {

    private final AgvClient agvClient;

    public TestController(AgvClient agvClient) {
        this.agvClient = agvClient;
    }

    public void test() {
        AgvCreateTaskDTO agvCreateTaskDTO = new AgvCreateTaskDTO();
        agvCreateTaskDTO.setTaskTyp("任务模板");
        agvCreateTaskDTO.setPositionCodePath(任务路由List);
        agvClient.createTask(agvCreateTaskDTO);
    }
}
```

