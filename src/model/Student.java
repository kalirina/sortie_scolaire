package model;

import java.util.List;

/**
 * Représente un étudiant avec son identifiant, son nom et ses préférences de chambres.
 */
public class Student {
	private final int id;
	private final String name;
	private List<Integer> preferences;
	
	/**
	 * Crée un étudiant avec son identifiant, son nom et ses préférences.
	 *
	 * @param id identifiant de l'étudiant
	 * @param name nom de l'étudiant
	 * @param preferences préférences de chambres
	 */
	public Student(int id, String name, List<Integer> preferences) {
		this.id = id;
		this.name = name;
		this.preferences = List.copyOf(preferences);
	}
	
	/**
	 * Retourne l'identifiant de l'étudiant.
	 *
	 * @return l'identifiant de l'étudiant
	 */
	public int getId() { return id; }

	/**
	 * Retourne le nom de l'étudiant.
	 *
	 * @return le nom de l'étudiant
	 */
	public String getName() { return name; }

	/**
	 * Retourne une copie des préférences de l'étudiant.
	 *
	 * @return les préférences de chambres
	 */
	public List<Integer> getPreferences() {
		return List.copyOf(preferences);
	}

	/**
	 * Remplace les préférences de l'étudiant.
	 *
	 * @param preferences nouvelles préférences de chambres
	 */
	public void setPreferences(List<Integer> preferences) {
		this.preferences = List.copyOf(preferences);
	}
}
