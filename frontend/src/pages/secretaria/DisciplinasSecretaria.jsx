import { useEffect, useState } from 'react'
import api from '../../services/api'

export default function DisciplinasSecretaria() {
  const [disciplinas, setDisciplinas] = useState([])
  const [cursos, setCursos] = useState([])
  const [professores, setProfessores] = useState([])
  const [form, setForm] = useState({ nome: '', codigo: '', cursoId: '', professorId: '' })
  const [msg, setMsg] = useState(null)

  async function carregar() {
    const [d, c, p] = await Promise.all([
      api.get('/disciplinas'),
      api.get('/cursos'),
      api.get('/usuarios?role=PROFESSOR'),
    ])
    setDisciplinas(d.data)
    setCursos(c.data)
    setProfessores(p.data)
  }
  useEffect(() => { carregar() }, [])

  async function criar(e) {
    e.preventDefault()
    setMsg(null)
    try {
      await api.post('/disciplinas', {
        nome: form.nome,
        codigo: form.codigo,
        cursoId: form.cursoId || null,
        professorId: form.professorId || null,
      })
      setForm({ nome: '', codigo: '', cursoId: '', professorId: '' })
      setMsg({ tipo: 'success', texto: 'Disciplina criada.' })
      carregar()
    } catch (err) {
      setMsg({ tipo: 'error', texto: err.response?.data?.mensagem || 'Erro ao criar disciplina.' })
    }
  }

  async function remover(id) {
    if (!confirm('Remover esta disciplina?')) return
    await api.delete(`/disciplinas/${id}`)
    carregar()
  }

  const nomeCurso = (id) => cursos.find((c) => c.id === id)?.nome || '-'
  const nomeProf = (id) => professores.find((p) => p.id === id)?.nome || '-'

  return (
    <div>
      <h1>Disciplinas</h1>
      {msg && <div className={`alert ${msg.tipo}`}>{msg.texto}</div>}
      <div className="card">
        <h2>Nova disciplina</h2>
        <form onSubmit={criar} className="row">
          <div className="form-group" style={{ flex: 2 }}>
            <label>Nome</label>
            <input value={form.nome} onChange={(e) => setForm({ ...form, nome: e.target.value })} required />
          </div>
          <div className="form-group">
            <label>Código</label>
            <input value={form.codigo} onChange={(e) => setForm({ ...form, codigo: e.target.value })} required />
          </div>
          <div className="form-group">
            <label>Curso</label>
            <select value={form.cursoId} onChange={(e) => setForm({ ...form, cursoId: e.target.value })}>
              <option value="">—</option>
              {cursos.map((c) => <option key={c.id} value={c.id}>{c.nome}</option>)}
            </select>
          </div>
          <div className="form-group">
            <label>Professor</label>
            <select value={form.professorId} onChange={(e) => setForm({ ...form, professorId: e.target.value })}>
              <option value="">—</option>
              {professores.map((p) => <option key={p.id} value={p.id}>{p.nome}</option>)}
            </select>
          </div>
          <button type="submit">Adicionar</button>
        </form>
      </div>
      <div className="card">
        <table>
          <thead>
            <tr><th>Código</th><th>Nome</th><th>Curso</th><th>Professor</th><th>Status</th><th>Inscritos</th><th></th></tr>
          </thead>
          <tbody>
            {disciplinas.map((d) => (
              <tr key={d.id}>
                <td>{d.codigo}</td>
                <td>{d.nome}</td>
                <td>{nomeCurso(d.cursoId)}</td>
                <td>{nomeProf(d.professorId)}</td>
                <td><span className={`badge ${d.status}`}>{d.status}</span></td>
                <td>{d.totalMatriculados}/{d.capacidadeMaxima}</td>
                <td><button className="danger" onClick={() => remover(d.id)}>Remover</button></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}
