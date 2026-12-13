import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// I utveckling skickas /api vidare till backend. I Docker gör nginx samma sak.
export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/api': process.env.BACKEND_URL ?? 'http://localhost:8080',
    },
  },
})
