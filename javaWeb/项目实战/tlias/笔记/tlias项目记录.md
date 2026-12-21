# 概述
## 说明
只记录新东西
## 项目框架
- springBoot框架
- maven包管理
- 三层解耦合
# 部门管理
## 开始时
### 要导入两依赖
```xml
		<dependency>
        <groupId>mysql</groupId>
        <artifactId>mysql-connector-java</artifactId>
        <version>8.0.33</version>
    </dependency>

		<dependency>
				<groupId>org.mybatis.spring.boot</groupId>
				<artifactId>mybatis-spring-boot-starter</artifactId>
				<version>4.0.1</version>
		</dependency>
```
### 数据库
tlias,里面是部门管理信息
### pojo
- 定义两个类Result(封装返回数据)和Dept(封装部门信息)
### mapper层
- 在mybatis里DAO层叫mapper层,这部分负责获取数据
- 一个接口findAll(),负责从数据库中按更新时间倒叙检索部门所有信息,因为直接在接口上加上@SELECT()注解就能实现,所以没有再建实现类
- 返回是`List<Dept>`
### service层
- 一个接口,一个实现类,都有findAll方法
- 使用bean注入,调用mapper层的方法
- 目前只是调用mapper层方法,把返回值返回
### controller层
- 定义访问路径/depts
- 指定GET方法
- 用Result封装findAll的结果并返回
### 测试 
- 启动
- 使用软件Apifox访问指定路径(端口使用默认的8080)
- 返回结果
  ```json
  {
    "code": 1,
    "data": [
        {
            "id": 3,
            "name": "咨询部",
            "createTime": null,
            "updateTime": null
        },
        ...  
    ]
    "msg": "success"
  }
  ```
### 结果
发现createTime和updateTime的返回结果有问题,不应该是null的
## 处理结果封装
### 上一步的问题原因
- Dept类型里的更新日期的元素叫updateTime,而数据库返回的更新日期,其属性名是update_time...(与类型无关,与字段名有关)
- 于是自动构造时Dept里的updateTime没有接受到值
### 处理方法
- 使用注解@Results手动映射
  - 示例
    ```java
    @Results({
      @Result(column = "create_time",property = "createTime"),
      @Result(column = "update_time",property = "updateTime")
    })
    ```
    这样就知道接受到的create_time的值要赋给Dpte实例里的createTime元素
  - 注解位置
    放在@Select上面
- 取别名
  SQL本身有的功能,通过取别名的方式,返回的数据表的列名可以是其他的
  和手动映射等价:
  ```java
  @Select("SELECT id,name,create_time createTime,update_time updateTime  FROM dept ORDER BY update_time DESC;")
  ```
- 开启驼峰命名映射功能
  在yml配置文件中
  ```yml
  mybatis:
    configuration:
      map-underscore-to-camel-case: true

  ```
  这样create_time就会自动映射到createTime
## 前端部分
### 使用前端服务器nginx
从资料里下载的，已经内置了需要的资源
### nginx的反向代理
- 代理服务器
  - 前端访问代理服务器，代理服务器再访问后端服务器
    这样后端的路径结构之类的就隐藏了
  - 如果后端服务器有多台可用
    代理服务器还会做负载均衡，把请求分摊到不同的后端服务器
- 代理转发配置
  在文件nginx.conf里
  例:
  ![alt text](image.png)
  用的是正则表达式
  大致意思是,只匹配以xxx开头的请求
  把其中的实际要访问的后端服务器的路径用$锚定,然后把整个链接重写为锚定的路径
  然后,把路径交给实际后端服务器处理
## 增删改接口实现
### 根据id删除部门
- 使用@DeleteMapping("/depts")指定删除方法
- 传参方法 
  - 使用HttpServletRequest类型变量，取参数名
    - 这样访问该路径时就会自动把请求信息传入变量
    - 使用getParameter("id")方法获取id信息，是通过键值的方式，所以里面放参数"id"
    - 示例
      ```java
      @DeleteMapping("/depts")
      public Result delete(HttpServletRequest request){
        String idStr = request.getParameter("id");
        int id = Integer.parseInt(idStr);
        return Result.success();
      }
      ```
  - 使用@RequestParam()注解
    - 直接在形参前面加上这个注解,里面填需要取的哪个键对应的值就好,然后请求参数就会绑定到形参,类型转换是自动的
    - 示例
      ```java
      @DeleteMapping("/depts")
      public Result delete(@RequestParam("id")Integer deptId){

        return Result.success();
      }
      ```
      等价方法一
      这个方法更常用,也更方便
    - 注意
      - @RequestParam(value = "id",required = false)
        - 它还可以传递一个参数required,类型是boolen类型,为true时表示前端请求参数里必须要有id,否则报错
        - required默认是true
  - 省略@RequestParam()注解
    - 其实只要形参名和前端请求参数名一致就可以使用了,转换也是自动的
    - 示例
      ```java
      @DeleteMapping("/depts")
      public Result delete(Integer id){

        return Result.success();
      }
    }
      ```
- 返回 Result类型
### 增加部门
- 前端发送的是POST请求，传递的参数是json格式
  - 用类对象封装
  - 目前json里只有部门名称
- 封装参数
  使用@RequestBody注解，加在函数形参前面，形参名应当和json里的key名一致
  示例
  ```json
  @PostMapping("/depts")
  public Result add(@RequestBody Dept dept){
    return Result.success();
  }
  ```
- 测试
  使用apifox
  POST方法,在body里添加json
- 补全部门信息
  因为传进来的只有名字,创建时间和更新时间要自己补全
  在service层补全
- 使用类型的SQL语句
  示例
  ```java
  @Insert("INSERT INTO dept(name,create_time,update_time) values(#{name},#{createTime},#{updateTime})")
  public void insert(Dept dept);
  ```
  直接用属性名就好
  因为本身SQL插入语句values后面就是跟值,所以不需要类型属性名和表列名一致
  要用上占位符,只要求占位符里的名字和类型里的属性名一致就好
### 修改部门
- 只修改名称和更新时间
- 分为两步
  查询回显->提交修改
  - 点击编辑按钮时查询到部门名称并显示出来
  - 修改名称并提交
#### 根据id查询部门
- **获取路径参数**
  - 可以在GetMapping里显式指定路径"/depts/{id}"
    - 但是用大括号括起来
    - 这样请求发送的如http://xxx/depts/1,其中的1就被接收了
    >和查询参数不一样
  - 然后需要在函数形参前面加上注解@PathVariable("id")
  - 示例
    ```java
    @GetMapping("/depts/{idTest}")
    public Result getInfo(@PathVariable("idTest") Integer deptId){
      Dept dept = deptService.getInfo(deptId);
      return Result.success(dept);
    }
    ```
    {}里的是变量名,任取
    可以简化
    ```java
    @GetMapping("/depts/{idTest}")
    public Result getInfo(@PathVariable Integer idTest){
      Dept dept = deptService.getInfo(idTest);
      return Result.success(dept);
    }
    ```
    当路径变量名和形参名一致,就可以省略注解里的指定
#### 根据id更新信息
- PUT方法
  在请求体中传递json
  json里只有name和id字段
- controller层用类接收json
- service层设置更新时间
- mapper层更新
  注意,名字有唯一约束,不能把名字改成其他部门的命中
### 提取公共路径
- 可以发现其实各个控制层方法都是在"/depts"基础上的
- 于是可以在整个类方法前,RestController注解前,加上注解@RequestMapping("/depts")
  类方法注解里的这个前缀就可以删去了
## 日志技术
### 面向接口
- 使用slf4j提供的接口
- 可以使用logback提供的具体实现
### 依赖导入
- maven依赖传递会自动导入SpringBoot需要的这些个日志依赖
### Logger对象
- 使用slf4j的
- 示例

  ```java
  public class LogTest{
    private static final Logger log = LoggerFactory.getLogger(LogTest.class);
    ...
  }
  ```
  然后就可以在后续方法里面调用log的方法了
  见项目测试里的LogTest
- 方法
  - debug()
  - info()
  
  里面填字符串就好,时间会自动补上

- 简化
  `private static final Logger log = LoggerFactory.getLogger(LogTest.class);`
  在每个类里基本上是这样配置,除了类名要改
  于是有一个注解`@Slf4j`,加上之后,就会自动执行这样的初始化,输入也是类名,变量名也是log
  该注解由Lombok提供
- 字符串拼接
  可以使用占位符而不是一堆加号
  `log.info("计算结果为: "+sum);`等价于`log.info("计算结果为: {}",sum);`
### logback配置文件
- 叫logback.xml
- 示例
  ```xml
  <?xml version="1.0" encoding="UTF-8"?>
  <configuration>
    <!-- 控制台输出 -->
    <appender name="STDOUT" class="ch.qos.logback.core.ConsoleAppender">
        <encoder class="ch.qos.logback.classic.encoder.PatternLayoutEncoder">
            <!--格式化输出：%d表示日期，%thread表示线程名，%-5level：级别从左显示5个字符宽度  %logger{50}: 最长50个字符(超出.切割)  %msg：日志消息，%n是换行符 -->
            <pattern>%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{50} - %msg%n</pattern>
        </encoder>
    </appender>
    
    <!-- 日志输出级别 -->
    <root level="debug">
        <appender-ref ref="STDOUT" />
    </root>
  </configuration>
  ```
  appender标签,定义输出格式,然后在root标签里引用,可以引用多个appender定义的格式
  level,级别,有all,debug,info....
  **日志输出级别里,表示大于等于它的级别的都会使用**
  - 级别
    从低到高,trace,debug,info,warn,error

  %logger,日志记录器名字
  在示例中,名字通过getLogger方法传递,名字是类名
  文件输出：
  ```xml
	<!-- 系统文件输出 -->
	<appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
		<rollingPolicy class="ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy">
			<!-- 日志文件输出的文件名, %i表示序号 -->
			<FileNamePattern>D:/tlias-%d{yyyy-MM-dd}-%i.log</FileNamePattern>
			<!-- 最多保留的历史日志文件数量 -->
			<MaxHistory>30</MaxHistory>
			<!-- 最大文件大小，超过这个大小会触发滚动到新文件，默认为 10MB -->
			<maxFileSize>10MB</maxFileSize>
		</rollingPolicy>

		<encoder class="ch.qos.logback.classic.encoder.PatternLayoutEncoder">
			<!--格式化输出：%d 表示日期，%thread 表示线程名，%-5level表示级别从左显示5个字符宽度，%msg表示日志消息，%n表示换行符 -->
			<pattern>%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{50}-%msg%n</pattern>
		</encoder>
	</appender>
  ```
# 员工管理
## 分页查询
### mySQL语法
SELECT ...... FROM ...... LIMIT 索引,几条
索引从0开始
作用到分页就是
SELECT ... FROM ... LIMIT (页-1)*页面记录数,页面记录数
### 封装分页查询结果
- 一般需要返回
  总条目数(包括所有的,不只是分页的结果)
  分页查询结果
- 实体类
  ```java
  @Data
  public class PageResult<T>{

    private Long total;
    private List<T> rows;
  }
  ```
  total可能很大,所以用Long类型
  用泛型T,使其能适应不同类型的表格
- 设置默认值
  分页查询默认查询为页1，每页条目数为10
  ```java
  @GetMapping
  public Result page(@RequestParam(defaultValue = "1") Integer page,@RequestParam(defaultValue = "10") Integer pageSize){
    log.info("分页查询");
    PageResult<Emp> pageResult = empService.page(page,pageSize);

    return Result.success(pageResult);
  }
  ```
  使用@RequestParam注解,里面有个可选参数defaultValue
  注意defaultValue设置的是从前端接收的默认值,都是String类型,然后会自动转化
### PageHelper简化分页查询
- 说明
  一个封装好的用于简化分页查询的方法。
  大致是mapper里做完整查询，然后在service里使用该工具解析完整结果，能自动获取完整记录数与属于目标页的结果
- 依赖
  ```xml
  <!--分页插件PageHelper-->
  <dependency>
        <groupId>com.github.pagehelper</groupId>
        <artifactId>pagehelper-spring-boot-starter</artifactId>
        <version>1.4.7</version>
  </dependency>
  ```
- 使用示例
  ```java
  @Override
  public PageResult<Emp> page(Integer page ,Integer pageSize){
    //不使用PageHelper的原始做法
    // List<Emp> list = empMapper.pageList((page-1)*pageSize, pageSize);
    // Long count = empMapper.count();
    // PageResult<Emp> pageResult = new  PageResult<>(count,list);
    PageHelper.startPage(page,pageSize);
    List<Emp> list = empMapper.list();
    Page<Emp> pageList = (Page<Emp>) list;
    PageResult<Emp> pageResult = new  PageResult<>(pageList.getTotal(),pageList.getResult());

    return pageResult;
  } 
  ```
  优点是mapper里面一直做完整查询就行了
### 条件分页查询
- 使用基于xml配置文件的方式配置查询语句
- 日期格式规范
  在日期形参前加上注解@DateTimeFormat(pattern = "yyyy-MM-dd")
  就说明指定日期为yyyy-MM-dd格式
  跟着前端的格式走,**不是自动转换**
  只要在controller里指定就好,后续格式可以确定
- 字符串匹配处理
  不能直接LIKE '%#{}%'
  预编译得到的是LIKE '%?%'
  然后?就被识别为字符而不是一个占位符,下一步就不会把条件插入
  应当用字符串拼接
  concat()函数,可以做字符串拼接
- 示例
  ```xml
  <?xml version="1.0" encoding="UTF-8" ?>
  <!DOCTYPE mapper
    PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN"
    "https://mybatis.org/dtd/mybatis-3-mapper.dtd">
  <mapper namespace="com.example.mapper.EmpMapper">
    <select id="conList" resultType="com.example.pojo.Emp">
      SELECT e.*,d.name deptName FROM emp e 
      LEFT JOIN dept d 
      ON e.dept_id = d.id  
      WHERE e.name LIKE concat('%',#{name},'%') 
      AND e.gender = #{gender} 
      AND e.entry_date BETWEEN #{begin} AND #{end} 
      ORDER BY e.update_time DESC
    </select>
  </mapper>
  ```
- 条件分页查询优化(**GET方式下把多个请求参数封装到类中**)
  - 不需要使用注解,直接用对应类的形参
  - 直接把类实例传给mapper里的方法就好,不需要改xml配置,如果方法接收的是类,会自动匹配类的成员名字
  - 动态查询
    - 需求:如果前端传来的条件不全,应该默认为null的条件都满足,而不是去拿null去匹配
    - 做法
      用if标签来动态拼接SQL语句,条件满足才把SQL语句启用
      ```xml
      <if test = "条件判断(直接用方法里的形参可以)">
        动态拼接的SQL语句
      </if>
      ```
    - 示例
      ```xml
      <select id="conList" resultType="com.example.pojo.Emp">
        SELECT e.*,d.name deptName FROM emp e 
        LEFT JOIN dept d 
        ON e.dept_id = d.id  
        WHERE 
        TRUE 
        <if test = "name != null and name != ''">
          AND e.name LIKE concat('%',#{name},'%') 
        </if>
        <if test = "gender != null">
          AND e.gender = #{gender} 
        </if>
        <if test = "begin != null and end != null">
          AND e.entry_date BETWEEN #{begin} AND #{end} 
        </if>
        ORDER BY e.update_time DESC
      </select>
      ```
      >注意,这里在WHERE下先接了个TRUE,然后对每个拼接语句前加AND
      >不这样做,如果第一条语句前没AND,后面的前面有AND,那么如果第一条语句被过滤,则会出现WHERE AND ...的错误语句
    - WHERE标签
      实现WHERE功能,同时可以自动过滤没用的AND
      ```xml
      <select id="conList" resultType="com.example.pojo.Emp">
        SELECT e.*,d.name deptName FROM emp e 
        LEFT JOIN dept d 
        ON e.dept_id = d.id  
        <where> 
          <if test = "name != null and name != ''">
            e.name LIKE concat('%',#{name},'%') 
          </if>
          <if test = "gender != null">
            AND e.gender = #{gender} 
          </if>
          <if test = "begin != null and end != null">
            AND e.entry_date BETWEEN #{begin} AND #{end} 
          </if>
        </where>
        ORDER BY e.update_time DESC
      </select>
      ```
      >注意,where不要大写
      >ORDER BY语句要在WHERE语句之后
## 批量插入
### 对于每一个表，应当为其准备不同的Mapper
这里要对每一个员工，插入他的一条或多条工作经历
### 基于xml配置文件
- 往表中插入多行数据
  INSERT INTO 表名(字段1,字段2,...) VALUES(...,...,...),(...,...,...),(...,...,...)
- 不使用for语句循环调用一个插入SQL,而是用动态拼接的方法 
- foreach标签
  实现动态拼接
  使用标签<foreach collection="List集合名" item="自己取遍历的变量名" separator="," ></foreach>
  1. collection:集合名称
  2. item: 集合遍历出来的元素/项
  3. separator:每一次遍历使用的分隔符
  4. open:遍历开始前拼接的片段
  5. close: 遍历结束后拼接的片段
  示例
  ```xml
  <insert id="addExpr">
    INSERT INTO emp_expr
    (emp_id,begin,end,company,job) 
    VALUES 
    <foreach collection="exprList" item = "expr" separator=",">
    (#{expr.empId},#{expr.begin},#{expr.end},#{expr.company},#{expr.job})
    </foreach>
  </insert>
  ```
### 主键返回
- 原因
  当前是不指定id插入员工,也就是先插入表中才知道员工id,但是后续插入员工经历要用到员工id
- 使用注解@Options(useGeneratedKeys = true,keyProperty = "")
  示例:
  ```java
  @Options(useGeneratedKeys = true,keyProperty = "id")
  @Insert("INSERT INTO emp(username ,password ,name,gender ,phone,job,salary ,image,entry_date ,dept_id,create_time ,update_time)  VALUES(#{username},#{password},#{name},#{gender},#{phone},#{job},#{salary},#{image},#{entryDate},#{deptId},#{createTime},#{updateTime})")
  public void addEmp(Emp emp);
  ```
  useGeneratedKeys为true表示启用主键返回
  keyProperty表示把返回的主键封装到传来的参数的哪里
  类里收到主键后,再用一个流来给每个经历加上id
## Spring的事务管理
- 作用在service层
  因为该层会涉及多条SQL语句调用
  可以加在方法,类,接口上(一般加在方法上)
- 使用注解`@Transactional`
  然后方法执行前自动开启事务,执行完毕则提交,失败就回滚
- 回滚规则
  - 默认是运行时的异常才会回滚
    如果出现其它异常,则可能事务控制会失效
  - 指定异常
    `@Transactional(rollbackFor = {})`
    填入异常数组
    想要所有异常都回滚,则使用Exception.class就好:`@Transactional(rollbackFor = {Exception.class})`
- 事务传递
  当一个方法被其它方法调用时,有多种选择
  由propagation字段决定,`@Transactional(propagation = )`
  默认是`Propagation.REQUIRED`,表示该方法需要事务,被调用时如果没有事务,则启动新事务,如果原来就在一个事务中,就加入原来的事务
  其它如表:
  ![alt text](image-1.png)
  - REQUIRES_NEW的用处
    假如需要把日志上传到数据库中
    无论代码报不报错,都应当有日志
    若是使用默认选项,则报错之后,日志的插入到数据库的操作也一样会回滚
    这是就需要REQUIRES_NEW,把日志插入语句放入一个新日志中,它的事务完成,不会被外层事务回滚
## 文件上传
### 前端要求
- 示例
  ```html
  <form action="/upload" method="post" enctype="multipart/form-data">
      姓名: <input type="text" name="name"><br>
      年龄: <input type="text" name="age"><br>
      头像: <input type="file" name="file"><br>
      <input type="submit" value="提交">
  </form>
  ```
- 提交方式要是post
- 表单enctype要是"multipart/form-data"
- 输入方式是file
### 后端接收
- 表单包括
  姓名,年龄,头像
- 示例
  ```java
  @PostMapping("/upload")
  public Result upload(String name,Integer age,MultipartFile file) throws IOException{

    //获取原始文件名
    String originFilename = file.getOriginalFilename();
    
    //获取新的文件名
    //用随机UUID+原始文件后缀
    //UUID转换之后是一个32位的字符串
    //获取后缀是将原名按最后一个.分割。substring(index)从下标 `index` 开始，一直截取到字符串末尾。
    String extension = originFilename.substring(originFilename.lastIndexOf('.'));
    String newFileName = UUID.randomUUID().toString() + extension;

    //存储文件，transferTo会报IOException异常，直接抛出就好
    file.transferTo(new File("D:\\notes\\notes\\javaWeb\\项目实战\\tlias\\project\\tlias\\images\\" +newFileName));
    log.info("{}",newFileName);

    return Result.success();
  }
  ```
  >路径最后应当有分割符,不然会和文件名拼接跑到上级去
  >默认可以上传的单个文件大小是1MB
- 修改可上传文件大小
  在SpringBoot的配置里修改
  ```yml
  spring: 
    servlet:
      multipart:
        #最大单个文件大小
        max-file-size: 10MB
        #最大请求大小（包括所有文件和表单数据）
        max-request-size: 100MB
  ```

## 云存储
### 阿里云
- 购买一个OSS服务
- 创建Bucket
- 准备AccessKey并配置环境变量
  AccessKey ID	："OSS_ACCESS_KEY_ID"
  AccessKey Secret  ："OSS_ACCESS_KEY_SECRET"
- 安装依赖
  OSS Java SDK V1
  ```xml
  <dependency>
    <groupId>com.aliyun.oss</groupId>
    <artifactId>aliyun-sdk-oss</artifactId>
    <version>3.18.4</version>
  </dependency>
  ```  
  因为使用的是Java 9及以上版本(JDK17),所以需要额外安装依赖
  ```xml
  <dependency>
    <groupId>javax.xml.bind</groupId>
    <artifactId>jaxb-api</artifactId>
    <version>2.3.1</version>
  </dependency>
  <dependency>
      <groupId>javax.activation</groupId>
      <artifactId>activation</artifactId>
      <version>1.1.1</version>
  </dependency>
  <!-- no more than 2.3.3-->
  <dependency>
      <groupId>org.glassfish.jaxb</groupId>
      <artifactId>jaxb-runtime</artifactId>
      <version>2.3.3</version>
  </dependency>
  ```
### 文件上传
- 示例
  见'D:\notes\notes\javaWeb\项目实战\tlias\project\tlias\src\test\java\com\example\aliyunTest.java'
- 说明
  见注释
  主要修改
  ```java
  // Endpoint地域,在创建的bucket里可以看到,是外网访问端口
  String endpoint = "https://oss-cn-beijing.aliyuncs.com";
  // 从环境变量中获取访问凭证。运行本代码示例之前，请确保已设置环境变量OSS_ACCESS_KEY_ID和OSS_ACCESS_KEY_SECRET。
  EnvironmentVariableCredentialsProvider credentialsProvider = CredentialsProviderFactory.newEnvironmentVariableCredentialsProvider();
  // 填写Bucket名称，例如examplebucket。
  String bucketName = "lpf-tlias";
  // 填写PutObjectRequest的key，即Object完整名称。完整名称不能包含Bucket名称，例如exampledir/exampleobject.txt。
  //bucket里的路径
  String objectName = "tlias/test/test.png";
  // 填写本地文件的完整路径，例如D:\\localpath\\examplefile.txt。
  // 如果未指定本地路径，则默认从示例程序所属项目对应本地路径中上传文件流。
  String filePath= "D:\\notes\\notes\\javaWeb\\项目实战\\tlias\\project\\tlias\\testResources\\qn.png";
  // 填写Bucket所在地域。
  String region = "cn-beijing";
  ```
  上传文件后可以在bucket里看到,并且可以知道网页访问路径
### 工具封装
- 根据基本的上传方法，做出需要的工具方法
- 要求
  输入：文件数据，文件原名
  输出：云端存储网址
- 使用IOC容器注入
- 示例
  ```java
  //用IOC容器调用
  @Component
  public class AliyunOSSOperater {

      private String endpoint = "https://oss-cn-beijing.aliyuncs.com";
      private String bucketName = "lpf-tlias";
      private String region = "cn-beijing";

      //输入文件内容即原文件名
      //按日期存储在阿里云OSS对应bucket，名字是随机的UUID
      //返回文件网址
      public String upload(byte[] content,String originFileName) throws Exception {

          // 从环境变量中获取访问凭证。运行本代码示例之前，请确保已设置环境变量OSS_ACCESS_KEY_ID和OSS_ACCESS_KEY_SECRET。
          EnvironmentVariableCredentialsProvider credentialsProvider = CredentialsProviderFactory.newEnvironmentVariableCredentialsProvider();

          String dir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM"));

          String newFileName = UUID.randomUUID().toString() + originFileName.substring(originFileName.lastIndexOf('.'));
          String objectName = dir+'/'+newFileName;

          // 创建OSSClient实例。
          // 当OSSClient实例不再使用时，调用shutdown方法以释放资源。
          ClientBuilderConfiguration clientBuilderConfiguration = new ClientBuilderConfiguration();
          clientBuilderConfiguration.setSignatureVersion(SignVersion.V4);        
          OSS ossClient = OSSClientBuilder.create()
          .endpoint(endpoint)
          .credentialsProvider(credentialsProvider)
          .clientConfiguration(clientBuilderConfiguration)
          .region(region)               
          .build();

          try {
              // 创建PutObjectRequest对象。
              PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, objectName, new ByteArrayInputStream(content));
              // 创建PutObject请求。
              PutObjectResult result = ossClient.putObject(putObjectRequest);
          } catch (OSSException oe) {
              System.out.println("Caught an OSSException, which means your request made it to OSS, "
                      + "but was rejected with an error response for some reason.");
              System.out.println("Error Message:" + oe.getErrorMessage());
              System.out.println("Error Code:" + oe.getErrorCode());
              System.out.println("Request ID:" + oe.getRequestId());
              System.out.println("Host ID:" + oe.getHostId());
          } catch (ClientException ce) {
              System.out.println("Caught an ClientException, which means the client encountered "
                      + "a serious internal problem while trying to communicate with OSS, "
                      + "such as not being able to access the network.");
              System.out.println("Error Message:" + ce.getMessage());
          } finally {
              if (ossClient != null) {
                  ossClient.shutdown();
              }
          }

          return endpoint.split("//")[0]+"//"+bucketName+"."+endpoint.split("//")[1]+"/"+objectName;
      }
  } 
  ```
  和原来相比,部分通用数据放在类中定义
  按日期存储
  数据流直接用 new ByteArrayInputStream(content)
  返回地址:**endpoint.split("//")[0]+"//"+bucketName+"."+endpoint.split("//")[1]+"/"+objectName**
### 如何调用
- 和存储在本地类似
  ```java
  String fileUrl = aliyunOSSOperater.upload(file.getBytes(), originFilename);
  ```
- 如何获取文件的bytes
  file的方法getBytes()
## SpringBoot配置环境变量
### 在application.yml中配置
如要配置阿里云OSS的地域,endpoint地域,bucket
可以
```yml
aliyun: 
  oss: 
    endpoint: "https://oss-cn-beijing.aliyuncs.com"
    region: "cn-beijing"
    bucketName: "lpf-tlias"
```
>去掉引号也行,毕竟yml里的值都是字符串类型
名字可以自取,不一定得叫aliyun
### 访问变量
使用注解
```java
@Value("${aliyun.oss.endpoint}")
private String endpoint;

@Value("${aliyun.oss.region}")
private String region;
  
@Value("${aliyun.oss.bucket}")
private String bucket;
```
变量名字可以自取
### 优化,把环境变量的变量注入到实体类中
要用的时候直接注入到一个实体类对象中就好
这样就不用一个个创建变量
所有的方法都可以复用
- 使用注解@ConfigurationProperties(prefix = "")
- 示例:
  ```java
  @Data
  @Component
  @ConfigurationProperties(prefix = "aliyun.oss")
  public class AliyunOSSProperties{
    private String endpoint;
    private String bucketName;
    private String region;
  }
  ```
  把aliyun.oss下的变量注入进去了
  变量名要和成员名一致.
  >实体类应当有get和set方法,因此需要用到Lombok的@Data
  >实体类应当能使用IOC自动注入,因此需要有@Component注解
## 根据ids删除员工
### 前端传来的数据
- 方式
  GET
- 查询参数
  /emps?ids=1,2,3
- 接收方法
  传来的实际上是字符串"1,2,3",字段名为ids
  public Result deleteByIds(@RequestParam String ids)
  然后交给Service去分割
  >如果前端传的是`ids=1&ids=2&ids=3`,则可以直接类型转换@RequestParam List<Integer> ids
  >好吧,这种形式也可以直接类型转换@RequestParam List<Integer> ids
  >或者直接使用Integer[] ids
  **可用的方法**:
  public Result deleteByIds(@RequestParam String ids)
  public Result deleteByIds(Integer[] ids)
  public Result deleteByIds(@RequestParam List<Integer> ids)
- xml配置查询语句
  删除函数使用`List<Integer> ids`参数输入
  我的做法:
  ```xml
  <delete id="deleteByIds">
    DELETE FROM emp
    <where> 
      <foreach collection = "ids" item= "id" separator="OR">
        id = #{id}
      </foreach>
    </where>
  </delete>
  ```
  更好的做法:
  ```xml
  <delete id="deleteByIds">
    DELETE FROM emp
    WHERE
    id in
    <foreach collection = "ids" item= "id" separator="," open="(" close=")">
      #{id}
    </foreach>
  </delete>
  ```
  以及
  ```xml
  <delete id="deleteByEmpIds">
    DELETE FROM emp_expr
    WHERE
    emp_id in
    <foreach collection = "ids" item= "empId" separator="," open="(" close=")">
      #{empId}
    </foreach>
  </delete>
  ```
## 编辑员工信息
### 查询回显
- 要求
  根据id查询,id在请求路径中,而非参数
  返回应当包含员工信息以及其工作经历表
  Emp类中已经包括基本信息与`List<EmpExpr>`类型,所以返回一个Emp对象就好
- 基本查询语句
  ```xml
  <select id="getEmpInfoById" resultType="com.example.pojo.Emp">
    SELECT e.*,ee.id ee_id ,ee.company ee_company,ee.job ee_job,ee.emp_id ee_empid ,ee.begin ee_begin, ee.end ee_end 
    FROM emp e 
    LEFT JOIN emp_expr ee
    ON e.id = ee.emp_id
    WHERE e.id = #{id}
  </select>
  ```
  **有问题**
  这个方法返回的不只是一行,如果工作经历不只有一条时,返回实际上是员工信息+一段工作经历信息
  但是Emp只能封装一个,且封装格式也对不上
  所以要手动映射封装,自定义结果
- 结果映射
  ```xml
  <!-- 自定义结果集ResultMap -->
  <resultMap id="empResultMap" type="com.example.pojo.Emp">
      <id column="id" property="id" />
      <result column="username" property="username" />
      <result column="password" property="password" />
      <result column="name" property="name" />
      <result column="gender" property="gender" />
      <result column="image" property="image" />
      <result column="entry_date" property="entryDate" />
      <result column="dept_id" property="deptId" />
      <result column="create_time" property="createTime" />
      <result column="update_time" property="updateTime" />
      <result column="phone" property="phone" />
      <result column="salary" property="salary" />
      <result column="job" property="job" />

      <!--封装exprList-->
      <collection property="exprList" ofType="com.example.pojo.EmpExpr">
          <id column="ee_id" property="id"/>
          <result column="ee_company" property="company"/>
          <result column="ee_job" property="job"/>
          <result column="ee_begin" property="begin"/>
          <result column="ee_end" property="end"/>
          <result column="ee_empid" property="empId"/>
      </collection>
  </resultMap>
  ```
  id: 映射集标识,用来给查询语句选择使用
  type: 映射集最后封装的类型
  然后根据字段一个个的封装到模板类型的哪个属性中
  对于多端工作经历,封装到集合中,property和目标类属性名一致,ofType和目标类属性的列表元素类型一致
- 对应查询语句
  ```xml
  <select id="getEmpInfoById" resultMap="empResultMap">
    SELECT e.*,ee.id ee_id ,ee.company ee_company,ee.job ee_job,ee.emp_id ee_empid ,ee.begin ee_begin, ee.end ee_end 
    FROM emp e 
    LEFT JOIN emp_expr ee
    ON e.id = ee.emp_id
    WHERE e.id = #{id}
  </select>
  ```
  不再是**resultType**,而是**resultMap**
### 提交修改
- 要求
  前端请求方式是PUT
  传来的数据包括工作经历
- 做法
  先修改基本信息
  然后把工作经历删掉,再把返回的工作经历上传
  >要先判断传来的工作经历是不是空,因为使用的SQL语句里不允许一条经历都没有.
  >例:INSERT INTO emp_expr     (emp_id,begin,end,company,job)      VALUES
- 优化
  - 原来的更新员工信息语句为:
    ```java
    @Update("UPDATE emp SET username = #{username},password=#{password},name=#{name},gender=#{gender},phone=#{phone},job=#{job},salary=#{salary},image=#{image},entry_date=#{entryDate},dept_id=#{deptId},update_time=#{updateTime} WHERE id =#{id}")
    public void updateById(Emp emp);
    ```
    这要求所有可以修改的字段都不能为null
  - 因为语句复杂,所以**交给ai改**
    ```xml
    <update id="updateById">
        UPDATE emp
        <set>
            <if test="username != null and username != ''">
                username = #{username},
            </if>
            <if test="password != null and password != ''">
                password = #{password},
            </if>
            <if test="name != null and name != ''">
                name = #{name},
            </if>
            <if test="gender != null">
                gender = #{gender},
            </if>
            <if test="phone != null and phone != ''">
                phone = #{phone},
            </if>
            <if test="job != null">
                job = #{job},
            </if>
            <if test="salary != null">
                salary = #{salary},
            </if>
            <if test="image != null and image != ''">
                image = #{image},
            </if>
            <if test="entryDate != null">
                entry_date = #{entryDate},
            </if>
            <if test="deptId != null">
                dept_id = #{deptId},
            </if>
            <if test="updateTime != null">
                update_time = #{updateTime}
            </if>
        </set>
        WHERE id = #{id}
    </update>
    ```
  - 说明
    set标签,可以自动去掉最后可能多余的','
    字符串类型的还得判断不是空字符串
## 全局捕获异常
### 作用
- 不在每一个方法下都try catch
- 捕获全局异常后返回正确格式数据
### 做法
- 新建目录exception
- 新建类GlobalExceptionHandler
- 加上注解`@RestControllerAdvice`
- 新建捕获异常方法
  - 形参是异常类型
  - 加上注解`@ExceptionHandler`
  >异常捕获规则:
  >异常类都是一级一级继承下来的,Exception类最高
  >异常发生时,优先匹配形参一样类型的异常处理方法
  >没有则向上匹配
- 示例:
  ```java
  @Slf4j
  @RestControllerAdvice
  public class GlobalExceptionHandler {
    
    //捕获未被其它方法捕捉到的异常
    @ExceptionHandler
    public Result handleException(Exception e){
      log.error("程序出错:{}",e);

      return Result.error("程序出错啦~");
    }
    //捕获DuplicateKeyException异常,捕获具体异常
    @ExceptionHandler
    public Result handleDuplicateKeyException(DuplicateKeyException e){

      log.error("程序出错啦~");
      String message = e.getMessage();
      log.info("!!!!!!!!!!!!!!!!!"+message+"!!!!!!!!!!!!!!!!!!!!");
      int i = message.indexOf("Duplicate entry");
      String errMsg = message.substring(i);
      String[] arr = errMsg.split(" ");
      return Result.error(arr[2]+"已存在");
    }
  }
  ```
  留一个捕获Exception异常的方法,如果捕获具体异常的方法没匹配到,就会到它这处理
  e.getMessage(),获取错误信息
  这里做的示例是==编辑电话为已存在的他人电话==
  就会报DuplicateKeyException类型错误
  其信息为
  ```
  !!!!!!!!!!!!!!!!!
  ### Error updating database.  Cause: java.sql.SQLIntegrityConstraintViolationException: Duplicate entry '11122226666' for key 'emp.phone'
  ### The error may exist in com/example/mapper/EmpMapper.xml
  ### The error may involve defaultParameterMap
  ### The error occurred while setting parameters
  ### SQL: UPDATE emp        SET username = ?,                                                name = ?,                                     gender = ?,                                     phone = ?,                                     job = ?,                                     salary = ?,                                     image = ?,                                     entry_date = ?,                                     dept_id = ?,                                     update_time = ?        WHERE id = ?
  ### Cause: java.sql.SQLIntegrityConstraintViolationException: Duplicate entry '11122226666' for key 'emp.phone'
  ; Duplicate entry '11122226666' for key 'emp.phone'!!!!!!!!!!!!!!!!!!!!
  ```
  所以后面的处理是获取
  ```
  Duplicate entry '11122226666' for key 'emp.phone'
  ; Duplicate entry '11122226666' for key 'emp.phone'!!!!!!!!!!!!!!!!!!!!
  ```
  然后获取
  ```
  'Duplicate','entry','11122226666',...
  ```
  然后获取11122226666
## 员工数据统计
### 职业人数统计
- 基本SQL语句示例
  ```sql
  SELECT 
  case job
  when 1 then '班主任'
  when 2 then '讲师'
  when 3 then '学工主管'
  when 4 then '教研主管'
  when 5 then '咨询师'
  else '其他' 
  end 
  AS job_name,
  COUNT(*) 
  AS job_count
  FROM emp 
  GROUP BY job;
  ```
  - 说明
    ```sql
    case ...
    when then
    end
    ```
    给选取到的元素映射到其他名字
    最后还要给字段名取个别名,不然字段名会很长
  - 改良sql语句
    ```sql
    SELECT 
    case
    when job = 1 then '班主任'
    when job = 2 then '讲师'
    when job = 3 then '学工主管'
    when job = 4 then '教研主管'
    when job = 5 then '咨询师'
    else '其他' 
    end 
    AS job_name,
    COUNT(*) 
    AS job_count
    FROM emp 
    GROUP BY job;
    ```
    这种方法,when里可以是其他表达式,
    而原来的方法只能等值匹配
- 查询结果封装
  可以封装到Map里
  会自动把每一行的每个元素都映射为`字段名:value`,然后放入一个Map中
  因为会有多行,所以用`List<Map<String,Object>>`
  然后List里会有多个Map集合,每个Map集合里有job_name : "",job_count : 
  所以值可能是不同类型,故用Object类型
  即使是这样的Map列表,也是会自动封装的,不用自己做映射
  ```xml
  <select id = "countEmpJobData" resultType = "java.util.Map">
    SELECT 
    case job
    when 1 then '班主任'
    when 2 then '讲师'
    when 3 then '学工主管'
    when 4 then '教研主管'
    when 5 then '咨询师'
    else '其他' 
    end 
    AS job_name,
    COUNT(*) 
    AS job_count
    FROM emp 
    GROUP BY job;
  </select>
  ```
  这样就好了
  还是在EmpMapper中做就好
- 前端访问
  访问路径是/report/empJobData
  访问方式是GET
  需要的数据是json格式
  ```json
  {
    "code": 1,
    "data": {
        "jobList": [

        ],
        "dataList": [

        ]
    },
    "msg": "success"
  }
  ```
  只要准备jobList和dataList就好
  在ReportContorller中完成
- 返回给前端结果封装
  准备一个实体类JobOption
  里面只包含两个属性jobList和dataList
  类型都是List,不用声明其子元素类型
- Service层处理
  把查询返回的`List<Map<>>`类型数据转换为两个List封装到JobOption类中就好
  ```java
  public JobOption getEmpJobData(){
    List<Map<String,Object>> jobDataList = empMapper.countEmpJobData();
    List<Object> jobName = jobDataList.stream().map(dataMap -> {return dataMap.get("job_name");}).toList();
    List<Object> jobCount = jobDataList.stream().map(dataMap -> dataMap.get("job_count")).toList();
    return new JobOption(jobName,jobCount);
  }
  ```
  用流的方式完成。
### 职工性别统计
- 基本SQL语句
  ```sql
  SELECT 
  if (gender = 1,"男性员工","女性员工") name,
  COUNT(*) value 
  FROM emp 
  GROUP BY gender;
  ```
  因为只有两种情况,所以直接用if判断,这里的if相当于三目操作符,条件对了则是第一个,不对则是第二个
- 查询结果封装
  也是封装到`List<Map<>>`中
- 前端要求
  访问路径`/report/empGenderData`
  方法是GET
  需要的内容只有两个
  ```json
  {"name": ,"value":}
  {"name": ,"value":}
  ```
- 数据处理
  因为前端需要的内容和Map集合一致(查询语句里给字段取的别名要一致)
  所以可以直接返回`List<Map<>>`
  
# 实战（班级、学员管理）
## 补充笔记
- LocalDateTime和LocalDate的区别
  类型	表示内容	示例
  LocalDate	只有日期，不包含时间和时区	2026-12-17
  LocalDateTime	日期 + 时间，不包含时区	2026-12-17T14:30:00
- LocalDate类型的比较
  方法	含义
  a.isBefore(b)	a 在 b 之前（更早）
  a.isAfter(b)	a 在 b 之后（更晚）
  a.isEqual(b)	日期相等
  a.compareTo(b)	返回负数 / 0 / 正数，和 isBefore/After 一致
- 测试
  如果要使用自动注入的话
  测试类上要加上注释@SpringBootTest
- 对List类型使用forEach
  临时函数里拿的就是List内的引用,所以在临时函数里修改其元素内容,List会变
- 不要拿LocalDate类型和字符串用'='比较
  虽然它在前端传来的时候是字符串
  但是LocalDate类型本身没有=用法
  所有**不需要判断它是不是空字符串**
- Object类型转换
  对于一个`List<Object>`类型,不能直接用`(List<某类型>)`的方式强制转换
  而是应该对list内元素一个个转换
- SQL统计中COUNT返回的元素默认是Long类型,转换为Integer会报错
- 自定义异常类型
  自定义异常类型，用extend 继承已有异常类型，一般继承`RuntimeException`
  然后在全局异常处理方法处定义该异常类型的捕获即可
  示例
  ```java
  @Override 
  public void deleteById(Integer id){
    if(deptMapper.getEmpCountById(id)==0){
      deptMapper.deleteById(id);

    }
    else{
      throw new BusinessException("该部门下还有员工!");
    }
    System.out.print("id");
  }
  ```
  ```java
  @ExceptionHandler
  public Result handleBusinessException(BusinessException e){
    return Result.error(e.getMessage());
  }
  ```
  ```java
  public class BusinessException extends RuntimeException  {
  public BusinessException(String message){
    super(message);
  }
  }
  ```
- 模板字符串
  一种方法
  String.format("该部门下还有%d名员工",cout)
- 如何判断某个部门下是否有员工
  正确写法:
  ```java
  @Select("SELECT COUNT(e.id) FROM dept d LEFT JOIN emp e ON d.id = e.dept_id WHERE d.id = #{id} GROUP BY d.id")
  public Integer getEmpCountById(Integer id);
  ```
  不能`COUNT(*)`,`COUNT(*)`的话,至少是1
## 忘记了什么
- Service层的@Service注解放在实现类里
- GET的请求参数如果很多，需要把请求参数放在一个类里
  然后该类只需要get、set方法
  放在类中，在Controller里不需要@RequestParam，加了反而会报错//这个地方错了两次
- Mapper是个接口，不然的话会要求具体方法
- 在xml里使用LIKE方法
  注意要加上%
  注意要用函数加%
  concat('%',#{name},'%') 
- 封装返回数据的实体类一定要有get方法
  不然即使拿到了数据,最后返回给前端的是空
- 更新行的语法
  UPDATE 表名
  SET 列名1 = ?,列名2 = ?,...
  WHERE 筛选条件
- xml里```<set></set>```标签
  可以自动解决最后可能多出来的‘,’
- 创建要注意更新时间和建立时间
  修改要注意更新时间
- RestController里不加参数，它的作用是交给SrpingBoot管理
  加参数的是RequestMapping
- 统计并分类
  基本语法
  ```sql
  SELECT 
  case degree
  when 1 then "初中"
  when 2 then "高中"
  when 3 then "大专"
  when 4 then "本科"
  when 5 then "硕士"
  else "其他"
  end name,
  COUNT(*) value
  FROM student
  GROUP BY degree;
  ```
  返回是两列多行数据,可以直接封装到`List<Map<String,Object>>`集合中
  每个Map里是两个键值对name: ,value:
# 会话技术
## 会话技术
### cookie
- 基本流程
  - 服务器返回cookie
  - 浏览器自动存储cookie
  - 下次请求，浏览器自动带上cookie
- 缺点
  - 不支持跨域
  - 不安全
  - 移动端不能用
### session
- 其实是基于cookie的
- 基本流程
  - 服务器返回session id（以cookie形式），服务器把session信息存储在服务器，session id是该session的唯一标识
  - 浏览器自动存储session id（以cookie形式）
  - 下次请求，浏览器自动带上cookie（即session id）
- 和cookie的区别
  - 相关信息存储在服务器端，而不是直接放在cookie里
- 缺点
  - 包括了cookie的缺点
  - 而且多台服务器集群使用的情况下不适用
### JWT令牌
- 全称
  JSON Web Token
- 组成
  - Header(头)
    记录令牌类型,签名算法等
    json格式,但是被Base64编码
  - Payload(有效载荷)
    携带自定义信息,默认信息等
    json格式,但是被Base64编码
  - Signature
    防止Token被篡改
    没有Base64编码
  
  令牌最后的形式比如:"eyJhbGciOiJIUzI1NiJ9.eyJpZCI6MSwidXNlcm5hbWUiOiLlvKDkuIkiLCJleHAiOjE3OTc2OTU4MTh9.jhXkC-8wUiYD7wKs4l46WvNFZE-645jzGgwe3mLlIws"
  中间用'.'分割
- 封装
  其实也是放在token里
- 如何生成与解析JWT令牌
  - 导入依赖
    ```xml
    <!--JWT-->
    <dependency>
      <groupId>io.jsonwebtoken</groupId>
      <artifactId>jjwt</artifactId>
      <version>0.9.1</version>
    </dependency>

    ```
  - 生成示例
    ```java
    @Test
    public void testGenerateJwt(){
      Map<String,Object> dataMap = new HashMap<>();
      dataMap.put("id",1);
      dataMap.put("username","张三");
      String jwt = Jwts.builder().signWith(SignatureAlgorithm.HS256, "this is a secret key")//设置加密方式与加密密钥
      .addClaims(dataMap)//添加自定义信息
      .setExpiration(new Date(System.currentTimeMillis()+3600*1000)) //设置过期时间
      .compact();//生成令牌

      System.out.println("生成令牌:"+jwt);
    }
    ```
    生成结果:"eyJhbGciOiJIUzI1NiJ9.eyJpZCI6MSwidXNlcm5hbWUiOiLlvKDkuIkiLCJleHAiOjE3OTc2OTU4MTh9.jhXkC-8wUiYD7wKs4l46WvNFZE-645jzGgwe3mLlIws"
    第一部分信息解码后只有加密方式
  - 解析示例
    ```java
    @Test
    public void testParseJwt(){
      String token = "eyJhbGciOiJIUzI1NiJ9.eyJpZCI6MSwidXNlcm5hbWUiOiLlvKDkuIkiLCJleHAiOjE3OTc2OTU4MTh9.jhXkC-8wUiYD7wKs4l46WvNFZE-645jzGgwe3mLlIws";
      Claims claims = Jwts.parser()
      .setSigningKey("this is a secret key")
      .parseClaimsJws(token)
      .getBody();
      System.out.println("解析令牌:"+claims);
    }
    ```
    解析结果:"{id=1, username=张三, exp=1797695818}"
    exp是过期时间
    令牌被篡改或是过期都会报错
## 登入
### 基本操作
- 前端输入
  用户名
  密码
- 后端返回
  id
  昵称
  用户名
  token（返回一个JWT令牌）
- 请求方式
  GET
- 操作数据库
  操作emp数据库
### 过滤器与令牌校验
- filter定义
  定义一个类，实现接口Filter(来自jakarta.servlet.Filter,不要导错了)
  接口Filter有方法init，doFilter，destroy
  然后给这个类加上@WebFilter注解，配置拦截路径urlPatterns
  再给启动类加上注解@ServletComponentScan，因为Filter组件来自Servlet
  >**Spring 的组件扫描（`@Component` / `@Service` / `@Mapper`）**
  > - 默认规则：**启动类所在包 + 它下面所有子包自动扫描**。
  > - 例如启动类 `com.example.TliasApplication`，`com.example.filter` 在它的子包，`@Component` 这类会被 Spring 识别。
  >**Servlet 组件扫描（`@WebFilter`、`@WebServlet`、`@WebListener`）**
  > - 这是 Tomcat / Servlet 容器的注解，**不属于 Spring 自带的 Bean 扫描**。
  > - 就算在同一个包，不加 `@ServletComponentScan`，SpringBoot 不会把这些注解注册到 Servlet 容器，过滤器就不会生效。
  - init
    web服务器启动，创建Filter实例时调用，只调用一次,接口里有默认方法
  - doFilter
    拦截到请求时，调用该方法
  - destroy
    web服务器关闭时调用，只调用一次,接口里有默认方法
  ```java
  @WebFilter
  public class DemoFilter implements Filter{
  
    @Override
    public void init(FilterConfig filterConfig){

    }//可以不重写
    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse,FilterChain filterChain){

    }
    @Override
    public void destroy(){

    }//可以不重写
  }
  ```
  基本流程：![alt text](image-2.png)
- 放行规则
  - 登录/注册默认放行
  - 其他则需要校验令牌
- 示例
  ```java
  @Slf4j
  @WebFilter(urlPatterns = "/*")
  public class TokenFilter implements Filter{
    

    @Override
    public void doFilter (ServletRequest servletRequest, ServletResponse servletResponse,FilterChain filterChain) throws IOException, ServletException{
      //把请假与响应转换
      //`ServletRequest`、`ServletResponse` 是**基础父接口**，里面只有通用方法；我们要用 HTTP 专属功能（拿请求头、URI、设置 401 状态码），这些方法在 `HttpServletRequest`、`HttpServletResponse` 里，所以要强转。
      HttpServletRequest request = (HttpServletRequest)servletRequest;
      HttpServletResponse response = (HttpServletResponse)servletResponse;

      //获取请求路径
      String requestURI = request.getRequestURI();

      //如果访问的是登录,则直接放行
      if(requestURI.contains("/login")){
        log.info("登录");
        filterChain.doFilter(request,response);
        return;
      }
      //获取令牌
      String token = request.getHeader("token");
      //令牌为空或非法则响应401错误
      //这个错误应当在响应头中设置，所以直接使用response的setStatus方法就好
      if(token == null||token.isEmpty()){
        log.info("令牌为空");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        return;
      }
      
      //解析令牌
      //令牌解析失败会抛出错误，捕获它就知道了是不是解析错误了
      //所以只要解析就好了，令牌信息暂时不重要
      try{
        log.info("令牌正确");
        JwtUtils.parseJWT(token);
      }catch(Exception e){
        log.info("令牌非法");
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        return ;
      }
      //解析正确后，放行response和request
      filterChain.doFilter(request, response);

    }

  }
  ```
  解释:见注释
- 放行之后操作完了还会回到doFilter方法里继续执行
- 拦截路径
  - 拦截具体路径
    比如/emp
  - 拦截某路径下所有路径
    比如 /emp/*,这包括了/emp
- 过滤器链
  - 可以配置多个过滤器，形成一个过滤器链
  - 调用FilterChain filterChain的filterChain.doFilter()其实就是放行到下一个过滤器
  - 过滤器链中的排序
    注解配置的Filter，优先级是按照过滤器类名(字符串)的自然排序
    类名越靠前越优先执行
### 拦截器与令牌校验
- 拦截器(Interceptor)
  类似于过滤器
  由Spring框架提供
- 拦截器基础结构
  ```java
  @Component
  public class DemoInterceptor implements HandlerInterceptor {

      @Override // 目标资源方法执行前执行，返回true：放行，返回false：不放行
      public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler) throws Exception {
          return true;
      }

      @Override // 目标资源方法执行后执行
      public void postHandle(HttpServletRequest req, HttpServletResponse resp, Object handler, ModelAndView mv) throws Exception {
          System.out.println("preHandle...");
      }

      @Override // 视图渲染完毕后执行，最后执行(前后端分离场景不考虑)
      public void afterCompletion(HttpServletRequest req, HttpServletResponse resp, Object handler, Exception ex) throws Exception {
          System.out.println("afterCompletion...");
      }
  }
  ```
  三个接口都有默认实现
  需要注解@Component来将这个类交给IOC容器管理
  至于为什么交给IOC容器，因为需要使用它的实体类,用到自动注入
- 配置类添加拦截器
  ```java
  @Configuration
  public class WebConfig implements WebMvcConfigurer {

      @Autowired
      private DemoInterceptor demoInterceptor;

      @Override
      public void addInterceptors(InterceptorRegistry registry) {
          registry.addInterceptor(demoInterceptor).addPathPatterns("/**").excludePathPatterns("/login");//配置拦截路径,/**表示拦截所有.excludePathPatterns里是排除不需要拦截的路径
      }
  }
  ```
- 拦截路径
  | 拦截路径 | 含义 | 举例 |
  | ---- | ---- | ---- |
  | `/*` | 一级路径 | 能匹配 `/depts`，`/emps`，`/login`，不能匹配 `/depts/1` |
  | `/**` | 任意级路径 | 能匹配 `/depts`，`/depts/1`，`/depts/1/2` |
  | `/depts/*` | `/depts` 下的一级路径 | 能匹配 `/depts/1`，不能匹配 `/depts/1/2`，`/depts` |
  | `/depts/**` | `/depts` 下的任意级路径 | 能匹配 `/depts`，`/depts/1`，`/depts/1/2`，不能匹配 `/emps/1` |
### 拦截器+过滤器
- 如果同时存在
  先过滤器再拦截器
# SpringAOP
## AOP
- AOP概念
  面向切面编程（或者叫面向方面编程）
  只是一种思想
- 作用
  可以给大量方法统一加上新的操作
  不侵入原代码
- 比如
  需要统计每个方法的耗时
  如果在每个方法加上获取开始时间，获取结束时间-开始时间的代码，那很麻烦
  可以只在AOP中做这样的方法，然后代理
- 相关概念
  - 连接点：JoinPoint，可以被AOP控制的方法（暗含方法执行时的相关信息）
  - 通知：Advice，指那些重复的逻辑，也就是共性功能（最终体现为一个方法）
  - 切入点：PointCut，匹配连接点的条件，通知仅会在切入点方法执行时被应用
  - 切面：Aspect，描述通知与切入点的对应关系（通知+切入点）
  - 目标对象：Target，通知所应用的对象
## SpringAOP
### 基本实现
- 导入依赖
  ```xml
  <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-aspectj</artifactId>
      <!-- 由 parent 统一管理版本，不需要写 version -->
  </dependency>
  ```
  这个是4.0以上的SpringBoot版本的AOP，以下的名字不一样
- 基本代码示例
  ```java
  @Aspect
  @Component
  public class RecordTimeApspect {

      @Around("execution(* com.example.service.impl.*.*(..))")
      public Object recordTime(ProceedingJoinPoint pjp) throws Throwable {
          //long beginTime = System.currentTimeMillis();

          Object result = pjp.proceed();//使用原始方法,用Object接受返回

          //long endTime = System.currentTimeMillis();
          //log.info("执行耗时：{} ms", endTime - beginTime);
          return result;//返回原始方法的返回
      }
  }
  ```
  @Aspect表示是个AOP类
  @Around()代理哪些方法
  throws Throwable抛出可能原始方法带来的异常
  可以看到作用就相当于一层代理
- 实现方法
  基于动态代理
  其实是为目标对象创建一个代理对象，IOC容器把这个代理对象注入
  该代理对象需要实现同样的接口
  该代理对象会有AOP里的处理方法，但是原方法的实现还是调用原对象的方法
### 通知方法
- 根据通知方法执行时机的不同，将通知类型分为以下常见的五类：
  1. @Around：环绕通知，此注解标注的通知方法在目标方法前、后都被执行
  2. @Before：前置通知，此注解标注的通知方法在目标方法前被执行
  3. @After ：后置通知，此注解标注的通知方法在目标方法后被执行，无论是否有异常都会执行
  4. @AfterReturning： 返回后通知，此注解标注的通知方法在目标方法后被执行，有异常不会执行
  5. @AfterThrowing ： 异常后通知，此注解标注的通知方法发生异常后执行
  
  示例里使用的是@Around，因为需要在目标方法前记录一次时间，在目标方法后计算一次时间
  >只有@Around环绕通知需要自己调用 ProceedingJoinPoint.proceed() 来让原始方法执行，其他通知不需要考虑目标方法执行
  >@Around环绕通知自己处理原始方法执行位置,也需要把目标方法运行的返回值返回.其他通知不需要
### 切入点表达式
- 对于一个AOP类,里面可能有多个代理方法
  - 使用@Pointcut注解,来做一个公共切入点表达式
    ```java
    @Pointcut("execution(* com.example.service.impl.*.*(..))")
    public void pt(){}//定义切入点

    @Around("pt()")//导入定义好的切入点
    public Object recordTime(ProceedingJoinPoint pjp) throws Throwable{...}
    ```
    public的话,pt也可以被其他类导入
- 两种匹配方法
  1. execution(……)：根据方法的签名来匹配
    execution 主要根据方法的返回值、包名、类名、方法名、方法参数等信息来匹配，语法为：
    execution(访问修饰符 返回值 包名.类名.方法名(方法参数类型全称) throws 异常)
    其中可以省略的部分
    1. 访问修饰符：可省略（比如：public、protected）
    2. 包名.类名： 可省略(不建议)
    3. throws 异常：可省略（注意是方法上声明抛出的异常，不是实际抛出的异常）

    示例:@Around("execution(* com.example.service.impl.*.*(..))")
    也可以通过接口的方式来匹配@Around("execution(* com.example.service.*.*(..))"),表示com.example.service包下的任意接口的任意实现类

    逻辑运算:可以直接把两个"execution(* com.example.service.impl.*.*(..))"用&&(与)或||(或)或!(非)来做复杂匹配
  2. @annotation(……)：根据注解匹配
    - 定义一个自己的注解Annotation
      用来给方法分类
      ```java
      @Target(ElementType.METHOD)
      @Retention(RetentionPolicy.RUNTIME)
      public @interface LogOperation {

      }
      ```
      @Target,设置作用到什么上,这里是作用到方法上
      @Retention,设置什么时候生效,这里是运行时生效
    - 基于注解的方式,要使用注解的全类名
- 通配符
  可以使用通配符描述切入点
  1. `*`：
    单个独立的任意符号，可以通配任意返回值、包名、类名、方法名、任意类型的一个参数，也可以通配包、类、方法名的一部分
    
    示例:`execution(* com.*.service.*.update*(*))`
    表示com下一级的下的service里的任一类的以update开头的有一个参数的方法
    >update*表示以update开头的方法
    >*也可以用来匹配以什么结尾的方法,比如`*e`,表示以e结尾的方法
  2. `..`：
    多个连续的任意符号，可以通配任意层级的包，或任意类型、任意个数的参数
    示例:`execution(* com.itheima..DeptService.*(..))`
    表示com.itheima下任一级包里的DeptService类的任一一个有任意个数参数的方法
### 执行顺序
- 当有多个切面的切入点都匹配到了目标方法，目标方法运行时，多个通知方法都会被执行。
- 执行顺序：
  - 不同切面类中，默认按照切面类的类名字母排序：
    - 目标方法前的通知方法：字母排名靠前的先执行
    - 目标方法后的通知方法：字母排名靠前的后执行
  - 用 @Order(数字) 加在切面类上来控制顺序
    - 目标方法前的通知方法：数字小的先执行
    - 目标方法后的通知方法：数字小的后执行
    - 示例
      ```java
      @Order(5)
      @Aspect
      @Component
      public class RecordTimeApspect{
        ....
      }
      ```
### 连接点
- 获取连接点的信息
  - 对于 @Around 通知，获取连接点信息只能使用 ProceedingJoinPoint
  - 对于其它四种通知，获取连接点信息只能使用 JoinPoint，它是 ProceedingJoinPoint 的父类型

  在AOP方法里定义这个类型的参数就能用了
### 实战(基于AOP来对增删改操作记录日志)
- 需求:
  日志信息包含：操作人、操作时间、执行方法的全类名、执行方法名、方法运行时参数、返回值、方法执行时长
- 获取被AOP代理的方法名,类名,参数
  示例:
  ```java
  operateLog.setClassName(pjp.getTarget().getClass().getName());
  operateLog.setMethodParams(Arrays.toString(pjp.getArgs()));
  operateLog.setMethodName(pjp.getSignature().getName());
  ```
- ThreadLocal与在方法中获取令牌信息
  前端每发起一个请求,从经过filter到底层再到返回filter到返回前端,是一个线程
  ThreadLocal,每一个线程独有的一份存储空间,可以进行添加,返回,删除操作
  - 定义一个操作ThreadLocal的工具类
    ```java
    public class CurrentHolder {

      private static final ThreadLocal<Integer> CURRENT_LOCAL = new ThreadLocal<>();

      public static void setCurrentId(Integer employeeId) {
          CURRENT_LOCAL.set(employeeId);
      }

      public static Integer getCurrentId() {
          return CURRENT_LOCAL.get();
      }

      public static void remove() {
          CURRENT_LOCAL.remove();
      }
  }
  ```
  令牌信息中包括员工id
  于是需要在filter解析后把员工id放入ThreadLocal
  然后在记录日志的地方使用CurrentHolder.getCurrentId()来获取id
  然后返回到filter后要销毁