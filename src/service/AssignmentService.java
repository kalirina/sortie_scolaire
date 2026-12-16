package service;

import java.util.ArrayList;
import java.util.List;

import model.Configuration;
import model.RoomAssignment;
import model.Student;

/**
 * Construit une affectation initiale en attribuant à chaque étudiant sa meilleure chambre disponible.
 */
public class AssignmentService {

	/**
	 * Affecte à chaque étudiant sa chambre préférée si elle est disponible.
	 *
	 * @param configuration la configuration du groupe
	 * @return l'affectation obtenue
	 * @throws IllegalStateException si les préférences ne sont pas toutes définies
	 */
	public RoomAssignment solveNaive(Configuration configuration) {
		if (!configuration.readyToConstruction()) {
			throw new IllegalStateException("La configuration n'est pas prête pour l'affectation");
		}

		List<Integer> availableRooms = new ArrayList<>();
		for (int room = 1; room <= configuration.getNumberStudents(); room++) {
			availableRooms.add(room);
		}

		RoomAssignment assignment = new RoomAssignment(configuration);
		for (Student student : configuration.getStudents()) {
			// Parcourt les chambres de la plus préférée à la moins préférée.
			for (int room : student.getPreferences()) {
				// Dès qu'une chambre est libre, elle est attribuée.
				if (availableRooms.remove(Integer.valueOf(room))) {
					assignment.assign(student.getId(), room);
					break;
				}
			}
		}

		return assignment;
	}
}