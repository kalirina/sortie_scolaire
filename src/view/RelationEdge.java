package view;

import javafx.scene.Group;
import javafx.scene.shape.Line;
//import javafx.scene.ImageCursor;
//import javafx.scene.image.Image;
import javafx.scene.Cursor;

import model.Relation;

// Class is a visual representation of a hate Relation
public class RelationEdge extends Group {
    private final Relation relation;  // Relation instance
    private final Line visibleLine; // Visual line between students
    private final Line hitLine; // Invisible line between students that gives a bigger hitbox for deleting (convenience)
    //private static final ImageCursor DELETE_CURSOR = new ImageCursor(new Image(RelationEdge.class.getResource("/ressources/cursor/delete.png").toExternalForm()),16, 16); // Custom cursor for deleting edges

    // Constructor
    public RelationEdge(Relation relation, double startX, double startY, double endX, double endY){
        this.relation = relation;
        visibleLine = new Line(startX, startY, endX, endY);
        hitLine = new Line(startX, startY, endX, endY);
        //hitLine.setCursor(DELETE_CURSOR);
        hitLine.setCursor(Cursor.CROSSHAIR);

        getChildren().addAll(visibleLine, hitLine);
        getStyleClass().add("relation-edge");

        visibleLine.getStyleClass().add("relation-line");
        hitLine.getStyleClass().add("relation-hitbox");

        visibleLine.setMouseTransparent(true);

        getStylesheets().add(RelationEdge.class.getResource("/ressources/css/relation.css").toExternalForm());

        // OTLADKA
        hitLine.setOnMouseEntered(event -> {
            System.out.println("Mouse entered relation");
        });

        hitLine.setOnMouseExited(event -> {
            System.out.println("Mouse exited relation");
        });
    }

    // Getter
    public Relation getRelation(){
        return relation;
    }
}
