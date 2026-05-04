// src/pages/Register.jsx
import React, { useState, useContext } from "react"
import { useNavigate } from "react-router-dom"
import { AuthContext } from "../context/AuthContext.jsx"
import {
  TextField,
  Button,
  Box,
  Typography,
  Container,
  Paper,
  Alert
} from "@mui/material"
import api from "../api/api.js"

const Register = () => {
  const navigate = useNavigate()
  const { login } = useContext(AuthContext)  // используем login из контекста

  const [form, setForm] = useState({
    username: "",
    password: "",
    email: "",
    firstName: "",
    lastName: ""
  })
  const [error, setError] = useState("")
  const [loading, setLoading] = useState(false)

  const handleChange = (e) => {
    setForm({ ...form, [e.target.name]: e.target.value })
  }

  // Обработчик нажатия клавиш
  const handleKeyPress = (event) => {
    if (event.key === 'Enter' && !loading) {
      handleSubmit(event)
    }
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    setError("")
    setLoading(true)

    try {
      // 1. Регистрация
      await api.post("/auth/register", form)
      
      // 2. Сразу логинимся после успешной регистрации
      const loginResponse = await api.post("/auth/login", {
        username: form.username,
        password: form.password
      })

      console.log("Login after register response:", loginResponse.data)

      // 3. Сохраняем токены
      if (loginResponse.data.access_token) {
        localStorage.setItem("accessToken", loginResponse.data.access_token)
        localStorage.setItem("refreshToken", loginResponse.data.refresh_token)
      }

      // 4. Обновляем контекст
      login(loginResponse.data)

      // 5. Редирект в дашборд
      navigate("/dashboard")
      
    } catch (err) {
      console.error(err)
      if (err.response?.status === 401) {
        setError("Ошибка входа после регистрации. Попробуйте войти вручную.")
      } else {
        setError(err.response?.data?.message || "Ошибка регистрации, попробуйте снова")
      }
    } finally {
      setLoading(false)
    }
  }

  return (
    <Box
      sx={{
        minHeight: "100vh",
        display: "flex",
        alignItems: "center",
        justifyContent: "center",
        bgcolor: "#f5f5f5"
      }}
    >
      <Container maxWidth="sm">
        <Paper
          elevation={3}
          sx={{
            p: 4,
            display: "flex",
            flexDirection: "column"
          }}
        >
          <Typography 
            variant="h4" 
            component="h1" 
            gutterBottom 
            align="center"
            sx={{ 
              mb: 3,
              color: '#1976d2',
              fontWeight: 'bold'
            }}
          >
            Регистрация
          </Typography>

          {error && (
            <Alert severity="error" sx={{ mb: 2 }}>
              {error}
            </Alert>
          )}

          <Box
            component="form"
            onSubmit={handleSubmit}
            sx={{ display: "flex", flexDirection: "column", gap: 2 }}
          >
            <TextField
              fullWidth
              label="Имя пользователя"
              name="username"
              value={form.username}
              onChange={handleChange}
              onKeyPress={handleKeyPress}
              required
              disabled={loading}
            />
            
            <TextField
              fullWidth
              label="Пароль"
              name="password"
              type="password"
              value={form.password}
              onChange={handleChange}
              onKeyPress={handleKeyPress}
              required
              disabled={loading}
            />
            
            <TextField
              fullWidth
              label="Email"
              name="email"
              type="email"
              value={form.email}
              onChange={handleChange}
              onKeyPress={handleKeyPress}
              required
              disabled={loading}
            />
            
            <TextField
              fullWidth
              label="Имя"
              name="firstName"
              value={form.firstName}
              onChange={handleChange}
              onKeyPress={handleKeyPress}
              disabled={loading}
            />
            
            <TextField
              fullWidth
              label="Фамилия"
              name="lastName"
              value={form.lastName}
              onChange={handleChange}
              onKeyPress={handleKeyPress}
              disabled={loading}
            />

            <Button
              variant="outlined"
              type="submit"
              disabled={loading}
              fullWidth
              sx={{ 
                mt: 2,
                color: '#1976d2',
                borderColor: '#1976d2',
                '&:hover': {
                  borderColor: '#1565c0',
                  backgroundColor: 'rgba(25, 118, 210, 0.04)'
                }
              }}
            >
              {loading ? "Регистрация..." : "Зарегистрироваться"}
            </Button>

            <Button
              variant="text"
              onClick={() => navigate("/login")}
              fullWidth
              sx={{ mt: 1 }}
            >
              Уже есть аккаунт? Войти
            </Button>
          </Box>
        </Paper>
      </Container>
    </Box>
  )
}

export default Register