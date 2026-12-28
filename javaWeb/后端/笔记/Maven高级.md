### 模块分离
- 可以把某一类的类,比如pojo,utils封装成一个包,通过依赖的方式导入
- 但是所需的包要和原来一致
- 结构示例
  ![alt text](image-18.png)
### 自定义变量
- 示例
  把版本号放属性里设置,这样修改对应依赖的版本号时就方便一点
  定义
  ```xml
  <properties>
    <lombok.version>1.18.30</lombok.version>
    <jjwt.version>0.9.1</jjwt.version>
  </properties>
  ```
  引用,用${}
  ```xml
  <dependencies>
      <dependency>
          <groupId>org.projectlombok</groupId>
          <artifactId>lombok</artifactId>
          <version>${lombok.version}</version>
      </dependency>
  </dependencies>
  ```
### 继承
- 继承关系实现
  1. 创建maven模块tlias-parent，该工程为父工程，设置打包方式pom（默认jar）。
  2. 在子工程的pom.xml文件中，配置继承关系。
  3. 在父工程中配置各个工程共有的依赖（子工程会自动继承父工程的依赖）。
- 示例
  ```xml
  <!--父工程-->
  <parent>
      <groupId>com.itheima</groupId>
      <artifactId>tlias-parent</artifactId>
      <version>1.0-SNAPSHOT</version>
      <relativePath>../tlias-parent/pom.xml</relativePath>
  </parent>
  ```
  `<relativePath>../tlias-parent/pom.xml</relativePath>`配置父工程xml相对子工程xml的位置
  `<groupId>com.itheima</groupId>`子工程也会继承这个组织名称
- 只允许单继承
  不能同时继承两个父工程
  所以需要把Lombok之类放在父工程里
- 版本管理
  可以在父工程中定义`<dependencyManagement></dependencyManagement>`来实现依赖的版本管理
  就可以统一管理各模块使用的依赖版本
  示例
  父工程:
  ```xml
  <dependencyManagement>
    <dependencies>
        <!--JWT令牌-->
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt</artifactId>
            <version>0.9.1</version>
        </dependency>
    </dependencies>
  </dependencyManagement>
  ```
  子工程:
  ```xml
  <dependencies>
    <dependency>
        <groupId>io.jsonwebtoken</groupId>
        <artifactId>jjwt</artifactId>
    </dependency>
  </dependencies>
  ```
  **子工程仍需导入该依赖,但是不需要写版本号了**
### 聚合
- 问题
  将项目拆分为多个工程包后
  对主工程执行打包时，会报错，会显示没有自己建的其他工程包
  这时需要把依赖的其他工程包先打包到本地仓库
  但是这样做太麻烦而且要按顺序
- 聚合工程
  - 聚合
  将多个模块组织成一个整体，同时进行项目的构建。
  - 聚合工程
  一个不具有业务功能的 “空” 工程（有且仅有一个 pom 文件）
  - 作用
  快速构建项目（无需根据依赖关系手动构建，直接在聚合工程上构建即可）
- 实现
  maven 中可以通过 `<modules>` 设置当前聚合工程所包含的子模块名称
  ```xml
  <!--聚合-->
  <modules>
      <module>../tlias-pojo</module>
      <module>../tlias-utils</module>
      <module>../tlias-web-management</module>
  </modules>
  ```
- 一般会把父工程加上聚合工程的作用
  然后在操作父工程的生命周期就好
  Maven会自动处理依赖关系
### 私服（远程仓库）
- 设置访问的用户名密码
  settings.xml 中的 servers 中配置
  ```xml
  <server>
    <id>maven-releases</id>
    <username>admin</username>
    <password>admin</password>
  </server>
  <server>
      <id>maven-snapshots</id>
      <username>admin</username>
      <password>admin</password>
  </server>
  ```
  两个仓库,一个releases版本,一个snapshots版本(快照,不稳定)
  
- 配置pom文件的上传地址
  ```xml
  <distributionManagement>
    <repository>
        <id>maven-releases</id>
        <url>http://192.168.150.101:8081/repository/maven-releases/</url>
    </repository>
    <snapshotRepository>
        <id>maven-snapshots</id>
        <url>http://192.168.150.101:8081/repository/maven-snapshots/</url>
    </snapshotRepository>
  </distributionManagement>
  ```
  id里引用对应的配置里的用户名密码
  url是私服地址
- 配置成下载仓库
  配置镜像地址
  ```xml
  <mirror>
      <id>maven-public</id>
      <mirrorOf>*</mirrorOf>
      <url>http://192.168.150.101:8081/repository/maven-public/</url>
  </mirror>
  ```
  配置镜像属性
  ```xml
  <profile>
    <id>allow-snapshots</id>
    <activation>
        <activeByDefault>true</activeByDefault>
    </activation>
    <repositories>
        <repository>
            <id>maven-public</id>
            <url>http://192.168.150.101:8081/repository/maven-public/</url>
            <releases>
                <enabled>true</enabled>
            </releases>
            <snapshots>
                <enabled>true</enabled>
            </snapshots>
        </repository>
    </repositories>
  </profile>
  ```
  默认不允许快照
  所以需要手动允许
  ```xml
  <snapshots>
    <enabled>true</enabled>
  </snapshots>
  ```
