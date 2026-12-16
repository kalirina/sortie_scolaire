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

### Testes

Pour exécuter les tests unitaires, utilisez la commande suivante depuis la racine du projet :

```bash
make test
```

## Bilan du projet

### Partie 1

La première partie du projet consistait à développer la gestion de la configuration du groupe et la simulation de la répartition des chambres avec un algorithme naïf.  
La couche métier se trouvait dans un seul package nommé `part_1`, qui contenait les classes suivantes :
1. `Configuration` : ajout des préférences et des relations.
2. `Construction` : simulation de la répartition des chambres avec un algorithme naïf, gestion des échanges de chambres et calcul de la jalousie.
3. `Main` : gestion de l'affichage et des interactions depuis la console.
4. `RoomAssignment` : stockage de l'affectation des chambres, attribution d'une chambre à un étudiant et échange de chambres.
5. `Student` : représentation d'un étudiant avec son identifiant et ses préférences.

Les remarques formulées dans le feedback de l'enseignant de la première partie ont été prises en compte, notamment :
- la suppression des messages restés affichés après une saisie incorrecte (Nous sommes desolées que cela a arrivé) ;
- l'application de la convention camelCase et l'utilisation de noms de variables et de méthodes plus informatifs ;
- le découpage des méthodes longues en méthodes plus courtes afin d'améliorer la lisibilité ;
- l'ajout de limites permettant d'éviter les boucles infinies dans les options 1 et 2 de la configuration ;
- l'amélioration du stockage des préférences ;
- l'utilisation de Javadoc ;
- l'attention portée aux fichiers inutiles présents dans le dépôt.

### Partie 2

Après des échanges au sein du binôme, nous avons décidé de refactoriser le code pour le rendre plus orienté objet, modulaire et extensible. Nous avons introduit plusieurs packages pour organiser les classes selon leurs responsabilités.
Principaux packages et classes :

1. `model` : représentation des entités du domaine (`Student`, `Configuration`, `Relation`, `RoomAssignment`) ;
2. `service` : logique métier pour la répartition des chambres et le calcul de jalousie (`AssignmentService`, `ScoreCalculator`) ;
3. `io` : analyse des saisies, lecture des fichiers de configuration et écriture des solutions (`ConfigurationInput`, `ConfigurationParser`, `AssignmentOutput`) ;
4. `console` : déroulement de l'application en ligne de commande et interactions avec l'utilisateur (`ConsoleController`, `Main`).

#### package model

Nous avons décidé de stocker dans ce package les classes représentant les éléments principaux du problème : les étudiants, les relations, la configuration du groupe et les affectations de chambres. L'ajout de la classe `Relation` a facilité la gestion des liens entre les étudiants. Les classes `Student` et `RoomAssignment` ont subi moins de modifications lors de la refactorisation.

#### package service

Ce package est responsable de la répartition des chambres. 

La méthode `solveNaive` de `AssignmentService` construit une affectation initiale en attribuant à chaque étudiant sa chambre préférée parmi celles encore disponibles. Il s'agit d'une solution naïve, réalisée sans recherche d'une affectation globalement optimale. 

La méthode `solveApproximated` reprend l'algorithme approximatif proposé dans le sujet. Elle part de l'affectation naïve, puis effectue `k` tentatives d'échange : elle choisit au hasard deux étudiants liés et échange leurs chambres. L'échange est conservé uniquement s'il réduit le nombre d'étudiants jaloux ; sinon, l'affectation précédente est rétablie.

Pour améliorer cette approche, nous avons introduit la méthode `solveOptimized` qui utilise une recherche par échanges avec amélioration. À chaque étape, elle examine toutes les paires d'étudiants et sélectionne l'échange qui réduit le plus le nombre d'étudiants jaloux. Le calcul du score porte seulement sur les étudiants susceptibles d'être affectés par l'échange. La recherche s'arrête lorsqu'aucun échange ne permet d'améliorer le score. Cette méthode trouve un optimum local, mais ne garantit pas de trouver la meilleure affectation globale.

Le pseudo-code de l'algorithme optimisé :

```text
Entrée : un groupe E
Résultat : une affectation personne/chambre
S <- solutionNaive(E)
tant que coût(S) > 0 faire
    S' <- S
    meilleurGain <- 0
    pour chaque paire (p, q) de personnes de E faire
        concernées <- p, q et leurs voisins
        coûtAvant <- nombre de personnes jalouses parmi concernées dans S
        T <- échanger les chambres de p et q dans S
        gain <- coûtAvant - nombre de personnes jalouses parmi concernées dans T
        si gain > meilleurGain alors
            meilleurGain <- gain
            S' <- T
        fin si
    fin pour
    si S' = S alors arrêter
    S <- S'
fin tant que
retourner S
```

`ScoreCalculator` calcule le nombre d'étudiants jaloux pour une affectation donnée : un étudiant est jaloux lorsqu'une personne avec laquelle il est lié occupe une chambre qu'il préfère à la chambre qui lui a été attribuée. 

#### package console

La gestion du programme en mode console n'est plus placée directement dans `Main`, mais dans la classe `ConsoleController`, afin de séparer le point d'entrée de la logique interactive. `Main` contient uniquement la méthode `main`, qui lance le programme, tandis que `ConsoleController` orchestre les interactions avec l'utilisateur et la gestion de la configuration.

La méthode `run` est divisée en deux phases. La première permet de configurer le groupe manuellement ou de charger une configuration depuis un fichier. La seconde construit une affectation initiale naïve et propose un menu de quatre actions : afficher l'affectation et son coût, lancer une résolution automatique, sauvegarder la solution courante ou terminer. La résolution automatique permet de choisir l'algorithme approximatif ou optimisé ; l'algorithme approximatif demande également le nombre d'essais `k`.

#### package io

Dans ce package, nous avons regroupé les classes responsables de la lecture des données et de leur analyse.

`ConfigurationParser` transforme les saisies de la console en informations exploitables, telles que le nombre d'étudiants, les relations et les préférences. Cette organisation sépare la gestion des entrées de la logique métier. Nous avons appris à utiliser `Optional` lorsqu'une saisie peut être valide ou invalide, afin d'éviter l'utilisation de `null`.

`ConfigurationInput` lit un fichier texte, vérifie sa syntaxe et construit l'objet `Configuration`. Cette construction s'effectue en trois étapes : analyse des lignes, vérification de leur validité, puis création de la configuration du groupe. Nous avons utilisé les classes `Pattern` et `Matcher` pour vérifier la syntaxe des lignes du fichier et détecter les correspondances avec les expressions régulières.

`AssignmentOutput` écrit la solution courante et son coût dans le fichier choisi par l'utilisateur, au format `affectation(étudiant,chambre).` suivi de `cout(coût).`. Le programme refuse d'utiliser le même fichier que celui de la configuration.

Nous avons également appris à utiliser des records pour représenter simplement des données associées à une saisie, comme une relation entre deux étudiants ou les préférences d'un étudiant.

### Frontend JavaFX

...

### Testes

Pour tester les fonctionnalités du programme, nous avons implémenté des tests permettant de détecter les erreurs dans les principales classes. Ils se trouvent dans le package `testes`.