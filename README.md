# Smart Camping Planner (architecture SOA)

Mini-projet du module Architecture SOA (DSI3, ISET Charguia).

L'application aide à préparer une sortie camping. Plusieurs services communiquent entre eux à travers un bus ESB.

## Services
| Dossier | Rôle | Technologie |
|---|---|---|
| `camping-soap-service` | Service SOAP | Java, JAX-WS |
| `camping-rest-service` | Service REST | Node.js, Express |
| `CampingEquipement` | Gestion de l'équipement | Spring Boot, H2 |
| `camping-esb` | Orchestration + météo (API Open-Meteo) | Mule ESB |
| `camping-consumer` | Client qui consomme les services | |

Les fichiers `test Postman ...` contiennent les requêtes de test. La présentation se trouve dans `Presentation_SOA_Smart_Camping_Planner.pptx`.
