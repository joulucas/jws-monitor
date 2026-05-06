# Clear Docker.sh
#!/bin/bash

echo "Limpando Docker..."

docker compose down -v
docker system prune -af
docker volumes prune -f

echo "Docker Limpo!"