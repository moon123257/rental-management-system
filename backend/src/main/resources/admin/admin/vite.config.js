const path = require('path')

/**
 * Vue 3 + Element Plus + Vite 构建配置
 * 端口保持 8081，接口代理到后端 8080 /springbootjeb55
 */
module.exports = {
  base: './',
  plugins: [require('@vitejs/plugin-vue')()],
  resolve: {
    extensions: ['.mjs', '.js', '.mts', '.ts', '.jsx', '.tsx', '.json', '.vue'],
    alias: {
      '@': path.resolve(__dirname, 'src')
    }
  },
  server: {
    host: '0.0.0.0',
    port: 8081,
    open: false,
    proxy: {
      '/springbootjeb55': {
        target: 'http://localhost:8080/springbootjeb55/',
        changeOrigin: true,
        secure: false,
        rewrite: (p) => p.replace(/^\/springbootjeb55/, '')
      }
    }
  },
  build: {
    outDir: 'dist',
    chunkSizeWarningLimit: 5000
  }
}
