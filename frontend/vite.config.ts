import react from '@vitejs/plugin-react'
import { defineConfig, loadEnv } from 'vite'
import tailwindcss from '@tailwindcss/vite'

// https://vite.dev/config/


/*
// this is the original one
export default defineConfig({
  plugins: [react()],
})
*/


/*
export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '');
  
  return {
    plugins: [react()],
    server: {
      port: parseInt(env.FRONTEND_PORT) || 5173,
      host: true,
    },
  }
})
*/



export default defineConfig(({ mode }) => {
 const env = loadEnv(mode, process.cwd(), '');
  return {
    plugins: [react(), tailwindcss()],
    server: {
      // Listen on all network interfaces so the browser on the host can reach Vite inside the Docker container
      // (the default, localhost, only accepts connections from inside the container itself)
      host: '0.0.0.0',

      // Port the dev server runs on; must match the port mapping in docker-compose (FRONTEND_PORT)
      port: Number(process.env.FRONTEND_PORT) || 5173,

      // Docker on Windows doesn't forward file-change events to the container,
      // so Vite checks for changes by polling instead (needed for hot reload to work)
      watch: {
        usePolling: true,
        interval: 500, // how often to check for changes, in ms
      },
    },
  }
})

