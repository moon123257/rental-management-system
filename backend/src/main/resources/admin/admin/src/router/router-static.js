import { createRouter, createWebHashHistory } from 'vue-router'

import Index from '@/views/index'
import Home from '@/views/home'
import Login from '@/views/login'
import NotFound from '@/views/404'
import UpdatePassword from '@/views/update-password'
import Pay from '@/views/pay'
import Register from '@/views/register'
import Center from '@/views/center'
import FangyuanxinxiList from '@/views/modules/fangyuanxinxi/list'
import YonghuList from '@/views/modules/yonghu/list'
import DingdanxinxiList from '@/views/modules/dingdanxinxi/list'
import XinxishenpiList from '@/views/modules/xinxishenpi/list'
import FangdongList from '@/views/modules/fangdong/list'
import StoreupList from '@/views/modules/storeup/list'
import ConfigList from '@/views/modules/config/list'
import BusinessIndex from '@/views/modules/business/index'

const routes = [
  {
    path: '/index',
    component: Index,
    children: [
      { path: '', name: '首页', component: Home, meta: { icon: '', title: 'center' } },
      { path: '/updatePassword', name: '修改密码', component: UpdatePassword, meta: { icon: '', title: 'updatePassword' } },
      { path: '/pay', name: '支付', component: Pay, meta: { icon: '', title: 'pay' } },
      { path: '/center', name: '个人信息', component: Center, meta: { icon: '', title: 'center' } },
      { path: '/fangyuanxinxi', name: '房屋租赁房源', component: FangyuanxinxiList },
      { path: '/yonghu', name: '用户', component: YonghuList },
      { path: '/dingdanxinxi', name: '租房订单', component: DingdanxinxiList },
      { path: '/xinxishenpi', name: '信息审批', component: XinxishenpiList },
      { path: '/fangdong', name: '房东', component: FangdongList },
      { path: '/storeup', name: '我的收藏管理', component: StoreupList },
      { path: '/config', name: '轮播图管理', component: ConfigList },
      { path: '/business', name: '租赁流程管理', component: BusinessIndex }
    ]
  },
  {
    path: '/login',
    name: 'login',
    component: Login,
    meta: { icon: '', title: 'login' }
  },
  {
    path: '/register',
    name: 'register',
    component: Register,
    meta: { icon: '', title: 'register' }
  },
  { path: '/', redirect: '/index' },
  { path: '/:pathMatch(.*)*', component: NotFound }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

router.afterEach(() => {
  document.title = '房屋租赁全流程管理系统'
})

export default router
