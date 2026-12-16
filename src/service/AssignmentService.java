package service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import model.Configuration;
import model.Relation;
import model.RoomAssignment;
import model.Student;

/**
 * Construit une affectation des chambres de façon naïve, approximative ou optimisée.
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

    /**
     * Améliore une affectation naïve par des échanges aléatoires entre étudiants liés.
     *
     * @param configuration la configuration du groupe
     * @param k             le nombre d'échanges à essayer
     * @return l'affectation obtenue
     * @throws IllegalStateException    si les préférences ne sont pas toutes définies
     * @throws IllegalArgumentException si le nombre d'essais n'est pas positif
     */
    public RoomAssignment solveApproximated(Configuration configuration, int k) {
        if (!configuration.readyToConstruction()) {
            throw new IllegalStateException("La configuration n'est pas prête pour l'affectation");
        }
        if (k <= 0) {
            throw new IllegalArgumentException("Le nombre d'essais doit être positif");
        }

        RoomAssignment assignment = solveNaive(configuration);
        Map<Integer, List<Integer>> neighbors = buildNeighbors(configuration.getRelations());
        List<Integer> studentsWithNeighbors = new ArrayList<>(neighbors.keySet());
        if (studentsWithNeighbors.isEmpty()) {
            return assignment;
        }

        Random random = new Random();
        ScoreCalculator scoreCalculator = new ScoreCalculator();
        int currentScore = scoreCalculator.calculateScore(configuration, assignment);

        for (int iteration = 0; iteration < k; iteration++) {
            int first = studentsWithNeighbors.get(random.nextInt(studentsWithNeighbors.size()));
            List<Integer> firstNeighbors = neighbors.get(first);
            int second = firstNeighbors.get(random.nextInt(firstNeighbors.size()));

            assignment.swap(first, second);
            int newScore = scoreCalculator.calculateScore(configuration, assignment);
            if (newScore < currentScore) {
                currentScore = newScore;
            } else {
                assignment.swap(first, second);
            }
        }
        return assignment;
    }

    /**
     * Construit la liste des voisins de chaque étudiant à partir des relations.
     *
     * @param relations les relations entre étudiants
     * @return les voisins de chaque étudiant, dans les deux sens
     */
    private Map<Integer, List<Integer>> buildNeighbors(Set<Relation> relations) {
        Map<Integer, List<Integer>> neighbors = new HashMap<>();
        for (Relation relation : relations) {
            int first = relation.getFirstStudentId();
            int second = relation.getSecondStudentId();
            neighbors.computeIfAbsent(first, ignored -> new ArrayList<>()).add(second);
            neighbors.computeIfAbsent(second, ignored -> new ArrayList<>()).add(first);
        }
        return neighbors;
    }

    /**
     * Échange les chambres de deux étudiants uniquement si cela réduit le nombre d'étudiants jaloux.
     *
     * @param configuration la configuration du groupe
     * @return l'affectation obtenue
     * @throws IllegalStateException si les préférences ne sont pas toutes définies
     */
    public RoomAssignment solveOptimized(Configuration configuration) {
        if (!configuration.readyToConstruction()) {
            throw new IllegalStateException("La configuration n'est pas prête pour l'affectation");
        }

        RoomAssignment assignment = solveNaive(configuration);
        int[][] ranks = precomputeRoomRanks(configuration);
        Set<Relation> relations = configuration.getRelations();
        List<Integer> studentIds = configuration.getStudentIds();
        ScoreCalculator scoreCalculator = new ScoreCalculator();
        int currentScore = scoreCalculator.calculateScore(configuration, assignment);

        while (currentScore > 0) {
            int bestDelta = 0;
            int bestFirst = -1;
            int bestSecond = -1;

            for (int firstIndex = 0; firstIndex < studentIds.size(); firstIndex++) {
                for (int secondIndex = firstIndex + 1; secondIndex < studentIds.size(); secondIndex++) {
                    int first = studentIds.get(firstIndex);
                    int second = studentIds.get(secondIndex);
                    Set<Integer> affected = getAffectedStudents(relations, first, second);
                    int oldAffectedScore = countJealous(affected, assignment, relations, ranks);

                    assignment.swap(first, second);
                    int newAffectedScore = countJealous(affected, assignment, relations, ranks);
                    assignment.swap(first, second);

                    int delta = newAffectedScore - oldAffectedScore;
                    if (delta < bestDelta) {
                        bestDelta = delta;
                        bestFirst = first;
                        bestSecond = second;
                    }
                }
            }

            if (bestFirst == -1) {
                return assignment;
            }

            assignment.swap(bestFirst, bestSecond);
            currentScore += bestDelta;
        }

        return assignment;
    }

    /**
     * Crée une table donnant le rang de chaque chambre dans les préférences de chaque étudiant.
     *
     * @param configuration la configuration du groupe
     * @return une table indexée par étudiant puis par chambre, où le rang zéro est la meilleure préférence
     */
    private int[][] precomputeRoomRanks(Configuration configuration) {
        int studentCount = configuration.getNumberStudents();
        int[][] ranks = new int[studentCount][studentCount + 1];

        for (Student student : configuration.getStudents()) {
            int studentIndex = student.getId();  //TODO Можно вообще убрать локальную переменную studentIndex и использовать student напрямую, обкашлять с Ирой
            List<Integer> preferences = student.getPreferences();
            for (int position = 0; position < preferences.size(); position++) {
                ranks[studentIndex][preferences.get(position)] = position;
            }
        }
        return ranks;
    }

    /**
     * Retourne les étudiants dont la jalousie peut changer après un échange de chambres.
     *
     * @param relations les relations entre étudiants
     * @param first     identifiant du premier étudiant échangé
     * @param second    identifiant du second étudiant échangé
     * @return les deux étudiants échangés et les étudiants liés à l'un d'eux
     */
    private Set<Integer> getAffectedStudents(Set<Relation> relations, int first, int second) {
        Set<Integer> affected = new HashSet<>();
        affected.add(first);
        affected.add(second);

        for (Relation relation : relations) {
            if (relation.contains(first) || relation.contains(second)) {
                affected.add(relation.getFirstStudentId());
                affected.add(relation.getSecondStudentId());
            }
        }
        return affected;
    }

    /**
     * Compte les étudiants jaloux parmi un sous-ensemble donné.
     *
     * @param students   identifiants des étudiants à vérifier
     * @param assignment l'affectation courante
     * @param relations  les relations entre étudiants
     * @param ranks      les rangs des chambres dans les préférences de chaque étudiant
     * @return le nombre d'étudiants jaloux dans le sous-ensemble
     */
    private int countJealous(Set<Integer> students, RoomAssignment assignment,
                             Set<Relation> relations, int[][] ranks) {
        int count = 0;
        for (int student : students) {
            if (isJealous(student, assignment, relations, ranks)) {
                count++;
            }
        }
        return count;
    }

    /**
     * Vérifie si un étudiant lié occupe une chambre mieux classée que celle attribuée à l'étudiant.
     *
     * @param student    identifiant de l'étudiant à vérifier
     * @param assignment l'affectation courante
     * @param relations  les relations entre étudiants
     * @param ranks      les rangs des chambres dans les préférences de chaque étudiant
     * @return {@code true} si l'étudiant est jaloux
     */
    private boolean isJealous(int student, RoomAssignment assignment,
                              Set<Relation> relations, int[][] ranks) {
        int studentIndex = student;
        int ownRoomRank = ranks[studentIndex][assignment.roomOf(student)];

        for (Relation relation : relations) {
            if (relation.contains(student)) {
                int relatedStudent = relation.getOtherStudentId(student);
                int relatedRoom = assignment.roomOf(relatedStudent);
                if (ranks[studentIndex][relatedRoom] < ownRoomRank) {
                    return true;
                }
            }
        }
        return false;
    }
}