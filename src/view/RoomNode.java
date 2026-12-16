package view;

import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import javafx.geometry.Pos;
import javafx.css.PseudoClass;

/**
 * Représentation graphique d'une chambre.
 */
public class RoomNode extends StackPane {

    private final int roomId;
    private static final PseudoClass ASSIGNED = PseudoClass.getPseudoClass("assigned");

    /**
     * Crée une représentation graphique d'une chambre.
     *
     * @param roomId identifiant de la chambre
     * @param roomName nom de la chambre
     * @param size taille de la chambre en pixels
     */
    public RoomNode(int roomId, String roomName, double size){
        this.roomId = roomId;
        this.getStyleClass().add("room-node");

        Rectangle shape = new Rectangle(size,size);
        shape.getStyleClass().add("room-shape");

        Label label = new Label(roomName);
        label.getStyleClass().add("room-label");
        label.setMaxWidth(size - 8);
        label.setAlignment(Pos.CENTER);

        Tooltip.install(this, new Tooltip(roomName));

        getChildren().addAll(shape, label);

        getStylesheets().add(RoomNode.class.getResource("/ressources/css/room.css").toExternalForm());
    }

    /**
     * Renvoie l'identifiant de la chambre.
     *
     * @return identifiant de la chambre
     */
    public int getRoomId(){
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
}