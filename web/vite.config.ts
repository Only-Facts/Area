import react from '@vitejs/plugin-react'
import { defineConfig } from 'vitest/config'

const backend = process.env.AREA_API_PROXY_TARGET ?? 'http://127.0.0.1:8080'
const proxy = { '/api': backend, '/about.json': backend, '/oauth2': backend, '/login/oauth2': backend }

export default defineConfig({
  plugins: [react()],
  server: { proxy },
  preview: { proxy },
  test: { passWithNoTests: true, environment: 'node', include: ['src/**/*.test.ts'] },
})
