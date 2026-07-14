#!/bin/bash
set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"

echo "=== Stopping existing processes ==="
lsof -ti :3000 | xargs kill -9 2>/dev/null || true
lsof -ti :3001 | xargs kill -9 2>/dev/null || true
lsof -ti :8080 | xargs kill -9 2>/dev/null || true
sleep 1

echo "=== Setting SageMaker environment ==="
export SAGEMAKER=1
export NEXT_PUBLIC_BASE_PATH="/codeeditor/default/absports/3000"

echo "=== Starting Backend (H2, port 8080) ==="
cd "$PROJECT_ROOT/backend"
./gradlew bootRun --args='--spring.profiles.active=dev' > /tmp/backend.log 2>&1 &
BACKEND_PID=$!
echo "Backend PID: $BACKEND_PID"

echo "=== Building Frontend ==="
cd "$PROJECT_ROOT/frontend"
npm run build

echo "=== Starting Next.js (port 3001) ==="
npx next start -H 127.0.0.1 -p 3001 > /tmp/next.log 2>&1 &
NEXT_PID=$!
echo "Next.js PID: $NEXT_PID"
sleep 3

echo "=== Starting SageMaker Proxy (port 3000) ==="
node scripts/sagemaker-proxy.mjs > /tmp/proxy.log 2>&1 &
PROXY_PID=$!
echo "Proxy PID: $PROXY_PID"
sleep 2

echo ""
echo "=== All services started ==="
echo "  Backend:  http://localhost:8080 (PID $BACKEND_PID)"
echo "  Next.js:  http://127.0.0.1:3001 (PID $NEXT_PID)"
echo "  Proxy:    http://localhost:3000 (PID $PROXY_PID)"
echo ""
echo "Open PORTS tab → click globe for port 3000"
echo "Replace 'ports' with 'absports' in the URL"
echo ""

# Verify
curl -s -o /dev/null -w "Proxy health: status=%{http_code}\n" http://localhost:3000/absports/3000/login || echo "Proxy not ready yet"
