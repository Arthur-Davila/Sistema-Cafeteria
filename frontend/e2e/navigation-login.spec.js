const { randomUUID } = require("node:crypto");
const { test, expect } = require("@playwright/test");

test("navega pelos módulos disponíveis sem erros no navegador", async ({ page }) => {
    const pageErrors = [];
    page.on("pageerror", error => pageErrors.push(error.message));

    await page.goto("/");
    await expect(page.getByRole("heading", { name: "Um bom café, do seu jeito." })).toBeVisible();

    await page.locator('[data-app-view="stock"]').click();
    const views = [
        ["overview", "Visão geral"],
        ["insumos", "Insumos"],
        ["estoque", "Estoque & lotes"],
        ["rastreio", "Rastreabilidade"],
        ["assinaturas", "Assinaturas"],
        ["promocoes", "Promoções"]
    ];

    for (const [view, title] of views) {
        await page.locator(`.nav-item[data-view="${view}"]`).click();
        await expect(page.locator("#page-title")).toHaveText(title);
        await expect(page.locator(`.nav-item[data-view="${view}"]`)).toHaveClass(/active/);
    }

    await page.locator('.app-switch-button[data-app-view="orders"]').click();
    await expect(page.locator("#orders-app")).toBeVisible();
    expect(pageErrors).toEqual([]);
});

test("login mantém o usuário na tela quando as credenciais são inválidas", async ({ page }) => {
    await page.goto("/gestao/login.html");

    const loginResponsePromise = page.waitForResponse(response =>
        response.url().endsWith("/api/acesso/login")
    );
    await page.locator('[name="matricula"]').fill(`E2E-${randomUUID()}`);
    await page.locator('[name="senha"]').fill(randomUUID());
    await page.getByRole("button", { name: "Entrar" }).click();

    const loginResponse = await loginResponsePromise;
    expect(loginResponse.ok()).toBeFalsy();
    await expect(page).toHaveURL(/\/gestao\/login\.html$/);
});
