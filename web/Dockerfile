FROM node:20-alpine

WORKDIR /app

COPY web/package*.json ./
RUN npm ci --omit=dev

COPY web/ ./

# Si existe un APK compilado en el repositorio, incluirlo para /api/download/apk
COPY .build-outputs/*.apk ./public/downloads/ 2>/dev/null || true

ENV NODE_ENV=production
ENV PORT=8080

EXPOSE 8080

HEALTHCHECK --interval=30s --timeout=5s --start-period=10s --retries=3 \
  CMD wget -qO- http://127.0.0.1:${PORT}/api/health >/dev/null || exit 1

CMD ["npm", "start"]
