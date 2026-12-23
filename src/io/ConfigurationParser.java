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
	 * @param line les deux noms saisis
	 * @return les noms de la relation, ou une valeur vide si la ligne est invalide
	 */
	public Optional<StudentPair> parseStudentPair(String line) {
		if (line == null || line.isBlank()) {
			return Optional.empty();
		}

		// La relation doit contenir exactement deux noms.
		String[] parts = line.trim().split("\\s+");
		if (parts.length != 2 || !parts[0].matches("[a-zA-Z0-9]+") || !parts[1].matches("[a-zA-Z0-9]+")) {
			return Optional.empty();
		}

		return Optional.of(new StudentPair(parts[0], parts[1]));
	}

	/**
	 * Convertit une ligne en préférences de chambres pour un étudiant.
	 *
	 * @param line le nom de l'étudiant suivi des noms des chambres
	 * @return les préférences analysées, ou une valeur vide si la ligne est invalide
	 */
	public Optional<PreferenceInput> parsePreferences(String line) {
		if (line == null || line.isBlank()) {
			return Optional.empty();
		}

		// Le nom de l'étudiant est suivi d'au moins une préférence.
		String[] parts = line.trim().split("\\s+");
		if (parts.length < 2 || !parts[0].matches("[a-zA-Z0-9]+")) {
			return Optional.empty();
		}

		// Chaque préférence est représentée par un nom de chambre.
		List<String> preferences = new ArrayList<>();
		for (int i = 1; i < parts.length; i++) {
			if (!parts[i].matches("[a-zA-Z0-9]+")) {
				return Optional.empty();
			}
			preferences.add(parts[i]);
		}

		return Optional.of(new PreferenceInput(parts[0], preferences));
	}

	/**
	 * Noms des deux étudiants d'une relation.
	 *
	 * @param firstStudentName nom du premier étudiant
	 * @param secondStudentName nom du second étudiant
	 */
	public record StudentPair(String firstStudentName, String secondStudentName) {
	}

	/**
	 * Nom d'un étudiant et préférences de chambres analysées.
	 *
	 * @param studentName nom de l'étudiant
	 * @param preferences noms des chambres classés par préférence
	 */
	public record PreferenceInput(String studentName, List<String> preferences) {
		/**
		 * Crée une entrée avec une copie non modifiable des préférences.
		 *
		 * @param studentName identifiant de l'étudiant
		 * @param preferences préférences de chambres
		 */
		public PreferenceInput {
			preferences = List.copyOf(preferences);
		}
	}
}