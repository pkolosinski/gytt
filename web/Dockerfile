FROM node:24-alpine AS build
RUN corepack enable
WORKDIR /repo
COPY contracts/openapi.yaml ./contracts/openapi.yaml
COPY web/package.json web/pnpm-lock.yaml* ./web/
RUN pnpm --dir web install --frozen-lockfile || pnpm --dir web install
COPY web ./web
RUN pnpm --dir web codegen && pnpm --dir web build

FROM nginx:1.27-alpine
COPY web/nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=build /repo/web/dist /usr/share/nginx/html
EXPOSE 80
