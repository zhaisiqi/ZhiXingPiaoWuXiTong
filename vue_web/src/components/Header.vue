<template>
    <div>
        <a-layout-header class="header">
            <div style="color: white; float: left; font-size: 18px;margin-right: 40px;" >
                <span>高铁票务系统</span>
            </div>
            <div style="float: right; color: white;">
                您好：{{ member.mobile }}&nbsp;&nbsp;
                <router-link to="/login">
                    退出登录
                </router-link>
            </div>
            <a-menu v-model:selectedKeys="selectedKeys" theme="dark" mode="horizontal" :style="{ lineHeight: '64px' }">
                <a-menu-item key="/welcome">
                    <router-link to="/welcome">
                        <coffee-outlined/> &nbsp; 欢迎用户
                    </router-link>
                </a-menu-item>
                <a-menu-item key="/passenger">
                    <router-link to="/passenger">
                        <user-outlined /> &nbsp; 乘车人管理
                    </router-link>
                </a-menu-item>
                <a-menu-item key="/ticket">
                    <router-link to="/ticket">
                        <user-outlined /> &nbsp; 车票查询
                    </router-link>
                </a-menu-item>
                  <a-menu-item key="/myTicket">
                    <router-link to="/myTicket">
                        <user-outlined /> &nbsp; 本人车票
                    </router-link>
                </a-menu-item>
                 <a-menu-item key="/myOrder">
                    <router-link to="/myOrder">
                        <user-outlined /> &nbsp; 我的订单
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
import store from '../store/index.js'
import router from '@/router/index.js';
const selectedKeys = ref([])

//使用监听器，监听路由的变化，来改变选中的状态
watch(()=>router.currentRoute.value.path,(newValue)=>{ 
    selectedKeys.value = [];
    selectedKeys.value.push(newValue);
},{immediate:true})
const member = store.state.member;
</script>
<style></style>