import { useEffect, useState } from 'react'

export default function App() {
  const [user, setUser] = useState(null)
  const [foods, setFoods] = useState([])
  const [form, setForm] = useState({ role: 'NGO' })
  const [message, setMessage] = useState('')

  const change = e => setForm({ ...form, [e.target.name]: e.target.value })

  async function load() {
    const me = await fetch('/auth/me')
    setUser(me.ok ? await me.json() : null)
    const res = await fetch('/listings')
    if (res.ok) setFoods(await res.json())
  }

  useEffect(() => { load() }, [])

  async function act(url, body) {
    const res = await fetch(url, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body),
    })
    const text = await res.text()
    setMessage(res.ok && url === '/listings' ? 'Food posted!' : text)
    load()
  }

  function post() {
    const { title, quantity, expiresAt } = form
    if (!title?.trim() || !(quantity >= 1) || !expiresAt)
      return setMessage('Fill in all three food details')
    act('/listings', { title, quantity, expiresAt })
  }

  return (
    <main>
      <h1>Food Rescue</h1>
      <p>{message}</p>

      {!user && <div>
        <input name="username" placeholder="Username" onChange={change} />
        <input name="password" type="password" placeholder="Password" onChange={change} />
        <select name="role" value={form.role} onChange={change}>
          <option value="NGO">NGO</option>
          <option value="RESTAURANT">Restaurant</option>
        </select>
        <button onClick={() => act('/auth/login', form)}>Log in</button>
        <button onClick={() => act('/auth/register', form)}>Register</button>
      </div>}

      {user && <p>{user.username} ({user.role}) <button onClick={() => act('/auth/logout')}>Log out</button></p>}

      {user?.role === 'RESTAURANT' && <div>
        <input name="title" placeholder="Food name" onChange={change} />
        <input name="quantity" type="number" min="1" placeholder="Plates" onChange={change} />
        <input name="expiresAt" type="datetime-local" onChange={change} />
        <button onClick={post}>Post</button>
      </div>}

      <h2>Food list</h2>
      {foods.map(f => (
        <p key={f.id}>
          <b>{f.title}</b> ({f.quantity} plates){' '}
          {f.claimedBy ? <span>Claimed by {f.claimedBy}</span>
            : new Date(f.expiresAt) <= new Date() ? <span>Expired</span>
            : user?.role === 'NGO' && <button onClick={() => act(`/listings/${f.id}/claim`)}>Claim</button>}
        </p>
      ))}
    </main>
  )
}