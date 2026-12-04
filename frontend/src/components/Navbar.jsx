import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export default function Navbar() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  if (!user) return null

  function handleLogout() {
    logout()
    navigate('/login')
  }

  return (
    <nav className="navbar">
      <div className="navbar-left">
        <Link to="/" className="navbar-brand">📚 Matrículas</Link>
        {user.role === 'ALUNO' && (
          <>
            <Link to="/matriculas">Minhas Matrículas</Link>
            <Link to="/disciplinas">Disciplinas</Link>
          </>
        )}
        {user.role === 'PROFESSOR' && (
          <Link to="/professor/disciplinas">Minhas Disciplinas</Link>
        )}
        {user.role === 'SECRETARIA' && (
          <>
            <Link to="/secretaria/cursos">Cursos</Link>
            <Link to="/secretaria/disciplinas">Disciplinas</Link>
            <Link to="/secretaria/periodos">Períodos</Link>
            <Link to="/secretaria/usuarios">Usuários</Link>
          </>
        )}
      </div>
      <div className="navbar-right">
        <span>{user.nome} ({user.role})</span>
        <button onClick={handleLogout}>Sair</button>
      </div>
    </nav>
  )
}
