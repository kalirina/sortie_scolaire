package controller;

import javafx.fxml.FXML;
import javafx.scene.layout.VBox;
import javafx.scene.control.ScrollPane;
import javafx.scene.Node;
import javafx.animation.AnimationTimer;
import javafx.geometry.Bounds;
import javafx.scene.input.DragEvent;
import javafx.scene.control.Alert;

import view.PreferenceRow;
import model.Student;

import java.io.IOException;
import java.util.List;

/**
 * Contrôleur de l'interface de configuration des préférences.
 */
public class PreferencesController {

    private static final double SCROLL_ZONE = 40;
    private static final double SCROLL_SPEED = 600;
    private static final double STUDENT_CELL_WIDTH = 80;

    private double dragX;
    private double dragY;

    private PreferenceRow activeRow;
    private AnimationTimer scrollTimer;
    private long lastFrame = 0;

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
        configureAutoScroll();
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
    private void handleBack() throws IOException {
        if (savePreferences()) {
            MainApp.switchScene("/ressources/fxml/relationship.fxml");
        }
    }

    /**
     * Valide la configuration des préférences.
     */
    @FXML
    private void handleConfirm() {
        if (!savePreferences()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText(null);
            alert.setContentText("Les préférences sont invalides.");
            alert.showAndWait();
            return;
        }
        for (Student student : MainApp.config.getStudents()) {
            System.out.println(student.getId() + " : " + student.getPreferences());
        }

        //TODO : afficher la répartition des chambres
    }

    /**
     * Configure le maintien des étudiants à gauche
     * pendant le défilement horizontal.
     */
    private void configureStickyStudents() {
        roomsScrollPane.hvalueProperty().addListener((observable, oldValue, newValue) -> updateStickyStudents());
        roomsScrollPane.viewportBoundsProperty().addListener((observable, oldValue, newValue) -> updateStickyStudents());
        preferencesContainer.layoutBoundsProperty().addListener((observable, oldValue, newValue) -> updateStickyStudents());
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

    /**
     * Configure le défilement automatique pendant le drag and drop
     */
    private void configureAutoScroll() {

        scrollTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (lastFrame != 0) {
                    double delta = Math.min((now - lastFrame)/1_000_000_000.0, 0.05);
                    autoScroll(delta);
                }
                lastFrame = now;
            }
        };

        roomsScrollPane.addEventFilter(DragEvent.DRAG_OVER, event -> {
            activeRow = null;
            for (Node node : preferencesContainer.getChildren()) {
                if (node instanceof PreferenceRow row && row.isDragging()) {
                    activeRow = row;
                    break;
                }
            }

            if (activeRow != null) {
                dragX = event.getSceneX();
                dragY = event.getSceneY();
                scrollTimer.start();
            }
        });

        roomsScrollPane.addEventFilter(DragEvent.DRAG_DROPPED, event -> stopAutoScroll());
        roomsScrollPane.addEventFilter(DragEvent.DRAG_DONE, event -> stopAutoScroll());
        roomsScrollPane.setOnDragExited(event -> {
            Node viewport = roomsScrollPane.lookup(".viewport");
            if (viewport != null) {
                Bounds bounds = viewport.localToScene(viewport.getBoundsInLocal());
                if (!bounds.contains(event.getSceneX(), event.getSceneY())){
                    stopAutoScroll();
                }
            }
        });
    }

    /**
     * Effectue le défilement horizontal en fonction
     * de la position du curseur.
     *
     * @param delta temps écoulé depuis la dernière image, en secondes
     */
    private void autoScroll(double delta) {

        if (activeRow == null || !activeRow.isDragging()) {
            stopAutoScroll();
            return;
        }
        Node viewport = roomsScrollPane.lookup(".viewport");
        if (viewport == null) {
            return; }

        Bounds bounds = viewport.localToScene(viewport.getBoundsInLocal());
        Bounds rowBounds = activeRow.localToScene(activeRow.getBoundsInLocal());

        if (dragY < bounds.getMinY() || dragY > bounds.getMaxY() || dragY < rowBounds.getMinY() || dragY > rowBounds.getMaxY() || dragX < bounds.getMinX() || dragX > bounds.getMaxX()) {
            return; }

        double left = bounds.getMinX() + STUDENT_CELL_WIDTH;
        double right = bounds.getMaxX();
        double speed = 0;

        if (dragX > right - SCROLL_ZONE) {
            speed = SCROLL_SPEED * (dragX - right + SCROLL_ZONE)/SCROLL_ZONE;
        } else if (dragX < left + SCROLL_ZONE) {
            speed = -SCROLL_SPEED * Math.min(1, (left + SCROLL_ZONE - dragX)/SCROLL_ZONE);
        }
        double scrollableWidth = preferencesContainer.getLayoutBounds().getWidth() - roomsScrollPane.getViewportBounds().getWidth();

        if (scrollableWidth <= 0 || speed == 0) {
            return;
        }
        double value = roomsScrollPane.getHvalue() + speed * delta / scrollableWidth;
        roomsScrollPane.setHvalue(Math.max(0, Math.min(1, value)));
        activeRow.updateScrollPreview(dragX, dragY);
    }

    /**
     * Arrête le défilement automatique et réinitialise son état
     */
    private void stopAutoScroll(){
        scrollTimer.stop();
        activeRow = null;
        lastFrame = 0;
    }

    /**
     * Enregistre les préférences de tous les étudiants.
     *
     * @return true si toutes les préférences sont enregistrées
     */
    private boolean savePreferences() {
        for (Node node : preferencesContainer.getChildren()) {
            if (node instanceof PreferenceRow row) {
                boolean success = MainApp.config.setPreferences(row.getStudent().getId(), row.getPreferences());
                if (!success) {
                    return false;
                }
            }
        }
        return MainApp.config.readyToConstruction();
    }
}