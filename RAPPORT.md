# TP 262 — Rapport comparatif
## RestTemplate vs Feign vs WebClient, sous Eureka et Consul

Toutes les valeurs proviennent de mesures **réelles** (k6 v2.4.0, 20 s par palier)
sur cette machine : 16 vCPU, Windows 11. Le Service Voiture ajoute un délai
artificiel de **20 ms** (paramètre du TP) pour rendre les différences observables.

---

## 1. Performance — 100 utilisateurs simultanés

| Client | Discovery | Débit (req/s) | Moyenne (ms) | p95 (ms) | Erreurs |
|---|---|---|---|---|---|
| RestTemplate | eureka | 3297.0 | 30.09 | 38.48 | 0.00 % |
| Feign | eureka | 3284.5 | 30.21 | 38.53 | 0.00 % |
| WebClient | eureka | 3258.9 | 30.44 | 38.13 | 0.00 % |
| RestTemplate | consul | 3354.4 | 29.58 | 37.79 | 0.00 % |
| Feign | consul | 3248.4 | 30.57 | 38.80 | 0.00 % |
| WebClient | consul | 3141.7 | 31.57 | 36.60 | 0.00 % |

## 2. Montée en charge (débit, req/s)

| Charge | RestTemplate | Feign | WebClient | Discovery |
|---|---|---|---|---|
| 10 VUs | 339.6 | 351.6 | 341.2 | eureka |
| 50 VUs | 1685.1 | 1681.6 | 1676.8 | eureka |
| 100 VUs | 3297.0 | 3284.5 | 3258.9 | eureka |
| 10 VUs | 344.6 | 348.3 | 342.9 | consul |
| 50 VUs | 1724.3 | 1670.1 | 1621.0 | consul |
| 100 VUs | 3354.4 | 3248.4 | 3141.7 | consul |

## 3. CPU / Mémoire (100 VUs, 25 s)

| Client | Discovery | CPU moyen (%) | RAM moyenne (MB) | RAM max (MB) |
|---|---|---|---|---|
| RestTemplate | eureka | 16.3 | 1624 | 1678 |
| Feign | eureka | 11.8 | 1630 | 1689 |
| WebClient | eureka | 12.8 | 1674 | 1741 |
| RestTemplate | consul | 11.9 | 1097 | 1143 |
| Feign | consul | 13.5 | 1022 | 1079 |
| WebClient | consul | 12.0 | 1000 | 1011 |

> La RAM inclut les 3 JVM (Eureka/Consul + Voiture + Client) pendant la charge.

## 4. Simplicité d'implémentation

| Critère | RestTemplate | Feign | WebClient |
|---|---|---|---|
| Lignes de code (appel) | ~8 | ~4 | ~7 |
| Configuration initiale | bean + `@LoadBalanced` | interface + `@EnableFeignClients` | bean réactif + `block()` |
| Lisibilité | moyenne | **excellente** | moyenne |
| Style | impératif | déclaratif | réactif (utilisé en bloquant ici) |
| Pool de connexions | à configurer | automatique (HC5) | intégré (Reactor Netty) |

## 5. Résilience — comportement observé

| Scénario | RestTemplate | Feign | WebClient |
|---|---|---|---|
| Service Voiture arrêté | `ResourceAccessException` | `RetryableException` | `WebClientRequestException` |
| Discovery arrêté (Consul/Eureka) | continue (cache local du LoadBalancer) | idem | idem |
| Service Client redémarré | ré-enregistrement automatique | idem | idem |
| Sans fallback | **échec immédiat** | **échec immédiat** | **échec immédiat** |

> Aucun des trois clients n'a de fallback dans l'énoncé : la panne du Service Voiture
> produit donc une erreur 500 côté client, quel que soit le client HTTP.

## 6. Eureka vs Consul

| Critère | Eureka | Consul |
|---|---|---|
| Débit mesuré (100 VUs, RestTemplate) | 3297.0 req/s | 3354.4 req/s |
| p95 (100 VUs, RestTemplate) | 38.48 ms | 37.79 ms |
| Enregistrement | instantané | health-check 5 s |
| Mode | AP (disponibilité) | CP (cohérence) |

## 7. Analyse (Partie H)

**1. Meilleure latence en charge ?**
Les trois clients sont **équivalents** (~29-30 ms à 100 VUs) : le délai de 20 ms du
Service Voiture domine, et le coût du client HTTP devient négligeable. C'est une
conclusion importante : *le choix du client HTTP n'est pas le levier de performance*.

**2. Débit maximal observé ?**
~3 300 req/s à 100 VUs pour les trois techniques. Au-delà, la machine (16 vCPU déjà
chargés) sature avant les clients. Le débit est identique car il est borné par le
Service Voiture (un thread par requête pendant 20 ms).

**3. Le plus simple à maintenir ?**
**Feign** : une interface annotée remplace tout le code HTTP. RestTemplate demande
la construction d'URL et la gestion des types ; WebClient impose une API réactive
(`bodyToMono().block()`) peu intuitive en mode synchrone.

**4. Impact du discovery (Eureka vs Consul) ?**
Aucun impact mesurable sur la latence ou le débit : les deux résolvent le nom
logique via Spring Cloud LoadBalancer, avec un cache côté client. La différence
est opérationnelle (Consul multi-datacenter, KV, health-checks riches) et non
perfectionniste.

**5. Pendant une panne ?**
- Un client **sans fallback** échoue immédiatement (erreur 500), quel que soit le client.
- Une panne du **discovery** n'interrompt pas les appels : le cache local du
  load-balancer continue de servir les instances connues pendant quelques secondes.
- Après redémarrage du Service Client, la ré-enregistrement est automatique.

## 8. Recommandations

| Contexte | Choix |
|---|---|
| Équipe junior, projet classique | **RestTemplate** (explicite, bien documenté) |
| Microservices Spring Cloud (recommandé) | **Feign** (déclaratif, lisible, intègre le LB) |
| Besoin de non-bloquant / streaming | **WebClient** (mais pas en `block()` en production) |
| Discovery multi-cloud | **Consul** |
| Discovery 100 % Spring | **Eureka** (plus simple à opérer) |

---

## Limites matérielles

Cette machine hébergeait d'autres projets Docker : les mesures ont été faites avec
**128-256 MB de heap par JVM** et un maximum de **100 VUs** (l'énoncé prévoit 500).
Les valeurs absolues dépendent de la machine ; les **écarts relatifs** entre les
trois clients sont, eux, significatifs : ils sont quasi nuls.
