// Logique métier + persistance JSON (sans Express, donc testable seule)
const fs = require('fs');
const path = require('path');

const METEO = ['ensoleille', 'nuageux', 'pluvieux', 'venteux'];
const DIFFICULTES = ['facile', 'moyenne', 'difficile'];
const CATEGORIES = ['randonnee', 'plage', 'sport', 'culture', 'gastronomie', 'detente'];

class ValidationError extends Error {
  constructor(details) {
    super('Données invalides');
    this.details = details;
  }
}

// minuscules + sans accents, pour comparer "Aïn" / "ain", "Tabarka" / "tabarka"
const norm = (s) => String(s).normalize('NFD').replace(/[\u0300-\u036f]/g, '').toLowerCase().trim();

function validate(a) {
  const errors = [];
  if (!a || typeof a !== 'object') return ['Corps JSON manquant'];
  if (typeof a.nom !== 'string' || !a.nom.trim()) errors.push('nom : texte obligatoire');
  if (!CATEGORIES.includes(a.categorie)) errors.push('categorie : une valeur parmi ' + CATEGORIES.join(', '));
  if (typeof a.region !== 'string' || !a.region.trim()) errors.push('region : texte obligatoire');
  if (typeof a.dureeHeures !== 'number' || !(a.dureeHeures > 0)) errors.push('dureeHeures : nombre > 0');
  if (!DIFFICULTES.includes(a.difficulte)) errors.push('difficulte : une valeur parmi ' + DIFFICULTES.join(', '));
  if (typeof a.prixTnd !== 'number' || a.prixTnd < 0) errors.push('prixTnd : nombre >= 0');
  if (!Array.isArray(a.meteoAdaptee) || a.meteoAdaptee.length === 0 || !a.meteoAdaptee.every((m) => METEO.includes(m))) {
    errors.push('meteoAdaptee : tableau non vide avec des valeurs parmi ' + METEO.join(', '));
  }
  if (a.description !== undefined && typeof a.description !== 'string') errors.push('description : texte');
  return errors;
}

function pick(a) {
  return {
    nom: a.nom.trim(),
    categorie: a.categorie,
    region: a.region.trim(),
    description: a.description || '',
    dureeHeures: a.dureeHeures,
    difficulte: a.difficulte,
    prixTnd: a.prixTnd,
    meteoAdaptee: a.meteoAdaptee,
  };
}

class Store {
  constructor(file) {
    this.file = file;
    this.items = fs.existsSync(file) ? JSON.parse(fs.readFileSync(file, 'utf8')) : [];
  }

  save() {
    fs.mkdirSync(path.dirname(this.file), { recursive: true });
    fs.writeFileSync(this.file, JSON.stringify(this.items, null, 2));
  }

  list(f = {}) {
    return this.items.filter((a) => {
      if (f.region && norm(a.region) !== norm(f.region)) return false;
      if (f.categorie && norm(a.categorie) !== norm(f.categorie)) return false;
      if (f.difficulte && norm(a.difficulte) !== norm(f.difficulte)) return false;
      if (f.meteo && !a.meteoAdaptee.includes(norm(f.meteo))) return false;
      if (f.prixMax !== undefined && f.prixMax !== '' && a.prixTnd > Number(f.prixMax)) return false;
      return true;
    });
  }

  regions() {
    return [...new Set(this.items.map((a) => a.region))].sort();
  }

  get(id) {
    return this.items.find((a) => a.id === id) || null;
  }

  create(data) {
    const errors = validate(data);
    if (errors.length) throw new ValidationError(errors);
    const id = this.items.reduce((m, a) => Math.max(m, a.id), 0) + 1;
    const created = { id, ...pick(data) };
    this.items.push(created);
    this.save();
    return created;
  }

  update(id, data) {
    const i = this.items.findIndex((a) => a.id === id);
    if (i === -1) return null;
    const errors = validate(data);
    if (errors.length) throw new ValidationError(errors);
    this.items[i] = { id, ...pick(data) };
    this.save();
    return this.items[i];
  }

  remove(id) {
    const i = this.items.findIndex((a) => a.id === id);
    if (i === -1) return false;
    this.items.splice(i, 1);
    this.save();
    return true;
  }
}

module.exports = { Store, ValidationError, METEO, DIFFICULTES, CATEGORIES };
