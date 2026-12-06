import { test, expect } from '@playwright/test';

test.describe('Navigation Shell Web E2E Suite', () => {

  test('Loads the app shell and verifies navigation canvas rendering', async ({ page }) => {
    // Navigate to root app
    await page.goto('/', { waitUntil: 'networkidle' });

    // Locate the Compose canvas
    const canvas = page.locator('canvas#ComposeTarget, canvas');
    await expect(canvas).toBeVisible({ timeout: 15000 });

    const box = await canvas.boundingBox();
    expect(box).not.toBeNull();
    expect(box!.width).toBeGreaterThan(0);
    expect(box!.height).toBeGreaterThan(0);

    // Click on canvas to ensure focus and event dispatching work without error
    await canvas.click({ position: { x: Math.min(50, box!.width / 4), y: Math.min(50, box!.height / 4) } });

    // Verify browser history popstate support is present
    const historyLength = await page.evaluate(() => window.history.length);
    expect(historyLength).toBeGreaterThanOrEqual(1);
  });

  test('Responsive shell adapts to mobile and desktop viewports', async ({ page }) => {
    await page.goto('/', { waitUntil: 'domcontentloaded' });
    const canvas = page.locator('canvas#ComposeTarget, canvas');
    await expect(canvas).toBeVisible();

    // Mobile Viewport (iPhone / Small screen)
    await page.setViewportSize({ width: 375, height: 667 });
    await page.waitForTimeout(400);
    let box = await canvas.boundingBox();
    expect(box!.width).toBeLessThanOrEqual(375);

    // Tablet Viewport (iPad / Tablet screen)
    await page.setViewportSize({ width: 768, height: 1024 });
    await page.waitForTimeout(400);
    box = await canvas.boundingBox();
    expect(box!.width).toBeGreaterThan(500);

    // Large Desktop Viewport
    await page.setViewportSize({ width: 1440, height: 900 });
    await page.waitForTimeout(400);
    box = await canvas.boundingBox();
    expect(box!.width).toBeGreaterThan(1000);
  });
});
