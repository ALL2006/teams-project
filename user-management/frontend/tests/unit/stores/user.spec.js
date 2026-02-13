import { describe, it, expect, beforeEach, vi, afterEach } from 'vitest'
import { createPinia, setActivePinia } from 'pinia'
import { useUserStore } from '@/stores/user'
import axios from 'axios'
import MockAdapter from 'axios-mock-adapter'

describe('User Store', () => {
  let store
  let mockAxios

  const mockUsers = [
    {
      id: 1,
      username: 'testuser1',
      email: 'test1@example.com',
      firstName: 'Test',
      lastName: 'User 1',
      status: 'ACTIVE',
      department: 'IT',
      position: 'Developer'
    },
    {
      id: 2,
      username: 'testuser2',
      email: 'test2@example.com',
      firstName: 'Test',
      lastName: 'User 2',
      status: 'INACTIVE',
      department: 'HR',
      position: 'Manager'
    }
  ]

  beforeEach(() => {
    setActivePinia(createPinia())
    store = useUserStore()
    mockAxios = new MockAdapter(axios)
  })

  afterEach(() => {
    mockAxios.restore()
  })

  describe('Initial State', () => {
    it('should have correct initial state', () => {
      expect(store.users).toEqual([])
      expect(store.loading).toBe(false)
      expect(store.error).toBe(null)
      expect(store.currentPage).toBe(1)
      expect(store.pageSize).toBe(10)
      expect(store.totalElements).toBe(0)
      expect(store.searchTerm).toBe('')
    })
  })

  describe('Fetch Users', () => {
    it('should fetch users successfully', async () => {
      const responseData = {
        content: mockUsers,
        totalElements: 2,
        totalPages: 1
      }

      mockAxios.onGet('/api/users').reply(200, responseData)

      await store.fetchUsers()

      expect(store.users).toEqual(mockUsers)
      expect(store.totalElements).toBe(2)
      expect(store.loading).toBe(false)
      expect(store.error).toBe(null)
    })

    it('should set loading state while fetching', async () => {
      mockAxios.onGet('/api/users').reply(() => {
        expect(store.loading).toBe(true)
        return [200, { content: [], totalElements: 0 }]
      })

      await store.fetchUsers()
    })

    it('should handle fetch error', async () => {
      mockAxios.onGet('/api/users').reply(500, {
        message: 'Server error'
      })

      await store.fetchUsers()

      expect(store.error).toBeTruthy()
      expect(store.users).toEqual([])
    })

    it('should include pagination params in request', async () => {
      mockAxios.onGet('/api/users', { params: { page: 1, size: 10 } }).reply(200, {
        content: mockUsers,
        totalElements: 2
      })

      await store.fetchUsers()

      expect(mockAxios.history.get[0].params).toEqual({
        page: 1,
        size: 10
      })
    })
  })

  describe('Create User', () => {
    it('should create user successfully', async () => {
      const newUser = {
        username: 'newuser',
        email: 'new@example.com',
        password: 'password123',
        firstName: 'New',
        lastName: 'User'
      }

      const createdUser = { id: 3, ...newUser }

      mockAxios.onPost('/api/users').reply(201, createdUser)

      const result = await store.createUser(newUser)

      expect(result).toEqual(createdUser)
      expect(store.error).toBe(null)
    })

    it('should handle create error', async () => {
      const newUser = {
        username: 'newuser',
        email: 'new@example.com'
      }

      mockAxios.onPost('/api/users').reply(400, {
        message: 'Validation error'
      })

      await expect(store.createUser(newUser)).rejects.toThrow()
    })

    it('should refresh users list after create', async () => {
      const newUser = {
        username: 'newuser',
        email: 'new@example.com',
        password: 'password123'
      }

      mockAxios.onPost('/api/users').reply(201, { id: 3, ...newUser })
      mockAxios.onGet('/api/users').reply(200, {
        content: [...mockUsers, { id: 3, ...newUser }],
        totalElements: 3
      })

      await store.createUser(newUser)
      await store.fetchUsers()

      expect(store.users.length).toBe(3)
    })
  })

  describe('Update User', () => {
    it('should update user successfully', async () => {
      const updateData = {
        firstName: 'Updated',
        lastName: 'Name'
      }

      const updatedUser = { ...mockUsers[0], ...updateData }

      mockAxios.onPut(`/api/users/${mockUsers[0].id}`).reply(200, updatedUser)

      const result = await store.updateUser(mockUsers[0].id, updateData)

      expect(result).toEqual(updatedUser)
    })

    it('should handle update error', async () => {
      const updateData = { firstName: 'Updated' }

      mockAxios.onPut(`/api/users/${mockUsers[0].id}`).reply(404, {
        message: 'User not found'
      })

      await expect(store.updateUser(mockUsers[0].id, updateData)).rejects.toThrow()
    })
  })

  describe('Delete User', () => {
    it('should delete user successfully', async () => {
      mockAxios.onDelete(`/api/users/${mockUsers[0].id}`).reply(200)

      await store.deleteUser(mockUsers[0].id)

      expect(mockAxios.history.delete.length).toBe(1)
    })

    it('should handle delete error', async () => {
      mockAxios.onDelete(`/api/users/999`).reply(404, {
        message: 'User not found'
      })

      await expect(store.deleteUser(999)).rejects.toThrow()
    })
  })

  describe('Update User Status', () => {
    it('should update user status successfully', async () => {
      const newStatus = 'INACTIVE'
      const updatedUser = { ...mockUsers[0], status: newStatus }

      mockAxios.onPatch(`/api/users/${mockUsers[0].id}/status`).reply(200, updatedUser)

      const result = await store.updateUserStatus(mockUsers[0].id, newStatus)

      expect(result.status).toBe(newStatus)
    })

    it('should include status in request params', async () => {
      mockAxios.onPatch(`/api/users/${mockUsers[0].id}/status`, null, {
        params: { status: 'INACTIVE' }
      }).reply(200, mockUsers[0])

      await store.updateUserStatus(mockUsers[0].id, 'INACTIVE')

      expect(mockAxios.history.patch[0].params).toEqual({ status: 'INACTIVE' })
    })
  })

  describe('Search Users', () => {
    it('should search users by keyword', async () => {
      const keyword = 'test'
      mockAxios.onGet('/api/users/search', {
        params: { keyword, page: 0, size: 10 }
      }).reply(200, {
        content: [mockUsers[0]],
        totalElements: 1
      })

      await store.searchUsers(keyword)

      expect(store.users.length).toBe(1)
      expect(store.searchTerm).toBe(keyword)
    })

    it('should clear search and fetch all users', async () => {
      store.searchTerm = 'test'

      mockAxios.onGet('/api/users').reply(200, {
        content: mockUsers,
        totalElements: 2
      })

      await store.clearSearch()

      expect(store.searchTerm).toBe('')
      expect(mockAxios.history.get[0].params).not.toHaveProperty('keyword')
    })
  })

  describe('Pagination', () => {
    it('should change page', async () => {
      mockAxios.onGet('/api/users', {
        params: { page: 2, size: 10 }
      }).reply(200, {
        content: mockUsers,
        totalElements: 2
      })

      await store.setPage(2)

      expect(store.currentPage).toBe(2)
    })

    it('should change page size', async () => {
      mockAxios.onGet('/api/users', {
        params: { page: 1, size: 20 }
      }).reply(200, {
        content: mockUsers,
        totalElements: 2
      })

      await store.setPageSize(20)

      expect(store.pageSize).toBe(20)
      expect(store.currentPage).toBe(1)
    })

    it('should reset to first page when searching', async () => {
      store.currentPage = 3

      mockAxios.onGet('/api/users/search', {
        params: { keyword: 'test', page: 0, size: 10 }
      }).reply(200, {
        content: mockUsers,
        totalElements: 2
      })

      await store.searchUsers('test')

      expect(store.currentPage).toBe(1)
    })
  })

  describe('Get User by ID', () => {
    it('should fetch user by ID', async () => {
      mockAxios.onGet(`/api/users/${mockUsers[0].id}`).reply(200, mockUsers[0])

      const user = await store.getUserById(mockUsers[0].id)

      expect(user).toEqual(mockUsers[0])
    })

    it('should return null for non-existent user', async () => {
      mockAxios.onGet('/api/users/999').reply(404, {
        message: 'User not found'
      })

      const user = await store.getUserById(999)

      expect(user).toBeNull()
    })
  })

  describe('Get User by Username', () => {
    it('should fetch user by username', async () => {
      mockAxios.onGet(`/api/users/username/${mockUsers[0].username}`).reply(200, mockUsers[0])

      const user = await store.getUserByUsername(mockUsers[0].username)

      expect(user).toEqual(mockUsers[0])
    })
  })
})
