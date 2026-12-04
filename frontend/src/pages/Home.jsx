import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import api from '../services/api'

const ATALHOS = {
  ALUNO: [
    { to: '/disciplinas', icon: '📖', label: 'Ver disciplinas e matricular-se' },
    { to: '/matriculas', icon: '🗂️', label: 'Minhas matrículas' },
  ],
  PROFESSOR: [
    { to: '/professor/disciplinas', icon: '👩‍🏫', label: 'Minhas disciplinas e alunos' },
  ],
  SECRETARIA: [
    { to: '/secretaria/cursos', icon: '🏛️', label: 'Gerenciar cursos' },
    { to: '/secretaria/disciplinas', icon: '📚', label: 'Gerenciar disciplinas' },
    { to: '/secretaria/periodos', icon: '📅', label: 'Períodos de matrícula' },
    { to: '/secretaria/usuarios', icon: '👥', label: 'Gerenciar usuários' },
  ],
}

export default function Home() {
  const { user } = useAuth()
  const [stats, setStats] = useState(null)

  useEffect(() => {
    async function carregar() {
      try {
        if (user.role === 'ALUNO') {
          const [m, d] = await Promise.all([
            api.get('/matriculas/minhas'),
            api.get('/disciplinas'),
          ])
          const ativas = m.data.filter((x) => x.status === 'ATIVA')
          setStats([
            { icon: '✅', value: ativas.filter((x) => x.tipo === 'OBRIGATORIA').length + '/4', label: 'Obrigatórias' },
            { icon: '🎯', value: ativas.filter((x) => x.tipo === 'OPTATIVA').length + '/2', label: 'Optativas' },
            { icon: '📖', value: d.data.length, label: 'Disciplinas ofertadas' },
          ])
        } else if (user.role === 'PROFESSOR') {
          const d = await api.get(`/disciplinas/professor/${user.id}`)
          const totalAlunos = d.data.reduce((s, x) => s + (x.totalMatriculados || 0), 0)
          setStats([
            { icon: '📚', value: d.data.length, label: 'Minhas disciplinas' },
            { icon: '👥', value: totalAlunos, label: 'Alunos matriculados' },
          ])
        } else {
          const [c, d, p, u] = await Promise.all([
            api.get('/cursos'),
            api.get('/disciplinas'),
            api.get('/periodos'),
            api.get('/usuarios'),
          ])
          setStats([
            { icon: '🏛️', value: c.data.length, label: 'Cursos' },
            { icon: '📚', value: d.data.length, label: 'Disciplinas' },
            { icon: '📅', value: p.data.filter((x) => x.aberto).length, label: 'Períodos abertos' },
            { icon: '👥', value: u.data.length, label: 'Usuários' },
          ])
        }
      } catch {
        setStats([])
      }
    }
    carregar()
  }, [user])

  return (
    <div>
      <div className="page-header">
        <h1>Olá, {user.nome.split(' ')[0]} 👋</h1>
        <p className="subtitle">Você está conectado como <strong>{user.role.toLowerCase()}</strong>.</p>
      </div>

      {stats && stats.length > 0 && (
        <div className="stats-grid">
          {stats.map((s, i) => (
            <div className="stat-card" key={i}>
              <span className="stat-icon">{s.icon}</span>
              <div className="stat-value">{s.value}</div>
              <div className="stat-label">{s.label}</div>
            </div>
          ))}
        </div>
      )}

      <div className="card-title" style={{ marginBottom: 14 }}>Atalhos</div>
      <div className="shortcut-grid">
        {(ATALHOS[user.role] || []).map((a) => (
          <Link to={a.to} className="shortcut" key={a.to}>
            <span className="shortcut-icon">{a.icon}</span>
            {a.label}
          </Link>
        ))}
      </div>
    </div>
  )
}
