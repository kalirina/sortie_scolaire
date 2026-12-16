package io;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Analyse les saisies pour en extraire la taille du groupe, les relations et les préférences.
 * Les saisies invalides sont indiquées par un résultat vide.
 */
public class ConfigurationParser {

	/**
	 * Convertit une ligne en nombre total d'étudiants.
	 *
	 * @param line la ligne saisie
	 * @return le nombre saisi, ou une valeur vide si la ligne est invalide
	 */
	public Optional<Integer> parseGroupSize(String line) {
		if (line == null || line.isBlank()) {
			return Optional.empty();
		}

		try {
			return Optional.of(Integer.parseInt(line.trim()));
		} catch (NumberFormatException exception) {
			return Optional.empty();
		}
	}

	/**
	 * Convertit une ligne en une relation entre deux étudiants.
	 *
	 * @param line les deux identifiants saisis
	 * @return les identifiants de la relation, ou une valeur vide si la ligne est invalide
	 */
	public Optional<StudentPair> parseStudentPair(String line) {
		if (line == null || line.isBlank()) {
			return Optional.empty();
		}

		// La relation doit contenir exactement deux caractères.
		String[] parts = line.trim().split("\\s+");
		if (parts.length != 2 || parts[0].length() != 1 || parts[1].length() != 1) {
			return Optional.empty();
		}

		return Optional.of(new StudentPair(
				Character.toUpperCase(parts[0].charAt(0)),
				Character.toUpperCase(parts[1].charAt(0))));
	}

	/**
	 * Convertit une ligne en préférences de chambres pour un étudiant.
	 *
	 * @param line l'identifiant de l'étudiant suivi des numéros de chambres
	 * @return les préférences analysées, ou une valeur vide si la ligne est invalide
	 */
	public Optional<PreferenceInput> parsePreferences(String line) {
		if (line == null || line.isBlank()) {
			return Optional.empty();
		}

		// L'identifiant est un seul caractère, suivi d'au moins une préférence.
		String[] parts = line.trim().split("\\s+");
		if (parts.length < 2 || parts[0].length() != 1) {
			return Optional.empty();
		}

		// Chaque préférence est représentée par un nombre.
		List<Integer> preferences = new ArrayList<>();
		try {
			for (int i = 1; i < parts.length; i++) {
				preferences.add(Integer.parseInt(parts[i]));
			}
		} catch (NumberFormatException exception) {
			return Optional.empty();
		}

		return Optional.of(new PreferenceInput(Character.toUpperCase(parts[0].charAt(0)), preferences));
	}

	/**
	 * Identifiants des deux étudiants d'une relation.
	 *
	 * @param firstStudentId identifiant du premier étudiant
	 * @param secondStudentId identifiant du second étudiant
	 */
	public record StudentPair(char firstStudentId, char secondStudentId) {
	}

	/**
	 * Identifiant d'un étudiant et préférences de chambres analysées.
	 *
	 * @param studentId identifiant de l'étudiant
	 * @param preferences préférences de chambres
	 */
	public record PreferenceInput(char studentId, List<Integer> preferences) {
		/**
		 * Crée une entrée avec une copie non modifiable des préférences.
		 *
		 * @param studentId identifiant de l'étudiant
		 * @param preferences préférences de chambres
		 */
		public PreferenceInput {
			preferences = List.copyOf(preferences);
		}
	}
}