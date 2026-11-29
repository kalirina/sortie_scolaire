package controller;

import java.io.IOException;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

public class HomeController {
	@FXML
    private TextField fieldN;

    @FXML
    private Label lblError;

    @FXML
    private void handleConfirm() {
        int n;
        try {
            n = Integer.parseInt(fieldN.getText().trim());
        } catch (NumberFormatException e) {
            lblError.setText("Veuillez entrer un nombre entier");
            return;
        }
        if (n < 1 || n > 26) {
            lblError.setText("Le nombre doit etre entre 1 et 26");
            return;
        }

        MainApp.config.initialiser(n);

        // временно - заменим на switchScene когда соберём экран 3
        System.out.println("n = " + n + ", studs = " + MainApp.config.get_s());
    }
    
    @FXML
    private void handleExit() {
    	Platform.exit();
    }
}
