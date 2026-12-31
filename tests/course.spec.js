import { test, expect } from '@playwright/test';

test('create, read, rename and delete a course draft', async ({ page }) => {
  const site = process.env.SITE;
  const code = 'LAB' + Date.now();
  await page.goto(site);
  await page.locator('[name=code]').fill(code);
  await page.locator('[name=title]').fill('First draft');
  await page.getByRole('button', { name: 'ایجاد درس' }).click();
  const card = page.locator('article').filter({ hasText: code });
  await expect(card.locator('h3')).toHaveText('First draft');
  await page.reload();
  await expect(card.locator('h3')).toHaveText('First draft');
  await page.goto(site + '/drafts.html');
  const row = page.locator('form').filter({ hasText: code });
  await row.getByRole('textbox').fill('Edited draft');
  await row.getByText('ذخیره').click();
  await expect(row.getByRole('status')).toHaveText('ذخیره شد');
  await page.goto(site);
  await expect(card.locator('h3')).toHaveText('Edited draft');
  await page.goto(site + '/drafts.html');
  await row.getByText('حذف').click();
  await expect(row).toHaveCount(0);
  await page.goto(site);
  await expect(page.locator('article').first()).toBeVisible();
  await expect(card).toHaveCount(0);
});
