package controller;

import java.io.IOException;
import javafx.fxml.FXML;

public class DemarrageController {
	
	@FXML
	private void handleStart() throws IOException {
		MainApp.switchScene("/ressources/fxml/home.fxml");
	}

}
