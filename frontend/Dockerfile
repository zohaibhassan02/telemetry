# syntax=docker/dockerfile:1

# ---------------------------------------------------------------------------
# Stage 1 — build the static SPA bundle with Vite.
# ---------------------------------------------------------------------------
FROM node:20-alpine AS build
WORKDIR /app

# Install from the lockfile first so this layer caches on package.json changes
# only, not on every source edit. `npm ci` is exact + reproducible.
COPY package.json package-lock.json ./
RUN npm ci

# Type-check + bundle (`tsc -b && vite build`) -> /app/dist.
COPY . .
RUN npm run build

# ---------------------------------------------------------------------------
# Stage 2 — serve the static bundle with nginx, reverse-proxying /api to the
# backend so the browser only ever talks to one origin (matches the app's
# hardcoded `/api` Axios base URL).
# ---------------------------------------------------------------------------
FROM nginx:1.27-alpine AS runtime

# Replace the default site with our SPA + API-proxy config.
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html

EXPOSE 80

# Probe over IPv4 explicitly: nginx listens on `listen 80;` (v4 only) and
# busybox's wget would otherwise resolve `localhost` to ::1 and get refused.
HEALTHCHECK --interval=15s --timeout=5s --start-period=10s --retries=5 \
  CMD wget -qO- http://127.0.0.1:80/ >/dev/null 2>&1 || exit 1

# nginx:alpine already runs CMD ["nginx", "-g", "daemon off;"].
