# 🛰️ Ensemble Dominant dans les graphes géométriques

TME du cours **ANET** (M2 Informatique, Sorbonne Université). Dans ce projet, je cherche des heuristiques pour calculer un **ensemble dominant le plus petit possible** dans un graphe géométrique (*unit disk graph*), en Java.

## Le problème

On me donne un ensemble de points dans le plan et un seuil `edgeThreshold`. Deux points sont reliés si leur distance euclidienne est inférieure ou égale à ce seuil.

Je dois trouver un sous-ensemble **D** de points tel que **chaque point** du graphe soit :
- soit dans D ;
- soit voisin d'un point de D.

L'image que je garde en tête, ce sont des antennes : chaque point de D couvre un disque de rayon `edgeThreshold`, et je veux couvrir tous les points avec le moins d'antennes possible.

Trouver le minimum exact est NP-difficile. Je travaille donc avec des heuristiques et je compare deux choses : la taille de D (le score, plus petit = meilleur) et le temps de calcul.

## Avancement

| Partie | Méthode | État |
|---|---|---|
| 1 | Glouton | ✅ Fait |
| 2 | Local search naïf (règles k = 1 et k = 2) | ✅ Fait |
| 3 | Règle k = 3 avec élagage géométrique (`break` / `continue`) | 🚧 En cours |
| 4 | Découpage du plan (inspiré de Nieberg, Hurink et Kern, 2008) | 🚧 À faire |

## Ce que j'ai implémenté

### 1. Glouton

Tant qu'il reste des points non couverts, j'ajoute à D le point qui couvre le plus de points **encore non couverts**, puis je retire de la liste tous les points de son disque.

Le résultat est toujours valide et rapide à obtenir. En revanche, le glouton ne revient jamais sur ses choix : les premières antennes sont posées sans savoir ce qui viendra après, donc il en reste certaines en trop.

### 2. Local search naïf

Je pars du résultat du glouton, déjà valide, et je l'améliore tant que je peux appliquer une de ces règles :

- **k = 1** : si je peux enlever un sommet de D sans qu'aucun point perde sa couverture, je l'enlève.
- **k = 2** : si je peux remplacer deux sommets `a` et `b` de D par un seul point `v` hors de D en gardant tout couvert, je fais le remplacement.

Après chaque amélioration, je recommence depuis le début. Je m'arrête quand un tour complet ne trouve plus rien (optimum local). Chaque amélioration retire exactement un sommet de D, donc la recherche termine forcément.

Pour accélérer la vérification, je ne revérifie pas tous les points. Seuls ceux du disque de `a` ou de `b` peuvent perdre leur couverture. Je calcule donc les **points perdus** (couverts uniquement par `a` et `b`) avec `lostPoints`, puis je vérifie que le disque de `v` les contient tous avec `coversAll`.

## Résultats

J'ai mesuré ces résultats sur 5 nuages aléatoires de 1000 points avec un seuil de 55 :

| | Glouton | Glouton + local search |
|---|---|---|
| Taille de D | 85 à 95 | 76 à 81 (≈ −15 %) |
| Temps par instance | ≈ 0,15 s | ≈ 1,3 à 2,8 s |

Le local search réduit D d'environ 15 %, mais il est plus de 10 fois plus lent. C'est ce que je veux corriger dans les parties 3 et 4 : la règle naïve teste toutes les paires de sommets, même celles trop éloignées pour qu'un seul point puisse les remplacer.

## Structure du projet

```
├── build.xml                          # fichier Ant (compilation et lancement)
├── input.points                       # points chargés par le viewer
├── jars/supportGUI.jar                # viewer et évaluateur fournis par l'enseignant
└── src/algorithms/DefaultTeam.java    # mon code : calculDominatingSet(...)
```

## Lancer le projet

Il faut un JDK et Ant.

```bash
ant run
```

Une fenêtre s'ouvre avec 1000 points et un seuil de 55. Dans le viewer :

| Touche | Action |
|---|---|
| `d` | lance mon algorithme sur les points affichés |
| `g` | lance mon algorithme sur les 100 instances de test de l'enseignant |
| `r` | génère un nouveau nuage de points |
| `h` `j` `k` `l` | déplace les points |

Le viewer affiche **QC: OK!** si mon ensemble est bien dominant, la taille de D et le temps de calcul. Avec `g`, il affiche le nombre d'échecs (`Total fails`) et la taille moyenne de D (`Average score`).

Sans Ant :

```bash
mkdir -p javabeans
javac -cp "jars/*" -d javabeans src/algorithms/DefaultTeam.java
java -cp "javabeans:jars/*" supportGUI.DiskGraphsViewer -nbPoints 1000 -edgeThreshold 55
```

> Les instances de test sont téléchargées depuis le site de l'enseignant : il faut une connexion Internet pour la touche `g`.

## Référence

T. Nieberg, J. Hurink, W. Kern. *Approximation schemes for wireless networks*. ACM Transactions on Algorithms, 2008.
