package controller;

import java.io.IOException;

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
     * Affiche le nombre actuel d'étudiants lors du retour sur la page.
     */
    @FXML
    private void initialize() {
        if (MainApp.config.getNumberStudents() > 0) {
            fieldN.setText(String.valueOf(MainApp.config.getNumberStudents()));
        }
    }

    /**
     * Vérifie le nombre d'étudiants, initialise la configuration et ouvre la personnalisation du groupe.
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
        if (MainApp.config.getNumberStudents() != n) {
            MainApp.config.demarrer(n);
            MainApp.sourceFile = null;
        }

        MainApp.switchScene("/ressources/fxml/personalization.fxml");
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