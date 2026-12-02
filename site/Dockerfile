# bastareels.com — static marketing site. Build context: this folder (site/).
# Stage 1 renders the HTML with Node (no dependencies); stage 2 serves it with
# an unprivileged nginx (non-root, port 8080).
FROM node:22-alpine AS builder
WORKDIR /app
COPY src ./src
COPY static ./static
# All optional. Empty values simply omit the analytics script / meta tags.
ARG UMAMI_SRC=""
ARG UMAMI_ID=""
ARG GOOGLE_SITE_VERIFICATION=""
ARG BING_SITE_VERIFICATION=""
RUN UMAMI_SRC="$UMAMI_SRC" UMAMI_ID="$UMAMI_ID" \
    GOOGLE_SITE_VERIFICATION="$GOOGLE_SITE_VERIFICATION" \
    BING_SITE_VERIFICATION="$BING_SITE_VERIFICATION" \
    node src/build.mjs

FROM nginxinc/nginx-unprivileged:1.27-alpine AS runner
COPY deploy/nginx.conf /etc/nginx/conf.d/default.conf
COPY deploy/security-headers.conf /etc/nginx/conf.d/security-headers.inc
COPY --from=builder /app/dist /usr/share/nginx/html
EXPOSE 8080
HEALTHCHECK --interval=30s --timeout=3s --start-period=10s --retries=3 \
  CMD wget -q -O /dev/null http://127.0.0.1:8080/healthz || exit 1
