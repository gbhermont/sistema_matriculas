import { useAuth } from '../context/AuthContext'
import { Link } from 'react-router-dom'

export default function Home() {
  const { user } = useAuth()

  const atalhos = {
    ALUNO: [
      { to: '/disciplinas', label: 'Ver disciplinas e matricular-se' },
      { to: '/matriculas', label: 'Minhas matrículas' },
    ],
    PROFESSOR: [
      { to: '/professor/disciplinas', label: 'Minhas disciplinas e alunos matriculados' },
    ],
    SECRETARIA: [
      { to: '/secretaria/cursos', label: 'Gerenciar cursos' },
      { to: '/secretaria/disciplinas', label: 'Gerenciar disciplinas' },
      { to: '/secretaria/periodos', label: 'Gerenciar períodos de matrícula' },
      { to: '/secretaria/usuarios', label: 'Gerenciar usuários' },
    ],
  }

  return (
    <div>
      <h1>Bem-vindo(a), {user.nome}</h1>
      <p className="muted" style={{ marginBottom: 20 }}>Perfil: {user.role}</p>
      <div className="card">
        <h2>Atalhos</h2>
        <ul style={{ listStyle: 'none', display: 'grid', gap: 10 }}>
          {(atalhos[user.role] || []).map((a) => (
            <li key={a.to}>
              <Link to={a.to}>➜ {a.label}</Link>
            </li>
          ))}
        </ul>
      </div>
    </div>
  )
}
