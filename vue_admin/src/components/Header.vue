<template>
    <div>
        <a-layout-header class="header">
            <div class="logo">
            <router-link to="/welcome" style="color: white; font-size: 18px">
                高铁票务系统
            </router-link>
            </div>
            <div style="float: right; color: white;text-align: center;">
                欢迎使用智能高铁票务系统
            </div>
            <a-menu v-model:selectedKeys="selectedKeys" theme="dark" mode="horizontal" :style="{ lineHeight: '64px' }">
                <a-menu-item key="/welcome">
                    <router-link to="/welcome">
                        <coffee-outlined/> &nbsp; 欢迎
                    </router-link>
                </a-menu-item>
                 <a-menu-item key="/=adminMember/ticket">
                    <router-link to="/adminMember/ticket">
                        <user-outlined /> &nbsp; 会员管理
                    </router-link>
                </a-menu-item>
                <a-menu-item key="/adminBusiness/dailyTrain">
                    <router-link to="/adminBusiness/dailyTrain">
                        <user-outlined /> &nbsp; 业务管理
                    </router-link>
                </a-menu-item>
                 <a-menu-item key="/station">
                    <router-link to="/station">
                        <user-outlined /> &nbsp; 基础管理
                    </router-link>
                </a-menu-item>
                <a-menu-item key="/batchJob">
                    <router-link to="/batchJob">
                        <user-outlined /> &nbsp; 跑批管理
                    </router-link>
                </a-menu-item>
                <a-menu-item key="/about">
                    <router-link to="/about">
                        <coffee-outlined/> &nbsp; 关于我们
                    </router-link>
                </a-menu-item>
                
            </a-menu>
        </a-layout-header>
    </div>
</template>
<script setup>
import { UserOutlined,CoffeeOutlined } from '@ant-design/icons-vue';
import { ref,watch } from 'vue';
import router from '@/router/index.js';
const selectedKeys = ref([])

//使用监听器，监听路由的变化，来改变选中的状态
watch(()=>router.currentRoute.value.path,(newValue)=>{ 
    selectedKeys.value = [];
    selectedKeys.value.push(newValue);
},{immediate:true})
</script>
<style scoped>
.logo {
  float: left;
  height: 31px;
  width: 150px;
  color: white;
  font-size: 20px;
}
</style>