import { request } from '@/utils/request';
import type { LoginParams, ResponseData, PageParams, PageResult } from '@/types/api';
import type { UserInfo } from '@/types/index';

// 用户API接口
export const userApi = {
  // 登录
  login: (params: LoginParams) => {
    const res = request.post<ResponseData>('/user/doLogin', params);
    return res;
  },
  
  // 登出
  logout: () => {
    return request.post('/user/doLogout');
  },
  
  // 获取当前用户信息
  getCurrentUser: () => {
    return request.get<UserInfo>('/user/getCurrentUserInfo');
  },
  
  // 获取用户列表
  getUserList: (params: PageParams) => {
    return request.get<PageResult<UserInfo>>('/user/getAllUsers', params);
  },

  // 根据ID获取用户详情
  getUserById : (userId: string) => {
    return request.get<UserInfo>('/user/getUserById?userId=' + userId);
  },
  
  // 更新用户
  updateUser: (data: any) => {
    return request.post('/user/updateUserInfo', data);
  },
  
  // 删除用户
  deleteUser: (userIds: string[]) => {
    return request.post('/user/deleteUserInfo',userIds);
  }
};
    