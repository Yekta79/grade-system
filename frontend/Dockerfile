# ---------- 构建阶段 ----------
FROM node:22-alpine AS builder
WORKDIR /build
COPY package*.json ./
RUN npm install --registry=https://registry.npmmirror.com
COPY . .
RUN npm run build

# ---------- 运行阶段：Nginx 托管静态资源并反向代理后端 ----------
FROM nginx:1.27-alpine
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY --from=builder /build/dist /usr/share/nginx/html
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
