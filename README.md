# TP 262 — Clients synchrones : RestTemplate vs Feign vs WebClient
### Découverte de services avec Eureka puis Consul

Le rapport comparatif complet (perf, CPU/RAM, résilience, analyse) est dans
[RAPPORT.md](./RAPPORT.md).

Les 3 clients appellent **le même** endpoint : `http://SERVICE-VOITURE/api/cars/byClient/{id}`.

---

## 1. Eureka : les deux services enregistres

<p align="center">
  <img src="docs/screenshots/01-eureka-dashboard.png" alt="Dashboard Eureka" width="100%">
</p>

<p align="center">
  <img src="docs/screenshots/02-eureka-instances.png" alt="SERVICE-CLIENT et SERVICE-VOITURE en UP" width="100%">
</p>

<p align="center">
  <img src="docs/screenshots/08-eureka-api-rest.png" alt="Appel RestTemplate via le nom logique" width="100%">
</p>

---

## 2. Consul : migration effectuee

<p align="center">
  <img src="docs/screenshots/03-consul-services.png" alt="Consul UI - 3 services" width="100%">
</p>

<p align="center">
  <img src="docs/screenshots/04-consul-instance-voiture.png" alt="SERVICE-VOITURE en passing" width="100%">
</p>

---

## 3. Les 3 clients synchrones

<p align="center">
  <img src="docs/screenshots/05-api-rest.png" alt="Endpoint /car/rest" width="100%">
</p>

<p align="center">
  <img src="docs/screenshots/06-api-feign.png" alt="Endpoint /car/feign" width="100%">
</p>

<p align="center">
  <img src="docs/screenshots/07-api-webclient.png" alt="Endpoint /car/webclient" width="100%">
</p>

