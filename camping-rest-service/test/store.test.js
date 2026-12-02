const test = require('node:test');
const assert = require('node:assert');
const fs = require('fs');
const os = require('os');
const path = require('path');
const { Store, ValidationError } = require('../src/store');

function freshStore() {
  const tmp = path.join(fs.mkdtempSync(path.join(os.tmpdir(), 'camp-')), 'a.json');
  fs.copyFileSync(path.join(__dirname, '..', 'data', 'activities.json'), tmp);
  return new Store(tmp);
}

const valid = { nom: 'Test', categorie: 'sport', region: 'Tabarka', dureeHeures: 2, difficulte: 'facile', prixTnd: 10, meteoAdaptee: ['ensoleille'] };

test('filtre par région sans tenir compte de la casse', () => {
  const s = freshStore();
  assert.strictEqual(s.list({ region: 'tabarka' }).length, 4);
});

test('filtre météo pluvieuse : que des activités adaptées', () => {
  const s = freshStore();
  const r = s.list({ region: 'Hammamet', meteo: 'pluvieux' });
  assert.ok(r.length >= 1);
  assert.ok(r.every((a) => a.meteoAdaptee.includes('pluvieux')));
});

test('filtre prixMax', () => {
  const s = freshStore();
  assert.ok(s.list({ prixMax: '10' }).every((a) => a.prixTnd <= 10));
});

test('liste des régions', () => {
  assert.deepStrictEqual(freshStore().regions(), ['Bizerte', 'Douz', 'Hammamet', 'Tabarka', 'Tozeur']);
});

test('création, modification, suppression', () => {
  const s = freshStore();
  const c = s.create(valid);
  assert.strictEqual(c.id, 21);
  assert.strictEqual(s.update(21, { ...valid, nom: 'Modifié' }).nom, 'Modifié');
  assert.strictEqual(s.remove(21), true);
  assert.strictEqual(s.get(21), null);
  assert.strictEqual(s.remove(21), false);
});

test('validation : données invalides refusées', () => {
  const s = freshStore();
  assert.throws(() => s.create({ ...valid, meteoAdaptee: ['neige'] }), ValidationError);
  assert.throws(() => s.create({ nom: '' }), ValidationError);
});

test('modification d\'un id inexistant renvoie null', () => {
  assert.strictEqual(freshStore().update(999, valid), null);
});
