<template>
  <a-layout-sider width="200" style="background: #fff">
    <a-menu
        v-model:selectedKeys="selectedKeys"
        :openKeys="['member','business','base','batch']"
        mode="inline"
        :style="{ height: '100%', borderRight: 0 }"
    >
      <a-menu-item key="/welcome">
        <router-link to="/welcome">
          <coffee-outlined /> &nbsp; 欢迎
        </router-link>
      </a-menu-item>
        <a-sub-menu key="member">
        <template #title>
          <span>
            <UnorderedListOutlined />
            会员管理
          </span>
        </template>
        <a-menu-item key="/adminMember/ticket">
          <router-link to="/adminMember/ticket">
            <MenuUnfoldOutlined /> &nbsp; 会员车票
          </router-link>
        </a-menu-item>
      </a-sub-menu>
      <a-sub-menu key="business">
        <template #title>
          <span>
            <UnorderedListOutlined />
            业务管理
          </span>
        </template>
         <a-menu-item key="/adminBusiness/confirmOrder">
          <router-link to="/adminBusiness/confirmOrder">
            <MenuUnfoldOutlined /> &nbsp; 订单信息
          </router-link>
        </a-menu-item>
        <a-menu-item key="/adminBusiness/dailyTrainTicket">
          <router-link to="/adminBusiness/dailyTrainTicket">
            <MenuUnfoldOutlined /> &nbsp; 车票信息
          </router-link>
        </a-menu-item>
        <a-menu-item key="/adminBusiness/dailyTrain">
          <router-link to="/adminBusiness/dailyTrain">
            <MenuUnfoldOutlined /> &nbsp; 每日车次
          </router-link>
        </a-menu-item>
         <a-menu-item key="/adminBusiness/dailyTrainStation">
          <router-link to="/adminBusiness/dailyTrainStation">
            <MenuUnfoldOutlined /> &nbsp; 每日车站
          </router-link>
        </a-menu-item>
         <a-menu-item key="/adminBusiness/dailyTrainCarriage">
          <router-link to="/adminBusiness/dailyTrainCarriage">
            <MenuUnfoldOutlined /> &nbsp; 每日车厢
          </router-link>
        </a-menu-item>
         <a-menu-item key="/adminBusiness/dailyTrainSeat">
          <router-link to="/adminBusiness/dailyTrainSeat">
            <MenuUnfoldOutlined /> &nbsp; 每日座位
          </router-link>
        </a-menu-item>
      </a-sub-menu>
      <a-sub-menu key="base">
        <template #title>
          <span>
            <UnorderedListOutlined />
            基础管理
          </span>
        </template>
        <a-menu-item key="/station">
          <router-link to="/station">
            <user-outlined /> &nbsp; 车站管理
          </router-link>
        </a-menu-item>
        <a-menu-item key="/train">
          <router-link to="/train">
            <user-outlined /> &nbsp; 火车管理
          </router-link>
        </a-menu-item>
        <a-menu-item key="/trainStation">
          <router-link to="/trainStation">
            <user-outlined /> &nbsp; 火车车站
          </router-link>
        </a-menu-item>
        <a-menu-item key="/trainCarriage">
          <router-link to="/trainCarriage">
            <user-outlined /> &nbsp; 火车车厢
          </router-link>
        </a-menu-item>
        <a-menu-item key="/trainSeat">
          <router-link to="/trainSeat">
            <user-outlined /> &nbsp; 火车座位
          </router-link>
        </a-menu-item>
      </a-sub-menu>
       <a-sub-menu key="batch">
        <template #title>
          <span>
            <UnorderedListOutlined />
            跑批管理
          </span>
        </template>
        <a-menu-item key="/batchJob">
          <router-link to="/batchJob">
            <MenuUnfoldOutlined /> &nbsp; 任务管理
          </router-link>
        </a-menu-item>
      </a-sub-menu>
       <a-menu-item key="/about">
        <router-link to="/about">
          <user-outlined /> &nbsp; 关于我们
        </router-link>
      </a-menu-item>
    </a-menu>
  </a-layout-sider>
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