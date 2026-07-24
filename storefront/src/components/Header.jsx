export default function Header({ view, setView, cartCount, onCartClick }) {
  return (
    <header className="site-header">
      <div className="container header-inner">
        <div className="brand" onClick={() => setView('shop')}>
          <span className="brand-logo">📦</span>
          <span className="brand-name">FlowStock</span>
        </div>

        <nav className="nav">
          <button
            className={view === 'shop' ? 'nav-link active' : 'nav-link'}
            onClick={() => setView('shop')}
          >Shop</button>
          <button
            className={view === 'orders' ? 'nav-link active' : 'nav-link'}
            onClick={() => setView('orders')}
          >My Orders</button>
        </nav>

        <button className="cart-btn" onClick={onCartClick}>
          🛒 Cart
          {cartCount > 0 && <span className="cart-badge">{cartCount}</span>}
        </button>
      </div>
    </header>
  )
}
