import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

// Les appels /api/... sont envoyés au backend Java (Tomcat, port 8080, application "tanymada")
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      // Tous les appels /api/* → Tomcat /tanymada/api/*
      "/api": {
        target: "http://localhost:8080",
        changeOrigin: true,
        rewrite: (path) => "/tanymada" + path,
      },
    },
  },
});