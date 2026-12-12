# FitenySQL — Documentation du langage

## 1. Présentation

FitenySQL est un langage inspiré de SQL, utilisant du vocabulaire malgache pour effectuer des opérations sur des relations (tables), des attributs (colonnes) et des tuples (lignes).

Le langage est exécuté dans un terminal par un programme Java autonome, sans connexion à une base de données.

L'objectif est de reproduire les opérations de l'algèbre relationnelle à partir de commandes simples.

## 2. Vocabulaire général

| SQL / Algèbre relationnelle | Mot dans FitenySQL | Signification |
|---|---|---|
| SELECT | `raisina` | Sélectionner / récupérer |
| FROM | `anaty` | Dans / depuis |
| WHERE | `izay` | Dont / qui respecte |
| NOT | `tsy` | Ne pas |
| AND | `ary` | Et |
| OR | `na` | Ou |
| DISTINCT | `tsy_miverina` | Sans doublons |
| AS | `atao` | Renommer en |
| ORDER BY | `alamino` | Trier par |
| ASC | `miakatra` | Ordre croissant |
| DESC | `midina` | Ordre décroissant |
| JOIN | `ampiaraho` | Joindre / associer |
| ON | `amin'ny` | Sur la condition |
| GROUP BY | `vondroy` | Regrouper par |
| HAVING | `izay_vondrona` | Condition sur les groupes |
| ALL | `rehetra` | Tous |
| EXISTS | `misy` | Il existe |
| NOT EXISTS | `tsy_misy` | Il n'existe pas |

## 3. Exemples de commandes

### Récupérer toutes les colonnes

SQL :
```sql
SELECT * FROM patient;
```

FitenySQL :
```text
raisina * anaty patient
```

### Récupérer un attribut précis

SQL :
```sql
SELECT nom FROM patient;
```

FitenySQL :
```text
raisina nom anaty patient
```

### Ajouter une condition

SQL :
```sql
SELECT * FROM patient WHERE age > 18;
```

FitenySQL :
```text
raisina * anaty patient izay age > 18
```

### Utiliser NOT

SQL :
```sql
SELECT * FROM patient WHERE NOT age = 18;
```

FitenySQL :
```text
raisina * anaty patient izay tsy age = 18
```

### Utiliser AND

SQL :
```sql
SELECT * FROM patient WHERE age > 18 AND genre = 'M';
```

FitenySQL :
```text
raisina * anaty patient izay age > 18 ary genre = 'M'
```

### Utiliser OR

SQL :
```sql
SELECT * FROM patient WHERE age > 18 OR genre = 'F';
```

FitenySQL :
```text
raisina * anaty patient izay age > 18 na genre = 'F'
```

## 4. Vocabulaire de l'algèbre relationnelle

| Concept | Vocabulaire FitenySQL | Description |
|---|---|---|
| Relation | `fifandraisana` | Une table |
| Tuple | `andalana` | Une ligne |
| Attribut | `toetra` | Une colonne |
| Domaine | `sehatra` | Ensemble des valeurs possibles d'un attribut |
| Sélection | `sivano` | Sélectionner des lignes selon une condition |
| Projection | `fidio_toetra` | Garder certains attributs |
| Union | `atambaro` | Réunir deux relations |
| Intersection | `iraisana` | Garder les éléments communs |
| Différence | `esorina` | Garder les éléments présents dans une relation mais pas dans l'autre |
| Produit cartésien | `ampitomboina` | Combiner toutes les lignes de deux relations |
| Jointure | `ampiaraho` | Associer des lignes selon une condition |
| Division | `zaraina` | Trouver les éléments associés à tous les éléments d'une autre relation |
| Renommage | `ovao_anarana` | Changer le nom d'une relation ou d'un attribut |

## 5. Règles générales

- Les noms des relations et des attributs restent libres.
- Les mots-clés du langage sont écrits en minuscules.
- `*` représente tous les attributs.
- Les chaînes de caractères sont entourées de guillemets simples.
- Les conditions utilisent les opérateurs habituels : `=`, `!=`, `<>`, `<`, `>`, `<=`, `>=`.
- Une commande correspond à une opération effectuée sur les données en mémoire.

## 6. Exemple complet

Commande FitenySQL :

```text
raisina nom anaty patient izay age > 18
```

Interprétation :

1. `raisina` : récupérer des données.
2. `nom` : récupérer uniquement l'attribut nom.
3. `anaty patient` : travailler sur la relation patient.
4. `izay age > 18` : conserver uniquement les lignes dont l'âge est supérieur à 18.

Résultat attendu : la liste des noms des patients ayant plus de 18 ans.
