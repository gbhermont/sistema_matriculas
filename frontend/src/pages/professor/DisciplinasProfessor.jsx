import { useEffect, useState } from 'react'
import api from '../../services/api'
import { useAuth } from '../../context/AuthContext'

export default function DisciplinasProfessor() {
  const { user } = useAuth()
  const [disciplinas, setDisciplinas] = useState([])
  const [alunosPorDisc, setAlunosPorDisc] = useState({})
  const [carregando, setCarregando] = useState(true)

  useEffect(() => {
    async function carregar() {
      const { data } = await api.get(`/disciplinas/professor/${user.id}`)
      setDisciplinas(data)
      setCarregando(false)
    }
    carregar()
  }, [user.id])

  async function verAlunos(disciplinaId) {
    if (alunosPorDisc[disciplinaId]) {
      const copia = { ...alunosPorDisc }
      delete copia[disciplinaId]
      setAlunosPorDisc(copia)
      return
    }
    const { data } = await api.get(`/disciplinas/${disciplinaId}/alunos`)
    setAlunosPorDisc({ ...alunosPorDisc, [disciplinaId]: data })
  }

  if (carregando) return <p>Carregando...</p>

  return (
    <div>
      <h1>Minhas disciplinas</h1>
      <p className="muted" style={{ marginBottom: 16 }}>Clique em uma disciplina para ver os alunos matriculados.</p>
      {disciplinas.length === 0 && <div className="card"><p className="muted">Nenhuma disciplina atribuída.</p></div>}
      {disciplinas.map((d) => (
        <div className="card" key={d.id}>
          <div className="flex-between">
            <div>
              <h2>{d.nome} <span className="muted">({d.codigo})</span></h2>
              <p className="muted">
                <span className={`badge ${d.status}`}>{d.status}</span>{' '}
                {d.totalMatriculados}/{d.capacidadeMaxima} alunos
              </p>
            </div>
            <button className="secondary" onClick={() => verAlunos(d.id)}>
              {alunosPorDisc[d.id] ? 'Ocultar alunos' : 'Ver alunos'}
            </button>
          </div>
          {alunosPorDisc[d.id] && (
            <table style={{ marginTop: 12 }}>
              <thead>
                <tr><th>Matrícula</th><th>Nome</th><th>Tipo</th></tr>
              </thead>
              <tbody>
                {alunosPorDisc[d.id].length === 0 ? (
                  <tr><td colSpan="3" className="muted">Nenhum aluno matriculado.</td></tr>
                ) : (
                  alunosPorDisc[d.id].map((a) => (
                    <tr key={a.alunoId}>
                      <td>{a.matricula || '-'}</td>
                      <td>{a.nome}</td>
                      <td><span className={`badge ${a.tipo}`}>{a.tipo}</span></td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          )}
        </div>
      ))}
    </div>
  )
}
