import { useEffect, useState } from 'react'
import api from '../../services/api'
import { useToast } from '../../context/ToastContext'
import Spinner from '../../components/Spinner'

export default function DisciplinasAluno() {
  const [disciplinas, setDisciplinas] = useState([])
  const [tipos, setTipos] = useState({})
  const [carregando, setCarregando] = useState(true)
  const [enviando, setEnviando] = useState(null)
  const toast = useToast()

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
    const tipo = tipos[disciplinaId] || 'OBRIGATORIA'
    setEnviando(disciplinaId)
    try {
      await api.post('/matriculas', { disciplinaId, tipo })
      toast.success('Matrícula realizada! O sistema de cobrança foi notificado.')
      carregar()
    } catch (err) {
      toast.error(err.response?.data?.mensagem || 'Erro ao matricular.')
    } finally {
      setEnviando(null)
    }
  }

  if (carregando) return <Spinner />

  return (
    <div>
      <div className="page-header">
        <h1>Disciplinas disponíveis</h1>
        <p className="subtitle">
          Matricule-se em até 4 obrigatórias e 2 optativas · limite de 60 alunos por disciplina.
        </p>
      </div>
      <div className="card">
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Código</th><th>Nome</th><th>Créditos</th><th>Status</th><th>Vagas</th><th>Tipo</th><th></th>
              </tr>
            </thead>
            <tbody>
              {disciplinas.map((d) => (
                <tr key={d.id}>
                  <td>{d.codigo}</td>
                  <td>{d.nome}</td>
                  <td>{d.creditos}</td>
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
                    <button
                      className="sm"
                      onClick={() => matricular(d.id)}
                      disabled={!d.temVaga || enviando === d.id}
                    >
                      {enviando === d.id ? '...' : d.temVaga ? 'Matricular' : 'Lotada'}
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  )
}
