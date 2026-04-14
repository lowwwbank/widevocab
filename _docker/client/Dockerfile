ARG NODE_VERSION=22


FROM node:${NODE_VERSION}-alpine AS base
WORKDIR /app
RUN apk add --no-cache libc6-compat
ENV NODE_OPTIONS="--max-old-space-size=4096"

FROM base AS builder
COPY app/package.json ./
RUN yarn install
COPY app/ ./
ENV NODE_ENV=production
RUN yarn build

FROM nginx:alpine AS runner
COPY --from=builder /app/dist /usr/share/nginx/html
COPY _docker/client/nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 3000
CMD ["nginx", "-g", "daemon off;"]
