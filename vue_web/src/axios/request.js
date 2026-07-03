import axios from 'axios';
import store from '@/store/index'
import { notification } from 'ant-design-vue';
import router from '@/router'
// 创建axios的实例
const instance = axios.create({
    baseURL: process.env.VUE_APP_SERVER_URL,
    // timeout: 10000
});

// 添加请求拦截器
instance.interceptors.request.use(function (config) {
    //获取token
    let token = store.state.member.token;
    //如果token存在则在请求头中加入token
    if(token){
      config.headers.token =  token;
    }
    return config;
  }, function (error) {
    return Promise.reject(error);
  });

// 添加响应拦截器
instance.interceptors.response.use(function (response) {
    return response;
  }, function (error) {
    console.log("请求错误：",error)
    const response = error.response;
    const status = response.status;
    if(status === 401){
      console.log("token失效，请重新登录");
      store.commit("setMember",{});
      notification.error({description:"未登录或登录超时！"})
      router.push("/login");
    }
    return Promise.reject(error);
  });
export default instance;