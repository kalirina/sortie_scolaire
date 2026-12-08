package model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class RoomAssignment {
	private final Map<Character, Integer> assignments = new LinkedHashMap<>();
	private final Set<Character> validStudentIds;
	private final int roomCount;

    public RoomAssignment(Configuration configuration) {
        validStudentIds = Set.copyOf(configuration.getStudentIds());
        roomCount = configuration.getN();
    }

    public void assign(char studentId, int room) {
        studentId = normalizeStudentId(studentId);
        validateStudentId(studentId);
        validateRoom(room);

        for (Map.Entry<Character, Integer> entry : assignments.entrySet()) {
            if (entry.getKey() != studentId && entry.getValue() == room) {
                throw new IllegalArgumentException("Room is already assigned to another student");
            }
        }
        assignments.put(studentId, room);
    }

    public void swap(char firstId, char secondId) {
        firstId = normalizeStudentId(firstId);
        secondId = normalizeStudentId(secondId);
        validateStudentId(firstId);
        validateStudentId(secondId);

        Integer firstRoom = assignments.get(firstId);
        Integer secondRoom = assignments.get(secondId);
        if (firstRoom == null || secondRoom == null) {
            throw new IllegalStateException("Both students must have assigned rooms before swapping");
        }

        assignments.put(firstId, secondRoom);
        assignments.put(secondId, firstRoom);
    }

    public int roomOf(char studentId) {
        studentId = normalizeStudentId(studentId);
        validateStudentId(studentId);
        Integer room = assignments.get(studentId);
        if (room == null) {
            throw new IllegalStateException("Student has no assigned room");
        }
        return room;
    }

    public Map<Character, Integer> getAssignments() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(assignments));
    }

    private void validateStudentId(char studentId) {
        if (!validStudentIds.contains(studentId)) {
            throw new IllegalArgumentException("Unknown student identifier: " + studentId);
        }
    }

    private void validateRoom(int room) {
        if (room < 1 || room > roomCount) {
            throw new IllegalArgumentException("Room number must be between 1 and " + roomCount);
        }
    }

    private char normalizeStudentId(char studentId) {
        return Character.toUpperCase(studentId);
    }
}
