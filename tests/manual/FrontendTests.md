# Tests manuels de l'interface JavaFX

Lancer depuis la racine du projet avec Java 21 et JavaFX 21 :

```bash
make frontend JAVAFX_LIB="/chemin/vers/javafx-sdk/lib"
```

Les tests ci-dessous complètent les tests automatiques de la couche métier
(`make test`). Ils sont à réaliser sur une machine disposant de JavaFX.
La réussite d'un test automatique ne prouve pas le bon fonctionnement visuel.

| Test | Manipulation | Résultat attendu |
|---|---|---|
| Démarrage | Lancer l'application, ouvrir la configuration manuelle et revenir. | Navigation correcte, taille de fenêtre conservée et absence d'erreur. |
| Taille du groupe | Saisir successivement 0, -1, abc, 1.5, 27, puis 26. | Les cinq premières saisies sont refusées ; 26 est accepté. |
| Personnalisation | Créer quatre étudiants, modifier les noms des étudiants et des chambres. | Les figurines et les plaques reflètent la saisie ; les noms sont conservés après validation. |
| Validation des noms | Saisir un doublon, un nom vide ou un nom contenant un espace. | Un message d'erreur indique que les noms doivent être uniques et alphanumériques. |
| Réinitialisation | Cliquer sur « Rétablir les noms par défaut ». | Les étudiants sont nommés A, B, C, D et les chambres 1, 2, 3, 4. |
| Relations | Cliquer sur deux étudiants, tenter de recréer la même relation, puis cliquer sur l'arête pour la supprimer. | Une seule relation est affichée ; elle peut être supprimée. |
| Préférences | Déplacer une chambre, commencer un autre déplacement puis appuyer sur Échap. | Le premier déplacement est conservé ; le déplacement annulé ne modifie pas l'ordre. |
| Navigation | Valider une configuration et revenir aux préférences, relations puis à la personnalisation. | Les préférences, relations et noms validés sont conservés. |
| Défilement | Créer 26 étudiants, défiler horizontalement et verticalement ; déplacer une chambre vers le bord droit. | Étudiants maintenus à gauche, lignes alignées, défilement horizontal pendant le déplacement. |
| Importation valide | Importer `tests/configurations/valid/groupe_4.txt`. | Les quatre étudiants et les quatre chambres sont affichés avec leurs noms d'origine ; coût initial de 2. |
| Échange manuel | Sur le groupe importé précédent, cliquer sur Paris dans la ligne d'Alice. | Alice reçoit Paris, Didi reçoit Lyon ; le coût devient 1. |
| Optimisation | Cliquer sur « Optimiser » sur une affectation non optimale. | L'interface reste réactive ; le coût ne peut pas augmenter et chaque chambre reste attribuée une seule fois. |
| Sauvegarde | Enregistrer l'affectation dans un nouveau fichier temporaire, puis vérifier son contenu. | Déclarations, relations, préférences et affectations sont conservées ; pas de ligne cout ; aucune chambre en double. |
| Protection de la source | Tenter d'enregistrer au même chemin que le fichier importé, après confirmation éventuelle du sélecteur. | L'enregistrement est refusé et le fichier initial est inchangé. |
| Importation invalide | Importer `tests/configurations/invalid/invalid_syntaxe.txt`, puis tenter d'importer une solution enregistrée. | Messages explicites ; le premier signale la ligne invalide, le second précise qu'une solution ne peut pas être importée. |
| Grand groupe importé | Importer `tests/configurations/valid/groupe_30.txt`, parcourir les lignes puis cliquer sur Retour. | 30 étudiants sont accessibles sans passer par la configuration manuelle ; Retour ouvre l'accueil. |
| Petit groupe importé | Importer à nouveau `groupe_4.txt` puis cliquer sur Retour. | Retour ouvre les préférences et non l'accueil. |
| Redimensionnement | Réduire puis agrandir la fenêtre sur les différents écrans. | Les commandes restent accessibles ; les zones de défilement et le graphe s'adaptent. |

Ne pas conserver les fichiers de solution temporaires dans le dépôt.
