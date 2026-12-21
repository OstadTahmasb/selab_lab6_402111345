FROM nginx:1.29-alpine
COPY nginx/nginx.conf /etc/nginx/nginx.conf
COPY frontend /srv/frontend
USER nginx
EXPOSE 8080
ENTRYPOINT ["nginx", "-g", "daemon off;"]
