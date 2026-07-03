#!/bin/bash
# Ubuntu 22.04 VPS — one-time setup + deploy
# Usage: curl -sSL <raw-url> | bash   OR   bash scripts/vps-deploy.sh

set -euo pipefail

REPO_URL="${REPO_URL:-https://github.com/vik-1023/Multi-Business-AI-Review-Reply-Platform.git}"
APP_DIR="${APP_DIR:-$HOME/review-reply-platform}"

echo "==> Installing Docker (if needed)..."
if ! command -v docker &>/dev/null; then
  sudo apt-get update -y
  sudo apt-get install -y ca-certificates curl git
  curl -fsSL https://get.docker.com | sudo sh
  sudo usermod -aG docker "$USER" || true
  echo "Docker installed. You may need to log out and back in for group changes."
fi

echo "==> Cloning or updating repo..."
if [ -d "$APP_DIR/.git" ]; then
  cd "$APP_DIR"
  git pull origin master || git pull origin main
else
  git clone "$REPO_URL" "$APP_DIR"
  cd "$APP_DIR"
fi

if [ ! -f .env ]; then
  echo "==> Creating .env from template..."
  cp .env.example .env
  echo ""
  echo "IMPORTANT: Edit .env before starting:"
  echo "  nano .env"
  echo "  Set GROQ_API_KEY=gsk_your_new_key"
  echo "  Set JWT_SECRET to a long random string (64+ chars)"
  echo ""
  read -r -p "Press Enter after you have edited .env..." _
fi

echo "==> Opening firewall ports (optional)..."
if command -v ufw &>/dev/null; then
  sudo ufw allow 22/tcp || true
  sudo ufw allow 3000/tcp || true
  sudo ufw allow 2000/tcp || true
fi

echo "==> Building and starting stack (this may take 15-20 min first time)..."
docker compose up --build -d

echo ""
echo "==> Done! Access:"
echo "  Frontend:  http://$(curl -s ifconfig.me 2>/dev/null || echo YOUR_SERVER_IP):3000"
echo "  API:       http://$(curl -s ifconfig.me 2>/dev/null || echo YOUR_SERVER_IP):2000"
echo "  Login:     superadmin / Admin@123  (change in production!)"
echo ""
docker compose ps
