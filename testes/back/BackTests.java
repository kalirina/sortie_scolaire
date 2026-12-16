package back;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;

import console.ConsoleController;
import io.ConfigurationInput;
import io.ConfigurationParser;
import model.Configuration;
import model.RoomAssignment;
import service.AssignmentService;
import service.ScoreCalculator;

public class BackTests {

    private static void manualConfigurationTests() {
        Configuration configuration = new Configuration();
        assertCondition(configuration.demarrer(3), "La configuration manuelle devrait démarrer.");
        assertCondition(configuration.getNumberStudents() == 3, "La configuration devrait contenir trois étudiants.");
        assertCondition(configuration.containsStudent('A'), "L'étudiant A devrait exister.");
        assertCondition(configuration.setPreferences('A', List.of(1, 2, 3)),
                "Les préférences valides devraient être acceptées.");
        assertCondition(!configuration.readyToConstruction(),
                "La configuration ne devrait pas être prête tant qu'il manque des préférences.");
        assertCondition(configuration.setPreferences('B', List.of(1, 2, 3)),
                "Les préférences valides devraient être acceptées.");
        assertCondition(configuration.setPreferences('C', List.of(3, 2, 1)),
                "Les préférences valides devraient être acceptées.");
        assertCondition(configuration.readyToConstruction(),
                "La configuration devrait être prête après la définition de toutes les préférences.");

        System.out.println("RÉUSSI : les tests de configuration manuelle.");
        consoleInputValidationTests();
    }

    private static void consoleInputValidationTests() {
        String input = String.join("\n",
                "1.5", "abc", "1",
                "x",
                "2", "A 1.5",
                "2", "A 1",
                "3",
                "z",
                "2", "q", "1", "1.5", "abc", "2",
                "4", "");
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        var originalIn = System.in;

        try {
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
            new ConsoleController().run(new String[0]);
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }

        String consoleOutput = output.toString(StandardCharsets.UTF_8);
        assertCondition(countOccurrences(consoleOutput, "Veuillez saisir le nombre total d’étudiants :") == 3,
                "Le menu devrait redemander la taille après les saisies décimale et textuelle.");
        assertCondition(consoleOutput.contains("Votre choix n’est pas valide"),
                "Une option inconnue du menu de configuration devrait être refusée.");
        assertCondition(consoleOutput.contains("Préférences invalides."),
                "Une préférence décimale devrait être refusée.");
        assertCondition(consoleOutput.contains("Votre réponse est incorrecte."),
                "Une option inconnue du menu d’affectation devrait être refusée.");
        assertCondition(consoleOutput.contains("Choix invalide. Saisissez 1 ou 2."),
                "Une option inconnue du menu des algorithmes devrait être refusée.");
        assertCondition(countOccurrences(consoleOutput,
                "Saisie invalide. Veuillez entrer un entier strictement positif.") == 2,
                "Les saisies décimale et textuelle de k devraient être refusées.");

        System.out.println("RÉUSSI : les saisies invalides des menus et des entiers sont refusées.");
    }

    private static int countOccurrences(String text, String expected) {
        int count = 0;
        int index = 0;
        while ((index = text.indexOf(expected, index)) >= 0) {
            count++;
            index += expected.length();
        }
        return count;
    }

    private static void emptyFileTest() throws IOException {
        assertInvalidConfiguration("empty", "aucune personne n'a été définie");
    }

    private static void missingFileTest() throws IOException {
        Path missingFile = configurationErrorFile("missing");

        try {
            new ConfigurationInput().read(missingFile);
            throw new AssertionError("Un fichier de configuration absent devrait être refusé.");
        } catch (NoSuchFileException exception) {
            System.out.println("RÉUSSI : le fichier de configuration absent est refusé.");
        }
    }

    private static void orderConfigFileTest() throws IOException {
        assertInvalidConfiguration("order1.txt", "les personnes doivent être définies avant les chambres");
        assertInvalidConfiguration("order2", "les personnes doivent être définies avant les chambres");
    }

    private static void formatConfigFileTest() throws IOException {
        assertInvalidConfiguration("format1", "syntaxe invalide");
        assertInvalidConfiguration("format2", "syntaxe invalide");
        assertInvalidConfiguration("format3", "syntaxe invalide");
    }

    private static void extraInfoConfigFileTest() throws IOException {
        assertInvalidConfiguration("extra_info", "syntaxe invalide");
    }

    private static void numberEtudiantsChambresTest() throws IOException {
        assertInvalidConfiguration("nb_etu_cham", "le nombre de chambres doit être égal au nombre de personnes");
    }

    private static void doublonsConfigFileTest() throws IOException {
        assertInvalidConfiguration("doublons", "cette relation est déjà définie");
    }

    private static void fileConfigurationTests() throws IOException {
        emptyFileTest();
        missingFileTest();
        orderConfigFileTest();
        formatConfigFileTest();
        extraInfoConfigFileTest();
        numberEtudiantsChambresTest();
        doublonsConfigFileTest();
    }

    private static void assignmentTests() {
        Configuration configuration = new Configuration();
        assertCondition(configuration.demarrer(3), "La configuration d'affectation devrait démarrer.");
        assertCondition(configuration.newRelation('A', 'B'), "La relation entre A et B devrait être ajoutée.");
        assertCondition(configuration.setPreferences('A', List.of(1, 2, 3)),
                "Les préférences de A devraient être acceptées.");
        assertCondition(configuration.setPreferences('B', List.of(1, 2, 3)),
                "Les préférences de B devraient être acceptées.");
        assertCondition(configuration.setPreferences('C', List.of(3, 2, 1)),
                "Les préférences de C devraient être acceptées.");

        RoomAssignment assignment = new AssignmentService().solveNaive(configuration);
        assertCondition(assignment.getAssignments().size() == 3, "Chaque étudiant devrait recevoir une chambre.");
        assertCondition(assignment.roomOf('A') == 1, "A devrait recevoir la chambre 1.");
        assertCondition(assignment.roomOf('B') == 2, "B devrait recevoir la chambre 2 encore disponible.");
        assertCondition(assignment.roomOf('C') == 3, "C devrait recevoir la chambre 3.");
        assertCondition(new ScoreCalculator().calculateScore(configuration, assignment) == 1,
                "Le score de l'affectation devrait être égal à 1.");

        System.out.println("RÉUSSI : les tests d'affectation.");
    }

    private static void assertInvalidConfiguration(String fileName, String expectedMessage) throws IOException {
        try {
            new ConfigurationInput().read(configurationErrorFile(fileName));
            throw new AssertionError("Le fichier " + fileName + " aurait dû être refusé.");
        } catch (IllegalArgumentException exception) {
            assertCondition(exception.getMessage() != null && exception.getMessage().contains(expectedMessage),
                    "Message d'erreur inattendu pour le fichier " + fileName + ".");
        }

        System.out.println("RÉUSSI : le fichier " + fileName + " est refusé pour la raison attendue.");
    }

    private static Path configurationErrorFile(String fileName) {
        return Path.of("testes", "ressources", "config_file_errors", fileName);
    }

    private static void assertCondition(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static void main(String[] args) throws IOException {
        System.out.println("=== Tests de configuration manuelle ===");
        manualConfigurationTests();

        System.out.println("=== Tests de configuration par fichier ===");
        fileConfigurationTests();

        System.out.println("=== Tests d'affectation ===");
        assignmentTests();
    }
}
