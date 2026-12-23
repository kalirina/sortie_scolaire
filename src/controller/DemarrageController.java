package controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

import javafx.fxml.FXML;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.stage.FileChooser;

import io.ConfigurationInput;
import model.Configuration;

/**
 * Contrôleur de l'écran de démarrage de l'application.
 */
public class DemarrageController {

	@FXML
	private Button importButton;

	/**
	 * Ouvre l'interface de configuration manuelle.
	 * @throws IOException si le chargement de la vue échoue
	 */
	@FXML
	private void handleStart() throws IOException {
		MainApp.config = new Configuration();
		MainApp.sourceFile = null;
		MainApp.switchScene("/ressources/fxml/home.fxml");
	}

	/**
	 * Importe une configuration depuis un fichier texte.
	 */
	@FXML
	private void handleImport(){
		FileChooser fileChooser = new FileChooser();
		fileChooser.setTitle("Importer une configuration");
		fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers texte (*.txt)", "*.txt"));

		File file = fileChooser.showOpenDialog(importButton.getScene().getWindow());
		if (file==null){
			return;
		}
		Configuration configuration;

		try{
			ConfigurationInput input = new ConfigurationInput();
			configuration = input.read(file.toPath());
		}catch (IllegalArgumentException exception){
			showError("Configuration invalide", exception.getMessage());
			return;
		} catch (IOException exception) {
			showError("Erreur de lecture", exception.getMessage());
			return;
		}
		Configuration previousConfiguration = MainApp.config;
		Path previousSourceFile = MainApp.sourceFile;
		MainApp.config = configuration;
		MainApp.sourceFile = file.toPath().toAbsolutePath().normalize();
		try {
			MainApp.switchScene("/ressources/fxml/assignment.fxml");
		} catch (IOException exception) {
			MainApp.config = previousConfiguration;
			MainApp.sourceFile = previousSourceFile;
			showError("Erreur de changement", exception.getMessage());
		}
	}

	/**
	 * Ferme l'application.
	 */
	@FXML
	private void handleExit(){
		Platform.exit();
	}

	/**
	 * Affiche un message d'erreur.
	 * @param title titre du message
	 * @param message description de l'erreur
	 */
	private void showError(String title, String message) {
		Alert alert = new Alert(Alert.AlertType.ERROR);
		alert.initOwner(importButton.getScene().getWindow());
		alert.setTitle("Erreur");
		alert.setHeaderText(title);
		alert.setContentText(message);
		alert.showAndWait();
	}
}
