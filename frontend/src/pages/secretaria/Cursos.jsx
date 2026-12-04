import { useEffect, useState } from 'react'
import api from '../../services/api'

export default function Cursos() {
  const [cursos, setCursos] = useState([])
  const [nome, setNome] = useState('')
  const [creditos, setCreditos] = useState(0)
  const [msg, setMsg] = useState(null)

  async function carregar() {
    const { data } = await api.get('/cursos')
    setCursos(data)
  }
  useEffect(() => { carregar() }, [])

  async function criar(e) {
    e.preventDefault()
    setMsg(null)
    try {
      await api.post('/cursos', { nome, creditos: Number(creditos) })
      setNome(''); setCreditos(0)
      setMsg({ tipo: 'success', texto: 'Curso criado.' })
      carregar()
    } catch (err) {
      setMsg({ tipo: 'error', texto: err.response?.data?.mensagem || 'Erro ao criar curso.' })
    }
  }

  async function remover(id) {
    if (!confirm('Remover este curso?')) return
    await api.delete(`/cursos/${id}`)
    carregar()
  }

  return (
    <div>
      <h1>Cursos</h1>
      {msg && <div className={`alert ${msg.tipo}`}>{msg.texto}</div>}
      <div className="card">
        <h2>Novo curso</h2>
        <form onSubmit={criar} className="row">
          <div className="form-group" style={{ flex: 2 }}>
            <label>Nome</label>
            <input value={nome} onChange={(e) => setNome(e.target.value)} required />
          </div>
          <div className="form-group" style={{ flex: 1 }}>
            <label>Créditos</label>
            <input type="number" min="0" value={creditos} onChange={(e) => setCreditos(e.target.value)} required />
          </div>
          <button type="submit">Adicionar</button>
        </form>
      </div>
      <div className="card">
        <table>
          <thead><tr><th>Nome</th><th>Créditos</th><th>Disciplinas</th><th></th></tr></thead>
          <tbody>
            {cursos.map((c) => (
              <tr key={c.id}>
                <td>{c.nome}</td>
                <td>{c.creditos}</td>
                <td>{c.disciplinaIds?.length || 0}</td>
                <td><button className="danger" onClick={() => remover(c.id)}>Remover</button></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}
