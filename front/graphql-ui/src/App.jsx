import { BrowserRouter, Routes, Route } from "react-router-dom"

import Landing from "./pages/Landing"
import Login from "./pages/Login"
import Register from "./pages/Register"
import Dashboard from "./pages/Dashboard"
import GraphQLPage from "./pages/GraphQLPage"
import SchemasPage from "./pages/SchemasPage"
import SchemaEditor from "./pages/SchemaEditor" // ← ДОБАВИТЬ ЭТУ СТРОКУ
import Layout from "./components/Layout"

function App() {
  return (
    <BrowserRouter>
      <Routes>
        {/* Новый маршрут для редактора схем */}
        <Route path="/schema-editor/:sourceId" element={<SchemaEditor />} />
        
        {/* Лендинг */}
        <Route path="/" element={<Landing />} />

        {/* Страницы без sidebar */}
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />

        {/* Страницы с sidebar */}
        <Route element={<Layout />}>
          <Route path="/dashboard" element={<Dashboard />} />
          <Route path="/schemas" element={<SchemasPage />} />
        </Route>

        {/* GraphQL IDE (fullscreen) */}
        <Route path="/graphql/:sourceId" element={<GraphQLPage />} />
      </Routes>
    </BrowserRouter>
  )
}

export default App