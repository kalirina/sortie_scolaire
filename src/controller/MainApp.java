package controller;

import java.io.IOException;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import model.Configuration;

public class MainApp extends Application {
	
	public static Configuration config = new Configuration();
	private static Stage primaryStage;
	
	@Override
	public void start(Stage stage) {
	    try {
	        primaryStage = stage;
	        stage.setTitle("Sortie scolaire - Répartitition des chambres");
	        System.out.println("1 - avant switchScene");
	        switchScene("/ressources/fxml/demarrage.fxml");
	        System.out.println("2 - apres switchScene, avant show");
	        stage.show();
	        System.out.println("3 - apres show, width=" + stage.getWidth() + " height=" + stage.getHeight());
	        stage.centerOnScreen();
	        stage.toFront();
	    } catch (Exception e) {
	        System.out.println("ERREUR: " + e);
	        e.printStackTrace();
	    }
	}
	
	public static void switchScene(String fxmlPath) throws IOException {
		Parent root = FXMLLoader.load(MainApp.class.getResource(fxmlPath));
        primaryStage.setScene(new Scene(root));
	}
	
	public static void main(String[] args) {
		launch(args);
	}

}
