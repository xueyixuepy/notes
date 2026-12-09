## JDBC
操作关系型数据库的一套API
具体实现由数据库厂商实现
### 1.依赖
- 先启动一个普通maven项目
- 导入依赖
  ```xml
  <dependencies>
      <dependency>
          <groupId>com.mysql</groupId>
          <artifactId>mysql-connector-j</artifactId>
          <version>8.0.33</version>
      </dependency>

      <dependency>
          <groupId>org.junit.jupiter</groupId>
          <artifactId>junit-jupiter</artifactId>
          <version>5.9.3</version>
          <scope>test</scope>
      </dependency>

      <dependency>
          <groupId>org.projectlombok</groupId>
          <artifactId>lombok</artifactId>
          <version>1.18.30</version>
      </dependency>
  </dependencies>
  ```
### 2.连接与使用UPDATE的SQL语句
- 示例
  见project里的db01里的test
  ```java
  //1.注册驱动
  Class.forName("com.mysql.cj.jdbc.Driver");//
  //2.获取数据库连接
  String url = "jdbc:mysql://localhost:3306/jdbc01";//`jdbc:mysql:` 就是 JDBC 规定的、专门用来识别 MySQL 数据库的标记头。
  String username = "root";
  String password = "123456";
  Connection connection = DriverManager.getConnection(url,username,password);
  
  //3.获取SQL语句执行对象
  Statement statement = connection.createStatement();
  
  //执行SQL，返回影响的记录数
  int count = statement.executeUpdate("update user set age = 25 where id = 1");
  System.out.println("SQL执行完毕影响的记录数:"+ count);
  
  //释放资源
  statement.close();
  connection.close(); 
  ```
- 说明
  - `Class.forName(全类名)`
    Java 反射方法，作用：**把这个类加载到 JVM，执行这个类的静态代码块**。
### 3.查询语句,连接->执行->结果
- Connection
  ```java
  Connection conn = DriverManager.getConnection(url,username,password);
  ```
- Statement
  - PreparedStatement
    ```java
    String sql = "";
    PreparedStatement stmt = conn.prepareStatement(sql);
    ```
    Statement的升级版

- ResultSet
  ```java
  ResultSet rs = stmt.executeQuery();
  ```
  - 指向
    实例里有方法next();
    效果是从当前行下移动一行,并判断当前行是否为有效行,否则返回false
    刚开始rs指向第一行之前,执行一次next(),当前rs指向第一行
  - 获取结果
    实例有方法getInt(),getString()一类的方法
- 示例:
  ```java
  @Test 
  public void testQuery() throws Exception{
    //1.注册驱动
    Class.forName("com.mysql.cj.jdbc.Driver");
    //2.获取数据库连接
    String url = "jdbc:mysql://localhost:3306/jdbc01";//`jdbc:mysql:` 就是 JDBC 规定的、专门用来识别 MySQL 数据库的标记头。
    String username = "root";
    String password = "123456";
    Connection conn = DriverManager.getConnection(url,username,password);
    
    //3.获取SQL语句执行对象
    String sql = "SELECT id,username,password,name,age FROM user WHERE username = ? AND password = ?";
    PreparedStatement stmt = conn.prepareStatement(sql);
    
    stmt.setString(1,"daqiao");
    stmt.setString(2,"123456");

    //4.执行语句并获得返回对象
    ResultSet rs = stmt.executeQuery();
    while(rs.next()){
      User user = new User(
        rs.getInt("id"),
        rs.getString("username"),
        rs.getString("password"),
        rs.getString("name"),
        rs.getInt("age")
      );
      System.out.println(user);
    }
    
    //释放资源
    rs.close();
    stmt.close();
    conn.close(); 

  }
  ```
  - 说明
    用setString方法来对?占位符进行操作,对模板操作,防止sql注入.具体其实是sql语句使用预编译,然后把后面两个参数作为参数传入
    调用一次next()后才指向第一行
    资源释放从下到上
## MyBatis
### 1.导入依赖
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
### 2.配置连接
- 位置
  main\resource\application.properties
- 配置
  新增这些,配置好地址,驱动,账号密码就好
  ```
  spring.datasource.url=jdbc:mysql://localhost:3306/jdbc01
  spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
  spring.datasource.username=root
  spring.datasource.password=123456
  ```
  ```
  #配置mybatis的日志输出，检索和返回会在控制台生成了
  mybatis.configuration.log-impl=org.apache.ibatis.logging.stdout.StdOutImpl

  ```

### 3.操作数据库
- 在类上使用@Mapper注解
- 查询
  在类方法上使用@Select()注解
- 示例
  见mybatis01
  ```java
  @Mapper 
  public interface UserMapper{

    @Select("SELECT * FROM user")
    public List<User> findAll();
  }
  ```
  应用程序在运行时，会自动的为该**接口**创建一个实现类对象（代理对象），并且会自动将该实现类对象存入IOC容器 
  调用findAll(),就是会执行那个SELECT语句并返回一个List<User>对象
  ```java
  @Autowired 
	private UserMapper userMapper;

	@Test
	public void testFindAll() {
		List<User> userList = userMapper.findAll();
		userList.forEach(user->System.out.println(user));
		
	}
  ```
  然后就可以使用了，在**测试**用例中

 ### 4.数据库连接池
- 作用
  管理数据库连接
  允许程序重复使用一个数据库连接
  释放长时间未使用的数据库连接
- 常用有两类
  一是SpringBoot默认的Hikari
  二是阿里的Druid
- 可以把连接池切换为阿里的

### 5.增删改查
- 删
  ```java
  @Delete("delete from user where id = #{id}")
  public void deleteById(Integer id);
  ```
  >#{}占位符,可以传参,同时是预编译形式
  >**单个参数**可以这样
  ![alt text](image-14.png)
- 增
  ```java
  @Insert("INSERT INTO user(username,password,name,age) values  (#{username},#{password},#{name},#{age})")
  public void insert(User user);
  ```
  >直接用类型注入,键赋值,没有的则是null
  >id会自增
  ```java
  @Test 
	public void testInsert(){
		User user = new User(null,"gaoyuanyuan","666888","高圆圆",18);
		userMapper.insert(user);
	}
  ```
  测试里这样写
- 更新
  @Update
  同理
- 查
  ```java
  @Select("SELECT * FROM user WHERE username = #{username} AND password = #{password}")
  public List<User> selectByUAP(@Param("username") String username,@Param("password") String password);
  }
  ```
  ```java
  @Test 
	public void testFindAllByUsernameAndPasssword(){
		List<User> userList = userMapper.selectByUAP("lvbu","123456");
		System.out.print(userList);
	}
  ```
  测试用例

>如果不使用类的方法要使用多个参数,不能直接取名对应,没法识别,是按顺序注入
>要使用@Param("")注解来给形参取个注入名
### 6.XML注解定义SQL语句
- 可以使用XML配置SQL语句
- 位置要放在Resource下，XML文件要放在和需要用到的java同包名下，文件名也要一致
  id名和方法名一致，返回类型也要指定
  示例
  ![alt text](image-17.png)
- xml基本格式
  ```xml
  <?xml version="1.0" encoding="UTF-8" ?>
  <!DOCTYPE mapper
    PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN"
    "https://mybatis.org/dtd/mybatis-3-mapper.dtd">
  <mapper namespace="">
    <select id="" resultType="">

    </select>
  </mapper>
  ```
  namespace和类的完全限定名一致
  id和方法名一致,
  resultType表示返回的单条行的封装类型，如果用自己的类，也要是完全限定名
  >鼠标放在类上,右键,有复制完全限定名的选项
- XML和注解方式二选一，不能同时用
- 指定XML存放位置
  在application.properties中新增条目
  ```
  #指定XML映射配置文件的位置
  mybatis.mapper-locations=classpath:mapper/*.xml
  ```
  这样写,则XML存进resources\mapper下就可以了
  mapper也可以是其他的
## springBoot的配置文件
### 1.有三种
  properties、yaml、yml类型
### 2.properties
  - 固定为application.properties
  - 在resources下
    key=value的形式
    比如配置数据库连接
    ```
    spring.datasource.url=jdbc:mysql://localhost:3306/jdbc01
    spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
    spring.datasource.username=root
    spring.datasource.password=123456
    ```
  - 缺点:
    层次结构不清晰,url,driver之类的同属一个父级,但要分开写
### 3.yaml和yml
  - 格式都一样,一般用yml
  - key:value的形式
    示例
    ```yml
    spring:
      datasource:
        driver-class-name: com.mysql.cj.jdbc.Driver
        url:jdbc:jdbc: mysql://localhost:3306/jdbc01
        username: root
        password: 123456
    ```
    **数值前面要有空格作为分隔符**
    用空格缩进表示层级关系,空格数不重要,但是同级要对齐
    `#`是注释符
    如何定义数组、集合等
    ```yml
    list:
      - l1
      - l2
      - l3
    ```
    >在yml格式的配置文件中，如果配置项的值是以0开头的，值需要使用''引起来（不只是0引起来），因为以0开头在yml中表示8进制的数据。
  - 层次清晰
  - 示例
    原转yml格式
    ```yml
    spring:
      application:
        name: mybatis01
      #数据库的连接信息
      datasource:
        url: jdbc:mysql://localhost:3306/jdbc01
        driver-class-name: com.mysql.cj.jdbc.Driver
        username: root
        password: 123456
      #Mybatis的相关配置
      mybatis:
        configuration:
          log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
    ```