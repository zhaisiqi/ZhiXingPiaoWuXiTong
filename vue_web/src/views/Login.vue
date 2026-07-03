<template>
  <a-row class="login">
    <a-col :span="8" :offset="8" class="login-main">
      <h1 style="text-align: center">智能高铁票务系统</h1>
      <a-form :model="loginForm" name="basic" autocomplete="off" @finish="onFinish" @finishFailed="onFinishFailed">
        <a-form-item label="" name="mobile" :rules="[{ required: true, message: '请输入手机号!' }]">
          <a-input v-model:value="loginForm.mobile" placeholder="手机号" />
        </a-form-item>

        <a-form-item label="" name="code" :rules="[{ required: true, message: '请输入验证码!' }]">
          <a-input v-model:value="loginForm.code">
            <template #addonAfter>
              <a @click="sendCode">获取验证码</a>
            </template>
          </a-input>
        </a-form-item>

        <a-form-item>
          <a-button type="primary" block @click="login">登录</a-button>
        </a-form-item>

      </a-form>
    </a-col>
  </a-row>
</template>
<script setup lang="js">
import { reactive } from 'vue';
import { useRouter } from 'vue-router';
import store from '@/store';
import request from '@/axios/request';
import { notification } from 'ant-design-vue';
const loginForm = reactive({
  mobile: '13000000000',
  code: '',
});

const router = useRouter();

const onFinish = values => {
  console.log('Success:', values);
};

const onFinishFailed = errorInfo => {
  console.log('Failed:', errorInfo);
};

//根据手机号点击发送验证码
const sendCode = () => {
  request.post("/member/member/sendCode", {
    mobile: loginForm.mobile
  }).then(res => {
    //请求之后从后端获取验证码的值
    if(res.data.code == 1){
      notification.success({description:'验证码发送成功！'})
      loginForm.code = res.data.data;
    }else{
      notification.error({description:'验证码发送失败！'})
    }
  })
};

//点击进行登录的处理事件
const login = () => {
    request.post("/member/member/login",{
    mobile:loginForm.mobile,
    code:loginForm.code
  }).then(res=>{
    if(res.data.code == 1){
      notification.success({description:'登录成功！'})
      console.log("获取的数据为：",res.data.data)
      //将数据存储在sessionStorage中，这样刷新页面的时候就会有数据而不是空
      sessionStorage.setItem('member',JSON.stringify(res.data.data))
      //将数据保存在store中
      store.commit('setMember',res.data.data)
      router.push('/welcome');
    }else{
      notification.error({description:'登录失败！'})
    }
  })
}
</script>
<style scoped>
.login-main h1 {
  font-size: 25px;
  font-weight: bold;
}

.login-main {
  margin-top: 100px;
  padding: 40px 40px 30px;
  border: 2px solid grey;
  border-radius: 10px;
  background-color: #fcfcfc;
}
</style>