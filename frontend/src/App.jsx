import { useEffect, useState } from 'react'

const empty = { title: '', quantity: '', expiresAt: '' }

export default function App() {
  const [foods, setFoods] = useState([])
  const [form, setForm] = useState(empty)
  const [ngo, setNgo] = useState('')
  const [message, setMessage] = useState('')

  async function load() {
    const res = await fetch('/listings')
    if (res.ok) setFoods(await res.json())
    else setMessage('Cannot reach the backend. Is it running?')
  }

  useEffect(() => { load() }, [])

  async function post() {
    if (!form.title.trim() || form.quantity < 1 || !form.expiresAt)
      return setMessage('Fill in all three food details')
    const res = await fetch('/listings', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(form),
    })
    setMessage(res.ok ? 'Food posted!' : 'Could not post the food')
    if (res.ok) setForm(empty)
    load()
  }

  async function claim(id) {
    if (!ngo.trim()) return setMessage('Type your NGO name first')
    const res = await fetch(`/listings/${id}/claim?ngo=${encodeURIComponent(ngo)}`, { method: 'POST' })
    setMessage(res.ok ? 'Food claimed!' : 'Could not claim this food')
    load()
  }

  const change = e => setForm({ ...form, [e.target.name]: e.target.value })

  return (
    <main>
      <h1>Food Rescue</h1>

      <h2>Post food (restaurant)</h2>
      <input name="title" placeholder="Food name" value={form.title} onChange={change} />
      <input name="quantity" type="number" min="1" placeholder="Plates" value={form.quantity} onChange={change} />
      <input name="expiresAt" type="datetime-local" value={form.expiresAt} onChange={change} />
      <button onClick={post}>Post</button>

      <h2>Available food (NGO)</h2>
      <input placeholder="Your NGO name" value={ngo} onChange={e => setNgo(e.target.value)} />
      <p>{message}</p>
      {foods.map(f => (
        <p key={f.id}>
          <b>{f.title}</b> ({f.quantity} plates){' '}
                    {f.claimedBy
            ? <span>Claimed by {f.claimedBy}</span>
            : new Date(f.expiresAt) <= new Date()
              ? <span>Expired</span>
              : <button onClick={() => claim(f.id)}>Claim</button>}
        </p>
      ))}
    </main>
  )
}