package back;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import console.ConsoleController;
import io.ConfigurationInput;
import io.AssignmentOutput;
import model.Configuration;
import model.RoomAssignment;
import service.AssignmentService;
import service.ScoreCalculator;

/**
 * Regroupe les tests du fonctionnement du programme en mode console.
 */
public class BackTests {

    /**
     * Vérifie l'initialisation manuelle du groupe et la validation des préférences.
     */
    private static void manualConfigurationTests() {
        Configuration configuration = new Configuration();
        assertCondition(configuration.demarrer(3), "La configuration manuelle devrait démarrer.");
        assertCondition(configuration.getNumberStudents() == 3, "La configuration devrait contenir trois étudiants.");
        assertCondition(configuration.containsStudent(0), "L'étudiant A devrait exister.");
        assertCondition(configuration.getStudent(0).getName().equals("A"), "Le premier étudiant devrait s'appeler A.");
        assertCondition(configuration.setPreferences(0, List.of(1, 2, 3)), "Les préférences valides devraient être acceptées.");
        assertCondition(!configuration.readyToConstruction(), "La configuration ne devrait pas être prête tant qu'il manque des préférences.");
        assertCondition(configuration.setPreferences(1, List.of(1, 2, 3)), "Les préférences valides devraient être acceptées.");
        assertCondition(configuration.setPreferences(2, List.of(3, 2, 1)), "Les préférences valides devraient être acceptées.");
        assertCondition(configuration.readyToConstruction(), "La configuration devrait être prête après la définition de toutes les préférences.");

        System.out.println("RÉUSSI : les tests de configuration manuelle.");
        consoleInputValidationTests();
    }

    /**
     * Vérifie le traitement des saisies invalides dans les menus de la console.
     */
    private static void consoleInputValidationTests() {
        String input = String.join("\n",
                "1.5", "abc", "1",
                "x", "2", "A 1.5", "2", "A 1", "3",
                "z", "2", "3", "");
        String consoleOutput = runConsole(input);
        assertCondition(countOccurrences(consoleOutput, "Veuillez saisir le nombre total d’étudiants :") == 3, "Le menu devrait redemander la taille après les saisies décimale et textuelle.");
        assertCondition(consoleOutput.contains("Votre choix n’est pas valide"), "Une option inconnue du menu de configuration devrait être refusée.");
        assertCondition(consoleOutput.contains("Préférences invalides."), "Une préférence décimale devrait être refusée.");
        assertCondition(consoleOutput.contains("Votre réponse est incorrecte."), "Une option inconnue du menu d’affectation devrait être refusée.");

        String automaticInput = String.join("\n", "2", "q", "1", "1.5", "abc", "2", "4", "");
        String automaticOutput = runConsole(automaticInput, "tests/configurations/valid/groupe_4.txt");
        assertCondition(automaticOutput.contains("Choix invalide. Saisissez 1 ou 2."), "Une option inconnue du menu des algorithmes devrait être refusée.");
        assertCondition(countOccurrences(automaticOutput, "Saisie invalide. Veuillez entrer un entier strictement positif.") == 2, "Les saisies décimale et textuelle de k devraient être refusées.");

        System.out.println("RÉUSSI : les saisies invalides des menus et des entiers sont refusées.");
    }

    /**
     * Exécute la console avec des saisies prédéfinies et capture sa sortie standard.
     *
     * @param input saisies de l'utilisateur
     * @param args arguments du programme
     * @return texte affiché dans la console
     */
    static String runConsole(String input, String... args) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        var originalIn = System.in;
        try (PrintStream captured = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(captured);
            new ConsoleController().run(args);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
        return output.toString(StandardCharsets.UTF_8);
    }

    /**
     * Compte les occurrences non chevauchantes d'une chaîne dans un texte.
     *
     * @param text texte dans lequel effectuer la recherche
     * @param expected chaîne recherchée
     * @return nombre d'occurrences trouvées
     */
    private static int countOccurrences(String text, String expected) {
        int count = 0;
        int index = 0;
        while ((index = text.indexOf(expected, index)) >= 0) {
            count++;
            index += expected.length();
        }
        return count;
    }

    /**
     * Vérifie qu'un fichier de configuration vide est refusé.
     *
     * @throws IOException si une opération sur le fichier échoue
     */
    private static void emptyFileTest() throws IOException {
        assertInvalidConfiguration("empty", "aucune personne n'a été définie");
    }

    /**
     * Vérifie qu'un fichier de configuration inexistant est refusé.
     *
     * @throws IOException si une erreur de lecture inattendue survient
     */
    private static void missingFileTest() throws IOException {
        Path missingFile = configurationErrorFile("missing");

        try {
            new ConfigurationInput().read(missingFile);
            throw new AssertionError("Un fichier de configuration absent devrait être refusé.");
        } catch (NoSuchFileException exception) {
            System.out.println("RÉUSSI : le fichier de configuration absent est refusé.");
        }
    }

    /**
     * Vérifie que les déclarations placées dans un ordre incorrect sont refusées.
     *
     * @throws IOException si une opération sur les fichiers échoue
     */
    private static void orderConfigFileTest() throws IOException {
        assertInvalidConfiguration("order1.txt", "les personnes doivent être définies avant les chambres");
        assertInvalidConfiguration("order2", "les personnes doivent être définies avant les chambres");
    }

    /**
     * Vérifie que les erreurs de syntaxe sont détectées.
     *
     * @throws IOException si une opération sur les fichiers échoue
     */
    private static void formatConfigFileTest() throws IOException {
        assertInvalidConfiguration("format1", "syntaxe invalide");
        assertInvalidConfiguration("format2", "syntaxe invalide");
        assertInvalidConfiguration("format3", "syntaxe invalide");
    }

    /**
     * Vérifie que les informations supplémentaires non autorisées sont refusées.
     *
     * @throws IOException si une opération sur le fichier échoue
     */
    private static void extraInfoConfigFileTest() throws IOException {
        assertInvalidConfiguration("extra_info", "syntaxe invalide");
    }

    /**
     * Vérifie que le nombre de chambres doit être égal au nombre d'étudiants.
     *
     * @throws IOException si une opération sur le fichier échoue
     */
    private static void numberEtudiantsChambresTest() throws IOException {
        assertInvalidConfiguration("nb_etu_cham", "le nombre de chambres doit être égal au nombre de personnes");
    }

    /**
     * Vérifie que les relations définies plusieurs fois sont refusées.
     *
     * @throws IOException si une opération sur le fichier échoue
     */
    private static void doublonsConfigFileTest() throws IOException {
        assertInvalidConfiguration("doublons", "cette relation est déjà définie");
    }

    /**
     * Exécute les tests de validation des fichiers de configuration.
     *
     * @throws IOException si une opération sur les fichiers échoue
     */
    private static void fileConfigurationTests() throws IOException {
        emptyFileTest();
        missingFileTest();
        orderConfigFileTest();
        formatConfigFileTest();
        extraInfoConfigFileTest();
        numberEtudiantsChambresTest();
        doublonsConfigFileTest();
    }

    /**
     * Vérifie l'affectation naïve des chambres et le calcul du score de jalousie.
     */
    private static void assignmentTests() {
        Configuration configuration = new Configuration();
        assertCondition(configuration.demarrer(3), "La configuration d'affectation devrait démarrer.");
        assertCondition(configuration.newRelation(0, 1), "La relation entre A et B devrait être ajoutée.");
        assertCondition(configuration.setPreferences(0, List.of(1, 2, 3)), "Les préférences de A devraient être acceptées.");
        assertCondition(configuration.setPreferences(1, List.of(1, 2, 3)), "Les préférences de B devraient être acceptées.");
        assertCondition(configuration.setPreferences(2, List.of(3, 2, 1)), "Les préférences de C devraient être acceptées.");

        RoomAssignment assignment = new AssignmentService().solveNaive(configuration);
        assertCondition(assignment.getAssignments().size() == 3, "Chaque étudiant devrait recevoir une chambre.");
        assertCondition(assignment.roomOf(0) == 1, "A devrait recevoir la chambre 1.");
        assertCondition(assignment.roomOf(1) == 2, "B devrait recevoir la chambre 2 encore disponible.");
        assertCondition(assignment.roomOf(2) == 3, "C devrait recevoir la chambre 3.");
        assertCondition(new ScoreCalculator().calculateScore(configuration, assignment) == 1, "Le score de l'affectation devrait être égal à 1.");

        System.out.println("RÉUSSI : les tests d'affectation.");
    }

    /**
     * Vérifie l'importation et l'enregistrement d'une configuration contenant des noms alphanumériques.
     *
     * @throws IOException si une opération sur les fichiers échoue
     */
    private static void namedConfigurationTest() throws IOException {
        Path inputFile = Files.createTempFile("configuration", ".txt");
        Path outputFile = null;

        try {
            outputFile = Files.createTempFile("solution", ".txt");

            Files.write(inputFile, List.of(
                    "personne(Alice).",
                    "personne(Bob42).",
                    "chambre(Paris).",
                    "chambre(R202).",
                    "deteste(Alice,Bob42).",
                    "preferences(Alice,Paris,R202).",
                    "preferences(Bob42,R202,Paris)."
            ));

            Configuration configuration = new ConfigurationInput().read(inputFile);

            assertCondition(configuration.getStudent(0).getName().equals("Alice"), "Le nom Alice devrait être conservé.");
            assertCondition(configuration.getStudent(1).getName().equals("Bob42"), "Le nom Bob42 devrait être conservé.");
            assertCondition(configuration.getRoomName(1).equals("Paris"), "Le nom Paris devrait être conservé.");
            assertCondition(configuration.getRoomName(2).equals("R202"), "Le nom R202 devrait être conservé.");
            assertCondition(configuration.getStudentByName("Bob42").getId() == 1, "La recherche par nom devrait retourner Bob42.");
            assertCondition(configuration.getRoomId("R202") == 2, "La recherche par nom devrait retourner la chambre R202.");
            assertCondition(configuration.containsRelation(0, 1), "La relation entre Alice et Bob42 devrait être conservée.");
            assertCondition(configuration.readyToConstruction(), "La configuration importée devrait être complète.");

            RoomAssignment assignment = new AssignmentService().solveNaive(configuration);
            int score = new ScoreCalculator().calculateScore(configuration, assignment);

            assertCondition(score == 0, "Le score devrait être égal à 0.");

            new AssignmentOutput().write(outputFile, configuration, assignment);

            List<String> lines = Files.readAllLines(outputFile);

            assertCondition(lines.equals(List.of("personne(Alice).", "personne(Bob42).", "chambre(Paris).", "chambre(R202).", "deteste(Alice,Bob42).", "preferences(Alice,Paris,R202).", "preferences(Bob42,R202,Paris).", "affectation(Alice,Paris).", "affectation(Bob42,R202).")), "Le fichier de sortie doit respecter le format demandé.");
            System.out.println("RÉUSSI : les noms d'origine sont conservés lors de l'importation et de l'enregistrement.");
        } finally {
            Files.deleteIfExists(inputFile);
            if (outputFile != null) {
                Files.deleteIfExists(outputFile);
            }
        }
    }

    /**
     * Vérifie l'importation et l'affectation d'un groupe de plus de 26 étudiants.
     *
     * @throws IOException si une opération sur le fichier échoue
     */
    private static void largeConfigurationTest() throws IOException {
        int n = 30;
        Path inputFile = Files.createTempFile("largeConfiguration", ".txt");

        try {
            List<String> lines = new ArrayList<>();
            List<String> roomNames = new ArrayList<>();

            for (int i = 1; i <= n; i++) {
                lines.add("personne(Student" + i + ").");
            }

            for (int i = 1; i <= n; i++) {
                roomNames.add("Room" + i);
                lines.add("chambre(Room" + i + ").");
            }

            String preferences = String.join(",", roomNames);

            for (int i = 1; i <= n; i++) {
                lines.add("preferences(Student" + i + "," + preferences + ").");
            }

            Files.write(inputFile, lines);

            Configuration configuration = new ConfigurationInput().read(inputFile);

            assertCondition(configuration.getNumberStudents() == n, "La configuration devrait contenir 30 étudiants.");
            assertCondition(configuration.getStudent(29).getName().equals("Student30"), "Le trentième étudiant devrait exister.");
            assertCondition(configuration.readyToConstruction(), "La configuration devrait être complète.");

            RoomAssignment assignment = new AssignmentService().solveNaive(configuration);

            assertCondition(assignment.getAssignments().size() == n, "Chaque étudiant devrait recevoir une chambre.");
            assertCondition(new ScoreCalculator().calculateScore(configuration, assignment) == 0, "Le score devrait être nul en l'absence de relations.");

            System.out.println("RÉUSSI : les groupes de plus de 26 étudiants sont acceptés.");
        } finally {
            Files.deleteIfExists(inputFile);
        }
    }

    /**
     * Vérifie qu'un fichier de configuration invalide est refusé pour la raison attendue.
     *
     * @param fileName nom du fichier de configuration
     * @param expectedMessage message d'erreur attendu
     * @throws IOException si une opération sur le fichier échoue
     */
    private static void assertInvalidConfiguration(String fileName, String expectedMessage) throws IOException {
        try {
            new ConfigurationInput().read(configurationErrorFile(fileName));
            throw new AssertionError("Le fichier " + fileName + " aurait dû être refusé.");
        } catch (IllegalArgumentException exception) {
            assertCondition(exception.getMessage() != null && exception.getMessage().contains(expectedMessage), "Message d'erreur inattendu pour le fichier " + fileName + ".");
        }

        System.out.println("RÉUSSI : le fichier " + fileName + " est refusé pour la raison attendue.");
    }

    /**
     * Construit le chemin d'un fichier de configuration utilisé pour les tests d'erreurs.
     *
     * @param fileName nom du fichier
     * @return chemin du fichier de test
     */
    private static Path configurationErrorFile(String fileName) {
        return Path.of("tests", "ressources", "config_file_errors", fileName);
    }

    /**
     * Vérifie une condition et signale l'échec du test si elle est fausse.
     *
     * @param condition condition à vérifier
     * @param message message affiché en cas d'échec
     * @throws AssertionError si la condition est fausse
     */
    private static void assertCondition(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    /**
     * Exécute l'ensemble des tests du programme.
     *
     * @param args arguments de la ligne de commande
     * @throws IOException si une opération sur les fichiers échoue
     */
    public static void main(String[] args) throws IOException {
        System.out.println("=== Tests de configuration manuelle ===");
        manualConfigurationTests();

        System.out.println("=== Tests de configuration par fichier ===");
        fileConfigurationTests();

        System.out.println("=== Tests d'affectation ===");
        assignmentTests();

        System.out.println("=== Tests des noms alphanumériques ===");
        namedConfigurationTest();

        System.out.println("=== Tests des grands groupes ===");
        largeConfigurationTest();
    }
}