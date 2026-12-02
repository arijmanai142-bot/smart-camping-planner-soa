# Service RESTful « Activités locales » — Smart Camping Planner

Node.js + Express, JSON. Port 3001 (modifiable avec la variable `PORT`).
Les données sont dans `data/activities.json` (20 activités d'exemple, 5 régions) ; les prix sont fictifs, à adapter.

## Lancement
```
npm install
npm start
```
Tests de la logique : `npm test`

## Ressources
| Méthode | URL | Rôle | Réponses |
|---|---|---|---|
| GET | /activities | Liste filtrable | 200 `{count, activities}`, 400 si filtre invalide |
| GET | /activities/{id} | Une activité | 200, 404 |
| POST | /activities | Ajouter | 201, 400 |
| PUT | /activities/{id} | Modifier | 200, 400, 404 |
| DELETE | /activities/{id} | Supprimer | 204, 404 |
| GET | /regions | Régions disponibles | 200 |

Filtres de `GET /activities` : `region`, `categorie`, `meteo`, `difficulte`, `prixMax`.
- `meteo` : `ensoleille`, `nuageux`, `pluvieux`, `venteux` (l'ESB convertit les données d'Open-Meteo vers ces valeurs)
- `categorie` : `randonnee`, `plage`, `sport`, `culture`, `gastronomie`, `detente`
- `difficulte` : `facile`, `moyenne`, `difficile`

## Exemples (Postman)
- `GET http://localhost:3001/activities?region=Tabarka&meteo=pluvieux`
- `GET http://localhost:3001/activities/5`
- `POST http://localhost:3001/activities` (Body > raw > JSON) :
```json
{
  "nom": "Visite du souk",
  "categorie": "culture",
  "region": "Bizerte",
  "description": "Balade dans le souk couvert",
  "dureeHeures": 2,
  "difficulte": "facile",
  "prixTnd": 0,
  "meteoAdaptee": ["ensoleille", "nuageux", "pluvieux", "venteux"]
}
```
