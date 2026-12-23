package view;

import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.SVGPath;
import javafx.scene.Group;
import javafx.scene.text.Text;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.control.OverrunStyle;
import javafx.scene.layout.Pane;
import javafx.scene.transform.Scale;

import model.Student;

/**
 * Représente graphiquement un étudiant.
 */
public class StudentNode extends StackPane {
    private final Student student;
    private static final PseudoClass SELECTED = PseudoClass.getPseudoClass("selected");
    private static final PseudoClass JEALOUS = PseudoClass.getPseudoClass("jealous");
    private final Label label;
    private final Tooltip tooltip;

    /**
     * Crée une représentation graphique d'un étudiant.
     *
     * @param student étudiant représenté
     * @param radius rayon de référence du nœud en pixels
     */
    public StudentNode(Student student, double radius) {
        this.student = student;
        this.getStyleClass().add("student-node");
        this.getStyleClass().add("student-" + (char) ('a' + student.getId() % 26));
        this.getStylesheets().add(StudentNode.class.getResource("/ressources/css/student.css").toExternalForm());

        SVGPath shape = new SVGPath();
        shape.setContent("M0.5 40.5L1 38.5L2 36.5L4 34.5L7 32L12 28.5L15 26.5L25 22.5L28.5 21L30.5 20L31 18.5L31.5 16L32.5 12.5L34 9L36.5 6L39 3.5L42 2L45 1L48.5 0.5H52L54 1L57 2L59.5 3.5L62 5.5L64 8.5L66 12.5L67.5 18.5L68 20L69 21L70.5 21.5L74 23L78 24.5L82.5 26.5L86.5 28.5L89 30L90.5 31L93 33L95.5 35.5L97.5 38.5L98 40L98.5 43V46L97.5 48.5L96.5 50.5L94.5 52.5L93 53.5L90.5 54.5L87.5 55L85 55.5H80L79.5 56L86.5 70L92.5 82.5L93.5 85L94 87.5V95L93.5 96.5L92.5 97.5L91.5 98L90 98.5L88 99H80.5L63 99.5L62 99L60.5 98L59.5 97L57.5 94.5L52.5 87L50.5 84.5L49 83L48.5 83.5L47.5 85L44.5 90L41.5 94.5L40 96.5L38.5 98L37 99L35.5 99.5L9.5 99L6.5 98L5 96.5L4.5 94.5V88.5L5 86.5L6 83.5L9 76.5L15.5 64L19 57V56H18L14 55.5H11.5L8.5 55L6.5 54L4.5 52.5L2.5 50.5L0.5 46.5V40.5Z");
        shape.getStyleClass().add("student-shape");

        label = new Label(student.getName());
        label.getStyleClass().add("student-label");
        label.setAlignment(Pos.CENTER);
        label.setMinSize(85, 30);
        label.setPrefSize(85, 30);
        label.setMaxSize(85, 30);
        label.setLayoutX(7.5);
        label.setLayoutY(30);
        label.setTextOverrun(OverrunStyle.ELLIPSIS);
        label.setMouseTransparent(true);

        adjustFontSize(label, 72, 40);

        SVGPath aura = createJealousAura();
        SVGPath outline = new SVGPath();
        outline.setContent(shape.getContent());
        outline.getStyleClass().add("student-outline");
        outline.setMouseTransparent(true);
        Group studentFigure = new Group(aura, outline, shape, label);

        double size = radius * 2;
        double scale = size / 100;

        studentFigure.getTransforms().add(new Scale(scale, scale, 0, 0));

        Pane container = new Pane(studentFigure);
        container.setMinSize(size, size);
        container.setPrefSize(size, size);
        container.setMaxSize(size, size);

        studentFigure.setManaged(false);

        tooltip = new Tooltip(student.getName());
        Tooltip.install(this, tooltip);

        this.getChildren().add(container);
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

    /**
     * Actualise le nom affiché sans modifier l'étudiant associé.
     * @param name nom à afficher
     */
    public void setDisplayedName(String name) {
        label.setText(name);
        tooltip.setText(name);
        adjustFontSize(label, 72, 40);
    }

    /**
     * Adapte la taille du texte à la largeur disponible.
     *
     * @param label étiquette contenant le nom de l'étudiant
     * @param maxWidth largeur maximale du texte
     * @param radius rayon de référence du nœud
     */
    private void adjustFontSize(Label label, double maxWidth, double radius) {
        double fontSize = radius * 0.7;
        double minFontSize = 9;

        Text text = new Text(label.getText());
        text.setFont(Font.font("System", FontWeight.BOLD, fontSize));

        while (text.getLayoutBounds().getWidth() > maxWidth && fontSize > minFontSize) {
            fontSize = Math.max(minFontSize, fontSize - 0.5);
            text.setFont(Font.font("System", FontWeight.BOLD, fontSize));
        }

        label.setStyle("-fx-font-size: " + fontSize + "px;");
    }

    /**
     * Crée l'aura représentant l'état de jalousie de l'étudiant.
     *
     * @return contour graphique de l'aura
     */
    private SVGPath createJealousAura() {
        SVGPath aura = new SVGPath();
        aura.setContent("M60.2244 0.479004L60.7251 1.30329L70.0098 17.1727L78.7109 5.37754L83.3916 26.5179L89.3223 19.1619L92.2871 34.8484L100.117 26.0443L97.5547 42.7023L108.772 36.5332L108.008 50.2579L117.565 45.6573L111.38 60.2772L120.214 56.8967L109.634 73.2524L118.739 68.731L119.358 69.4834L111.47 79.8706H117.58L108.355 92.3575L120.187 94.2146L109.074 102.804L120.05 110.29L108.723 114.41V126.049L97.0186 120.999L92.0713 125.907L83.1104 120.967L72.6865 125.893L64.585 117.613L60.4434 125.521L59.5576 125.055L59.7959 124.598L55.876 117.112L47.7744 125.392L37.3506 120.466L28.3896 125.407L23.4424 120.498L11.7383 125.548V113.909L0.411133 109.789L11.3867 102.303L0.274414 93.7137L12.1055 91.8566L2.88086 79.3696H8.99121L1.10254 68.9824L1.72168 68.23L10.8271 72.7514L0.24707 56.3957L9.08105 59.7762L2.89551 45.1563L12.4531 49.7569L11.6885 36.0323L22.9062 42.2014L20.3438 25.5433L28.1738 34.3474L31.1387 18.6609L37.0693 26.0169L41.75 4.87658L50.458 16.6806L59.7237 1.29108L60.2244 0.479004Z");
        aura.getStyleClass().add("student-jealous-aura");
        aura.setLayoutX(-10);
        aura.setLayoutY(-18);
        aura.setMouseTransparent(true);
        return aura;
    }
}