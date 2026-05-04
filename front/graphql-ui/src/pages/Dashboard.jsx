import { TextField, Button, Box, Alert, Paper, Typography } from "@mui/material"
import { useState, useEffect } from "react"
import api from "../api/api"
import { useNavigate } from "react-router-dom"

export default function Dashboard() {
  const [config, setConfig] = useState({
    schemaName: "",
    url: "",
    username: "",
    password: ""
  })
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState("")
  const navigate = useNavigate()

  useEffect(() => {
    const token = localStorage.getItem("accessToken")
    if (!token) {
      navigate("/login")
    }
  }, [navigate])

  // Обработчик Enter
  const handleKeyPress = (event) => {
    if (event.key === 'Enter' && !loading) {
      generate()
    }
  }

  const generate = async () => {
    // Проверка полей
    if (!config.url || !config.username || !config.password) {
      setError("Пожалуйста, заполните все поля")
      return
    }

    if (!config.schemaName) {
      setError("Пожалуйста, введите название схемы")
      return
    }

    setError("")
    setLoading(true)

    try {
      // Создаём новую схему через API
      await api.post("/schema", config)

      // После успешного создания перебрасываем на страницу со списком схем
      navigate("/schemas")

    } catch (err) {
      if (err.response?.status === 401) {
        setError("Ошибка аутентификации. Пожалуйста, войдите снова.")
        localStorage.removeItem("accessToken")
        setTimeout(() => navigate("/login"), 2000)
      } else {
        setError(err.response?.data?.message || "Не удалось создать схему")
      }
    } finally {
      setLoading(false)
    }
  }

  return (
    <Box
      sx={{
        minHeight: "100%",
        display: "flex",
        alignItems: "center",
        justifyContent: "center",
        p: 3
      }}
    >
      <Paper
        elevation={3}
        sx={{
          p: 4,
          maxWidth: 500,
          width: "100%"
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
          Подключение к базе данных
        </Typography>

        {error && (
          <Alert severity="error" sx={{ mb: 2 }}>
            {error}
          </Alert>
        )}

        <TextField
          fullWidth
          label="Название схемы"
          value={config.schemaName}
          onChange={e => setConfig({ ...config, schemaName: e.target.value })}
          onKeyPress={handleKeyPress}
          disabled={loading}
          margin="normal"
          placeholder="Например: Production DB, Test DB"
          required
        />

        <TextField
          fullWidth
          label="JDBC URL"
          value={config.url}
          onChange={e => setConfig({ ...config, url: e.target.value })}
          onKeyPress={handleKeyPress}
          disabled={loading}
          margin="normal"
          placeholder="jdbc:postgresql://localhost:5432/mydb"
        />

        <TextField
          fullWidth
          label="Имя пользователя БД"
          value={config.username}
          onChange={e => setConfig({ ...config, username: e.target.value })}
          onKeyPress={handleKeyPress}
          disabled={loading}
          margin="normal"
        />

        <TextField
          fullWidth
          label="Пароль БД"
          type="password"
          value={config.password}
          onChange={e => setConfig({ ...config, password: e.target.value })}
          onKeyPress={handleKeyPress}
          disabled={loading}
          margin="normal"
        />

        <Button
          variant="outlined"
          onClick={generate}
          disabled={loading}
          fullWidth
          size="large"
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
          {loading ? "Создание..." : "Создать схему"}
        </Button>
      </Paper>
    </Box>
  )
}