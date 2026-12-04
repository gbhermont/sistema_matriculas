import { useEffect, useState } from 'react'
import api from '../../services/api'

export default function MinhasMatriculas() {
  const [matriculas, setMatriculas] = useState([])
  const [msg, setMsg] = useState(null)
  const [carregando, setCarregando] = useState(true)

  async function carregar() {
    setCarregando(true)
    try {
      const { data } = await api.get('/matriculas/minhas')
      setMatriculas(data)
    } finally {
      setCarregando(false)
    }
  }

  useEffect(() => { carregar() }, [])

  async function cancelar(id) {
    setMsg(null)
    if (!confirm('Deseja cancelar esta matrícula?')) return
    try {
      await api.delete(`/matriculas/${id}`)
      setMsg({ tipo: 'success', texto: 'Matrícula cancelada.' })
      carregar()
    } catch (err) {
      setMsg({ tipo: 'error', texto: err.response?.data?.mensagem || 'Erro ao cancelar.' })
    }
  }

  if (carregando) return <p>Carregando...</p>

  const ativas = matriculas.filter((m) => m.status === 'ATIVA')

  return (
    <div>
      <h1>Minhas matrículas</h1>
      <p className="muted" style={{ marginBottom: 16 }}>{ativas.length} matrícula(s) ativa(s) no período.</p>
      {msg && <div className={`alert ${msg.tipo}`}>{msg.texto}</div>}
      <div className="card">
        {matriculas.length === 0 ? (
          <p className="muted">Você ainda não possui matrículas.</p>
        ) : (
          <table>
            <thead>
              <tr><th>Disciplina</th><th>Tipo</th><th>Status</th><th>Data</th><th></th></tr>
            </thead>
            <tbody>
              {matriculas.map((m) => (
                <tr key={m.id}>
                  <td>{m.disciplinaNome}</td>
                  <td><span className={`badge ${m.tipo}`}>{m.tipo}</span></td>
                  <td><span className={`badge ${m.status}`}>{m.status}</span></td>
                  <td>{new Date(m.dataMatricula).toLocaleDateString('pt-BR')}</td>
                  <td>
                    {m.status === 'ATIVA' && (
                      <button className="danger" onClick={() => cancelar(m.id)}>Cancelar</button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  )
}
