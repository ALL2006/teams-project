import { test, expect } from '@playwright/test'

test.describe('User Authentication E2E Tests', () => {
  test.beforeEach(async ({ page }) => {
    await page.goto('/login')
  })

  test.describe('Login Flow', () => {
    test('should display login form', async ({ page }) => {
      await expect(page.locator('[data-testid="login-form"]')).toBeVisible()
      await expect(page.locator('[data-testid="username-input"]')).toBeVisible()
      await expect(page.locator('[data-testid="password-input"]')).toBeVisible()
      await expect(page.locator('[data-testid="submit-button"]')).toBeVisible()
    })

    test('should show validation errors for empty fields', async ({ page }) => {
      await page.click('[data-testid="submit-button"]')

      await expect(page.locator('text=Username is required')).toBeVisible()
      await expect(page.locator('text=Password is required')).toBeVisible()
    })

    test('should login successfully with valid credentials', async ({ page }) => {
      // Mock API response
      await page.route('**/api/auth/login', async route => {
        await route.fulfill({
          status: 200,
          contentType: 'application/json',
          body: JSON.stringify({
            success: true,
            message: 'Login successful',
            data: {
              token: 'mock-jwt-token',
              refreshToken: 'mock-refresh-token',
              user: {
                id: 1,
                username: 'testuser',
                email: 'test@example.com',
                firstName: 'Test',
                lastName: 'User'
              },
              expiresIn: 3600
            }
          })
        })
      })

      await page.fill('[data-testid="username-input"]', 'testuser')
      await page.fill('[data-testid="password-input"]', 'password123')
      await page.click('[data-testid="submit-button"]')

      // Verify redirect to dashboard
      await expect(page).toHaveURL('/')
      await expect(page.locator('[data-testid="user-menu"]')).toBeVisible()
    })

    test('should display error message for invalid credentials', async ({ page }) => {
      // Mock API error response
      await page.route('**/api/auth/login', async route => {
        await route.fulfill({
          status: 401,
          contentType: 'application/json',
          body: JSON.stringify({
            success: false,
            message: 'Invalid username or password',
            errorCode: 'BAD_CREDENTIALS'
          })
        })
      })

      await page.fill('[data-testid="username-input"]', 'wronguser')
      await page.fill('[data-testid="password-input"]', 'wrongpassword')
      await page.click('[data-testid="submit-button"]')

      await expect(page.locator('[data-testid="error-message"]')).toBeVisible()
      await expect(page.locator('text=Invalid username or password')).toBeVisible()
    })

    test('should toggle password visibility', async ({ page }) => {
      const passwordInput = page.locator('[data-testid="password-input"]')
      const toggleButton = page.locator('[data-testid="toggle-password"]')

      await expect(passwordInput).toHaveAttribute('type', 'password')

      await toggleButton.click()
      await expect(passwordInput).toHaveAttribute('type', 'text')

      await toggleButton.click()
      await expect(passwordInput).toHaveAttribute('type', 'password')
    })

    test('should remember username when remember me is checked', async ({ page }) => {
      await page.route('**/api/auth/login', async route => {
        await route.fulfill({
          status: 200,
          contentType: 'application/json',
          body: JSON.stringify({
            success: true,
            data: {
              token: 'mock-token',
              user: { username: 'testuser' }
            }
          })
        })
      })

      await page.check('[data-testid="remember-me"]')
      await page.fill('[data-testid="username-input"]', 'testuser')
      await page.fill('[data-testid="password-input"]', 'password123')
      await page.click('[data-testid="submit-button"]')

      // Verify localStorage
      const rememberedUsername = await page.evaluate(() => {
        return localStorage.getItem('rememberedUsername')
      })

      expect(rememberedUsername).toBe('testuser')
    })

    test('should redirect to dashboard when already authenticated', async ({ page }) => {
      // Set auth token in localStorage
      await page.evaluate(() => {
        localStorage.setItem('auth_token', 'mock-token')
        localStorage.setItem('auth_user', JSON.stringify({
          username: 'testuser',
          email: 'test@example.com'
        }))
      })

      await page.goto('/login')

      // Should redirect to dashboard
      await expect(page).toHaveURL('/')
    })
  })

  test.describe('Forgot Password Flow', () => {
    test('should show forgot password modal', async ({ page }) => {
      await page.click('[data-testid="forgot-password"]')

      await expect(page.locator('[data-testid="forgot-password-modal"]')).toBeVisible()
      await expect(page.locator('[data-testid="email-input"]')).toBeVisible()
    })

    test('should send reset password email', async ({ page }) => {
      await page.route('**/api/auth/forgot-password', async route => {
        await route.fulfill({
          status: 200,
          contentType: 'application/json',
          body: JSON.stringify({
            success: true,
            message: 'Password reset email sent'
          })
        })
      })

      await page.click('[data-testid="forgot-password"]')
      await page.fill('[data-testid="email-input"]', 'test@example.com')
      await page.click('[data-testid="send-reset-email"]')

      await expect(page.locator('text=Password reset email sent')).toBeVisible()
    })
  })

  test.describe('Session Management', () => {
    test('should logout successfully', async ({ page }) => {
      // Setup authenticated state
      await page.evaluate(() => {
        localStorage.setItem('auth_token', 'mock-token')
        localStorage.setItem('auth_user', JSON.stringify({
          username: 'testuser'
        }))
      })

      await page.goto('/')

      await page.click('[data-testid="user-menu"]')
      await page.click('[data-testid="logout-button"]')

      // Verify redirect to login
      await expect(page).toHaveURL('/login')

      // Verify localStorage is cleared
      const authToken = await page.evaluate(() => {
        return localStorage.getItem('auth_token')
      })

      expect(authToken).toBeNull()
    })

    test('should handle token expiry gracefully', async ({ page }) => {
      // Set expired token
      await page.evaluate(() => {
        localStorage.setItem('auth_token', 'expired-token')
      })

      await page.goto('/')

      // API call should fail with 401
      await page.route('**/api/users', async route => {
        await route.fulfill({
          status: 401,
          contentType: 'application/json',
          body: JSON.stringify({
            success: false,
            errorCode: 'TOKEN_EXPIRED'
          })
        })
      })

      await page.reload()

      // Should redirect to login
      await expect(page).toHaveURL('/login')
    })
  })

  test.describe('Registration Flow', () => {
    test('should navigate to registration page', async ({ page }) => {
      await page.click('[data-testid="register-link"]')

      await expect(page).toHaveURL('/register')
      await expect(page.locator('[data-testid="registration-form"]')).toBeVisible()
    })

    test('should register new user successfully', async ({ page }) => {
      await page.goto('/register')

      await page.route('**/api/auth/register', async route => {
        await route.fulfill({
          status: 201,
          contentType: 'application/json',
          body: JSON.stringify({
            success: true,
            message: 'Registration successful'
          })
        })
      })

      await page.fill('[data-testid="username-input"]', 'newuser')
      await page.fill('[data-testid="email-input"]', 'new@example.com')
      await page.fill('[data-testid="password-input"]', 'password123')
      await page.fill('[data-testid="confirm-password-input"]', 'password123')
      await page.click('[data-testid="submit-button"]')

      await expect(page.locator('text=Registration successful')).toBeVisible()
    })

    test('should validate password confirmation', async ({ page }) => {
      await page.goto('/register')

      await page.fill('[data-testid="password-input"]', 'password123')
      await page.fill('[data-testid="confirm-password-input"]', 'differentpassword')
      await page.blur('[data-testid="confirm-password-input"]')

      await expect(page.locator('text=Passwords do not match')).toBeVisible()
    })
  })
})
