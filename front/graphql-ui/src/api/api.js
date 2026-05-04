import axios from "axios"

const api = axios.create({
  baseURL: "http://localhost:8000/api",
  headers: {
    "Content-Type": "application/json"
  }
})

// Флаг, чтобы избежать бесконечного цикла при обновлении токена
let isRefreshing = false
let failedQueue = []

const processQueue = (error, token = null) => {
  failedQueue.forEach(prom => {
    if (error) {
      prom.reject(error)
    } else {
      prom.resolve(token)
    }
  })
  failedQueue = []
}

api.interceptors.request.use(config => {
  const token = localStorage.getItem("accessToken")
  console.log("Token from localStorage in interceptor:", token ? token.substring(0, 20) + "..." : "No token")
  
  if (token) {
    const parts = token.split('.')
    console.log("Token parts count:", parts.length)
    
    config.headers.Authorization = `Bearer ${token}`
    console.log("Authorization header set:", config.headers.Authorization.substring(0, 30) + "...")
  } else {
    console.log("No token found in localStorage")
  }
  
  return config
})

api.interceptors.response.use(
  response => response,
  async error => {
    const originalRequest = error.config

    // Если ошибка не 401 или запрос уже повторялся
    if (error.response?.status !== 401 || originalRequest._retry) {
      return Promise.reject(error)
    }

    // Если это запрос на обновление токена и он тоже упал с 401
    if (originalRequest.url === '/auth/refresh') {
      console.error("Refresh token expired")
      localStorage.clear()
      window.location.href = "/login"
      return Promise.reject(error)
    }

    // Пытаемся обновить токен
    if (!isRefreshing) {
      isRefreshing = true
      originalRequest._retry = true

      try {
        const refreshToken = localStorage.getItem("refreshToken")
        
        if (!refreshToken) {
          throw new Error("No refresh token")
        }

        console.log("Attempting to refresh token...")
        
        const response = await axios.post(
          'http://localhost:8000/api/auth/refresh',
          { refresh_token: refreshToken },
          { headers: { 'Content-Type': 'application/json' } }
        )

        const { access_token, refresh_token } = response.data

        // Сохраняем новые токены
        localStorage.setItem("accessToken", access_token)
        if (refresh_token) {
          localStorage.setItem("refreshToken", refresh_token)
        }

        console.log("Token refreshed successfully")

        // Обновляем заголовок для оригинального запроса
        originalRequest.headers.Authorization = `Bearer ${access_token}`
        
        // Обрабатываем очередь ожидающих запросов
        processQueue(null, access_token)
        
        // Повторяем оригинальный запрос
        return api(originalRequest)
        
      } catch (refreshError) {
        console.error("Failed to refresh token:", refreshError)
        processQueue(refreshError, null)
        
        // Если не удалось обновить токен - чистим и редирект
        localStorage.clear()
        window.location.href = "/login"
        return Promise.reject(refreshError)
        
      } finally {
        isRefreshing = false
      }
    }

    // Если уже идет обновление токена, добавляем запрос в очередь
    return new Promise((resolve, reject) => {
      failedQueue.push({
        resolve: (token) => {
          originalRequest.headers.Authorization = `Bearer ${token}`
          resolve(api(originalRequest))
        },
        reject: (err) => {
          reject(err)
        }
      })
    })
  }
)

export default api