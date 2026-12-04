import { useEffect, useState } from 'react'
import api from '../../services/api'
import { useToast } from '../../context/ToastContext'

const vazio = {
  nome: '', login: '', senha: '', role: 'ALUNO',
  matricula: '', cursoId: '', registro: '', setor: '',
}

export default function Usuarios() {
  const [usuarios, setUsuarios] = useState([])
  const [cursos, setCursos] = useState([])
  const [form, setForm] = useState(vazio)
  const toast = useToast()

  async function carregar() {
    const [u, c] = await Promise.all([api.get('/usuarios'), api.get('/cursos')])
    setUsuarios(u.data)
    setCursos(c.data)
  }
  useEffect(() => { carregar() }, [])

  function set(campo, valor) {
    setForm({ ...form, [campo]: valor })
  }

  async function criar(e) {
    e.preventDefault()
    try {
      await api.post('/usuarios', {
        ...form,
        matricula: form.matricula || null,
        cursoId: form.cursoId || null,
        registro: form.registro || null,
        setor: form.setor || null,
      })
      setForm(vazio)
      toast.success('Usuário criado.')
      carregar()
    } catch (err) {
      toast.error(err.response?.data?.mensagem || 'Erro ao criar usuário.')
    }
  }

  return (
    <div>
      <div className="page-header">
        <h1>Usuários</h1>
        <p className="subtitle">Cadastre alunos, professores e membros da secretaria.</p>
      </div>
      <div className="card">
        <div className="card-title">Novo usuário</div>
        <form onSubmit={criar}>
          <div className="row">
            <div className="form-group" style={{ flex: 2 }}>
              <label>Nome</label>
              <input value={form.nome} onChange={(e) => set('nome', e.target.value)} required />
            </div>
            <div className="form-group">
              <label>Login</label>
              <input value={form.login} onChange={(e) => set('login', e.target.value)} required />
            </div>
            <div className="form-group">
              <label>Senha</label>
              <input type="password" value={form.senha} onChange={(e) => set('senha', e.target.value)} required />
            </div>
            <div className="form-group">
              <label>Perfil</label>
              <select value={form.role} onChange={(e) => set('role', e.target.value)}>
                <option value="ALUNO">Aluno</option>
                <option value="PROFESSOR">Professor</option>
                <option value="SECRETARIA">Secretaria</option>
              </select>
            </div>
          </div>
          <div className="row">
            {form.role === 'ALUNO' && (
              <>
                <div className="form-group">
                  <label>Matrícula</label>
                  <input value={form.matricula} onChange={(e) => set('matricula', e.target.value)} />
                </div>
                <div className="form-group">
                  <label>Curso</label>
                  <select value={form.cursoId} onChange={(e) => set('cursoId', e.target.value)}>
                    <option value="">—</option>
                    {cursos.map((c) => <option key={c.id} value={c.id}>{c.nome}</option>)}
                  </select>
                </div>
              </>
            )}
            {form.role === 'PROFESSOR' && (
              <div className="form-group">
                <label>Registro</label>
                <input value={form.registro} onChange={(e) => set('registro', e.target.value)} />
              </div>
            )}
            {form.role === 'SECRETARIA' && (
              <div className="form-group">
                <label>Setor</label>
                <input value={form.setor} onChange={(e) => set('setor', e.target.value)} />
              </div>
            )}
            <button type="submit">Criar usuário</button>
          </div>
        </form>
      </div>
      <div className="card">
        <div className="table-wrap">
          <table>
            <thead><tr><th>Nome</th><th>Login</th><th>Perfil</th><th>Extra</th></tr></thead>
            <tbody>
              {usuarios.map((u) => (
                <tr key={u.id}>
                  <td>{u.nome}</td>
                  <td>{u.login}</td>
                  <td><span className={`badge ${u.role === 'ALUNO' ? 'OPTATIVA' : u.role === 'PROFESSOR' ? 'OBRIGATORIA' : 'PLANEJADA'}`}>{u.role}</span></td>
                  <td className="muted">{u.matricula || u.registro || u.setor || '-'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  )
}
