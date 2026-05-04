// src/pages/SchemaEditor.jsx

import { useState, useEffect } from "react"
import { useParams, useNavigate, useLocation } from "react-router-dom"
import api from "../api/api"

import {
  Box,
  Button,
  Typography,
  Paper,
  TextField,
  Alert,
  CircularProgress
} from "@mui/material"

import PlayArrowIcon from "@mui/icons-material/PlayArrow"
import SaveIcon from "@mui/icons-material/Save"



export default function SchemaEditor() {

  const { sourceId } = useParams()
  const location = useLocation()
  const navigate = useNavigate()

  const [schema, setSchema] = useState(null)
  const [editedContent, setEditedContent] = useState("")
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [regenerating, setRegenerating] = useState(false)
  const [error, setError] = useState("")
  const [success, setSuccess] = useState("")


  const formatSchema = (content) => {
    if (!content) return ""

    return content
      .replace(/\\n/g, "\n")
      .replace(/\\"/g, '"')
  }



  useEffect(() => {

    if (location.state) {

      const formatted = formatSchema(location.state.schemaContent)

      setSchema(location.state)
      setEditedContent(formatted)
      setLoading(false)

    } else {

      setError("Данные схемы не найдены")
      setLoading(false)

    }

  }, [location.state])



  const handleSave = async () => {

    setSaving(true)
    setError("")
    setSuccess("")

    try {

      await api.put(`/schema/${sourceId}`, {
        schemaContent: editedContent
      })

      setSuccess("Схема успешно сохранена")

    } catch (err) {

      console.error(err)

      setError(
        err.response?.data?.message ||
        "Ошибка при сохранении схемы"
      )

    } finally {

      setSaving(false)

    }

  }



  const handleOpenGraphiQL = async () => {

    setRegenerating(true)
    setError("")

    try {

      // regenerate schema
      await api.post(`/schema/regenerate/${sourceId}`)

      // redirect to graphiql
      navigate(`/graphql/${sourceId}`, {
        state: schema
      })

    } catch (err) {

      console.error(err)

      setError(
        err.response?.data?.message ||
        "Ошибка при регенерации схемы"
      )

    } finally {

      setRegenerating(false)

    }

  }



  if (loading) {

    return (
      <Box
        sx={{
          display: "flex",
          justifyContent: "center",
          alignItems: "center",
          height: "100vh"
        }}
      >
        <CircularProgress />
      </Box>
    )

  }



  return (

    <Box
      sx={{
        p: 3,
        height: "100vh",
        display: "flex",
        flexDirection: "column"
      }}
    >

      <Paper
        sx={{
          p: 3,
          flex: 1,
          display: "flex",
          flexDirection: "column"
        }}
      >

        <Box
          sx={{
            display: "flex",
            justifyContent: "space-between",
            alignItems: "center",
            mb: 2
          }}
        >

          <Box>

            <Typography
              variant="h5"
              sx={{ color: "#1976d2", fontWeight: "bold" }}
            >
              {schema?.schemaName}
            </Typography>

            <Typography variant="caption">
              {schema?.url}
            </Typography>

          </Box>


          <Box sx={{ display: "flex", gap: 2 }}>

            <Button
              variant="outlined"
              onClick={handleSave}
              disabled={saving}
              startIcon={<SaveIcon />}
            >
              {saving ? "Сохранение..." : "Сохранить"}
            </Button>


            <Button
              variant="contained"
              onClick={handleOpenGraphiQL}
              disabled={regenerating}
              startIcon={<PlayArrowIcon />}
            >
              {regenerating ? "Генерация..." : "GraphiQL"}
            </Button>

          </Box>

        </Box>



        {error && (
          <Alert severity="error" sx={{ mb: 2 }}>
            {error}
          </Alert>
        )}


        {success && (
          <Alert severity="success" sx={{ mb: 2 }}>
            {success}
          </Alert>
        )}



        <TextField
          fullWidth
          multiline
          value={editedContent}
          onChange={(e) => setEditedContent(e.target.value)}
          variant="outlined"
          sx={{
            flex: 1,
            "& .MuiInputBase-root": {
              height: "100%",
              fontFamily: "monospace",
              fontSize: "14px",
              alignItems: "flex-start"
            },
            "& textarea": {
              height: "100% !important",
              overflow: "auto !important",
              whiteSpace: "pre",
              fontFamily: "monospace"
            }
          }}
        />

      </Paper>

    </Box>

  )

}