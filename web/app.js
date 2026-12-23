import { aleatoire, aretes, chemin, circulant, colorer, couronne, estValide } from './coloration.js';

const LARGEUR = 440;
const HAUTEUR = 480;
const MAX = 24; // un sommet par lettre, de A à X
const ALGOS = ['glouton', 'dsatur'];
const NOMS = { glouton: 'Le glouton', dsatur: 'DSATUR' };
const AIDES = {
  dessiner: 'Touchez la feuille pour poser un sommet. Pour en relier deux, glissez de l’un à l’autre ou touchez-les tour à tour.',
  deplacer: 'Glissez un sommet pour le déplacer. Les couleurs ne changent pas : seules les arêtes comptent.',
  effacer: 'Touchez un sommet ou une arête pour l’enlever. Les lettres suivantes se décalent.',
};

const $ = (s, racine = document) => racine.querySelector(s);
const lettre = (i) => String.fromCharCode(65 + i);
const mouvementReduit = matchMedia('(prefers-reduced-motion: reduce)');

const etat = {
  adj: [],
  points: [],
  b: 2,
  outil: 'dessiner',
  etape: 0,
  resultats: {},
  refus: { glouton: 0, dsatur: 0 },
  attente: null, // premier sommet touché, en attente du second
  passe: [],
  minuterie: 0,
};

/* ---------- Graphes prêts à charger ---------- */

const cercle = (n) =>
  Array.from({ length: n }, (_, i) => {
    const a = (2 * Math.PI * i) / n - Math.PI / 2;
    return { x: LARGEUR / 2 + 168 * Math.cos(a), y: HAUTEUR / 2 + 188 * Math.sin(a) };
  });

const deuxColonnes = (n) =>
  Array.from({ length: n }, (_, i) => ({ x: i % 2 ? 350 : 90, y: 52 + (376 * Math.floor(i / 2)) / (n / 2 - 1) }));

/** Ressorts et répulsion : toujours le même dessin pour un même graphe. */
function detendre(adj, pts) {
  const n = adj.length;
  const ideal = 125;
  for (let tour = 0; tour < 400; tour++) {
    const pas = 14 * (1 - tour / 400);
    const force = pts.map((p) => ({ x: (LARGEUR / 2 - p.x) * 0.06, y: (HAUTEUR / 2 - p.y) * 0.05 }));
    for (let i = 0; i < n; i++)
      for (let j = i + 1; j < n; j++) {
        const dx = pts[i].x - pts[j].x;
        const dy = pts[i].y - pts[j].y;
        const l = Math.max(1, Math.hypot(dx, dy));
        const f = ((l < 95 ? 4 : 1) * ideal * ideal) / l - (adj[i][j] ? (l * l) / ideal : 0);
        force[i].x += (dx / l) * f * 0.06;
        force[i].y += (dy / l) * f * 0.06;
        force[j].x -= (dx / l) * f * 0.06;
        force[j].y -= (dy / l) * f * 0.06;
      }
    pts.forEach((p, i) => {
      const l = Math.max(1, Math.hypot(force[i].x, force[i].y));
      Object.assign(p, borner({ x: p.x + (force[i].x / l) * Math.min(l, pas), y: p.y + (force[i].y / l) * Math.min(l, pas) }));
    });
  }
  return pts;
}

/** Distance d'un point au segment [a, c]. */
function auSegment(p, a, c) {
  const l2 = (c.x - a.x) ** 2 + (c.y - a.y) ** 2 || 1;
  const t = Math.max(0, Math.min(1, ((p.x - a.x) * (c.x - a.x) + (p.y - a.y) * (c.y - a.y)) / l2));
  return Math.hypot(a.x + t * (c.x - a.x) - p.x, a.y + t * (c.y - a.y) - p.y);
}

/** Pénalise les sommets trop proches, les arêtes qui passent sous un sommet et les croisements. */
function defauts(adj, pts) {
  const liste = aretes(adj);
  let total = 0;
  pts.forEach((p, k) => {
    for (let j = 0; j < k; j++) total += Math.max(0, 88 - Math.hypot(p.x - pts[j].x, p.y - pts[j].y)) * 3;
    for (const [i, j] of liste) if (i !== k && j !== k) total += Math.max(0, 46 - auSegment(p, pts[i], pts[j])) * 4;
  });
  const cote = (a, c, p) => Math.sign((c.x - a.x) * (p.y - a.y) - (c.y - a.y) * (p.x - a.x));
  liste.forEach(([i, j], u) => {
    for (const [k, l] of liste.slice(u + 1)) {
      if (new Set([i, j, k, l]).size < 4) continue;
      const [a, c, d, e] = [pts[i], pts[j], pts[k], pts[l]];
      if (cote(a, c, d) !== cote(a, c, e) && cote(d, e, a) !== cote(d, e, c)) total += 6;
    }
  });
  return total;
}

/** Plusieurs départs, on garde le dessin le plus lisible. */
function etaler(adj) {
  const n = adj.length;
  let meilleur = null;
  let min = Infinity;
  for (let essai = 0; essai < 24; essai++) {
    const base = cercle(n);
    const saut = [1, 3, 5, 9, 11, 13][essai % 6];
    const pts = detendre(adj, base.map((_, i) => ({ ...base[(i * saut + essai) % n] })));
    const note = defauts(adj, pts);
    if (note < min) [min, meilleur] = [note, pts];
  }
  // puis de petits déplacements, gardés seulement s'ils améliorent la note
  let alea = 1;
  const tirer = () => (alea = (alea * 48271) % 2147483647) / 2147483647;
  for (let k = 0; k < 2500 && min > 0; k++) {
    const i = Math.floor(tirer() * n);
    const avant = meilleur[i];
    const pas = 160 * (1 - k / 2500) + 8;
    meilleur[i] = borner({ x: avant.x + (tirer() - 0.5) * pas, y: avant.y + (tirer() - 0.5) * pas });
    const note = defauts(adj, meilleur);
    if (note < min) min = note;
    else meilleur[i] = avant;
  }
  return meilleur;
}

const EXEMPLES = {
  aleatoire: () => {
    const adj = aleatoire(14, 22, Number($('#graine').value) || 0);
    return { adj, points: etaler(adj), b: 2 };
  },
  circulant: () => ({ adj: circulant(12, 3), points: cercle(12), b: 2 }),
  couronne: () => ({ adj: couronne(6), points: deuxColonnes(12), b: 1 }),
  contre: () => ({ adj: circulant(14, 3), points: cercle(14), b: 2 }),
};

function charger(nom, { garderB = false } = {}) {
  const { adj, points, b } = EXEMPLES[nom]();
  memoriser();
  Object.assign(etat, { adj, points, etape: 0, attente: null });
  if (!garderB) etat.b = b;
  $('#exemple').value = nom;
  calculer();
}

/* ---------- Modifier le graphe ---------- */

const rayon = () => (etat.adj.length <= 12 ? 33 : etat.adj.length <= 16 ? 31 : etat.adj.length <= 20 ? 27 : 23);

function borner({ x, y }) {
  return { x: Math.min(LARGEUR - 52, Math.max(52, x)), y: Math.min(HAUTEUR - 52, Math.max(52, y)) };
}

const instantane = () =>
  JSON.stringify({ adj: etat.adj, points: etat.points, b: etat.b, exemple: $('#exemple').value, graine: $('#graine').value });

function memoriser() {
  if (!Object.keys(etat.resultats).length) return;
  etat.passe.push(instantane());
  if (etat.passe.length > 60) etat.passe.shift();
}

function annuler() {
  const avant = etat.passe.pop();
  if (!avant) return;
  const { adj, points, b, exemple, graine } = JSON.parse(avant);
  suivreEtape(() => Object.assign(etat, { adj, points, b, attente: null }));
  $('#exemple').value = exemple;
  $('#graine').value = graine;
  calculer();
}

/** Garde l'étape en cours ; un dessin déjà fini reste fini après la modification. */
function suivreEtape(action) {
  const fini = etat.etape >= etat.adj.length;
  action();
  etat.etape = fini ? etat.adj.length : Math.min(etat.etape, etat.adj.length);
}

function modifier(action) {
  arreter();
  memoriser();
  suivreEtape(action);
  $('#exemple').value = 'libre';
  calculer();
}

function empiler(p) {
  etat.adj.forEach((ligne) => ligne.push(false));
  etat.adj.push(Array(etat.adj.length + 1).fill(false));
  etat.points.push(borner(p));
}

function ajouterSommet(p, voisin = null) {
  if (etat.adj.length >= MAX) return annoncer(`La feuille est pleine : ${MAX} sommets au plus. Effacez-en un pour continuer.`);
  modifier(() => {
    empiler(p);
    if (voisin !== null) relierSommets(voisin, etat.adj.length - 1);
    etat.attente = null;
  });
}

function relierSommets(i, j) {
  etat.adj[i][j] = etat.adj[j][i] = true;
}

function ajouterArete(i, j) {
  if (etat.adj[i][j]) {
    etat.attente = null;
    return dessiner();
  }
  modifier(() => {
    relierSommets(i, j);
    etat.attente = null;
  });
}

function enleverSommet(i) {
  modifier(() => {
    etat.adj.splice(i, 1);
    etat.adj.forEach((ligne) => ligne.splice(i, 1));
    etat.points.splice(i, 1);
    etat.attente = null;
  });
}

function enleverArete(i, j) {
  modifier(() => (etat.adj[i][j] = etat.adj[j][i] = false));
}

/* ---------- Calcul et lecture ---------- */

function calculer() {
  for (const algo of ALGOS) {
    const r = colorer(etat.adj, etat.b, algo);
    r.valide = estValide(etat.adj, r.tons, etat.b);
    etat.resultats[algo] = r;
  }
  etat.refus = { glouton: 0, dsatur: 0 };
  dessiner();
}

function aller(etape, anime = false) {
  etat.etape = Math.max(0, Math.min(etat.adj.length, etape));
  etat.refus = { glouton: 0, dsatur: 0 };
  dessiner(anime);
}

function arreter() {
  clearInterval(etat.minuterie);
  etat.minuterie = 0;
  $('#lecture').textContent = 'Lecture';
}

function lire() {
  if (etat.minuterie) return arreter();
  if (!etat.adj.length) return;
  if (etat.etape >= etat.adj.length) aller(0);
  $('#lecture').textContent = 'Pause';
  const avancer = () => {
    aller(etat.etape + 1, true);
    if (etat.etape >= etat.adj.length) arreter();
  };
  etat.minuterie = setInterval(avancer, 950);
  avancer();
}

/* ---------- Dessin ---------- */

const encre = (c) => `var(--e${((c - 1) % 8) + 1})`;
const trame = (c) => Math.min(3, Math.floor((c - 1) / 8));
const pastille = (c) => `<span class="encre t${trame(c)}" style="--fond:${encre(c)}">${c}</span>`;

const ns = (nom, attributs = {}, ...enfants) => {
  const e = document.createElementNS('http://www.w3.org/2000/svg', nom);
  for (const [k, v] of Object.entries(attributs)) e.setAttribute(k, v);
  e.append(...enfants);
  return e;
};

const polaire = (r, tour) => [r * Math.sin(2 * Math.PI * tour), -r * Math.cos(2 * Math.PI * tour)];

function trames(id) {
  const motif = (n, ...formes) => ns('pattern', { id: `${id}-t${n}`, width: 8, height: 8, patternUnits: 'userSpaceOnUse' }, ...formes);
  const barre = (d) => ns('path', { d, class: 'trame', 'stroke-width': 2 });
  return ns('defs', {},
    motif(1, barre('M-2 2L2 -2M0 8L8 0M6 10L10 6')),
    motif(2, ns('circle', { cx: 4, cy: 4, r: 1.8, 'fill-opacity': 0.34 })),
    motif(3, barre('M0 4H8')));
}

/** Un disque blanc, ou coupé en b secteurs. Les b = 2 se partagent gauche et droite, les b = 3 en étoile. */
function secteurs(ton, r, id) {
  const g = ns('g', { class: 'secteurs' });
  const b = ton.length;
  ton.forEach((c, k) => {
    const debut = b === 2 ? 0.5 + k / b : k / b;
    const [x1, y1] = polaire(r, debut);
    const [x2, y2] = polaire(r, debut + 1 / b);
    const forme = () => (b === 1 ? ns('circle', { r }) : ns('path', { d: `M0 0L${x1} ${y1}A${r} ${r} 0 0 1 ${x2} ${y2}Z` }));
    const plein = forme();
    plein.style.fill = encre(c);
    g.append(plein);
    if (trame(c)) {
      const t = forme();
      t.setAttribute('fill', `url(#${id}-t${trame(c)})`);
      g.append(t);
    }
  });
  if (b > 1) ton.forEach((_, k) => {
    const [x, y] = polaire(r, b === 2 ? 0.5 + k / b : k / b);
    g.append(ns('path', { d: `M0 0L${x} ${y}`, class: 'coupe' }));
  });
  ton.forEach((c, k) => {
    const [x, y] = b === 1 ? [0, 0] : polaire(r * (b === 2 ? 0.48 : 0.56), (b === 2 ? 0.5 : 0) + (k + 0.5) / b);
    const t = ns('text', { x, y, class: 'chiffre', 'font-size': r * [1.05, 0.82, 0.68][b - 1] }, String(c));
    t.style.stroke = trame(c) ? encre(c) : 'none';
    g.append(t);
  });
  return g;
}

/** Direction de la lettre : loin des arêtes, de préférence vers l'extérieur du dessin. */
function placeLettre(i, centre) {
  const p = etat.points[i];
  const l = Math.hypot(p.x - centre.x, p.y - centre.y) || 1;
  const voisins = etat.points.filter((_, j) => etat.adj[i][j]).map((v) => Math.atan2(v.y - p.y, v.x - p.x));
  let choix = [0, -1];
  let max = -Infinity;
  for (let k = 0; k < 16; k++) {
    const a = (k * Math.PI) / 8;
    const u = [Math.cos(a), Math.sin(a)];
    const libre = Math.min(0.9, ...voisins.map((v) => Math.acos(Math.cos(v - a))));
    const note = libre + 0.45 * ((u[0] * (p.x - centre.x) + u[1] * (p.y - centre.y)) / l);
    if (note > max + 1e-9) [max, choix] = [note, u];
  }
  return choix;
}

function placer(svg) {
  const { points } = etat;
  const r = rayon();
  const centre = { x: LARGEUR / 2, y: HAUTEUR / 2 };
  svg.querySelectorAll('.arete').forEach((l) => {
    const [i, j] = l.dataset.paire.split('-').map(Number);
    l.setAttribute('x1', points[i].x);
    l.setAttribute('y1', points[i].y);
    l.setAttribute('x2', points[j].x);
    l.setAttribute('y2', points[j].y);
  });
  svg.querySelectorAll('.sommet').forEach((g) => {
    const p = points[g.dataset.i];
    g.setAttribute('transform', `translate(${p.x} ${p.y})`);
    const [ux, uy] = placeLettre(Number(g.dataset.i), centre);
    $('.etiquette', g).setAttribute('transform', `translate(${ux * (r + 8)} ${uy * (r + 8)})`);
  });
}

function dessinerFeuille(algo, anime) {
  const planche = $(`.planche[data-algo=${algo}]`);
  const svg = $('.feuille', planche);
  const avaitFocus = svg.contains(document.activeElement) ? document.activeElement.dataset.i : null;
  const faites = etat.resultats[algo].etapes.slice(0, etat.etape);
  const courante = faites.at(-1);
  const refus = courante?.refus[etat.refus[algo]];
  const suite = refus ? chemin(etat.adj, courante.sommet, refus.autre) : [];
  const surChemin = new Set(suite.slice(1).map((y, k) => [suite[k], y].sort((a, c) => a - c).join('-')));
  const tons = new Map(faites.map((e) => [e.sommet, e.couleurs]));
  const r = rayon();

  svg.replaceChildren(trames(algo));
  svg.classList.toggle('montre', suite.length > 0);
  for (const paire of aretes(etat.adj)) {
    const cle = paire.join('-');
    svg.append(ns('line', { class: surChemin.has(cle) ? 'arete chemin' : 'arete', 'data-paire': cle }));
    if (etat.outil === 'effacer') svg.append(ns('line', { class: 'arete prise', 'data-paire': cle }));
  }
  etat.points.forEach((_, i) => {
    const ton = tons.get(i);
    const g = ns('g', { class: 'sommet', 'data-i': i });
    if (courante?.sommet === i) {
      g.append(ns('circle', { r: r + 8, class: 'halo' }));
      if (anime) g.classList.add('neuf');
    }
    if (refus?.autre === i) g.classList.add('cible');
    if (etat.attente === i) g.classList.add('choisi');
    g.append(ns('circle', { r, class: 'fond' }));
    if (ton) g.append(secteurs(ton, r, algo));
    g.append(ns('circle', { r, class: 'tour' }));
    g.append(ns('g', { class: 'etiquette' }, ns('circle', { r: 12 }), ns('text', {}, lettre(i))));
    // les deux feuilles montrent le même graphe : une seule suffit au clavier
    g.setAttribute('role', algo === 'glouton' ? 'button' : 'img');
    if (algo === 'glouton') g.setAttribute('tabindex', '0');
    const voisins = etat.adj[i].flatMap((lie, j) => (lie ? [lettre(j)] : []));
    g.setAttribute('aria-label', `Sommet ${lettre(i)}, ${ton ? `couleurs ${ton.join(', ')}` : 'pas encore coloré'}, ${voisins.length ? `relié à ${voisins.join(', ')}` : 'sans arête'}`);
    svg.append(g);
  });
  if (!etat.adj.length)
    svg.append(ns('text', { x: LARGEUR / 2, y: HAUTEUR / 2, class: 'invite' }, 'Touchez ici pour poser un sommet'));
  placer(svg);
  if (avaitFocus !== null) $(`.sommet[data-i="${Math.min(avaitFocus, etat.adj.length - 1)}"]`, svg)?.focus();
  $('.motif', planche).innerHTML = expliquer(algo, courante);
}

const enumerer = (liste) => {
  const noms = liste.slice(0, 3).map(lettre);
  if (liste.length > 3) noms.push(liste.length === 4 ? 'un autre' : `${liste.length - 3} autres`);
  return noms.length > 1 ? `${noms.slice(0, -1).join(', ')} et ${noms.at(-1)}` : noms[0];
};
const pluriel = (n, mot) => `${n} ${mot}${n > 1 ? 's' : ''}`;

function pourquoi(algo, e) {
  const s = lettre(e.sommet);
  if (algo === 'glouton') return e.sommet ? `Il suit l’ordre des lettres : après ${lettre(e.sommet - 1)}, c’est au tour de ${s}.` : `Il suit l’ordre des lettres et commence par ${s}.`;
  if (etat.etape === etat.adj.length) return `${s} est le dernier sommet à colorer.`;
  const zone = etat.b === 1 ? 'parmi ses voisins' : `à distance ${etat.b} ou moins`;
  const debut = e.saturation
    ? `${s} voit ${pluriel(e.saturation, 'couleur')} ${zone}${e.memeSaturation.length ? '' : ', plus que les autres sommets restants'}.`
    : `Aucun sommet restant ne voit de couleur ${zone}.`;
  if (!e.memeSaturation.length) return debut;
  const aretesDe = pluriel(e.degre, 'arête');
  if (!e.memeDegre.length) return `${debut} ${e.saturation ? `Égalité avec ${enumerer(e.memeSaturation)} : ${s}` : s} passe devant avec ${aretesDe}.`;
  return `${debut} À ${aretesDe}, ${s} est à égalité avec ${enumerer(e.memeDegre)} : la première lettre passe.`;
}

function raisonRefus(e, r) {
  const paire = `${lettre(e.sommet)} et ${lettre(r.autre)}`;
  if (r.distance === 1) return `${paire} sont voisins, ${lettre(r.autre)} l’a déjà.`;
  const liste = [...r.communes].sort((x, y) => x - y);
  return `${paire}, à distance ${r.distance}, auraient ${liste.slice(0, -1).join(', ')} et ${liste.at(-1)} en commun.`;
}

function expliquer(algo, e) {
  if (!e)
    return algo === 'glouton'
      ? '<p>Prend les sommets dans l’ordre des lettres et leur donne les plus petits numéros permis.</p>'
      : '<p>Prend d’abord le sommet qui voit le plus de couleurs différentes autour de lui, puis les plus petits numéros permis.</p>';
  const refus = e.refus.map((r, k) => `<li><button type="button" data-refus="${k}" aria-pressed="${k === etat.refus[algo]}">${pastille(r.couleur)}<span>${raisonRefus(e, r)}</span></button></li>`);
  return `<p class="recoit">${lettre(e.sommet)} reçoit ${e.couleurs.map(pastille).join('')}</p>
    <p>${pourquoi(algo, e)}</p>
    ${refus.length ? `<h3>${refus.length > 1 ? `${refus.length} numéros refusés` : 'Un numéro refusé'}</h3><ul>${refus.join('')}</ul>` : '<p>Aucun numéro refusé.</p>'}`;
}

function dessinerNuanciers(anime) {
  const places = Math.max(8, ...ALGOS.map((a) => etat.resultats[a].total));
  for (const algo of ALGOS) {
    const { etapes } = etat.resultats[algo];
    const total = etapes[etat.etape - 1]?.total ?? 0;
    const avant = etapes[etat.etape - 2]?.total ?? 0;
    const bande = $(`.nuancier[data-algo=${algo}]`);
    $('strong', bande).textContent = total;
    const liste = $('ol', bande);
    liste.style.setProperty('--places', places);
    liste.innerHTML = Array.from({ length: total }, (_, k) =>
      `<li class="t${trame(k + 1)}${anime && k >= avant ? ' neuve' : ''}" style="--fond:${encre(k + 1)}">${k + 1}</li>`).join('');
  }
}

function verdict() {
  const { glouton, dsatur } = etat.resultats;
  if (!etat.adj.length || etat.etape < etat.adj.length) return '';
  if (!glouton.valide || !dsatur.valide) return 'Le contrôleur a trouvé une erreur dans une coloration.';
  const ecart = Math.abs(glouton.total - dsatur.total);
  const controle = 'Les deux colorations passent le contrôle.';
  if (!ecart) return `Égalité à ${pluriel(glouton.total, 'couleur')}. ${controle}`;
  const [moins, plus] = glouton.total < dsatur.total ? ALGOS : [...ALGOS].reverse();
  return `${NOMS[plus]} dépense ${pluriel(ecart, 'couleur')} de plus que ${NOMS[moins].replace('Le', 'le')}. ${controle}`;
}

function annoncer(texte) {
  if ($('#verdict').textContent !== texte) $('#verdict').textContent = texte;
}

function dessiner(anime = false) {
  const n = etat.adj.length;
  for (const algo of ALGOS) dessinerFeuille(algo, anime);
  dessinerNuanciers(anime);
  $('.planches').dataset.outil = etat.outil;
  $('#etape').max = n;
  $('#etape').value = etat.etape;
  $('#etape').disabled = !n;
  $('#rang').textContent = `${etat.etape} sur ${n}`;
  $('#debut').disabled = $('#avant').disabled = etat.etape === 0;
  $('#fin').disabled = $('#apres').disabled = etat.etape >= n;
  $('#lecture').disabled = !n;
  $('#annuler').disabled = !etat.passe.length;
  $('#vider').disabled = !n;
  $('#champ-graine').hidden = $('#exemple').value !== 'aleatoire';
  $(`input[name=b][value="${etat.b}"]`).checked = true;
  $('#regle-b').textContent = pluriel(etat.b, 'couleur');
  $('#aide').textContent = AIDES[etat.outil];
  annoncer(verdict());
}

/* ---------- Souris, doigt et clavier ---------- */

function brancherFeuille(svg) {
  let geste = null;

  const lirePoint = (ev) => new DOMPoint(ev.clientX, ev.clientY).matrixTransform(svg.getScreenCTM().inverse());
  const sommetSous = (p) => {
    let proche = null;
    let min = rayon() + 9;
    etat.points.forEach((s, i) => {
      const l = Math.hypot(s.x - p.x, s.y - p.y);
      if (l < min) [min, proche] = [l, i];
    });
    return proche;
  };
  const areteSous = (p) => {
    let proche = null;
    let min = 14;
    for (const [i, j] of aretes(etat.adj)) {
      const [a, c] = [etat.points[i], etat.points[j]];
      const l = auSegment(p, a, c);
      if (l < min) [min, proche] = [l, [i, j]];
    }
    return proche;
  };

  // touch-action ne s'applique pas à un groupe SVG : on retient ici le défilement quand le doigt part d'un sommet
  svg.addEventListener('touchstart', (ev) => {
    if (ev.touches.length === 1 && sommetSous(lirePoint(ev.touches[0])) !== null) ev.preventDefault();
  }, { passive: false });

  svg.addEventListener('pointerdown', (ev) => {
    if (ev.button || geste) return;
    const p = lirePoint(ev);
    geste = { id: ev.pointerId, depart: p, sommet: sommetSous(p), bouge: false };
    if (geste.sommet !== null) {
      arreter();
      svg.setPointerCapture(ev.pointerId);
    }
  });

  svg.addEventListener('pointermove', (ev) => {
    if (geste?.id !== ev.pointerId) return;
    const p = lirePoint(ev);
    if (!geste.bouge && Math.hypot(p.x - geste.depart.x, p.y - geste.depart.y) > 9) {
      geste.bouge = true;
      if (geste.sommet !== null && etat.outil === 'deplacer') {
        memoriser();
        $('#annuler').disabled = false;
      }
    }
    if (!geste.bouge || geste.sommet === null) return;
    if (etat.outil === 'deplacer') {
      etat.points[geste.sommet] = borner(p);
      document.querySelectorAll('.feuille').forEach(placer);
    } else if (etat.outil === 'dessiner') {
      const s = etat.points[geste.sommet];
      let trait = $('.brouillon', svg);
      if (!trait) $('.sommet', svg).before((trait = ns('line', { class: 'brouillon', x1: s.x, y1: s.y })));
      const cible = sommetSous(p);
      const bout = cible !== null && cible !== geste.sommet ? etat.points[cible] : p;
      trait.setAttribute('x2', bout.x);
      trait.setAttribute('y2', bout.y);
    }
  });

  svg.addEventListener('pointerup', (ev) => {
    if (geste?.id !== ev.pointerId) return;
    const { sommet, bouge } = geste;
    geste = null;
    $('.brouillon', svg)?.remove();
    const p = lirePoint(ev);
    if (etat.outil === 'effacer') {
      if (bouge) return;
      if (sommet !== null) return enleverSommet(sommet);
      const arete = areteSous(p);
      if (arete) enleverArete(...arete);
    } else if (etat.outil === 'dessiner') {
      if (sommet === null) {
        if (!bouge) ajouterSommet(p);
      } else if (bouge) {
        const cible = sommetSous(p);
        const dedans = p.x > 0 && p.y > 0 && p.x < LARGEUR && p.y < HAUTEUR;
        if (cible === null && dedans) ajouterSommet(p, sommet);
        else if (cible !== null && cible !== sommet) ajouterArete(sommet, cible);
      } else toucherSommet(sommet);
    }
  });

  // le navigateur a pris le geste pour faire défiler la page
  svg.addEventListener('pointercancel', () => {
    geste = null;
    $('.brouillon', svg)?.remove();
  });
}

function toucherSommet(i) {
  if (etat.attente !== null && etat.attente !== i) return ajouterArete(etat.attente, i);
  etat.attente = etat.attente === i ? null : i;
  dessiner();
}

function clavierSommet(ev) {
  const i = Number(ev.target.closest('.sommet')?.dataset.i ?? NaN);
  if (Number.isNaN(i)) return;
  const pas = { ArrowLeft: [-14, 0], ArrowRight: [14, 0], ArrowUp: [0, -14], ArrowDown: [0, 14] }[ev.key];
  if (pas) {
    etat.points[i] = borner({ x: etat.points[i].x + pas[0], y: etat.points[i].y + pas[1] });
    document.querySelectorAll('.feuille').forEach(placer);
  } else if (ev.key === 'Enter' || ev.key === ' ') {
    arreter();
    if (etat.outil === 'effacer') enleverSommet(i);
    else toucherSommet(i);
  } else if (ev.key === 'Delete' || ev.key === 'Backspace') enleverSommet(i);
  else if (ev.key === 'n') {
    const p = etat.points[i];
    ajouterSommet({ x: p.x + (p.x < LARGEUR / 2 ? 90 : -90), y: p.y + (p.y < HAUTEUR / 2 ? 60 : -60) }, i);
  } else return;
  ev.preventDefault();
}

document.querySelectorAll('.feuille').forEach(brancherFeuille);
$('.planche[data-algo=glouton] .feuille').addEventListener('keydown', clavierSommet);

document.querySelectorAll('.planche').forEach((planche) => {
  $('.motif', planche).addEventListener('click', (ev) => {
    const k = ev.target.closest('[data-refus]')?.dataset.refus;
    if (k === undefined) return;
    arreter();
    const motif = $('.motif', planche);
    const defilement = motif.scrollTop;
    etat.refus[planche.dataset.algo] = Number(k);
    dessiner();
    motif.scrollTop = defilement;
    $(`[data-refus="${k}"]`, motif).focus({ preventScroll: true });
  });
});

$('#exemple').addEventListener('change', (ev) => {
  arreter();
  charger(ev.target.value);
});
$('#graine').addEventListener('change', () => {
  arreter();
  charger('aleatoire', { garderB: true });
});
document.querySelectorAll('input[name=b]').forEach((r) => r.addEventListener('change', () => {
  arreter();
  memoriser();
  etat.b = Number(r.value);
  calculer();
}));
document.querySelectorAll('input[name=outil]').forEach((r) => r.addEventListener('change', () => {
  etat.outil = r.value;
  etat.attente = null;
  dessiner();
}));
$('#annuler').addEventListener('click', () => {
  arreter();
  annuler();
});
$('#vider').addEventListener('click', () => {
  modifier(() => Object.assign(etat, { adj: [], points: [], attente: null }));
  $('input[name=outil][value=dessiner]').checked = true;
  etat.outil = 'dessiner';
  dessiner();
});
$('#lecture').addEventListener('click', lire);
const bouger = (cible) => () => {
  arreter();
  aller(cible(), true);
};
$('#debut').addEventListener('click', bouger(() => 0));
$('#avant').addEventListener('click', bouger(() => etat.etape - 1));
$('#apres').addEventListener('click', bouger(() => etat.etape + 1));
$('#fin').addEventListener('click', bouger(() => etat.adj.length));
$('#etape').addEventListener('input', (ev) => {
  arreter();
  aller(Number(ev.target.value));
});
$('#voir-contre').addEventListener('click', () => {
  arreter();
  charger('contre');
  scrollTo({ top: 0, behavior: mouvementReduit.matches ? 'auto' : 'smooth' });
  if (mouvementReduit.matches) aller(etat.adj.length);
  else lire();
});

// Le navigateur peut avoir gardé les réglages d'une visite précédente
$('#graine').value = 7;
$('input[name=outil][value=dessiner]').checked = true;
charger('aleatoire');
etat.passe = [];
if (mouvementReduit.matches) aller(etat.adj.length);
else lire();
