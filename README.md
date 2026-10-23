# rcs-v4-sdk使用方法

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
        <artifactId>rcs-v4-sdk</artifactId>
        <version>1.0.3</version>
    </dependency>
</dependencies>
```

## 写配置

```yml
rcs:
  base-url: https://192.168.2.240/rcs/rtas/		# rcs对接地址
  version: "4.3"								# rcs版本
  insecure-skip-verify: true  					# 开启跳过证书校验模式
  connect-timeout: 5s
  request-timeout: 30s
  api:
    enabled: false          					# 需要自带 REST 接口时改成 true
    base-path: /api/v1/agv
```

## 使用

```java
public class Test {

    private final RcsClient rcsClient;

    public TestController(RcsClient rcsClient) {
        this.rcsClient = rcsClient;
    }

    public void test() {
      	SubmitTaskRequest submitTaskRequest = new SubmitTaskRequest();
        submitTaskRequest.setTaskType("任务模板");
        submitTaskRequest.setTargetRoute(任务路由List);
        rcsClient.submitTask(request);
    }
}
```

