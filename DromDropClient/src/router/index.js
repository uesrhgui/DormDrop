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
const MyFavorites = () => import('../views/MyFavorites.vue');
const ChatList = () => import('../views/ChatList.vue');
const ChatWindow = () => import('../views/ChatWindow.vue');
const LostFoundList = () => import('../views/LostFoundList.vue');
const LostFoundDetail = () => import('../views/LostFoundDetail.vue');
const LostFoundPublish = () => import('../views/LostFoundPublish.vue');
const AuctionList = () => import('../views/AuctionList.vue');
const AuctionDetail = () => import('../views/AuctionDetail.vue');
const AuctionPublish = () => import('../views/AuctionPublish.vue');
const MerchantDetail = () => import('../views/MerchantDetail.vue');
// 后台管理页面
const AdminLogin = () => import('../views/admin/AdminLogin.vue');
const AdminLayout = () => import('../views/admin/AdminLayout.vue');
const AdminDashboard = () => import('../views/admin/AdminDashboard.vue');
const AdminGoods = () => import('../views/admin/AdminGoods.vue');
const AdminGoodsApply = () => import('../views/admin/AdminGoodsApply.vue');
const AdminMerchantApply = () => import('../views/admin/AdminMerchantApply.vue');
const AdminUsers = () => import('../views/admin/AdminUsers.vue');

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
  },
  {
    path: '/my-favorites',
    name: 'MyFavorites',
    component: MyFavorites,
    meta: { showTabbar: false }
  },
  {
    path: '/chat-list',
    name: 'ChatList',
    component: ChatList,
    meta: { showTabbar: false }
  },
  {
    path: '/chat-window',
    name: 'ChatWindow',
    component: ChatWindow,
    meta: { showTabbar: false }
  },
  {
    path: '/lost-found',
    name: 'LostFoundList',
    component: LostFoundList,
    meta: { showTabbar: true }
  },
  {
    path: '/lost-found-detail',
    name: 'LostFoundDetail',
    component: LostFoundDetail,
    meta: { showTabbar: false }
  },
  {
    path: '/lost-found-publish',
    name: 'LostFoundPublish',
    component: LostFoundPublish,
    meta: { showTabbar: false }
  },
  {
    path: '/auction-list',
    name: 'AuctionList',
    component: AuctionList,
    meta: { showTabbar: false }
  },
  {
    path: '/auction-detail',
    name: 'AuctionDetail',
    component: AuctionDetail,
    meta: { showTabbar: false }
  },
  {
    path: '/auction-publish',
    name: 'AuctionPublish',
    component: AuctionPublish,
    meta: { showTabbar: false }
  },
  {
    path: '/merchant-detail',
    name: 'MerchantDetail',
    component: MerchantDetail,
    meta: { showTabbar: false }
  },
  {
    path: '/admin/login',
    name: 'AdminLogin',
    component: AdminLogin,
    meta: { showTabbar: false, title: '管理后台登录' }
  },
  {
    path: '/admin',
    component: AdminLayout,
    redirect: '/admin/dashboard',
    meta: { showTabbar: false },
    children: [
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: AdminDashboard,
        meta: { showTabbar: false, title: '数据概览' }
      },
      {
        path: 'goods',
        name: 'AdminGoods',
        component: AdminGoods,
        meta: { showTabbar: false, title: '商品管理' }
      },
      {
        path: 'goods-apply',
        name: 'AdminGoodsApply',
        component: AdminGoodsApply,
        meta: { showTabbar: false, title: '商品申请' }
      },
      {
        path: 'merchant-apply',
        name: 'AdminMerchantApply',
        component: AdminMerchantApply,
        meta: { showTabbar: false, title: '商家申请' }
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: AdminUsers,
        meta: { showTabbar: false, title: '客户管理' }
      }
    ]
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

// 路由守卫，检查个人页面与管理后台的登录状态
router.beforeEach((to, from, next) => {
  if (to.path.startsWith('/admin')) {
    if (to.path === '/admin/login') {
      next();
      return;
    }
    try {
      const adminUser = JSON.parse(localStorage.getItem('adminUser') || 'null');
      if (adminUser && adminUser.userRole === 0) {
        next();
      } else {
        next('/admin/login');
      }
    } catch (error) {
      next('/admin/login');
    }
  } else if (to.path === '/merchant-application') {
    const userStr = localStorage.getItem('user');
    if (!userStr) {
      next('/login');
      return;
    }
    try {
      const currentUser = JSON.parse(userStr);
      if (currentUser && currentUser.userRole === 2) {
        next('/profile');
        return;
      }
    } catch (error) {
      // ignore parse error
    }
    next();
  } else if (to.path === '/profile' || to.path === '/user-info' || to.path === '/user-edit' || to.path === '/user-password-update' || to.path === '/my-favorites' || to.path === '/chat-list' || to.path === '/chat-window' || to.path === '/lost-found' || to.path === '/lost-found-detail' || to.path === '/lost-found-publish' || to.path === '/auction-list' || to.path === '/auction-detail' || to.path === '/auction-publish' || to.path === '/merchant-detail') {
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