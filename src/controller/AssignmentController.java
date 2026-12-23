package controller;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.scene.control.Alert;
import javafx.concurrent.Task;
import javafx.scene.control.Button;

import model.Student;
import model.RoomAssignment;
import service.AssignmentService;
import service.ScoreCalculator;
import view.PreferenceRow;
import io.AssignmentOutput;

import java.io.IOException;
import java.io.File;
import java.util.Set;
import java.util.Map;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Contrôleur de l'interface de répartition des chambres.
 */
public class AssignmentController {

    private final AssignmentService assignmentService = new AssignmentService();
    private final ScoreCalculator scoreCalculator = new ScoreCalculator();
    private final AssignmentOutput assignmentOutput = new AssignmentOutput();

    private RoomAssignment assignment;

    @FXML
    private VBox preferencesContainer;

    @FXML
    private ScrollPane roomsScrollPane;

    @FXML
    private Label scoreLabel;

    @FXML
    private Button optimizeButton;

    @FXML
    private Button saveButton;

    @FXML
    private Button backButton;

    /**
     * Initialise l'interface de répartition des chambres.
     */
    @FXML
    private void initialize() {
        assignment = assignmentService.solveNaive(MainApp.config);
        generateAssignment();
        configureStickyStudents();
        updateAssignment();
    }

    /**
     * Génère une ligne de préférences pour chaque étudiant.
     */
    private void generateAssignment() {
        preferencesContainer.getChildren().clear();

        for (Student student : MainApp.config.getStudents()) {
            PreferenceRow row = new PreferenceRow(student, MainApp.config, false);
            row.setOnRoomClick(roomId -> handleRoomClick(student.getId(), roomId));
            preferencesContainer.getChildren().add(row);
        }
    }

    /**
     * Actualise les chambres attribuées et les étudiants jaloux.
     */
    private void updateAssignment() {
        Set<Student> jealousStudents = scoreCalculator.getJealousStudents(MainApp.config, assignment);

        for (Node node : preferencesContainer.getChildren()) {
            if (node instanceof PreferenceRow row) {
                Student student = row.getStudent();

                row.setAssignedRoom(assignment.roomOf(student.getId()));
                row.setJealous(jealousStudents.contains(student));
            }
        }
        updateScore(jealousStudents.size());
    }

    /**
     * Échange la chambre de l'étudiant avec celle de l'occupant de la chambre sélectionnée.
     *
     * @param studentId identifiant de l'étudiant
     * @param roomId identifiant de la chambre sélectionnée
     */
    private void handleRoomClick(int studentId, int roomId) {
        if (assignment.roomOf(studentId) == roomId) {
            return;
        }

        for (Map.Entry<Integer, Integer> entry : assignment.getAssignments().entrySet()) {
            if (entry.getValue() == roomId) {
                assignment.swap(studentId, entry.getKey());
                updateAssignment();
                return;
            }
        }
    }

    /**
     * Retourne aux préférences ou à l'accueil si le groupe dépasse la limite de configuration graphique.
     *
     * @throws IOException si le chargement de la vue échoue
     */
    @FXML
    private void handleBack() throws IOException {
        if (MainApp.config.getNumberStudents() > 26) {
            MainApp.switchScene("/ressources/fxml/demarrage.fxml");
        } else {
            MainApp.switchScene("/ressources/fxml/preferences.fxml");
        }
    }

    /**
     * Recherche automatiquement une meilleure affectation sans bloquer l'interface.
     */
    @FXML
    private void handleOptimize() {
        setOptimizing(true);

        Task<RoomAssignment> task = new Task<>() {
            @Override
            protected RoomAssignment call() {
                return assignmentService.solveOptimized(MainApp.config);
            }
        };

        task.setOnSucceeded(event -> {
            RoomAssignment optimizedAssignment = task.getValue();
            int currentScore = scoreCalculator.calculateScore(MainApp.config, assignment);
            int optimizedScore = scoreCalculator.calculateScore(MainApp.config, optimizedAssignment);

            if (optimizedScore < currentScore) {
                assignment = optimizedAssignment;
                updateAssignment();
            }

            setOptimizing(false);
        });

        task.setOnFailed(event -> {
            setOptimizing(false);
            showAlert(Alert.AlertType.ERROR, "Erreur d'optimisation", task.getException().getMessage());
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    /**
     * Active ou désactive les interactions pendant l'optimisation.
     *
     * @param optimizing indique si une optimisation est en cours
     */
    private void setOptimizing(boolean optimizing) {
        optimizeButton.setDisable(optimizing);
        saveButton.setDisable(optimizing);
        backButton.setDisable(optimizing);
        preferencesContainer.setDisable(optimizing);
        optimizeButton.setText(optimizing ? "Calcul..." : "Optimiser");
    }

    /**
     * Enregistre la configuration et l'affectation actuelle sans écraser le fichier source.
     */
    @FXML
    private void handleSave() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Enregistrer la solution");
        fileChooser.setInitialFileName("solution.txt");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers texte (*.txt)", "*.txt"));

        File file = fileChooser.showSaveDialog(preferencesContainer.getScene().getWindow());

        if (file == null) {
            return;
        }

        Path outputPath = file.toPath().toAbsolutePath().normalize();

        try {
            if (MainApp.sourceFile != null && (outputPath.equals(MainApp.sourceFile) || (Files.exists(outputPath) && Files.isSameFile(outputPath, MainApp.sourceFile)))) {
                showAlert(Alert.AlertType.ERROR, "Enregistrement impossible", "Le fichier de destination doit être différent du fichier source.");
                return;
            }

            assignmentOutput.write(outputPath, MainApp.config, assignment);
            showAlert(Alert.AlertType.INFORMATION, "Enregistrement réussi", "La solution a été enregistrée avec succès.");
        } catch (IOException exception) {
            showAlert(Alert.AlertType.ERROR, "Erreur d'enregistrement", exception.getMessage());
        }
    }

    /**
     * Affiche une boîte de dialogue.
     *
     * @param type type de la boîte de dialogue
     * @param title titre du message
     * @param message contenu du message
     */
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.initOwner(preferencesContainer.getScene().getWindow());
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Actualise le score de jalousie affiché.
     *
     * @param score nombre d'étudiants jaloux
     */
    private void updateScore(int score) {
        scoreLabel.setText(String.valueOf(score));
    }

    /**
     * Configure le maintien des étudiants à gauche pendant le défilement horizontal.
     */
    private void configureStickyStudents() {
        roomsScrollPane.hvalueProperty().addListener((observable, oldValue, newValue) -> updateStickyStudents());
        roomsScrollPane.viewportBoundsProperty().addListener((observable, oldValue, newValue) -> updateStickyStudents());
        preferencesContainer.layoutBoundsProperty().addListener((observable, oldValue, newValue) -> updateStickyStudents());
        updateStickyStudents();
    }

    /**
     * Actualise la position horizontale des étudiants en fonction du défilement.
     */
    private void updateStickyStudents() {
        double contentWidth = preferencesContainer.getLayoutBounds().getWidth();
        double viewportWidth = roomsScrollPane.getViewportBounds().getWidth();

        double scrollableWidth = Math.max(0, contentWidth - viewportWidth);
        double offset = roomsScrollPane.getHvalue() * scrollableWidth;

        for (Node node : preferencesContainer.getChildren()) {
            if (node instanceof PreferenceRow row) {
                row.updateStudentPosition(offset);
            }
        }
    }
}