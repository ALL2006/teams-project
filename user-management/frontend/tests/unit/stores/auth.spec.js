import { describe, it, expect, beforeEach, vi, afterEach } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'
import { useAuthStore } from '@/stores/auth'
import axios from 'axios'
import MockAdapter from 'axios-mock-adapter'

describe('Auth Store', () => {
  let store
  let mockAxios

  const mockUser = {
    id: 1,
    username: 'testuser',
    email: 'test@example.com',
    firstName: 'Test',
    lastName: 'User'
  }

  const mockLoginResponse = {
    token: 'mock-jwt-token',
    refreshToken: 'mock-refresh-token',
    user: mockUser,
    expiresIn: 3600
  }

  beforeEach(() => {
    setActivePinia(createPinia())
    store = useAuthStore()
    mockAxios = new MockAdapter(axios)

    // Clear localStorage
    localStorage.clear()
  })

  afterEach(() => {
    mockAxios.restore()
    localStorage.clear()
  })

  describe('Initial State', () => {
    it('should have correct initial state', () => {
      expect(store.user).toBe(null)
      expect(store.token).toBe(null)
      expect(store.isAuthenticated).toBe(false)
      expect(store.loading).toBe(false)
      expect(store.error).toBe(null)
    })
  })

  describe('Login', () => {
    it('should login successfully', async () => {
      mockAxios.onPost('/api/auth/login').reply(200, {
        success: true,
        data: mockLoginResponse
      })

      const loginData = {
        username: 'testuser',
        password: 'password123'
      }

      await store.login(loginData)

      expect(store.user).toEqual(mockUser)
      expect(store.token).toBe('mock-jwt-token')
      expect(store.isAuthenticated).toBe(true)
      expect(store.error).toBe(null)
    })

    it('should save token to localStorage', async () => {
      mockAxios.onPost('/api/auth/login').reply(200, {
        success: true,
        data: mockLoginResponse
      })

      await store.login({
        username: 'testuser',
        password: 'password123'
      })

      expect(localStorage.getItem('auth_token')).toBe('mock-jwt-token')
      expect(localStorage.getItem('auth_user')).toBeTruthy()
    })

    it('should set loading state during login', async () => {
      mockAxios.onPost('/api/auth/login').reply(() => {
        expect(store.loading).toBe(true)
        return [200, { success: true, data: mockLoginResponse }]
      })

      await store.login({
        username: 'testuser',
        password: 'password123'
      })
    })

    it('should handle login error', async () => {
      mockAxios.onPost('/api/auth/login').reply(401, {
        success: false,
        message: 'Invalid credentials'
      })

      await store.login({
        username: 'testuser',
        password: 'wrongpassword'
      })

      expect(store.error).toBeTruthy()
      expect(store.isAuthenticated).toBe(false)
      expect(store.user).toBe(null)
    })

    it('should throw error on login failure', async () => {
      mockAxios.onPost('/api/auth/login').reply(401, {
        success: false,
        message: 'Invalid credentials'
      })

      await expect(
        store.login({
          username: 'testuser',
          password: 'wrongpassword'
        })
      ).rejects.toThrow()
    })
  })

  describe('Logout', () => {
    it('should logout and clear state', async () => {
      store.user = mockUser
      store.token = 'test-token'
      localStorage.setItem('auth_token', 'test-token')

      await store.logout()

      expect(store.user).toBe(null)
      expect(store.token).toBe(null)
      expect(store.isAuthenticated).toBe(false)
      expect(localStorage.getItem('auth_token')).toBe(null)
    })

    it('should clear all auth data from localStorage', async () => {
      localStorage.setItem('auth_token', 'test-token')
      localStorage.setItem('auth_user', JSON.stringify(mockUser))
      localStorage.setItem('refresh_token', 'refresh-token')

      await store.logout()

      expect(localStorage.getItem('auth_token')).toBe(null)
      expect(localStorage.getItem('auth_user')).toBe(null)
      expect(localStorage.getItem('refresh_token')).toBe(null)
    })
  })

  describe('Register', () => {
    it('should register successfully', async () => {
      const registerData = {
        username: 'newuser',
        email: 'new@example.com',
        password: 'password123',
        firstName: 'New',
        lastName: 'User'
      }

      mockAxios.onPost('/api/auth/register').reply(201, {
        success: true,
        message: 'Registration successful'
      })

      await store.register(registerData)

      expect(store.error).toBe(null)
    })

    it('should handle registration error', async () => {
      const registerData = {
        username: 'newuser',
        email: 'existing@example.com',
        password: 'password123'
      }

      mockAxios.onPost('/api/auth/register').reply(400, {
        success: false,
        message: 'Email already exists'
      })

      await expect(store.register(registerData)).rejects.toThrow()
    })
  })

  describe('Token Refresh', () => {
    it('should refresh token successfully', async () => {
      const newToken = 'new-jwt-token'
      const newRefreshToken = 'new-refresh-token'

      mockAxios.onPost('/api/auth/refresh').reply(200, {
        success: true,
        data: {
          token: newToken,
          refreshToken: newRefreshToken,
          user: mockUser,
          expiresIn: 3600
        }
      })

      await store.refreshToken('mock-refresh-token')

      expect(store.token).toBe(newToken)
      expect(localStorage.getItem('auth_token')).toBe(newToken)
    })

    it('should logout on refresh failure', async () => {
      const logoutSpy = vi.spyOn(store, 'logout')

      mockAxios.onPost('/api/auth/refresh').reply(401, {
        success: false,
        message: 'Invalid refresh token'
      })

      await store.refreshToken('invalid-refresh-token')

      expect(logoutSpy).toHaveBeenCalled()
    })
  })

  describe('Check Authentication', () => {
    it('should restore auth state from localStorage', () => {
      localStorage.setItem('auth_token', 'saved-token')
      localStorage.setItem('auth_user', JSON.stringify(mockUser))

      store.checkAuth()

      expect(store.token).toBe('saved-token')
      expect(store.user).toEqual(mockUser)
      expect(store.isAuthenticated).toBe(true)
    })

    it('should handle corrupted localStorage data', () => {
      localStorage.setItem('auth_token', 'saved-token')
      localStorage.setItem('auth_user', 'invalid-json')

      store.checkAuth()

      expect(store.isAuthenticated).toBe(false)
    })

    it('should remain unauthenticated when no token exists', () => {
      store.checkAuth()

      expect(store.isAuthenticated).toBe(false)
      expect(store.user).toBe(null)
    })
  })

  describe('Update User Profile', () => {
    it('should update user profile successfully', async () => {
      const updateData = {
        firstName: 'Updated',
        lastName: 'Name'
      }

      const updatedUser = { ...mockUser, ...updateData }

      mockAxios.onPut('/api/auth/profile').reply(200, {
        success: true,
        data: updatedUser
      })

      await store.updateProfile(updateData)

      expect(store.user).toEqual(updatedUser)
    })

    it('should sync updated user to localStorage', async () => {
      const updateData = { firstName: 'Updated' }
      const updatedUser = { ...mockUser, ...updateData }

      mockAxios.onPut('/api/auth/profile').reply(200, {
        success: true,
        data: updatedUser
      })

      await store.updateProfile(updateData)

      const storedUser = JSON.parse(localStorage.getItem('auth_user'))
      expect(storedUser.firstName).toBe('Updated')
    })
  })

  describe('Change Password', () => {
    it('should change password successfully', async () => {
      const passwordData = {
        currentPassword: 'oldpassword',
        newPassword: 'newpassword123'
      }

      mockAxios.onPut('/api/auth/change-password').reply(200, {
        success: true,
        message: 'Password changed successfully'
      })

      await store.changePassword(passwordData)

      expect(store.error).toBe(null)
    })

    it('should handle password change error', async () => {
      const passwordData = {
        currentPassword: 'wrongpassword',
        newPassword: 'newpassword123'
      }

      mockAxios.onPut('/api/auth/change-password').reply(400, {
        success: false,
        message: 'Current password is incorrect'
      })

      await expect(store.changePassword(passwordData)).rejects.toThrow()
    })
  })

  describe('Getters', () => {
    it('should return correct user display name', () => {
      store.user = mockUser

      expect(store.userDisplayName).toBe('Test User')
    })

    it('should return username when first/last name not available', () => {
      store.user = { username: 'testuser', email: 'test@example.com' }

      expect(store.userDisplayName).toBe('testuser')
    })

    it('should return null when user not authenticated', () => {
      expect(store.userDisplayName).toBe(null)
    })

    it('should return user initials', () => {
      store.user = mockUser

      expect(store.userInitials).toBe('TU')
    })

    it('should return username initial when name not available', () => {
      store.user = { username: 'testuser', email: 'test@example.com' }

      expect(store.userInitials).toBe('T')
    })
  })
})
