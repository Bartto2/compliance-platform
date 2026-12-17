import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// En Figma (FIGMA=1) la demo se sirve bajo una ruta propia: rutas de recursos relativas.
export default defineConfig({
  base: process.env.FIGMA ? './' : '/',
  plugins: [react()],
  server: { port: 5173 },
})
