## 说明
只记录新东西
## 项目框架
- springBoot框架
- maven包管理
- 三层解耦合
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
- 获取路径参数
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

## 根据ids删除员工
### 前端传来的数据
- 方式
  GET
- 查询参数
  /emps?ids=1,2,3
  
- 接收方法
  传来的实际上是字符串"1,2,3",字段名为ids
  public Result deleteByIds(@RequestParam String ids)
  然后交给Service去分割,对每个id都调用一次Mapper的deleteByid
  >如果前端传的是`ids=1&ids=2&ids=3`,则可以直接类型转换@RequestParam List<Integer> ids
