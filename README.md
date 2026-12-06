# Guide d'utilisation du TME : Ensemble Dominant (ANET)

## 1. Contenu du dossier

```
TME_domSetDiskGraphs_20261130/
├── build.xml                  ← fichier Ant : compile et lance tout
├── input.points               ← les points affichés par le viewer (un point "x y" par ligne)
├── jars/supportGUI.jar        ← code du prof : viewer, évaluateur, générateur (on n'y touche pas)
├── META-INF/MANIFEST.MF
└── src/algorithms/DefaultTeam.java   ← LE SEUL fichier à modifier
```

On écrit uniquement la méthode `calculDominatingSet(points, edgeThreshold)` dans `DefaultTeam.java`. Le jar du prof l'appelle, puis vérifie et affiche le résultat.

## 2. Prérequis

- Un JDK (Java) et **Ant**.
  - Linux : `sudo apt install default-jdk ant`
  - Mac : `brew install ant`
- Toutes les commandes se lancent **depuis le dossier du TME**.

## 3. Les commandes Ant (`build.xml`)

| Commande | Effet |
|---|---|
| `ant` ou `ant compile` | Compile `src/` dans le dossier `javabeans/` |
| `ant run` | Compile puis ouvre le **viewer** (1000 points, seuil 55). **C'est la commande principale** |
| `ant rand` | Génère un nouveau `input.points` aléatoire |
| `ant goTest` | Lance l'évaluateur sur les tests (voir le bug au §6) |
| `ant clean` | Supprime `javabeans/` et les fichiers `*~` |
| `ant dist` | Emballe le dossier dans un `.jar` (pour le rendu) |

### Sans Ant

```bash
mkdir -p javabeans
javac -cp "jars/*" -d javabeans src/algorithms/DefaultTeam.java
java -cp "javabeans:jars/*" supportGUI.DiskGraphsViewer -nbPoints 1000 -edgeThreshold 55
```

Sous Windows, remplacer `:` par `;` dans le classpath.

## 4. Utiliser le viewer (`ant run`)

### Touches clavier

| Touche | Action |
|---|---|
| `d` | Lance **ton** `calculDominatingSet` sur les points affichés |
| `g` | Lance ton algo sur les **100 tests** du prof |
| `r` | Génère un nouveau nuage de points |
| `h` `j` `k` `l` | Déplace les points |

### Lire le résultat

Après `d` :
- **QC: OK!** : ton ensemble couvre bien tous les points. **QC: KO...** : il manque des points couverts.
- **Taille de l'ensemble** : |D|, c'est le score (**plus petit = meilleur**).
- **Temps de calcul** : en millisecondes.

Après `g` :
- **Total fails** : nombre de tests où ton résultat n'est pas un ensemble dominant (ou où ton code a planté). L'objectif est **0**.
- **Average score** : taille moyenne de D sur les tests réussis. **NaN** veut dire 0 test réussi (division 0/0).

> L'évaluateur du prof (`Evaluator.isValide`) vérifie seulement que chaque point est à distance ≤ seuil d'un point de ton résultat. Le score, c'est simplement `résultat.size()`.

## 5. Démarche de travail

1. Modifier `calculDominatingSet` dans `DefaultTeam.java`.
2. `ant run`
3. Appuyer sur **`d`** : vérifier **QC: OK!** et noter la taille.
4. Appuyer sur **`g`** : vérifier **Total fails: 0** et noter l'**Average score**.
5. Recommencer avec une meilleure heuristique.

Note ton Average score et ton temps à chaque partie pour pouvoir comparer.

## 6. Pièges rencontrés

### a) Le canevas d'origine ne calcule rien

Le fichier fourni contient un bloc entre `//REMOVE >>>>>` et `//<<<<< REMOVE` qui renvoie juste les points moins le premier tiers. **À supprimer** et remplacer par ton algorithme.

### b) `readFromFile = true` → 100 fails

```java
boolean readFromFile=true;
if (readFromFile) return readFromFile("output0.points");
```

Avec `true`, la fonction **renvoie un fichier sauvegardé au lieu de calculer**. Si le fichier n'existe pas (message *Input file not found.*), elle renvoie une **liste vide**, donc fail sur tous les tests et Average score = NaN. → Supprimer ces lignes ou mettre `false`.

### c) `saveToFile` pendant les tests

`saveToFile("output", result)` crée un nouveau fichier `outputN.points` **à chaque appel**. Avec `g`, ça crée 100 fichiers. Ne l'appeler que si tu veux garder un résultat précis.

### d) `ant goTest` → classe introuvable

`build.xml` lance `algorithms.TestBedEvaluator`, mais dans le jar la classe s'appelle `supportGUI.TestBedEvaluator`. Si tu as une erreur *class not found*, corrige la ligne dans `build.xml` :

```xml
<java classname="supportGUI.TestBedEvaluator" classpath="${build}/:jars/*" fork="true">
```

La touche `g` dans le viewer fait le même travail, sans ce problème.

### e) Les tests viennent d'Internet

Les tests sont téléchargés depuis le site du prof (`perso.lip6.fr/binh-minh.bui-xuan/...`). Il faut donc une connexion. Sur les machines **PPTI** de la fac, décommenter `-proxyPPTI` dans la cible `run` de `build.xml` pour passer par le proxy de l'université.

## 7. Où en est le code

### Partie 1 : Glouton ✅

Tant qu'il reste des points non couverts (`rest`), on ajoute à D le point qui couvre le plus de points **non couverts**, puis on retire de `rest` tout ce qu'il couvre.

- Toujours valide, rapide (≈ 0,15 s pour 1000 points).
- Ne revient jamais sur ses choix, donc laisse des antennes en trop.

### Partie 2 : Local search naïf ✅

On part du résultat du glouton (déjà valide) et on l'améliore :

```
improved = true
tant que improved :
    improved = false
    Règle k=1 : si un sommet a de D peut être enlevé sans perdre de couverture → on l'enlève, improved = true, on recommence
    Règle k=2 : si deux sommets a, b de D peuvent être remplacés par un point v hors de D → on remplace, improved = true, on recommence
fin quand un tour entier ne trouve rien (optimum local)
```

Fonctions utiles :
- `lostPoints(points, others, a, b, t)` : les points du disque de `a` ou `b` qui ne sont couverts par **aucune autre** antenne. Les points loin de `a` et `b` sont sautés avec `continue`, puisque leur couverture ne dépend pas de `a` ni de `b`.
- `coversAll(v, lost, t)` : est-ce que le disque de `v` contient tous les points perdus ?

Résultats mesurés sur 5 nuages aléatoires de 1000 points (seuil 55), pas sur les tests du prof :

| | Glouton | Glouton + local search |
|---|---|---|
| \|D\| | 85 à 95 | 76 à 81 (≈ −15 %) |
| Temps | ≈ 0,15 s | ≈ 1,3 à 2,8 s |

Avec `g` sur 100 tests, il faut compter quelques minutes.

### Parties 3 et 4 : à faire

- **Partie 3** : règle k = 3 (3 sommets → 2) avec des `break`/`continue` géométriques pour ne pas tester les triplets trop éloignés.
- **Partie 4** : découper le plan en morceaux (idée de Nieberg, Hurink et Kern) pour faire la recherche localement, puis mesurer le gain de temps.

## 8. Rappel Java : `continue` et `break`

| Instruction | Effet |
|---|---|
| `continue` | Abandonne **ce tour** de boucle et passe à l'élément suivant |
| `break` | Sort **complètement** de la boucle |
| `break search;` | Sort de la boucle étiquetée `search:` (utile pour sortir de plusieurs boucles imbriquées) |
