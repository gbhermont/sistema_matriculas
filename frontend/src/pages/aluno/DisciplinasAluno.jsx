import { useEffect, useState } from 'react'
import api from '../../services/api'

export default function DisciplinasAluno() {
  const [disciplinas, setDisciplinas] = useState([])
  const [tipos, setTipos] = useState({})
  const [msg, setMsg] = useState(null)
  const [carregando, setCarregando] = useState(true)

  async function carregar() {
    setCarregando(true)
    try {
      const { data } = await api.get('/disciplinas')
      setDisciplinas(data)
    } finally {
      setCarregando(false)
    }
  }

  useEffect(() => { carregar() }, [])

  async function matricular(disciplinaId) {
    setMsg(null)
    const tipo = tipos[disciplinaId] || 'OBRIGATORIA'
    try {
      await api.post('/matriculas', { disciplinaId, tipo })
      setMsg({ tipo: 'success', texto: 'Matrícula realizada com sucesso! O sistema de cobrança foi notificado.' })
      carregar()
    } catch (err) {
      setMsg({ tipo: 'error', texto: err.response?.data?.mensagem || 'Erro ao matricular.' })
    }
  }

  if (carregando) return <p>Carregando...</p>

  return (
    <div>
      <h1>Disciplinas disponíveis</h1>
      <p className="muted" style={{ marginBottom: 16 }}>
        Você pode se matricular em até 4 obrigatórias e 2 optativas. Limite de 60 alunos por disciplina.
      </p>
      {msg && <div className={`alert ${msg.tipo}`}>{msg.texto}</div>}
      <div className="card">
        <table>
          <thead>
            <tr>
              <th>Código</th><th>Nome</th><th>Status</th><th>Vagas</th><th>Tipo</th><th></th>
            </tr>
          </thead>
          <tbody>
            {disciplinas.map((d) => (
              <tr key={d.id}>
                <td>{d.codigo}</td>
                <td>{d.nome}</td>
                <td><span className={`badge ${d.status}`}>{d.status}</span></td>
                <td>{d.totalMatriculados}/{d.capacidadeMaxima}</td>
                <td>
                  <select
                    value={tipos[d.id] || 'OBRIGATORIA'}
                    onChange={(e) => setTipos({ ...tipos, [d.id]: e.target.value })}
                  >
                    <option value="OBRIGATORIA">Obrigatória</option>
                    <option value="OPTATIVA">Optativa</option>
                  </select>
                </td>
                <td>
                  <button onClick={() => matricular(d.id)} disabled={!d.temVaga}>
                    {d.temVaga ? 'Matricular' : 'Lotada'}
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}
