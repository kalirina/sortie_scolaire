package view;

import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;

import model.Student;

/**
 * Représente graphiquement un étudiant.
 */
public class StudentNode extends StackPane {
    private final Student student;
    private static final PseudoClass SELECTED = PseudoClass.getPseudoClass("selected");
    private static final PseudoClass JEALOUS = PseudoClass.getPseudoClass("jealous");

    /**
     * Crée une représentation graphique d'un étudiant.
     *
     * @param student étudiant représenté
     * @param radius rayon du cercle en pixels
     */
    public StudentNode(Student student, double radius) {
        this.student = student;
        this.getStyleClass().add("student-node");
        this.getStyleClass().add("student-" + (char) ('a' + student.getId() % 26));
        this.getStylesheets().add(StudentNode.class.getResource("/ressources/css/student.css").toExternalForm());

        Circle shape = new Circle(radius);
        shape.getStyleClass().add("student-shape");

        Label label = new Label(student.getName());
        label.getStyleClass().add("student-label");
        label.setMaxWidth(radius * 2 - 8);
        label.setAlignment(Pos.CENTER);

        Tooltip.install(this, new Tooltip(student.getName()));

        this.getChildren().addAll(shape, label);
    }

    /**
     * Retourne l'étudiant représenté.
     *
     * @return l'étudiant associé au nœud
     */
    public Student getStudent() {
        return student;
    }

    /**
     * Modifie l'état de sélection de l'étudiant.
     *
     * @param selected indique si l'étudiant est sélectionné
     */
    public void setSelected(boolean selected) {
        pseudoClassStateChanged(SELECTED, selected);
    }

    /**
     * Modifie l'état de jalousie de l'étudiant.
     *
     * @param jealous indique si l'étudiant est jaloux
     */
    public void setJealous(boolean jealous) {
        pseudoClassStateChanged(JEALOUS, jealous);
    }
}