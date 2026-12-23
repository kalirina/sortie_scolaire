package controller;

import java.io.IOException;
import java.nio.file.Path;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import model.Configuration;

/**
 * Représente le point d'entrée de l'application graphique et gère la navigation entre les écrans.
 */
public class MainApp extends Application {

	/** Configuration courante du groupe. */
	public static Configuration config = new Configuration();

	/** Chemin du fichier de configuration importé, ou null en mode manuel. */
	public static Path sourceFile;

	private static Stage primaryStage;

	/**
	 * Initialise et affiche la fenêtre principale de l'application.
	 *
	 * @param stage fenêtre principale fournie par JavaFX
	 */
	@Override
	public void start(Stage stage) {
		try {
			primaryStage = stage;

			primaryStage.setTitle("Sortie scolaire - Répartition des chambres");
			primaryStage.setWidth(1100);
			primaryStage.setHeight(750);
			primaryStage.setMinWidth(800);
			primaryStage.setMinHeight(600);
			primaryStage.setResizable(true);

			switchScene("/ressources/fxml/demarrage.fxml");

			primaryStage.show();
			primaryStage.centerOnScreen();
			primaryStage.toFront();
		} catch (Exception e) {
			System.err.println("Erreur lors du démarrage de l'application : " + e.getMessage());
			e.printStackTrace();
		}
	}

	/**
	 * Change l'écran affiché sans modifier les dimensions de la fenêtre.
	 *
	 * @param fxmlPath chemin du fichier FXML à charger
	 * @throws IOException si le chargement du fichier échoue
	 */
	public static void switchScene(String fxmlPath) throws IOException {
		Parent root = FXMLLoader.load(MainApp.class.getResource(fxmlPath));

		if (primaryStage.getScene() == null) {
			Scene scene = new Scene(root);
			scene.getStylesheets().add(MainApp.class.getResource("/ressources/css/application.css").toExternalForm());
			primaryStage.setScene(scene);
		} else {
			primaryStage.getScene().setRoot(root);
		}
	}

	/**
	 * Lance l'application graphique.
	 *
	 * @param args arguments de la ligne de commande
	 */
	public static void main(String[] args) {
		launch(args);
	}
}