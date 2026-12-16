package model;

import java.util.List;

/**
 * Représente un étudiant avec son identifiant et ses préférences de chambres.
 */
public class Student {
	private final char id;
	private List<Integer> preferences;
	
	/**
	 * Crée un étudiant avec son identifiant et ses préférences.
	 *
	 * @param id identifiant de l'étudiant
	 * @param preferences préférences de chambres
	 */
	public Student(char id, List<Integer> preferences) {
		this.id = id;
		this.preferences = List.copyOf(preferences);
	}
	
	/**
	 * Retourne l'identifiant de l'étudiant.
	 *
	 * @return l'identifiant de l'étudiant
	 */
	public char getId() {
		return id;
	}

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
