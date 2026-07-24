import { formatPrice } from '../api'

export default function ProductCard({ product, onAdd }) {
  const out = product.stock <= 0
  const low = product.stock > 0 && product.stock <= 5

  return (
    <div className="card">
      <div className="card-image">{product.emoji}</div>
      <div className="card-body">
        <span className="card-cat">{product.category}</span>
        <h3 className="card-name">{product.name}</h3>
        <p className="card-desc">{product.description}</p>
        <div className="card-footer">
          <span className="card-price">{formatPrice(product.price)}</span>
          <span className={out ? 'stock out' : low ? 'stock low' : 'stock ok'}>
            {out ? 'Out of stock' : low ? `Only ${product.stock} left` : 'In stock'}
          </span>
        </div>
        <button className="add-btn" disabled={out} onClick={() => onAdd(product)}>
          {out ? 'Unavailable' : 'Add to Cart'}
        </button>
      </div>
    </div>
  )
}
