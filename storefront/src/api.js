// The browser (running on your Mac) talks straight to the two backend services.
export const ORDER_API = 'http://localhost:8081'
export const INVENTORY_API = 'http://localhost:8082'

export async function fetchCatalog() {
  const res = await fetch(`${INVENTORY_API}/inventory`)
  if (!res.ok) throw new Error('catalog failed')
  return res.json()
}

export async function fetchOrders() {
  const res = await fetch(`${ORDER_API}/orders`)
  if (!res.ok) throw new Error('orders failed')
  return res.json()
}

// Places ONE order for a product+quantity (fires an OrderPlaced event on Kafka).
export async function placeOrder(productId, quantity) {
  const res = await fetch(`${ORDER_API}/orders`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ productId, quantity }),
  })
  return res.json()
}

export function formatPrice(n) {
  return '₹' + Number(n).toLocaleString('en-IN')
}
