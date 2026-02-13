import { describe, it, expect, beforeEach, vi } from 'vitest'
import { mount } from '@vue/test-utils'
import { createPinia } from 'pinia'
import UserForm from '@/components/UserForm.vue'
import { useUserStore } from '@/stores/user'

describe('UserForm Component', () => {
  let wrapper
  let pinia

  const mockUser = {
    id: 1,
    username: 'testuser',
    email: 'test@example.com',
    firstName: 'Test',
    lastName: 'User',
    status: 'ACTIVE',
    department: 'IT',
    position: 'Developer'
  }

  beforeEach(() => {
    pinia = createPinia()
  })

  afterEach(() => {
    if (wrapper) {
      wrapper.unmount()
    }
  })

  describe('Create Mode', () => {
    beforeEach(() => {
      wrapper = mount(UserForm, {
        global: {
          plugins: [pinia]
        },
        props: {
          mode: 'create'
        }
      })
    })

    it('should render form in create mode', () => {
      expect(wrapper.find('[data-testid="user-form"]').exists()).toBe(true)
      expect(wrapper.find('[data-testid="form-title"]').text()).toContain('Create User')
    })

    it('should have all required fields', () => {
      expect(wrapper.find('[data-testid="username-input"]').exists()).toBe(true)
      expect(wrapper.find('[data-testid="email-input"]').exists()).toBe(true)
      expect(wrapper.find('[data-testid="password-input"]').exists()).toBe(true)
      expect(wrapper.find('[data-testid="firstName-input"]').exists()).toBe(true)
      expect(wrapper.find('[data-testid="lastName-input"]').exists()).toBe(true)
    })

    it('should validate required fields', async () => {
      await wrapper.find('[data-testid="submit-button"]').trigger('click')

      await wrapper.vm.$nextTick()

      expect(wrapper.vm.errors.username).toBeTruthy()
      expect(wrapper.vm.errors.email).toBeTruthy()
    })

    it('should validate email format', async () => {
      const emailInput = wrapper.find('[data-testid="email-input"]')
      await emailInput.setValue('invalid-email')

      await wrapper.vm.validateEmail()

      expect(wrapper.vm.errors.email).toBeTruthy()
    })

    it('should validate password length', async () => {
      const passwordInput = wrapper.find('[data-testid="password-input"]')
      await passwordInput.setValue('1234567')

      await wrapper.vm.validatePassword()

      expect(wrapper.vm.errors.password).toBeTruthy()
    })

    it('should emit submit event with valid data', async () => {
      const store = useUserStore()
      vi.spyOn(store, 'createUser').mockResolvedValue(mockUser)

      await wrapper.setData({
        formData: {
          username: 'newuser',
          email: 'new@example.com',
          password: 'password123',
          firstName: 'New',
          lastName: 'User',
          department: 'IT',
          position: 'Developer'
        }
      })

      await wrapper.find('[data-testid="submit-button"]').trigger('click')
      await wrapper.vm.$nextTick()

      expect(store.createUser).toHaveBeenCalledWith(expect.objectContaining({
        username: 'newuser',
        email: 'new@example.com'
      }))
    })
  })

  describe('Edit Mode', () => {
    beforeEach(() => {
      wrapper = mount(UserForm, {
        global: {
          plugins: [pinia]
        },
        props: {
          mode: 'edit',
          user: mockUser
        }
      })
    })

    it('should render form in edit mode', () => {
      expect(wrapper.find('[data-testid="form-title"]').text()).toContain('Edit User')
    })

    it('should populate form with user data', () => {
      expect(wrapper.vm.formData.username).toBe('testuser')
      expect(wrapper.vm.formData.email).toBe('test@example.com')
      expect(wrapper.vm.formData.firstName).toBe('Test')
    })

    it('should not show password field in edit mode', () => {
      expect(wrapper.find('[data-testid="password-input"]').exists()).toBe(false)
    })

    it('should emit update event on submit', async () => {
      const store = useUserStore()
      vi.spyOn(store, 'updateUser').mockResolvedValue(mockUser)

      await wrapper.setData({
        formData: {
          ...mockUser,
          firstName: 'Updated'
        }
      })

      await wrapper.find('[data-testid="submit-button"]').trigger('click')
      await wrapper.vm.$nextTick()

      expect(store.updateUser).toHaveBeenCalled()
    })
  })

  describe('Form Validation', () => {
    beforeEach(() => {
      wrapper = mount(UserForm, {
        global: {
          plugins: [pinia]
        },
        props: {
          mode: 'create'
        }
      })
    })

    it('should validate username format', async () => {
      const usernameInput = wrapper.find('[data-testid="username-input"]')
      await usernameInput.setValue('user@name')

      await wrapper.vm.validateUsername()

      expect(wrapper.vm.errors.username).toBeTruthy()
    })

    it('should validate username length', async () => {
      const usernameInput = wrapper.find('[data-testid="username-input"]')
      await usernameInput.setValue('ab')

      await wrapper.vm.validateUsername()

      expect(wrapper.vm.errors.username).toBeTruthy()
    })

    it('should clear error when input is corrected', async () => {
      wrapper.setData({
        errors: { email: 'Invalid email' }
      })

      const emailInput = wrapper.find('[data-testid="email-input"]')
      await emailInput.setValue('valid@example.com')

      await wrapper.vm.$nextTick()

      expect(wrapper.vm.errors.email).toBeFalsy()
    })
  })

  describe('Form Actions', () => {
    beforeEach(() => {
      wrapper = mount(UserForm, {
        global: {
          plugins: [pinia]
        },
        props: {
          mode: 'create'
        }
      })
    })

    it('should emit cancel event when cancel button is clicked', async () => {
      await wrapper.find('[data-testid="cancel-button"]').trigger('click')

      expect(wrapper.emitted('cancel')).toBeTruthy()
    })

    it('should reset form when reset button is clicked', async () => {
      await wrapper.setData({
        formData: {
          username: 'testuser',
          email: 'test@example.com'
        }
      })

      await wrapper.find('[data-testid="reset-button"]').trigger('click')

      expect(wrapper.vm.formData.username).toBe('')
      expect(wrapper.vm.formData.email).toBe('')
    })

    it('should disable submit button while submitting', async () => {
      const store = useUserStore()
      store.loading = true

      await wrapper.vm.$nextTick()

      const submitButton = wrapper.find('[data-testid="submit-button"]')
      expect(submitButton.attributes('disabled')).toBeDefined()
    })
  })

  describe('Department and Position', () => {
    beforeEach(() => {
      wrapper = mount(UserForm, {
        global: {
          plugins: [pinia]
        },
        props: {
          mode: 'create'
        }
      })
    })

    it('should have department dropdown', () => {
      expect(wrapper.find('[data-testid="department-select"]').exists()).toBe(true)
    })

    it('should have position input', () => {
      expect(wrapper.find('[data-testid="position-input"]').exists()).toBe(true)
    })

    it('should filter positions based on department', async () => {
      await wrapper.setData({
        formData: { department: 'IT' }
      })

      await wrapper.vm.$nextTick()

      // Verify IT-specific positions are available
      expect(wrapper.vm.filteredPositions).toContain('Developer')
      expect(wrapper.vm.filteredPositions).toContain('QA Engineer')
    })
  })

  describe('Role Selection', () => {
    beforeEach(() => {
      wrapper = mount(UserForm, {
        global: {
          plugins: [pinia]
        },
        props: {
          mode: 'create'
        }
      })
    })

    it('should have role selection', () => {
      expect(wrapper.find('[data-testid="role-select"]').exists()).toBe(true)
    })

    it('should allow multiple role selection', async () => {
      await wrapper.setData({
        formData: {
          roles: ['USER', 'ADMIN']
        }
      })

      expect(wrapper.vm.formData.roles).toContain('USER')
      expect(wrapper.vm.formData.roles).toContain('ADMIN')
    })
  })
})
