<template>
    <div>
        <a-layout-sider width="200" style="background: #fff">
            <a-menu v-model:selectedKeys="selectedKeys" v-model:openKeys="openKeys" mode="inline"
                :style="{ height: '100%', borderRight: 0 }">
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
        </a-layout-sider>
    </div>
</template>
<script setup>
import router from '@/router';
import { UserOutlined,CoffeeOutlined} from '@ant-design/icons-vue';
import { ref , watch} from 'vue';
const selectedKeys = ref([])
const openKeys = ref(['sub1']);

//使用监听器监听路由的变化，改变选中的状态
watch(()=>router.currentRoute.value.path,(newValue)=>{ 
    selectedKeys.value = [];
    selectedKeys.value.push(newValue);
},{immediate:true})
</script>
<style scoped>
#components-layout-demo-top-side-2 .logo {
  float: left;
  width: 120px;
  height: 31px;
  margin: 16px 24px 16px 0;
  background: rgba(255, 255, 255, 0.3);
}

.ant-row-rtl #components-layout-demo-top-side-2 .logo {
  float: right;
  margin: 16px 0 16px 24px;
}

.site-layout-background {
  background: #fff;
}
</style>