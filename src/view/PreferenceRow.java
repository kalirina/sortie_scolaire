package view;

import javafx.geometry.Pos;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.animation.TranslateTransition;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import javafx.scene.Node;

import model.Student;
import model.Configuration;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.function.IntConsumer;

/**
 * Représentation graphique des préférences d'un étudiant.
 */
public class PreferenceRow extends HBox{

    private final Student student;
    private final Configuration configuration;
    private final List<Integer> preferences;
    private final HBox roomsContainer;
    private final StackPane studentCell;
    private final StudentNode studentNode;
    private final boolean editable;

    private static final double ROOM_SIZE = 90;
    private static final double STUDENT_RADIUS = 28;
    private static final double STUDENT_CELL_WIDTH = 80;
    private static final double ROW_HEIGHT = 105;

    private int dragFrom = -1;
    private int dragTo = -1;
    private final Map<Node, TranslateTransition> animations = new HashMap<>();

    private static final double ANIMATION_DURATION = 150;

    /**
     * Crée une ligne de préférences modifiable pour un étudiant.
     *
     * @param student étudiant concerné
     * @param configuration configuration du groupe
     */
    public PreferenceRow(Student student, Configuration configuration) {
        this(student, configuration, true);
    }

    /**
     * Crée une ligne de préférences pour un étudiant.
     *
     * @param student étudiant concerné
     * @param configuration configuration du groupe
     * @param editable true si les préférences sont modifiables
     */
    public PreferenceRow(Student student, Configuration configuration, boolean editable) {
        this.student = student;
        this.configuration = configuration;
        this.editable = editable;
        this.preferences = new ArrayList<>();
        this.roomsContainer = new HBox(10);

        int n = configuration.getNumberStudents();

        getStyleClass().add("preference-row");
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(10);
        setMinHeight(ROW_HEIGHT);
        setPrefHeight(ROW_HEIGHT);
        setMaxHeight(ROW_HEIGHT);

        roomsContainer.setAlignment(Pos.CENTER_LEFT);

        studentNode = new StudentNode(student, STUDENT_RADIUS);

        studentCell = new StackPane(studentNode);
        studentCell.getStyleClass().add("sticky-student");

        studentCell.setMinWidth(STUDENT_CELL_WIDTH);
        studentCell.setPrefWidth(STUDENT_CELL_WIDTH);
        studentCell.setMaxWidth(STUDENT_CELL_WIDTH);

        studentCell.setMinHeight(ROW_HEIGHT);
        studentCell.setPrefHeight(ROW_HEIGHT);
        studentCell.setMaxHeight(ROW_HEIGHT);

        studentCell.setViewOrder(-1);

        if (student.getPreferences().size() == n) {
            preferences.addAll(student.getPreferences());
        } else {
            for (int i = 1; i <= n; i++) {
                preferences.add(i);
            }
        }

        getChildren().addAll(studentCell, roomsContainer);
        generateRooms();

        if (editable) {
            configureContainerDragAndDrop();
        }
    }

    /**
     * Affiche les chambres dans l'ordre des préférences.
     */
    private void generateRooms() {
        roomsContainer.getChildren().clear();

        for (int i = 0; i < preferences.size(); i++) {

            int roomId = preferences.get(i);
            RoomNode room = new RoomNode(roomId, configuration.getRoomName(roomId), ROOM_SIZE);

            if (editable) {
                configureDragAndDrop(room);
            }

            roomsContainer.getChildren().add(room);

            if (i < preferences.size() - 1) {
                Label separator = new Label(">");
                separator.getStyleClass().add("room-separator");

                roomsContainer.getChildren().add(separator);
            }
        }
    }

    /**
     * Renvoie l'étudiant associé à cette ligne.
     *
     * @return étudiant concerné
     */
    public Student getStudent() {
        return student;
    }

    /**
     * Renvoie une copie de la liste des préférences.
     *
     * @return liste ordonnée des chambres
     */
    public List<Integer> getPreferences() {
        return new ArrayList<>(preferences);
    }

    /**
     * Maintient l'étudiant visible à gauche lors du défilement horizontal.
     *
     * @param offset décalage horizontal en pixels
     */
    public void updateStudentPosition(double offset) {
        studentCell.setTranslateX(offset);
    }

    /**
     * Déplace une chambre vers une nouvelle position dans la liste des préférences.
     *
     * @param from indice de départ
     * @param to indice de destination
     */
    private void moveRoom(int from, int to){
        if (from==to){
            return;
        }
        int roomId = preferences.remove(from);
        preferences.add(to, roomId);
        generateRooms();
    }

    /**
     * Configure le glisser-déposer d'une chambre.
     *
     * @param room chambre concernée
     */
    private void configureDragAndDrop(RoomNode room){
        room.setOnDragDetected(event->{

            dragFrom=preferences.indexOf(room.getRoomId());
            dragTo=dragFrom;

            Dragboard dragboard = room.startDragAndDrop(TransferMode.MOVE);
            ClipboardContent content = new ClipboardContent();

            content.putString(String.valueOf(room.getRoomId()));
            dragboard.setContent(content);
            SnapshotParameters parameters = new SnapshotParameters();
            parameters.setFill(Color.TRANSPARENT);

            dragboard.setDragView(room.snapshot(parameters, null));

            room.setOpacity(0);
            event.consume();
        });

        room.setOnDragDone(event -> {
            resetAnimations();
            room.setOpacity(1.0);

            dragFrom = -1;
            dragTo = -1;
            event.consume();
        });
    }

    /**
     * Configure la réception du glisser-déposer au niveau de la ligne.
     */
    private void configureContainerDragAndDrop() {
        roomsContainer.setOnDragOver(event -> {

            if (event.getGestureSource() instanceof RoomNode source && source.getParent() == roomsContainer && dragFrom != -1) {
                event.acceptTransferModes(TransferMode.MOVE);
                int target = getTargetIndex(event.getSceneX(), event.getSceneY());
                updateDragPreview(target);
            }
            event.consume();
        });

        roomsContainer.setOnDragDropped(event -> {
            boolean success = false;
            if (event.getGestureSource() instanceof RoomNode source && source.getParent() == roomsContainer && dragFrom != -1) {
                int target = getTargetIndex(event.getSceneX(), event.getSceneY());
                resetAnimations();
                moveRoom(dragFrom, target);
                success = true;
            }
            event.setDropCompleted(success);
            event.consume();
        });
    }

    /**
     * Anime le déplacement horizontal d'un élément.
     *
     * @param node élément à déplacer
     * @param offset déplacement horizontal en pixels
     */
    private void animateNode(Node node, double offset) {
        TranslateTransition previous = animations.remove(node);

        if (previous != null) {
            previous.stop();
        }
        TranslateTransition transition = new TranslateTransition(Duration.millis(ANIMATION_DURATION), node);
        transition.setFromX(node.getTranslateX());
        transition.setToX(offset);

        animations.put(node, transition);
        transition.setOnFinished(event -> animations.remove(node, transition));
        transition.play();
    }

    /**
     * Arrête les animations et réinitialise la position visuelle des chambres.
     */
    public void resetAnimations() {
        for (TranslateTransition transition : animations.values()){
            transition.stop();
        }
        animations.clear();
        for(Node node : roomsContainer.getChildren()){
            node.setTranslateX(0);
        }
    }

    /**
     * Calcule la distance entre deux chambres consécutives.
     *
     * @return distance horizontale en pixels
     */
    private double getRoomStep(){
        if (preferences.size()<2) {
            return ROOM_SIZE;
        }
        Node first = roomsContainer.getChildren().get(0);
        Node second = roomsContainer.getChildren().get(2);

        return second.getLayoutX() - first.getLayoutX();
    }

    /**
     * Actualise l'aperçu du déplacement des chambres sans modifier la liste des préférences.
     *
     * @param target indice de destination provisoire
     */
    private void updateDragPreview(int target) {
        if (dragFrom == -1 || target == dragTo) {
            return;
        }
        dragTo = target;
        double step = getRoomStep();

        for (int i=0; i< preferences.size(); i++){
            if (i==dragFrom){continue;}

            Node node = roomsContainer.getChildren().get(i*2);
            double offset = 0;

            if (dragFrom<dragTo) {
                if (i>dragFrom && i<= dragTo){
                    offset = -step;
                }
            } else if (dragFrom> dragTo){
                if (i>=dragTo && i< dragFrom) {
                    offset = step;
                }
            }
            animateNode(node, offset);
        }
    }

    /**
     * Détermine la position cible à partir des coordonnées du curseur.
     *
     * @param sceneX coordonnée horizontale du curseur
     * @param sceneY coordonnée verticale du curseur
     * @return indice de destination
     */
    private int getTargetIndex(double sceneX, double sceneY) {
        double x = roomsContainer.sceneToLocal(sceneX, sceneY).getX();
        Node first = roomsContainer.getChildren().get(0);
        double firstCenter = first.getLayoutX() + first.getLayoutBounds().getWidth()/2;
        double step = getRoomStep();
        int target = (int)Math.round((x-firstCenter)/step);

        return Math.max(0, Math.min(preferences.size() - 1, target));
    }

    /**
     * Indique si une chambre est en cours de déplacement.
     *
     * @return true si un déplacement est en cours
     */
    public boolean isDragging() {
        return dragFrom != -1;
    }

    /**
     * Actualise l'aperçu du déplacement pendant le défilement.
     *
     * @param sceneX coordonnée horizontale du curseur
     * @param sceneY coordonnée verticale du curseur
     */
    public void updateScrollPreview(double sceneX, double sceneY) {
        if (isDragging()) {
            updateDragPreview(getTargetIndex(sceneX, sceneY));
        }
    }

    /**
     * Met en évidence la chambre attribuée à l'étudiant.
     *
     * @param roomId identifiant de la chambre attribuée
     */
    public void setAssignedRoom(int roomId) {
        for (Node node : roomsContainer.getChildren()) {
            if (node instanceof RoomNode room) {
                room.setAssigned(room.getRoomId() == roomId);
            }
        }
    }

    /**
     * Actualise l'état de jalousie de l'étudiant.
     *
     * @param jealous true si l'étudiant est jaloux
     */
    public void setJealous(boolean jealous) {
        studentNode.setJealous(jealous);
    }

    /**
     * Configure l'action lors d'un clic sur une chambre.
     *
     * @param action action recevant l'identifiant de la chambre
     */
    public void setOnRoomClick(IntConsumer action) {
        for (Node node : roomsContainer.getChildren()) {
            if (node instanceof RoomNode room) {
                room.setOnMouseClicked(event -> action.accept(room.getRoomId()));
            }
        }
    }
}