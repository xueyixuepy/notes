<script setup>
import { ref,onMounted } from 'vue';
import { queryAllApi } from '../../api/dept';
import axios from "axios"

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

const tableData = ref([])
const addDialogVisible = ref(false)
const dept = ref({
  "name": ""
})
</script>

<template>
  <h1>部门管理</h1>
  <div class = "container">
    <el-button type="primary" @click="addDialogVisible = true">添加部门</el-button>

    <el-dialog
      v-model="addDialogVisible"
      title="Tips"
      width="500"
    >

      <el-form :model="dept">
        <el-form-item label="部门名称" label-width="80px">
          <el-input v-model="dept.name" />
        </el-form-item>
      </el-form>


    </el-dialog>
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
</template>

<style scoped>
.container{
  margin: 20px 0px;
}

</style>
