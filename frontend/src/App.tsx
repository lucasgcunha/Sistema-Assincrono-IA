import { FormEvent, useEffect, useState } from 'react'
import { abrirStream, auth, historico, Item, perguntar } from './api'

export default function App() {
  const [token, setToken] = useState<string | null>(() => sessionStorage.getItem('token'))
  return token
    ? <Chat token={token} onSair={() => { sessionStorage.removeItem('token'); setToken(null) }} />
    : <Login onToken={t => { sessionStorage.setItem('token', t); setToken(t) }} />
}

function Login({ onToken }: { onToken: (t: string) => void }) {
  const [email, setEmail] = useState('')
  const [senha, setSenha] = useState('')
  const [erro, setErro] = useState('')
  const enviar = async (modo: 'login' | 'register', e: FormEvent) => {
    e.preventDefault()
    try { onToken(await auth(modo, email, senha)) } catch (x) { setErro((x as Error).message) }
  }
  return (
    <form className="card" onSubmit={e => enviar('login', e)}>
      <h1>Tutor IA</h1>
      <input placeholder="e-mail" value={email} onChange={e => setEmail(e.target.value)} />
      <input placeholder="senha (min. 6)" type="password" value={senha} onChange={e => setSenha(e.target.value)} />
      {erro && <p className="erro">{erro}</p>}
      <button type="submit">Entrar</button>
      <button type="button" className="sec" onClick={e => enviar('register', e as unknown as FormEvent)}>Criar conta</button>
    </form>
  )
}

function Chat({ token, onSair }: { token: string; onSair: () => void }) {
  const [itens, setItens] = useState<Item[]>([])
  const [texto, setTexto] = useState('')
  const [erro, setErro] = useState('')

  useEffect(() => {
    historico(token).then(setItens).catch(onSair)
    // Stream aberto uma vez por sessao; atualiza o item pelo correlationId
    return abrirStream(token, r =>
      setItens(prev => prev.map(i => i.correlationId === r.correlationId ? { ...i, resposta: r.resposta, status: r.status } : i)))
  }, [token])

  const enviar = async (e: FormEvent) => {
    e.preventDefault()
    if (!texto.trim()) return
    try {
      const id = await perguntar(token, texto)
      setItens(prev => [...prev, { correlationId: id, pergunta: texto, resposta: null, status: 'PENDENTE' }])
      setTexto(''); setErro('')
    } catch (x) { setErro((x as Error).message) }
  }

  return (
    <div className="chat">
      <header><h1>Tutor IA</h1><button className="sec" onClick={onSair}>Sair</button></header>
      <main>
        {itens.map(i => (
          <div key={i.correlationId}>
            <p className="pergunta">{i.pergunta}</p>
            <p className={`resposta ${i.status === 'ERRO' ? 'erro' : ''}`}>
              {i.resposta ?? 'Pensando...'}
            </p>
          </div>
        ))}
      </main>
      <form onSubmit={enviar}>
        <input placeholder="Faca uma pergunta..." value={texto} onChange={e => setTexto(e.target.value)} />
        <button type="submit">Enviar</button>
      </form>
      {erro && <p className="erro">{erro}</p>}
    </div>
  )
}
