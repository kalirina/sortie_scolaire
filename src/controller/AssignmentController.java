package controller;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;

import model.Student;
import model.RoomAssignment;
import service.AssignmentService;
import service.ScoreCalculator;
import view.PreferenceRow;

import java.io.IOException;
import java.util.Set;
import java.util.Map;

/**
 * Contrôleur de l'interface de répartition des chambres.
 */
public class AssignmentController {

    private final AssignmentService assignmentService = new AssignmentService();
    private final ScoreCalculator scoreCalculator = new ScoreCalculator();

    private RoomAssignment assignment;

    @FXML
    private VBox preferencesContainer;

    @FXML
    private ScrollPane roomsScrollPane;

    @FXML
    private Label scoreLabel;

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

        int n = MainApp.config.getNumberStudents();

        for (Student student : MainApp.config.getStudents()) {
            PreferenceRow row = new PreferenceRow(student, n, false);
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
    private void handleRoomClick(char studentId, int roomId) {
        if (assignment.roomOf(studentId) == roomId) {
            return;
        }

        for (Map.Entry<Character, Integer> entry : assignment.getAssignments().entrySet()) {
            if (entry.getValue() == roomId) {
                assignment.swap(studentId, entry.getKey());
                updateAssignment();
                return;
            }
        }
    }

    /**
     * Revient à l'interface de configuration des préférences.
     *
     * @throws IOException si le chargement de la vue échoue
     */
    @FXML
    private void handleBack() throws IOException {
        MainApp.switchScene("/ressources/fxml/preferences.fxml");
    }

    /**
     * Optimise la répartition des chambres.
     */
    @FXML
    private void handleOptimize() {
        // TODO
    }

    /**
     * Enregistre la répartition actuelle.
     */
    @FXML
    private void handleSave() {
        // TODO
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