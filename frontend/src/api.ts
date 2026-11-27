import { fetchEventSource } from '@microsoft/fetch-event-source'

export const API = 'http://localhost:8080/api'

export interface Item { correlationId: string; pergunta: string; resposta: string | null; status: string }

export async function auth(modo: 'login' | 'register', email: string, senha: string): Promise<string> {
  const r = await fetch(`${API}/auth/${modo}`, {
    method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ email, senha }),
  })
  if (!r.ok) throw new Error(r.status === 409 ? 'E-mail ja cadastrado' : 'Credenciais invalidas')
  return (await r.json()).token
}

const h = (t: string) => ({ Authorization: `Bearer ${t}`, 'Content-Type': 'application/json' })

export async function historico(token: string): Promise<Item[]> {
  const r = await fetch(`${API}/historico`, { headers: h(token) })
  if (!r.ok) throw new Error('sessao expirada')
  return r.json()
}

export async function perguntar(token: string, texto: string): Promise<string> {
  const r = await fetch(`${API}/perguntas`, { method: 'POST', headers: h(token), body: JSON.stringify({ texto }) })
  if (r.status === 429) throw new Error('Limite de perguntas por minuto atingido. Aguarde um pouco.')
  if (!r.ok) throw new Error('Erro ao enviar a pergunta')
  return (await r.json()).correlationId
}

/** Abre o stream SSE autenticado (JWT no header). Retorna funcao para fechar. */
export function abrirStream(token: string, onResposta: (r: { correlationId: string; resposta: string; status: string }) => void) {
  const ctrl = new AbortController()
  fetchEventSource(`${API}/stream`, {
    headers: { Authorization: `Bearer ${token}` },
    signal: ctrl.signal,
    openWhenHidden: true,
    onmessage(ev) { if (ev.event === 'resposta') onResposta(JSON.parse(ev.data)) },
  })
  return () => ctrl.abort()
}
