import type { UserInfo } from '@vben/types';

import { requestClient } from '#/api/request';

/**
 * 后端返回的用户信息类型
 */
export interface ProfileInfo {
  /** 用户ID */
  userId: number;
  /** 用户名 */
  username: string;
  /** 真实姓名 */
  realName: string;
  /** 手机号 */
  phone?: string;
  /** 邮箱 */
  email?: string;
  /** 头像 */
  avatar?: string;
  /** 部门ID */
  deptId?: number;
  /** 部门名称 */
  deptName?: string;
  /** 角色编码列表 */
  roles: string[];
  /** 角色名称列表 */
  roleNames?: string[];
  /** 权限标识列表 */
  permissions: string[];
  /** 用户首页路径 */
  homePath?: string;
}

/**
 * 获取用户信息
 * 调用后端 /api/auth/info 接口
 */
export async function getUserInfoApi(): Promise<UserInfo> {
  const res = await requestClient.get<ProfileInfo>('/auth/info');
  // 转换为 Vben Admin 标准格式，同时携带个人中心需要的附加字段
  return {
    userId: String(res.userId),
    username: res.username,
    realName: res.realName,
    avatar: res.avatar || '',
    roles: res.roles,
    homePath: res.homePath ?? '',
    phone: res.phone,
    email: res.email,
  } as UserInfo & { email?: string; phone?: string };
}

/**
 * 获取当前用户个人资料（用于个人中心）
 */
export async function getProfileApi(): Promise<ProfileInfo> {
  return requestClient.get<ProfileInfo>('/auth/info');
}

/**
 * 更新个人资料参数
 */
export interface UpdateProfileParams {
  /** 真实姓名 */
  realName: string;
  /** 手机号 */
  phone?: string;
  /** 邮箱 */
  email?: string;
}

/**
 * 更新当前用户个人资料
 */
export async function updateProfileApi(
  data: UpdateProfileParams,
): Promise<ProfileInfo> {
  return requestClient.put<ProfileInfo>('/auth/profile', data);
}

/**
 * 修改密码参数
 */
export interface ChangePasswordParams {
  /** 旧密码 */
  oldPassword: string;
  /** 新密码 */
  newPassword: string;
}

/**
 * 修改当前用户密码
 */
export async function changePasswordApi(
  data: ChangePasswordParams,
): Promise<void> {
  return requestClient.put('/auth/password', data);
}
