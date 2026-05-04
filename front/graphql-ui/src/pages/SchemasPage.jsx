import { useEffect, useState } from "react"
import api from "../api/api"
import { useNavigate } from "react-router-dom"
import { 
  Box, 
  Button, 
  Typography, 
  Container,
  List,
  ListItem,
  ListItemText,
  Divider,
  Paper,
  Chip,
  IconButton,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogContentText,
  DialogActions
} from "@mui/material"
import DeleteIcon from '@mui/icons-material/Delete'

export default function SchemasPage() {
  const [schemas, setSchemas] = useState([])
  const [deleteDialog, setDeleteDialog] = useState({ open: false, schema: null })
  const navigate = useNavigate()

  useEffect(() => {
    fetchSchemas()
  }, [])

  const fetchSchemas = () => {
    console.log("Fetching schemas...")
    api.get("/schema/my")
      .then(res => {
        console.log("Data:", res.data)
        setSchemas(res.data)
      })
      .catch(err => console.error(err))
  }

  const shortenUuid = (uuid) => {
    if (!uuid) return ""
    return `${uuid.substring(0, 8)}...${uuid.substring(uuid.length - 4)}`
  }

  const handleDeleteClick = (schema) => {
    setDeleteDialog({ open: true, schema })
  }

  const handleDeleteConfirm = async () => {
    try {
      await api.delete(`/schema/${deleteDialog.schema.sourceId}`)
      setDeleteDialog({ open: false, schema: null })
      fetchSchemas() // обновляем список после удаления
    } catch (error) {
      console.error("Failed to delete schema:", error)
    }
  }

  const handleDeleteCancel = () => {
    setDeleteDialog({ open: false, schema: null })
  }

  return (
    <Container maxWidth="md" sx={{ mt: 4 }}>
      <Typography 
        variant="h4" 
        gutterBottom
        sx={{ 
          color: '#1976d2',
          fontWeight: 'bold'
        }}
      >
        Мои схемы
      </Typography>
      
      <Box 
        sx={{ 
          mb: 2, 
          p: 2, 
          bgcolor: '#f0f4f8', 
          borderRadius: 2,
          border: '1px solid #e0e0e0'
        }}
      >
        <Typography variant="subtitle1" sx={{ fontWeight: 500, color: '#1a1a1a' }}>
          Всего схем: <strong>{schemas.length}</strong>
        </Typography>
      </Box>
      
      <Paper elevation={3} sx={{ mt: 3 }}>
        <List>
          {schemas.map((schema, index) => (
            <Box key={schema.sourceId}>
              <ListItem
                secondaryAction={
                  <Box display="flex" gap={1}>
                    <Button
                      variant="outlined"
                      size="small"
                      onClick={() => navigate(`/schema-editor/${schema.sourceId}`, {
                          state: {
                              url: schema.url,
                              username: schema.username,
                              password: schema.password,
                              schemaName: schema.schemaName,
                              schemaContent: schema.schemaContent
                          }
                      })}
                      sx={{
                        color: '#1976d2',
                        borderColor: '#1976d2',
                        '&:hover': {
                          borderColor: '#1565c0',
                          backgroundColor: 'rgba(25, 118, 210, 0.04)'
                        }
                      }}
                    >
                      Открыть
                    </Button>
                    <IconButton
                      edge="end"
                      aria-label="delete"
                      onClick={() => handleDeleteClick(schema)}
                      sx={{ 
                        color: '#d32f2f',
                        '&:hover': {
                          backgroundColor: 'rgba(211, 47, 47, 0.04)'
                        }
                      }}
                    >
                      <DeleteIcon />
                    </IconButton>
                  </Box>
                }
              >
                <ListItemText
                  primary={
                    <Box display="flex" alignItems="center" gap={1}>
                      <Typography variant="body1" fontWeight="medium">
                        {schema.schemaName || "Без названия"}
                      </Typography>
                      <Chip 
                        label={shortenUuid(schema.sourceId)} 
                        size="small" 
                        variant="outlined"
                        sx={{ 
                          fontFamily: 'monospace', 
                          fontSize: '0.7rem',
                          borderColor: '#1976d2',
                          color: '#1976d2'
                        }}
                      />
                    </Box>
                  }
                  secondary={
                    <Box component="span">
                      <Typography variant="caption" color="text.secondary" component="span">
                        {schema.url}
                      </Typography>
                    </Box>
                  }
                />
              </ListItem>
              {index < schemas.length - 1 && <Divider />}
            </Box>
          ))}
        </List>
      </Paper>
      
      {schemas.length === 0 && (
        <Typography variant="body1" sx={{ mt: 4, textAlign: 'center' }}>
          Схемы не найдены
        </Typography>
      )}

      {/* Диалог подтверждения удаления */}
      <Dialog
        open={deleteDialog.open}
        onClose={handleDeleteCancel}
      >
        <DialogTitle sx={{ color: '#d32f2f', fontWeight: 'bold' }}>
          Удаление схемы
        </DialogTitle>
        <DialogContent>
          <DialogContentText>
            Вы уверены, что хотите удалить схему "{deleteDialog.schema?.schemaName}"?
            Это действие нельзя отменить.
          </DialogContentText>
        </DialogContent>
        <DialogActions>
          <Button onClick={handleDeleteCancel} sx={{ color: '#1976d2' }}>
            Отмена
          </Button>
          <Button 
            onClick={handleDeleteConfirm} 
            variant="contained"
            sx={{ 
              bgcolor: '#d32f2f',
              '&:hover': {
                bgcolor: '#b71c1c'
              }
            }}
          >
            Удалить
          </Button>
        </DialogActions>
      </Dialog>
    </Container>
  )
}