import { useEffect, useState } from 'react'
import api from '../../services/api'
import { useToast } from '../../context/ToastContext'
import ConfirmDialog from '../../components/ConfirmDialog'

export default function Cursos() {
  const [cursos, setCursos] = useState([])
  const [nome, setNome] = useState('')
  const [creditos, setCreditos] = useState(0)
  const [alvo, setAlvo] = useState(null)
  const toast = useToast()

  async function carregar() {
    const { data } = await api.get('/cursos')
    setCursos(data)
  }
  useEffect(() => { carregar() }, [])

  async function criar(e) {
    e.preventDefault()
    try {
      await api.post('/cursos', { nome, creditos: Number(creditos) })
      setNome(''); setCreditos(0)
      toast.success('Curso criado com sucesso.')
      carregar()
    } catch (err) {
      toast.error(err.response?.data?.mensagem || 'Erro ao criar curso.')
    }
  }

  async function remover() {
    const id = alvo
    setAlvo(null)
    try {
      await api.delete(`/cursos/${id}`)
      toast.success('Curso removido.')
      carregar()
    } catch (err) {
      toast.error(err.response?.data?.mensagem || 'Erro ao remover.')
    }
  }

  return (
    <div>
      <div className="page-header">
        <h1>Cursos</h1>
        <p className="subtitle">Cada curso tem um nome, créditos e um conjunto de disciplinas.</p>
      </div>

      <div className="card">
        <div className="card-title">Novo curso</div>
        <form onSubmit={criar} className="row">
          <div className="form-group" style={{ flex: 2 }}>
            <label>Nome</label>
            <input value={nome} onChange={(e) => setNome(e.target.value)} required placeholder="Ex.: Engenharia de Software" />
          </div>
          <div className="form-group">
            <label>Créditos</label>
            <input type="number" min="0" value={creditos} onChange={(e) => setCreditos(e.target.value)} required />
          </div>
          <button type="submit">Adicionar</button>
        </form>
      </div>

      <div className="card">
        <div className="table-wrap">
          <table>
            <thead><tr><th>Nome</th><th>Créditos</th><th>Disciplinas</th><th></th></tr></thead>
            <tbody>
              {cursos.length === 0 ? (
                <tr><td colSpan="4"><div className="empty"><span className="empty-icon">🏛️</span>Nenhum curso cadastrado.</div></td></tr>
              ) : cursos.map((c) => (
                <tr key={c.id}>
                  <td>{c.nome}</td>
                  <td>{c.creditos}</td>
                  <td>{c.disciplinaIds?.length || 0}</td>
                  <td><button className="danger sm" onClick={() => setAlvo(c.id)}>Remover</button></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      <ConfirmDialog
        open={alvo !== null}
        titulo="Remover curso"
        mensagem="Tem certeza que deseja remover este curso?"
        confirmLabel="Remover"
        onConfirm={remover}
        onCancel={() => setAlvo(null)}
      />
    </div>
  )
}
