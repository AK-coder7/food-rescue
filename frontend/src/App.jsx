import { useEffect, useState } from 'react'

export default function App() {
  const [foods, setFoods] = useState([])
  const [ngo, setNgo] = useState('')
  const [message, setMessage] = useState('')

  async function load() {
    const res = await fetch('/listings')
    if (res.ok) setFoods(await res.json())
    else setMessage('Cannot reach the backend. Is it running?')
  }

  useEffect(() => { load() }, [])

  async function claim(id) {
    if (!ngo.trim()) return setMessage('Type your NGO name first')
    const res = await fetch(`/listings/${id}/claim?ngo=${encodeURIComponent(ngo)}`, { method: 'POST' })
    setMessage(res.ok ? 'Food claimed!' : 'Could not claim this food')
    load()
  }

  return (
    <main>
      <h1>Food Rescue</h1>
      <input placeholder="Your NGO name" value={ngo} onChange={e => setNgo(e.target.value)} />
      <p>{message}</p>
      {foods.map(f => (
        <p key={f.id}>
          <b>{f.title}</b> ({f.quantity} plates){' '}
          {f.claimedBy
            ? <span>Claimed by {f.claimedBy}</span>
            : <button onClick={() => claim(f.id)}>Claim</button>}
        </p>
      ))}
    </main>
  )
}