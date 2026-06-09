import { defineStore } from 'pinia';
import { userApi } from '@/api/user';
import type { LoginParams} from '@/types/api';
import type { UserInfo } from '@/types/index';

interface UserState {
  userInfo: UserInfo | null;
  isLoading: boolean;
}

export const useUserStore = defineStore('user', {
  state: (): UserState => ({
    userInfo: null,
    isLoading: false
  }),
  
  actions: {
    // 登录
    async login(params: LoginParams) {
      this.isLoading = true;
      try {
        const res = await userApi.login(params);
        return res;
      } finally {
        this.isLoading = false;
      }
    },
    
    // 登出
    async logout() {
      try {
        await userApi.logout();
      } finally {
        this.userInfo = null;
      }
    },
    
    // 获取用户信息
    async getCurrentUser() {
      this.isLoading = true;
      try {
        const res = await userApi.getCurrentUser();
        this.userInfo = res;
        return this.userInfo;
      } finally {
        this.isLoading = false;
      }
    }
  }
});
    