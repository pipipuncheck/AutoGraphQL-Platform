// src/pages/GraphQLPage.jsx
import React, { useState, useEffect, useContext, useCallback } from "react"
import { useParams, useNavigate, useLocation } from "react-router-dom"
import { GraphiQL } from "graphiql"
import { explorerPlugin } from "@graphiql/plugin-explorer"

import "graphiql/style.css"

import api from "../api/api.js"
import { AuthContext } from "../context/AuthContext.jsx"

import {
  Alert,
  CircularProgress,
  Box,
  IconButton,
  Tooltip,
  Typography,
  TextField,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  Button,
  Paper
} from "@mui/material"

import { Logout, Storage, ArrowBack } from "@mui/icons-material"

export default function GraphQLPage() {

  const { sourceId } = useParams()
  const location = useLocation()
  const { token, logout } = useContext(AuthContext)
  const navigate = useNavigate()

  const [loading, setLoading] = useState(true)
  const [error, setError] = useState(null)
  
  const [dbConfig, setDbConfig] = useState({
    url: location.state?.url || "",
    username: location.state?.username || "",
    password: location.state?.password || ""
  })
  
  const [openDialog, setOpenDialog] = useState(false)
  const [tempConfig, setTempConfig] = useState({ url: "", username: "", password: "" })
  const [savedSchema, setSavedSchema] = useState(null)

  useEffect(() => {
    const storedToken = token || localStorage.getItem("accessToken")

    if (!storedToken) {
      setError("Сессия истекла")
      setTimeout(() => {
        logout?.()
        navigate("/login")
      }, 2000)
      return
    }

    if (!dbConfig.url) {
      fetchSchemaDetails()
    } else {
      setLoading(false)
    }
  }, [token, navigate, logout, sourceId])

  const fetchSchemaDetails = async () => {
    try {
      const response = await api.get("/schema/my")
      const schema = response.data.find(s => s.sourceId === sourceId)
      
      if (schema) {
        setSavedSchema(schema)
        setTempConfig({
          url: schema.url || "",
          username: schema.username || "",
          password: ""
        })
        setOpenDialog(true)
      } else {
        setError("Схема не найдена")
      }
    } catch (err) {
      setError("Не удалось получить данные схемы")
    } finally {
      setLoading(false)
    }
  }

  const handleConnect = () => {
    if (!tempConfig.url || !tempConfig.username || !tempConfig.password) {
      setError("Пожалуйста, заполните все поля")
      return
    }

    setDbConfig(tempConfig)
    setOpenDialog(false)
    setError(null)
  }

  const fetcher = useCallback(async (graphQLParams) => {
    if (!dbConfig.url || !dbConfig.username || !dbConfig.password) {
      throw new Error("Не указаны параметры подключения к БД")
    }

    try {
      const response = await api.post(
        `/schema/graphql/${sourceId}`,
        {
          query: graphQLParams.query,
          variables: graphQLParams.variables,
          operationName: graphQLParams.operationName
        },
        {
          params: {
            url: dbConfig.url,
            username: dbConfig.username,
            password: dbConfig.password,
            schemaName: savedSchema?.schemaName || location.state?.schemaName || "" // Добавлено
          }
        }
      )

      return response.data
    } catch (error) {
      console.error("GraphQL request failed:", error)
      if (error.response) {
        return error.response.data
      }
      throw error
    }
  }, [sourceId, dbConfig, savedSchema, location.state?.schemaName])

  const explorer = explorerPlugin({
    title: "Обозреватель схемы",
    initiallyOpen: true,
    showAttribution: false
  })

  const initialHeaders = JSON.stringify({
    Authorization: `Bearer ${token || localStorage.getItem("accessToken")}`
  }, null, 2)

  const handleLogout = () => {
    logout?.()
    navigate("/login")
  }

  if (loading) {
    return (
      <Box
        sx={{
          height: "100vh",
          display: "flex",
          alignItems: "center",
          justifyContent: "center"
        }}
      >
        <CircularProgress size={60} />
      </Box>
    )
  }

  if (error && !openDialog) {
    return (
      <Box
        sx={{
          height: "100vh",
          display: "flex",
          alignItems: "center",
          justifyContent: "center"
        }}
      >
        <Alert severity="error">{error}</Alert>
      </Box>
    )
  }

  return (
    <>
      {/* Модальное окно для ввода параметров подключения */}
      <Dialog open={openDialog} onClose={() => navigate("/schemas")} maxWidth="sm" fullWidth>
        <DialogTitle>
          <Box display="flex" alignItems="center" gap={1}>
            <Storage sx={{ color: '#1976d2' }} />
            <Typography variant="h6" sx={{ color: '#1976d2', fontWeight: 'bold' }}>
              Подключение к базе данных
            </Typography>
          </Box>
        </DialogTitle>
        <DialogContent>
          <Typography variant="body2" color="text.secondary" sx={{ mb: 2, mt: 1 }}>
            Введите данные для подключения к схеме: {sourceId}
          </Typography>
          
          {error && (
            <Alert severity="error" sx={{ mb: 2 }}>
              {error}
            </Alert>
          )}

          <TextField
            fullWidth
            label="JDBC URL"
            value={tempConfig.url}
            onChange={e => setTempConfig({ ...tempConfig, url: e.target.value })}
            margin="normal"
            placeholder="jdbc:postgresql://192.168.1.42:5432/postgres"
            disabled={!!savedSchema?.url}
          />

          <TextField
            fullWidth
            label="Имя пользователя"
            value={tempConfig.username}
            onChange={e => setTempConfig({ ...tempConfig, username: e.target.value })}
            margin="normal"
            disabled={!!savedSchema?.username}
          />

          <TextField
            fullWidth
            label="Пароль"
            type="password"
            value={tempConfig.password}
            onChange={e => setTempConfig({ ...tempConfig, password: e.target.value })}
            margin="normal"
            autoFocus
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => navigate("/schemas")} sx={{ color: '#1976d2' }}>
            Отмена
          </Button>
          <Button 
            onClick={handleConnect} 
            variant="outlined"
            sx={{ 
              color: '#1976d2',
              borderColor: '#1976d2',
              '&:hover': {
                borderColor: '#1565c0',
                backgroundColor: 'rgba(25, 118, 210, 0.04)'
              }
            }}
          >
            Подключиться
          </Button>
        </DialogActions>
      </Dialog>

      {/* Основной интерфейс GraphQL */}
      {!openDialog && (
        <Box
          sx={{
            height: "100vh",
            width: "100%",
            display: "flex",
            flexDirection: "column"
          }}
        >
          {/* HEADER */}
          <Paper
            elevation={2}
            sx={{
              height: 60,
              display: "flex",
              alignItems: "center",
              justifyContent: "space-between",
              px: 3,
              bgcolor: '#f5f5f5',
              borderRadius: 0
            }}
          >
            <Box display="flex" alignItems="center" gap={3}>
              <IconButton 
                onClick={() => navigate("/schemas")}
                sx={{ color: '#1976d2' }}
              >
                <ArrowBack />
              </IconButton>
              <Box>
                <Typography variant="subtitle2" color="#1976d2" fontWeight="bold">
                  Источник: {savedSchema?.schemaName || location.state?.schemaName || "Без названия"}
                </Typography>
                <Typography variant="caption" color="text.secondary">
                  {dbConfig.url}
                </Typography>
              </Box>
            </Box>

            <Tooltip title="Выйти">
              <IconButton
                onClick={handleLogout}
                size="small"
                sx={{ color: '#1976d2' }}
              >
                <Logout fontSize="small"/>
              </IconButton>
            </Tooltip>
          </Paper>

          {/* GRAPHQL UI */}
          <Box
            sx={{
              flex: 1,
              overflow: "hidden",
              "& .graphiql-container": { height: "100%" }
            }}
          >
            <GraphiQL
              fetcher={fetcher}
              plugins={[explorer]}
              initialHeaders={initialHeaders}
              defaultEditorToolsVisibility={true}
              isHeadersEditorEnabled={true}
              shouldPersistHeaders={true}
            />
          </Box>
        </Box>
      )}
    </>
  )
}