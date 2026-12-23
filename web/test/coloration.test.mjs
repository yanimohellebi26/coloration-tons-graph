import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { test } from 'node:test';
import * as C from '../coloration.js';

// Fichier produit par ExportReference.java
const graphes = [];
for (const ligne of readFileSync(new URL('reference-java.txt', import.meta.url), 'utf8').trim().split('\n')) {
  const [type, ...champs] = ligne.split('|');
  if (type === 'graphe') {
    const [nom, n, liste] = champs;
    const adj = C.vide(Number(n));
    if (liste) for (const a of liste.split(' ')) C.relier(adj, ...a.split('-').map(Number));
    graphes.push({ nom, adj, attendus: [] });
  } else {
    const tons = champs[1].split(' ').map((t) => t.split(',').map(Number));
    graphes.at(-1).attendus.push({ algo: type, b: Number(champs[0]), tons });
  }
}

test(`mêmes couleurs que Java sur ${graphes.length} graphes, b = 1, 2, 3`, () => {
  assert.ok(graphes.length >= 100);
  for (const { nom, adj, attendus } of graphes) {
    assert.equal(attendus.length, 6);
    for (const { algo, b, tons } of attendus) {
      const r = C.colorer(adj, b, algo);
      assert.deepEqual(r.tons, tons, `${nom}, ${algo}, b=${b}`);
      assert.ok(C.estValide(adj, r.tons, b), `coloration invalide : ${nom}, ${algo}, b=${b}`);
      assert.equal(r.total, Math.max(...r.tons.flat()));
    }
  }
});

test('mêmes graphes que Java, graines comprises', () => {
  for (const { nom, adj } of graphes) {
    const [type, ...p] = nom.split(' ');
    assert.deepEqual(C[type](...p.map(Number)), adj, nom);
  }
});

test('chaque refus cite une paire qui viole vraiment la contrainte', () => {
  for (const { nom, adj } of graphes) {
    if (adj.length > 30) continue;
    const d = C.distances(adj);
    for (const algo of ['glouton', 'dsatur'])
      for (const e of C.colorer(adj, 3, algo).etapes)
        for (const r of e.refus) {
          assert.equal(r.distance, d[e.sommet][r.autre], nom);
          assert.equal(r.communes.length, r.distance, nom);
          assert.ok(r.communes.includes(r.couleur), nom);
          const suite = C.chemin(adj, e.sommet, r.autre, d);
          assert.equal(suite.length, r.distance + 1);
          suite.slice(1).forEach((y, i) => assert.ok(adj[suite[i]][y]));
        }
  }
});

test('cas cités dans la page', () => {
  const totaux = (adj, b) => ['glouton', 'dsatur'].map((a) => C.colorer(adj, b, a).total);
  assert.deepEqual(totaux(C.circulant(100, 5), 3), [16, 19]);
  assert.deepEqual(totaux(C.couronne(6), 1), [6, 2]);
});

test('le contrôleur rejette une coloration fausse', () => {
  const adj = C.circulant(6, 2);
  const { tons } = C.colorer(adj, 2, 'glouton');
  assert.ok(C.estValide(adj, tons, 2));
  assert.ok(!C.estValide(adj, tons, 3));
  assert.ok(!C.estValide(adj, tons.with(1, tons[0]), 2));
});
