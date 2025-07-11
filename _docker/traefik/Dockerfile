FROM traefik:latest

# Копируем динамические конфиги и сертификаты внутрь контейнера
COPY ./dynamic/ /etc/traefik/dynamic/
COPY ./certs/ /etc/traefik/certs/

ENTRYPOINT ["/entrypoint.sh"]