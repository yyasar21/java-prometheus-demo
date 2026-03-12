# java-prometheus-demo

Spring Boot 3 uygulaması — Actuator üzerinden Prometheus metrics expose eder.

## Stack

- Java 17 + Spring Boot 3.2
- Spring Actuator → `/actuator/prometheus`
- Micrometer (Prometheus registry)
- Prometheus 2.51
- Grafana 10.4 (opsiyonel)

## Custom Metrics

| Metric | Tip | Açıklama |
|--------|-----|----------|
| `orders_created_total` | Counter | Toplam oluşturulan sipariş |
| `orders_deleted_total` | Counter | Toplam silinen sipariş |
| `orders_active` | Gauge | Anlık aktif sipariş sayısı |
| `orders_processing_duration_seconds` | Timer | Sipariş işleme süresi (p50/p95/p99) |

Bunlara ek olarak Spring'in otomatik ürettiği JVM, HTTP, thread pool vb. metric'ler de gelir.

## Hızlı Başlangıç

### Docker Compose (önerilen)

```bash
git clone https://github.com/<you>/java-prometheus-demo
cd java-prometheus-demo

docker compose up --build
```

| Servis | URL |
|--------|-----|
| Java App | http://localhost:8080 |
| Prometheus metrics | http://localhost:8080/actuator/prometheus |
| Prometheus UI | http://localhost:9090 |
| Grafana | http://localhost:3000 (admin/admin) |

Grafana ayağa kalkarken **Prometheus datasource** ve **Java Prometheus Demo** dashboard'u otomatik yüklenir (`grafana/provisioning/`). Dashboard: **Java Prometheus Demo** klasörü altında, Sipariş / HTTP / JVM / Sistem panelleri içerir.

### Manuel (local Maven)

```bash
mvn spring-boot:run
curl http://localhost:8080/actuator/prometheus
```

## API Endpoints

```bash
# Tüm siparişleri listele
curl http://localhost:8080/api/orders

# Sipariş oluştur
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{"product": "widget", "quantity": 3, "price": 9.99}'

# Sipariş sil (id: oluşturulan siparişin id değeri)
curl -X DELETE http://localhost:8080/api/orders/{id}

# Ping
curl http://localhost:8080/api/orders/ping
```

## Prometheus'ta Sorgulama

```promql
# HTTP istek hızı (son 1 dakika)
rate(http_server_requests_seconds_count[1m])

# Sipariş oluşturma hızı
rate(orders_created_total[1m])

# Aktif sipariş sayısı
orders_active

# 95. persentil işleme süresi
histogram_quantile(0.95, rate(orders_processing_duration_seconds_bucket[5m]))
```

## Prometheus Scrape Config (standalone)

Eğer Prometheus ayrı bir host'taysa `prometheus/prometheus.yml` içindeki `targets` değerini güncelle:

```yaml
static_configs:
  - targets: ['<app-host-ip>:8080']
```
