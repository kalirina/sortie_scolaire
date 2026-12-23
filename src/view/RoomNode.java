package view;

import javafx.scene.control.Label;
import javafx.scene.text.Text;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.Pane;
import javafx.scene.Group;
import javafx.scene.control.OverrunStyle;
import javafx.scene.transform.Shear;
import javafx.geometry.Pos;
import javafx.css.PseudoClass;

/**
 * Représentation graphique d'une chambre.
 */
public class RoomNode extends StackPane {

    private final int roomId;
    private static final PseudoClass ASSIGNED = PseudoClass.getPseudoClass("assigned");
    private static final String[] ROOM_COLORS = {
            "#388BC2", "#C95D63", "#579B78", "#D9AD45",
            "#9275BD", "#D98BA8", "#399E9B", "#D98A52",
            "#697CC4", "#8D9E52", "#B8759D", "#648FAD"
    };
    private final Label label;
    private final Tooltip tooltip;

    /**
     * Crée une représentation graphique d'une chambre.
     *
     * @param roomId identifiant de la chambre
     * @param roomName nom de la chambre
     * @param size taille de la chambre en pixels
     */
    public RoomNode(int roomId, String roomName, double size) {
        this.roomId = roomId;
        this.getStyleClass().add("room-node");
        applyRoomColors();

        RoomShape shape = new RoomShape();

        label = new Label(roomName);
        label.getStyleClass().add("room-label");
        label.setAlignment(Pos.CENTER);
        label.setPrefSize(80, 28);
        label.setMaxSize(80, 28);
        label.setTextOverrun(OverrunStyle.ELLIPSIS);
        label.setLayoutX(94.75);
        label.setLayoutY(53.25);
        label.getTransforms().add(new Shear(0, 0.46286, 40, 14));

        adjustFontSize(label);

        tooltip = new Tooltip(roomName);
        Tooltip.install(this, tooltip);

        Group room = new Group(shape, label);

        double scale = size / Math.max(room.getBoundsInLocal().getWidth(), room.getBoundsInLocal().getHeight());

        room.setScaleX(scale);
        room.setScaleY(scale);

        Group figure = new Group(room);

        Pane container = new Pane(figure);
        container.setMinSize(size, size);
        container.setPrefSize(size, size);
        container.setMaxSize(size, size);

        figure.setManaged(false);
        figure.relocate((size - figure.getLayoutBounds().getWidth()) / 2, (size - figure.getLayoutBounds().getHeight()) / 2);

        this.getChildren().add(container);

        getStylesheets().add(RoomNode.class.getResource("/ressources/css/room.css").toExternalForm());
    }

    /**
     * Renvoie l'identifiant de la chambre.
     *
     * @return identifiant de la chambre
     */
    public int getRoomId() {
        return roomId;
    }

    /**
     * Modifie l'état visuel de la chambre attribuée.
     *
     * @param assigned true si la chambre est attribuée
     */
    public void setAssigned(boolean assigned) {
        pseudoClassStateChanged(ASSIGNED, assigned);
    }

    /**
     * Actualise le nom affiché de la chambre.
     *
     * @param name nom à afficher
     */
    public void setDisplayedName(String name) {
        label.setText(name);
        tooltip.setText(name);
        adjustFontSize(label);
    }

    /**
     * Définit les couleurs du textile selon l'identifiant de la chambre.
     */
    private void applyRoomColors() {
        int index = roomId - 1;
        int n = ROOM_COLORS.length;

        String blanketColor = ROOM_COLORS[index % n];
        String pillowColor = ROOM_COLORS[(index % n + index / n + 3) % n];

        this.setStyle("-blanket-color: " + blanketColor + "; -pillow-color: " + pillowColor + ";");
    }

    /**
     * Adapte la taille du texte à la largeur de la plaque.
     *
     * @param label étiquette contenant le nom de la chambre
     */
    private void adjustFontSize(Label label) {
        double fontSize = 22;
        double minFontSize = 9;
        double maxWidth = 74;

        Text text = new Text(label.getText());
        text.setFont(Font.font("System", FontWeight.BOLD, fontSize));

        while (text.getLayoutBounds().getWidth() > maxWidth && fontSize > minFontSize) {
            fontSize = Math.max(minFontSize, fontSize - 0.5);
            text.setFont(Font.font("System", FontWeight.BOLD, fontSize));
        }

        label.setStyle("-fx-font-size: " + fontSize + "px;");
    }
}