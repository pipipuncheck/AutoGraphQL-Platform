import Sidebar from "./Sidebar"
import { Box } from "@mui/material"
import { Outlet } from "react-router-dom"

export default function Layout() {

  return (

    <Box
      sx={{
        display: "flex",
        height: "100vh",
        width: "100vw"
      }}
    >

      <Sidebar />

      <Box
        sx={{
          flexGrow: 1,
          p: 4,
          overflow: "auto"
        }}
      >

        <Outlet />

      </Box>

    </Box>

  )

}