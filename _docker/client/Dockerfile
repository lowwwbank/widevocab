ARG NODE_VERSION=22


FROM node:${NODE_VERSION}-alpine AS base
WORKDIR /app
RUN apk add --no-cache libc6-compat
ENV NODE_OPTIONS="--max-old-space-size=4096"

FROM base AS builder
COPY ../../app/package.json ./
RUN yarn install
COPY ../../app/ ./
ENV NODE_ENV=production
RUN yarn build
CMD ["yarn", "preview"]

FROM base AS runner
COPY --from=builder /app/dist ./dist
COPY --from=builder /app/package.json ./
#COPY ../../app/ ./
RUN yarn global add serve
CMD ["serve", "-s", "dist", "-l", "3000"]


