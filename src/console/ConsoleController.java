package console;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;

import io.ConfigurationInput;
import io.ConfigurationParser;
import model.Configuration;
import model.RoomAssignment;
import model.Student;
import service.AssignmentService;
import service.ScoreCalculator;

/**
 * Gère le déroulement du programme et les interactions avec l'utilisateur en ligne de commande.
 */
public class ConsoleController {

	/**
	 * Gère la configuration et les affectations depuis la ligne de commande.
	 *
	 * @param args les arguments de lancement du programme
	 */
	public void run(String[] args) {
		Scanner scanner = new Scanner(System.in);
		Configuration configuration = new Configuration();
		ConfigurationParser parser = new ConfigurationParser();

		System.out.println("Bienvenue au système de repartition de vos étudiants dans les chambres d'hotel séparés");

		if (args.length > 1) {
			System.err.println("Veuillez indiquer au maximum un chemin de fichier.");
			scanner.close();
			return;
		}

		// Si un fichier est fourni, on lit la configuration depuis ce fichier. Sinon, on la construit manuellement à l'aide du menu.
		if (args.length == 1) {
			try {
				configuration = new ConfigurationInput().read(Path.of(args[0]));
			} catch (IOException | IllegalArgumentException exception) {
				System.err.println(exception.getMessage());
				scanner.close();
				return;
			}
			System.out.println("Configuration chargée depuis le fichier " + args[0]);
		} else {

			// Initialise le programme avec le nombre total d'étudiants.
			while (true) {
				System.out.println("Veuillez saisir le nombre total d'étudiants:");
				var groupSize = parser.parseGroupSize(scanner.nextLine());
				if (groupSize.isPresent() && configuration.demarrer(groupSize.get())) {
					break;
				}
			}

			System.out.println("Voila les noms de vos etudiants:");
			System.out.println(configuration.getStudentIds());

			// Configure le groupe à l'aide du menu.
			boolean configuring = true;
			while (configuring) {
				System.out.println("\nVeuillez choisir une action:");
				System.out.println("1 - Ajouter une relation entre deux personnes");
				System.out.println("2 - Ajouter les préférences d’une personne");
				System.out.println("3 - Fin de configuration de groupe\n");

				switch (scanner.nextLine().trim()) {
					case "1" -> {
						while (true) {
							System.out.println("\nListe de relations : " + configuration.getRelations());
							System.out.println("Entrez une relation de deux personnes (ex: A B) ou 0 pour finir:");
							String line = scanner.nextLine();
							if (line.trim().equals("0")) {
								break;
							}
							boolean added = false;
							var pair = parser.parseStudentPair(line);
							if (pair.isPresent()) {
								var studentPair = pair.get();
								added = configuration.newRelation(
										studentPair.firstStudentId(), studentPair.secondStudentId());
							}
							System.out.println(added ? "Relation ajouté" : "Réponse invalide");
						}
					}
					case "2" -> {
						while (true) {
							System.out.println("\nListe de préférences : " + configuration.getStudents().stream()
									.map(student -> student.getId() + " " + student.getPreferences()).toList());
							System.out.println("Entrez les preference d'une personne (ex: A 1 2 3) ou 0 pour finir:");
							String line = scanner.nextLine();
							if (line.trim().equals("0")) {
								break;
							}
							boolean updated = false;
							var input = parser.parsePreferences(line);
							if (input.isPresent()) {
								var preferenceInput = input.get();
								updated = configuration.setPreferences(
										preferenceInput.studentId(), preferenceInput.preferences());
							}
							System.out.println(updated ? "Préférence ajouté" : "La reponse n'est pas valide");
						}
					}
					case "3" -> {
						if (configuration.readyToConstruction()) {
							configuring = false;
						} else {
							System.out.println("Les préférnces ne sont pas définies pour toutes les personnes");
						}
					}
					default -> System.out.println("Réponse invalide");
				}
			}
		}

		// Effectue l'affectation initiale.
		RoomAssignment assignment = new AssignmentService().solveNaive(configuration);
		ScoreCalculator scoreCalculator = new ScoreCalculator();
		printAssignments(configuration, assignment);
		printScore(scoreCalculator, configuration, assignment);

		// Permet de modifier l'affectation initiale.
		while (true) {
			System.out.println("\nVeuillez choisir une action:");
			System.out.println("1 - Echanger les chambres de deux personnes");
			System.out.println("2 - Afficher le nombre de personnes jalouses");
			System.out.println("3 - Fin\n");
			switch (scanner.nextLine().trim()) {
				case "1" -> {
					while (true) {
						printAssignments(configuration, assignment);
					printScore(scoreCalculator, configuration, assignment);
					System.out.println("Entrez deux personnes pour echanger les chambres (ex: A B) ou 0 pour finir:");
					String line = scanner.nextLine();
					if (line.trim().equals("0")) {
						break;
					}
					boolean changed = false;
					var pair = parser.parseStudentPair(line);
					if (pair.isPresent()) {
						var studentPair = pair.get();
						changed = swapIfValid(configuration, assignment,
								studentPair.firstStudentId(), studentPair.secondStudentId());
					}
					System.out.println(changed ? "Echange effectué" : "Réponse invalide");
				}
				}
				case "2" -> printScore(scoreCalculator, configuration, assignment);
				case "3" -> {
					System.out.println("Configuration terminée");
					scanner.close();
					return;
				}
				default -> System.out.println("Réponse invalide");
			}
		}
	}

	/**
	 * Vérifie les deux étudiants, puis échange leurs chambres.
	 *
	 * @param configuration la configuration du groupe
	 * @param assignment l'affectation courante
	 * @param firstId l'identifiant du premier étudiant
	 * @param secondId l'identifiant du deuxième étudiant
	 * @return {@code true} si l'échange est effectué
	 */
	private boolean swapIfValid(Configuration configuration, RoomAssignment assignment,
			char firstId, char secondId) {
		if (firstId == secondId || !configuration.containsStudent(firstId)
				|| !configuration.containsStudent(secondId)) {
			return false;
		}

		assignment.swap(firstId, secondId);
		return true;
	}

	/**
	 * Affiche les affectations courantes.
	 *
	 * @param configuration la configuration du groupe
	 * @param assignment l'affectation courante
	 */
	private void printAssignments(Configuration configuration, RoomAssignment assignment) {
		System.out.println("\nLes affectations courantes:");
		for (Student student : configuration.getStudents()) {
			System.out.println(student.getId() + " : " + assignment.roomOf(student.getId()));
		}
	}

	/**
	 * Affiche le score de jalousie de l'affectation courante.
	 *
	 * @param scoreCalculator le calculateur de score
	 * @param configuration la configuration du groupe
	 * @param assignment l'affectation courante
	 */
	private void printScore(ScoreCalculator scoreCalculator, Configuration configuration,
			RoomAssignment assignment) {
		System.out.println("Le score de jalousité: " + scoreCalculator.calculateScore(configuration, assignment));
	}
}