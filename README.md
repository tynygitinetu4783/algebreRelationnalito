# FitenySQL

Mini interpréteur de langage malgache inspiré de SQL et de l'algèbre relationnelle, écrit en Java pur, sans base de données.

## Prérequis

- JDK 17 ou plus récent.

Vérifier :
```bash
java -version
javac -version
```

## Compilation et exécution

À la racine du projet :
```bash
javac -encoding UTF-8 -d out src/fitenysql/Main.java
java -cp out fitenysql.Main
```

## Premier test

```text
fitenysql> raisina * anaty patient
fitenysql> raisina nom anaty patient izay age > 18
fitenysql> zaraina inscription amin'ny cours
fitenysql> mivoaka
```

Voir `LANGAGE.md` pour le vocabulaire, toutes les commandes et les limites connues.
