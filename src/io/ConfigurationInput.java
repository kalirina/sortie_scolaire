package io;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import model.Configuration;

/**
 * Lit et vérifie une configuration de groupe définie dans un fichier texte.
 */
public class ConfigurationInput {

	// Les expressions regulieres pour garder le format de chaque instruction.
	private static final Pattern PERSON_PATTERN = Pattern.compile(
			"^\\s*personne\\s*\\(\\s*([A-Za-z0-9]+)\\s*\\)\\s*\\.\\s*$");
	private static final Pattern ROOM_PATTERN = Pattern.compile(
			"^\\s*chambre\\s*\\(\\s*([A-Za-z0-9]+)\\s*\\)\\s*\\.\\s*$");
	private static final Pattern RELATION_PATTERN = Pattern.compile(
			"^\\s*deteste\\s*\\(\\s*([A-Za-z0-9]+)\\s*,\\s*([A-Za-z0-9]+)\\s*\\)\\s*\\.\\s*$");
	private static final Pattern PREFERENCES_PATTERN = Pattern.compile(
			"^\\s*preferences\\s*\\((.*?)\\)\\s*\\.\\s*$");
	private static final Pattern ASSIGNMENT_PATTERN = Pattern.compile(
			"^\\s*affectation\\s*\\(\\s*([A-Za-z0-9]+)\\s*,\\s*([A-Za-z0-9]+)\\s*\\)\\s*\\.\\s*$");

	/**
	 * Lit le fichier et construit la configuration du groupe.
	 *
	 * @param filePath chemin du fichier de configuration
	 * @return configuration prête pour la construction d'une affectation
	 * @throws IOException si le fichier ne peut pas être lu
	 * @throws IllegalArgumentException si le fichier contient une erreur de format
	 */
	public Configuration read(Path filePath) throws IOException {
		List<PersonInput> people = new ArrayList<>();
		List<RoomInput> rooms = new ArrayList<>();
		List<RelationInput> relations = new ArrayList<>();
		List<PreferenceInput> preferences = new ArrayList<>();
		Map<String, Integer> personLines = new LinkedHashMap<>();
		Map<String, Integer> roomLines = new LinkedHashMap<>();

		// On lit le fichier ligne par ligne.
		// Les sections sont dans l'ordre : personnes (0), chambres (1), relations (2), préférences (3).
		int section = 0;
		List<String> lines = Files.readAllLines(filePath);
		for (int index = 0; index < lines.size(); index++) {
			String line = lines.get(index);
			int lineNumber = index + 1;
			if (line.isBlank()) {
				continue;
			}

			if (parsePersonLine(line, lineNumber, section, people, personLines)) {
				continue;
			}
			if (parseRoomLine(line, lineNumber, section, rooms, roomLines)) {
				section = 1;
				continue;
			}
			if (parseRelationLine(line, lineNumber, section, relations)) {
				section = 2;
				continue;
			}
			if (parsePreferenceLine(line, lineNumber, section, people, preferences)) {
				section = 3;
				continue;
			}

			if (parsePreferenceLine(line, lineNumber, section, people, preferences)) {
				section = 3;
				continue;
			}

			if (ASSIGNMENT_PATTERN.matcher(line).matches()) {
				throw error(lineNumber, "ce fichier contient une affectation enregistrée. Seuls les fichiers de configuration du groupe peuvent être importés", line);
			}

			throw error(lineNumber, "syntaxe invalide (mot-clé, parenthèses ou point final manquant)", line);
		}

		validateDefinitions(people, rooms, relations, preferences, personLines, roomLines);
		return buildConfiguration(people, rooms, relations, preferences);
	}

	/**
	 * Analyse et enregistre une ligne de définition de personne.
	 *
	 * @param line ligne à analyser
	 * @param lineNumber numéro de la ligne dans le fichier
	 * @param section section actuelle du fichier
	 * @param people personnes déjà lues
	 * @param personLines lignes où les personnes sont définies
	 * @return {@code true} si la ligne définit une personne
	 */
	private boolean parsePersonLine(String line, int lineNumber, int section,
			List<PersonInput> people, Map<String, Integer> personLines) {
		Matcher matcher = PERSON_PATTERN.matcher(line);
		if (!matcher.matches()) {
			return false;
		}
		if (section != 0) {
			throw error(lineNumber, "les personnes doivent être définies avant les chambres", line);
		}
		String name = matcher.group(1);
		if (personLines.putIfAbsent(name, lineNumber) != null) {
			throw error(lineNumber, "la personne « " + name + " » est définie plusieurs fois", line);
		}
		people.add(new PersonInput(name, lineNumber, line));
		return true;
	}

	/**
	 * Analyse et enregistre une ligne de définition de chambre.
	 *
	 * @param line ligne à analyser
	 * @param lineNumber numéro de la ligne dans le fichier
	 * @param section section actuelle du fichier
	 * @param rooms chambres déjà lues
	 * @param roomLines lignes où les chambres sont définies
	 * @return {@code true} si la ligne définit une chambre
	 */
	private boolean parseRoomLine(String line, int lineNumber, int section,
			List<RoomInput> rooms, Map<String, Integer> roomLines) {
		Matcher matcher = ROOM_PATTERN.matcher(line);
		if (!matcher.matches()) {
			return false;
		}
		if (section > 1) {
			throw error(lineNumber, "les chambres doivent être définies avant les relations", line);
		}
		String name = matcher.group(1);
		if (roomLines.putIfAbsent(name, lineNumber) != null) {
			throw error(lineNumber, "la chambre « " + name + " » est définie plusieurs fois", line);
		}
		rooms.add(new RoomInput(name, lineNumber, line));
		return true;
	}

	/**
	 * Analyse et enregistre une ligne de définition de relation.
	 *
	 * @param line ligne à analyser
	 * @param lineNumber numéro de la ligne dans le fichier
	 * @param section section actuelle du fichier
	 * @param relations relations déjà lues
	 * @return {@code true} si la ligne définit une relation
	 */
	private boolean parseRelationLine(String line, int lineNumber, int section, List<RelationInput> relations) {
		Matcher matcher = RELATION_PATTERN.matcher(line);
		if (!matcher.matches()) {
			return false;
		}
		if (section == 0) {
			throw error(lineNumber, "les chambres doivent être définies avant les relations", line);
		}
		if (section > 2) {
			throw error(lineNumber, "les relations doivent être définies avant les préférences", line);
		}
		relations.add(new RelationInput(matcher.group(1), matcher.group(2), lineNumber, line));
		return true;
	}

	/**
	 * Analyse et enregistre une ligne de définition de préférences.
	 *
	 * @param line ligne à analyser
	 * @param lineNumber numéro de la ligne dans le fichier
	 * @param section section actuelle du fichier
	 * @param people personnes déjà lues
	 * @param preferences préférences déjà lues
	 * @return {@code true} si la ligne définit des préférences
	 */
	private boolean parsePreferenceLine(String line, int lineNumber, int section, List<PersonInput> people,
			List<PreferenceInput> preferences) {
		Matcher matcher = PREFERENCES_PATTERN.matcher(line);
		if (!matcher.matches()) {
			return false;
		}
		if (section == 0) {
			throw error(lineNumber, "les chambres doivent être définies avant les préférences", line);
		}
		String[] arguments = matcher.group(1).split(",", -1);
		if (arguments.length == 0) {
			throw error(lineNumber, "la ligne de préférences doit contenir une personne", line);
		}
		List<String> preferenceArguments = new ArrayList<>();
		for (String argument : arguments) {
			String name = argument.trim();
			if (!name.matches("[A-Za-z0-9]+")) {
				throw error(lineNumber, "un nom dans les préférences est invalide", line);
			}
			preferenceArguments.add(name);
		}
		if (people.isEmpty() || preferenceArguments.size() != people.size() + 1) {
			throw error(lineNumber, "une ligne de préférences doit contenir une personne et "
					+ people.size() + " chambres", line);
		}
		preferences.add(new PreferenceInput(preferenceArguments, lineNumber, line));
		return true;
	}

	/**
	 * Vérifie que toutes les personnes, chambres, relations et préférences sont correctement définies.
	 *
	 * @param people la liste des personnes
	 * @param rooms la liste des chambres
	 * @param relations la liste des relations
	 * @param preferences la liste des préférences
	 * @param personLines la correspondance entre les noms de personnes et leurs numéros de ligne
	 * @param roomLines la correspondance entre les noms de chambres et leurs numéros de ligne
	 */
	private void validateDefinitions(List<PersonInput> people, List<RoomInput> rooms,
			List<RelationInput> relations, List<PreferenceInput> preferences,
			Map<String, Integer> personLines, Map<String, Integer> roomLines) {

		validatePeopleAndRooms(people, rooms);
		validateRelations(relations, personLines);
		validatePreferences(people, rooms, preferences, personLines, roomLines);
		validateUniqueRelations(relations);
	}

	/**
	 * Vérifie que le fichier contient autant de personnes que de chambres.
	 *
	 * @param people personnes définies dans le fichier
	 * @param rooms chambres définies dans le fichier
	 */
	private void validatePeopleAndRooms(List<PersonInput> people, List<RoomInput> rooms) {
		if (people.isEmpty()) {
			throw error(1, "aucune personne n'a été définie", "");
		}
		if (rooms.isEmpty()) {
			throw error(1, "aucune chambre n'a été définie", people.get(0).sourceLine());
		}
		if (people.size() != rooms.size()) {
			if (people.size() > rooms.size()) {
				throw error(people.get(rooms.size()).lineNumber(),
						"le nombre de chambres doit être égal au nombre de personnes",
						people.get(rooms.size()).sourceLine());
			}
			throw error(rooms.get(people.size()).lineNumber(),
					"le nombre de chambres doit être égal au nombre de personnes",
					rooms.get(people.size()).sourceLine());
		}
	}

	/**
	 * Vérifie que les relations font référence à des personnes définies et distinctes.
	 *
	 * @param relations relations à vérifier
	 * @param personLines lignes où les personnes sont définies
	 */
	private void validateRelations(List<RelationInput> relations, Map<String, Integer> personLines) {
		for (RelationInput relation : relations) {
			if (!personLines.containsKey(relation.firstPerson())) {
				throw error(relation.lineNumber(), "la personne « " + relation.firstPerson()
						+ " » de la relation n'a pas été définie", relation.sourceLine());
			}
			if (!personLines.containsKey(relation.secondPerson())) {
				throw error(relation.lineNumber(), "la personne « " + relation.secondPerson()
						+ " » de la relation n'a pas été définie", relation.sourceLine());
			}
			if (relation.firstPerson().equals(relation.secondPerson())) {
				throw error(relation.lineNumber(), "une personne ne peut pas se détester elle-même",
						relation.sourceLine());
			}
		}
	}

	/**
	 * Vérifie que les préférences sont valides et définies pour chaque personne.
	 *
	 * @param people personnes définies dans le fichier
	 * @param rooms chambres définies dans le fichier
	 * @param preferences préférences à vérifier
	 * @param personLines lignes où les personnes sont définies
	 * @param roomLines lignes où les chambres sont définies
	 */
	private void validatePreferences(List<PersonInput> people, List<RoomInput> rooms,
			List<PreferenceInput> preferences, Map<String, Integer> personLines, Map<String, Integer> roomLines) {
		Set<String> peopleWithPreferences = new HashSet<>();
		for (PreferenceInput preference : preferences) {
			String person = preference.arguments().get(0);
			if (!personLines.containsKey(person)) {
				throw error(preference.lineNumber(), "la personne « " + person
						+ " » des préférences n'a pas été définie", preference.sourceLine());
			}
			if (!peopleWithPreferences.add(person)) {
				throw error(preference.lineNumber(), "les préférences de « " + person
						+ " » sont définies plusieurs fois", preference.sourceLine());
			}

			List<String> preferredRooms = preference.arguments().subList(1, preference.arguments().size());
			if (preferredRooms.size() != rooms.size()) {
				throw error(preference.lineNumber(), "il faut indiquer exactement "
						+ rooms.size() + " chambres dans les préférences", preference.sourceLine());
			}
			Set<String> seenRooms = new HashSet<>();
			for (String room : preferredRooms) {
				if (!roomLines.containsKey(room)) {
					throw error(preference.lineNumber(), "la chambre « " + room
							+ " » des préférences n'a pas été définie", preference.sourceLine());
				}
				if (!seenRooms.add(room)) {
					throw error(preference.lineNumber(), "la chambre « " + room
							+ " » apparaît plusieurs fois dans les préférences", preference.sourceLine());
				}
			}
		}
		// Vérifie que toutes les personnes ont défini leurs préférences.
		for (PersonInput person : people) {
			if (!peopleWithPreferences.contains(person.name())) {
				throw error(person.lineNumber(), "les préférences de « " + person.name()
						+ " » ne sont pas définies", person.sourceLine());
			}
		}
	}

	/**
	 * Vérifie qu'une même relation n'est pas définie plusieurs fois.
	 *
	 * @param relations relations à vérifier
	 */
	private void validateUniqueRelations(List<RelationInput> relations) {
		Set<String> seenRelations = new HashSet<>();
		for (RelationInput relation : relations) {
			String first = relation.firstPerson();
			String second = relation.secondPerson();
			String key = first.compareTo(second) < 0 ? first + "\u0000" + second : second + "\u0000" + first;
			if (!seenRelations.add(key)) {
				throw error(relation.lineNumber(), "cette relation est déjà définie "
						+ "(les relations sont symétriques)", relation.sourceLine());
			}
		}
	}

	/**
	 * Construit la configuration du groupe à partir des données du fichier validées.
	 *
	 * @param people la liste des personnes
	 * @param rooms la liste des chambres
	 * @param relations la liste des relations
	 * @param preferences la liste des préférences
	 * @return configuration prête pour la construction d'une affectation
	 */
	private Configuration buildConfiguration(List<PersonInput> people, List<RoomInput> rooms,
			List<RelationInput> relations, List<PreferenceInput> preferences) {
		
		Configuration configuration = new Configuration();
		List<String> studentNames = people.stream().map(PersonInput::name).toList();
		List<String> roomNames = rooms.stream().map(RoomInput::name).toList();
		configuration.demarrer(studentNames, roomNames);

		Map<String, Integer> personIds = new LinkedHashMap<>();
		for (int index = 0; index < people.size(); index++) {
			personIds.put(people.get(index).name(), index);
		}
		Map<String, Integer> roomIds = new LinkedHashMap<>();
		for (int index = 0; index < rooms.size(); index++) {
			roomIds.put(rooms.get(index).name(), index + 1);
		}

		for (RelationInput relation : relations) {
			if (!configuration.newRelation(personIds.get(relation.firstPerson()),
					personIds.get(relation.secondPerson()))) {
				throw error(relation.lineNumber(), "impossible d'ajouter cette relation", relation.sourceLine());
			}
		}

		for (PreferenceInput preference : preferences) {
			List<Integer> roomPreferences = preference.arguments().subList(1, preference.arguments().size())
					.stream()
					.map(roomIds::get)
					.toList();
			int personId = personIds.get(preference.arguments().get(0));
			if (!configuration.setPreferences(personId, roomPreferences)) {
				throw error(preference.lineNumber(), "les préférences ne sont pas valides",
						preference.sourceLine());
			}
		}
		return configuration;
	}

	/**
	 * Crée une erreur de format avec le numéro et le contenu de la ligne concernée.
	 *
	 * @param lineNumber numéro de la ligne concernée
	 * @param message description de l'erreur
	 * @param sourceLine contenu de la ligne concernée
	 * @return l'exception décrivant l'erreur
	 */
	private IllegalArgumentException error(int lineNumber, String message, String sourceLine) {
		String lineContent = sourceLine.isEmpty() ? "(aucune ligne dans le fichier)" : "« " + sourceLine + " »";
		return new IllegalArgumentException("Erreur à la ligne " + lineNumber + " : " + message
				+ "\nContenu de la ligne : " + lineContent);
	}

	// Ces classes internes servent de petits conteneurs de donnees temporaires pour simplifier la gestion d'erreurs et la construction de la configuration.

	/**
	 * Représente une personne lue dans le fichier.
	 *
	 * @param name nom de la personne
	 * @param lineNumber numéro de la ligne source
	 * @param sourceLine contenu de la ligne source
	 */
	private record PersonInput(String name, int lineNumber, String sourceLine) {
	}

	/**
	 * Représente une chambre lue dans le fichier.
	 *
	 * @param name nom de la chambre
	 * @param lineNumber numéro de la ligne source
	 * @param sourceLine contenu de la ligne source
	 */
	private record RoomInput(String name, int lineNumber, String sourceLine) {
	}

	/**
	 * Représente une relation lue dans le fichier.
	 *
	 * @param firstPerson nom du premier étudiant
	 * @param secondPerson nom du second étudiant
	 * @param lineNumber numéro de la ligne source
	 * @param sourceLine contenu de la ligne source
	 */
	private record RelationInput(String firstPerson, String secondPerson, int lineNumber, String sourceLine) {
	}

	/**
	 * Représente une ligne de préférences lue dans le fichier.
	 *
	 * @param arguments noms de la personne et des chambres classés par préférence
	 * @param lineNumber numéro de la ligne source
	 * @param sourceLine contenu de la ligne source
	 */
	private record PreferenceInput(List<String> arguments, int lineNumber, String sourceLine) {
	}
}
