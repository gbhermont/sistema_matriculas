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
      <div className="card login-card">
        <h1>📚 Sistema de Matrículas</h1>
        <p className="muted" style={{ marginBottom: 16 }}>Entre com seu usuário e senha.</p>
        {erro && <div className="alert error">{erro}</div>}
        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label>Usuário</label>
            <input value={login} onChange={(e) => setLogin(e.target.value)} autoFocus required />
          </div>
          <div className="form-group">
            <label>Senha</label>
            <input type="password" value={senha} onChange={(e) => setSenha(e.target.value)} required />
          </div>
          <button type="submit" disabled={carregando} style={{ width: '100%' }}>
            {carregando ? 'Entrando...' : 'Entrar'}
          </button>
        </form>
        <p className="muted" style={{ marginTop: 16 }}>
          Dados de teste: <br />
          secretaria / 123456 · professor / 123456 · aluno / 123456
        </p>
      </div>
    </div>
  )
}
