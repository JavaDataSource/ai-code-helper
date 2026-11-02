import http from './http'

/** 注册：用户名 2-20 字符，密码 6-64 字符 */
export function register(username, password) {
  return http.post('/user/register', { username, password })
}

/** 登录：成功后服务端写入 HttpSession，前端靠 Cookie 保持登录态 */
export function login(username, password) {
  return http.post('/user/login', { username, password })
}

/** 登出：服务端销毁 HttpSession */
export function logout() {
  return http.post('/user/logout')
}

/** 当前登录用户（未登录返回 401） */
export function currentUser() {
  return http.get('/user/current')
}
