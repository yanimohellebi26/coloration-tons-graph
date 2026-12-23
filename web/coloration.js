// Portage de TestGraph.java : mêmes choix, mêmes couleurs, avec en plus la trace de chaque étape.
// Un graphe est une matrice d'adjacence booléenne ; les couleurs commencent à 1.

export const vide = (n) => Array.from({ length: n }, () => Array(n).fill(false));

export function relier(adj, i, j) {
  adj[i][j] = adj[j][i] = true;
}

export function aretes(adj) {
  const liste = [];
  for (let i = 0; i < adj.length; i++)
    for (let j = i + 1; j < adj.length; j++) if (adj[i][j]) liste.push([i, j]);
  return liste;
}

/** Un parcours en largeur par sommet. Infinity quand aucun chemin n'existe. */
export function distances(adj) {
  return adj.map((_, source) => {
    const d = Array(adj.length).fill(Infinity);
    d[source] = 0;
    const file = [source];
    for (const x of file)
      adj[x].forEach((lie, y) => {
        if (lie && d[y] === Infinity) {
          d[y] = d[x] + 1;
          file.push(y);
        }
      });
    return d;
  });
}

/** Un plus court chemin de x à y, extrémités comprises. */
export function chemin(adj, x, y, d = distances(adj)) {
  if (d[x][y] === Infinity) return [];
  const suite = [x];
  while (suite.at(-1) !== y) {
    const ici = suite.at(-1);
    suite.push(adj[ici].findIndex((lie, v) => lie && d[v][y] === d[ici][y] - 1));
  }
  return suite;
}

/** Première paire qui interdit cet ensemble de couleurs au sommet, ou null. */
function conflit(sommet, ton, tons, d) {
  for (let autre = 0; autre < tons.length; autre++) {
    if (autre === sommet) continue;
    const communes = ton.filter((c) => tons[autre].includes(c));
    if (communes.length >= d[sommet][autre]) return { autre, distance: d[sommet][autre], communes };
  }
  return null;
}

/** Donne au sommet les b plus petites couleurs admissibles et note chaque refus une fois. */
function colorerSommet(sommet, b, tons, d) {
  const refus = [];
  const ton = [];
  while (ton.length < b) {
    for (let couleur = 1; ; couleur++) {
      if (ton.includes(couleur)) continue;
      const c = conflit(sommet, [...ton, couleur], tons, d);
      if (!c) {
        ton.push(couleur);
        break;
      }
      if (!refus.some((r) => r.couleur === couleur)) refus.push({ couleur, ...c });
    }
  }
  tons[sommet] = ton;
  return { couleurs: ton, refus };
}

function choisirDsatur(adj, b, tons, d) {
  const candidats = [];
  tons.forEach((ton, i) => {
    if (ton.length) return;
    const vues = new Set();
    tons.forEach((t, j) => {
      if (j !== i && d[i][j] <= b) t.forEach((c) => vues.add(c));
    });
    candidats.push({ i, saturation: vues.size, degre: adj[i].filter(Boolean).length });
  });
  const saturation = Math.max(...candidats.map((c) => c.saturation));
  const satures = candidats.filter((c) => c.saturation === saturation);
  const degre = Math.max(...satures.map((c) => c.degre));
  const finalistes = satures.filter((c) => c.degre === degre);
  const sommet = finalistes[0].i;
  const autres = (liste) => liste.map((c) => c.i).filter((i) => i !== sommet);
  return { sommet, saturation, degre, memeSaturation: autres(satures), memeDegre: autres(finalistes) };
}

/** @returns {{tons: number[][], total: number, etapes: object[]}} */
export function colorer(adj, b, algo) {
  const d = distances(adj);
  const tons = adj.map(() => []);
  const etapes = [];
  let total = 0;
  for (let rang = 0; rang < adj.length; rang++) {
    const choix = algo === 'dsatur' ? choisirDsatur(adj, b, tons, d) : { sommet: rang };
    const pose = colorerSommet(choix.sommet, b, tons, d);
    total = Math.max(total, ...pose.couleurs);
    etapes.push({ ...choix, ...pose, total });
  }
  return { tons, total, etapes };
}

/** Contrôleur : vérifie la définition sans passer par le code des algorithmes. */
export function estValide(adj, tons, b) {
  const n = adj.length;
  // Floyd-Warshall, pour ne pas dépendre du parcours en largeur utilisé plus haut
  const d = adj.map((ligne, i) => ligne.map((lie, j) => (i === j ? 0 : lie ? 1 : Infinity)));
  for (let k = 0; k < n; k++)
    for (let i = 0; i < n; i++)
      for (let j = 0; j < n; j++) d[i][j] = Math.min(d[i][j], d[i][k] + d[k][j]);
  for (let i = 0; i < n; i++) {
    const ton = new Set(tons[i]);
    if (tons[i].length !== b || ton.size !== b || tons[i].some((c) => !(c >= 1))) return false;
    for (let j = 0; j < i; j++) if (tons[j].filter((c) => ton.has(c)).length >= d[i][j]) return false;
  }
  return true;
}

export function circulant(n, t) {
  const adj = vide(n);
  for (let i = 0; i < n; i++) {
    relier(adj, i, (i + 1) % n);
    relier(adj, i, (i + t) % n);
  }
  return adj;
}

/** Couronne à 2k sommets : u0, v0, u1, v1… ; ui est relié à tous les vj sauf vi. */
export function couronne(k) {
  const adj = vide(2 * k);
  for (let i = 0; i < k; i++) for (let j = 0; j < k; j++) if (i !== j) relier(adj, 2 * i, 2 * j + 1);
  return adj;
}

/** java.util.Random : une même graine donne le même graphe qu'en Java. */
function nextIntJava(graine) {
  const masque = (1n << 48n) - 1n;
  let etat = (BigInt(graine) ^ 0x5deece66dn) & masque;
  return (borne) => {
    for (;;) {
      etat = (etat * 0x5deece66dn + 0xbn) & masque;
      const bits = Number(etat >> 17n);
      const valeur = bits % borne;
      if (bits - valeur + borne - 1 < 2 ** 31) return valeur;
    }
  };
}

export function aleatoire(n, pourcentage, graine) {
  const suivant = nextIntJava(graine);
  const adj = vide(n);
  for (let i = 0; i < n; i++)
    for (let j = i + 1; j < n; j++) if (suivant(100) < pourcentage) relier(adj, i, j);
  return adj;
}
