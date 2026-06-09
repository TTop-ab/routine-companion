import type { User } from '../types';

class Auth {
  private currentUser: User | null = null;
  private readonly STORAGE_KEY = 'app_user';

  constructor() {
    this.loadFromStorage();
  }

  // 从本地存储加载用户信息
  private loadFromStorage(): void {
    const savedUser = localStorage.getItem(this.STORAGE_KEY);
    if (savedUser) {
      try {
        this.currentUser = JSON.parse(savedUser);
      } catch (error) {
        console.error('Failed to parse user from storage', error);
        localStorage.removeItem(this.STORAGE_KEY);
      }
    }
  }

  saveUserToStorage(userId: string,userName: string,userType: string): boolean {
    if (userId.trim()) {
      this.currentUser = { userId,userName,userType };
      localStorage.setItem(this.STORAGE_KEY, JSON.stringify(this.currentUser));
      return true;
    }
    return false;
  }

  // 登出方法
  logout(): void {
    this.currentUser = null;
    localStorage.removeItem(this.STORAGE_KEY);
  }

  // 检查是否已登录
  isAuthenticated(): boolean {
    return !!this.currentUser;
  }

  // 获取当前用户信息
  getCurrentUser(): User | null {
    return this.currentUser;
  }

}

// 导出单例实例
export const auth = new Auth();
