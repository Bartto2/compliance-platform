// Autenticación con Keycloak (OIDC + PKCE). En modo mocks no se usa y se simula un usuario.
import Keycloak from 'keycloak-js'

const keycloak = new Keycloak({
  url: import.meta.env.VITE_KEYCLOAK_URL ?? 'http://localhost:8180',
  realm: import.meta.env.VITE_KEYCLOAK_REALM ?? 'compliance',
  clientId: import.meta.env.VITE_KEYCLOAK_CLIENT ?? 'compliance-web',
})

export interface SessionUser {
  name: string
  email: string
  roles: string[]
}

const MOCK_USER: SessionUser = { name: 'Lucía Demo', email: 'demo@clinica.test', roles: ['tenant-admin'] }

/** Inicia sesión obligatoria. Devuelve el usuario cuando Keycloak ha redirigido de vuelta. */
export async function login(useMocks: boolean): Promise<SessionUser> {
  if (useMocks) return MOCK_USER
  await keycloak.init({ onLoad: 'login-required', pkceMethod: 'S256', checkLoginIframe: false })
  const token = keycloak.tokenParsed ?? {}
  return {
    name: String(token.name ?? token.preferred_username ?? ''),
    email: String(token.email ?? ''),
    roles: token.realm_access?.roles ?? [],
  }
}

/** Token vigente; lo renueva si le quedan menos de 30 segundos. */
export async function getToken(): Promise<string> {
  await keycloak.updateToken(30)
  return keycloak.token ?? ''
}

export function logout(useMocks: boolean): void {
  if (!useMocks) keycloak.logout({ redirectUri: window.location.origin })
}
