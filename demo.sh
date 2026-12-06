#!/usr/bin/env bash
GW=http://localhost:8080
KEY='X-API-Key: demo-key-client-a'

submit() {   # $1 = invoice number, $2 = idempotency key
  curl -s -X POST "$GW/api/v1/invoices" \
    -H "$KEY" -H "Idempotency-Key: $2" -H 'Content-Type: application/json' \
    -d "{\"country\":\"SG\",\"invoiceNumber\":\"$1\",\"sellerId\":\"S-1\",\"buyerId\":\"B-1\",\"currency\":\"SGD\",\"totalAmount\":109.00,\"lines\":[{\"description\":\"Consulting\",\"quantity\":1,\"unitPrice\":100.00,\"taxRate\":0.09}]}"
}

status() {   # $1 = invoice id
  curl -s -H "$KEY" "$GW/api/v1/submissions/$1"
}

run() {      # $1 = title, $2 = invoice number
  echo; echo "=== $1"
  id=$(submit "$2" "$2-key" | jq -r .invoiceId)
  echo "invoiceId: $id"
  for i in $(seq 1 20); do
    s=$(status "$id")
    st=$(echo "$s" | jq -r .status 2>/dev/null)
    if [[ "$st" == ACCEPTED || "$st" == REJECTED || "$st" == FAILED ]]; then
      echo "$s" | jq .; return
    fi
    sleep 1
  done
  echo "not final yet: $s"
}

T=$(date +%s)

run "1. Happy path: accepted"                   "INV-OK-$T"

echo; echo "=== 2. Idempotent replay (same key, same body)"
a=$(submit "INV-REPLAY-$T" "replay-$T" | jq -r .invoiceId)
b=$(submit "INV-REPLAY-$T" "replay-$T" | jq -r .invoiceId)
echo "first : $a"; echo "second: $b"

echo; echo "=== 3. Duplicate invoice number, different key (expect 409)"
curl -s -X POST "$GW/api/v1/invoices" -H "$KEY" -H "Idempotency-Key: other-$T" \
  -H 'Content-Type: application/json' \
  -d "{\"country\":\"SG\",\"invoiceNumber\":\"INV-REPLAY-$T\",\"sellerId\":\"S-1\",\"buyerId\":\"B-1\",\"currency\":\"SGD\",\"totalAmount\":109.00,\"lines\":[{\"description\":\"Consulting\",\"quantity\":1,\"unitPrice\":100.00,\"taxRate\":0.09}]}" | jq .

run "4. Authority rejects (422), no retry"      "INV-REJECT-$T"

curl -s -X POST localhost:8090/__admin/scenarios/reset > /dev/null
run "5. Flaky authority: 503 then retry succeeds" "INV-FLAKY-$T"

echo; echo "=== 6. No API key (expect 401)"
curl -s -i "$GW/api/v1/submissions/x" | head -n 1

echo; echo "=== 7. Rate limit: 15 quick calls"
for i in $(seq 1 15); do
  curl -s -o /dev/null -w "%{http_code} " -H "$KEY" "$GW/api/v1/submissions/none"
done; echo

run "8. Authority down: retries, breaker opens, FAILED" "INV-5XX-$T"

echo; echo "=== 9. Recovery: wait 31s for the breaker, then 3 invoices"
sleep 31
for n in 1 2 3; do run "9.$n Recovery" "INV-OK-$T-r$n"; done
