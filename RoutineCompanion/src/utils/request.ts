import axios, { AxiosError } from 'axios';

import type { AxiosInstance, InternalAxiosRequestConfig, AxiosResponse} from 'axios';
import { ElMessage, ElLoading } from 'element-plus';
import { useUserStore } from '@/store/modules/user';
import router from '@/router';
import type { ResponseData } from '@/types/api';


// 创建axios实例
const service: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_APP_BASE_API,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json;charset=utf-8'
  }
});

// 加载实例
let loadingInstance: ReturnType<typeof ElLoading.service> | null = null;

// 请求拦截器
service.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    // 显示加载状态
    loadingInstance = ElLoading.service({
      lock: true,
      text: '加载中...',
      background: 'rgba(0, 0, 0, 0.1)'
    });
    
    return config;
  },
  (error: AxiosError) => {
    // 关闭加载状态
    loadingInstance?.close();
    ElMessage.error(error.message || '请求出错');
    return Promise.reject(error);
  }
);

// 响应拦截器
service.interceptors.response.use(
  (response: AxiosResponse<ResponseData>) : any  => {
  
    // 关闭加载状态
    loadingInstance?.close();

    const { code, message, data } = response.data;
    
    // 处理响应码
    if (response.status === 200) {
      return response.data;
    } else if (response.status === 401) {
      // 未授权，清除token并跳转登录页
      const userStore = useUserStore();
      userStore.logout();
      router.push(`/login?redirect=${router.currentRoute.value.fullPath}`);
      ElMessage.error(message || '登录已过期，请重新登录');
      return Promise.reject(new Error(message || '登录已过期'));
    } else {
      // 其他错误
      ElMessage.error(message || '操作失败');
      return Promise.reject(new Error(message || 'Error'));
    }
  },
  (error: AxiosError) => {
    // 关闭加载状态
    loadingInstance?.close();
    
    // 处理网络错误
    if (error.message.includes('timeout')) {
      ElMessage.error('请求超时，请稍后再试');
    } else if (error.response?.status === 500) {
      ElMessage.error('服务器内部错误');
    } else {
      ElMessage.error(error.message || '网络错误');
    }
    
    return Promise.reject(error);
  }
);

// 定义请求方法
export const request = {
  get<T = any>(url: string, params?: any): Promise<T> {
    return service.get(url, { params });
  },
  
  post<T = any>(url: string, data?: any): Promise<T> {
    return service.post(url, data);
  },
  
  put<T = any>(url: string, data?: any): Promise<T> {
    return service.put(url, data);
  },
  
  delete<T = any>(url: string, params?: any): Promise<T> {
    return service.delete(url, { params });
  },
  
  upload<T = any>(url: string, data: FormData): Promise<T> {
    return service.post(url, data, {
      headers: { 'Content-Type': 'multipart/form-data' }
    });
  }
};

export default service;
