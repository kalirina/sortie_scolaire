package service;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import model.Configuration;
import model.Relation;
import model.RoomAssignment;
import model.Student;

/**
 * Calcule les étudiants jaloux selon les relations, les préférences et l'affectation courante.
 */
public class ScoreCalculator {

	/**
	 * Calcule le nombre d'étudiants jaloux.
	 *
	 * @param configuration la configuration du groupe
	 * @param assignment l'affectation courante
	 * @return le nombre d'étudiants jaloux
	 */
	public int calculateScore(Configuration configuration, RoomAssignment assignment) {
		return getJealousStudents(configuration, assignment).size();
	}

	/**
	 * Retourne les étudiants jaloux d'une personne liée occupant une chambre mieux classée.
	 *
	 * @param configuration la configuration du groupe
	 * @param assignment l'affectation courante
	 * @return les étudiants jaloux
	 */
	public Set<Student> getJealousStudents(Configuration configuration, RoomAssignment assignment) {
		Set<Student> jealousStudents = new LinkedHashSet<>();

		for (Student student : configuration.getStudents()) {
			List<Integer> preferences = student.getPreferences();
			int assignedRank = preferences.indexOf(assignment.roomOf(student.getId()));
			if (assignedRank <= 0) {
				continue;
			}

			// Parcourt les chambres préférées mais non attribuées à cet étudiant.
			for (int rank = 0; rank < assignedRank; rank++) {
				int preferredRoom = preferences.get(rank);
				// Vérifie les relations de cet étudiant.
				for (Relation relation : configuration.getRelations()) {
					if (!relation.contains(student.getId())) {
						continue;
					}

					Student relatedStudent = configuration.getStudent(
							relation.getOtherStudentId(student.getId()));
					// L'étudiant est jaloux si la personne liée occupe cette chambre.
					if (relatedStudent != null
							&& assignment.roomOf(relatedStudent.getId()) == preferredRoom) {
						jealousStudents.add(student);
						break;
					}
				}
				if (jealousStudents.contains(student)) {
					break;
				}
			}
		}

		return Collections.unmodifiableSet(jealousStudents);
	}
}