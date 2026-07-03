import { createRouter, createWebHistory } from 'vue-router'
const routes = [
  {
    path: '/',
    name: 'home',
    component: ()=>import('../views/Home.vue'),
    children:[
      {
        path:'/welcome',
        name:'welcome',
        component: ()=>import('../views/home/Welcome.vue')
      },
      {
        path:'/about',
        name:'about',
        component: ()=>import('../views/home/About.vue')
      },
      {
        path:'/station',
        name:'station',
        component: ()=>import('../views/home/Station.vue')
      },
      {
        path:'/train',
        name:'train',
        component: ()=>import('../views/home/Train.vue')
      },
      {
        path:'/trainStation',
        name:'trainStation',
        component: ()=>import('../views/home/TrainStation.vue')
      },
      {
        path:'/trainCarriage',
        name:'trainCarriage',
        component: ()=>import('../views/home/TrainCarriage.vue')
      },
      {
        path:'/trainSeat',
        name:'trainSeat',
        component: ()=>import('../views/home/TrainSeat.vue')
      },
      {
        path:"/batchJob",
        name:'batchJob',
        component: ()=>import('../views/home/BatchJob.vue')
      },
      {
        path:'/adminBusiness',
        children:[
          {
            path:'dailyTrain',
            name:'dailyTrain',
            component: ()=>import('../views/business/DailyTrain.vue')
          },
          {
            path:'dailyTrainStation',
            name:'dailyTrainStation',
            component: ()=>import('../views/business/DailyTrainStation.vue')
          },
          {
            path:'dailyTrainCarriage',
            name:'dailyTrainCarriage',
            component: ()=>import('../views/business/DailyTrainCarriage.vue')
          },
          {
            path:'dailyTrainSeat',
            name:'dailyTrainSeat',
            component: ()=>import('../views/business/DailyTrainSeat.vue')
          },{
            path:'dailyTrainTicket',
            name:'dailyTrainTicket',
            component: ()=>import('../views/business/DailyTrainTicket.vue')
          },
          {
            path:'confirmOrder',
            name:'confirmOrder',
            component: ()=>import('../views/business/ConfirmOrder.vue')
          },
        ]
      },
      {
        path:'/adminMember',
        children:[
          {
            path:'ticket',
            name:'ticket',
            component: ()=>import('../views/member/Ticket.vue')
          },
        ]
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

export default router
