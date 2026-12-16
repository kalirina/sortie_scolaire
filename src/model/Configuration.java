package model;

import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Stocke les étudiants et leurs relations, et permet de valider la configuration du groupe.
 */
public class Configuration {
	private Map<Character, Student> students = new LinkedHashMap<>();
	private Set<Relation> relations = new LinkedHashSet<>();

	/**
	 * Retourne le nombre d'étudiants de la configuration.
	 *
	 * @return le nombre d'étudiants
	 */
	public int getNumberStudents() {
		return students.size();
	}

	/**
	 * Retourne les identifiants des étudiants.
	 *
	 * @return la liste des identifiants
	 */
	public List<Character> getStudentIds() {
		return List.copyOf(students.keySet());
	}

	/**
	 * Retourne les étudiants de la configuration.
	 *
	 * @return la liste des étudiants
	 */
	public List<Student> getStudents() {
		return List.copyOf(students.values());
	}

	/**
	 * Recherche un étudiant par son identifiant.
	 *
	 * @param id identifiant de l'étudiant
	 * @return l'étudiant correspondant, ou {@code null} s'il n'existe pas
	 */
	public Student getStudent(char id) {
		return students.get(normalizeId(id));
	}

	/**
	 * Retourne les relations de la configuration.
	 *
	 * @return l'ensemble des relations
	 */
	public Set<Relation> getRelations() {
		return Collections.unmodifiableSet(new LinkedHashSet<>(relations));
	}

	/**
	 * Vérifie si l'étudiant existe.
	 *
	 * @param id l'identifiant à vérifier
	 * @return {@code true} si l'étudiant existe
	 */
	public boolean containsStudent(char id) {
		return students.containsKey(normalizeId(id));
	}

	/**
	 * Initialise les étudiants à partir du nombre demandé.
	 *
	 * @param studentCount le nombre d'étudiants
	 * @return {@code true} si la configuration est valide
	 */
	public boolean demarrer(int studentCount) {
		if (studentCount <= 0 || studentCount >= 27)
			return false;

		students = new LinkedHashMap<>();
		relations = new LinkedHashSet<>();

		for (char id = 'A'; id < 'A' + studentCount; id++) {
			students.put(id, new Student(id, List.of()));
		}
		return true;
	}

	/**
	 * Vérifie que la relation existe entre deux étudiants différents.
	 *
	 * @param firstStudentId l'identifiant du premier étudiant
	 * @param secondStudentId l'identifiant du deuxième étudiant
	 * @return {@code true} si la relation existe
	 */
	public boolean containsRelation(char firstStudentId, char secondStudentId) {
		firstStudentId = normalizeId(firstStudentId);
		secondStudentId = normalizeId(secondStudentId);
		return firstStudentId != secondStudentId
				&& containsStudent(firstStudentId) && containsStudent(secondStudentId)
				&& relations.contains(new Relation(firstStudentId, secondStudentId));
	}

	/**
	 * Ajoute une nouvelle relation entre deux étudiants.
	 *
	 * @param firstStudentId l'identifiant du premier étudiant
	 * @param secondStudentId l'identifiant du deuxième étudiant
	 * @return {@code true} si la relation est ajoutée
	 */
	public boolean newRelation(char firstStudentId, char secondStudentId) {
		firstStudentId = normalizeId(firstStudentId);
		secondStudentId = normalizeId(secondStudentId);
		if (firstStudentId == secondStudentId
				|| !containsStudent(firstStudentId) || !containsStudent(secondStudentId)) {
			return false;
		}
		return relations.add(new Relation(firstStudentId, secondStudentId));
	}

	/**
	 * Supprime une relation entre deux étudiants.
	 *
	 * @param firstStudentId l'identifiant du premier étudiant
	 * @param secondStudentId l'identifiant du deuxième étudiant
	 * @return {@code true} si la relation est supprimée
	 */
	public boolean removeRelation(char firstStudentId, char secondStudentId) {
		firstStudentId = normalizeId(firstStudentId);
		secondStudentId = normalizeId(secondStudentId);
		if (firstStudentId == secondStudentId
				|| !containsStudent(firstStudentId) || !containsStudent(secondStudentId)) {
			return false;
		}
		return relations.remove(new Relation(firstStudentId, secondStudentId));
	}

	/**
	 * Définit les préférences d'un étudiant après vérification de chaque chambre.
	 *
	 * @param id l'identifiant de l'étudiant
	 * @param preferences les numéros de chambres classés par préférence
	 * @return {@code true} si les préférences sont enregistrées
	 */
	public boolean setPreferences(char id, List<Integer> preferences) {
		char studentId = normalizeId(id);
		if (!containsStudent(studentId) || preferences == null || preferences.size() != getNumberStudents()) {
			return false;
		}

		Set<Integer> rooms = new HashSet<>();
		for (Integer room : preferences) {
			if (room == null || room < 1 || room > getNumberStudents() || !rooms.add(room)) {
				return false;
			}
		}

		students.get(studentId).setPreferences(preferences);
		return true;
	}

	/**
	 * Vérifie que tous les étudiants ont établi leurs préférences.
	 *
	 * @return {@code true} si l'affectation peut être construite
	 */
	public boolean readyToConstruction() {
		return !students.isEmpty()
				&& students.values().stream().allMatch(
						student -> student.getPreferences().size() == getNumberStudents());
	}

	/**
	 * Convertit l'identifiant de l'étudiant en majuscule.
	 *
	 * @param id l'identifiant à normaliser
	 * @return l'identifiant en majuscule
	 */
	private char normalizeId(char id) {
		return Character.toUpperCase(id);
	}
}