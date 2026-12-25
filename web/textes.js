// Phrases écrites par app.js. Les textes fixes sont dans index.html (français) et en.html (anglais).

const pluriel = (n, mot) => `${n} ${mot}${n > 1 ? 's' : ''}`;

const fr = {
  lecture: 'Lecture',
  pause: 'Pause',
  aides: {
    dessiner: 'Touchez la feuille pour poser un sommet. Pour en relier deux, glissez de l’un à l’autre ou touchez-les tour à tour.',
    deplacer: 'Glissez un sommet pour le déplacer. Les couleurs ne changent pas : seules les arêtes comptent.',
    effacer: 'Touchez un sommet ou une arête pour l’enlever. Les lettres suivantes se décalent.',
  },
  invite: 'Touchez ici pour poser un sommet',
  pleine: (max) => `La feuille est pleine : ${max} sommets au plus. Effacez-en un pour continuer.`,
  couleurs: (n) => pluriel(n, 'couleur'),
  rang: (etape, n) => `${etape} sur ${n}`,
  sommet: (s, ton, voisins) =>
    `Sommet ${s}, ${ton ? `couleurs ${ton.join(', ')}` : 'pas encore coloré'}, ${voisins.length ? `relié à ${voisins.join(', ')}` : 'sans arête'}`,

  /** Trois noms au plus, puis le nombre de ceux qui restent. */
  enumerer(noms) {
    const liste = noms.slice(0, 3);
    if (noms.length > 3) liste.push(noms.length === 4 ? 'un autre' : `${noms.length - 3} autres`);
    return liste.length > 1 ? `${liste.slice(0, -1).join(', ')} et ${liste.at(-1)}` : liste[0];
  },
  principe: {
    glouton: 'Prend les sommets dans l’ordre des lettres et leur donne les plus petits numéros permis.',
    dsatur: 'Prend d’abord le sommet qui voit le plus de couleurs différentes autour de lui, puis les plus petits numéros permis.',
  },
  recoit: (s) => `${s} reçoit`,
  ordre: (s, precedent) =>
    precedent ? `Il suit l’ordre des lettres : après ${precedent}, c’est au tour de ${s}.` : `Il suit l’ordre des lettres et commence par ${s}.`,
  dernier: (s) => `${s} est le dernier sommet à colorer.`,
  saturation(s, b, vues, seul) {
    const zone = b === 1 ? 'parmi ses voisins' : `à distance ${b} ou moins`;
    return vues
      ? `${s} voit ${pluriel(vues, 'couleur')} ${zone}${seul ? ', plus que les autres sommets restants' : ''}.`
      : `Aucun sommet restant ne voit de couleur ${zone}.`;
  },
  parDegre: (s, degre, egaux, vues) =>
    `${vues ? `Égalité avec ${fr.enumerer(egaux)} : ${s}` : s} passe devant avec ${pluriel(degre, 'arête')}.`,
  parLettre: (s, degre, egaux) =>
    `À ${pluriel(degre, 'arête')}, ${s} est à égalité avec ${fr.enumerer(egaux)} : la première lettre passe.`,
  refusVoisins: (s, autre) => `${s} et ${autre} sont voisins, ${autre} l’a déjà.`,
  refusDistance: (s, autre, distance, communes) =>
    `${s} et ${autre}, à distance ${distance}, auraient ${communes.slice(0, -1).join(', ')} et ${communes.at(-1)} en commun.`,
  refuses: (n) => (n > 1 ? `${n} numéros refusés` : n ? 'Un numéro refusé' : 'Aucun numéro refusé.'),

  erreur: 'Le contrôleur a trouvé une erreur dans une coloration.',
  controle: 'Les deux colorations passent le contrôle.',
  egalite: (n) => `Égalité à ${pluriel(n, 'couleur')}.`,
  ecart: (gagnant, n) =>
    gagnant === 'glouton'
      ? `DSATUR dépense ${pluriel(n, 'couleur')} de plus que le glouton.`
      : `Le glouton dépense ${pluriel(n, 'couleur')} de plus que DSATUR.`,
};

const en = {
  lecture: 'Play',
  pause: 'Pause',
  aides: {
    dessiner: 'Tap the sheet to add a vertex. To link two, drag from one to the other or tap them in turn.',
    deplacer: 'Drag a vertex to move it. The colours stay the same: only the edges count.',
    effacer: 'Tap a vertex or an edge to remove it. The letters after it shift by one.',
  },
  invite: 'Tap here to add a vertex',
  pleine: (max) => `The sheet is full: ${max} vertices at most. Erase one to continue.`,
  couleurs: (n) => pluriel(n, 'colour'),
  rang: (etape, n) => `${etape} of ${n}`,
  sommet: (s, ton, voisins) =>
    `Vertex ${s}, ${ton ? `${ton.length > 1 ? 'colours' : 'colour'} ${ton.join(', ')}` : 'not coloured yet'}, ${voisins.length ? `linked to ${voisins.join(', ')}` : 'no edges'}`,

  enumerer(noms) {
    const liste = noms.slice(0, 3);
    if (noms.length > 3) liste.push(noms.length === 4 ? 'one other' : `${noms.length - 3} others`);
    return liste.length > 1 ? `${liste.slice(0, -1).join(', ')} and ${liste.at(-1)}` : liste[0];
  },
  principe: {
    glouton: 'Takes the vertices in letter order and gives each one the smallest numbers allowed.',
    dsatur: 'Takes the vertex that sees the most different colours around it first, then the smallest numbers allowed.',
  },
  recoit: (s) => `${s} gets`,
  ordre: (s, precedent) =>
    precedent ? `It follows letter order: after ${precedent}, it is ${s}’s turn.` : `It follows letter order and starts with ${s}.`,
  dernier: (s) => `${s} is the last vertex to colour.`,
  saturation(s, b, vues, seul) {
    const zone = b === 1 ? 'among its neighbours' : `within distance ${b}`;
    return vues
      ? `${s} sees ${pluriel(vues, 'colour')} ${zone}${seul ? ', more than any other vertex left' : ''}.`
      : `No vertex left sees a colour ${zone}.`;
  },
  parDegre: (s, degre, egaux, vues) =>
    `${vues ? `Tied with ${en.enumerer(egaux)}, ${s}` : s} goes first with ${pluriel(degre, 'edge')}.`,
  parLettre: (s, degre, egaux) =>
    `With ${pluriel(degre, 'edge')}, ${s} ties with ${en.enumerer(egaux)}: the first letter goes first.`,
  refusVoisins: (s, autre) => `${s} and ${autre} are neighbours, and ${autre} already has it.`,
  refusDistance: (s, autre, distance, communes) =>
    `${s} and ${autre}, at distance ${distance}, would share ${communes.slice(0, -1).join(', ')} and ${communes.at(-1)}.`,
  refuses: (n) => (n > 1 ? `${n} numbers refused` : n ? 'One number refused' : 'No number refused.'),

  erreur: 'The checker found an error in a colouring.',
  controle: 'Both colourings pass the check.',
  egalite: (n) => `A tie at ${pluriel(n, 'colour')}.`,
  ecart: (gagnant, n) =>
    gagnant === 'glouton'
      ? `DSATUR spends ${n} more ${n > 1 ? 'colours' : 'colour'} than greedy.`
      : `Greedy spends ${n} more ${n > 1 ? 'colours' : 'colour'} than DSATUR.`,
};

export const TEXTES = { fr, en };
