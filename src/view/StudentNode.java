package view;

import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;
import model.Student;
import javafx.scene.control.Label;
import javafx.css.PseudoClass;


public class StudentNode  extends StackPane {
    private final Student student;
    private static final PseudoClass SELECTED = PseudoClass.getPseudoClass("selected");
    private static final PseudoClass JEALOUS = PseudoClass.getPseudoClass("jealous");

    public StudentNode(Student student, double radius){
        this.student = student;
        this.getStyleClass().add("student-node");

        this.getStyleClass().add("student-" + Character.toLowerCase(student.getId()));

        this.getStylesheets().add(StudentNode.class.getResource("/ressources/css/student.css").toExternalForm());

        Circle shape = new Circle(radius);
        shape.getStyleClass().add("student-shape");

        Label label = new Label(String.valueOf(student.getId()));
        label.getStyleClass().add("student-label");

        this.getChildren().addAll(shape, label);
    }

    public Student getStudent(){
        return this.student;
    }

    public void setSelected(boolean selected) {
        pseudoClassStateChanged(SELECTED, selected);
    }

    /**
     * Modifie l'état visuel d'un étudiant jaloux.
     *
     * @param jealous true si l'étudiant est jaloux
     */
    public void setJealous(boolean jealous) {
        pseudoClassStateChanged(JEALOUS, jealous);
    }
}
