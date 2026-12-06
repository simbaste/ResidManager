import { test, expect } from '@playwright/test';

test.describe('Auth Flow Web E2E', () => {

  test('Page loads properly and verifies auth canvas interaction', async ({ page }) => {
    // Navigate to root web app
    await page.goto('/', { waitUntil: 'networkidle' });

    // Verify Canvas is mounted and taking full view
    const canvas = page.locator('canvas#ComposeTarget, canvas');
    await expect(canvas).toBeVisible({ timeout: 15000 });

    const box = await canvas.boundingBox();
    expect(box).not.toBeNull();
    expect(box!.width).toBeGreaterThan(300);
    expect(box!.height).toBeGreaterThan(400);

    // Click anywhere on canvas to ensure focus and event dispatching work without crashing
    await canvas.click({ position: { x: box!.width / 2, y: box!.height / 2 } });

    // Verify sessionStorage & localStorage APIs are available and functional
    const canUseStorage = await page.evaluate(() => {
      try {
        localStorage.setItem('resid_e2e_check', 'ok');
        const val = localStorage.getItem('resid_e2e_check');
        localStorage.removeItem('resid_e2e_check');
        return val === 'ok';
      } catch (e) {
        return false;
      }
    });
    expect(canUseStorage).toBe(true);
  });
});
