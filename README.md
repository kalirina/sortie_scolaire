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
- JavaFX SDK 21 pour l'interface graphique et la génération complète de la Javadoc
- Make (macOS ou Linux) pour les commandes ci-dessous

Ouvrir un terminal depuis la racine du projet.

### Mode console

La classe principale à exécuter est `console.Main`.

Depuis la racine du projet, compiler et lancer la console :

```bash
make compile-console
make run-console
```

Sans argument, le programme affiche les instructions permettant de configurer les étudiants, leurs relations et leurs préférences. Après la construction de l'affectation initiale, il permet d'échanger manuellement les chambres de deux étudiants, d'afficher le coût de l'affectation ou de quitter le programme.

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
java -cp bin/console console.Main "chemin/vers/configuration.txt"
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

Les lignes vides sont autorisées. Le programme vérifie la syntaxe, l'ordre, les doublons, les références aux personnes et chambres, ainsi que le nombre de définitions. En cas d'erreur, il indique la ligne concernée. Les noms d'origine et leur casse sont conservés. Le modèle et le mode console ne sont plus limités à 26 personnes.

### Interface graphique (frontend JavaFX)

La classe principale de l'interface graphique est `controller.MainApp`.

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
make javadoc JAVAFX_LIB="/chemin/vers/javafx-sdk/lib"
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

### Tests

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

#### Premiers développements de l'interface graphique

Afin d'anticiper la deuxième partie du projet, nous avons commencé à développer l'interface graphique en parallèle de la version console. Nous avons travaillé avec JavaFX, FXML, Scene Builder et CSS afin de construire les premiers écrans et de mettre en place la navigation entre eux.
Nous avons d'abord représenté les étudiants sous la forme de cercles disposés autour d'un centre, les relations d'inimitié étant représentées par des segments. Après avoir envisagé une interaction par glisser-déposer, nous avons choisi de créer une relation en cliquant successivement sur deux étudiants. Cette solution permet de conserver une sélection simple et de gérer facilement sa désactivation.
La suppression des relations a été l'une des premières difficultés rencontrées. Comme les segments étaient fins, il fallait positionner la souris avec beaucoup de précision pour les sélectionner. Nous avons ajouté une seconde ligne transparente, plus épaisse, superposée à la ligne visible, pour faciliter la détection des clics et du survol. Nous avons aussi expérimenté un curseur de suppression personnalisé à partir d'une image PNG, avant de retenir le curseur en forme de croix (`CROSSHAIR`) fourni par JavaFX. Le changement de couleur de la relation au survol aide à identifier celle qui sera supprimée.
Ces premiers développements nous ont permis de mieux comprendre la gestion des événements, le positionnement des composants et la séparation entre le modèle et sa représentation graphique. Ils ont servi de base à l'interface de la deuxième partie du projet.

### Partie 2

Après des échanges au sein du binôme, nous avons décidé de refactoriser le code pour le rendre plus orienté objet, modulaire et extensible. Nous avons introduit plusieurs packages pour organiser les classes selon leurs responsabilités.
Principaux packages et classes :

1. `model` : représentation des entités du domaine (`Student`, `Configuration`, `Relation`, `RoomAssignment`) ;
2. `service` : logique métier pour la répartition des chambres et le calcul de jalousie (`AssignmentService`, `ScoreCalculator`) ;
3. `io` : analyse des saisies, lecture des fichiers de configuration et écriture des solutions (`ConfigurationInput`, `ConfigurationParser`, `AssignmentOutput`) ;
4. `console` : déroulement de l'application en ligne de commande et interactions avec l'utilisateur (`ConsoleController`, `Main`) ;
5. `controller` : gestion de la navigation et des interactions avec les différentes vues JavaFX ;
6. `view` : composants graphiques réutilisables (`StudentNode`, `RoomNode`, `RoomShape`, `RelationEdge`, `PreferenceRow`, `AnimatedBackground`).

#### package model

Nous avons décidé de stocker dans ce package les classes représentant les éléments principaux du problème : les étudiants, les relations, la configuration du groupe et les affectations de chambres. L'ajout de la classe `Relation` a facilité la gestion des liens entre les étudiants. Les classes `Student` et `RoomAssignment` ont également été adaptées pour utiliser des identifiants entiers.

Les identifiants des étudiants et des chambres sont désormais distincts de leurs noms. Les relations, les préférences et les affectations utilisent ces identifiants, ce qui permet de renommer les éléments sans perdre les informations associées. Les préférences sont stockées dans `Student`, tandis que `RoomAssignment` contient uniquement les informations nécessaires à l'affectation.

#### package service

Ce package est responsable de la répartition des chambres. 

La méthode `solveNaive` de `AssignmentService` construit une affectation initiale en attribuant à chaque étudiant sa chambre préférée parmi celles encore disponibles. Il s'agit d'une solution naïve, réalisée sans recherche d'une affectation globalement optimale. 

La méthode `solveApproximated` reprend l'algorithme approximatif proposé dans le sujet. Elle part de l'affectation naïve, puis effectue `k` tentatives d'échange : elle choisit au hasard deux étudiants liés et échange leurs chambres. L'échange est conservé uniquement s'il réduit le nombre d'étudiants jaloux ; sinon, l'affectation précédente est rétablie.

Pour améliorer cette approche, nous avons introduit la méthode `solveOptimized` qui utilise une recherche par échanges avec amélioration. À chaque étape, elle examine toutes les paires d'étudiants et sélectionne l'échange qui réduit le plus le nombre d'étudiants jaloux. Le calcul du score porte seulement sur les étudiants susceptibles d'être affectés par l'échange. La recherche s'arrête lorsque le score est nul ou qu'aucun échange ne permet de l'améliorer. Cette méthode trouve un optimum local, mais ne garantit pas de trouver la meilleure affectation globale.

Nous pré-calculons également une matrice des rangs des chambres pour chaque étudiant, afin de comparer ses préférences sans parcourir sa liste à chaque fois. Seuls les deux étudiants échangés et leurs voisins peuvent voir leur état de jalousie changer. Chaque échange conservé diminue strictement le coût, qui est un entier compris entre 0 et le nombre d'étudiants. L'algorithme termine donc après au plus `n` échanges améliorants. Il explore davantage de paires que la méthode aléatoire entre voisins, mais son temps de calcul dépend de la taille et de la densité du graphe.

Le pseudo-code de l'algorithme optimisé :

```text
Entrée : un groupe E
Résultat : une affectation personne/chambre
S <- solutionNaive(E)
R <- précalculer les rangs des chambres
tant que coût(S) > 0 faire
    S' <- S
    meilleurGain <- 0
    pour chaque paire (p, q) de personnes de E faire
        concernées <- p, q et leurs voisins
        coûtAvant <- nombre de personnes jalouses parmi concernées dans S
        T <- copie de S avec les chambres de p et q échangées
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

Dans l'implémentation, les échanges de test sont annulés immédiatement après leur évaluation, plutôt que de recopier l'affectation pour chaque paire.

`ScoreCalculator` calcule le nombre d'étudiants jaloux pour une affectation donnée : un étudiant est jaloux lorsqu'une personne avec laquelle il est lié occupe une chambre qu'il préfère à la chambre qui lui a été attribuée. 

#### package console

La gestion du programme en mode console n'est plus placée directement dans `Main`, mais dans la classe `ConsoleController`, afin de séparer le point d'entrée de la logique interactive. `Main` contient uniquement la méthode `main`, qui lance le programme, tandis que `ConsoleController` orchestre les interactions avec l'utilisateur et la gestion de la configuration.

La méthode `run` est divisée en deux phases. La première permet de configurer le groupe manuellement ou de charger une configuration depuis un fichier. La seconde construit une affectation initiale naïve. En mode manuel, elle propose le menu de la première partie : échanger les chambres de deux étudiants, afficher le nombre d'étudiants jaloux ou terminer. Après l'importation d'un fichier, elle propose le menu de quatre actions demandé dans la seconde partie : afficher l'affectation et son coût, lancer une résolution automatique, sauvegarder la solution courante ou terminer. La résolution automatique permet de choisir l'algorithme approximatif ou optimisé ; l'algorithme approximatif demande également le nombre d'essais `k`.

#### package io

Dans ce package, nous avons regroupé les classes responsables de la lecture des données et de leur analyse.

`ConfigurationParser` transforme les saisies de la console en informations exploitables, telles que le nombre d'étudiants, les relations et les préférences. Cette organisation sépare la gestion des entrées de la logique métier. Nous avons appris à utiliser `Optional` lorsqu'une saisie peut être valide ou invalide, afin d'éviter l'utilisation de `null`.

`ConfigurationInput` lit un fichier texte, vérifie sa syntaxe et construit l'objet `Configuration`. Cette construction s'effectue en trois étapes : analyse des lignes, vérification de leur validité, puis création de la configuration du groupe. Nous avons utilisé les classes `Pattern` et `Matcher` pour vérifier la syntaxe des lignes du fichier et détecter les correspondances avec les expressions régulières.

`AssignmentOutput` écrit la configuration complète (personnes, chambres, relations, préférences) suivie des affectations courantes au format `affectation(étudiant,chambre).`, conformément au format précisé dans le sujet. Le coût reste affiché dans le programme, sans être ajouté au fichier. Le programme refuse d'utiliser le même fichier que celui de la configuration. La réimportation d'un fichier de solution n'est pas demandée et n'est pas implémentée ; un message explicite distingue ce fichier d'un fichier de configuration.

Nous avons également appris à utiliser des records pour représenter simplement des données associées à une saisie, comme une relation entre deux étudiants ou les préférences d'un étudiant.

### Frontend JavaFX

En complément de la console, nous avons développé une interface graphique en JavaFX pour permettre à l'utilisateur de configurer le groupe et de rechercher une meilleure affectation de manière interactive. Les deux interfaces utilisent les mêmes classes du modèle et les mêmes algorithmes.

Nous avons réalisé les maquettes dans Figma, puis construit les écrans en FXML et défini leur apparence en CSS. Les étudiants sont représentés par des figurines vectorielles colorées et les chambres par des illustrations personnalisées, dont les textiles et les plaques permettent de les identifier.

#### Organisation de l'interface

- **Accueil** : choix entre la configuration manuelle et l'importation d'un fichier texte.
- **Configuration du groupe** : saisie et validation du nombre d'étudiants.
- **Personnalisation** : modification des noms des étudiants et des chambres avec mise à jour des illustrations pendant la saisie et possibilité de rétablir les noms par défaut. Les noms doivent être uniques dans chaque catégorie et alphanumériques.
- **Relations** : représentation du groupe par un graphe non orienté. Les étudiants sont répartis sur un cercle ou une ellipse selon leur nombre et la taille de la fenêtre. La sélection de deux étudiants permet de créer une relation ; un clic sur une arête permet de la supprimer.
- **Préférences** : classement des chambres par glisser-déposer avec animation du déplacement des éléments. La touche Échap permet d'annuler un déplacement en cours. Les figurines restent visibles à gauche pendant le défilement horizontal. Un défilement automatique facilite le déplacement d'une chambre vers le début ou la fin de la liste.
- **Répartition** : affichage de l'affectation actuelle, du score de jalousie et des étudiants jaloux, identifiés visuellement par une aura rouge. Un clic sur une chambre dans la ligne d'un étudiant échange sa chambre avec celle de l'occupant actuel de la chambre sélectionnée. Le score est recalculé après chaque échange.

La résolution automatique est exécutée dans une tâche séparée du fil d'exécution graphique afin de ne pas bloquer l'interface. La nouvelle affectation est conservée uniquement si elle améliore le coût de l'affectation courante. L'utilisateur peut ensuite enregistrer sa solution au format demandé, grâce à un sélecteur de fichiers.

Les vues partagent une même fenêtre dont les dimensions sont conservées lors de la navigation. Les composants graphiques sont réutilisés entre les différents écrans afin de garder une présentation cohérente.

#### Difficultés rencontrées et solutions apportées

Au cours du développement, nous avons dû revoir plusieurs de nos choix techniques pour rendre l'interface plus lisible et plus agréable à utiliser, sans modifier la logique métier.

- **Disposition des étudiants et des relations.** Une disposition circulaire était suffisante pour les petits groupes, mais devenait trop dense lorsque le nombre d'étudiants augmentait. Nous avons choisi une ellipse dont les dimensions s'adaptent à l'espace disponible. Pour éviter que les étudiants soient trop rapprochés dans certaines zones de l'ellipse, nous avons calculé une approximation de son périmètre à partir d'une succession de segments, puis réparti les étudiants à intervalles de longueur approximativement égale. La taille des figurines est également adaptée au nombre d'étudiants, avec des limites pour qu'elles restent suffisamment lisibles sans devenir trop grandes. Nous avons ensuite remplacé les segments des relations par des courbes de Bézier quadratiques (`QuadCurve`), dont la courbure dépend de la distance entre les étudiants sur le périmètre. Plusieurs essais ont été nécessaires pour réduire les superpositions, notamment entre les relations reliant des étudiants proches.

- **Détection des relations et curseur.** Lors du passage des segments aux courbes, nous avons conservé le principe de la zone de détection transparente introduit dans la première partie. Chaque relation est représentée par deux courbes de géométrie identique : une courbe visible de 2 pixels et une courbe transparente de 14 pixels réservée aux interactions. La courbe visible ne reçoit pas les événements de la souris. Au survol, la relation devient rouge et le curseur prend la forme d'une croix. Cela permet de rendre les relations plus fines visuellement tout en facilitant leur suppression.

- **Classement des chambres par glisser-déposer.** La principale difficulté était de faire correspondre la position du curseur à l'indice de destination dans la liste des préférences. Nous avons séparé la position visuelle des chambres de leur ordre réel : les autres chambres se déplacent temporairement grâce à des animations de translation, tandis que la liste n'est modifiée qu'au moment du dépôt. Nous avons utilisé une capture de la chambre sur fond transparent comme image de déplacement afin d'éviter les éléments indésirables de l'aperçu. Lorsque le déplacement est terminé ou annulé, les translations et l'apparence des chambres sont réinitialisées. Nous avons également veillé à ce que le glisser-déposer ne puisse pas transférer une chambre vers la liste de préférences d'un autre étudiant.

- **Défilement et maintien des figurines.** Pour un grand nombre de chambres, les listes de préférences dépassent la largeur de la fenêtre. Faire défiler toute la ligne rendait difficile l'identification de l'étudiant concerné. Nous avons donc compensé le déplacement horizontal des figurines afin de les maintenir à gauche. Un AnimationTimer permet également d'adapter la vitesse du défilement horizontal à la position du curseur pendant un glisser-déposer. L'indice visé est recalculé pendant le défilement. Le fonctionnement reste lié à la zone utile de la liste : le passage du curseur sur la barre de défilement elle-même peut interrompre le défilement automatique.

- **Création des composants vectoriels.** Nous avons réalisé les figurines, les auras de jalousie et les illustrations des chambres dans Figma, puis intégré leurs tracés sous forme de `SVGPath` dans JavaFX. Nous avons séparé les différents éléments des chambres pour pouvoir modifier notamment la couleur de la couverture et celle du coussin indépendamment. Pour afficher les noms sur la plaque de la chambre, nous avons appliqué une transformation de cisaillement (`Shear`) au texte. Nous avons aussi rencontré des problèmes de déplacement involontaire des composants au survol, liés aux variations de leurs dimensions graphiques. Nous avons conservé des conteneurs de dimensions fixes et utilisé des effets d'ombre et des contours pour mettre en évidence les composants sans déplacer les éléments voisins. Les états de sélection, de jalousie et d'attribution sont gérés par des pseudo-classes CSS.

- **Prise en charge des noms alphanumériques.** Le modèle initial utilisait des caractères comme identifiants des étudiants et des entiers pour les chambres. La possibilité d'utiliser des noms quelconques a nécessité une adaptation du modèle, de l'importation, de l'exportation et de l'interface. Nous avons choisi de conserver des identifiants entiers indépendants des noms afin que le renommage ne modifie ni les relations ni les préférences. Dans l'interface, nous avons ajouté un ajustement de la taille du texte en fonction de sa largeur disponible, ainsi qu'une infobulle permettant de consulter un nom long dans son intégralité. Les illustrations de l'écran de personnalisation sont mises à jour dès la saisie.

- **Navigation et redimensionnement.** Le chargement de nouveaux écrans pouvait modifier les dimensions de la fenêtre. Nous avons conservé la même `Scene` et remplacé uniquement sa racine lors de la navigation. Les dimensions initiales, les tailles minimales et les marges ont été harmonisées entre les écrans. Nous avons également travaillé sur la conservation des données lors des retours aux étapes précédentes, notamment entre les relations, la personnalisation et les préférences. L'utilisation d'une feuille de style commune permet de limiter les différences de présentation d'un écran à l'autre.

- **Compatibilité et réactivité.** Nous avons rencontré des avertissements liés à l'écart de version entre Scene Builder et JavaFX, ainsi qu'à certaines propriétés CSS. Nous avons adapté les fichiers FXML et les styles à JavaFX 21. Pour éviter que la recherche d'une meilleure affectation ne bloque le fil d'exécution graphique, nous avons utilisé une `Task` exécutée dans un thread séparé. Les interactions susceptibles de modifier l'affectation sont désactivées pendant le calcul, puis réactivées à sa fin.

#### Choix de conception et limites de l'interface graphique

Pour conserver une représentation lisible du graphe, **la configuration graphique manuelle est limitée à 26 étudiants**. Cette restriction, autorisée par l'enseignant, ne s'applique pas au modèle, au mode console ni à l'importation d'une configuration depuis un fichier.

Les groupes importés de plus de 26 personnes peuvent être affichés, répartis, optimisés et sauvegardés. Dans ce cas, le bouton Retour de l'écran de répartition ramène directement à l'accueil, plutôt qu'aux écrans de configuration.

Les noms longs peuvent être abrégés visuellement, mais leur valeur complète est conservée. Le nombre de composants graphiques et la complexité des calculs peuvent augmenter le temps de traitement pour de très grands groupes.

### Tests

Pour tester les fonctionnalités du programme, nous avons implémenté des tests permettant de détecter les erreurs dans les principales classes. Les tests des deux membres du binôme sont regroupés dans le dossier `tests/`.

Les tests automatiques (`BackTests` et `ExtendedTests`, dans le package `back`) vérifient notamment :

- la configuration manuelle et la validation des saisies en console ;
- la lecture de fichiers valides et le rejet des fichiers invalides ;
- la symétrie des relations et les échanges de chambres ;
- la conservation des identifiants, des relations et des préférences lors du renommage ;
- le calcul de la jalousie et les propriétés des algorithmes ;
- la sauvegarde, la protection du fichier source et les noms alphanumériques ;
- les cas limites : un seul étudiant et les groupes de plus de 26 étudiants.

Nous avons également testé 100 configurations aléatoires de petite taille, générées avec une graine fixe, pour vérifier la validité des affectations, l'absence d'aggravation du coût et l'optimalité locale de la solution optimisée par rapport aux échanges de deux chambres.

Les deux suites automatiques ont été exécutées avec succès sur Java 21 (24 messages de réussite). Les vérifications graphiques sont réalisées manuellement sur JavaFX 21. Les fichiers d'exemple se trouvent dans `tests/configurations/`, et les scénarios de tests graphiques sont décrits dans [tests/manual/FrontendTests.md](tests/manual/FrontendTests.md).

### Fonctionnalités réalisées et limites

Les fonctionnalités demandées dans le sujet ont été implémentées : configuration manuelle et par fichier, validation des données, recherche manuelle ou automatique d'une meilleure solution selon le mode de lancement, calcul du coût et sauvegarde. L'interface graphique complète ces fonctionnalités.

Les principales limites sont l'absence de garantie d'optimalité globale et les performances sur de très grands groupes. La configuration graphique manuelle est limitée à 26 étudiants pour des raisons de lisibilité, sans limitation équivalente lors de l'importation ou en console. La réimportation d'une solution enregistrée n'est pas prise en charge, conformément au périmètre du sujet.
