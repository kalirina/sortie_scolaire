package model;

import java.util.List;

/**
 * Représente un étudiant avec son identifiant et ses préférences de chambres.
 */
public class Student {
	private final char id;
	private List<Integer> preferences;
	
	public Student(char id, List<Integer> preferences) {
		this.id = id;
		this.preferences = List.copyOf(preferences);
	}
	
	public char getId() {
		return id;
	}

	public List<Integer> getPreferences() {
		return List.copyOf(preferences);
	}

	public void setPreferences(List<Integer> preferences) {
		this.preferences = List.copyOf(preferences);
	}
}
