// Inicio de sesión de la demo. Con backend real no se usa: el login lo muestra Keycloak.
import { useState, type FormEvent } from 'react'
import { demoAccounts } from '../api/mocks'
import { useApp } from '../state/AppContext'

export function LoginPage() {
  const { signInDemo } = useApp()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [failed, setFailed] = useState(false)

  function submit(e: FormEvent) {
    e.preventDefault()
    setFailed(!signInDemo(email, password))
  }

  return (
    <div className="login">
      <section className="login__brand">
        <div className="brand brand--light">
          <img src="/favicon.svg" alt="" width={30} height={30} />
          <span>Aldía</span>
        </div>
        <p className="login__claim">Las obligaciones de tu empresa con la Administración, al día.</p>
        <span className="stamp stamp--light" aria-hidden="true">
          <span className="stamp__word">Al día</span>
          <span className="stamp__date">siempre</span>
        </span>
      </section>

      <section className="login__panel">
        <form className="form login__form" onSubmit={submit}>
          <h1>Entrar</h1>
          <label>
            <span>Email</span>
            <input type="email" autoComplete="username" value={email} onChange={(e) => setEmail(e.target.value)} required />
          </label>
          <label>
            <span>Contraseña</span>
            <input type="password" autoComplete="current-password" value={password} onChange={(e) => setPassword(e.target.value)} required />
          </label>
          {failed && <p className="login__error" role="alert">El email o la contraseña no son correctos. En la demo, la contraseña es «demo».</p>}
          <button className="button" type="submit">Entrar</button>
        </form>

        <div className="login__demo">
          <h2>Cuentas de demostración</h2>
          <ul>
            {demoAccounts.map((a) => (
              <li key={a.email}>
                <button type="button" onClick={() => { setEmail(a.email); setPassword(a.password); setFailed(false) }}>
                  <strong>{a.name}</strong>
                  <span>{a.description}</span>
                  <small>{a.email}</small>
                </button>
              </li>
            ))}
          </ul>
        </div>
      </section>
    </div>
  )
}
