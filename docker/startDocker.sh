# startDocker.sh
docker compose up --build -d 

echo ""
echo "serviços no ar:"
docker compose ps
echo ""
echo " Acesse:"
echo "  APP:        http://localhost:8080"
echo "  Prometheus: http://locahost:9090"
echo "  Grafana:    http://localhost:3000 (admin/jws2025)"     