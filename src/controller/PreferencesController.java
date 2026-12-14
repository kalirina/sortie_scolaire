package controller;

import javafx.fxml.FXML;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;

import view.RoomNode;
import view.PreferenceRow;
import model.Student;

import java.io.IOException;
import java.util.List;

/* Initialise l'interface de configuration des préférences */

public class PreferencesController {

    @FXML
    private VBox preferencesContainer;

    /* Initialisation de l'interface de configuration des préférences */
    @FXML
    private void initialize() {
        generatePreferences();
        System.out.println("PreferencesController initialized");
    }

    /* Génèration d'une ligne de préférences pour chaque élève */
    private void generatePreferences() {
        preferencesContainer.getChildren().clear();

        List<Student> students = MainApp.config.getStudents();
        int n = students.size();

        for (Student student : students) {
            PreferenceRow row = new PreferenceRow(student,n);

            preferencesContainer.getChildren().add(row);
        }
    }

    @FXML
    private void handleBack() throws IOException{
        MainApp.switchScene("/ressources/fxml/relationship.fxml");
    }

    @FXML
    private void handleConfirm() {
        //TODO
    }
}
