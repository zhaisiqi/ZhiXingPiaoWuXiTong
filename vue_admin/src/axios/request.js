import axios from 'axios';
import store from '@/store/index'
import { notification } from 'ant-design-vue';
import router from '@/router'
// 创建axios的实例
const instance = axios.create({
    baseURL: process.env.VUE_APP_SERVER_URL,
    timeout: 60000,
});

// 添加请求拦截器
instance.interceptors.request.use(function (config) {
    return config;
  }, function (error) {
    return Promise.reject(error);
  });

// 添加响应拦截器
instance.interceptors.response.use(function (response) {
    return response;
  }, function (error) {
    console.log("请求错误：",error)
    return Promise.reject(error);
  });
export default instance;