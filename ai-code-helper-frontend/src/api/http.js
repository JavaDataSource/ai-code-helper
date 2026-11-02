import axios from 'axios'

/**
 * 统一的 HTTP 客户端
 * - baseURL 为 /api，开发环境下由 Vite 代理到 http://localhost:8081
 * - withCredentials 让浏览器自动携带 JSESSIONID Cookie，从而保持登录态
 */
const http = axios.create({
  baseURL: '/api',
  timeout: 15000,
  withCredentials: true,
})

export default http
