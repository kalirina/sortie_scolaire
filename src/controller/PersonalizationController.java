package controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Priority;

import model.Student;
import view.StudentNode;
import view.RoomNode;

/**
 * Contrôleur de la personnalisation des noms des étudiants et des chambres.
 */
public class PersonalizationController{

    @FXML
    private VBox studentsContainer;

    @FXML
    private VBox roomsContainer;

    @FXML
    private Label lblError;

    private final List<TextField> studentFields = new ArrayList<>();
    private final List<TextField> roomFields = new ArrayList<>();

    /**
     * Initialise les champs et actualise les noms affichés pendant la saisie.
     */
    @FXML
    private void initialize() {
        for (Student student : MainApp.config.getStudents()) {
            TextField field = new TextField(student.getName());
            studentFields.add(field);

            StudentNode node = new StudentNode(student, 25);
            field.textProperty().addListener((observable, oldValue, newValue) -> node.setDisplayedName(newValue));

            HBox row = createRow(node, field);
            studentsContainer.getChildren().add(row);
        }

        for (int roomId = 1; roomId <= MainApp.config.getNumberStudents(); roomId++) {
            String roomName = MainApp.config.getRoomName(roomId);
            TextField field = new TextField(roomName);
            roomFields.add(field);

            RoomNode node = new RoomNode(roomId, roomName, 50);
            field.textProperty().addListener((observable, oldValue, newValue) -> node.setDisplayedName(newValue));

            HBox row = createRow(node, field);
            roomsContainer.getChildren().add(row);
        }
    }

    /**
     * Crée une ligne contenant une représentation graphique et un champ de saisie.
     *
     * @param node représentation graphique
     * @param field champ de saisie du nom
     * @return ligne de personnalisation
     */
    private HBox createRow(javafx.scene.Node node, TextField field) {
        HBox row = new HBox(15, node, field);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setMinHeight(65);
        row.getStyleClass().add("personalization-row");

        field.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(field, Priority.ALWAYS);

        return row;
    }

    /**
     * Rétablit les noms automatiques des étudiants et des chambres.
     */
    @FXML
    private void handleReset() {
        for (int i = 0; i < studentFields.size(); i++) {
            studentFields.get(i).setText(String.valueOf((char) ('A' + i)));
            roomFields.get(i).setText(String.valueOf(i + 1));
        }

        lblError.setText("");
    }

    /**
     * Récupère les noms saisis dans les champs.
     *
     * @param fields champs de saisie
     * @return liste des noms saisis
     */
    private List<String> getNames(List<TextField> fields){
        List<String> names = new ArrayList<>();

        for (TextField field : fields) {
            names.add(field.getText().trim());
        }
        return names;
    }

    /**
     * Vérifie que les noms sont alphanumériques et uniques.
     *
     * @param names liste des noms
     * @return true si tous les noms sont valides
     */
    private boolean validNames(List<String> names) {
        for (String name : names) {
            if (!name.matches("[a-zA-Z0-9]+")) {
                return false;
            }
        }

        return new HashSet<>(names).size() == names.size();
    }

    /**
     * Valide les noms et ouvre la configuration des relations.
     * @throws IOException si le chargement de la vue échoue
     */
    @FXML
    private void handleConfirm() throws IOException {
        List<String> studentNames = getNames(studentFields);
        List<String> roomNames = getNames(roomFields);

        if (!validNames(studentNames)) {
            lblError.setText("Les noms des étudiants doivent être uniques et alphanumériques.");
            return;
        }

        if (!validNames(roomNames)) {
            lblError.setText("Les noms des chambres doivent être uniques et alphanumériques.");
            return;
        }

        if (!MainApp.config.rename(studentNames, roomNames)) {
            lblError.setText("La configuration du groupe est invalide.");
            return;
        }

        MainApp.switchScene("/ressources/fxml/relationship.fxml");
    }

    /**
     * Retourne à la configuration du nombre d'étudiants.
     *
     * @throws IOException si le chargement de la vue échoue
     */
    @FXML
    private void handleBack() throws IOException {
        MainApp.switchScene("/ressources/fxml/home.fxml");
    }
}