// Service RESTful « Activités locales » — Smart Camping Planner (Node.js + Express)
const express = require('express');
const path = require('path');
const { Store, ValidationError, METEO, CATEGORIES } = require('./store');

const PORT = process.env.PORT || 3001;
const store = new Store(path.join(__dirname, '..', 'data', 'activities.json'));

const app = express();
app.use(express.json());


app.use((req, res, next) => {
  res.set('Access-Control-Allow-Origin', '*');
  res.set('Access-Control-Allow-Methods', 'GET,POST,PUT,DELETE,OPTIONS');
  res.set('Access-Control-Allow-Headers', 'Content-Type');
  if (req.method === 'OPTIONS') return res.sendStatus(204);
  next();
});


app.get('/activities', (req, res) => {
  if (req.query.meteo && !METEO.includes(String(req.query.meteo).toLowerCase())) {
    return res.status(400).json({ message: 'meteo : une valeur parmi ' + METEO.join(', ') });
  }
  if (req.query.prixMax !== undefined && req.query.prixMax !== '' && Number.isNaN(Number(req.query.prixMax))) {
    return res.status(400).json({ message: 'prixMax : nombre attendu' });
  }
  const activities = store.list(req.query);
  res.json({ count: activities.length, activities });
});


app.get('/activities/:id', (req, res) => {
  const a = store.get(Number(req.params.id));
  if (!a) return res.status(404).json({ message: 'Activité introuvable' });
  res.json(a);
});


app.get('/regions', (req, res) => res.json(store.regions()));


app.post('/activities', (req, res, next) => {
  try {
    res.status(201).json(store.create(req.body));
  } catch (e) {
    next(e);
  }
});

// PUT /activities/3
app.put('/activities/:id', (req, res, next) => {
  try {
    const a = store.update(Number(req.params.id), req.body);
    if (!a) return res.status(404).json({ message: 'Activité introuvable' });
    res.json(a);
  } catch (e) {
    next(e);
  }
});

// DELETE /activities/3
app.delete('/activities/:id', (req, res) => {
  if (!store.remove(Number(req.params.id))) return res.status(404).json({ message: 'Activité introuvable' });
  res.sendStatus(204);
});

app.use((req, res) => res.status(404).json({ message: 'Ressource inconnue' }));

app.use((err, req, res, next) => {
  if (err instanceof ValidationError) return res.status(400).json({ message: err.message, details: err.details });
  if (err.type === 'entity.parse.failed') return res.status(400).json({ message: 'JSON invalide' });
  console.error(err);
  res.status(500).json({ message: 'Erreur interne du serveur' });
});

app.listen(PORT, () => console.log(`Service REST activités démarré sur http://localhost:${PORT}`));
