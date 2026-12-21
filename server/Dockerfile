# ==============================================================================
# SWITCH UNIVERSAL CORE — DOCKERFILE
# Multi-stage production container
# © 2026 Switch Universal Connect Integrated (Pty) Ltd
# ==============================================================================

FROM node:22-alpine AS builder

WORKDIR /app
COPY package*.json tsconfig.json ./
RUN npm ci

COPY src ./src
RUN npm run build

# --- Production Image ---
FROM node:22-alpine AS runner

WORKDIR /app
ENV NODE_ENV=production
ENV PORT=8080
ENV HOST=0.0.0.0

COPY package*.json ./
RUN npm ci --omit=dev

COPY --from=builder /app/dist ./dist
COPY src/db/migrations ./src/db/migrations

EXPOSE 8080
USER node

CMD ["node", "dist/server.js"]
