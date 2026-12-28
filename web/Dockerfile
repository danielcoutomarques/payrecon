# Etapa 1: build do Angular com Node 22.
FROM node:22-alpine AS build
WORKDIR /app

COPY package.json package-lock.json ./
RUN npm ci

COPY . .
# O Angular 17+ escreve em dist/<projeto>/browser. O if normaliza o diretorio
# para dist/site nas duas configuracoes possiveis, sem quebrar o COPY final.
RUN npm run build && if [ -d dist/web/browser ]; then mv dist/web/browser dist/site; else mv dist/web dist/site; fi

# Etapa 2: nginx serve os arquivos estaticos e faz proxy de /api.
FROM nginx:1.27-alpine
COPY --from=build /app/dist/site /usr/share/nginx/html
COPY nginx.conf /etc/nginx/conf.d/default.conf
EXPOSE 80
