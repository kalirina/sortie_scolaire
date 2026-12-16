package io;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import model.RoomAssignment;

/**
 * Écrit une affectation de chambres dans un fichier texte.
 */
public class AssignmentOutput {

	/**
	 * Enregistre l'affectation et son score dans le fichier indiqué.
	 *
	 * @param filePath chemin du fichier de sortie
	 * @param assignment affectation à enregistrer
	 * @param score nombre d'étudiants jaloux pour cette affectation
	 * @throws IOException si le fichier ne peut pas être écrit
	 * @throws IllegalArgumentException si le score est négatif
	 * @throws NullPointerException si le chemin ou l'affectation est nul
	 */
	public void write(Path filePath, RoomAssignment assignment, int score) throws IOException {
		Objects.requireNonNull(filePath, "Le chemin du fichier ne peut pas être nul");
		Objects.requireNonNull(assignment, "L'affectation ne peut pas être nulle");
		if (score < 0) {
			throw new IllegalArgumentException("Le score ne peut pas être négatif");
		}

		List<String> lines = new ArrayList<>();
		for (Map.Entry<Character, Integer> entry : assignment.getAssignments().entrySet()) {
			lines.add("affectation(" + entry.getKey() + "," + entry.getValue() + ").");
		}
		lines.add("cout(" + score + ").");

		Files.write(filePath, lines, StandardCharsets.UTF_8);
	}
}
