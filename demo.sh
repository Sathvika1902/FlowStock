#!/usr/bin/env bash
# End-to-end smoke test for FlowStock.
# Run AFTER `docker compose up` shows all services healthy.
set -euo pipefail

ORDER=http://localhost:8081
INV=http://localhost:8082

echo "== 1. Seed inventory: WIDGET-1 = 10 units =="
curl -s -X POST $INV/inventory -H 'Content-Type: application/json' \
  -d '{"productId":"WIDGET-1","stock":10}'; echo

echo "== 2. Read stock (populates Redis cache) =="
curl -s $INV/inventory/WIDGET-1; echo

echo "== 3. Place a valid order for 3 units =="
OID=$(curl -s -X POST $ORDER/orders -H 'Content-Type: application/json' \
  -d '{"productId":"WIDGET-1","quantity":3}' | sed -E 's/.*"id":"([^"]+)".*/\1/')
echo "order id = $OID"

echo "== 4. Wait for async processing... =="
sleep 3

echo "== 5. Order should be CONFIRMED =="
curl -s $ORDER/orders/$OID; echo

echo "== 6. Stock should now be 7 (10 - 3) =="
curl -s $INV/inventory/WIDGET-1; echo

echo "== 7. Place an over-sized order for 100 units (insufficient) =="
BID=$(curl -s -X POST $ORDER/orders -H 'Content-Type: application/json' \
  -d '{"productId":"WIDGET-1","quantity":100}' | sed -E 's/.*"id":"([^"]+)".*/\1/')
sleep 3
echo "== 8. That order should be REJECTED =="
curl -s $ORDER/orders/$BID; echo

echo
echo "Done. Check notification-service logs:  docker compose logs -f notification-service"
