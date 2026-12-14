package view;

import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;

/* Représentation graphique d'une chambre */

public class RoomNode extends StackPane {

    private final int roomId;

    /* Constructeur */
    public RoomNode(int roomId, double size){
        this.roomId = roomId;
        this.getStyleClass().add("room-node");

        Rectangle shape = new Rectangle(size,size);
        shape.getStyleClass().add("room-shape");

        Label label = new Label("R" + roomId);
        label.getStyleClass().add("room-label");

        getChildren().addAll(shape, label);

        getStylesheets().add(RoomNode.class.getResource("/ressources/css/room.css").toExternalForm());
    }

    /* roomId getter */
    public int getRoomId(){
        return roomId;
    }
}
