import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { test } from 'node:test';
import { TEXTES } from '../textes.js';

const lire = (nom) => readFileSync(new URL(`../${nom}`, import.meta.url), 'utf8');
const { fr, en } = TEXTES;

test('les deux pages ont les mêmes balises, à la traduction près', () => {
  const traduits = /\s(lang|hreflang|content|aria-label|href)="[^"]*"/g;
  const squelette = (html) => html.match(/<[^>]+>/g).map((b) => b.replace(traduits, ' $1'));
  assert.deepEqual(squelette(lire('en.html')), squelette(lire('index.html')));
});

test('la page anglaise ne garde pas de texte français', () => {
  const page = lire('en.html').replace(/<a class="langue".*<\/a>/, '');
  assert.doesNotMatch(page, /[éèêàçùœ]/i);
  const visible = page.replace(/<[^>]+>/g, ' ');
  assert.doesNotMatch(visible, /\b(sommets?|graphe|glouton|couleurs?)\b/i);
});

test('chaque phrase existe dans les deux langues', () => {
  const cles = (o) => Object.entries(o).flatMap(([k, v]) => (typeof v === 'object' ? Object.keys(v).map((s) => `${k}.${s}`) : `${k}:${typeof v}`));
  assert.deepEqual(cles(en), cles(fr));
});

test('accords et énumérations', () => {
  assert.equal(fr.couleurs(1), '1 couleur');
  assert.equal(en.couleurs(2), '2 colours');
  assert.equal(fr.enumerer(['A', 'B', 'C', 'D']), 'A, B, C et un autre');
  assert.equal(en.enumerer(['A', 'B', 'C', 'D', 'E']), 'A, B, C and 2 others');
  assert.equal(en.enumerer(['A']), 'A');
  assert.equal(fr.ecart('dsatur', 2), 'Le glouton dépense 2 couleurs de plus que DSATUR.');
  assert.equal(en.ecart('dsatur', 2), 'Greedy spends 2 more colours than DSATUR.');
  assert.equal(en.ecart('glouton', 1), 'DSATUR spends 1 more colour than greedy.');
  assert.equal(en.refusDistance('A', 'C', 2, [1, 4]), 'A and C, at distance 2, would share 1 and 4.');
});
