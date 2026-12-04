import { useEffect, useState } from 'react'
import api from '../../services/api'
import { useToast } from '../../context/ToastContext'
import ConfirmDialog from '../../components/ConfirmDialog'

export default function Periodos() {
  const [periodos, setPeriodos] = useState([])
  const [form, setForm] = useState({ semestre: '', dataInicio: '', dataFim: '' })
  const [alvoFechar, setAlvoFechar] = useState(null)
  const toast = useToast()

  async function carregar() {
    const { data } = await api.get('/periodos')
    setPeriodos(data)
  }
  useEffect(() => { carregar() }, [])

  async function criar(e) {
    e.preventDefault()
    try {
      await api.post('/periodos', form)
      setForm({ semestre: '', dataInicio: '', dataFim: '' })
      toast.success('Período criado.')
      carregar()
    } catch (err) {
      toast.error(err.response?.data?.mensagem || 'Erro ao criar período.')
    }
  }

  async function abrir(id) {
    try {
      await api.patch(`/periodos/${id}/abrir`)
      toast.success('Período aberto para matrículas.')
      carregar()
    } catch (err) {
      toast.error(err.response?.data?.mensagem || 'Erro ao abrir período.')
    }
  }

  async function fechar() {
    const id = alvoFechar
    setAlvoFechar(null)
    try {
      const { data } = await api.patch(`/periodos/${id}/fechar`)
      const ativas = data.filter((d) => d.status === 'ATIVA').length
      const canceladas = data.filter((d) => d.status === 'CANCELADA').length
      toast.success(`Período fechado. ${ativas} disciplina(s) ativada(s), ${canceladas} cancelada(s).`)
      carregar()
    } catch (err) {
      toast.error(err.response?.data?.mensagem || 'Erro ao fechar período.')
    }
  }

  return (
    <div>
      <div className="page-header">
        <h1>Períodos de matrícula</h1>
        <p className="subtitle">Ao fechar, disciplinas com menos de 3 alunos são canceladas automaticamente.</p>
      </div>

      <div className="card">
        <div className="card-title">Novo período</div>
        <form onSubmit={criar} className="row">
          <div className="form-group">
            <label>Semestre</label>
            <input value={form.semestre} onChange={(e) => setForm({ ...form, semestre: e.target.value })} required placeholder="2026/1" />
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
        <div className="table-wrap">
          <table>
            <thead><tr><th>Semestre</th><th>Início</th><th>Fim</th><th>Situação</th><th></th></tr></thead>
            <tbody>
              {periodos.length === 0 ? (
                <tr><td colSpan="5"><div className="empty"><span className="empty-icon">📅</span>Nenhum período cadastrado.</div></td></tr>
              ) : periodos.map((p) => (
                <tr key={p.id}>
                  <td>{p.semestre}</td>
                  <td>{p.dataInicio}</td>
                  <td>{p.dataFim}</td>
                  <td>{p.aberto ? <span className="badge ABERTO">ABERTO</span> : <span className="badge FECHADO">FECHADO</span>}</td>
                  <td>
                    {p.aberto
                      ? <button className="danger sm" onClick={() => setAlvoFechar(p.id)}>Fechar e processar</button>
                      : <button className="sm" onClick={() => abrir(p.id)}>Abrir</button>}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      <ConfirmDialog
        open={alvoFechar !== null}
        titulo="Fechar período"
        mensagem="Ao fechar, as disciplinas serão processadas: as com 3 ou mais alunos ficam ativas e as demais são canceladas. Deseja continuar?"
        confirmLabel="Fechar e processar"
        onConfirm={fechar}
        onCancel={() => setAlvoFechar(null)}
      />
    </div>
  )
}
