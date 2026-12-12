import react, { reactCompilerPreset } from '@vitejs/plugin-react'
import babel from '@rolldown/plugin-babel'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  // forward API calls to Spring Boot (avoids CORS in development)
  server: {
    proxy: {
      '/auth/': 'http://localhost:8080',
      '/api': 'http://localhost:8080',
      '/students': 'http://localhost:8080',
      '/courses': 'http://localhost:8080',
      '/admin': 'http://localhost:8080',
      '/students-api': {
        target: 'http://localhost:8080',
        rewrite: (path) => path.replace('/students-api', '/students'),
      },
    },
  },
  devtools: {
    // Remove this `apply` property to enable devtools for build as well
    apply: 'serve',
  },
  plugins: [
    react(),
    babel({ presets: [reactCompilerPreset()] })
  ],
})
