# Guía de Publicación Gratuita — ANIMEVERSE Web (`animeverse.com.ar`)

Este documento explica cómo publicar **ANIMEVERSE** (`/web`) en Internet **gratis**, con SSL/HTTPS automático, descarga del APK Android y dominio personalizado **`animeverse.com.ar`**, compartiendo la misma base de datos Firestore y Firebase Auth que la app Android.

---

## 1. Arquitectura compartida Web + Android
- **Firebase Project ID**: `gen-lang-client-0744388091`
- **Firestore Database ID**: `ai-studio-android-animever-d9450649-efb0-468c-b7da-dab0969ffa0a`
- **Autenticación**: Firebase Auth (Google Sign-In + Email/Contraseña)
- **Servidores Inteligentes**:
  - `⚡ ZEUS`: estándar adaptativo para todos los usuarios.
  - `🌑 DARK`: alternativo con cambio automático ante fallos.
  - `👑 OMEGA 🔒`: exclusivo para miembros **AnimeVerse Plus ($2.000 ARS/mes)**, verificado en `/api/sources/resolve` y `firestore.rules`.
- **Descarga del APK**: `/descargar-apk` y `/api/download/apk` (sirve `APK_DOWNLOAD_URL`, `web/public/downloads/animeverse.apk` o `.build-outputs/app-debug.apk`).

---

## 2. Opción A (Recomendada, 100% gratis y sin tarjeta): Render Free Web Service
1. Subí el proyecto completo a un repositorio en **GitHub**.
2. Creá una cuenta gratuita en **render.com** y elegí **New + -> Web Service** (o **Blueprint** usando `web/render.yaml`).
3. Configurá:
   - **Root Directory**: `web`
   - **Build Command**: `npm install --omit=dev`
   - **Start Command**: `npm start`
   - **Plan**: `Free`
4. Variables de entorno opcionales:
   - `NODE_ENV=production`
   - `CANONICAL_DOMAIN=animeverse.com.ar`
   - `ENFORCE_CANONICAL_HOST=false` (ponelo en `true` recién cuando conectes tu dominio propio)
   - `APK_DOWNLOAD_URL=https://tu-link-o-release-github/animeverse.apk` (opcional si el APK no está en `.build-outputs/app-debug.apk`)
5. Al finalizar el deploy te da una URL HTTPS gratuita (ej. `https://animeverse-web.onrender.com`).

---

## 3. Opción B (Alternativa gratuita con Docker): Koyeb o Fly.io
Usando el archivo `web/Dockerfile` desde la raíz del repo:
- **Koyeb** (capa gratuita): conectás tu GitHub, elegís **Dockerfile -> `web/Dockerfile`**, puerto `8080`, ruta de salud `/api/health`.
- **Firebase Hosting + Cloud Run** (`firebase.json` incluido en la raíz):
  ```bash
  firebase deploy --only hosting,firestore:rules
  ```

---

## 4. Conectar tu dominio `animeverse.com.ar` (NIC.ar / Cloudflare) y Firebase Auth
1. En Render/Koyeb agregá el dominio personalizado **`animeverse.com.ar`** y **`www.animeverse.com.ar`** (te generan HTTPS gratis automático con Let's Encrypt).
2. En el panel DNS de tu dominio (NIC.ar o Cloudflare):
   - **`A` / `ALIAS` `@`**: valor que te indique Render/Koyeb.
   - **`CNAME` `www`**: subdominio `.onrender.com` o `animeverse.com.ar`.
3. **IMPORTANTE — Firebase Auth Authorized Domains**:
   Entrá a **Firebase Console -> Authentication -> Settings -> Authorized domains** y agregá tu dominio gratuito (ej. `animeverse-web.onrender.com`) y `animeverse.com.ar` + `www.animeverse.com.ar` para que funcione "Continuar con Google".
