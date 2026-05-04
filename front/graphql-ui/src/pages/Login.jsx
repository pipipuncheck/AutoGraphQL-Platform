import { TextField, Button, Container, Alert, Box, Paper, Typography } from "@mui/material"
import { useState, useContext } from "react"
import axios from "axios"
import { AuthContext } from "../context/AuthContext"
import { useNavigate } from "react-router-dom"

export default function Login() {
  const [username, setUsername] = useState("")
  const [password, setPassword] = useState("")
  const [error, setError] = useState("")
  const [loading, setLoading] = useState(false)

  const { login } = useContext(AuthContext)
  const navigate = useNavigate()

  const handleLogin = async () => {
    if (!username || !password) {
      setError("Пожалуйста, введите имя пользователя и пароль")
      return
    }

    setError("")
    setLoading(true)

    try {
      console.log("Sending login request with:", { username, password })
      
      const data = JSON.stringify({
        username: username,
        password: password
      });

      const config = {
        method: 'post',
        url: 'http://localhost:8000/api/auth/login',
        headers: { 
          'Content-Type': 'application/json'
        },
        data: data
      };

      const res = await axios.request(config)
      
      console.log("Login response:", res.data)
      
      if (res.data.access_token) {
        localStorage.setItem("accessToken", res.data.access_token)
        console.log("Token saved as accessToken from access_token")
      } 

      const savedToken = localStorage.getItem("accessToken")
      console.log("Verified token in localStorage:", savedToken ? "Yes" : "No")
      
      login(res.data)
      navigate("/dashboard")
      
    } catch (err) {
      console.error("Login error:", err)
      
      if (err.response) {
        console.log("Error status:", err.response.status)
        console.log("Error data:", err.response.data)
        setError(err.response.data?.message || 
                 err.response.data?.error || 
                 `Ошибка ${err.response.status}: Не удалось войти`)
      } else if (err.request) {
        setError("Сервер не отвечает. Проверьте, запущен ли сервер.")
      } else {
        setError(`Ошибка запроса: ${err.message}`)
      }
    } finally {
      setLoading(false)
    }
  }

  // Обработчик нажатия клавиш
  const handleKeyPress = (event) => {
    if (event.key === 'Enter' && !loading) {
      handleLogin()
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
            Вход
          </Typography>
          
          {error && (
            <Alert severity="error" sx={{ mb: 2 }}>
              {error}
            </Alert>
          )}
          
          <TextField
            fullWidth
            label="Имя пользователя"
            value={username}
            onChange={e => setUsername(e.target.value)}
            onKeyPress={handleKeyPress} // Добавлено
            disabled={loading}
            margin="normal"
          />
          
          <TextField
            type="password"
            fullWidth
            label="Пароль"
            value={password}
            onChange={e => setPassword(e.target.value)}
            onKeyPress={handleKeyPress} // Добавлено
            disabled={loading}
            margin="normal"
          />
          
          <Button
            variant="outlined"
            onClick={handleLogin}
            disabled={loading}
            fullWidth
            sx={{ 
              mt: 3,
              color: '#1976d2',
              borderColor: '#1976d2',
              '&:hover': {
                borderColor: '#1565c0',
                backgroundColor: 'rgba(25, 118, 210, 0.04)'
              }
            }}
          >
            {loading ? "Вход..." : "Войти"}
          </Button>

          <Button
            variant="text"
            onClick={() => navigate("/register")}
            fullWidth
            sx={{ mt: 1 }}
          >
            Нет аккаунта? Зарегистрироваться
          </Button>
        </Paper>
      </Container>
    </Box>
  )
}