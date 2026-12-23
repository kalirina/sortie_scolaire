package model;

import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.Set;

/**
 * Stocke les étudiants, les chambres et leurs relations, et permet de valider la configuration du groupe.
 */
public class Configuration {
	private Map<Integer, Student> students = new LinkedHashMap<>();
	private Map<Integer, String> rooms = new LinkedHashMap<>();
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
	public List<Integer> getStudentIds() {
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
	public Student getStudent(int id) { return students.get(id);}

	/**
	 * Recherche un étudiant par son nom.
	 *
	 * @param name nom de l'étudiant
	 * @return l'étudiant correspondant, ou {@code null} s'il n'existe pas
	 */
	public Student getStudentByName(String name) {
		for (Student student : students.values()) {
			if (student.getName().equals(name)) {
				return student;
			}
		}
		return null;
	}

	/**
	 * Retourne le nom d'une chambre.
	 *
	 * @param id identifiant de la chambre
	 * @return le nom de la chambre, ou {@code null} si elle n'existe pas
	 */
	public String getRoomName(int id) { return rooms.get(id); }

	/**
	 * Recherche l'identifiant d'une chambre par son nom.
	 *
	 * @param name nom de la chambre
	 * @return l'identifiant de la chambre, ou -1 si elle n'existe pas
	 */
	public int getRoomId(String name) {
		for (Map.Entry<Integer, String> entry : rooms.entrySet()) {
			if (entry.getValue().equals(name)) {
				return entry.getKey();
			}
		}
		return -1;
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
	public boolean containsStudent(int id) {
		return students.containsKey(id);
	}

	/**
	 * Initialise les étudiants et les chambres avec des noms par défaut.
	 *
	 * @param studentCount le nombre d'étudiants
	 * @return {@code true} si la configuration est valide
	 */
	public boolean demarrer(int studentCount) {
		if (studentCount <= 0)
			return false;

		List<String> studentNames = new ArrayList<>();
		List<String> roomNames = new ArrayList<>();
		for (int id = 0; id < studentCount; id++) {
			studentNames.add(id < 26 ? String.valueOf((char) ('A' + id)) : "A" + (id - 25));
			roomNames.add(String.valueOf(id + 1));
		}
		return demarrer(studentNames, roomNames);
	}

	/**
	 * Initialise la configuration avec les noms des étudiants et des chambres.
	 *
	 * @param studentNames noms des étudiants
	 * @param roomNames noms des chambres
	 * @return {@code true} si la configuration est valide
	 */
	public boolean demarrer(List<String> studentNames, List<String> roomNames) {
		if (studentNames == null || roomNames == null || studentNames.isEmpty() || studentNames.size() != roomNames.size()) {
			return false;
		}
		if (!validNames(studentNames) || !validNames(roomNames)) { return false; }
		students = new LinkedHashMap<>();
		rooms = new LinkedHashMap<>();
		relations = new LinkedHashSet<>();

		for (int id=0; id<studentNames.size(); id++) {
			students.put(id, new Student(id, studentNames.get(id), List.of()));
			rooms.put(id + 1, roomNames.get(id));
		}

		return true;
	}

	/**
	 * Modifie les noms sans changer les identifiants, les relations ni les préférences.
	 * @param studentNames nouveaux noms des étudiants
	 * @param roomNames nouveaux noms des chambres
	 * @return true si les noms ont été modifiés
	 */
	public boolean rename(List<String> studentNames, List<String> roomNames) {
		if (studentNames == null || roomNames == null || studentNames.size() != students.size() || roomNames.size() != rooms.size()) {
			return false;
		}

		if (!validNames(studentNames) || !validNames(roomNames)) {
			return false;
		}

		for (int id = 0; id < studentNames.size(); id++) {
			students.get(id).setName(studentNames.get(id));
			rooms.put(id + 1, roomNames.get(id));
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
	public boolean containsRelation(int firstStudentId, int secondStudentId) {
		return firstStudentId != secondStudentId
				&& containsStudent(firstStudentId)
				&& containsStudent(secondStudentId)
				&& relations.contains(new Relation(firstStudentId, secondStudentId));
	}

	/**
	 * Ajoute une nouvelle relation entre deux étudiants.
	 *
	 * @param firstStudentId l'identifiant du premier étudiant
	 * @param secondStudentId l'identifiant du deuxième étudiant
	 * @return {@code true} si la relation est ajoutée
	 */
	public boolean newRelation(int firstStudentId, int secondStudentId) {
		if (firstStudentId == secondStudentId
				|| !containsStudent(firstStudentId)
				|| !containsStudent(secondStudentId)) {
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
	public boolean removeRelation(int firstStudentId, int secondStudentId) {
		if (firstStudentId == secondStudentId
				|| !containsStudent(firstStudentId)
				|| !containsStudent(secondStudentId)) {
			return false;
		}
		return relations.remove(new Relation(firstStudentId, secondStudentId));
	}

	/**
	 * Définit les préférences d'un étudiant après vérification de chaque chambre.
	 *
	 * @param id l'identifiant de l'étudiant
	 * @param preferences les identifiants de chambres classés par préférence
	 * @return {@code true} si les préférences sont enregistrées
	 */
	public boolean setPreferences(int id, List<Integer> preferences) {
		if (!containsStudent(id) || preferences == null || preferences.size() != getNumberStudents()) {
			return false;
		}
		Set<Integer> uniqueRooms = new HashSet<>();
		for (Integer room : preferences) {
			if (room == null || room < 1 || room > getNumberStudents() || !uniqueRooms.add(room)) {
				return false;
			}
		}
		students.get(id).setPreferences(preferences);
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
	 * Vérifie que les noms sont alphanumériques et uniques.
	 *
	 * @param names liste des noms à vérifier
	 * @return {@code true} si tous les noms sont valides
	 */
	private boolean validNames(List<String> names) {
		Set<String> uniqueNames = new HashSet<>();
		for (String name : names) {
			if (name == null || !name.matches("[a-zA-Z0-9]+") || !uniqueNames.add(name)) {
				return false;
			}
		}
		return true;
	}
}