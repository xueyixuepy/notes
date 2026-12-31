## Vue项目创建
### 环境
node.js
### 创建
- 指令
  - 在工作目录下进入命令提示符
  - 命令提示符中执行npm create vue
    或者指定版本npm create vue@3.3.4
  - 缺少相关包的话会下载
  - 然后命名vue工程
  - 后续选项全部选择'no'
  - 进入新建工程,执行npm install下载相关依赖
### 目录结构
| 文件/文件夹 | 说明 |
| ---- | ---- |
| `.vscode` | vscode 配置目录 |
| `node_modules` | **下载的第三方包存放目录** |
| `public` | 静态资源公共目录 |
| `src` | **源代码存放目录（写代码的文件夹）** |
| ├ `assets` | 静态资源（图片、样式等） |
| ├ `components` | 自定义组件 |
| ├ `App.vue` | 根组件 |
| └ `main.js` | 入口文件 |
| `.gitignore` | git 忽略配置 |
| `index.html` | 首页 html |
| `package-lock.json` | 依赖版本锁定文件 |
| `package.json` | **项目配置文件，包括项目名、版本号、依赖包、版本等** |
| `README.md` | 项目说明文档 |
| `vite.config.js` | Vue 项目的配置信息，如：端口号等 |
### 启动
- 方法
  - 在工程目录下执行npm run dev
  - 在vscode的Nmp脚本里直接使用dev
    ![alt text](image-3.png)
- 进入前端页面
  默认 http://localhost:5173/
### 页面来源
- 默认首页index.html
- index.html又引入了一个js->main.js
- main.js又创建了App.vue的应用实例
### 源代码
- App.vue
  - 三个标签
    - `<script setup></script>`
      定义JS，控制模板部分的数据和行为（JS） 
    - `<template></template>`
      模板,控制页面结构HTML
    - `<style scoped></style>`
      控制当前组件的CSS样式
  - 示例
    ```vue
    <!-- 定义JS，控制模板部分的数据和行为（JS） -->
    <script setup>
    import {ref} from 'vue'


    const message = ref('hello Vue3')

    </script>


    <!-- 模板，控制页面结构（HTML） -->
    <template>
      <h1>{{message}}</h1>
    </template>

    <!-- 当前组件CSS样式 -->
    <style scoped>

    </style>
    ```
    ref函数,声明一个响应式数据,该数据后端改了,前端会立刻变化
    ref返回一个ref对象,里面只有value一个成员
  - 两种api风格
    - 选项式
      ```vue
      <script>
      export default {
        data() { // 声明响应式对象
          return {
            count: 0
          }
        },
        methods: { // 声明方法，可以通过组件实例访问
          increment: function() {
            this.count++ ;
          }
        },
        mounted() { // 声明钩子函数
          console.log('Vue mounted ...');
        }
      }
      </script>
      ```
      可以发现和Vue基础里的用法类似
    - 组合式
      ```vue
      <script setup>
      import { ref, onMounted } from 'vue';
      const count = ref(0); // 声明响应式变量
      function increment(){ // 声明函数
        count.value++;
      }
      onMounted(()=>{ // 声明钩子函数
        console.log('Vue Mounted ...');
      })
      </script>
      ```  
      更接近写代码的形式
      更灵活方便
      函数里没有this了
      自增要用变量里的属性自增
- 导入其他vue
  如果在其他地方还定义了vue,想在页面中使用
  在setup里导入
  import 自定义名 from '相对位置'
  在template里直接
  `<自定义名></自定义名>`就好 
  
### 小案例
- 准备了一个名为EmpList的vue文件,里面准备好了模板
- 需要定义好响应式数据与响应函数
- 做法
  - 在EmpList中做就好,App里面导入
  - 定义name,gender,job等响应式数据
  - 定义userList存放员工信息,也是响应式数据
  - 定义基于axios的数据请求函数
    - 需要下载依赖axios
      npm install axios
    - 导入该依赖
    - 示例
      ```js
      const search = async ()=>{
        const result = await axios.get(`https://web-server.itheima.net/emps/list?name=${name}&gender=${gender}&job=${job}`)
        userList.value = result.data.data;
      }
      ```
      axios本身是异步的,这里用await变成同步的
      使用await的方法需要用async声明
      使用模板字符串来构造请求url
      返回结果封装到userList里
  - 定义一个钩子函数
    进入页面自动查询一次
    `import { ref,onMounted } from 'vue';`
    ```js
    onMounted(()=>{
      search();
    })
    ```
    挂载自动执行search
## ElementPlus
### 安装依赖
- 右键项目文件夹->在集成终端中打开
- 在终端中执行命令`npm install element-plus@2.4.4 --save`
- 使用
  - 在main.js导入依赖
    ```js
    import ElementPlus from 'element-plus'
    import 'element-plus/dist/index.css'
    import zhCn from 'element-plus/es/locale/lang/zh-cn'
    ```
    
  - 对vue应用实例使用对应组件
    ```js
    app.use(ElementPlus,{
      locale: zhCn
    })

    ```
    组件默认信息是原文,需要导入zhCn,设置为中文
### 常见组件
- button
  - 先定义数据
    ButtonProps类型,里面存的是类似字典的数据,要有type键和text键
    ```js
    const buttons = ref<ButtonProps[]>([
    { type: '', text: 'plain' },
    { type: 'primary', text: 'primary' },
    { type: 'success', text: 'success' },
    { type: 'info', text: 'info' },
    { type: 'warning', text: 'warning' },
    { type: 'danger', text: 'danger' },
    ])
    ```
    value是ButtonProps[]类型
    这里直接定义一个数组,方便遍历使用
    >来自import type { ButtonProps } from 'element-plus'
  - 然后使用
    ```xml
    <div class="mb-4">
      <el-button
        v-for="button in buttons"
        :key="button.text"
        :type="button.type"
        text
      >
        {{ button.text }}
      </el-button>
    </div>
    ```
    class内自定义名字,用于设置格式
    `<el-button :key="" :type=""></el-button>`
    v-bind绑定key和type
    v-for遍历
- table
  - 定义数据
    ```js
    const tableData = [
      {
        date: '2016-05-03',
        name: 'Tom',
        address: 'No. 189, Grove St, Los Angeles',
      },
      {
        date: '2016-05-02',
        name: 'Tom',
        address: 'No. 189, Grove St, Los Angeles',
      },
      {
        date: '2016-05-04',
        name: 'Tom',
        address: 'No. 189, Grove St, Los Angeles',
      },
      {
        date: '2016-05-01',
        name: 'Tom',
        address: 'No. 189, Grove St, Los Angeles',
      },
    ]
    ```
    一个数组,里面存json对象,每个json对象就是一行
  - 使用
    ```html
    <el-table :data="tableData" style="width: 100%">
      <el-table-column prop="date" label="Date" width="180" />
      <el-table-column prop="name" label="Name" width="180" />
      <el-table-column prop="address" label="Address" />
    </el-table>
    ```
    使用el-table标签
    榜单表格数据数组,设置表格相对父元素大小
    定义每一列,prop绑定json对象的哪个属性,列名叫什么,列宽是多少
    其它,见官方文档
- Pagination
  - 定义数据
    ```js
    const currentPage4 = ref(4)

    const pageSize4 = ref(100)
    const background = ref(false)
    const disabled = ref(false)
    const handleSizeChange = (val) => {
      console.log(`${val} items per page`)
    }
    const handleCurrentChange = (val) => {
      console.log(`current page: ${val}`)
    }
    ```
    一个当前页面,后续v-modle双向绑定当前页面
    一个页面大小,也是双向绑定页面大小
    background,是否有背景色
    disabled,是否禁用分页
    两个函数,分别是输出当前页面元素数和当前页面
  - 使用
    ```html
    <el-pagination
      v-model:current-page="currentPage4"
      v-model:page-size="pageSize4"
      :page-sizes="[100, 200, 300, 400]"
      :disabled="disabled"
      :background="background"
      layout="total, sizes, prev, pager, next, jumper"
      :total="400"
      @size-change="handleSizeChange"
      @current-change="handleCurrentChange"
    />
    ```
    双向绑定当前页码和页面条目数
    page-sizes定义每页展示条目数的可选项,每页可以100,200,300,400条
    total绑定总记录数
    layout="total, sizes, prev, pager, next, jumper"控制组件,显示总页数,分页条数,上一页,页,下一页,跳转至那一页
    @size-change,绑定一个函数,pageSize改变则调用,输入是pageSize
    @current-change同理
  - dialog
    对话框,用来处理特别任务
    定义数据
    ```js
    const dialogTableVisible = ref(false)

    const gridData = [
      {
        date: '2016-05-02',
        name: 'John Smith',
        address: 'No.1518,  Jinshajiang Road, Putuo District',
      },
      {
        date: '2016-05-04',
        name: 'John Smith',
        address: 'No.1518,  Jinshajiang Road, Putuo District',
      },
      {
        date: '2016-05-01',
        name: 'John Smith',
        address: 'No.1518,  Jinshajiang Road, Putuo District',
      },
      {
        date: '2016-05-03',
        name: 'John Smith',
        address: 'No.1518,  Jinshajiang Road, Putuo District',
      },
    ]
    ```
    设置启用对话框的属性
    这里对话框用来显示一个表格,所以顺便定义表格数据
  - 使用dialog
    ```html
    <div class="flex flex-wrap gap-1">
      <el-button class="!ml-0" plain @click="dialogTableVisible = true">
        Open a Table nested Dialog
      </el-button>
    </div>
    
    <el-dialog v-model="dialogTableVisible" title="Shipping address" width="800">
      <el-table :data="gridData">
        <el-table-column property="date" label="Date" width="150" />
        <el-table-column property="name" label="Name" width="200" />
        <el-table-column property="address" label="Address" />
      </el-table>
    </el-dialog>
    ```
    设置一个按钮,点击了就把dialogTableVisible设置为一
    el-dialog绑定dialogTableVisible
    设置标题,相对父元素宽度
    里面可以放任意形式数据,可以是表格,也可以是提交的表单
- form
  - 定义数据
    ```js
    const formInline = ref({
      user: '',
      region: '',
      date: '',
    })
    const onSubmit = () => {
      console.log('submit!')
    }
    ```
    提交表单数据绑定在一个json对象上
    提交之后做什么
  - 使用  
    ```html
    <el-form :inline="true" :model="formInline" class="demo-form-inline">
      <el-form-item label="Approved by">
        <el-input v-model="formInline.user" placeholder="Approved by" clearable />
      </el-form-item>
      <el-form-item label="Activity zone">
        <el-select
          v-model="formInline.region"
          placeholder="Activity zone"
          clearable
        >
          <el-option label="Zone one" value="shanghai" />
          <el-option label="Zone two" value="beijing" />
        </el-select>
      </el-form-item>
      <el-form-item label="Activity time">
        <el-date-picker
          v-model="formInline.date"
          type="date"
          placeholder="Pick a date"
          clearable
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="onSubmit">Query</el-button>
      </el-form-item>
    </el-form>
    ```
    表单控件后面的clearable，加了后面就有一个x，一键清空输入
    分别是一个输入，一个选项，一个时间选项
    ```html
    <el-date-picker
      v-model="formInline.date"
      type="date"
      placeholder="Pick a date"
      value-format="YYYY-MM-DD"
      clearable
    />
    ```
    >如何指定输出格式:
### 小案例
- 要求
  实现一个分页查询界面
  一行查询表单
  一个分页查询表格
- 如何实现分页查询数据
  - 前端的方式
    不需要在分页查询里绑定表格数据
    而是从总的表格数据中，切分显示的部分，以表格形式显现即可
    ```js
    const pageData = computed(()=>{
      const start = (currentPage.value-1)*pageSize.value;
      const end = start + pageSize.value;
      return tableData.value.slice(start,end);
    })
    ```
    tableData是总数据
    start和end从分页数据中计算，start从0开始
  - 更好的方式是后端实现分页查询，直接从后端获取数据
    需要使用axios。npm install axios
    ```js
    const query = async ()=>{
      const result = await axios.get(`https://web-server.itheima.net/emps/list?name=${emp.value.name}&gender=${emp.value.gender}&job=${emp.value.job}`);
      empList.value = result.data.data;
    }
    //用await确保能收到数据
    const clear = ()=>{
      emp.value.gender="";
      emp.value.name="";
      emp.value.job="";
      query();
    }
    ```
    这里查询的是所有数据，所以依旧要在前端设置分页查询
    ```js
    const pageData = computed(()=>{
      const start = (currentPage.value-1)*pageSize.value;
      const end = start + pageSize.value;
      return empList.value.slice(start,end)
    })
    ```
    使用钩子函数,进入就调用一次查询
    ```js
    onMounted(()=>{
      query();
    })
    ```
- 如何转换表格中的显示
  图片网址要转成图片
  性别和职位代号要转成对应名字
  示例：
  ```html
  <el-table-column  label="头像" >
    <template #default="scope">
      <img :src="scope.row.image">
    </template>
  </el-table-column>
  <el-table-column prop="gender" label="性别" width="150" >
    <template #default="scope">
      {{scope.row.gender == 1?"男":"女"}}
    </template>
  </el-table-column>
  <el-table-column prop="job" label="职位" width="180" >
    <template #default="scope">
      <span v-if="scope.row.job==1">班主任</span> 
      <span v-else-if="scope.row.job==2">教师</span> 
      <span v-else-if="scope.row.job==3">校长</span> 
      <span v-else-if="scope.row.job==4">门卫</span> 
      <span v-else>清洁工</span> 
    </template>
  </el-table-column>
  ```
  >使用了slot作用域插槽
  >#default是v-slot:default的简写，表示把内容放在default位置
  >槽的位置是ElementPlus预留的
  >#default="scope",里面的scope是传递进来的变量,没有的话可以省略
  ```html
  <template #default="scope">
    <img :src="scope.row.image">
  </template>
  ```
  scope是自定义变量名
  这里scope.row就是每行对象
## 整体布局
### ElementPlus布局容器
- Container 布局容器
  - `<el-container>`：外层容器。
  - `<el-header>`：顶栏容器。
  - `<el-aside>`：侧边栏容器。
  - `<el-main>`：主要区域容器。
  - `<el-footer>`：底栏容器。
- 侧边菜单栏
  ```html
  <el-menu
    default-active="2"
    class="el-menu-vertical-demo"
  >
    <el-sub-menu index="1">
      <template #title>
        <el-icon><location /></el-icon>
        <span>班级学员管理</span>
      </template>
      <el-menu-item index="1-1"><el-icon><HelpFilled /></el-icon>班级管理</el-menu-item>
      <el-menu-item index="1-2">学员管理</el-menu-item>
    </el-sub-menu>
  </el-menu>
  ```
  el-menu标签,左侧菜单栏
  el-sub-menu标签,左侧下拉菜单栏
  el-menu-item标签,子菜单
  el-icon标签,插入一个icon符。需要先下载
  index，索引
- vue路由
  实现一个功能，点击某组件，访问某url下路径
  - 基础做法
    ```html
    <router-link to="/index">
      <!-- 首页菜单 -->
      <el-menu-item index="/index">
        <el-icon><Promotion /></el-icon> 首页
      </el-menu-item>

    </router-link>
    ```
    index可以是任意，不影响
    使用router-link，点击后，就自动访问了/index路径
  - ElementPlus的简化
    直接给左侧菜单栏提供了可选参数router，类型是boolen，默认为true
    `<el-menu router></el-menu>`
    然后访问菜单就会自动访问index的路径
  - 显示
    - 显示位置
      ```html
      <router-view></router-view>
      ```
      直接使用标签,访问到路径,其资源就会替换到该位置
      案例里放在layout的右侧展示区
    - 配置路由资源
      ```js
      import { createRouter, createWebHistory } from 'vue-router'
      import IndexView from '@/views/index/index.vue'
      import ClazzView from '@/views/clazz/index.vue'
      import DeptView from '@/views/dept/index.vue'
      import EmpView from '@/views/emp/index.vue'
      import LogView from '@/views/log/index.vue'
      import StuView from '@/views/stu/index.vue'
      import EmpReportView from '@/views/report/emp/index.vue'
      import StuReportView from '@/views/report/stu/index.vue'
      import LayoutView from '@/views/layout/index.vue'
      import LoginView from '@/views/login/index.vue'



      const router = createRouter({
        history: createWebHistory(import.meta.env.BASE_URL),
        routes: [
          {path: '/index', name: 'index', component: IndexView},
          {path: '/clazz', name: 'clazz', component: ClazzView},
          {path: '/stu', name: 'stu', component: StuView},
          {path: '/dept', name: 'dept', component: DeptView},
          {path: '/emp', name: 'emp', component: EmpView},
          {path: '/log', name: 'log', component: LogView},
          {path: '/empReport', name: 'empReport', component: EmpReportView},
          {path: '/stuReport', name: 'stuReport', component: StuReportView},
          {path: '/login', name: 'login', component: LoginView}
        ]

      })

      export default router

      ```
      配置router.js
      导入需要的组件
      导入其它vue
      创建router并路径对应导入的vue组件
      >name不能重复
  - 嵌套路由
    原来的做法是把所有组件放到路由里，然后在layout的index中显示
    然后在App.vue中显示layout的index
    但是登入界面不应当放在右侧展示栏
    所以应当在App.vue中使用`<router-view></router-view>`
    此时配置应当是
    ```js
    routes: [
      {
        path: '/',
        component: LayoutView,
        redirect: "/index",
        name: "",
        children: [
          {path: '/index', name: 'index', component: IndexView},
          {path: '/clazz', name: 'clazz', component: ClazzView},
          {path: '/stu', name: 'stu', component: StuView},
          {path: '/dept', name: 'dept', component: DeptView},
          {path: '/emp', name: 'emp', component: EmpView},
          {path: '/log', name: 'log', component: LogView},
          {path: '/empReport', name: 'empReport', component: EmpReportView},
          {path: '/stuReport', name: 'stuReport', component: StuReportView}
        ]
      },
      {path: '/login', name: 'login', component: LoginView}
    ]
    ```
    对应/index一类的，先访问到/，所以在App.vue里展示layout,然后访问到index,在layout的右侧展示框中路由访问到对应组件
    而对于/login,直接访问到对应组件完整显示
    redirect,只访问到`/`而没有匹配到子路由时,重定向到"/index"
## 部门管理
### 获取全部部门信息
- 要求
  不考虑分页,不考虑查询,一次显示全部
- 数据测试
  - 响应数据
    ```js
    {
      "code": 1,
      "msg": "success",
      "data": [
          {
              "id": 1,
              "name": "学工部",
              "createTime": "2022-09-01T23:06:29",
              "updateTime": "2022-09-01T23:06:29"
          },
          {
              "id": 2,
              "name": "教研部",
              "createTime": "2022-09-01T23:06:29",
              "updateTime": "2022-09-01T23:06:29"
          }
      ]
    }
    ```
  - 测试响应数据（mock服务）
    使用apifox
    新建接口
    编辑
    通过json生成，导入一个json样例
    启用mock服务，就可以在本地创建网址，返回随机的同类响应数据
    也可以用云端mock地址，由apifox提供，但是要登录
    高级用法，可以新建期望。
- 示例
  ```html
  <h1>部门管理</h1>
  <div class = "container">
    <el-button type="primary">添加部门</el-button>
  </div>
  <div class = "container">
    <el-table :data="tableData" border style="width: 100%">
      <el-table-column type="index" label="序号" width="180" />
      <el-table-column prop="name" label="部门名称" width="180" />
      <el-table-column prop="updateTime" label="最后操作时间" />
      <el-table-column  label="操作" >
        <template #default="scope">
          <el-button type="primary">编辑</el-button>
          <el-button type="primary">删除</el-button>
        </template>
      </el-table-column>

    </el-table>
  </div>
  ```
  本质是一个表格
  用模板嵌入的方式处理编辑和删除按钮
  ==`type="index"`使得该列为序号,从1开始,与返回数据id无关==
  ```js
  onMounted(
  ()=>{
    search();
  }
  )

  const search = async ()=>{
    const result =await axios.get("http://127.0.0.1:4523/m1/9121713-8942422-default/dept");
    if(result.data.code){
      tableData.value = result.data.data;
    }
  }
  ```
  获取后端数据
### 封装后端异步请求交互
- 目的
  封装一个模块,专门用来和后端交互与数据处理
- 两层封装
  定义一个请求处理的工具类 request.js
  ```js
  import axios from 'axios'
  //创建axios实例对象
  const request = axios.create({
    baseURL: 'http://127.0.0.1:4523/m1/9121713-8942422-default',
    timeout: 600000
  })

  //axios的响应 response 拦截器
  request.interceptors.response.use(
    (response) => { //成功回调
      return response.data
    },
    (error) => { //失败回调
      return Promise.reject(error)
    }
  )

  export default request
  ```
  - baseURL
    服务器地址
  - axios响应后自动拦截
  - export暴露给别的js使用
  定义一个专门处理部门请求的api接口 dept.js
  ```js
  import request from "../utils/request";

  export const queryAllApi = ()=>request.get('/dept');
  ```
  - 访问/dept后会自动拦截返回并返回返回值
- 调用api
  ```js
  const search = async ()=>{
    const result =await queryAllApi();
    if(result.code){
      tableData.value = result.data;
    }
  }
  ```
  依旧await同步,确保收到响应
  不再需要两个data,工具里设定了返回就是后端返回的json了
- 反代后端服务器
  - 在baseURL中,不再显式指定后端服务器地址
    而是使用一个代理地址,如'/api'
  - 然后在vite.config.js配置代理服务器
    ```js
    server: {
      proxy: {
        '/api': {
          target: 'http://localhost:8080',
          secure: false,
          changeOrigin: true,
          rewrite: (path) => path.replace(/^\/api/, '')
        }
      }
    }
    ```
    访问前端服务器'/api'路径,则会把访问路径交给目标target处理
    因为后端实际上和前端的路径格式差不多,没有'/api',所以需要重新,去掉'/api'
    配置位置见project的vue-tlias-management的vite.config.js
### 前后端连桥
- 启动之前写的后端服务器
  target设置为该服务器地址
  访问/depts
  >暂时没做令牌校验,所以得把后端服务器的filter的WebFilter注解注释,暂时关闭该功能
### 新增部门
- 需求
  一个按钮，点击之后打开对话框，里面是输入部门名称的表单
- 对话框需要复用
  对于部门管理的对话框，都共用一个
  使用一个显示参数
  对话框名称绑定变量
- 页面布局示例
  ```html
  <div class = "container">
    <el-button type="primary" @click="addDept">添加部门</el-button>

    <el-dialog
      v-model="dialogVisible"
      :title="formTitle"
      width="500"
    >

      <el-form :model="dept">
        <el-form-item label="部门名称" label-width="80px">
          <el-input v-model="dept.name" />
        </el-form-item>
      </el-form>
      <template #footer>
         <div class = "dialog-footer">

          <el-button type="primary">取消</el-button>
          <el-button type="primary">确定</el-button>
        </div>  

      </template>

  </el-dialog>
  </div>
  ```
  >使用`<template #footer></template>`插槽,就会插在组件的footer位置
- 请求后端
  ```js
  export const addApi = (dept)=>request.post('/depts',dept);

  ```
  点击确定按钮后
  调用绑定的函数
  访问该接口并传递参数dept,dept已经绑定好了,其name绑定了输入框
  响应成功需要做:提示成功,清除dept里的name,关闭对话框,重新获取部门信息
- 提示信息
  使用ElMessage而不用alert
  ```js
  import {ElMessage} from "element-plus"
  ```
  里面有方法success和error之类的,传递要提示的信息就好
  不会阻塞,自动消失
- 错误信息
  后端返回数据的msg里
  `ElMessage.error(result.msg);`就好

- 表单校验
  对于部门名称要求
  必须填了名称，3-5个字符，
  - 定义rules对象
    一个存储了多条规则的对象
    ```js
    const rules = ref({
      name: [
        { required: true, message: 'Please input Activity name', trigger: 'blur' },
        { min: 3, max: 5, message: 'Length should be 3 to 5', trigger: 'blur' },
      ]
    })
    ```
    比如这个，有一个规则叫“name”，该规则有两条要求：
    - 必填
      鼠标移焦后检查，违反响应message
    - 长度为3-5
      鼠标移焦后检查，违反响应message

  - rules绑定到表单组件上
    ```html
    <el-form :model="dept" :rules = "rules">
      <el-form-item label="部门名称" label-width="80px" prop="name">
        <el-input v-model="dept.name" />
      </el-form-item>
    </el-form>
    ```
    表单绑定rules,后续表单项就可以通过prop调用
    这里表单项绑定了name规则
  - 绑定到提交按钮上
    上述绑定只起到报错作用，而无法阻止提交按钮的提交数据
    因此需要在提交按钮绑定的监测函数上对校验做处理
    准备一个响应式对象，将其绑定到表单上,比如deptFormRef
    ```html
    <el-form :model="dept" :rules = "rules" ref="deptFormRef"></el-form>
    ```
    当发生表单校验时,deptFormRef就会有值
    然后在提交按钮的函数中做处理
    ```js
    const save = async()=>{
      if(!deptFormRef.value) return;
      deptFormRef.value.validate(async (valid)=>{
        if(valid){
          //原提交或报错操作
        }
        else{
          ElMessage.error('表单校验不通过')
        }
      })
    }
    ```
    没发生校验则什么都不处理,之前做的校验监听是鼠标失焦就会校验,所以一定会发生
    validate函数,该对象的一个方法,需要传入一个函数,需要有参数
    参数为真表示校验通过

- 重启表单
  当每次点击新增按钮时,过去的校验信息和部门名称应当清空
  ```js
  const addDept = ()=>{
    dialogVisible.value = true;
    formTitle.value = "新增部门"

    if(deptFormRef.value){
      deptFormRef.value.resetFileds();
    }
    dept.value.name="";
  }
  ```
  这是点击按钮后执行的函数
  新增了清空校验信息和部门名称功能
### 修改部门
- 需求
  查询回显：根据id在输入框中显示部门名称
  提交修改

- 查询回显
  **虽然表格中没有显示id，但是表格组件里每行其实有id属性，可以通过scrope.row.id获取**
  在编辑按钮绑定一个函数,输入参数scrope.row.id
  修改对话框名称
  判断是否查询成功,成功则显示,不成功报错
  每次点开都要清空约束报错信息
  ```js
  export const queryByIdApi = (id)=>request.get(`/depts/${id}`);

  ```
  ```js
  const editDept=async (id)=>{
    formTitle.value = "编辑部门"
    dialogVisible.value = true;

    if(deptFormRef.value){
      deptFormRef.value.resetFields();
    }
    const result =  await queryByIdApi(id);
    if(result.code){
      dept.value.name=result.data.name;
      dept.value.id = id;
    }
    else{
      ElMessage.error(result.msg);
    }
  }
  ```
- 提交修改
  直接复用新增部门的save函数
  做一个判断,有id则是修改,没id则是提交,这样就好
  提交成功后需要额外去掉id信息

### 删除部门
- 需求
  根据id删除部门
  需要弹出确认框
- 实现
  不再复用之前的对话框
  使用ElementPlus的ElMessageBox组件自带的功能，弹出一个确认框
  ```js
  const deleteDept = (id)=>{
    ElMessageBox.confirm(
      '确认要删除该部门吗?',
      '删除部门',
      {
        confirmButtonText: '确认',
        cancelButtonText: '取消',
        type: 'warning',
      }
    )
    .then(async() => {
      const result = await deleteByIdApi(id);
      if(result.code){
        ElMessage({
          type: 'success',
          message: '删除成功',
        });
        search();
      }
      else{
        ElMessage({
          type: 'info',
          message: result.msg,
        })
      }
    })
    .catch(() => {
      ElMessage({
        type: 'info',
        message: '已取消',
      })
    })
  }
  ```
  该组件方法自带标题,提示信息,取消和确认按钮
  then中处理确认操作

