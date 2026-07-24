import { formatPrice } from '../api'

export default function CartDrawer({ open, onClose, cart, productMap, onChangeQty, onRemove, onCheckout, placing }) {
  const lines = Object.entries(cart)
  const total = lines.reduce((sum, [id, qty]) => {
    const p = productMap[id]
    return sum + (p ? p.price * qty : 0)
  }, 0)

  return (
    <>
      <div className={open ? 'overlay show' : 'overlay'} onClick={onClose} />
      <aside className={open ? 'drawer open' : 'drawer'}>
        <div className="drawer-head">
          <h2>Your Cart</h2>
          <button className="x" onClick={onClose}>✕</button>
        </div>

        {lines.length === 0 ? (
          <p className="empty">Your cart is empty. Add some products!</p>
        ) : (
          <div className="drawer-body">
            {lines.map(([id, qty]) => {
              const p = productMap[id]
              if (!p) return null
              return (
                <div className="line" key={id}>
                  <span className="line-emoji">{p.emoji}</span>
                  <div className="line-info">
                    <div className="line-name">{p.name}</div>
                    <div className="line-price">{formatPrice(p.price)}</div>
                  </div>
                  <div className="qty">
                    <button onClick={() => onChangeQty(id, -1)}>−</button>
                    <span>{qty}</span>
                    <button onClick={() => onChangeQty(id, +1)}>+</button>
                  </div>
                  <button className="line-x" onClick={() => onRemove(id)}>🗑️</button>
                </div>
              )
            })}
          </div>
        )}

        {lines.length > 0 && (
          <div className="drawer-foot">
            <div className="total">
              <span>Total</span>
              <span>{formatPrice(total)}</span>
            </div>
            <button className="checkout-btn" onClick={onCheckout} disabled={placing}>
              {placing ? 'Placing order…' : 'Checkout'}
            </button>
          </div>
        )}
      </aside>
    </>
  )
}
