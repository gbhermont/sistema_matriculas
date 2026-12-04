import { NavLink, Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

const LINKS = {
  ALUNO: [
    { to: '/matriculas', label: 'Minhas Matrículas' },
    { to: '/disciplinas', label: 'Disciplinas' },
  ],
  PROFESSOR: [
    { to: '/professor/disciplinas', label: 'Minhas Disciplinas' },
  ],
  SECRETARIA: [
    { to: '/secretaria/cursos', label: 'Cursos' },
    { to: '/secretaria/disciplinas', label: 'Disciplinas' },
    { to: '/secretaria/periodos', label: 'Períodos' },
    { to: '/secretaria/usuarios', label: 'Usuários' },
  ],
}

export default function Navbar() {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  if (!user) return null

  function handleLogout() {
    logout()
    navigate('/login')
  }

  const iniciais = user.nome
    .split(' ')
    .map((p) => p[0])
    .slice(0, 2)
    .join('')
    .toUpperCase()

  return (
    <nav className="navbar">
      <div className="navbar-left">
        <Link to="/" className="navbar-brand">🎓 Matrículas</Link>
        {(LINKS[user.role] || []).map((l) => (
          <NavLink
            key={l.to}
            to={l.to}
            className={({ isActive }) => `navbar-link ${isActive ? 'active' : ''}`}
          >
            {l.label}
          </NavLink>
        ))}
      </div>
      <div className="navbar-right">
        <div className="user-chip">
          <div className="avatar">{iniciais}</div>
          <span className="hide-sm">{user.nome} · {user.role}</span>
        </div>
        <button className="ghost sm" onClick={handleLogout}>Sair</button>
      </div>
    </nav>
  )
}
