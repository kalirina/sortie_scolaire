package view;

import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import model.Student;

import java.util.ArrayList;
import java.util.List;

/**
 * Représente le fond animé de l'écran d'accueil.
 */
public class AnimatedBackground extends Pane {
    private final List<Animation> animations = new ArrayList<>();
    private final List<Decoration> decorations = new ArrayList<>();

    /**
     * Représente un élément décoratif et sa position relative.
     *
     * @param node élément graphique
     * @param x position horizontale relative
     * @param y position verticale relative
     */
    private record Decoration(Node node, double x, double y) {}

    /**
     * Crée le fond animé.
     */
    public AnimatedBackground() {
        this.getStyleClass().add("animated-background");
        this.setMouseTransparent(true);

        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(this.widthProperty());
        clip.heightProperty().bind(this.heightProperty());
        this.setClip(clip);

        createDecorations();

        this.widthProperty().addListener((obs, oldValue, newValue) -> updatePositions());
        this.heightProperty().addListener((obs, oldValue, newValue) -> updatePositions());

        this.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null) {
                stop();
            } else {
                play();
            }
        });
    }

    /**
     * Crée les étudiants décoratifs.
     */
    private void createDecorations() {
        addDecoration(createStudent(0, 65), 0.06, 0.12, 0.22, 30, 7);
        addDecoration(createStudent(1, 45), 0.25, 0.08, 0.15, 20, 9);
        addDecoration(createStudent(2, 30), 0.12, 0.42, 0.18, 15, 6);
        addDecoration(createStudent(3, 70), 0.88, 0.15, 0.24, 35, 10);
        addDecoration(createStudent(4, 38), 0.76, 0.35, 0.15, 20, 8);
        addDecoration(createStudent(5, 55), 0.92, 0.60, 0.20, 25, 11);
        addDecoration(createStudent(6, 75), 0.08, 0.85, 0.22, 30, 9);
        addDecoration(createStudent(7, 35), 0.30, 0.78, 0.16, 20, 7);
        addDecoration(createStudent(8, 50), 0.68, 0.92, 0.20, 25, 8);
        addDecoration(createStudent(9, 60), 0.90, 0.92, 0.18, 30, 10);
        addDecoration(createStudent(10, 25), 0.48, 0.08, 0.12, 15, 6);
        addDecoration(createStudent(11, 40), 0.47, 0.95, 0.15, 20, 9);
    }

    /**
     * Crée un étudiant décoratif sans nom.
     *
     * @param id identifiant utilisé pour déterminer la couleur
     * @param radius rayon de référence du nœud
     * @return représentation graphique de l'étudiant
     */
    private StudentNode createStudent(int id, double radius) {
        Student student = new Student(id, "", List.of());
        return new StudentNode(student, radius);
    }

    /**
     * Ajoute un élément décoratif au fond.
     *
     * @param node élément graphique
     * @param x position horizontale relative
     * @param y position verticale relative
     * @param opacity opacité de l'élément
     * @param distance amplitude du déplacement
     * @param duration durée du déplacement en secondes
     */
    private void addDecoration(Node node, double x, double y, double opacity, double distance, double duration) {
        node.setOpacity(opacity);
        node.setManaged(false);
        node.autosize();

        decorations.add(new Decoration(node, x, y));
        this.getChildren().add(node);

        animate(node, distance, duration);
    }

    /**
     * Actualise les positions selon les dimensions du fond.
     */
    private void updatePositions() {
        for (Decoration decoration : decorations) {
            Node node = decoration.node();
            double x = this.getWidth() * decoration.x() - node.getLayoutBounds().getWidth() / 2;
            double y = this.getHeight() * decoration.y() - node.getLayoutBounds().getHeight() / 2;

            node.relocate(x, y);
        }
    }

    /**
     * Anime un élément décoratif du fond.
     *
     * @param node élément graphique à animer
     * @param distance amplitude du déplacement
     * @param duration durée du déplacement en secondes
     */
    private void animate(Node node, double distance, double duration) {
        TranslateTransition translation = new TranslateTransition(Duration.seconds(duration), node);
        translation.setFromX(-distance / 3);
        translation.setToX(distance / 3);
        translation.setFromY(distance / 2);
        translation.setToY(-distance / 2);
        translation.setAutoReverse(true);
        translation.setCycleCount(Animation.INDEFINITE);
        translation.setInterpolator(Interpolator.EASE_BOTH);

        RotateTransition rotation = new RotateTransition(Duration.seconds(duration * 1.5), node);
        rotation.setFromAngle(-12);
        rotation.setToAngle(12);
        rotation.setAutoReverse(true);
        rotation.setCycleCount(Animation.INDEFINITE);
        rotation.setInterpolator(Interpolator.EASE_BOTH);

        ParallelTransition animation = new ParallelTransition(translation, rotation);
        animations.add(animation);
    }

    /**
     * Démarre les animations du fond.
     */
    public void play() {
        for (Animation animation : animations) {
            animation.play();
        }
    }

    /**
     * Arrête les animations du fond.
     */
    public void stop() {
        for (Animation animation : animations) {
            animation.stop();
        }
    }
}