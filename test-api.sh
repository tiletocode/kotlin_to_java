#!/bin/bash
# MSA 서비스 end-to-end 테스트 스크립트

set -euo pipefail

curl_json() {
  curl -fsS --connect-timeout 3 --max-time 15 "$@"
}

send_json_tcp() {
  local host=$1 port=$2 payload=$3
  python3 - "$host" "$port" "$payload" <<'PY'
import json
import socket
import sys

host = sys.argv[1]
port = int(sys.argv[2])
payload = sys.argv[3]

with socket.create_connection((host, port), timeout=5) as sock:
    sock.settimeout(5)
    sock.sendall((payload + "\n").encode())
    chunks = []
    while True:
        data = sock.recv(4096)
        if not data:
            break
        chunks.append(data)
        if b"\n" in data:
            break

response = b"".join(chunks).decode().strip()
print(response)
PY
}

wait_until() {
  local max_attempts=$1
  local sleep_seconds=$2
  shift 2
  local attempt=1
  while true; do
    if "$@"; then
      return 0
    fi
    if [[ $attempt -ge $max_attempts ]]; then
      return 1
    fi
    attempt=$((attempt + 1))
    sleep "$sleep_seconds"
  done
}

BASE_MEMBER="http://localhost:8081/api/v1"
BASE_PRODUCT="http://localhost:8082/api/v1"
BASE_ORDER="http://localhost:8083/api/v1"
BASE_PAYMENT="http://localhost:8084/api/v1"
BASE_SHIPPING="http://localhost:8085/api/v1"

echo "==========================================="
echo "  MSA 서비스 E2E 테스트"
echo "==========================================="

# 0. 테스트 데이터 초기화 (멱등성 보장)
echo ""
echo "[0] 테스트 데이터 초기화..."
curl_json -X POST "$BASE_SHIPPING/admin/reset" > /dev/null
curl_json -X POST "$BASE_PAYMENT/admin/reset" > /dev/null
curl_json -X POST "$BASE_ORDER/admin/reset" > /dev/null
curl_json -X POST "$BASE_PRODUCT/admin/reset" > /dev/null
curl_json -X POST "$BASE_MEMBER/admin/reset" > /dev/null
echo "   초기화 완료"

# 1. 회원 가입 (이미 존재하면 무시)
echo ""
echo "[1] 회원 가입..."
REGISTER=$(curl_json -X POST "$BASE_MEMBER/members/register" \
  -H "Content-Type: application/json" \
  -d '{"email":"e2e_test@example.com","password":"Test1234!","name":"E2E테스터"}')
echo "   응답: $REGISTER"

# 2. 로그인
echo ""
echo "[2] 로그인..."
LOGIN=$(curl_json -X POST "$BASE_MEMBER/members/login" \
  -H "Content-Type: application/json" \
  -d '{"email":"e2e_test@example.com","password":"Test1234!"}')
TOKEN=$(echo $LOGIN | python3 -c "import sys,json; print(json.load(sys.stdin)['accessToken'])")
MEMBER_ID=$(echo $LOGIN | python3 -c "import sys,json; print(json.load(sys.stdin)['memberId'])")
echo "   memberId: $MEMBER_ID"
echo "   token: ${TOKEN:0:40}..."

# 3. 상품 등록
echo ""
echo "[3] 상품 등록..."
PRODUCT=$(curl_json -X POST "$BASE_PRODUCT/products" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"name":"갤럭시 노트북","description":"삼성 갤럭시 북4","salesPrice":1500000,"category":"ELECTRONICS"}')
PRODUCT_ID=$(echo $PRODUCT | python3 -c "import sys,json; print(json.load(sys.stdin)['id'])")
echo "   productId: $PRODUCT_ID"

# 4. SKU 추가 (재고 50개)
echo ""
echo "[4] SKU 추가 (재고 50개)..."
SKU=$(curl_json -X POST "$BASE_PRODUCT/products/$PRODUCT_ID/skus" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d "{\"skuCode\":\"GALAXY-NB-001\",\"optionName\":\"실버/16GB\",\"salesPrice\":1500000,\"initialStock\":50}")
SKU_ID=$(echo $SKU | python3 -c "import sys,json; print(json.load(sys.stdin)['id'])")
echo "   skuId: $SKU_ID"

# 5. SKU 재고 조회
echo ""
echo "[5] SKU 재고 조회..."
STOCK=$(curl_json "$BASE_PRODUCT/products/skus/$SKU_ID" \
  -H "Authorization: Bearer $TOKEN")
echo "   재고: $(echo $STOCK | python3 -c "import sys,json; print(json.load(sys.stdin)['stockQuantity'])")"

# 6. 주문 생성 (order-service → product-service Feign 호출로 재고 차감)
echo ""
echo "[6] 주문 생성..."
ORDER=$(curl_json -X POST "$BASE_ORDER/orders" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d "{\"memberId\":$MEMBER_ID,\"shippingAddress\":\"서울시 강남구 테헤란로 123\",\"orderLines\":[{\"skuId\":$SKU_ID,\"quantity\":2}]}")
ORDER_ID=$(echo $ORDER | python3 -c "import sys,json; print(json.load(sys.stdin)['id'])")
ORDER_NUMBER=$(echo $ORDER | python3 -c "import sys,json; print(json.load(sys.stdin)['orderNumber'])")
ORDER_STATUS=$(echo $ORDER | python3 -c "import sys,json; print(json.load(sys.stdin)['status'])")
echo "   orderId: $ORDER_ID"
echo "   orderNumber: $ORDER_NUMBER"
echo "   status: $ORDER_STATUS  (PENDING이어야 함)"

# 7. 주문 후 재고 확인 (2개 차감 → 48개)
echo ""
echo "[7] 주문 후 재고 확인..."
STOCK2=$(curl_json "$BASE_PRODUCT/products/skus/$SKU_ID" \
  -H "Authorization: Bearer $TOKEN")
echo "   재고: $(echo $STOCK2 | python3 -c "import sys,json; print(json.load(sys.stdin)['stockQuantity'])") (2개 차감 후)"

# 7-1. Netty 주문 진입점(HTTP)으로 비동기 주문 접수
echo ""
echo "[7-1] Netty 주문 진입점 검증..."
CORRELATION_ID="corr-e2e-$(date +%s)"
NETTY_ACCEPTED=$(curl_json -X POST "$BASE_ORDER/orders/netty" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -H "X-Correlation-Id: $CORRELATION_ID" \
  -d "{\"memberId\":$MEMBER_ID,\"shippingAddress\":\"서울시 강남구 테헤란로 123\",\"orderLines\":[{\"skuId\":$SKU_ID,\"quantity\":1}]}")
NETTY_ACCEPT_STATUS=$(echo "$NETTY_ACCEPTED" | python3 -c "import sys,json; print(json.load(sys.stdin)['status'])")
NETTY_ACCEPT_CORR=$(echo "$NETTY_ACCEPTED" | python3 -c "import sys,json; print(json.load(sys.stdin)['correlationId'])")
echo "   acceptedStatus: $NETTY_ACCEPT_STATUS"
echo "   acceptedCorrelationId: $NETTY_ACCEPT_CORR"

LATEST_ORDER_JSON=""
fetch_latest_order() {
  LATEST_ORDER_JSON=$(curl_json "$BASE_ORDER/orders?memberId=$MEMBER_ID&size=1&sort=id,desc" \
    -H "Authorization: Bearer $TOKEN")
  local latest_order_id
  latest_order_id=$(echo "$LATEST_ORDER_JSON" | python3 -c "import sys,json; d=json.load(sys.stdin); print(d['content'][0]['id'] if d.get('content') else 0)")
  [[ "$latest_order_id" -gt "$ORDER_ID" ]]
}

if ! wait_until 30 1 fetch_latest_order; then
  echo "   실패: Netty 비동기 주문 생성이 시간 내 완료되지 않았습니다."
  exit 1
fi

NETTY_ORDER_ID=$(echo "$LATEST_ORDER_JSON" | python3 -c "import sys,json; d=json.load(sys.stdin); print(d['content'][0]['id'])")
NETTY_ORDER_NUMBER=$(echo "$LATEST_ORDER_JSON" | python3 -c "import sys,json; d=json.load(sys.stdin); print(d['content'][0]['orderNumber'])")
NETTY_ORDER_STATUS=$(echo "$LATEST_ORDER_JSON" | python3 -c "import sys,json; d=json.load(sys.stdin); print(d['content'][0]['status'])")
echo "   nettyOrderId: $NETTY_ORDER_ID"
echo "   nettyOrderNumber: $NETTY_ORDER_NUMBER"
echo "   nettyStatus: $NETTY_ORDER_STATUS"

# 7-2. Netty 주문 후 재고 확인 (1개 추가 차감)
echo ""
echo "[7-2] Netty 주문 후 재고 확인..."
STOCK3=$(curl_json "$BASE_PRODUCT/products/skus/$SKU_ID" \
  -H "Authorization: Bearer $TOKEN")
echo "   재고: $(echo $STOCK3 | python3 -c "import sys,json; print(json.load(sys.stdin)['stockQuantity'])") (1개 추가 차감 후)"

# 8. Actuator Health 전체 확인
echo ""
echo "[8] 전체 서비스 Health 확인..."
for name_port in "member:8081" "product:8082" "order:8083" "payment:8084" "shipping:8085"; do
  name=${name_port%%:*}
  port=${name_port##*:}
  health=$(curl_json "http://localhost:$port/actuator/health" 2>/dev/null | python3 -c "import sys,json; print(json.load(sys.stdin)['status'])" 2>/dev/null || echo "DOWN")
  echo "   $name-service (:$port) → $health"
done

echo ""
echo "==========================================="
echo "  ✅ 테스트 완료!"
echo "==========================================="
