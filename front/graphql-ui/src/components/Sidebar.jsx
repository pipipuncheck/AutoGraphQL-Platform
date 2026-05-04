import { Drawer, List, ListItemButton, ListItemText, Divider, Box } from "@mui/material"
import { useNavigate } from "react-router-dom"
import { useContext } from "react"
import { AuthContext } from "../context/AuthContext"
import LogoutIcon from '@mui/icons-material/Logout'
import DashboardIcon from '@mui/icons-material/Dashboard'
import SchemaIcon from '@mui/icons-material/Schema'

export default function Sidebar(){

  const navigate = useNavigate()
  const { logout } = useContext(AuthContext)

  const handleLogout = () => {
    logout()
    navigate("/login")
  }

  return(
    <Drawer
      variant="permanent"
      sx={{
        width: 220,
        flexShrink: 0,
        "& .MuiDrawer-paper": {
          width: 220,
          boxSizing: "border-box",
          display: "flex",
          flexDirection: "column",
          justifyContent: "space-between",
          bgcolor: '#1976d2', // синий фон
          color: 'white'
        }
      }}
    >
      {/* Верхняя часть с навигацией */}
      <List>
        <ListItemButton 
          onClick={() => navigate("/dashboard")}
          sx={{
            color: 'white',
            '&:hover': {
              backgroundColor: 'rgba(255, 255, 255, 0.1)'
            }
          }}
        >
          <DashboardIcon sx={{ mr: 2 }} />
          <ListItemText primary="Дашборд" />
        </ListItemButton>

        <ListItemButton 
          onClick={() => navigate("/schemas")}
          sx={{
            color: 'white',
            '&:hover': {
              backgroundColor: 'rgba(255, 255, 255, 0.1)'
            }
          }}
        >
          <SchemaIcon sx={{ mr: 2 }} />
          <ListItemText primary="Схемы" />
        </ListItemButton>
      </List>

      {/* Нижняя часть с Logout */}
      <Box>
        <Divider sx={{ bgcolor: 'rgba(255, 255, 255, 0.2)' }} />
        <List>
          <ListItemButton 
            onClick={handleLogout}
            sx={{
              color: 'white',
              '&:hover': {
                backgroundColor: 'rgba(255, 255, 255, 0.1)'
              }
            }}
          >
            <LogoutIcon sx={{ mr: 2 }} />
            <ListItemText primary="Выйти"/>
          </ListItemButton>
        </List>
      </Box>
    </Drawer>
  )
}