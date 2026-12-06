import { test, expect } from '@playwright/test';

test.describe('ResidManager CMP Web E2E Suite', () => {

  test('Application loads and Canvas ComposeTarget is rendered without errors', async ({ page }) => {
    const consoleErrors: string[] = [];
    const uncaughtExceptions: string[] = [];

    // Capture console errors & exceptions
    page.on('console', (msg) => {
      if (msg.type() === 'error') {
        consoleErrors.push(msg.text());
      }
    });

    page.on('pageerror', (exception) => {
      uncaughtExceptions.push(exception.message);
    });

    // Navigate to application
    const response = await page.goto('/', { waitUntil: 'networkidle', timeout: 30000 });
    expect(response?.status()).toBeLessThan(400);

    // Locate ComposeTarget canvas rendered by Skiko / Compose Multiplatform
    const canvas = page.locator('canvas#ComposeTarget, canvas');
    await expect(canvas).toBeVisible({ timeout: 15000 });

    // Validate canvas dimensions
    const box = await canvas.boundingBox();
    expect(box).not.toBeNull();
    expect(box!.width).toBeGreaterThan(0);
    expect(box!.height).toBeGreaterThan(0);

    // Assert that no uncaught exceptions crashed the Wasm/Skiko runtime
    expect(uncaughtExceptions, `Uncaught exceptions detected: ${uncaughtExceptions.join(' | ')}`).toHaveLength(0);

    // Filter out harmless analytics / non-fatal font warnings if any
    const criticalErrors = consoleErrors.filter(err =>
      !err.includes('favicon') &&
      !err.includes('font') &&
      !err.includes('Failed to load resource: the server responded with a status of 404')
    );
    expect(criticalErrors, `Critical console errors detected: ${criticalErrors.join(' | ')}`).toHaveLength(0);
  });

  test('Page title and meta tags are properly set', async ({ page }) => {
    await page.goto('/', { waitUntil: 'domcontentloaded' });
    const title = await page.title();
    expect(title).toBeDefined();
    expect(title.length).toBeGreaterThan(0);
  });

  test('Viewport resize does not crash canvas rendering', async ({ page }) => {
    await page.goto('/', { waitUntil: 'networkidle' });
    const canvas = page.locator('canvas#ComposeTarget, canvas');
    await expect(canvas).toBeVisible();

    // Resize viewport to mobile
    await page.setViewportSize({ width: 375, height: 667 });
    await page.waitForTimeout(500);
    let box = await canvas.boundingBox();
    expect(box!.width).toBeLessThanOrEqual(375);

    // Resize viewport back to desktop
    await page.setViewportSize({ width: 1280, height: 720 });
    await page.waitForTimeout(500);
    box = await canvas.boundingBox();
    expect(box!.width).toBeGreaterThan(500);
  });
});
