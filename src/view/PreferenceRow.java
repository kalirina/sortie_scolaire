package view;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;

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
            configureDragAndDrop(room);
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

    /* Déplace une chambre vers une nouvelle position dans la liste des préférences */
    private void moveRoom(int from, int to){
        if (from==to){
            return;
        }

        int roomId = preferences.remove(from);
        preferences.add(to, roomId);
        generateRooms();
    }

    /* Drag and drop configuration des chambres */
    private void configureDragAndDrop(RoomNode room){
        room.setOnDragDetected(event->{
            Dragboard dragboard = room.startDragAndDrop(TransferMode.MOVE);
            ClipboardContent content = new ClipboardContent();

            content.putString(String.valueOf(room.getRoomId()));
            dragboard.setContent(content);
            dragboard.setDragView(room.snapshot(null,null));

            room.setOpacity(0.4);
            event.consume();
        });
        room.setOnDragDone(event -> {
            room.setOpacity(1.0);
            event.consume();
        });
        room.setOnDragOver(event -> {
            if (event.getGestureSource() instanceof RoomNode source && source != room && source.getParent() == roomsContainer) { // if is RoomNode and not same room and belongs to same RoomContainer (forbidden between rows)
                event.acceptTransferModes(TransferMode.MOVE);
            }
            event.consume();
        });
        room.setOnDragDropped(event -> {
            boolean success = false;
            if (event.getGestureSource() instanceof RoomNode source && source != room && source.getParent() == roomsContainer) {
                int from = preferences.indexOf(source.getRoomId());
                int to = preferences.indexOf(room.getRoomId());

                if (from != -1 && to != -1) {
                    moveRoom(from, to);
                    success = true;
                }
            }
            event.setDropCompleted(success);
            event.consume();
        });
    }
}



