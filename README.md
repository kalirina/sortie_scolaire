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

## Partie 1 — Gestion du groupe et simulation des affectations

Cette première partie consiste à mettre en place une répartition initiale naïve des chambres : chaque étudiant reçoit sa chambre préférée parmi celles encore disponibles. Le programme permet ensuite de modifier manuellement les affectations en échangeant les chambres entre étudiants et de calculer le nombre de personnes jalouses afin d'évaluer la qualité de la répartition.

### Structure du projet

#### Composants principaux :

- **Configuration** : Configure le nombre d’étudiants.
- **Construction** : Génère une répartition initiale.
- **Student** : Représente un étudiant.
- **RoomAssignment** : Associe chaque étudiant à une chambre.

#### Interface utilisateur :

- **Frontend JavaFX (en développement)** : Interface graphique du logiciel de gestion et de répartition des chambres pour un voyage de groupe.

## Instructions pour lancer le programme

### Prérequis

- Java JDK 21
- JavaFX SDK 21 pour l'interface graphique

Ouvrir un terminal depuis la racine du projet.

### Mode terminal

Compiler les sources de la partie console, puis lancer la classe principale :

```bash
javac -encoding UTF-8 -d bin $(find src/io src/model src/service src/console -name "*.java")
java -cp bin console.Main
```

Sans argument, le programme affiche les instructions permettant de configurer les étudiants, leurs relations et leurs préférences.

Pour charger la configuration depuis un fichier, indiquez son chemin en argument :

```bash
java -cp bin console.Main chemin/vers/configuration.txt
```

Le fichier doit contenir, dans cet ordre, les personnes, les chambres, les relations `deteste`, puis les préférences. Chaque définition doit se terminer par un point. Les noms ne peuvent contenir que des lettres et des chiffres. Exemple :

```text
personne(Alice).
personne(Bob).
chambre(Chambre1).
chambre(Chambre2).
deteste(Alice,Bob).
preferences(Alice,Chambre2,Chambre1).
preferences(Bob,Chambre1,Chambre2).
```

Les lignes vides sont autorisées. Le programme vérifie la syntaxe, l'ordre, les doublons, les références aux personnes et chambres, ainsi que le nombre de définitions. En cas d'erreur, il indique la ligne concernée. Le modèle actuel de l'application limite le groupe à 26 personnes.

### Interface graphique (frontend JavaFX)

En cours de développement.

## Javadoc :

À partir de la racine du projet, générer la documentation HTML :

```bash
javadoc -d docs -encoding UTF-8 -charset UTF-8 -docencoding UTF-8 \
  -private -sourcepath src -subpackages console:io:model:service
```

La documentation est créée dans le dossier `docs/`. Ouvrir ensuite `docs/index.html` dans un navigateur avec :

```bash
open docs/index.html
```

L'option `-private` inclut également les méthodes privées dans la documentation.
