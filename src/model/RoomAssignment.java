package model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Stocke l'affectation des étudiants aux chambres et permet notamment d'échanger leurs chambres.
 */
public class RoomAssignment {
	private final Map<Character, Integer> assignments = new LinkedHashMap<>();
	private final Set<Character> validStudentIds;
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
     * @param room le numéro de chambre
     * @throws IllegalArgumentException si l'étudiant ou la chambre est invalide,
     * ou si la chambre est déjà attribuée
     */
    public void assign(char studentId, int room) {
        studentId = normalizeStudentId(studentId);
        validateStudentId(studentId);
        validateRoom(room);

        // La chambre ne doit pas être déjà attribuée à un autre étudiant.
        for (Map.Entry<Character, Integer> entry : assignments.entrySet()) {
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
    public void swap(char firstId, char secondId) {
        firstId = normalizeStudentId(firstId);
        secondId = normalizeStudentId(secondId);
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
     * Retourne le numéro de la chambre attribuée à un étudiant.
     *
     * @param studentId l'identifiant de l'étudiant
     * @return le numéro de chambre attribué
     * @throws IllegalArgumentException si l'identifiant est invalide
     * @throws IllegalStateException si aucune chambre n'est attribuée
     */
    public int roomOf(char studentId) {
        studentId = normalizeStudentId(studentId);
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
    public Map<Character, Integer> getAssignments() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(assignments));
    }

    /**
     * Vérifie que l'étudiant existe.
     *
     * @param studentId l'identifiant à vérifier
     * @throws IllegalArgumentException si l'identifiant est inconnu
     */
    private void validateStudentId(char studentId) {
        if (!validStudentIds.contains(studentId)) {
            throw new IllegalArgumentException("Identifiant d'étudiant inconnu : " + studentId);
        }
    }

    /**
     * Vérifie que le numéro de chambre existe.
     *
     * @param room le numéro de chambre à vérifier
     * @throws IllegalArgumentException si le numéro est invalide
     */
    private void validateRoom(int room) {
        if (room < 1 || room > roomCount) {
            throw new IllegalArgumentException("Le numéro de chambre doit être compris entre 1 et " + roomCount);
        }
    }

    /**
     * Convertit l'identifiant de l'étudiant en majuscule.
     *
     * @param studentId l'identifiant à normaliser
     * @return l'identifiant en majuscule
     */
    private char normalizeStudentId(char studentId) {
        return Character.toUpperCase(studentId);
    }
}
