package controller;

import java.io.IOException;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/**
 * Contrôleur de la configuration manuelle du groupe.
 */
public class HomeController {
    @FXML
    private TextField fieldN;

    @FXML
    private Label lblError;

    /**
     * Vérifie le nombre d'étudiants, initialise la configuration et ouvre la vue des relations.
     *
     * @throws IOException si le chargement de la vue échoue
     */
    @FXML
    private void handleConfirm() throws IOException {
        int n;
        try {
            n = Integer.parseInt(fieldN.getText().trim());
        } catch (NumberFormatException e) {
            lblError.setText("Veuillez entrer un nombre entier");
            return;
        }
        if (n < 1 || n > 26) {
            lblError.setText("Le nombre doit être entre 1 et 26");
            return;
        }

        MainApp.config.demarrer(n);

        MainApp.switchScene("/ressources/fxml/relationship.fxml");
    }

    /**
     * Retourne à l'écran d'accueil.
     *
     * @throws IOException si le chargement de l'écran échoue
     */
    @FXML
    private void handleBack() throws IOException {
        MainApp.switchScene("/ressources/fxml/demarrage.fxml");
    }
}