import { Box, Container, Typography, Button, Paper } from "@mui/material"
import { useNavigate } from "react-router-dom"
import GitHubIcon from '@mui/icons-material/GitHub'

export default function Landing() {
  const navigate = useNavigate()

  return (
    <Box sx={{ minHeight: '100vh', bgcolor: '#f5f5f5' }}>
      {/* Hero секция */}
      <Box sx={{ bgcolor: '#1976d2', color: 'white', py: 8 }}>
        <Container maxWidth="lg">
          <Typography variant="h2" component="h1" gutterBottom fontWeight="bold">
            AutoGraphQL Platform
          </Typography>
          <Typography variant="h5" sx={{ mb: 4, maxWidth: 800 }}>
            Платформа автоматической генерации GraphQL API на основе внешних источников данных
          </Typography>
          
          <Box sx={{ display: 'flex', gap: 2, flexWrap: 'wrap' }}>
            <Button 
              variant="contained" 
              size="large"
              onClick={() => navigate("/login")}
              sx={{ 
                bgcolor: 'white', 
                color: '#1976d2',
                '&:hover': { bgcolor: '#f0f0f0' }
              }}
            >
              Войти
            </Button>
            <Button 
              variant="outlined" 
              size="large"
              onClick={() => navigate("/register")}
              sx={{ 
                borderColor: 'white', 
                color: 'white',
                '&:hover': { borderColor: 'white', bgcolor: 'rgba(255,255,255,0.1)' }
              }}
            >
              Зарегистрироваться
            </Button>
            <Button 
              variant="outlined" 
              size="large"
              href="https://github.com/pipipuncheck/AutoGraphQL-Platform"
              target="_blank"
              startIcon={<GitHubIcon />}
              sx={{ 
                borderColor: 'white', 
                color: 'white',
                '&:hover': { borderColor: 'white', bgcolor: 'rgba(255,255,255,0.1)' }
              }}
            >
              GitHub
            </Button>
          </Box>
        </Container>
      </Box>

      {/* Секция с описанием */}
      <Container maxWidth="lg" sx={{ py: 8 }}>
        <Paper elevation={3} sx={{ p: 4 }}>
          <Typography variant="h4" gutterBottom color="#1976d2">
            О проекте
          </Typography>
          
          <Typography variant="body1" paragraph>
            AutoGraphQL Platform — это инструмент, который избавляет разработчиков от рутины. 
            Вместо того чтобы вручную писать код для каждой таблицы в базе данных, 
            платформа сама подключается к БД, изучает её структуру и автоматически создает готовое GraphQL API.
          </Typography>

          <Typography variant="body1" paragraph>
            Можно самому дополнить сгенерированную GraphQL-схему или использовать готовую для выполнения 
            запросов, создания, обновления и удаления данных – без написания единой строки кода.
          </Typography>

          <Typography variant="body1">
            <strong>Автор:</strong> Мунтяну Алексей Владимирович, группа М8О-401Б-22
          </Typography>
        </Paper>
      </Container>
    </Box>
  )
}