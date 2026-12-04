import { useEffect, useState } from 'react'
import api from '../../services/api'

const vazio = {
  nome: '', login: '', senha: '', role: 'ALUNO',
  matricula: '', cursoId: '', registro: '', setor: '',
}

export default function Usuarios() {
  const [usuarios, setUsuarios] = useState([])
  const [cursos, setCursos] = useState([])
  const [form, setForm] = useState(vazio)
  const [msg, setMsg] = useState(null)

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
    setMsg(null)
    try {
      await api.post('/usuarios', {
        ...form,
        matricula: form.matricula || null,
        cursoId: form.cursoId || null,
        registro: form.registro || null,
        setor: form.setor || null,
      })
      setForm(vazio)
      setMsg({ tipo: 'success', texto: 'Usuário criado.' })
      carregar()
    } catch (err) {
      setMsg({ tipo: 'error', texto: err.response?.data?.mensagem || 'Erro ao criar usuário.' })
    }
  }

  return (
    <div>
      <h1>Usuários</h1>
      {msg && <div className={`alert ${msg.tipo}`}>{msg.texto}</div>}
      <div className="card">
        <h2>Novo usuário</h2>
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
        <table>
          <thead><tr><th>Nome</th><th>Login</th><th>Perfil</th><th>Extra</th></tr></thead>
          <tbody>
            {usuarios.map((u) => (
              <tr key={u.id}>
                <td>{u.nome}</td>
                <td>{u.login}</td>
                <td>{u.role}</td>
                <td className="muted">{u.matricula || u.registro || u.setor || '-'}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  )
}
