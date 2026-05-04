import { createContext, useState } from "react"
import api from "../api/api" // импортируем api

export const AuthContext = createContext()

export const AuthProvider = ({children}) => {
  const [token, setToken] = useState(localStorage.getItem("accessToken"))

  const login = (data) => {
    console.log("Login data received in context:", data)
    
    if (data.access_token) {
      localStorage.setItem("accessToken", data.access_token)
      localStorage.setItem("refreshToken", data.refresh_token)
      setToken(data.access_token)
      console.log("Token saved in context from access_token")
    } 
    else if (data.accessToken) {
      localStorage.setItem("accessToken", data.accessToken)
      localStorage.setItem("refreshToken", data.refreshToken)
      setToken(data.accessToken)
      console.log("Token saved in context from accessToken")
    }
    else {
      console.error("No token field found in response:", data)
    }
  }

  const logout = () => {
    localStorage.clear()
    setToken(null)
  }

  // Функция для проверки токена и принудительного обновления
  const refreshToken = async () => {
    try {
      const refreshToken = localStorage.getItem("refreshToken")
      if (!refreshToken) {
        throw new Error("No refresh token")
      }

      const response = await api.post('/auth/refresh', {
        refresh_token: refreshToken
      })

      const { access_token, refresh_token } = response.data
      
      localStorage.setItem("accessToken", access_token)
      if (refresh_token) {
        localStorage.setItem("refreshToken", refresh_token)
      }
      
      setToken(access_token)
      return access_token
      
    } catch (error) {
      console.error("Failed to refresh token:", error)
      logout()
      window.location.href = "/login"
      throw error
    }
  }

  return (
    <AuthContext.Provider value={{token, login, logout, refreshToken}}>
      {children}
    </AuthContext.Provider>
  )
}