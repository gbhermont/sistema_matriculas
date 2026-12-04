import { Routes, Route, Navigate } from 'react-router-dom'
import Navbar from './components/Navbar'
import ProtectedRoute from './components/ProtectedRoute'
import { useAuth } from './context/AuthContext'

import Login from './pages/Login'
import Home from './pages/Home'
import DisciplinasAluno from './pages/aluno/DisciplinasAluno'
import MinhasMatriculas from './pages/aluno/MinhasMatriculas'
import DisciplinasProfessor from './pages/professor/DisciplinasProfessor'
import Cursos from './pages/secretaria/Cursos'
import DisciplinasSecretaria from './pages/secretaria/DisciplinasSecretaria'
import Periodos from './pages/secretaria/Periodos'
import Usuarios from './pages/secretaria/Usuarios'

export default function App() {
  const { user } = useAuth()
  return (
    <>
      <Navbar />
      <main className="container">
        <Routes>
          <Route path="/login" element={user ? <Navigate to="/" /> : <Login />} />
          <Route path="/" element={<ProtectedRoute><Home /></ProtectedRoute>} />

          <Route path="/disciplinas" element={
            <ProtectedRoute roles={['ALUNO']}><DisciplinasAluno /></ProtectedRoute>} />
          <Route path="/matriculas" element={
            <ProtectedRoute roles={['ALUNO']}><MinhasMatriculas /></ProtectedRoute>} />

          <Route path="/professor/disciplinas" element={
            <ProtectedRoute roles={['PROFESSOR']}><DisciplinasProfessor /></ProtectedRoute>} />

          <Route path="/secretaria/cursos" element={
            <ProtectedRoute roles={['SECRETARIA']}><Cursos /></ProtectedRoute>} />
          <Route path="/secretaria/disciplinas" element={
            <ProtectedRoute roles={['SECRETARIA']}><DisciplinasSecretaria /></ProtectedRoute>} />
          <Route path="/secretaria/periodos" element={
            <ProtectedRoute roles={['SECRETARIA']}><Periodos /></ProtectedRoute>} />
          <Route path="/secretaria/usuarios" element={
            <ProtectedRoute roles={['SECRETARIA']}><Usuarios /></ProtectedRoute>} />

          <Route path="*" element={<Navigate to="/" />} />
        </Routes>
      </main>
    </>
  )
}
