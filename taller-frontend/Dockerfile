# ==============================================================================
# Dockerfile Multi-Stage para Angular 19/20 + Nginx - UTP Semana 17
# ==============================================================================

# Etapa 1: Compilación de la SPA con Node 20
FROM node:20-alpine AS build
WORKDIR /app

# Instalar dependencias
COPY package*.json ./
RUN npm ci

# Copiar código fuente y compilar bundle para producción
COPY . .
RUN npm run build

# Etapa 2: Servidor web ultraligero Nginx Alpine
FROM nginx:alpine
WORKDIR /usr/share/nginx/html

# Limpiar archivos por defecto y copiar configuración personalizada
RUN rm -rf ./*
COPY nginx.conf /etc/nginx/conf.d/default.conf

# Copiar bundle compilado de Angular
COPY --from=build /app/dist/taller-frontend/browser .

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
