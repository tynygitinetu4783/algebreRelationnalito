# FitenySQL — Documentation du langage

## 1. Présentation

FitenySQL est un mini-langage inspiré de SQL et de l'algèbre relationnelle. Il est interprété par un programme Java autonome. Les relations sont conservées en mémoire : aucune base de données externe n'est nécessaire.

## 2. Démarrer

Depuis le dossier du projet :

```bash
javac -encoding UTF-8 -d out src/fitenysql/Main.java
java -cp out fitenysql.Main
```

## 3. Vocabulaire

| Terme SQL / relationnel | Mot FitenySQL | Sens |
|---|---|---|
| SELECT / récupérer | `raisina` | Récupérer des colonnes |
| FROM | `anaty` | Dans la relation |
| WHERE | `izay` | Condition |
| NOT | `tsy` | Négation |
| AND | `ary` | Et |
| OR | `na` | Ou |
| Selection relationnelle | `sivano` | Filtrer des lignes |
| Projection | `fidio_toetra` | Choisir des attributs |
| Domaine | `sehatra` | Valeurs présentes d'un attribut |
| Attributs | `toetra` | Colonnes d'une relation |
| Union | `atambaro` | Réunir deux relations |
| Intersection | `iraisana` | Garder les lignes communes |
| Différence | `esorina` | Garder les lignes de la première absentes de la deuxième |
| Produit cartésien | `ampitomboina` | Combiner chaque ligne avec chaque ligne |
| Jointure | `ampiaraho` | Associer selon deux attributs |
| Division | `zaraina` | Chercher les éléments associés à tous les éléments de l'autre relation |
| Renommage | `ovao_anarana` | Copier une relation sous un autre nom |

## 4. Relations de démonstration

Le programme charge automatiquement trois relations :

### patient

| id | nom | age | genre |
|---:|---|---:|---|
| 1 | Ali | 22 | M |
| 2 | Sara | 17 | F |
| 3 | Jean | 30 | M |
| 4 | Mira | 25 | F |

### patient_m et patient_f

Ces deux relations de démonstration ont les mêmes attributs que `patient` et permettent de tester les opérations ensemblistes.

- `patient_m` contient les patients de genre M.
- `patient_f` contient les patients de genre F.

### cours

| cours |
|---|
| SQL |
| Java |

### inscription

| id_patient | cours |
|---:|---|
| 1 | SQL |
| 1 | Java |
| 2 | SQL |
| 2 | Java |
| 3 | SQL |

## 5. Commandes

### Lire toutes les colonnes

```text
raisina * anaty patient
```

### Lire un ou plusieurs attributs

```text
raisina nom anaty patient
raisina nom,age anaty patient
```

### Ajouter une condition

```text
raisina * anaty patient izay age > 18
```

### Négation, ET, OU

```text
raisina * anaty patient izay tsy age = 18
raisina * anaty patient izay age > 18 ary genre = 'M'
raisina * anaty patient izay age > 18 na genre = 'F'
```

Les conditions simples acceptent `=`, `!=`, `<>`, `<`, `>`, `<=`, `>=`.

### Sélection relationnelle

```text
sivano age > 18 anaty patient
```

### Projection relationnelle

```text
fidio_toetra nom,genre anaty patient
```

### Attributs et domaine

```text
toetra anaty patient
sehatra genre anaty patient
```

`sehatra` affiche les valeurs distinctes présentes dans les données de l'attribut.

### Union, intersection et différence

```text
atambaro patient_m ary patient_f
iraisana patient ary patient_m
esorina patient ary patient_m
```

Les deux relations doivent avoir exactement les mêmes attributs dans le même ordre.

### Produit cartésien

```text
ampitomboina patient ary cours
```

Les noms d'attributs doivent être différents. Si deux attributs ont le même nom, renommer une relation ou ses attributs avant le produit.

### Jointure

```text
ampiaraho inscription amin'ny patient amin'ny id_patient=id
```

La commande associe les lignes lorsque `inscription.id_patient` est égal à `patient.id`.

### Division

```text
zaraina inscription amin'ny cours
```

La division utilise les attributs communs aux deux relations. Ici, elle retourne les `id_patient` inscrits à tous les cours de la relation `cours`.

### Renommage d'une relation

```text
ovao_anarana patient atao marary
```

Cela crée une nouvelle relation appelée `marary`. La relation `patient` originale reste disponible.

## 6. Commandes générales

| Commande | Action |
|---|---|
| `fanampiana` | Afficher l'aide |
| `ohatra` | Afficher des exemples |
| `relations` | Afficher les relations disponibles |
| `mivoaka` | Quitter le programme |

## 7. Limites de cette version

- Les données sont chargées en mémoire au démarrage.
- Les modifications ne sont pas sauvegardées après fermeture du programme.
- Les conditions prennent en charge une comparaison simple, `tsy`, `ary` et `na`.
- Les parenthèses dans les conditions, les fonctions SQL, les tris et les agrégats ne sont pas encore implémentés.
- Le renommage actuel concerne les relations, pas les attributs.
- La division attend des attributs communs entre les deux relations.
