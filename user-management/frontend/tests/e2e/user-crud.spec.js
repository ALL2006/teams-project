import { test, expect } from '@playwright/test'

test.describe('User Management E2E Tests', () => {
  // Setup authentication before each test
  test.beforeEach(async ({ page }) => {
    // Mock authentication
    await page.goto('/login')

    await page.route('**/api/auth/login', async route => {
      await route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({
          success: true,
          data: {
            token: 'mock-jwt-token',
            user: {
              id: 1,
              username: 'admin',
              email: 'admin@example.com',
              firstName: 'Admin',
              lastName: 'User'
            }
          }
        })
      })
    })

    await page.fill('[data-testid="username-input"]', 'admin')
    await page.fill('[data-testid="password-input"]', 'admin123')
    await page.click('[data-testid="submit-button"]')

    // Wait for navigation to dashboard
    await expect(page).toHaveURL('/')
  })

  test.describe('User List View', () => {
    test('should display user list', async ({ page }) => {
      await page.route('**/api/users*', async route => {
        await route.fulfill({
          status: 200,
          contentType: 'application/json',
          body: JSON.stringify({
            content: [
              {
                id: 1,
                username: 'user1',
                email: 'user1@example.com',
                firstName: 'User',
                lastName: 'One',
                status: 'ACTIVE',
                department: 'IT',
                position: 'Developer'
              },
              {
                id: 2,
                username: 'user2',
                email: 'user2@example.com',
                firstName: 'User',
                lastName: 'Two',
                status: 'INACTIVE',
                department: 'HR',
                position: 'Manager'
              }
            ],
            totalElements: 2,
            totalPages: 1,
            pageNumber: 0
          })
        })
      })

      await page.goto('/users')

      await expect(page.locator('[data-testid="user-list"]')).toBeVisible()
      await expect(page.locator('[data-testid="user-row"]')).toHaveCount(2)
    })

    test('should search users by keyword', async ({ page }) => {
      await page.route('**/api/users/search*', async route => {
        await route.fulfill({
          status: 200,
          contentType: 'application/json',
          body: JSON.stringify({
            content: [
              {
                id: 1,
                username: 'user1',
                email: 'user1@example.com',
                firstName: 'User',
                lastName: 'One',
                status: 'ACTIVE'
              }
            ],
            totalElements: 1
          })
        })
      })

      await page.goto('/users')
      await page.fill('[data-testid="search-input"]', 'user1')

      // Wait for search results
      await expect(page.locator('[data-testid="user-row"]')).toHaveCount(1)
    })

    test('should paginate through user list', async ({ page }) => {
      await page.route('**/api/users*', async route => {
        const url = new URL(route.request().url())
        const pageParam = url.searchParams.get('page') || '0'

        await route.fulfill({
          status: 200,
          contentType: 'application/json',
          body: JSON.stringify({
            content: Array(10).fill(null).map((_, i) => ({
              id: parseInt(pageParam) * 10 + i + 1,
              username: `user${parseInt(pageParam) * 10 + i + 1}`,
              email: `user${parseInt(pageParam) * 10 + i + 1}@example.com`,
              status: 'ACTIVE'
            })),
            totalElements: 25,
            totalPages: 3,
            pageNumber: parseInt(pageParam)
          })
        })
      })

      await page.goto('/users')

      // Check pagination info
      await expect(page.locator('[data-testid="pagination"]')).toBeVisible()

      // Click next page
      await page.click('[data-testid="next-page"]')

      // Wait for page 2 to load
      await expect(page.locator('[data-testid="user-row"]').first()).toContainText('user11')
    })

    test('should display loading state', async ({ page }) => {
      // Delay the response
      await page.route('**/api/users*', async route => {
        await new Promise(resolve => setTimeout(resolve, 2000))
        await route.fulfill({
          status: 200,
          contentType: 'application/json',
          body: JSON.stringify({
            content: [],
            totalElements: 0
          })
        })
      })

      await page.goto('/users')

      await expect(page.locator('[data-testid="loading-spinner"]')).toBeVisible()
    })

    test('should display empty state when no users exist', async ({ page }) => {
      await page.route('**/api/users*', async route => {
        await route.fulfill({
          status: 200,
          contentType: 'application/json',
          body: JSON.stringify({
            content: [],
            totalElements: 0
          })
        })
      })

      await page.goto('/users')

      await expect(page.locator('[data-testid="empty-state"]')).toBeVisible()
      await expect(page.locator('text=No users found')).toBeVisible()
    })
  })

  test.describe('Create User', () => {
    test('should open create user modal', async ({ page }) => {
      await page.goto('/users')
      await page.click('[data-testid="add-user-button"]')

      await expect(page.locator('[data-testid="create-user-modal"]')).toBeVisible()
      await expect(page.locator('[data-testid="user-form"]')).toBeVisible()
    })

    test('should create new user successfully', async ({ page }) => {
      await page.route('**/api/users', async route => {
        if (route.request().method() === 'POST') {
          await route.fulfill({
            status: 201,
            contentType: 'application/json',
            body: JSON.stringify({
              success: true,
              message: 'User created successfully',
              data: {
                id: 3,
                username: 'newuser',
                email: 'newuser@example.com',
                firstName: 'New',
                lastName: 'User',
                status: 'ACTIVE'
              }
            })
          })
        } else {
          await route.continue()
        }
      })

      await page.goto('/users')
      await page.click('[data-testid="add-user-button"]')

      await page.fill('[data-testid="username-input"]', 'newuser')
      await page.fill('[data-testid="email-input"]', 'newuser@example.com')
      await page.fill('[data-testid="password-input"]', 'password123')
      await page.fill('[data-testid="firstName-input"]', 'New')
      await page.fill('[data-testid="lastName-input"]', 'User')
      await page.selectOption('[data-testid="department-select"]', 'IT')
      await page.fill('[data-testid="position-input"]', 'Developer')

      await page.click('[data-testid="submit-button"]')

      await expect(page.locator('text=User created successfully')).toBeVisible()
    })

    test('should validate required fields', async ({ page }) => {
      await page.goto('/users')
      await page.click('[data-testid="add-user-button"]')

      await page.click('[data-testid="submit-button"]')

      await expect(page.locator('text=Username is required')).toBeVisible()
      await expect(page.locator('text=Email is required')).toBeVisible()
      await expect(page.locator('text=Password is required')).toBeVisible()
    })

    test('should validate email format', async ({ page }) => {
      await page.goto('/users')
      await page.click('[data-testid="add-user-button"]')

      await page.fill('[data-testid="email-input"]', 'invalid-email')
      await page.blur('[data-testid="email-input"]')

      await expect(page.locator('text=Invalid email format')).toBeVisible()
    })
  })

  test.describe('Edit User', () => {
    test('should open edit user modal', async ({ page }) => {
      await page.route('**/api/users*', async route => {
        await route.fulfill({
          status: 200,
          contentType: 'application/json',
          body: JSON.stringify({
            content: [
              {
                id: 1,
                username: 'user1',
                email: 'user1@example.com',
                firstName: 'User',
                lastName: 'One',
                status: 'ACTIVE'
              }
            ],
            totalElements: 1
          })
        })
      })

      await page.goto('/users')
      await page.click('[data-testid="edit-user-1"]')

      await expect(page.locator('[data-testid="edit-user-modal"]')).toBeVisible()
      await expect(page.locator('[data-testid="username-input"]')).toHaveValue('user1')
    })

    test('should update user successfully', async ({ page }) => {
      await page.route('**/api/users/1', async route => {
        if (route.request().method() === 'PUT') {
          await route.fulfill({
            status: 200,
            contentType: 'application/json',
            body: JSON.stringify({
              success: true,
              message: 'User updated successfully',
              data: {
                id: 1,
                username: 'user1',
                email: 'updated@example.com',
                firstName: 'Updated',
                lastName: 'Name',
                status: 'ACTIVE'
              }
            })
          })
        }
      })

      await page.goto('/users')
      await page.click('[data-testid="edit-user-1"]')

      await page.fill('[data-testid="email-input"]', 'updated@example.com')
      await page.fill('[data-testid="firstName-input"]', 'Updated')

      await page.click('[data-testid="submit-button"]')

      await expect(page.locator('text=User updated successfully')).toBeVisible()
    })
  })

  test.describe('Delete User', () => {
    test('should show delete confirmation', async ({ page }) => {
      await page.route('**/api/users*', async route => {
        await route.fulfill({
          status: 200,
          contentType: 'application/json',
          body: JSON.stringify({
            content: [
              {
                id: 1,
                username: 'user1',
                email: 'user1@example.com',
                status: 'ACTIVE'
              }
            ],
            totalElements: 1
          })
        })
      })

      await page.goto('/users')
      await page.click('[data-testid="delete-user-1"]')

      await expect(page.locator('[data-testid="delete-confirm-dialog"]')).toBeVisible()
      await expect(page.locator('text=Are you sure you want to delete')).toBeVisible()
    })

    test('should delete user after confirmation', async ({ page }) => {
      await page.route('**/api/users/1', async route => {
        if (route.request().method() === 'DELETE') {
          await route.fulfill({
            status: 200,
            contentType: 'application/json',
            body: JSON.stringify({
              success: true,
              message: 'User deleted successfully'
            })
          })
        }
      })

      await page.goto('/users')
      await page.click('[data-testid="delete-user-1"]')
      await page.click('[data-testid="confirm-delete"]')

      await expect(page.locator('text=User deleted successfully')).toBeVisible()
    })

    test('should cancel delete operation', async ({ page }) => {
      await page.goto('/users')
      await page.click('[data-testid="delete-user-1"]')
      await page.click('[data-testid="cancel-delete"]')

      await expect(page.locator('[data-testid="delete-confirm-dialog"]')).not.toBeVisible()
    })
  })

  test.describe('User Status Management', () => {
    test('should update user status', async ({ page }) => {
      await page.route('**/api/users/1/status', async route => {
        await route.fulfill({
          status: 200,
          contentType: 'application/json',
          body: JSON.stringify({
            success: true,
            message: 'User status updated successfully',
            data: {
              id: 1,
              username: 'user1',
              status: 'INACTIVE'
            }
          })
        })
      })

      await page.goto('/users')
      await page.click('[data-testid="status-dropdown-1"]')
      await page.click('[data-testid="set-status-INACTIVE"]')

      await expect(page.locator('text=User status updated')).toBeVisible()
    })
  })

  test.describe('Filter Users', () => {
    test('should filter users by status', async ({ page }) => {
      await page.route('**/api/users/status/ACTIVE', async route => {
        await route.fulfill({
          status: 200,
          contentType: 'application/json',
          body: JSON.stringify([
            {
              id: 1,
              username: 'user1',
              status: 'ACTIVE'
            }
          ])
        })
      })

      await page.goto('/users')
      await page.click('[data-testid="filter-button"]')
      await page.selectOption('[data-testid="status-filter"]', 'ACTIVE')
      await page.click('[data-testid="apply-filter"]')

      await expect(page.locator('[data-testid="user-row"]')).toHaveCount(1)
    })

    test('should filter users by department', async ({ page }) => {
      await page.route('**/api/users/department/IT', async route => {
        await route.fulfill({
          status: 200,
          contentType: 'application/json',
          body: JSON.stringify([
            {
              id: 1,
              username: 'user1',
              department: 'IT'
            }
          ])
        })
      })

      await page.goto('/users')
      await page.click('[data-testid="filter-button"]')
      await page.selectOption('[data-testid="department-filter"]', 'IT')
      await page.click('[data-testid="apply-filter"]')

      await expect(page.locator('[data-testid="user-row"]')).toHaveCount(1)
    })
  })
})
