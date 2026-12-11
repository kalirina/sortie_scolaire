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

	public int getN() {
		return students.size();
	}

	public List<Character> getStudentIds() {
		return List.copyOf(students.keySet());
	}

	public List<Student> getStudents() {
		return List.copyOf(students.values());
	}

	public Student getStudent(char id) {
		return students.get(normalizeId(id));
	}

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
	 * @param n le nombre d'étudiants
	 * @return {@code true} si la configuration est valide
	 */
	public boolean demarrer(int n) {
		if (n <= 0 || n >= 27)
			return false;

		students = new LinkedHashMap<>();
		relations = new LinkedHashSet<>();

		for (char id = 'A'; id < 'A' + n; id++) {
			students.put(id, new Student(id, List.of()));
		}
		return true;
	}

	/**
	 * Vérifie que la relation existe entre deux étudiants différents.
	 *
	 * @param p1 l'identifiant du premier étudiant
	 * @param p2 l'identifiant du deuxième étudiant
	 * @return {@code true} si la relation existe
	 */
	public boolean containsRelation(char p1, char p2) {
		p1 = normalizeId(p1);
		p2 = normalizeId(p2);
		return p1 != p2 && containsStudent(p1) && containsStudent(p2)
				&& relations.contains(new Relation(p1, p2));
	}

	/**
	 * Ajoute une nouvelle relation entre deux étudiants.
	 *
	 * @param p1 l'identifiant du premier étudiant
	 * @param p2 l'identifiant du deuxième étudiant
	 * @return {@code true} si la relation est ajoutée
	 */
	public boolean newRelation(char p1, char p2) {
		p1 = normalizeId(p1);
		p2 = normalizeId(p2);
		if (p1 == p2 || !containsStudent(p1) || !containsStudent(p2)) {
			return false;
		}
		return relations.add(new Relation(p1, p2));
	}

	/**
	 * Supprime une relation entre deux étudiants.
	 *
	 * @param p1 l'identifiant du premier étudiant
	 * @param p2 l'identifiant du deuxième étudiant
	 * @return {@code true} si la relation est supprimée
	 */
	public boolean removeRelation(char p1, char p2) {
		p1 = normalizeId(p1);
		p2 = normalizeId(p2);
		if (p1 == p2 || !containsStudent(p1) || !containsStudent(p2)) {
			return false;
		}
		return relations.remove(new Relation(p1, p2));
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
		if (!containsStudent(studentId) || preferences == null || preferences.size() != getN()) {
			return false;
		}

		Set<Integer> rooms = new HashSet<>();
		for (Integer room : preferences) {
			if (room == null || room < 1 || room > getN() || !rooms.add(room)) {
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
				&& students.values().stream().allMatch(student -> student.getPreferences().size() == getN());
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