# Activité pratique N°2 : architecture micro-services de facturation

Yahya CHAKIRI, Master II-BDCC, ENSET Mohammedia

Application qui gère des factures contenant des produits et appartenant à un client, avec un agent AI connecté aux micro-services par MCP.

```text
Angular (4200) ---> gateway-service (8888) --+--> customer-service  (8081) <--+
                                             +--> inventory-service (8082) <--+-- Feign -- billing-service
                                             +--> billing-service   (8083)
Telegram, Discord --------------------------+|
                                            vv
                                     ai-agent-service (8084) -- MCP --> customer, inventory, billing

discovery-service (8761) : annuaire Eureka
config-service    (9999) : lit le dossier config-repo de ce dépôt GitHub
```

| Étape demandée | Code |
|---|---|
| 1. Clients | `customer-service` |
| 2. Produits | `inventory-service` |
| 3. Gateway | `gateway-service` |
| 4. Routes statiques | `config-repo/gateway-service-static.yml` (profil `static`) |
| 5. Annuaire Eureka | `discovery-service` |
| 6. Routes dynamiques | `config-repo/gateway-service.yml` (par défaut) |
| 7. Facturation avec OpenFeign | `billing-service` |
| 8. Service de configuration | `config-service` et `config-repo` |
| 9. Agent AI et MCP | `ai-agent-service`, et les classes `mcp/*Tools.java` des trois services |
| 10. Clients Telegram et Discord | `ai-agent-service`, dossier `bots` |
| 11. Client Angular | `angular-client` |

Technologies : Java 21, Spring Boot 3.5, Spring Cloud 2025.0, Spring AI 1.1, Angular 21.

## Lancer les services

Il faut Java 21 et Maven. Lancer chaque commande dans son propre terminal, dans cet ordre, en attendant que chaque service ait démarré :

```bash
mvn -pl discovery-service spring-boot:run
mvn -pl config-service spring-boot:run
mvn -pl customer-service spring-boot:run
mvn -pl inventory-service spring-boot:run
mvn -pl billing-service spring-boot:run
mvn -pl gateway-service spring-boot:run
```

`config-service` lit sa configuration sur GitHub. Pour utiliser le dossier local `config-repo` :

```bash
mvn -pl config-service spring-boot:run -Dspring-boot.run.profiles=native
```

Pour utiliser les routes statiques de la gateway :

```bash
mvn -pl gateway-service spring-boot:run -Dspring-boot.run.profiles=static
```

## Essayer

```bash
curl http://localhost:8888/customer-service/api/customers
curl http://localhost:8888/inventory-service/api/products
curl -X POST http://localhost:8888/billing-service/api/bills -H "Content-Type: application/json" \
  -d '{"customerId": 1, "items": [{"productId": "ID_DU_PRODUIT", "quantity": 2}]}'
curl http://localhost:8888/billing-service/api/bills/1
```

L'annuaire est visible sur http://localhost:8761. Une route dynamique n'est disponible que lorsque le service est inscrit dans Eureka, ce qui peut prendre une minute.

## Agent AI

Les trois micro-services doivent être démarrés avant l'agent, qui lit leurs outils MCP au démarrage. Il faut une clé OpenAI :

```bash
export OPENAI_API_KEY=...
mvn -pl ai-agent-service spring-boot:run

curl -X POST http://localhost:8888/ai-agent-service/api/chat -H "Content-Type: application/json" \
  -d '{"conversationId": "test", "message": "Quels sont les produits en stock ?"}'
```

Chaque bot est activé si son jeton est défini avant de lancer l'agent :

- **Telegram** : créer le bot avec @BotFather, puis `export TELEGRAM_BOT_TOKEN=...`
- **Discord** : créer l'application sur https://discord.com/developers, activer « Message Content Intent », puis `export DISCORD_BOT_TOKEN=...`. Le bot répond aux messages privés et, dans un salon, quand on le mentionne.

Les clés et les jetons ne doivent jamais être ajoutés dans Git. Toute personne qui écrit à un bot peut lire et créer des données : c'est une démonstration, sans authentification.

## Client Angular

```bash
cd angular-client
npm install
npm start
```

Ouvrir http://localhost:4200.

## Tests

```bash
mvn test
```
