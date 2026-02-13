import { test, expect } from '@playwright/test'

test.describe('Role and Permission Management E2E Tests', () => {
  test.beforeEach(async ({ page }) => {
    // Authenticate as admin
    await page.goto('/login')

    await page.route('**/api/auth/login', async route => {
      await route.fulfill({
        status: 200,
        contentType: 'application/json',
        body: JSON.stringify({
          success: true,
          data: {
            token: 'mock-admin-token',
            user: {
              id: 1,
              username: 'admin',
              roles: ['ADMIN']
            }
          }
        })
      })
    })

    await page.fill('[data-testid="username-input"]', 'admin')
    await page.fill('[data-testid="password-input"]', 'admin123')
    await page.click('[data-testid="submit-button"]')

    await expect(page).toHaveURL('/')
  })

  test.describe('Role Management', () => {
    test('should display roles list', async ({ page }) => {
      await page.route('**/api/roles', async route => {
        await route.fulfill({
          status: 200,
          contentType: 'application/json',
          body: JSON.stringify([
            {
              id: 1,
              name: 'ADMIN',
              description: 'Administrator role',
              enabled: true
            },
            {
              id: 2,
              name: 'USER',
              description: 'Standard user role',
              enabled: true
            },
            {
              id: 3,
              name: 'MANAGER',
              description: 'Manager role',
              enabled: true
            }
          ])
        })
      })

      await page.goto('/roles')

      await expect(page.locator('[data-testid="roles-list"]')).toBeVisible()
      await expect(page.locator('[data-testid="role-item"]')).toHaveCount(3)
    })

    test('should create new role', async ({ page }) => {
      await page.route('**/api/roles', async route => {
        if (route.request().method() === 'POST') {
          await route.fulfill({
            status: 201,
            contentType: 'application/json',
            body: JSON.stringify({
              id: 4,
              name: 'MODERATOR',
              description: 'Moderator role',
              enabled: true
            })
          })
        }
      })

      await page.goto('/roles')
      await page.click('[data-testid="add-role-button"]')

      await page.fill('[data-testid="role-name-input"]', 'MODERATOR')
      await page.fill('[data-testid="role-description-input"]', 'Moderator role')

      // Select permissions
      await page.click('[data-testid="permission-user-read"]')
      await page.click('[data-testid="permission-user-update"]')

      await page.click('[data-testid="submit-button"]')

      await expect(page.locator('text=Role created successfully')).toBeVisible()
    })

    test('should edit existing role', async ({ page }) => {
      await page.route('**/api/roles/1', async route => {
        if (route.request().method() === 'PUT') {
          await route.fulfill({
            status: 200,
            contentType: 'application/json',
            body: JSON.stringify({
              id: 1,
              name: 'ADMIN',
              description: 'Updated description',
              enabled: true
            })
          })
        }
      })

      await page.goto('/roles')
      await page.click('[data-testid="edit-role-1"]')

      await page.fill('[data-testid="role-description-input"]', 'Updated description')
      await page.click('[data-testid="submit-button"]')

      await expect(page.locator('text=Role updated successfully')).toBeVisible()
    })

    test('should delete role', async ({ page }) => {
      await page.route('**/api/roles/3', async route => {
        if (route.request().method() === 'DELETE') {
          await route.fulfill({
            status: 200,
            contentType: 'application/json',
            body: JSON.stringify({
              success: true,
              message: 'Role deleted successfully'
            })
          })
        }
      })

      await page.goto('/roles')
      await page.click('[data-testid="delete-role-3"]')

      // Confirm deletion
      await page.click('[data-testid="confirm-delete"]')

      await expect(page.locator('text=Role deleted successfully')).toBeVisible()
    })
  })

  test.describe('Permission Assignment', () => {
    test('should display role permissions', async ({ page }) => {
      await page.route('**/api/roles/1', async route => {
        await route.fulfill({
          status: 200,
          contentType: 'application/json',
          body: JSON.stringify({
            id: 1,
            name: 'ADMIN',
            description: 'Administrator role',
            permissions: [
              { id: 1, resource: 'user', action: 'read', fullName: 'user:read' },
              { id: 2, resource: 'user', action: 'create', fullName: 'user:create' },
              { id: 3, resource: 'user', action: 'update', fullName: 'user:update' },
              { id: 4, resource: 'user', action: 'delete', fullName: 'user:delete' }
            ],
            enabled: true
          })
        })
      })

      await page.goto('/roles/1')

      await expect(page.locator('[data-testid="permissions-list"]')).toBeVisible()
      await expect(page.locator('[data-testid="permission-item"]')).toHaveCount(4)
    })

    test('should assign permissions to role', async ({ page }) => {
      await page.route('**/api/roles/2', async route => {
        if (route.request().method() === 'PUT') {
          await route.fulfill({
            status: 200,
            contentType: 'application/json',
            body: JSON.stringify({
              id: 2,
              name: 'USER',
              description: 'Standard user role',
              permissions: [
                { id: 1, resource: 'user', action: 'read', fullName: 'user:read' }
              ],
              enabled: true
            })
          })
        }
      })

      await page.goto('/roles/2')
      await page.click('[data-testid="edit-permissions-button"]')

      // Check additional permissions
      await page.click('[data-testid="permission-role-read"]')
      await page.click('[data-testid="permission-data-export"]')

      await page.click('[data-testid="save-permissions"]')

      await expect(page.locator('text=Permissions updated successfully')).toBeVisible()
    })
  })

  test.describe('Role Assignment to Users', () => {
    test('should assign role to user', async ({ page }) => {
      await page.route('**/api/users/2/assign', async route => {
        await route.fulfill({
          status: 200,
          contentType: 'application/json',
          body: JSON.stringify({
            success: true,
            message: 'Role assigned successfully'
          })
        })
      })

      await page.goto('/users/2')
      await page.click('[data-testid="assign-role-button"]')

      await page.selectOption('[data-testid="role-select"]', 'ADMIN')
      await page.click('[data-testid="confirm-assign"]')

      await expect(page.locator('text=Role assigned successfully')).toBeVisible()
    })

    test('should remove role from user', async ({ page }) => {
      await page.route('**/api/users/2/remove', async route => {
        await route.fulfill({
          status: 200,
          contentType: 'application/json',
          body: JSON.stringify({
            success: true,
            message: 'Role removed successfully'
          })
        })
      })

      await page.goto('/users/2')
      await page.click('[data-testid="remove-role-ADMIN"]')

      await expect(page.locator('text=Role removed successfully')).toBeVisible()
    })

    test('should display user roles', async ({ page }) => {
      await page.route('**/api/users/2', async route => {
        await route.fulfill({
          status: 200,
          contentType: 'application/json',
          body: JSON.stringify({
            success: true,
            data: {
              id: 2,
              username: 'user2',
              email: 'user2@example.com',
              roles: ['USER', 'MANAGER']
            }
          })
        })
      })

      await page.goto('/users/2')

      await expect(page.locator('[data-testid="user-roles"]')).toBeVisible()
      await expect(page.locator('[data-testid="role-badge"]')).toHaveCount(2)
    })
  })

  test.describe('Permission Checking', () => {
    test('should verify user permissions', async ({ page }) => {
      await page.route('**/api/users/1/permissions', async route => {
        await route.fulfill({
          status: 200,
          contentType: 'application/json',
          body: JSON.stringify([
            'user:read',
            'user:create',
            'user:update',
            'user:delete',
            'role:read',
            'role:assign'
          ])
        })
      })

      await page.goto('/users/1/permissions')

      await expect(page.locator('[data-testid="permissions-list"]')).toBeVisible()
      await expect(page.locator('[data-testid="permission-item"]')).toHaveCount(6)
    })

    test('should filter by resource', async ({ page }) => {
      await page.goto('/users/1/permissions')

      await page.selectOption('[data-testid="resource-filter"]', 'user')

      await expect(page.locator('[data-testid="permission-item"]')).toHaveCount(4)
    })
  })

  test.describe('Access Control', () => {
    test('should deny access to users without permission', async ({ page }) => {
      // Login as regular user without admin permissions
      await page.goto('/login')

      await page.route('**/api/auth/login', async route => {
        await route.fulfill({
          status: 200,
          contentType: 'application/json',
          body: JSON.stringify({
            success: true,
            data: {
              token: 'mock-user-token',
              user: {
                id: 2,
                username: 'regularuser',
                roles: ['USER']
              }
            }
          })
        })
      })

      await page.fill('[data-testid="username-input"]', 'regularuser')
      await page.fill('[data-testid="password-input"]', 'password123')
      await page.click('[data-testid="submit-button"]')

      // Try to access roles page
      await page.goto('/roles')

      // Should be redirected or show access denied
      await expect(page.locator('[data-testid="access-denied"]')).toBeVisible()
    })

    test('should hide actions without proper permissions', async ({ page }) => {
      // Login as user with read-only permissions
      await page.goto('/login')

      await page.route('**/api/auth/login', async route => {
        await route.fulfill({
          status: 200,
          contentType: 'application/json',
          body: JSON.stringify({
            success: true,
            data: {
              token: 'mock-readonly-token',
              user: {
                id: 3,
                username: 'readonly',
                roles: ['READONLY']
              }
            }
          })
        })
      })

      await page.fill('[data-testid="username-input"]', 'readonly')
      await page.fill('[data-testid="password-input"]', 'password123')
      await page.click('[data-testid="submit-button"]')

      await page.goto('/users')

      // Create, edit, delete buttons should not be visible
      await expect(page.locator('[data-testid="add-user-button"]')).not.toBeVisible()
      await expect(page.locator('[data-testid="edit-user-1"]')).not.toBeVisible()
      await expect(page.locator('[data-testid="delete-user-1"]')).not.toBeVisible()
    })
  })
})
