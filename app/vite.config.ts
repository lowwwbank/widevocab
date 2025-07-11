import {defineConfig} from "vite";
import react from "@vitejs/plugin-react";
import tsconfigPaths from "vite-tsconfig-paths";
import tailwindcss from "@tailwindcss/vite";
import {VitePWA} from "vite-plugin-pwa";

export default defineConfig(({mode}) => ({
    allowedHosts: true,
    base: "/",
    build: {
        outDir: "dist",
        assetsDir: "assets",
        emptyOutDir: true,
        sourcemap: mode !== "production",
        minify: "terser",
        chunkSizeWarningLimit: 1600,
    },
    server: {
        port: 3000,
        strictPort: true,
        host: true,
        origin: "http://0.0.0.0:3000",
        proxy: {
            "/api": {
                target: mode === "development"
                    ? "http://127.0.0.1:8080"
                    : "http://backend:8080",
                changeOrigin: true,
                secure: mode === "production",
                rewrite: (path) => path.replace(/^\/api/, "/api"),
            },
        }
    },
    preview: {
        port: 3000,
        strictPort: true,
        allowedHosts: true
    },
    plugins: [
        react(),
        tsconfigPaths(),
        tailwindcss(),
        VitePWA({
            registerType: "autoUpdate",
            includeAssets: ["favicon.ico", "apple-touch-icon.png", "mask-icon.svg"],
            manifest: {
                name: "WideVocab",
                short_name: "WideVocab",
                description: "WideVocab – Изучайте английский легко и эффективно – онлайн-курсы для любого уровня!",
                theme_color: "#ffffff",
                icons: [
                    {
                        src: "pwa-192x192.png",
                        sizes: "192x192",
                        type: "image/png",
                    },
                    {
                        src: "pwa-512x512.png",
                        sizes: "512x512",
                        type: "image/png",
                    },
                ],
            },
            workbox: {
                globPatterns: ["**/*.{js,css,html,ico,png,svg}"],
                runtimeCaching: [
                    {
                        urlPattern: /^https:\/\/api\.example\.com\/api/,
                        handler: "NetworkFirst",
                        options: {
                            cacheName: "api-cache",
                            expiration: {
                                maxEntries: 10,
                                maxAgeSeconds: 60 * 60 * 24, // 24 часа
                            },
                        },
                    },
                ],
            },
        }),
    ],
}));