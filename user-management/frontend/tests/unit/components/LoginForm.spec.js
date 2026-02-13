import { describe, it, expect, beforeEach, vi } from 'vitest'
import { mount } from '@vue/test-utils'
import { createPinia } from 'pinia'
import LoginForm from '@/components/LoginForm.vue'
import { useAuthStore } from '@/stores/auth'

describe('LoginForm Component', () => {
  let wrapper
  let pinia
  let authStore

  beforeEach(() => {
    pinia = createPinia()
    wrapper = mount(LoginForm, {
      global: {
        plugins: [pinia]
      }
    })
    authStore = useAuthStore()
  })

  afterEach(() => {
    wrapper.unmount()
  })

  describe('Component Rendering', () => {
    it('should render login form', () => {
      expect(wrapper.find('[data-testid="login-form"]').exists()).toBe(true)
    })

    it('should have username input', () => {
      expect(wrapper.find('[data-testid="username-input"]').exists()).toBe(true)
    })

    it('should have password input', () => {
      expect(wrapper.find('[data-testid="password-input"]').exists()).toBe(true)
    })

    it('should have submit button', () => {
      expect(wrapper.find('[data-testid="submit-button"]').exists()).toBe(true)
    })

    it('should have remember me checkbox', () => {
      expect(wrapper.find('[data-testid="remember-me"]').exists()).toBe(true)
    })

    it('should have forgot password link', () => {
      expect(wrapper.find('[data-testid="forgot-password"]').exists()).toBe(true)
    })
  })

  describe('Form Validation', () => {
    it('should validate required fields', async () => {
      await wrapper.find('[data-testid="submit-button"]').trigger('click')
      await wrapper.vm.$nextTick()

      expect(wrapper.vm.errors.username).toBeTruthy()
      expect(wrapper.vm.errors.password).toBeTruthy()
    })

    it('should show error message for empty username', async () => {
      await wrapper.find('[data-testid="submit-button"]').trigger('click')
      await wrapper.vm.$nextTick()

      expect(wrapper.vm.errors.username).toBe('Username is required')
    })

    it('should show error message for empty password', async () => {
      await wrapper.find('[data-testid="submit-button"]').trigger('click')
      await wrapper.vm.$nextTick()

      expect(wrapper.vm.errors.password).toBe('Password is required')
    })

    it('should clear errors when user starts typing', async () => {
      wrapper.setData({
        errors: { username: 'Username is required' }
      })

      await wrapper.find('[data-testid="username-input"]').setValue('testuser')
      await wrapper.vm.$nextTick()

      expect(wrapper.vm.errors.username).toBeUndefined()
    })
  })

  describe('Login Functionality', () => {
    it('should call login action with credentials', async () => {
      vi.spyOn(authStore, 'login').mockResolvedValue({
        success: true,
        token: 'test-token',
        user: { username: 'testuser' }
      })

      await wrapper.setData({
        formData: {
          username: 'testuser',
          password: 'password123',
          rememberMe: false
        }
      })

      await wrapper.find('[data-testid="submit-button"]').trigger('click')
      await wrapper.vm.$nextTick()

      expect(authStore.login).toHaveBeenCalledWith({
        username: 'testuser',
        password: 'password123'
      })
    })

    it('should show loading state during login', async () => {
      authStore.loading = true
      await wrapper.vm.$nextTick()

      const submitButton = wrapper.find('[data-testid="submit-button"]')
      expect(submitButton.attributes('disabled')).toBeDefined()
      expect(wrapper.find('[data-testid="loading-spinner"]').exists()).toBe(true)
    })

    it('should handle login error', async () => {
      vi.spyOn(authStore, 'login').mockRejectedValue(new Error('Invalid credentials'))

      await wrapper.setData({
        formData: {
          username: 'testuser',
          password: 'wrongpassword'
        }
      })

      await wrapper.find('[data-testid="submit-button"]').trigger('click')
      await wrapper.vm.$nextTick()

      expect(wrapper.vm.loginError).toBeTruthy()
      expect(wrapper.find('[data-testid="error-message"]').exists()).toBe(true)
    })

    it('should redirect to dashboard on successful login', async () => {
      vi.spyOn(authStore, 'login').mockResolvedValue({
        success: true,
        token: 'test-token'
      })

      const routerPush = vi.spyOn(wrapper.vm.$router, 'push')

      await wrapper.setData({
        formData: {
          username: 'testuser',
          password: 'password123'
        }
      })

      await wrapper.find('[data-testid="submit-button"]').trigger('click')
      await wrapper.vm.$nextTick()

      expect(routerPush).toHaveBeenCalledWith('/')
    })
  })

  describe('Password Visibility Toggle', () => {
    it('should toggle password visibility', async () => {
      const toggleButton = wrapper.find('[data-testid="toggle-password"]')

      await toggleButton.trigger('click')
      expect(wrapper.vm.showPassword).toBe(true)

      await toggleButton.trigger('click')
      expect(wrapper.vm.showPassword).toBe(false)
    })

    it('should change input type based on visibility', async () => {
      const passwordInput = wrapper.find('[data-testid="password-input"]')

      expect(passwordInput.attributes('type')).toBe('password')

      wrapper.setData({ showPassword: true })
      await wrapper.vm.$nextTick()

      expect(passwordInput.attributes('type')).toBe('text')
    })
  })

  describe('Remember Me', () => {
    it('should toggle remember me checkbox', async () => {
      const checkbox = wrapper.find('[data-testid="remember-me"]')

      await checkbox.setValue(true)
      expect(wrapper.vm.formData.rememberMe).toBe(true)

      await checkbox.setValue(false)
      expect(wrapper.vm.formData.rememberMe).toBe(false)
    })

    it('should save credentials when remember me is checked', async () => {
      await wrapper.setData({
        formData: {
          username: 'testuser',
          password: 'password123',
          rememberMe: true
        }
      })

      vi.spyOn(authStore, 'login').mockResolvedValue({
        success: true,
        token: 'test-token'
      })

      await wrapper.find('[data-testid="submit-button"]').trigger('click')
      await wrapper.vm.$nextTick()

      expect(localStorage.getItem('rememberedUsername')).toBe('testuser')
    })
  })

  describe('Form Reset', () => {
    it('should reset form after successful login', async () => {
      vi.spyOn(authStore, 'login').mockResolvedValue({
        success: true,
        token: 'test-token'
      })

      await wrapper.setData({
        formData: {
          username: 'testuser',
          password: 'password123',
          rememberMe: false
        }
      })

      await wrapper.find('[data-testid="submit-button"]').trigger('click')
      await wrapper.vm.$nextTick()

      expect(wrapper.vm.formData.username).toBe('')
      expect(wrapper.vm.formData.password).toBe('')
    })
  })

  describe('Keyboard Support', () => {
    it('should submit form on Enter key press in password field', async () => {
      vi.spyOn(authStore, 'login').mockResolvedValue({
        success: true,
        token: 'test-token'
      })

      await wrapper.setData({
        formData: {
          username: 'testuser',
          password: 'password123'
        }
      })

      const passwordInput = wrapper.find('[data-testid="password-input"]')
      await passwordInput.trigger('keyup.enter')

      await wrapper.vm.$nextTick()
      expect(authStore.login).toHaveBeenCalled()
    })
  })
})
