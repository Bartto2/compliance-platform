import { BrowserRouter, Route, Routes } from 'react-router-dom'
import { Sidebar } from './components/Sidebar'
import { InkFilter } from './components/Stamp'
import { CalendarPage } from './pages/CalendarPage'
import { CompanyPage } from './pages/CompanyPage'
import { Dashboard } from './pages/Dashboard'
import { DocumentsPage } from './pages/DocumentsPage'
import { ObligationsPage } from './pages/ObligationsPage'
import { AppProvider, useApp } from './state/AppContext'

export default function App() {
  return (
    <AppProvider>
      <BrowserRouter>
        <InkFilter />
        <Shell />
      </BrowserRouter>
    </AppProvider>
  )
}

function Shell() {
  const { loading, error, companies } = useApp()
  if (loading) return <p className="boot">Cargando tus obligaciones…</p>
  if (error && companies.length === 0) return <p className="boot">No hemos podido cargar tus datos: {error}</p>
  return (
    <div className="shell">
      <Sidebar />
      <main className="main">
        {error && <p className="banner">No se han podido actualizar las obligaciones: {error}</p>}
        <Routes>
          <Route path="/" element={<Dashboard />} />
          <Route path="/calendario" element={<CalendarPage />} />
          <Route path="/obligaciones" element={<ObligationsPage />} />
          <Route path="/documentos" element={<DocumentsPage />} />
          <Route path="/empresa" element={<CompanyPage />} />
        </Routes>
      </main>
    </div>
  )
}
