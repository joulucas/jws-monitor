# 🔐 JWS Monitor

> Monitoramento e Validação de Assinaturas Digitais baseadas em JSON Web Signature (JWS)

**Stack:** Java 17 · Spring Boot 3.2.3 · Docker · Prometheus · Grafana

---

## 📋 Sumário

1. [Visão Geral](#visão-geral)
2. [Pré-requisitos](#pré-requisitos)
3. [Como Usar](#como-usar)
4. [Telas do Sistema](#telas-do-sistema)
5. [API REST](#api-rest)
6. [Prometheus](#prometheus)
7. [Grafana](#grafana)
8. [Docker — Referência](#docker--referência)
9. [Solução de Problemas](#solução-de-problemas)
10. [Git](#git)

---

## Visão Geral

O JWS Monitor é um sistema completo de monitoramento e validação de assinaturas digitais JWS. Permite validar tokens em tempo real, gerar tokens de teste, emitir certificados digitais e monitorar métricas via Prometheus e Grafana.

### Tecnologias

| Camada | Tecnologia |
|---|---|
| Backend | Java 17 + Spring Boot 3.2.3 |
| Criptografia | Nimbus JOSE+JWT |
| Métricas | Spring Boot Actuator + Micrometer |
| Frontend | Thymeleaf + Chart.js |
| Banco | H2 (em memória) |
| Observabilidade | Prometheus + Grafana |
| Infraestrutura | Docker + Docker Compose |

### Estrutura do Projeto

```
jws-monitor/
├── src/main/java/com/joubert/jwsmonitor/
│   ├── controller/    → DashboardController, JwsValidationController
│   ├── service/       → JwsValidationService, JwsGeneratorService, KeyManagementService
│   ├── model/         → ValidationEvent, ValidationRequest, ValidationResponse
│   └── metrics/       → JwsMetricsService
├── src/main/resources/templates/
│   └── dashboard.html, validar.html, gerar.html, certificados.html
├── docker/
│   ├── prometheus/prometheus.yml
│   └── grafana/
│       ├── provisioning/datasources/datasource.yml
│       ├── provisioning/dashboards/dashboard.yml
│       └── dashboards/jws-monitor.json
├── Dockerfile
├── docker-compose.yml
├── startDocker.sh
├── restartDocker.sh
└── clearDocker.sh
```

---

## Pré-requisitos

### Instalar Java 17 e Maven (Arch Linux)

```bash
sudo pacman -S jdk17-openjdk maven
```

### Instalar Docker (Arch Linux)

```bash
sudo pacman -S docker docker-compose
sudo systemctl start docker
sudo systemctl enable docker
sudo usermod -aG docker $USER
newgrp docker

# Testar
docker run hello-world
```

### Permissões dos scripts

```bash
chmod +x startDocker.sh restartDocker.sh clearDocker.sh
```

---

## Como Usar

### Subir com Docker (recomendado)

```bash
./startDocker.sh
```

Após subir, acesse:

| Serviço | URL | Login |
|---|---|---|
| JWS Monitor | http://localhost:8080 | — |
| Prometheus | http://localhost:9090 | — |
| Grafana | http://localhost:3000 | admin / jws2025 |
| H2 Console | http://localhost:8080/h2-console | — |
| Actuator | http://localhost:8080/actuator | — |

### Subir apenas o Spring Boot (sem Docker)

```bash
mvn spring-boot:run
```

### Scripts utilitários

```bash
# Sobe tudo em background
./startDocker.sh

# Para e reinicia sem rebuild (rápido)
./restartDocker.sh

# Forçar rebuild após mudar código Java
docker compose up --build -d

# Limpa tudo (containers, volumes, imagens)
./clearDocker.sh
```

---

## Telas do Sistema

### Dashboard (`/`)
Métricas em tempo real com atualização automática a cada 15s:
- Total de validações, válidas, inválidas e tempo médio
- Gráficos por algoritmo e por status
- Tabela com os últimos 20 eventos

### Validar JWS (`/validar`)
Valide tokens sem precisar do Postman:
- Botões de atalho para carregar tokens RS256, ES256 ou adulterado
- Resultado com status, algoritmo, tempo e payload decodificado
- Anatomia colorida do token (header, payload, assinatura)
- Histórico local da sessão

### Gerar Token (`/gerar`)
Gere tokens com payload customizável:
- Escolha o algoritmo: RS256, ES256, RS512 ou adulterado
- Claims dinâmicos com presets (Usuário, Admin, API Service)
- Preview do JSON em tempo real
- Botão para copiar ou validar diretamente

### Certificados (`/certificados`)
Gere certificados com dados reais do sistema:
- **Validação** — confirma token JWS verificado
- **Chave Pública** — documenta a chave RSA/EC
- **Auditoria** — resumo das validações realizadas
- Botão imprimir para salvar como PDF

---

## API REST

### `POST /api/validate` — Validar token JWS

```bash
curl -X POST http://localhost:8080/api/validate \
  -H "Content-Type: application/json" \
  -d '{"jwsToken":"eyJhbGciOiJSUzI1NiJ9..."}'
```

Resposta:
```json
{
  "valid": true,
  "algorithm": "RS256",
  "status": "VALID",
  "processingTimeMs": 5,
  "payload": "{\"sub\":\"user-1\"}"
}
```

### `POST /api/test/generate` — Gerar token RS256 válido

```bash
curl -X POST http://localhost:8080/api/test/generate \
  -H "Content-Type: application/json" -d '{}'
```

### `POST /api/test/generate/ec` — Gerar token ES256 válido

```bash
curl -X POST http://localhost:8080/api/test/generate/ec \
  -H "Content-Type: application/json" -d '{}'
```

### `POST /api/test/generate/invalid` — Gerar token adulterado

```bash
curl -X POST http://localhost:8080/api/test/generate/invalid \
  -H "Content-Type: application/json"
```

### Endpoints do Actuator

| Endpoint | Descrição |
|---|---|
| `GET /actuator/health` | Status da aplicação |
| `GET /actuator/metrics` | Lista de todas as métricas |
| `GET /actuator/metrics/jws.validations.total` | Total de validações |
| `GET /actuator/metrics/jws.validations.valid` | Total de válidas |
| `GET /actuator/metrics/jws.validation.time` | Latência (P50, P95, P99) |
| `GET /actuator/prometheus` | Métricas no formato Prometheus |

---

## Prometheus

Acesse http://localhost:9090 e use as queries abaixo:

### Contadores

```promql
# Total de validações
jws_validations_total

# Apenas válidas
jws_validations_valid_total

# Apenas inválidas
jws_validations_invalid_total
```

### Taxas

```promql
# Taxa de sucesso em %
rate(jws_validations_valid_total[1m]) / rate(jws_validations_total[1m]) * 100

# Validações por segundo
rate(jws_validations_total[1m])
```

### Latência

```promql
# Tempo médio (ms)
rate(jws_validation_time_seconds_sum[1m]) / rate(jws_validation_time_seconds_count[1m]) * 1000

# Percentil 95
histogram_quantile(0.95, rate(jws_validation_time_seconds_bucket[5m])) * 1000

# Percentil 99
histogram_quantile(0.99, rate(jws_validation_time_seconds_bucket[5m])) * 1000
```

### Por algoritmo

```promql
jws_validations_by_algorithm_total
```

---

## Grafana

### Acesso inicial

1. Acesse http://localhost:3000
2. Login: `admin` / `jws2025`
3. Vá em **Dashboards** no menu lateral
4. O dashboard **JWS Monitor** já estará disponível

### Importar dashboard manualmente

1. Menu lateral → **Dashboards** → **Import**
2. Clique em **Upload dashboard JSON file**
3. Selecione `docker/grafana/dashboards/jws-monitor.json`
4. Selecione o datasource **Prometheus**
5. Clique em **Import**

### Configurar datasource manualmente

1. Menu lateral → **Connections** → **Data Sources**
2. Clique em **Add data source** → **Prometheus**
3. URL: `http://prometheus:9090` ⚠️ não use `localhost`
4. Clique em **Save & Test**

### Criar alertas

1. Abra o painel **Assinaturas Inválidas**
2. Clique em **Edit** → **Alert** → **Create alert rule**
3. Condição: `jws_validations_invalid_total > 10`
4. Configure o canal (e-mail, Slack, etc.)
5. Salve a regra

---

## Docker — Referência

```bash
# Subir tudo com rebuild
docker compose up --build -d

# Subir sem rebuild (mais rápido)
docker compose up -d

# Ver status
docker compose ps

# Logs da aplicação
docker compose logs -f jws-monitor

# Logs do Prometheus
docker compose logs -f prometheus

# Logs do Grafana
docker compose logs -f grafana

# Parar tudo
docker compose down

# Parar e apagar volumes (reseta métricas)
docker compose down -v

# Limpar cache de build
docker builder prune -af

# Entrar no container
docker compose exec jws-monitor sh

# Ver uso de recursos
docker stats
```

---

## Solução de Problemas

### Permissão negada no Docker

```bash
sudo usermod -aG docker $USER
newgrp docker

# Se ainda falhar
sudo chmod 666 /var/run/docker.sock
```

### Grafana não conecta no Prometheus

```
✅ Correto:  http://prometheus:9090
❌ Errado:   http://localhost:9090
```

### Prometheus com erro de YAML

```bash
cat > docker/prometheus/prometheus.yml << 'EOF'
global:
  scrape_interval: 15s
  evaluation_interval: 15s

scrape_configs:
  - job_name: jws-monitor
    metrics_path: /actuator/prometheus
    static_configs:
      - targets:
          - jws-monitor:8080

  - job_name: prometheus
    static_configs:
      - targets:
          - localhost:9090
EOF
```

### ClassNotFoundException no Docker

```xml
<!-- pom.xml -->
<build>
  <finalName>jws-monitor</finalName>
</build>
```

```dockerfile
# Dockerfile
COPY --from=builder /app/target/jws-monitor.jar app.jar
```

### Container em Restarting

```bash
docker compose logs -f <nome-do-servico>
```

### Dois DashboardController em conflito

Apague o arquivo `DashboardController_old.java` do pacote `controller`.

### Arch Linux travou com Docker rodando

```bash
docker compose kill
docker compose down
# Se o sistema travar: segure o botão power por 5s
# Após reiniciar:
./startDocker.sh
```

---

## Git

### .gitignore recomendado

```gitignore
target/
*.class
*.jar
.idea/
*.iml
.vscode/
.DS_Store
```

### Remover `target/` do rastreamento

```bash
git rm -r --cached target/
git add .gitignore
git commit -m "chore: adiciona gitignore e remove target"
```

---

## Referências

- [RFC 7515 — JSON Web Signature](https://datatracker.ietf.org/doc/html/rfc7515)
- [RFC 7518 — JSON Web Algorithms](https://datatracker.ietf.org/doc/html/rfc7518)
- [Spring Boot Docs](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- [Micrometer](https://micrometer.io/docs)
- [Nimbus JOSE+JWT](https://connect2id.com/products/nimbus-jose-jwt)
- [Prometheus](https://prometheus.io/docs/)
- [Grafana](https://grafana.com/docs/)
- [Docker Compose](https://docs.docker.com/compose/)