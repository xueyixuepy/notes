
<!-- 定义JS，控制模板部分的数据和行为（JS） -->
<script setup>
import {ref} from 'vue'
import EmpList from './views/EmpList.vue';


const message = ref('hello Vue3')

</script>


<!-- 模板，控制页面结构（HTML） -->
<template>
  <!-- <h1>{{message}}</h1> -->
  <EmpList></EmpList>
</template>

<!-- 当前组件CSS样式 -->
<style scoped>

</style>
