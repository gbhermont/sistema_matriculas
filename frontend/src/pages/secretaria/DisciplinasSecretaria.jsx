import { useEffect, useState } from 'react'
import api from '../../services/api'
import { useToast } from '../../context/ToastContext'
import ConfirmDialog from '../../components/ConfirmDialog'

export default function DisciplinasSecretaria() {
  const [disciplinas, setDisciplinas] = useState([])
  const [cursos, setCursos] = useState([])
  const [professores, setProfessores] = useState([])
  const [form, setForm] = useState({ nome: '', codigo: '', creditos: 4, cursoId: '', professorId: '' })
  const [alvo, setAlvo] = useState(null)
  const toast = useToast()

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
    try {
      await api.post('/disciplinas', {
        nome: form.nome,
        codigo: form.codigo,
        creditos: Number(form.creditos),
        cursoId: form.cursoId || null,
        professorId: form.professorId || null,
      })
      setForm({ nome: '', codigo: '', creditos: 4, cursoId: '', professorId: '' })
      toast.success('Disciplina criada.')
      carregar()
    } catch (err) {
      toast.error(err.response?.data?.mensagem || 'Erro ao criar disciplina.')
    }
  }

  async function remover() {
    const id = alvo
    setAlvo(null)
    try {
      await api.delete(`/disciplinas/${id}`)
      toast.success('Disciplina removida.')
      carregar()
    } catch (err) {
      toast.error(err.response?.data?.mensagem || 'Erro ao remover.')
    }
  }

  const nomeCurso = (id) => cursos.find((c) => c.id === id)?.nome || '-'
  const nomeProf = (id) => professores.find((p) => p.id === id)?.nome || '-'

  return (
    <div>
      <div className="page-header">
        <h1>Disciplinas</h1>
        <p className="subtitle">Cadastre disciplinas e associe a um curso e professor.</p>
      </div>

      <div className="card">
        <div className="card-title">Nova disciplina</div>
        <form onSubmit={criar} className="row">
          <div className="form-group" style={{ flex: 2 }}>
            <label>Nome</label>
            <input value={form.nome} onChange={(e) => setForm({ ...form, nome: e.target.value })} required />
          </div>
          <div className="form-group">
            <label>Código</label>
            <input value={form.codigo} onChange={(e) => setForm({ ...form, codigo: e.target.value })} required />
          </div>
          <div className="form-group" style={{ maxWidth: 110 }}>
            <label>Créditos</label>
            <input type="number" min="0" value={form.creditos} onChange={(e) => setForm({ ...form, creditos: e.target.value })} required />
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
        <div className="table-wrap">
          <table>
            <thead>
              <tr><th>Código</th><th>Nome</th><th>Créditos</th><th>Curso</th><th>Professor</th><th>Status</th><th>Inscritos</th><th></th></tr>
            </thead>
            <tbody>
              {disciplinas.length === 0 ? (
                <tr><td colSpan="8"><div className="empty"><span className="empty-icon">📚</span>Nenhuma disciplina cadastrada.</div></td></tr>
              ) : disciplinas.map((d) => (
                <tr key={d.id}>
                  <td>{d.codigo}</td>
                  <td>{d.nome}</td>
                  <td>{d.creditos}</td>
                  <td>{nomeCurso(d.cursoId)}</td>
                  <td>{nomeProf(d.professorId)}</td>
                  <td><span className={`badge ${d.status}`}>{d.status}</span></td>
                  <td>{d.totalMatriculados}/{d.capacidadeMaxima}</td>
                  <td><button className="danger sm" onClick={() => setAlvo(d.id)}>Remover</button></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      <ConfirmDialog
        open={alvo !== null}
        titulo="Remover disciplina"
        mensagem="Tem certeza que deseja remover esta disciplina?"
        confirmLabel="Remover"
        onConfirm={remover}
        onCancel={() => setAlvo(null)}
      />
    </div>
  )
}
