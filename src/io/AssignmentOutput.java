package io;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import model.RoomAssignment;
import model.Configuration;
import model.Student;
import model.Relation;

/**
 * Écrit la configuration du groupe et son affectation dans un fichier texte.
 */
public class AssignmentOutput {

	/**
	 * Enregistre la configuration et l'affectation actuelle dans le fichier indiqué.
	 *
	 * @param filePath chemin du fichier de sortie
	 * @param configuration configuration du groupe
	 * @param assignment affectation à enregistrer
	 * @throws IOException si le fichier ne peut pas être écrit
	 * @throws NullPointerException si le chemin, la configuration ou l'affectation est nul
	 */
	public void write(Path filePath, Configuration configuration, RoomAssignment assignment) throws IOException {

		Objects.requireNonNull(filePath, "Le chemin du fichier ne peut pas être nul");
		Objects.requireNonNull(configuration, "La configuration ne peut pas être nulle");
		Objects.requireNonNull(assignment, "L'affectation ne peut pas être nulle");

		List<String> lines = new ArrayList<>();

		// Déclaration des étudiants
		for (Student student : configuration.getStudents()) {
			lines.add("personne(" + student.getName() + ").");
		}

		// Déclaration des chambres
		for (int roomId = 1; roomId <= configuration.getNumberStudents(); roomId++) {
			lines.add("chambre(" + configuration.getRoomName(roomId) + ").");
		}

		// Relations entre les étudiants
		for (Relation relation : configuration.getRelations()) {
			String firstName = configuration.getStudent(relation.getFirstStudentId()).getName();
			String secondName = configuration.getStudent(relation.getSecondStudentId()).getName();
			lines.add("deteste(" + firstName + "," + secondName + ").");
		}

		// Préférences des étudiants
		for (Student student : configuration.getStudents()) {
			List<String> roomNames = new ArrayList<>();
			for (int roomId : student.getPreferences()) {
				roomNames.add(configuration.getRoomName(roomId));
			}
			lines.add("preferences(" + student.getName() + "," + String.join(",", roomNames) + ").");
		}

		// Affectation actuelle
		for (Student student : configuration.getStudents()) {
			String roomName = configuration.getRoomName(assignment.roomOf(student.getId()));
			lines.add("affectation(" + student.getName() + "," + roomName + ").");
		}

		Files.write(filePath, lines, StandardCharsets.UTF_8);
	}
}