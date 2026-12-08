package service;

import java.util.ArrayList;
import java.util.List;

import model.Configuration;
import model.RoomAssignment;
import model.Student;

public class AssignmentService {

	public RoomAssignment solveNaive(Configuration configuration) {
		if (!configuration.readyToConstruction()) {
			throw new IllegalStateException("Configuration is not ready for assignment");
		}

		List<Integer> availableRooms = new ArrayList<>();
		for (int room = 1; room <= configuration.getN(); room++) {
			availableRooms.add(room);
		}

		RoomAssignment assignment = new RoomAssignment(configuration);
		for (Student student : configuration.getStudents()) {
			for (int room : student.getPreferences()) {
				if (availableRooms.remove(Integer.valueOf(room))) {
					assignment.assign(student.getId(), room);
					break;
				}
			}
		}

		return assignment;
	}
}