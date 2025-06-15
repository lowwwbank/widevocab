import {defineConfig} from "vite";
import react from "@vitejs/plugin-react";
import tsconfigPaths from "vite-tsconfig-paths";
import tailwindcss from "@tailwindcss/vite";
import {VitePWA} from "vite-plugin-pwa"

export default defineConfig({
    server: {
        proxy: {
            "/api": {
                target: "http://127.0.0.1:8080",
                changeOrigin: true,
                rewrite: (path) => path.replace(/^\/api/, "/api")
            }
        }
    },
    plugins: [VitePWA(), react(), tsconfigPaths(), tailwindcss()]
})