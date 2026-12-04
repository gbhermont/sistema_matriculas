import { useEffect, useState } from 'react'
import api from '../../services/api'

export default function Periodos() {
  const [periodos, setPeriodos] = useState([])
  const [form, setForm] = useState({ semestre: '', dataInicio: '', dataFim: '' })
  const [msg, setMsg] = useState(null)

  async function carregar() {
    const { data } = await api.get('/periodos')
    setPeriodos(data)
  }
  useEffect(() => { carregar() }, [])

  async function criar(e) {
    e.preventDefault()
    setMsg(null)
    try {
      await api.post('/periodos', form)
      setForm({ semestre: '', dataInicio: '', dataFim: '' })
      carregar()
    } catch (err) {
      setMsg({ tipo: 'error', texto: err.response?.data?.mensagem || 'Erro ao criar período.' })
    }
  }

  async function abrir(id) {
    await api.patch(`/periodos/${id}/abrir`)
    carregar()
  }

  async function fechar(id) {
    if (!confirm('Fechar o período e processar as disciplinas (ativar/cancelar)?')) return
    const { data } = await api.patch(`/periodos/${id}/fechar`)
    const ativas = data.filter((d) => d.status === 'ATIVA').length
    const canceladas = data.filter((d) => d.status === 'CANCELADA').length
    setMsg({ tipo: 'success', texto: `Período fechado. ${ativas} disciplina(s) ativada(s), ${canceladas} cancelada(s).` })
    carregar()
  }

  return (
    <div>
      <h1>Períodos de matrícula</h1>
      {msg && <div className={`alert ${msg.tipo}`}>{msg.texto}</div>}
      <div className="card">
        <h2>Novo período</h2>
        <form onSubmit={criar} className="row">
          <div className="form-group">
            <label>Semestre (ex: 2026/1)</label>
            <input value={form.semestre} onChange={(e) => setForm({ ...form, semestre: e.target.value })} required />
          </div>
          <div className="form-group">
            <label>Início</label>
            <input type="date" value={form.dataInicio} onChange={(e) => setForm({ ...form, dataInicio: e.target.value })} required />
          </div>
          <div className="form-group">
            <label>Fim</label>
            <input type="date" value={form.dataFim} onChange={(e) => setForm({ ...form, dataFim: e.target.value })} required />
          </div>
          <button type="submit">Criar</button>
        </form>
      </div>
      <div className="card">
        <table>
          <thead><tr><th>Semestre</th><th>Início</th><th>Fim</th><th>Situação</th><th></th></tr></thead>
          <tbody>
            {periodos.map((p) => (
              <tr key={p.id}>
                <td>{p.semestre}</td>
                <td>{p.dataInicio}</td>
                <td>{p.dataFim}</td>
                <td>{p.aberto ? <span className="badge ATIVA">ABERTO</span> : <span className="badge CANCELADA">FECHADO</span>}</td>
                <td>
                  {p.aberto
                    ? <button className="danger" onClick={() => fechar(p.id)}>Fechar e processar</button>
                    : <button onClick={() => abrir(p.id)}>Abrir</button>}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}
