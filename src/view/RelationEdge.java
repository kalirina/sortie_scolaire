package view;

import javafx.scene.Group;
import javafx.scene.shape.QuadCurve;
import javafx.scene.Cursor;

import model.Relation;

/**
 * Représente graphiquement une relation d'inimitié entre deux étudiants.
 */
public class RelationEdge extends Group {
    private final Relation relation;
    private final QuadCurve visibleCurve;
    private final QuadCurve hitCurve;

    /**
     * Crée une relation courbée entre deux étudiants.
     *
     * @param relation relation représentée
     * @param startX abscisse du premier étudiant
     * @param startY ordonnée du premier étudiant
     * @param endX abscisse du second étudiant
     * @param endY ordonnée du second étudiant
     * @param centerX abscisse du centre du graphe
     * @param centerY ordonnée du centre du graphe
     * @param circularDistance distance entre les étudiants sur le périmètre du graphe
     */
    public RelationEdge(Relation relation, double startX, double startY, double endX, double endY, double centerX, double centerY, int circularDistance) {
        this.relation = relation;

        double middleX = (startX + endX) / 2;
        double middleY = (startY + endY) / 2;

        double dx = endX - startX;
        double dy = endY - startY;
        double edgeLength = Math.hypot(dx, dy);

        double normalX = edgeLength > 0 ? -dy / edgeLength : 0;
        double normalY = edgeLength > 0 ? dx / edgeLength : 0;

        double direction = normalX * (centerX - middleX) + normalY * (centerY - middleY);

        double curvature = getCurvature(circularDistance);
        double bend = Math.min(edgeLength * curvature, Math.abs(direction) * 0.8);
        bend = Math.copySign(bend, direction);

        double controlX = middleX + normalX * bend;
        double controlY = middleY + normalY * bend;

        visibleCurve = new QuadCurve(startX, startY, controlX, controlY, endX, endY);
        hitCurve = new QuadCurve(startX, startY, controlX, controlY, endX, endY);

        visibleCurve.setFill(null);
        hitCurve.setFill(null);

        hitCurve.setCursor(Cursor.CROSSHAIR);
        visibleCurve.setMouseTransparent(true);

        getChildren().addAll(visibleCurve, hitCurve);
        getStyleClass().add("relation-edge");

        visibleCurve.getStyleClass().add("relation-line");
        hitCurve.getStyleClass().add("relation-hitbox");

        getStylesheets().add(RelationEdge.class.getResource("/ressources/css/relation.css").toExternalForm());
    }

    /**
     * Retourne la relation représentée.
     *
     * @return relation associée à la courbe
     */
    public Relation getRelation() {
        return relation;
    }

    /**
     * Détermine la courbure selon la distance entre les étudiants sur le périmètre du graphe.
     *
     * @param circularDistance distance entre les étudiants
     * @return coefficient de courbure
     */
    private double getCurvature(int circularDistance) {
        if (circularDistance == 1) {
            return 0.12;
        }
        return 0.55 * Math.exp(-0.13 * (circularDistance - 2));
    }
}