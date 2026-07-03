import { createRouter, createWebHistory } from 'vue-router'
import store from '../store'
import { notification } from 'ant-design-vue'
const routes = [
  {
    path: '/login',
    name: 'login',
    //使用懒加载的形式进行路由的跳转
    component:()=>import('../views/Login.vue')
  },
  {
    path: '/',
    name: 'home',
    component: ()=>import('../views/Home.vue'),
    meta:{
      loginReuired:true
    },
    children:[
      {
        path:'/welcome',
        name:'welcome',
        component: ()=>import('../views/home/Welcome.vue')
      },
      {
        path:'/passenger',
        name:'passenger',
        component: ()=>import('../views/home/Passenger.vue')
      },
      {
        path:'/ticket',
        name:'ticket',
        component: ()=>import('../views/home/Ticket.vue')
      },
      {
        path:'/order',
        name:'order',
        component: ()=>import('../views/home/Order.vue')
      },
      {
        path:'/about',
        name:'about',
        component: ()=>import('../views/home/About.vue')
      },
      {
        path:'/myTicket',
        name:'myTicket',
        component: ()=>import('../views/home/MyTicket.vue')
      },{
        path:'/myOrder',
        name:'myOrder',
        component: ()=>import('../views/home/MyOrder.vue')
      }
    ]
  },
  {
    path:'',
    redirect:'/welcome'
  }

]

const router = createRouter({
  history: createWebHistory(process.env.BASE_URL),
  routes
})

//全局路由拦截（路由登录拦截）
router.beforeEach((to,from,next)=>{
  //当要跳转的页面需要进行登录时，进行校验
  if(to.meta.loginReuired){
    const token = store.state.member.token;
    if(token){
      next();
    }else{
      //进行报错，然后跳转
      console.log("用户未登录或登录超时！");
      notification.error({description:"请登录或登录超时！"})
      next("/login");
    }
  }else{
    next();

  }
})
export default router
