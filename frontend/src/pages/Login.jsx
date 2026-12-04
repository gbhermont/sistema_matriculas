import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export default function Login() {
  const [login, setLogin] = useState('')
  const [senha, setSenha] = useState('')
  const [erro, setErro] = useState('')
  const [carregando, setCarregando] = useState(false)
  const { login: doLogin } = useAuth()
  const navigate = useNavigate()

  async function handleSubmit(e) {
    e.preventDefault()
    setErro('')
    setCarregando(true)
    try {
      await doLogin(login, senha)
      navigate('/')
    } catch (err) {
      setErro(err.response?.data?.mensagem || 'Falha ao efetuar login.')
    } finally {
      setCarregando(false)
    }
  }

  return (
    <div className="login-wrapper">
      <div className="login-card">
        <div className="login-logo">🎓</div>
        <h1>Sistema de Matrículas</h1>
        <p className="subtitle" style={{ marginBottom: 22 }}>Entre com seu usuário e senha para continuar.</p>
        {erro && <div className="alert error">{erro}</div>}
        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label>Usuário</label>
            <input value={login} onChange={(e) => setLogin(e.target.value)} autoFocus required placeholder="ex.: aluno" />
          </div>
          <div className="form-group">
            <label>Senha</label>
            <input type="password" value={senha} onChange={(e) => setSenha(e.target.value)} required placeholder="••••••" />
          </div>
          <button type="submit" disabled={carregando} style={{ width: '100%', marginTop: 4 }}>
            {carregando ? 'Entrando...' : 'Entrar'}
          </button>
        </form>
        <div className="login-hint">
          <strong>Contas de teste</strong><br />
          secretaria / 123456<br />
          professor / 123456<br />
          aluno / 123456
        </div>
      </div>
    </div>
  )
}
