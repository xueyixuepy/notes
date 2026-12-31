<script setup>
import { ref,onMounted } from 'vue';
import { addApi, queryAllApi,queryByIdApi,editByIdApi, deleteByIdApi } from '../../api/dept';
import axios from "axios"
import {ElMessage,ElMessageBox} from "element-plus"
onMounted(
  ()=>{
    search();
  }
)

const search = async ()=>{
  const result =await queryAllApi();
  if(result.code){
    tableData.value = result.data;
  }
}

const formTitle = ref("")

const addDept = ()=>{
  dialogVisible.value = true;
  formTitle.value = "新增部门"

  if(deptFormRef.value){
    deptFormRef.value.resetFields();
  }
  dept.value.name="";
}

const save = async()=>{
  if(!deptFormRef.value) return;
  deptFormRef.value.validate(async (valid)=>{
    if(valid){
      let result;
      if(dept.value.id){
        result= await editByIdApi(dept.value);
      }
      else{
        result = await addApi(dept.value);
      }
      if(result.code){
        //提示操作成功
        ElMessage.success("添加成功")
        //清空name和id
        dept.value.name="";
        dept.value.id=null;
        
        //关闭对话框
        dialogVisible.value = false; 
        //刷新页面,即重新查询
        search();
      }
      else{
        ElMessage.error(result.msg);

      }
    }
    else{
      ElMessage.error('表单校验不通过')
    }
  })



}

const tableData = ref([])
const dialogVisible = ref(false)
const dept = ref({
  "name": "",
  "id": ""
})

const rules = ref({
  name: [
    { required: true, message: '请输入部门名称', trigger: 'blur' },
    { min: 3, max: 5, message: '名称应当3-5个字', trigger: 'blur' },
  ]
})

const deptFormRef = ref();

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

const cancel = ()=>{
  dialogVisible.value = false;
}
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

</script>

<template>
  <h1>部门管理</h1>
  <div class = "container">
    <el-button type="primary" @click="addDept">添加部门</el-button>

    <el-dialog
      v-model="dialogVisible"
      :title="formTitle"
      width="500"
    >

      <el-form :model="dept" :rules = "rules" ref="deptFormRef">
        <el-form-item label="部门名称" label-width="80px" prop="name">
          <el-input v-model="dept.name" />
        </el-form-item>
      </el-form>
      <template #footer>
         <div class = "dialog-footer">

          <el-button type="primary" @click="cancel">取消</el-button>
          <el-button type="primary" @click="save">确定</el-button>
        </div>  

      </template>

  </el-dialog>
  </div>
  <div class = "container">
    <el-table :data="tableData" border style="width: 100%">
      <el-table-column type="index" label="序号" width="180" />
      <el-table-column prop="name" label="部门名称" width="180" />
      <el-table-column prop="updateTime" label="最后操作时间" />
      <el-table-column  label="操作" >
        <template #default="scope">
          <el-button type="primary" @click="editDept(scope.row.id)">编辑</el-button>
          <el-button type="primary" @click="deleteDept(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>

    </el-table>
  </div>
</template>

<style scoped>
.container{
  margin: 20px 0px;
}
.dialog-footer{
  display: flex;
  justify-content: center; /* 两个按钮作为一组，整体水平居中 */
  align-items: center;     /* 垂直方向居中对齐 */
  gap: 10%;               /* 两个按钮之间的间距 */
}
</style>
