import { useEffect, useState } from 'react'
import api from '../../services/api'
import { useToast } from '../../context/ToastContext'
import Spinner from '../../components/Spinner'
import ConfirmDialog from '../../components/ConfirmDialog'

export default function MinhasMatriculas() {
  const [matriculas, setMatriculas] = useState([])
  const [carregando, setCarregando] = useState(true)
  const [alvo, setAlvo] = useState(null)
  const toast = useToast()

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

  async function confirmarCancelamento() {
    const id = alvo
    setAlvo(null)
    try {
      await api.delete(`/matriculas/${id}`)
      toast.success('Matrícula cancelada.')
      carregar()
    } catch (err) {
      toast.error(err.response?.data?.mensagem || 'Erro ao cancelar.')
    }
  }

  if (carregando) return <Spinner />

  const ativas = matriculas.filter((m) => m.status === 'ATIVA')

  return (
    <div>
      <div className="page-header">
        <h1>Minhas matrículas</h1>
        <p className="subtitle">{ativas.length} matrícula(s) ativa(s) no período.</p>
      </div>
      <div className="card">
        {matriculas.length === 0 ? (
          <div className="empty">
            <span className="empty-icon">🗂️</span>
            Você ainda não possui matrículas neste período.
          </div>
        ) : (
          <div className="table-wrap">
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
                        <button className="danger sm" onClick={() => setAlvo(m.id)}>Cancelar</button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      <ConfirmDialog
        open={alvo !== null}
        titulo="Cancelar matrícula"
        mensagem="Tem certeza que deseja cancelar esta matrícula? A ação só é permitida com o período aberto."
        confirmLabel="Cancelar matrícula"
        onConfirm={confirmarCancelamento}
        onCancel={() => setAlvo(null)}
      />
    </div>
  )
}
