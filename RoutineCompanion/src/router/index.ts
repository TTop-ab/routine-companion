import { createRouter, createWebHistory } from 'vue-router';
import type { RouteRecordRaw } from 'vue-router';
import { auth } from '../utils/auth';
import LoginView from '../views/LoginView.vue';
import HomeView from '../views/HomeView.vue';
import taskManageView from '../views/task/TaskManageView.vue';
import UpdatePasswordVue from '../views/UpdatePasswordVue.vue';
import ProfileView from '../views/ProfileView.vue';
import UserListView from '../views/user/UserListView.vue';
import RegisterView from '../views/RegisterView.vue';
import workPlanManageView from '../views/task/WorkPlanManageView.vue';
import TaskExeStatisticView from '../views/analysis/TaskExeStatisticView.vue';
import WorkPlanExeStatisticView from '../views/analysis/WorkPlanExeStatisticView.vue';
import DictionaryManageView from '../views/basic/DictionaryManageView.vue';
import TaskExeMonthStatisticView from '../views/analysis/TaskExeMonthStatisticView.vue';
import WorkPlanExeMonthStatisticView from '../views/analysis/WorkPlanExeMonthStatisticView.vue';


const routes: Array<RouteRecordRaw> = [
  {
    path: '/login',
    name: 'login',
    component: LoginView,
    // 已登录用户不能访问登录页
    beforeEnter: (to, from, next) => {
      if (auth.isAuthenticated()) {
        next('/');
      } else {
        next();
      }
    }
  },
  {
    path: '/register',
    name: 'register',
    component: RegisterView
  },
  {
    path: '/',
    name: 'home',
    component: HomeView,
    meta: { requiresAuth: true },
    children: [
      {
        path: 'updatePassword',
        name: 'updatePassword',
        component: UpdatePasswordVue
      },
      {
        path: 'profile',
        name: 'profile',
        component: ProfileView
      },
      {
        path: 'userInfoManage',
        name: 'userInfoManage',
        component: UserListView
      },
      {
        path: 'dictionaryManage',
        name: 'dictionaryManage',
        component: DictionaryManageView
      },
      {
        path: 'taskManage',
        name: 'taskManage',
        component: taskManageView
      },
      {
        path: 'workPlanManage',
        name: 'workPlanManage',
        component: workPlanManageView
      },
      {
        path: 'taskExeStatistic',
        name: 'taskExeStatistic',
        component: TaskExeStatisticView
      },
      {
        path: 'workPlanExeStatistic',
        name: 'workPlanExeStatistic',
        component: WorkPlanExeStatisticView
      },
      {
        path: 'taskExeMonthStatistic',
        name: 'taskExeMonthStatistic',
        component: TaskExeMonthStatisticView
      },
      {
        path: 'workPlanExeMonthStatistic',
        name: 'workPlanExeMonthStatistic',
        component: WorkPlanExeMonthStatisticView
      }
    ]
  },
  // 重定向所有未匹配的路径到登录页
  {
    path: '/:pathMatch(.*)*',
    redirect: '/login'
  }
];

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
});

// 全局路由守卫，检查是否需要认证
router.beforeEach((to, from, next) => {
  const requiresAuth = to.matched.some(record => record.meta.requiresAuth);
  
  if (requiresAuth && !auth.isAuthenticated()) {
    next('/login');
  } else {
    next();
  }
});

export default router;
