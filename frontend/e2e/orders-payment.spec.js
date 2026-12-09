const { test, expect } = require("@playwright/test");

const E2E_CLIENT_ID = "00000000-0000-0000-0000-0000000000e1";

test("cria pedido, paga, consulta a persistência e cancela o pedido", async ({ page, request }) => {
    let orderId;

    try {
        await page.goto("/");
        const productCard = page.locator("#order-menu .order-menu-card").first();
        await expect(productCard).toBeVisible();
        const productName = (await productCard.locator(".order-menu-info strong").textContent()).trim();
        await page.locator("#order-client-id").fill(E2E_CLIENT_ID);
        const itemResponsePromise = page.waitForResponse(response =>
            response.request().method() === "POST"
            && /\/api\/pedidos\/[^/]+\/itens$/.test(new URL(response.url()).pathname)
        );
        await productCard.locator("[data-add-product]").click();

        await expect(page.locator("#order-id-label")).toContainText("AGUARDANDO_PAGAMENTO");
        const orderLabel = await page.locator("#order-id-label").textContent();
        orderId = orderLabel.match(/[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}/i)?.[0];
        expect(orderId).toBeTruthy();
        const itemResponse = await itemResponsePromise;
        if (!itemResponse.ok()) {
            throw new Error(`A inclusão do item respondeu HTTP ${itemResponse.status()}: ${await itemResponse.text()}`);
        }
        await expect(page.locator("#home-cart-items")).toContainText(productName);

        await page.locator("#review-order").click();
        await page.locator("#go-to-payment").click();
        await expect(page.locator("#payment-form")).toBeVisible();
        await page.getByRole("button", { name: "Pagar pedido" }).click();
        await expect(page.locator("#payment-result")).toBeVisible();
        await expect(page.locator("#order-id-label")).toContainText("RECEBIDO");

        const persistedResponse = await request.get(`/api/pedidos/${orderId}`);
        expect(persistedResponse.ok()).toBeTruthy();
        const persistedOrder = await persistedResponse.json();
        expect(persistedOrder.status).toBe("RECEBIDO");
        expect(persistedOrder.itens.length).toBeGreaterThan(0);
        expect(Number(persistedOrder.total)).toBeGreaterThan(0);

        await page.locator('[data-order-screen="tracking"]').click();
        await expect(page.locator("#tracking-detail")).toContainText("RECEBIDO");
        await page.locator('#order-actions [data-order-action="cancelar"]').click();
        await expect(page.locator("#order-id-label")).toContainText("CANCELADO");

        const cancelledResponse = await request.get(`/api/pedidos/${orderId}`);
        expect(cancelledResponse.ok()).toBeTruthy();
        const cancelledOrder = await cancelledResponse.json();
        expect(cancelledOrder.status).toBe("CANCELADO");
    } finally {
        if (orderId) {
            const currentResponse = await request.get(`/api/pedidos/${orderId}`);
            expect(currentResponse.ok()).toBeTruthy();
            const currentOrder = await currentResponse.json();
            if (currentOrder.status !== "CANCELADO") {
                const cancellation = await request.post(`/api/pedidos/${orderId}/cancelamento`);
                expect(cancellation.ok()).toBeTruthy();
            }
        }
    }
});
