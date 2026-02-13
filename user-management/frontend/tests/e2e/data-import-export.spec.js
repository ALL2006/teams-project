import { test, expect } from '@playwright/test'
import { readFileSync } from 'fs'
import { join } from 'path'

test.describe('Data Import/Export E2E Tests', () => {
  test.beforeEach(async ({ page }) => {
    // Authenticate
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

  test.describe('Data Export', () => {
    test('should export users to Excel', async ({ page }) => {
      // Mock the export API
      await page.route('**/api/data/export/users', async route => {
        // Return a mock Excel file
        const mockExcelBuffer = Buffer.from('mock-excel-content')

        await route.fulfill({
          status: 200,
          headers: {
            'Content-Type': 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
            'Content-Disposition': 'attachment; filename="users.xlsx"'
          },
          body: mockExcelBuffer
        })
      })

      await page.goto('/users')
      await page.click('[data-testid="export-button"]')

      // Wait for download
      const downloadPromise = page.waitForEvent('download', { timeout: 5000 })
      const download = await downloadPromise

      expect(download.suggestedFilename()).toBe('users.xlsx')
    })

    test('should export filtered data', async ({ page }) => {
      // Apply filter first
      await page.goto('/users')
      await page.click('[data-testid="filter-button"]')
      await page.selectOption('[data-testid="status-filter"]', 'ACTIVE')
      await page.click('[data-testid="apply-filter"]')

      // Mock export with filtered data
      await page.route('**/api/data/export/users?status=ACTIVE', async route => {
        const mockExcelBuffer = Buffer.from('mock-excel-content')

        await route.fulfill({
          status: 200,
          headers: {
            'Content-Type': 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
            'Content-Disposition': 'attachment; filename="users-active.xlsx"'
          },
          body: mockExcelBuffer
        })
      })

      await page.click('[data-testid="export-button"]')

      const downloadPromise = page.waitForEvent('download', { timeout: 5000 })
      const download = await downloadPromise

      expect(download.suggestedFilename()).toContain('users')
    })

    test('should show export success notification', async ({ page }) => {
      await page.route('**/api/data/export/users', async route => {
        await route.fulfill({
          status: 200,
          headers: {
            'Content-Type': 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
            'Content-Disposition': 'attachment; filename="users.xlsx"'
          },
          body: Buffer.from('mock-content')
        })
      })

      await page.goto('/users')
      await page.click('[data-testid="export-button"]')

      await expect(page.locator('[data-testid="success-notification"]')).toBeVisible()
      await expect(page.locator('text=Data exported successfully')).toBeVisible()
    })

    test('should handle export error', async ({ page }) => {
      await page.route('**/api/data/export/users', async route => {
        await route.fulfill({
          status: 500,
          contentType: 'application/json',
          body: JSON.stringify({
            success: false,
            message: 'Export failed'
          })
        })
      })

      await page.goto('/users')
      await page.click('[data-testid="export-button"]')

      await expect(page.locator('[data-testid="error-notification"]')).toBeVisible()
      await expect(page.locator('text=Export failed')).toBeVisible()
    })
  })

  test.describe('Data Import', () => {
    test('should open import modal', async ({ page }) => {
      await page.goto('/users')
      await page.click('[data-testid="import-button"]')

      await expect(page.locator('[data-testid="import-modal"]')).toBeVisible()
      await expect(page.locator('[data-testid="file-upload-input"]')).toBeVisible()
    })

    test('should import users from Excel file', async ({ page }) => {
      // Mock import API
      await page.route('**/api/data/import/users', async route => {
        await route.fulfill({
          status: 201,
          contentType: 'application/json',
          body: JSON.stringify([
            {
              id: 10,
              username: 'importeduser1',
              email: 'imported1@example.com',
              firstName: 'Imported',
              lastName: 'User 1'
            },
            {
              id: 11,
              username: 'importeduser2',
              email: 'imported2@example.com',
              firstName: 'Imported',
              lastName: 'User 2'
            }
          ])
        })
      })

      await page.goto('/users')
      await page.click('[data-testid="import-button"]')

      // Create a mock file
      const fileInput = page.locator('[data-testid="file-upload-input"]')

      // In a real test, you would upload an actual file
      // For demo purposes, we'll simulate the file selection
      const mockFile = {
        name: 'users.xlsx',
        mimeType: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
        buffer: async () => Buffer.from('mock-excel-content')
      }

      await fileInput.setInputFiles({
        name: 'users.xlsx',
        mimeType: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
        buffer: Buffer.from('mock-content')
      })

      // Wait for file to be processed
      await expect(page.locator('[data-testid="file-name-display"]')).toBeVisible()
      await expect(page.locator('text=users.xlsx')).toBeVisible()

      await page.click('[data-testid="confirm-import"]')

      await expect(page.locator('text=2 users imported successfully')).toBeVisible()
    })

    test('should validate file format', async ({ page }) => {
      await page.goto('/users')
      await page.click('[data-testid="import-button"]')

      const fileInput = page.locator('[data-testid="file-upload-input"]')

      // Try to upload a non-Excel file
      await fileInput.setInputFiles({
        name: 'document.pdf',
        mimeType: 'application/pdf',
        buffer: Buffer.from('mock-pdf-content')
      })

      await expect(page.locator('[data-testid="file-error"]')).toBeVisible()
      await expect(page.locator('text=Please upload an Excel file')).toBeVisible()
    })

    test('should show import preview', async ({ page }) => {
      await page.route('**/api/data/import/preview', async route => {
        await route.fulfill({
          status: 200,
          contentType: 'application/json',
          body: JSON.stringify({
            success: true,
            data: [
              { username: 'user1', email: 'user1@example.com', department: 'IT' },
              { username: 'user2', email: 'user2@example.com', department: 'HR' }
            ]
          })
        })
      })

      await page.goto('/users')
      await page.click('[data-testid="import-button"]')

      // Upload file
      const fileInput = page.locator('[data-testid="file-upload-input"]')
      await fileInput.setInputFiles({
        name: 'users.xlsx',
        mimeType: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
        buffer: Buffer.from('mock-content')
      })

      // Wait for preview
      await expect(page.locator('[data-testid="import-preview"]')).toBeVisible()
      await expect(page.locator('[data-testid="preview-row"]')).toHaveCount(2)
    })

    test('should handle import errors gracefully', async ({ page }) => {
      await page.route('**/api/data/import/users', async route => {
        await route.fulfill({
          status: 400,
          contentType: 'application/json',
          body: JSON.stringify({
            success: false,
            message: 'Import failed',
            errors: [
              { row: 1, error: 'Duplicate username' },
              { row: 3, error: 'Invalid email format' }
            ]
          })
        })
      })

      await page.goto('/users')
      await page.click('[data-testid="import-button"]')

      const fileInput = page.locator('[data-testid="file-upload-input"]')
      await fileInput.setInputFiles({
        name: 'users.xlsx',
        mimeType: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
        buffer: Buffer.from('mock-content')
      })

      await page.click('[data-testid="confirm-import"]')

      await expect(page.locator('[data-testid="import-errors"]')).toBeVisible()
      await expect(page.locator('text=2 errors found')).toBeVisible()
      await expect(page.locator('text=Duplicate username')).toBeVisible()
      await expect(page.locator('text=Invalid email format')).toBeVisible()
    })

    test('should cancel import operation', async ({ page }) => {
      await page.goto('/users')
      await page.click('[data-testid="import-button"]')

      const fileInput = page.locator('[data-testid="file-upload-input"]')
      await fileInput.setInputFiles({
        name: 'users.xlsx',
        mimeType: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
        buffer: Buffer.from('mock-content')
      })

      await page.click('[data-testid="cancel-import"]')

      await expect(page.locator('[data-testid="import-modal"]')).not.toBeVisible()
    })

    test('should show import progress', async ({ page }) => {
      // Mock API with delay to show progress
      await page.route('**/api/data/import/users', async route => {
        // Simulate slow processing
        await new Promise(resolve => setTimeout(resolve, 2000))

        await route.fulfill({
          status: 201,
          contentType: 'application/json',
          body: JSON.stringify([
            { id: 10, username: 'importeduser' }
          ])
        })
      })

      await page.goto('/users')
      await page.click('[data-testid="import-button"]')

      const fileInput = page.locator('[data-testid="file-upload-input"]')
      await fileInput.setInputFiles({
        name: 'users.xlsx',
        mimeType: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
        buffer: Buffer.from('mock-content')
      })

      await page.click('[data-testid="confirm-import"]')

      // Check progress indicator
      await expect(page.locator('[data-testid="import-progress"]')).toBeVisible()
      await expect(page.locator('[data-testid="progress-bar"]')).toBeVisible()
    })
  })

  test.describe('Bulk Operations', () => {
    test('should support bulk delete', async ({ page }) => {
      await page.route('**/api/users/bulk-delete', async route => {
        await route.fulfill({
          status: 200,
          contentType: 'application/json',
          body: JSON.stringify({
            success: true,
            message: '3 users deleted successfully'
          })
        })
      })

      await page.goto('/users')

      // Select multiple users
      await page.check('[data-testid="select-user-1"]')
      await page.check('[data-testid="select-user-2"]')
      await page.check('[data-testid="select-user-3"]')

      await page.click('[data-testid="bulk-delete-button"]')

      // Confirm bulk action
      await page.click('[data-testid="confirm-bulk-delete"]')

      await expect(page.locator('text=3 users deleted successfully')).toBeVisible()
    })

    test('should support bulk status update', async ({ page }) => {
      await page.route('**/api/users/bulk-update', async route => {
        await route.fulfill({
          status: 200,
          contentType: 'application/json',
          body: JSON.stringify({
            success: true,
            message: '3 users updated successfully'
          })
        })
      })

      await page.goto('/users')

      // Select multiple users
      await page.check('[data-testid="select-user-1"]')
      await page.check('[data-testid="select-user-2"]')
      await page.check('[data-testid="select-user-3"]')

      await page.click('[data-testid="bulk-update-button"]')
      await page.selectOption('[data-testid="bulk-status-select"]', 'INACTIVE')
      await page.click('[data-testid="confirm-bulk-update"]')

      await expect(page.locator('text=3 users updated successfully')).toBeVisible()
    })
  })
})
