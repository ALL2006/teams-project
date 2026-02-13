import { request } from '@/utils/request'
import type {
  LoginRequest,
  LoginResponse,
  UserInfo
} from '@/types'

// 登录
export const login = (data: LoginRequest) => {
  return request.post<LoginResponse>('/auth/login', data)
}

// 登出
export const logout = () => {
  return request.post('/auth/logout')
}

// 获取当前用户信息
export const getCurrentUser = () => {
  return request.get<UserInfo>('/auth/me')
}

// 刷新Token
export const refreshToken = (refreshToken: string) => {
  return request.post<{ token: string; refreshToken: string }>('/auth/refresh-token', {
    refreshToken
  })
}

// 修改密码
export const changePassword = (oldPassword: string, newPassword: string) => {
  return request.post('/auth/change-password', { oldPassword, newPassword })
}

// 获取验证码
export const getCaptcha = () => {
  return request.get<{ captchaId: string; image: string }>('/auth/captcha')
}
