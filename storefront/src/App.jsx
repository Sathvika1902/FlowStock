import { useEffect, useMemo, useState } from 'react'
import { fetchCatalog, fetchOrders, placeOrder } from './api'
import Header from './components/Header'
import ProductCard from './components/ProductCard'
import CartDrawer from './components/CartDrawer'
import OrdersView from './components/OrdersView'
import Toast from './components/Toast'

export default function App() {
  const [products, setProducts] = useState([])
  const [orders, setOrders] = useState([])
  const [cart, setCart] = useState({})           // { productId: quantity }
  const [view, setView] = useState('shop')        // 'shop' | 'orders'
  const [cartOpen, setCartOpen] = useState(false)
  const [toast, setToast] = useState(null)
  const [placing, setPlacing] = useState(false)

  // Load catalog + orders now, then refresh every 2s so stock and order
  // statuses update live as the event-driven backend processes them.
  useEffect(() => {
    let alive = true
    const load = async () => {
      try {
        const [p, o] = await Promise.all([fetchCatalog(), fetchOrders()])
        if (!alive) return
        setProducts(p.sort((a, b) => a.name.localeCompare(b.name)))
        setOrders(o)
      } catch (_) { /* services warming up */ }
    }
    load()
    const t = setInterval(load, 2000)
    return () => { alive = false; clearInterval(t) }
  }, [])

  const showToast = (msg) => { setToast(msg); setTimeout(() => setToast(null), 2500) }

  const productMap = useMemo(() => {
    const m = {}
    products.forEach(p => { m[p.productId] = p })
    return m
  }, [products])

  const cartCount = Object.values(cart).reduce((a, b) => a + b, 0)

  const addToCart = (p) => {
    setCart(prev => ({ ...prev, [p.productId]: (prev[p.productId] || 0) + 1 }))
    showToast(`${p.emoji} ${p.name} added to cart`)
  }
  const changeQty = (productId, delta) => {
    setCart(prev => {
      const q = (prev[productId] || 0) + delta
      const next = { ...prev }
      if (q <= 0) delete next[productId]; else next[productId] = q
      return next
    })
  }
  const removeItem = (productId) => {
    setCart(prev => { const n = { ...prev }; delete n[productId]; return n })
  }

  // Checkout: each cart line becomes its own order (one OrderPlaced event each).
  const checkout = async () => {
    setPlacing(true)
    try {
      const lines = Object.entries(cart)
      await Promise.all(lines.map(([productId, qty]) => placeOrder(productId, qty)))
      setCart({})
      setCartOpen(false)
      setView('orders')
      showToast('🎉 Order placed! Watch the status update live.')
    } finally {
      setPlacing(false)
    }
  }

  return (
    <div>
      <Header
        view={view}
        setView={setView}
        cartCount={cartCount}
        onCartClick={() => setCartOpen(true)}
      />

      {view === 'shop' && (
        <main className="container">
          <section className="hero">
            <h1>Shop the FlowStock Store</h1>
            <p>Every order you place fires a real Kafka event — watch stock drop and orders confirm in real time.</p>
          </section>
          <div className="grid">
            {products.length === 0
              ? <p className="empty">Loading products…</p>
              : products.map(p => (
                  <ProductCard key={p.productId} product={p} onAdd={addToCart} />
                ))}
          </div>
        </main>
      )}

      {view === 'orders' && (
        <main className="container">
          <OrdersView orders={orders} productMap={productMap} onShop={() => setView('shop')} />
        </main>
      )}

      <CartDrawer
        open={cartOpen}
        onClose={() => setCartOpen(false)}
        cart={cart}
        productMap={productMap}
        onChangeQty={changeQty}
        onRemove={removeItem}
        onCheckout={checkout}
        placing={placing}
      />

      {toast && <Toast message={toast} />}
    </div>
  )
}
