package back;

import io.AssignmentOutput;
import io.ConfigurationInput;
import model.Configuration;
import model.RoomAssignment;
import service.AssignmentService;
import service.ScoreCalculator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Vérifie les échanges, la personnalisation, les entrées-sorties
 * et les propriétés des algorithmes utilisés par les deux interfaces.
 */
public class ExtendedTests {

    private static final AssignmentService SERVICE = new AssignmentService();
    private static final ScoreCalculator SCORE = new ScoreCalculator();

    /**
     * Exécute les tests complémentaires.
     *
     * @param args arguments non utilisés
     * @throws IOException si un fichier de test ne peut pas être lu ou écrit
     */
    public static void main(String[] args) throws IOException {
        System.out.println("=== Tests complémentaires ===");
        relationTests();
        swapTests();
        singleStudentTest();
        jealousyTest();
        renameTests();
        fixtureTests();
        saveTests();
        consoleTests();
        optimizationTests();
    }

    /**
     * Vérifie une condition et interrompt les tests en cas d'échec.
     *
     * @param condition condition attendue
     * @param message description de l'échec
     */
    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    /**
     * Crée un groupe de quatre étudiants avec les préférences 1, 2, 3, 4.
     *
     * @return configuration complète
     */
    private static Configuration createGroup() {
        Configuration configuration = new Configuration();
        check(configuration.demarrer(4), "Impossible de créer le groupe.");
        for (int id : configuration.getStudentIds()) {
            check(configuration.setPreferences(id, List.of(1, 2, 3, 4)), "Préférences refusées.");
        }
        return configuration;
    }

    /**
     * Vérifie la symétrie des relations, les doublons et les suppressions.
     */
    private static void relationTests() {
        Configuration configuration = createGroup();
        check(configuration.newRelation(0, 1), "Ajout refusé.");
        check(configuration.containsRelation(1, 0), "Relation non symétrique.");
        check(!configuration.newRelation(1, 0), "Relation en double acceptée.");
        check(!configuration.newRelation(0, 0), "Relation avec soi-même acceptée.");
        check(!configuration.newRelation(0, 99), "Étudiant inconnu accepté.");
        check(configuration.removeRelation(1, 0), "Suppression refusée.");
        check(configuration.getRelations().isEmpty(), "Relation non supprimée.");
        System.out.println("RÉUSSI : symétrie, validation et suppression des relations.");
    }

    /**
     * Vérifie qu'un échange manuel conserve une affectation bijective.
     */
    private static void swapTests() {
        Configuration configuration = createGroup();
        RoomAssignment assignment = SERVICE.solveNaive(configuration);
        assignment.swap(0, 3);
        check(assignment.roomOf(0) == 4 && assignment.roomOf(3) == 1, "Échange incorrect.");
        check(assignment.roomOf(1) == 2 && assignment.roomOf(2) == 3, "Des chambres non concernées ont changé.");
        checkAssignment(configuration, assignment);
        assignment.swap(0, 3);
        check(assignment.getAssignments().equals(SERVICE.solveNaive(configuration).getAssignments()), "L'échange inverse ne rétablit pas l'affectation.");
        System.out.println("RÉUSSI : échange manuel et conservation de l'unicité des chambres.");
    }

    /**
     * Vérifie le cas limite d'un groupe composé d'un seul étudiant.
     */
    private static void singleStudentTest() {
        Configuration configuration = new Configuration();
        check(configuration.demarrer(1), "Groupe d'un étudiant refusé.");
        check(configuration.setPreferences(0, List.of(1)), "Préférence refusée.");
        RoomAssignment optimized = SERVICE.solveOptimized(configuration);
        checkAssignment(configuration, optimized);
        check(optimized.roomOf(0) == 1 && SCORE.calculateScore(configuration, optimized) == 0, "Affectation incorrecte pour un étudiant.");
        check(SCORE.calculateScore(configuration, SERVICE.solveApproximated(configuration, 10)) == 0, "Coût incorrect sans voisin.");
        System.out.println("RÉUSSI : cas limite d'un seul étudiant.");
    }

    /**
     * Vérifie qu'une personne jalouse de deux voisins ne compte qu'une fois.
     */
    private static void jealousyTest() {
        Configuration configuration = createGroup();
        configuration.newRelation(0, 3);
        configuration.newRelation(1, 3);
        RoomAssignment assignment = SERVICE.solveNaive(configuration);
        check(SCORE.calculateScore(configuration, assignment) == 1, "Un étudiant jaloux a été compté plusieurs fois.");
        check(SCORE.getJealousStudents(configuration, assignment).equals(Set.of(configuration.getStudent(3))), "L'ensemble des étudiants jaloux est incorrect.");
        System.out.println("RÉUSSI : le score compte les étudiants, et non les relations.");
    }

    /**
     * Vérifie que le changement des noms conserve les identifiants,
     * les préférences, les relations et l'affectation.
     */
    private static void renameTests() {
        Configuration configuration = createGroup();
        configuration.newRelation(0, 1);
        RoomAssignment assignment = SERVICE.solveNaive(configuration);
        int score = SCORE.calculateScore(configuration, assignment);
        var studentIds = configuration.getStudentIds();
        var relations = configuration.getRelations();
        var preferences = configuration.getStudents().stream().map(student -> student.getPreferences()).toList();

        List<String> names = List.of("Alice3", "Bob", "Camille", "Didi");
        List<String> rooms = List.of("Paris", "k2", "777", "Giga5");
        check(configuration.rename(names, rooms), "Renommage valide refusé.");
        check(configuration.getStudent(0).getName().equals("Alice3"), "Nouveau nom non enregistré.");
        check(configuration.getRoomName(4).equals("Giga5"), "Nouveau nom de chambre non enregistré.");
        check(configuration.getStudentIds().equals(studentIds), "Identifiants modifiés.");
        check(configuration.getRelations().equals(relations), "Relations modifiées.");
        check(configuration.getStudents().stream().map(student -> student.getPreferences()).toList().equals(preferences), "Préférences modifiées.");
        checkAssignment(configuration, assignment);
        check(SCORE.calculateScore(configuration, assignment) == score, "Le renommage a modifié le score.");

        check(!configuration.rename(List.of("X", "X", "C", "D"), rooms), "Doublon de noms accepté.");
        check(!configuration.rename(names, List.of("R1", "R2", "R3", "R3")), "Doublon de chambres accepté.");
        check(!configuration.rename(names, List.of("R 1", "R2", "R3", "R4")), "Nom non alphanumérique accepté.");
        check(!configuration.rename(List.of("", "B", "C", "D"), rooms), "Nom vide accepté.");
        check(configuration.getStudents().stream().map(student -> student.getName()).toList().equals(names), "Renommage invalide partiellement appliqué.");
        for (int id = 1; id <= 4; id++) {
            check(configuration.getRoomName(id).equals(rooms.get(id - 1)), "Nom de chambre modifié après un refus.");
        }
        System.out.println("RÉUSSI : personnalisation et refus des noms invalides sans perte de données.");
    }

    /**
     * Vérifie les exemples de fichiers utilisés lors des tests de l'interface.
     *
     * @throws IOException si un fichier ne peut pas être lu
     */
    private static void fixtureTests() throws IOException {
        Configuration configuration = new ConfigurationInput().read(Path.of("tests/configurations/valid/groupe_4.txt"));
        check(configuration.getNumberStudents() == 4 && configuration.readyToConstruction(), "Le groupe de quatre étudiants est incomplet.");
        check(configuration.getStudent(0).getName().equals("Alice"), "Nom importé incorrect.");
        checkAssignment(configuration, SERVICE.solveNaive(configuration));

        try {
            new ConfigurationInput().read(Path.of("tests/configurations/invalid/invalid_syntaxe.txt"));
            throw new AssertionError("Le fichier de syntaxe invalide aurait dû être refusé.");
        } catch (IllegalArgumentException exception) {
            check(exception.getMessage().contains("ligne 1"), "Numéro de ligne absent ou incorrect.");
        }
        System.out.println("RÉUSSI : fichiers de configuration utilisés pour les tests graphiques.");
    }

    /**
     * Vérifie la sauvegarde après un échange et le diagnostic d'une solution réimportée.
     *
     * @throws IOException si un fichier temporaire ne peut pas être lu ou écrit
     */
    private static void saveTests() throws IOException {
        Configuration configuration = createGroup();
        configuration.rename(List.of("Alia", "Bella", "Cici", "Dodo"), List.of("k2", "r4", "777", "Giga5"));
        configuration.newRelation(0, 1);
        RoomAssignment assignment = SERVICE.solveNaive(configuration);
        assignment.swap(0, 3);
        Path output = Files.createTempFile("solution-test-", ".txt");
        try {
            new AssignmentOutput().write(output, configuration, assignment);
            List<String> lines = Files.readAllLines(output);
            check(lines.equals(List.of(
                    "personne(Alia).", "personne(Bella).", "personne(Cici).", "personne(Dodo).",
                    "chambre(k2).", "chambre(r4).", "chambre(777).", "chambre(Giga5).",
                    "deteste(Alia,Bella).",
                    "preferences(Alia,k2,r4,777,Giga5).", "preferences(Bella,k2,r4,777,Giga5).",
                    "preferences(Cici,k2,r4,777,Giga5).", "preferences(Dodo,k2,r4,777,Giga5).",
                    "affectation(Alia,Giga5).", "affectation(Bella,r4).",
                    "affectation(Cici,777).", "affectation(Dodo,k2).")), "Format ou affectation enregistrée incorrecte.");

            try {
                new ConfigurationInput().read(output);
                throw new AssertionError("Une solution enregistrée ne devrait pas être importée comme configuration.");
            } catch (IllegalArgumentException exception) {
                check(exception.getMessage().contains("affectation enregistrée"), "Diagnostic de réimportation incorrect.");
            }
        } finally {
            Files.deleteIfExists(output);
        }
        System.out.println("RÉUSSI : sauvegarde après échange et diagnostic de réimportation.");
    }

    /**
     * Vérifie le menu manuel, le menu d'importation et la protection du fichier source.
     *
     * @throws IOException si un fichier temporaire ne peut pas être lu ou écrit
     */
    private static void consoleTests() throws IOException {
        String manual = BackTests.runConsole(String.join("\n", "2", "3", "1", "A B", "2", "A 1 2", "2", "B 2 1", "3", "1", "A Z", "1", "A B", "2", "3", ""));
        check(manual.contains("Préférences manquantes : A, B."), "Les étudiants sans préférences ne sont pas indiqués.");
        check(manual.contains("Échange impossible"), "Échange avec un étudiant inconnu accepté.");
        check(manual.contains("Chambres échangées.") && manual.contains("A:2") && manual.contains("B:1"), "Le menu manuel ne permet pas l'échange.");
        check(manual.contains("Nombre d’étudiants jaloux : 2"), "Le score après l'échange est incorrect.");
        check(!manual.contains("Résolution automatique"), "Le menu manuel contient les options d'importation.");
        BackTests.runConsole("2\n1\n");

        Path input = Files.createTempFile("configuration-test-", ".txt");
        Path output = Files.createTempFile("solution-test-", ".txt");
        try {
            Files.copy(Path.of("tests/configurations/valid/groupe_4.txt"), input, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            String original = Files.readString(input);
            String imported = BackTests.runConsole(String.join("\n", "1", "3", input.toString(), "2", "2", "3", output.toString(), "4", ""), input.toString());
            check(imported.contains("Le fichier de sortie doit être différent du fichier de configuration."), "La protection du fichier source est absente.");
            check(Files.readString(input).equals(original), "Le fichier source a été modifié.");
            check(!imported.contains("Échanger les chambres de deux étudiants"), "Le menu d'importation contient une option manuelle.");
            check(Files.readAllLines(output).stream().filter(line -> line.startsWith("affectation(")).count() == 4, "La solution sauvegardée est incomplète.");
        } finally {
            Files.deleteIfExists(input);
            Files.deleteIfExists(output);
        }
        System.out.println("RÉUSSI : menus console, échange manuel et protection du fichier source.");
    }

    /**
     * Vérifie les contraintes d'affectation et l'amélioration du score.
     * Une graine fixe permet de reproduire les configurations générées.
     */
    private static void optimizationTests() {
        Random random = new Random(42);
        for (int attempt = 0; attempt < 100; attempt++) {
            int n = 2 + random.nextInt(6);
            Configuration configuration = new Configuration();
            check(configuration.demarrer(n), "Configuration refusée.");
            for (int id = 0; id < n; id++) {
                List<Integer> preferences = new ArrayList<>();
                for (int room = 1; room <= n; room++) {
                    preferences.add(room);
                }
                Collections.shuffle(preferences, random);
                check(configuration.setPreferences(id, preferences), "Préférences refusées.");
                for (int other = 0; other < id; other++) {
                    if (random.nextBoolean()) {
                        configuration.newRelation(id, other);
                    }
                }
            }

            RoomAssignment naive = SERVICE.solveNaive(configuration);
            RoomAssignment optimized = SERVICE.solveOptimized(configuration);
            RoomAssignment approximated = SERVICE.solveApproximated(configuration, 20);
            int naiveScore = SCORE.calculateScore(configuration, naive);
            int optimizedScore = SCORE.calculateScore(configuration, optimized);
            checkAssignment(configuration, optimized);
            checkAssignment(configuration, approximated);
            check(optimizedScore <= naiveScore, "L'algorithme optimisé aggrave le coût.");
            check(SCORE.calculateScore(configuration, approximated) <= naiveScore, "L'algorithme approximatif aggrave le coût.");

            // Aucun échange simple ne doit améliorer la solution optimisée.
            for (int first = 0; first < n; first++) {
                for (int second = first + 1; second < n; second++) {
                    optimized.swap(first, second);
                    int candidateScore = SCORE.calculateScore(configuration, optimized);
                    optimized.swap(first, second);
                    check(candidateScore >= optimizedScore, "La solution n'est pas un optimum local.");
                }
            }
        }
        System.out.println("RÉUSSI : 100 configurations, affectations valides, coûts non aggravés et optimum local.");
    }

    /**
     * Vérifie que chaque étudiant reçoit une chambre distincte et existante.
     *
     * @param configuration configuration du groupe
     * @param assignment affectation à vérifier
     */
    private static void checkAssignment(Configuration configuration, RoomAssignment assignment) {
        int n = configuration.getNumberStudents();
        check(assignment.getAssignments().keySet().equals(new HashSet<>(configuration.getStudentIds())), "Des étudiants sont absents de l'affectation.");
        Set<Integer> rooms = new HashSet<>(assignment.getAssignments().values());
        check(rooms.size() == n, "Deux étudiants occupent la même chambre.");
        for (int room = 1; room <= n; room++) {
            check(rooms.contains(room), "Une chambre n'est pas attribuée.");
        }
    }
}
