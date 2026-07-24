function timeAgo(iso) {
  const secs = Math.floor((Date.now() - new Date(iso).getTime()) / 1000)
  if (secs < 60) return `${secs}s ago`
  if (secs < 3600) return `${Math.floor(secs / 60)}m ago`
  return new Date(iso).toLocaleString()
}

export default function OrdersView({ orders, productMap, onShop }) {
  const sorted = [...orders].sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))

  return (
    <section>
      <div className="orders-head">
        <h1>My Orders</h1>
        <button className="ghost-btn" onClick={onShop}>← Continue shopping</button>
      </div>

      {sorted.length === 0 ? (
        <p className="empty">No orders yet. Place one from the shop!</p>
      ) : (
        <div className="orders-list">
          {sorted.map(o => {
            const p = productMap[o.productId]
            return (
              <div className="order-row" key={o.id}>
                <span className="order-emoji">{p ? p.emoji : '📦'}</span>
                <div className="order-main">
                  <div className="order-name">{p ? p.name : o.productId}</div>
                  <div className="order-meta">Qty {o.quantity} · {timeAgo(o.createdAt)}</div>
                  {o.statusReason && <div className="order-reason">{o.statusReason}</div>}
                </div>
                <span className={`obadge ${o.status}`}>
                  {o.status === 'PENDING' && '⏳ '}
                  {o.status === 'CONFIRMED' && '✅ '}
                  {o.status === 'REJECTED' && '❌ '}
                  {o.status}
                </span>
              </div>
            )
          })}
        </div>
      )}
    </section>
  )
}
