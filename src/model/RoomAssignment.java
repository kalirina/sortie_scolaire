package model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Stocke l'affectation des étudiants aux chambres et permet notamment d'échanger leurs chambres.
 */
public class RoomAssignment {
	private final Map<Integer, Integer> assignments = new LinkedHashMap<>();
	private final Set<Integer> validStudentIds;
	private final int roomCount;

    /**
     * Crée une affectation vide pour les étudiants de la configuration.
     *
     * @param configuration configuration définissant les étudiants et les chambres
     */
    public RoomAssignment(Configuration configuration) {
        validStudentIds = Set.copyOf(configuration.getStudentIds());
        roomCount = configuration.getNumberStudents();
    }

    /**
     * Assigne une chambre à un étudiant.
     *
     * @param studentId l'identifiant de l'étudiant
     * @param room l'identifiant de la chambre
     * @throws IllegalArgumentException si l'étudiant ou la chambre est invalide,
     * ou si la chambre est déjà attribuée
     */
    public void assign(int studentId, int room) {
        validateStudentId(studentId);
        validateRoom(room);

        // La chambre ne doit pas être déjà attribuée à un autre étudiant.
        for (Map.Entry<Integer, Integer> entry : assignments.entrySet()) {
            if (entry.getKey() != studentId && entry.getValue() == room) {
                throw new IllegalArgumentException("La chambre est déjà attribuée à un autre étudiant");
            }
        }
        assignments.put(studentId, room);
    }

    /**
     * Échange les chambres de deux étudiants.
     *
     * @param firstId l'identifiant du premier étudiant
     * @param secondId l'identifiant du deuxième étudiant
     * @throws IllegalArgumentException si l'identifiant d'un étudiant est invalide
     * @throws IllegalStateException si l'un des étudiants n'a pas de chambre
     */
    public void swap(int firstId, int secondId) {
        validateStudentId(firstId);
        validateStudentId(secondId);

        // Les deux étudiants doivent avoir une chambre pour pouvoir les échanger.
        Integer firstRoom = assignments.get(firstId);
        Integer secondRoom = assignments.get(secondId);
        if (firstRoom == null || secondRoom == null) {
            throw new IllegalStateException("Les deux étudiants doivent avoir une chambre attribuée avant l'échange");
        }

        assignments.put(firstId, secondRoom);
        assignments.put(secondId, firstRoom);
    }

    /**
     * Retourne l'identifiant de la chambre attribuée à un étudiant.
     *
     * @param studentId l'identifiant de l'étudiant
     * @return l'identifiant de la chambre attribuée
     * @throws IllegalArgumentException si l'identifiant est invalide
     * @throws IllegalStateException si aucune chambre n'est attribuée
     */
    public int roomOf(int studentId) {

        validateStudentId(studentId);

        Integer room = assignments.get(studentId);
        if (room == null) {
            throw new IllegalStateException("Aucune chambre n'est attribuée à cet étudiant");
        }
        return room;
    }

    /**
     * Retourne les affectations actuelles.
     *
     * @return une copie non modifiable des affectations
     */
    public Map<Integer, Integer> getAssignments() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(assignments));
    }

    /**
     * Vérifie que l'étudiant existe.
     *
     * @param studentId l'identifiant à vérifier
     * @throws IllegalArgumentException si l'identifiant est inconnu
     */
    private void validateStudentId(int studentId) {
        if (!validStudentIds.contains(studentId)) {
            throw new IllegalArgumentException("Identifiant d'étudiant inconnu : " + studentId);
        }
    }

    /**
     * Vérifie que l'identifiant de la chambre existe.
     *
     * @param room l'identifiant de la chambre à vérifier
     * @throws IllegalArgumentException si l'identifiant est invalide
     */
    private void validateRoom(int room) {
        if (room < 1 || room > roomCount) {
            throw new IllegalArgumentException("Le numéro de chambre doit être compris entre 1 et " + roomCount);
        }
    }
}
