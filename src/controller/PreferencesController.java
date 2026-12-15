package controller;

import javafx.fxml.FXML;
import javafx.scene.layout.VBox;
import javafx.scene.control.ScrollPane;
import javafx.scene.Node;

import view.PreferenceRow;
import model.Student;

import java.io.IOException;
import java.util.List;

/**
 * Contrôleur de l'interface de configuration des préférences.
 */
public class PreferencesController {

    @FXML
    private VBox preferencesContainer;

    @FXML
    private ScrollPane roomsScrollPane;

    /**
     * Initialise l'interface de configuration des préférences.
     */
    @FXML
    private void initialize() {
        generatePreferences();
        configureStickyStudents();
        System.out.println("PreferencesController initialized");
    }

    /**
     * Génère une ligne de préférences pour chaque étudiant.
     */
    private void generatePreferences() {
        preferencesContainer.getChildren().clear();

        List<Student> students = MainApp.config.getStudents();
        int n = students.size();

        for (Student student : students) {
            PreferenceRow row = new PreferenceRow(student,n);
            preferencesContainer.getChildren().add(row);
        }
    }

    /**
     * Revient à l'interface de configuration des relations.
     *
     * @throws IOException si le chargement de la vue échoue
     */
    @FXML
    private void handleBack() throws IOException{
        MainApp.switchScene("/ressources/fxml/relationship.fxml");
    }

    /**
     * Valide la configuration des préférences.
     */
    @FXML
    private void handleConfirm() {
        //TODO
    }

    /**
     * Configure le maintien des étudiants à gauche
     * pendant le défilement horizontal.
     */
    private void configureStickyStudents() {
        roomsScrollPane.hvalueProperty().addListener(
                (observable, oldValue, newValue) -> updateStickyStudents()
        );

        roomsScrollPane.viewportBoundsProperty().addListener(
                (observable, oldValue, newValue) -> updateStickyStudents()
        );

        preferencesContainer.layoutBoundsProperty().addListener(
                (observable, oldValue, newValue) -> updateStickyStudents()
        );

        updateStickyStudents();
    }

    /**
     * Actualise la position horizontale des étudiants
     * en fonction du défilement.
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