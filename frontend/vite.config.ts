import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// Configuração do servidor de desenvolvimento
// e encaminhamento das requisições aos microsserviços.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/lancamentos': {
        target: 'http://localhost:8081',
        changeOrigin: true
      },
      '/consolidacao': {
        target: 'http://localhost:8082',
        changeOrigin: true
      }
    }
  }
})