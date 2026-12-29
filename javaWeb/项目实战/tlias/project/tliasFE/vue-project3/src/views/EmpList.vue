<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import type { ButtonProps } from 'element-plus'
import type { ComponentSize } from 'element-plus'
import axios from "axios"




const emp = ref({
  "name": "",
  "gender": "",
  "job":""

})
const empList = ref([])
onMounted(()=>{
  query();
})

const query = async ()=>{
  const result = await axios.get(`https://web-server.itheima.net/emps/list?name=${emp.value.name}&gender=${emp.value.gender}&job=${emp.value.job}`);
  empList.value = result.data.data;
}
const clear = ()=>{
  emp.value.gender="";
  emp.value.name="";
  emp.value.job="";
  query();
}

const currentPage = ref(1)
const pageSize = ref(4)
const total = computed(() => empList.value.length)

const handleSizeChange = ()=>{

}
const handleCurrentChange = ()=>{

}
const pageData = computed(()=>{
  const start = (currentPage.value-1)*pageSize.value;
  const end = start + pageSize.value;
  return empList.value.slice(start,end)
})



</script>

<template>
  <div id ="container" >
    <div id="query">
    <el-form :inline="true" :model="emp" class="demo-form-inline">
      <el-form-item label="姓名">
        <el-input v-model="emp.name" placeholder="请输入姓名" clearable />
      </el-form-item>
      <el-form-item label="性别">
        <el-select
          v-model="emp.gender"
          placeholder="请选择性别"
          clearable
        >
          <el-option label="男" value="1" />
          <el-option label="女" value="2" />
        </el-select>
      </el-form-item>
      <el-form-item label="职位">
        <el-select
          v-model="emp.job"
          placeholder="请选择职位"
          clearable
        >
          <el-option label="班主任" value="1" />
          <el-option label="教师" value="2" />
          <el-option label="校长" value="3" />
          <el-option label="门卫" value="4" />
          <el-option label="清洁工" value="5" />

        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="query">查询</el-button>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="clear">清空</el-button>
      </el-form-item>
    </el-form>
    </div>
    <div id="list">
      <el-table :data="pageData" style="width: 100%">
        <el-table-column prop="id" label="ID" width="150" />
        <el-table-column prop="name" label="姓名" width="180" />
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
        <el-table-column prop="entrydate" label="入职日期" />
        <el-table-column prop="updatetime" label="更新时间" />

      </el-table>
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[1, 2, 3, 4]"
        :size="size"
        :disabled="disabled"
        :background="background"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </div>


</template>

<style scoped>
#container{
  width: 70%;
  margin-left: 15%;
  margin-right: 15%;
}
</style>
