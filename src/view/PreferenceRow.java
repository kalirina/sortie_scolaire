package view;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

import model.Student;

import java.util.ArrayList;
import java.util.List;

/* Représentation graphique des préférences d'un élève */

public class PreferenceRow extends HBox{
    private final Student student;
    private final List<Integer> preferences;
    private final HBox roomsContainer;
    private static final double ROOM_SIZE = 50;
    private static final double STUDENT_RADIUS = 20;

    /* Constructeur */
    public PreferenceRow(Student student, int n) {
        this.student = student;
        this.preferences = new ArrayList<>();
        this.roomsContainer = new HBox(10);

        getStyleClass().add("preference-row");
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(25);

        roomsContainer.setAlignment(Pos.CENTER_LEFT);
        StudentNode studentNode = new StudentNode(student, STUDENT_RADIUS);

        for (int i = 1; i <= n; i++) {
            preferences.add(i);
        }
        getChildren().addAll(studentNode, roomsContainer);
        generateRooms();
    }

    /* Affiche les chambres dans l'ordre des préférences. */
    private void generateRooms() {
        roomsContainer.getChildren().clear();

        for (int i = 0; i < preferences.size(); i++) {

            RoomNode room = new RoomNode(
                    preferences.get(i), ROOM_SIZE
            );

            roomsContainer.getChildren().add(room);

            if (i < preferences.size() - 1) {
                Label separator = new Label(">");
                separator.getStyleClass().add("room-separator");

                roomsContainer.getChildren().add(separator);
            }
        }
    }

    /* Student getter */
    public Student getStudent() {
        return student;
    }

    /* List of preferences getter */
    public List<Integer> getPreferences() {
        return new ArrayList<>(preferences);
    }
}



