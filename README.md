# pipeline

Jenkins发布脚本

### 安装 插件
ansible、SSH Pipeline Steps、mask-passwords、Timestamper、HTTP Request、user build vars、
Conditional BuildStep、SonarQube Scanner for Jenkins、Git Parameter

### 配置凭证
- gitlab(username + password)
- nexus(username + password)
- dev-kubeconfig(Secret file)

### Config file

ID: Dockerfile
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

ID: maven-global-settings
```xml
<?xml version="1.0" encoding="UTF-8"?>

<settings xmlns="http://maven.apache.org/SETTINGS/1.0.0"
          xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
          xsi:schemaLocation="http://maven.apache.org/SETTINGS/1.0.0 http://maven.apache.org/xsd/settings-1.0.0.xsd">
  <!-- localRepository
   | The path to the local repository maven will use to store artifacts.
   | Default: ${user.home}/.m2/repository
  <localRepository>/path/to/local/repo</localRepository>
  -->

  <!-- interactiveMode
   | This will determine whether maven prompts you when it needs input. If set to false,
   | maven will use a sensible default value, perhaps based on some other setting, for
   | the parameter in question.
   |
   | Default: true
  <interactiveMode>true</interactiveMode>
  -->

  <!-- offline
   | Determines whether maven should attempt to connect to the network when executing a build.
   | This will have an effect on artifact downloads, artifact deployment, and others.
   |
   | Default: false
  <offline>false</offline>
  -->

  <pluginGroups>
    <!-- pluginGroup
     | Specifies a further group identifier to use for plugin lookup.
    <pluginGroup>com.your.plugins</pluginGroup>
    -->
  </pluginGroups>

  <!-- proxies
   | This is a list of proxies which can be used on this machine to connect to the network.
   | Unless otherwise specified (by system property or command-line switch), the first proxy
   | specification in this list marked as active will be used.
   |-->
  <proxies>
    <!-- proxy
     | Specification for one proxy, to be used in connecting to the network.
     |
    <proxy>
      <id>optional</id>
      <active>true</active>
      <protocol>http</protocol>
      <username>proxyuser</username>
      <password>proxypass</password>
      <host>proxy.host.net</host>
      <port>80</port>
      <nonProxyHosts>local.net|some.host.com</nonProxyHosts>
    </proxy>
    -->
  </proxies>

  <servers>

    <server>
      <id>releases</id>
      <username>admin</username>
      <password>admin123</password>
    </server>

    <server>
      <id>snapshots</id>
      <username>admin</username>
      <password>admin123</password>
    </server>

    <server>
        <id>rdc-releases</id>
        <username></username>
        <password>)yyP)MAeQl]d</password>
    </server>
    <server>
        <id>rdc-snapshots</id>
        <username></username>
        <password></password>
    </server>

    <server>
      <id>nexus-releases</id>
      <username>admin</username>
      <password>admin123</password>
    </server>

    <server>
      <id>nexus-snapshots</id>
      <username>admin</username>
      <password>admin123</password>
    </server>

  </servers>


  <mirrors>
    <mirror>
        <id>mirror</id>
        <mirrorOf>central,jcenter,!rdc-releases,!rdc-snapshots</mirrorOf>
        <name>mirror</name>
        <url>https://maven.aliyun.com/nexus/content/groups/public</url>
    </mirror>

</mirrors>

<profiles>
    <profile>
        <id>rdc</id>
        <properties>
            <altReleaseDeploymentRepository>
                rdc-releases::default::https://packages.aliyun.com/maven/repository/2053152-release-OHaDJ5/
            </altReleaseDeploymentRepository>
            <altSnapshotDeploymentRepository>
                rdc-snapshots::default::https://packages.aliyun.com/maven/repository/2053152-snapshot-SJzCpU/
            </altSnapshotDeploymentRepository>
        </properties>
        <repositories>
            <repository>
                <id>central</id>
                <url>https://maven.aliyun.com/nexus/content/groups/public</url>
                <releases>
                    <enabled>true</enabled>
                </releases>
                <snapshots>
                    <enabled>false</enabled>
                </snapshots>
            </repository>
            <repository>
                <id>snapshots</id>
                <url>https://maven.aliyun.com/nexus/content/groups/public</url>
                <releases>
                    <enabled>false</enabled>
                </releases>
                <snapshots>
                    <enabled>true</enabled>
                </snapshots>
            </repository>
            <repository>
                <id>rdc-releases</id>
                <url>https://packages.aliyun.com/maven/repository/2053152-release-OHaDJ5/</url>
                <releases>
                    <enabled>true</enabled>
                </releases>
                <snapshots>
                    <enabled>false</enabled>
                </snapshots>
            </repository>
            <repository>
                <id>rdc-snapshots</id>
                <url>https://packages.aliyun.com/maven/repository/2053152-snapshot-SJzCpU/</url>
                <releases>
                    <enabled>false</enabled>
                </releases>
                <snapshots>
                    <enabled>true</enabled>
                </snapshots>
            </repository>
        </repositories>
        <pluginRepositories>
            <pluginRepository>
                <id>central</id>
                <url>https://maven.aliyun.com/nexus/content/groups/public</url>
                <releases>
                    <enabled>true</enabled>
                </releases>
                <snapshots>
                    <enabled>false</enabled>
                </snapshots>
            </pluginRepository>
            <pluginRepository>
                <id>snapshots</id>
                <url>https://maven.aliyun.com/nexus/content/groups/public</url>
                <releases>
                    <enabled>false</enabled>
                </releases>
                <snapshots>
                    <enabled>true</enabled>
                </snapshots>
            </pluginRepository>
            <pluginRepository>
                <id>rdc-releases</id>
                <url>https://packages.aliyun.com/maven/repository/2053152-release-OHaDJ5/</url>
                <releases>
                    <enabled>true</enabled>
                </releases>
                <snapshots>
                    <enabled>false</enabled>
                </snapshots>
            </pluginRepository>
            <pluginRepository>
                <id>rdc-snapshots</id>
                <url>https://packages.aliyun.com/maven/repository/2053152-snapshot-SJzCpU/</url>
                <releases>
                    <enabled>false</enabled>
                </releases>
                <snapshots>
                    <enabled>true</enabled>
                </snapshots>
            </pluginRepository>
        </pluginRepositories>
    </profile>
</profiles>
<activeProfiles>
    <activeProfile>rdc</activeProfile>
</activeProfiles>

</settings>
```