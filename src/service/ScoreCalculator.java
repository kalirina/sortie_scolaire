package service;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import model.Configuration;
import model.Relation;
import model.RoomAssignment;
import model.Student;

public class ScoreCalculator {

	public int calculateScore(Configuration configuration, RoomAssignment assignment) {
		return getJealousStudents(configuration, assignment).size();
	}

	public Set<Student> getJealousStudents(Configuration configuration, RoomAssignment assignment) {
		Set<Student> jealousStudents = new LinkedHashSet<>();

		for (Student student : configuration.getStudents()) {
			List<Integer> preferences = student.getPreferences();
			int assignedRank = preferences.indexOf(assignment.roomOf(student.getId()));
			if (assignedRank <= 0) {
				continue;
			}

			for (int rank = 0; rank < assignedRank; rank++) {
				int preferredRoom = preferences.get(rank);
				for (Relation relation : configuration.getRelations()) {
					if (!relation.contains(student.getId())) {
						continue;
					}

					Student relatedStudent = configuration.getStudent(
							relation.getOtherStudentId(student.getId()));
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