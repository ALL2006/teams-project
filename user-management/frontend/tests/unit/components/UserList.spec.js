import { describe, it, expect, beforeEach, vi } from 'vitest'
import { mount } from '@vue/test-utils'
import { createPinia } from 'pinia'
import UserList from '@/components/UserList.vue'
import { useUserStore } from '@/stores/user'

describe('UserList Component', () => {
  let wrapper
  let pinia

  const mockUsers = [
    {
      id: 1,
      username: 'testuser1',
      email: 'test1@example.com',
      firstName: 'Test',
      lastName: 'User 1',
      status: 'ACTIVE',
      department: 'IT',
      position: 'Developer',
      createdAt: '2024-01-01T00:00:00'
    },
    {
      id: 2,
      username: 'testuser2',
      email: 'test2@example.com',
      firstName: 'Test',
      lastName: 'User 2',
      status: 'INACTIVE',
      department: 'HR',
      position: 'Manager',
      createdAt: '2024-01-02T00:00:00'
    }
  ]

  beforeEach(() => {
    pinia = createPinia()
    wrapper = mount(UserList, {
      global: {
        plugins: [pinia]
      }
    })
  })

  afterEach(() => {
    wrapper.unmount()
  })

  describe('Component Rendering', () => {
    it('should render user list container', () => {
      expect(wrapper.find('[data-testid="user-list"]').exists()).toBe(true)
    })

    it('should render search input', () => {
      expect(wrapper.find('[data-testid="search-input"]').exists()).toBe(true)
    })

    it('should render add user button', () => {
      expect(wrapper.find('[data-testid="add-user-button"]').exists()).toBe(true)
    })

    it('should render table with correct columns', () => {
      const table = wrapper.find('[data-testid="user-table"]')
      expect(table.exists()).toBe(true)
    })
  })

  describe('User Display', () => {
    it('should display users when data is loaded', async () => {
      const store = useUserStore()
      store.users = mockUsers

      await wrapper.vm.$nextTick()

      const userRows = wrapper.findAll('[data-testid="user-row"]')
      expect(userRows.length).toBe(2)
    })

    it('should display correct user information', async () => {
      const store = useUserStore()
      store.users = mockUsers

      await wrapper.vm.$nextTick()

      const firstRow = wrapper.find('[data-testid="user-row"]')
      expect(firstRow.text()).toContain('testuser1')
      expect(firstRow.text()).toContain('test1@example.com')
    })

    it('should show loading state while fetching', async () => {
      const store = useUserStore()
      store.loading = true

      await wrapper.vm.$nextTick()

      expect(wrapper.find('[data-testid="loading-spinner"]').exists()).toBe(true)
    })

    it('should show empty state when no users exist', async () => {
      const store = useUserStore()
      store.users = []
      store.loading = false

      await wrapper.vm.$nextTick()

      expect(wrapper.find('[data-testid="empty-state"]').exists()).toBe(true)
    })
  })

  describe('Search Functionality', () => {
    it('should filter users by search term', async () => {
      const store = useUserStore()
      store.users = mockUsers

      const searchInput = wrapper.find('[data-testid="search-input"]')
      await searchInput.setValue('testuser1')

      await wrapper.vm.$nextTick()

      // Verify search was triggered
      expect(store.searchTerm).toBe('testuser1')
    })

    it('should clear search when clear button is clicked', async () => {
      const store = useUserStore()
      store.searchTerm = 'test'

      await wrapper.find('[data-testid="clear-search"]').trigger('click')

      expect(store.searchTerm).toBe('')
    })
  })

  describe('User Actions', () => {
    it('should open edit modal when edit button is clicked', async () => {
      const store = useUserStore()
      store.users = mockUsers

      await wrapper.vm.$nextTick()

      const editButton = wrapper.find('[data-testid="edit-user-1"]')
      await editButton.trigger('click')

      expect(wrapper.vm.showEditModal).toBe(true)
    })

    it('should show delete confirmation when delete button is clicked', async () => {
      const store = useUserStore()
      store.users = mockUsers

      await wrapper.vm.$nextTick()

      const deleteButton = wrapper.find('[data-testid="delete-user-1"]')
      await deleteButton.trigger('click')

      expect(wrapper.vm.showDeleteDialog).toBe(true)
    })

    it('should open create user modal when add button is clicked', async () => {
      await wrapper.find('[data-testid="add-user-button"]').trigger('click')

      expect(wrapper.vm.showCreateModal).toBe(true)
    })
  })

  describe('Pagination', () => {
    it('should display pagination component', () => {
      expect(wrapper.find('[data-testid="pagination"]').exists()).toBe(true)
    })

    it('should update page when page changes', async () => {
      const store = useUserStore()

      await wrapper.vm.handlePageChange(2)

      expect(store.currentPage).toBe(2)
    })

    it('should update page size when size changes', async () => {
      const store = useUserStore()

      await wrapper.vm.handlePageSizeChange(20)

      expect(store.pageSize).toBe(20)
    })
  })

  describe('User Status Display', () => {
    it('should display active status with correct styling', async () => {
      const store = useUserStore()
      store.users = [mockUsers[0]]

      await wrapper.vm.$nextTick()

      const statusBadge = wrapper.find('[data-testid="status-badge-1"]')
      expect(statusBadge.classes()).toContain('status-active')
    })

    it('should display inactive status with correct styling', async () => {
      const store = useUserStore()
      store.users = [mockUsers[1]]

      await wrapper.vm.$nextTick()

      const statusBadge = wrapper.find('[data-testid="status-badge-2"]')
      expect(statusBadge.classes()).toContain('status-inactive')
    })
  })

  describe('Error Handling', () => {
    it('should display error message when fetch fails', async () => {
      const store = useUserStore()
      store.error = 'Failed to fetch users'

      await wrapper.vm.$nextTick()

      expect(wrapper.find('[data-testid="error-message"]').exists()).toBe(true)
      expect(wrapper.find('[data-testid="error-message"]').text()).toContain('Failed to fetch users')
    })
  })
})
