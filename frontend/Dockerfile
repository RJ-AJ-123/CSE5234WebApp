# Local image: builds the React app and serves it with nginx, which also proxies /api/*
# to the backend services (the role API Gateway plays in AWS). Used by the root compose.yaml.
FROM node:24-alpine AS build
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY . .
ENV VITE_API_URL=/api
RUN npm run build

FROM nginx:1.29-alpine
COPY nginx.local.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html
