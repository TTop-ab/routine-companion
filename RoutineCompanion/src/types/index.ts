// 用户信息类型
export interface User {
  userId: string;
  userName: string;
  userType: string;
  [key: string]: any;
}

// 菜单项目类型
export interface MenuItem {
  id: string;
  name: string;
  path: string;
  icon?: string;
}

// 定义用户信息类型接口
export interface UserInfo {
  userId: string;
  userName: string;
  enrollDate: string;
  userType: 1 | 2;
  telephone?: string;
  email?: string;
  address?: string;
  remark?: string;
}

// 用户列表查询参数
export interface UserQueryParams {
  userId?: string;
  userName?: string;
  pageNum: number;
  pageSize: number;
}

// 分页查询结果
export interface PageResult<T> {
  list: T[];
  total: number;
  pageNum: number;
  pageSize: number;
}
