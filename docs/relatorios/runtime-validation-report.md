# Runtime Validation Report

**Generated**: 2026-12-09T02:33:48-03:00  
**Target**: `Sistema-Cafeteria` — branch `teste-estoque`

## Summary

| Step | Status | Exit Code | Details |
|---|---|---:|---|
| Startup | PASS | n/a | Existing app at `http://localhost:8080`; `/`, `/api/cardapio` and `/api/insumos` returned HTTP 200. |
| Integration tests | PASS | 0 | `mvn clean test`: 240 tests, including 71 Cucumber scenarios; 0 failures, errors or skips. |
| Browser E2E | FAIL | 1 | 4 Playwright tests across 3 files: 3 passed, 1 failed. Order item insertion returned HTTP 422. |

**Overall**: FAIL — the order journey cannot proceed with the currently seeded catalog.

## Environment

- Docker: AVAILABLE; PostgreSQL container `cafeteria-postgres` was running.
- Node.js: AVAILABLE, v24.21.0; npm v11.19.0.
- Playwright: AVAILABLE; Chromium ran the browser suite.
- Infrastructure tier: PRIMARY, Docker-managed PostgreSQL.
- Browser tier: PRIMARY, Playwright.
- No formal testing-strategy artifact was found. Existing functional assessment and traceability documents were used to identify current coverage and gaps.
- A separate launch attempt on port 8081 did not confirm a Java debug session. Runtime checks therefore used the already-running application on port 8080; no further launch was attempted.

## Test evidence

### Maven

- Command: `mvn clean test`
- Exit code: `0`
- Reactor test count: 240; failures: 0; errors: 0; skipped: 0.
- Cucumber: 71 scenarios passed.
- Persistence integration tests: 7 passed.

### Playwright

- Command: `BASE_URL=http://localhost:8080 npm test` from `frontend/`
- Exit code: `1`
- Results: 3 passed, 1 failed.
- Passing flows:
  - Navigation across the order, inventory, traceability, subscription and promotion screens, with no browser page errors.
  - Invalid credentials are rejected and the login page remains open.
  - Insumo creation, edit, read-back from the API, inactivation, reactivation and cleanup.
- Failing flow:
  - Creating an order succeeds, but adding the first active menu item fails with HTTP 422: `O produto Cappuccino ainda não tem setor de produção. Vincule-o a um setor na tela Setores.`
  - All four menu products returned `setor: null`; payment and tracking could not be exercised.
  - The main frontend does not expose a Setores screen, so the order journey is blocked until product-to-sector configuration is available.

## Data cleanup

- Test insumo: deleted after the browser flow.
- Synthetic orders: canceled and deleted from `pedido`, `pedido_item` and `pedido_historico`.
- Isolated database `cafeteria_e2e_20261209_0019`: dropped after confirming no active connections.
- Final verification: zero rows for the E2E client identifier and test-insumo name; isolated database absent.

## Coverage limits and issues

- The Maven suite validates domain/application behavior and selected JPA mappings; it does not demonstrate every F01–F19 story through the browser.
- Browser coverage in this run is limited to the flows listed above. Other forms and end-to-end integrations remain unverified.
- The order failure is a functional integration issue, not a Playwright selector issue. Production code was not changed during runtime validation.

| # | Severity | Description | Escalated to |
|---:|---|---|---|
| 1 | High | Active menu products are not linked to active production sectors, so the order UI offers products that the order API rejects. | Project team |

## Verdict

```yaml
environment:
  docker: AVAILABLE — PostgreSQL container running
  node: AVAILABLE — v24.21.0
  playwright: AVAILABLE — Chromium executed tests
  infra-tier: PRIMARY(Docker-based) — PostgreSQL available
  browser-tier: PRIMARY(Playwright) — 4 tests executed
startup: PASS — existing app at localhost:8080; GET / and API smoke checks returned 200; isolated 8081 launch remained unconfirmed
integration: PASS — exit_code: 0; passed: 240, failed: 0, skipped: 0; 71 Cucumber scenarios
e2e: FAIL — exit_code: 1; passed: 3, failed: 1; navigation/login, insumo CRUD, order/payment attempt; payment/tracking blocked by missing sector mapping
overall: FAIL — order creation is blocked by product-to-sector configuration missing from the active catalog
```
