# pipeline

Jenkins发布脚本

### 安装 插件
ansible、SSH Pipeline Steps、mask-passwords、Timestamper、HTTP Request、user build vars
Conditional BuildStep、SonarQube Scanner for Jenkins

### 配置凭证
gitlab(username + password)
nexus(username + password)

### Config file
dev-k8s-config

Dockerfile
```dockerfile
FROM registry.cn-shanghai.aliyuncs.com/mmblue/jdk:8u212-alpine
MAINTAINER ops@fengjing.com
ARG JAR_PATH
ARG JAR_NAME=app
ENV TZ Asia/Shanghai
ENV JAR_NAME=$JAR_NAME
ENV JAVA_OPTS="-Duser.timezone=Asia/Shanghai -Djava.security.egd=file:/dev/./urandom"
ADD $JAR_PATH /$JAR_NAME.jar
EXPOSE 8080 9991
CMD ["/sbin/tini", "--", "/bin/sh", "-c", "java $JAVA_OPTS -jar /$JAR_NAME.jar"]
```

maven-global-settings
```xml

```