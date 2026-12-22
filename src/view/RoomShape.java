package view;

import javafx.scene.Group;
import javafx.scene.shape.SVGPath;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineJoin;

/**
 * Reperésente la forme vectorielle d'une chambre.
 */
public class RoomShape extends Group {

    /**
     * Construct la représentation graphique d'une chambre.
     */
    public RoomShape(){
        this.getStyleClass().add("room-shape");
        createArchitecture();
        createBed();
        createTextiles();
        createNamePlate();
        createOutline();
    }

    /**
     * Ajoute un élément vectoriel à la chambre.
     *
     * @param content coordonnées du tracé SVG
     * @param fill couleur de remplissage
     * @param stroke couleur du contour
     * @return élément vectoriel créé
     */
    private SVGPath addPath(String content, String fill, String stroke) {
        SVGPath path = new SVGPath();
        path.setContent(content);
        path.setFill(fill == null ? Color.TRANSPARENT : Color.web(fill));
        path.setStroke(stroke == null ? null : Color.web(stroke));
        path.setStrokeWidth(0.5);
        this.getChildren().add(path);
        return path;
    }

    /**
     * Crée les murs et le sol de la chambre.
     */
    private void createArchitecture() {
        addPath("M80.5 15.5L2.5 49.4999V120.5L65.5 91.0192L80.5 84V15.5Z", "#E4DDD4", null);
        addPath("M186 61.5L80.5 15.5V84L186 138.5V61.5Z", "#F5F0E8", null);
        addPath("M2.5 120.5L110.5 180L186 138.5L80.5 84L65.5 91.0192L2.5 120.5Z", "#DCC4A6", null);
        addPath("M186 138.5L110.5 180L2.5 120.5V49.4999L80.5 15.5L186 61.5V138.5ZM80.5 15.5V84M2.5 120.5L65.5 91.0192L80.5 84M186 138.5L80.5 84", null, "#756B60");
    }

    /**
     * Crée le sommier, les pieds et le matelas du lit.
     */
    private void createBed() {
        addPath("M94.0538 153L97.5538 151L120.554 137.922L123.054 136.5L127.554 134V129.5L94.0538 148V153Z", "#B99C79", null);
        addPath("M97.5538 155.5V151L94.0538 153V157.5L97.5538 155.5Z", "#9A7959", null);
        addPath("M90.5538 155.5L94.0538 157.5V153L90.5538 151V155.5Z", "#9A7959", null);
        addPath("M124.054 140.5L127.554 138.5V134L124.054 136V140.5Z", "#9A7959", null);
        addPath("M120.554 138.5L124.054 140.5V136L127.554 134L123.054 136.5L120.554 137.922V138.5Z", "#9A7959", null);
        addPath("M21.0001 115.111V113.392L17.5001 111.5V117.111L21.0001 115.111Z", "#9A7959", null);
        addPath("M14 109.5L17.5001 111.5L21.0001 113.392L90.5538 151L94.0538 153V148L14.0001 105.5L14 109.5Z", "#B99C79", null);
        addPath("M14.0001 115.111L17.5001 117.111V111.5L14 109.5L14.0001 115.111Z", "#9A7959", null);
        addPath("M14 109.5L14.0001 115.111L17.5001 117.111L21.0001 115.111V113.392M17.5001 111.5L21.0001 113.392L90.5538 151L94.0538 153M17.5001 117.111V111.5M94.0538 148L14.0001 105.5L14 109.5V114.723M14 109.5L17.5001 111.5M120.554 137.922V138.5L124.054 140.5L127.554 138.5V134M124.054 140.5V136L127.554 134M127.554 134V129.5L94.0538 148M127.554 134L123.054 136.5L120.554 137.922M94.0538 148V153M97.5538 151V155.5L94.0538 157.5L90.5538 155.5V151M94.0538 157.5V153M90.5538 151L17.5001 111.5M120.554 137.922L97.5538 151L94.0538 153", null, "#000000");
        addPath("M14.5 98L50 83L127 122.5L94 141Z", "#FFFDF8", null);
        addPath("M14.5 98V105.5L94 148V141L40 111.792L14.5 98Z", "#E3DED5", null);
        addPath("M94 141V148L127 129.5V122.5L94 141Z", "#E3DED5", null);
        addPath("M41 84C41 84 24 89.5 23.5 92C23.4014 92.4929 23.5572 93.1423 23.9126 93.8786C25.36 96.8764 30.1182 101.315 34.5 102.5C39.958 103.976 40 105 42.5 104.5C45 104 48.5 102 48.5 102C48.5 102 64 96.5 62.5 93.5C55.7417 86.7417 50.5017 84.6026 47.5 83.8851C47.4605 83.8756 47.4215 83.8665 47.3828 83.8575C46.3045 83.6081 45.528 83.5438 45.0887 83.5075C45.077 83.5065 45.0655 83.5056 45.0542 83.5047C45.0355 83.5031 45.0174 83.5016 45 83.5001C44.2985 83.4406 44.1986 83.0872 43.5 82.9999C42.6335 82.8916 41 84 41 84Z", "#FFFFFF", "#1E1E1E");
        addPath("M23.9126 93.8786L22.5 94.5L14.5 98V105.5L94 148L127 129.5V122.5L72.4177 94.5L50 83L47.5 83.8851M14.5 98L40 111.792M94 148V141M94 141L127 122.5M94 141L40 111.792M40 119V111.792M72.4177 94.5L40 111V111.792", null, "#1E1E1E");
    }

    /**
     * Crée les éléments textiles dont les couleurs identifient la chambre.
     */
    private void createTextiles() {
        addPath("M86.5 154.5V137L47 115.5V133L86.5 154.5Z", "#2874A5", "#000000").getStyleClass().add("room-blanket-side");
        addPath("M80 98L47 115.5L86.5 137L120 119L80 98Z", "#388BC2", "#000000").getStyleClass().add("room-blanket-top");
        addPath("M52 101C49.8585 100.694 45.7626 98.84 45.5 98.5C45.1542 98.4663 43.4361 97.2727 43 96C42.8379 94.8797 42.8271 94.2848 43.5 93.5C43.5 93.5 42.7599 93.8236 42.4999 94.5C42.24 95.1764 41.7948 96.0257 41.9999 97C42.2844 98.3511 43.4548 98.841 44.4999 99.5C47.8469 101.325 50.4999 102 50.9999 102C51.4999 102 52 101 52 101Z", "#7CCCCB", "#000000").getStyleClass().add("room-pillow-side");
        addPath("M50 91.5L49 94L48.4999 93.8571L45.5 93C44.6919 92.9667 44.1997 92.6213 43.5 93.5C42.8271 94.2848 42.8379 94.8797 43 96C43.4361 97.2727 45.1542 98.4663 45.5 98.5C45.7626 98.84 49.8585 100.694 52 101C52 101 54.215 96.8349 54 94C53.9247 93.0072 54.1294 92.2715 53.5 91.5C52.948 90.8234 52.3665 90.3917 51.5 90.5C50.8014 90.5873 50 91.5 50 91.5Z", "#B9E2E1", "#000000").getStyleClass().add("room-pillow-top");
    }

    /**
     * Crée la plaque destinée au nom de la chambre.
     */
    private void createNamePlate() {
        addPath("M91 37.1943C91 35.0036 93.272 33.5516 95.2601 34.4718L176.76 72.1947C177.821 72.6857 178.5 73.7482 178.5 74.9172V97.3057C178.5 99.4964 176.228 100.948 174.24 100.028L92.7399 62.3053C91.679 61.8143 91 60.7518 91 59.5828V37.1943Z", "#E6D5BD", "#AD987E");
    }

    /**
     * Crée le contour extérieur utilisé pour mettre en évidence la chambre attribuée.
     */
    private void createOutline() {
        SVGPath outline = addPath("M186 138.5L110.5 180L2.5 120.5V49.4999L80.5 15.5L186 61.5Z", null, null);
        outline.getStyleClass().add("room-outline");
        outline.setStrokeWidth(4);
        outline.setStrokeLineJoin(StrokeLineJoin.ROUND);
        outline.setMouseTransparent(true);
    }
}
