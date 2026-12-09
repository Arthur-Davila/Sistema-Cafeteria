const { defineConfig } = require("@playwright/test");

module.exports = defineConfig({
    testDir: "./e2e",
    timeout: 60000,
    expect: { timeout: 10000 },
    reporter: "list",
    workers: 1,
    use: {
        baseURL: process.env.BASE_URL || "http://127.0.0.1:8081",
        headless: true,
        screenshot: "only-on-failure",
        trace: "retain-on-failure"
    }
});
