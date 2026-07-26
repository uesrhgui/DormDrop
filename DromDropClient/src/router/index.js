import { createRouter, createWebHistory } from 'vue-router';

// 导入页面组件
const Home = () => import('../views/Home.vue');
const Order = () => import('../views/Order.vue');
const Profile = () => import('../views/Profile.vue');
const AIChat = () => import('../views/AIChat.vue');
const Login = () => import('../views/Login.vue');
const Register = () => import('../views/Register.vue');
const UserEdit = () => import('../views/UserEdit.vue');
const UserInfo = () => import('../views/UserInfo.vue');
const GoodsDetail = () => import('../views/GoodsDetail.vue');
const OrderDetail = () => import('../views/OrderDetail.vue');
const MerchantApplication = () => import('../views/MerchantApplication.vue');
const MerchantOrder = () => import('../views/MerchantOrder.vue');
const GoodsApplication = () => import('../views/GoodsApplication.vue');
const GoodsApplicationForm = () => import('../views/GoodsApplicationForm.vue');
const MyGoods = () => import('../views/MyGoods.vue');
const GoodsUpdate = () => import('../views/GoodsUpdate.vue');
const GoodsUpdateTime = () => import('../views/GoodsUpdateTime.vue');
const UserPasswordUpdate = () => import('../views/UserPasswordUpdate.vue');

const routes = [
  {
    path: '/',
    redirect: '/home'
  },
  {
    path: '/home',
    name: 'Home',
    component: Home,
    meta: { showTabbar: true }
  },
  {
    path: '/order',
    name: 'Order',
    component: Order,
    meta: { showTabbar: true }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: Profile,
    meta: { showTabbar: true }
  },
  {
    path: '/chat',
    name: 'AIChat',
    component: AIChat,
    meta: { showTabbar: true }
  },
  {
    path: '/login',
    name: 'Login',
    component: Login,
    meta: { showTabbar: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: Register,
    meta: { showTabbar: false }
  },
  {
    path: '/user-edit',
    name: 'UserEdit',
    component: UserEdit,
    meta: { showTabbar: false }
  },
  {
    path: '/user-info',
    name: 'UserInfo',
    component: UserInfo,
    meta: { showTabbar: false }
  },
  {
    path: '/goods-detail',
    name: 'GoodsDetail',
    component: GoodsDetail,
    meta: { showTabbar: false }
  },
  {
    path: '/order-detail',
    name: 'OrderDetail',
    component: OrderDetail,
    meta: { showTabbar: false }
  },
  {
    path: '/merchant-application',
    name: 'MerchantApplication',
    component: MerchantApplication,
    meta: { showTabbar: false }
  },
  {
    path: '/merchant-order',
    name: 'MerchantOrder',
    component: MerchantOrder,
    meta: { showTabbar: false }
  },
  {
    path: '/goods-application',
    name: 'GoodsApplication',
    component: GoodsApplication,
    meta: { showTabbar: false }
  },
  {
    path: '/my-goods',
    name: 'MyGoods',
    component: MyGoods,
    meta: { showTabbar: false }
  },
  {    
    path: '/goods-application-form',
    name: 'GoodsApplicationForm',
    component: GoodsApplicationForm,
    meta: { showTabbar: false }
  },
  {
    path: '/goods-update',
    name: 'GoodsUpdate',
    component: GoodsUpdate,
    meta: { showTabbar: false }
  },
  {    
    path: '/goods-update-time',
    name: 'GoodsUpdateTime',
    component: GoodsUpdateTime,
    meta: { showTabbar: false }
  },
  {    
    path: '/user-password-update',
    name: 'UserPasswordUpdate',
    component: UserPasswordUpdate,
    meta: { showTabbar: false }
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

// 路由守卫，检查个人页面的登录状态
router.beforeEach((to, from, next) => {
  if (to.path === '/profile' || to.path === '/user-info' || to.path === '/user-edit' || to.path === '/user-password-update') {
    const user = localStorage.getItem('user');
    if (!user) {
      next('/login');
    } else {
      next();
    }
  } else {
    next();
  }
});

export default router;