## 配置优先级
### 配置文件优先级
- 三类配置文件的优先级：
properties>yml>yaml 
### 其他配置方法
- Java系统属性
  -D前缀
- 命令行参数
  --key=value形式
- 如何操作?
  - 在IDEA中可以设置
  - 在运行jar包时可以设置
    `java [options] -jar <jar 文件> [args...]`
    系统属性在[options]位置配置
    命令行参数在[args]位置配置
    示例：
    `java -Dserver.port=9000 -jar springboot-web-config-0.0.1-SNAPSHOT.jar --server.port=10010`
- 优先级
  命令行参数>Java系统属性
### 配置优先级
Java系统属性>配置文件
## Bean对象
### 作用域
- 作用域
  | 作用域 | 说明 |
  | ---- | ---- |
  | singleton | 容器内同名称的 bean 只有一个实例（单例）（默认） |
  | prototype | 每次使用该 bean 时会创建新的实例（非单例/多例） |
  | request | 每个请求范围内会创建新的实例（web环境中，了解） |
  | session | 每个会话范围内会创建新的实例（web环境中，了解） |
  | application | 每个应用范围内会创建新的实例（web环境中，了解） |
- 解释
  默认情况下，自动注入的对象都是同一个
- 修改方法
  Bean类型上加上注解@Scope("prototype")
- 什么时候用单例，什么时候用多例
  当Bean类型对象需要存储数据时要多例，不然多个对象都会用到同一个对象的同一份空间
### Lazy注解
对Bean类型加上@Lazy注解
就不会是在被定义注入时创建，而是被注入的变量被使用时才创建
### 使用第三方类作为Bean对象
- 如果第三方类里没有声明为Bean
  - 对于第三方类，无法修改其文件
  - 需要在**启动类**中定义
    定义一个方法，其返回类型是想交给IOC管理的第三方类。
    函数返回这个第三方类的对象
    函数上加上注解@Bean
    ```java
    @Bean // 将方法返回值交给IOC容器管理，成为IOC容器的bean对象
    public AliyunOSSOperator aliyunOSSOperator(AliyunOSSProperties ossProperties) {
        return new AliyunOSSOperator(ossProperties);
    }
    ```
    如果该类需要一个其他类实例作为参数
    IOC会自动查找并注入(需要是Bean类型)
  - Bean对象名字
    就是方法名
- 如果声明了
  其实还是无法注入，应为可能不在扫描范围
  可以显示声明扫描
  ```java
  @ComponentScan(basePackages = {"com.example", "com.itheima"})
  @SpringBootApplication //具备组件扫描功能，但是默认扫描的是启动类所在包及其子包
  ```
  **启动显式扫描后,默认扫描就失效了,需要在显式扫描中加上**
### 注入条件
@Conditional
- 作用：按照一定的条件进行判断，在满足给定条件后才会注册对应的bean对象到Spring IOC容器中。
- 位置：方法、类
- @Conditional 本身是一个父注解，派生出大量的子注解：
  - @ConditionalOnClass：判断环境中是否有对应字节码文件，才注册bean到IOC容器。
  - @ConditionalOnMissingBean：判断环境中没有对应的bean（类型 或 名称），才注册bean到IOC容器。
  - @ConditionalOnProperty：判断配置文件中有对应属性和值，才注册bean到IOC容器。
## SpringBoot启动依赖与自动配置
### 启动依赖
有些依赖命名为spring-xx-xx-starter
本质上它只是包含了针对某某类型项目的依赖
利用依赖传递的方式，导入起步依赖，就有了所有需要的依赖
- 自定义starter
  - 需求：自定义aliyun-oss-spring-boot-starter，完成阿里云OSS操作工具类 AliyunOSSOperator 的自动配置。
  - 目标：引入起步依赖引入之后，要想使用阿里云OSS，注入 AliyunOSSOperator 直接使用即可。
  - 步骤：
    1. 创建aliyun-oss-spring-boot-starter模块(只留一个pom就好,也只额外导入aliyun-oss-spring-boot-autoconfigure就好)
    2. 创建aliyun-oss-spring-boot-autoconfigure模块，在starter中引入该模块
    3. 在aliyun-oss-spring-boot-autoconfigure模块中的定义自动配置功能，并定义自动配置文件 META-INF/spring/xxxx.imports
  >感觉记不住,要用的时候再学吧
  ### 自动配置
  - SpringBoot的自动配置就是当spring项目启动后，一些配置类、bean对象就自动存入到了IOC容器中，不需要我们手动去声明，从而简化了开发，省去了繁琐的配置操作。
- 比如
  Google的Gson类
  已经有实例在IOC容器里，不需要自己配置
  可以直接注入使用
- 实现自动配置
  - @Import导入。@Import导入的类会被Spring加载到IOC容器中，导入形式主要有以下几种：
    1. 导入 普通类
    2. 导入 配置类（配置类里包含的Bean对象都会被注入到IOC容器）
    3. 导入 ImportSelector 接口实现类
      示例：
      接口实现类(实现接口ImportSelector)
      ```java
      public class MyImportSelector implements ImportSelector {
          public String[] selectImports(AnnotationMetadata importingClassMetadata) {
              return new String[]{"com.example.HeaderConfig"};
          }
      }
      ```
      ```
      @Import(MyImportSelector.class)
      ```
      在字符串数组中添加需要导入的类就好,本质上是批量使用@Import
  - 使用第三方提供的注解
    包的创造者自己更清楚哪些类需要自动导入
    他会提供一个注解,一般是@Enable....
    在需要注入的类上加上该注解,相关类就自动导入IOC了
