// 基础响应类型
export interface BaseResponse<T = any> {
  code: number;
  message: string;
  data: T;
  timestamp: number;
}

export interface ResponseData<T = any> {
  /** 状态码：200表示成功，其他表示错误 */
  code: number;
  /** 响应消息 */
  message: string;
  /** 响应数据 */
  data: T;
}

// 分页请求参数
export interface PageParams {
  pageNum: number;
  pageSize: number;
  [key: string]: any;
}

// 分页响应数据
export interface PageResult<T = any> {
  list: T[];
  total: number;
  pageNum: number;
  pageSize: number;
  pages: number;
}

// 登录请求参数
export interface LoginParams {
  userId: string;
  password: string;
}


// 登录响应
export interface LoginResponse <T = any>{
  code: string;
  message: string;
    /** 响应数据 */
  data: T;
}
    