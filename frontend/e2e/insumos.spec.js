const { randomUUID } = require("node:crypto");
const { test, expect } = require("@playwright/test");

test("cadastra, edita, inativa e reativa um insumo persistido", async ({ page, request }) => {
    const nome = `E2E Insumo ${randomUUID()}`;
    const updatedName = `${nome} atualizado`;

    try {
        await page.goto("/");
        await page.locator('[data-app-view="stock"]').click();
        await page.locator('.nav-item[data-view="insumos"]').click();
        await expect(page.getByRole("heading", { name: "Insumos" })).toBeVisible();

        await page.getByRole("button", { name: "Novo insumo" }).click();
        const form = page.locator("#insumo-form");
        await form.locator('[name="nome"]').fill(nome);
        await form.locator('[name="unidadeMedida"]').selectOption("GRAMA");
        await form.locator('[name="quantidadeEstoque"]').fill("3");
        await form.locator('[name="quantidadeMinima"]').fill("0.5");
        await form.getByRole("button", { name: "Salvar insumo" }).click();

        const row = page.locator("#insumos-table tr").filter({ hasText: nome });
        await expect(row).toBeVisible();
        const initialListResponse = await request.get("/api/insumos");
        expect(initialListResponse.ok()).toBeTruthy();
        const initialList = await initialListResponse.json();
        const insumo = initialList.find(item => item.nome === nome);
        expect(insumo).toBeTruthy();
        expect(Number(insumo.quantidadeEstoque)).toBe(3);

        await row.getByRole("button", { name: "Editar" }).click();
        const editForm = page.locator("#insumo-form");
        await editForm.locator('[name="nome"]').fill(updatedName);
        await editForm.locator('[name="quantidadeEstoque"]').fill("7");
        await editForm.getByRole("button", { name: "Salvar insumo" }).click();

        const updatedRow = page.locator("#insumos-table tr").filter({ hasText: updatedName });
        await expect(updatedRow).toBeVisible();
        const updatedListResponse = await request.get("/api/insumos");
        expect(updatedListResponse.ok()).toBeTruthy();
        const updatedList = await updatedListResponse.json();
        const updated = updatedList.find(item => item.nome === updatedName);
        expect(updated).toBeTruthy();
        expect(Number(updated.quantidadeEstoque)).toBe(7);

        await updatedRow.locator(`[data-insumo-status="${updated.id}"]`).click();
        await expect(updatedRow.locator(".status-pill")).toHaveText("Inativo");
        await updatedRow.locator(`[data-insumo-status="${updated.id}"]`).click();
        await expect(updatedRow.locator(".status-pill")).toHaveText("Ativo");

        const activeListResponse = await request.get("/api/insumos");
        expect(activeListResponse.ok()).toBeTruthy();
        const activeList = await activeListResponse.json();
        const reactivated = activeList.find(item => item.id === updated.id);
        expect(reactivated.ativo).toBe(true);
    } finally {
        const listResponse = await request.get("/api/insumos");
        expect(listResponse.ok()).toBeTruthy();
        const list = await listResponse.json();
        const testInsumo = list.find(item => item.nome === nome || item.nome === updatedName);
        if (testInsumo) {
            const cleanupUpdate = await request.put(`/api/insumos/${testInsumo.id}`, {
                data: {
                    nome: testInsumo.nome,
                    unidadeMedida: testInsumo.unidadeMedida,
                    quantidadeEstoque: 0,
                    quantidadeMinima: 0
                }
            });
            expect(cleanupUpdate.ok()).toBeTruthy();
            const cleanupDelete = await request.delete(`/api/insumos/${testInsumo.id}`);
            expect(cleanupDelete.status()).toBe(204);
        }
    }
});
