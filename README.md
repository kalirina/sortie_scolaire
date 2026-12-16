# Organisation des chambres pour un voyage de groupe

**Projet de Programmation Avancée et Applications**  
**Licence 3 Informatique et applications — Université Paris Cité**
**Année 2026/2027**

**Réalisé par :**
- Irina Kalinina
- Dina Shubina

**Dépôt GitHub :** [kalirina/sortie_scolaire](https://github.com/kalirina/sortie_scolaire)  
**Maquettes Figma :** [Sortie scolaire](https://www.figma.com/design/KLkJBg9IFgI55PNTIHFXuP/Sortie-scolaire?node-id=0-1&t=iex4tcu0l8UflM8y-1)

---

Ce projet consiste à développer un logiciel permettant de gérer les relations et les préférences entre les membres d’un groupe afin de simuler et d’optimiser l’attribution des chambres lors d’un voyage, en minimisant le nombre de personnes jalouses.

## Instructions pour lancer le programme

### Prérequis

- Java JDK 21
- JavaFX SDK 21 pour l'interface graphique

Ouvrir un terminal depuis la racine du projet.

### Mode console

Depuis la racine du projet, compiler et lancer la console :

```bash
make compile-console
make run-console
```

Sans argument, le programme affiche les instructions permettant de configurer les étudiants, leurs relations et leurs préférences.

Pour charger la configuration depuis un fichier, indiquez son chemin avec `ARGS` :

```bash
make run-console ARGS="chemin/vers/configuration.txt"
```

Vous pouvez aussi compiler et lancer la console sans Makefile, depuis la racine du projet :

```bash
mkdir -p bin/console
javac -encoding UTF-8 -d bin/console $(find src/io src/model src/service src/console -name "*.java")
java -cp bin/console console.Main
```

Pour charger un fichier de configuration sans Makefile, ajoutez son chemin à la commande de lancement :

```bash
java -cp bin/console console.Main chemin/vers/configuration.txt
```

Le fichier doit contenir, dans cet ordre, les personnes, les chambres, les relations `deteste`, puis les préférences. Chaque définition doit se terminer par un point. Les noms ne peuvent contenir que des lettres et des chiffres. Exemple :

```text
personne(A).
personne(B).
chambre(1).
chambre(2).
deteste(A,B).
preferences(A,1,2).
preferences(B,1,2).
```

Les lignes vides sont autorisées. Le programme vérifie la syntaxe, l'ordre, les doublons, les références aux personnes et chambres, ainsi que le nombre de définitions. En cas d'erreur, il indique la ligne concernée. Le modèle actuel de l'application limite le groupe à 26 personnes.

### Interface graphique (frontend JavaFX)

Pour compiler et lancer l'interface :

```bash
make compile-frontend
make run-frontend
```

Le Makefile cherche JavaFX dans `$(HOME)/javafx-sdk-21/lib` par défaut. Si le SDK est installé ailleurs, indiquez son dossier `lib` :

```bash
make run-frontend JAVAFX_LIB="/chemin/vers/javafx-sdk/lib"
```

### Javadoc

À partir de la racine du projet, générer la documentation HTML :

```bash
make javadoc
```

La documentation est créée dans le dossier `docs/`. Ouvrir ensuite `docs/index.html` dans un navigateur avec :

```bash
open docs/index.html
```

L'option `-private` inclut également les méthodes privées dans la documentation.

### Nettoyage

Pour supprimer les fichiers compilés et la documentation générée :

```bash
make clean
```

## Structure du projet

### Parties 1 et 2

ce que etait developpe lors de la 1 partie et apres

### Composants principaux :

Diagramme de classes UML et explication des choix de développement (types Optional, record et patrons de conception) : à déplacer éventuellement vers la Javadoc.

### Interface utilisateur :

- **Frontend JavaFX (en développement)** : Interface graphique du logiciel de gestion et de répartition des chambres pour un voyage de groupe.

### Documentation :

Réalisé avec Javadoc