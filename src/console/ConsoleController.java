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

		System.out.println("Bienvenue dans l’application de répartition des étudiants dans les chambres d’hôtel.");

		if (args.length > 1) {
			System.err.println("Veuillez indiquer au plus un chemin de fichier.");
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
			System.out.println("La configuration a été chargée depuis le fichier " + args[0] + ".");
		} else {
			configurationMenu(scanner, configuration, parser);
		}

		RoomAssignment assignment = new AssignmentService().solveNaive(configuration);
		ScoreCalculator scoreCalculator = new ScoreCalculator();
		assignmentMenu(scanner, configuration, assignment, scoreCalculator, parser);
	}

	/**
	 * Configure le groupe en recueillant sa taille, ses relations et les préférences des étudiants.
	 *
	 * @param scanner lecteur des saisies de l'utilisateur
	 * @param configuration configuration du groupe à renseigner
	 * @param parser analyseur des saisies de l'utilisateur
	 */
	private void configurationMenu(Scanner scanner, Configuration configuration, ConfigurationParser parser) {
		// Initialise le programme avec le nombre total d'étudiants.
		while (true) {
			System.out.println("Veuillez saisir le nombre total d’étudiants :");
			var groupSize = parser.parseGroupSize(scanner.nextLine());
			if (groupSize.isPresent() && configuration.demarrer(groupSize.get())) {
				break;
			}
		}

		System.out.println("Voici les identifiants de vos étudiants :");
		System.out.println(configuration.getStudentIds());

		// Configure le groupe à l'aide du menu.
		boolean configuring = true;
		while (configuring) {
			System.out.println("\nVeuillez choisir une action :");
			System.out.println("1 - Ajouter une relation entre deux étudiants");
			System.out.println("2 - Saisir les préférences d’un étudiant");
			System.out.println("3 - Terminer la configuration du groupe\n");

			switch (scanner.nextLine().trim()) {
				case "1" -> {
					System.out.println("\nRelations actuelles : " + configuration.getRelations());
					System.out.println("Veuillez saisir les identifiants de deux étudiants (ex. : A B) :");
					String line = scanner.nextLine();
					boolean added = false;
					var pair = parser.parseStudentPair(line);
					if (pair.isPresent()) {
						var studentPair = pair.get();
						added = configuration.newRelation(
								studentPair.firstStudentId(), studentPair.secondStudentId());
					}
					System.out.println(added ? "Relation ajoutée." : "Impossible d’ajouter cette relation. Veuillez vérifier votre saisie.");
				}
				case "2" -> {
					System.out.println("\nPréférences actuelles : " + configuration.getStudents().stream()
							.map(student -> student.getId() + " " + student.getPreferences()).toList());
					System.out.println("Veuillez saisir l’identifiant d’un étudiant, suivi de ses préférences (ex. : A 1 2 3) :");
					String line = scanner.nextLine();
					boolean updated = false;
					var input = parser.parsePreferences(line);
					if (input.isPresent()) {
						var preferenceInput = input.get();
						updated = configuration.setPreferences(
								preferenceInput.studentId(), preferenceInput.preferences());
					}
					System.out.println(updated ? "Préférences enregistrées." : "Préférences invalides. Veuillez vérifier votre saisie.");
				}
				case "3" -> {
					if (configuration.readyToConstruction()) {
						configuring = false;
					} else {
						System.out.println("Veuillez définir les préférences de chaque étudiant avant de terminer la configuration.");
					}
				}
				default -> System.out.println("Votre choix n’est pas valide. Veuillez réessayer.");
			}
		}
	}

	/**
	 * Affiche et permet de modifier l'affectation des chambres.
	 *
	 * @param scanner lecteur des saisies de l'utilisateur
	 * @param configuration configuration du groupe
	 * @param assignment affectation à afficher et à modifier
	 * @param scoreCalculator calculateur du nombre d'étudiants jaloux
	 * @param parser analyseur des identifiants saisis pour les échanges
	 */
	private void assignmentMenu(Scanner scanner, Configuration configuration, RoomAssignment assignment,
			ScoreCalculator scoreCalculator, ConfigurationParser parser) {
		printAssignments(configuration, assignment);
		printScore(scoreCalculator, configuration, assignment);

		// Permet de modifier l'affectation initiale.
		while (true) {
			System.out.println("\nVeuillez choisir une action :");
			System.out.println("1 - Échanger les chambres de deux étudiants");
			System.out.println("2 - Afficher le nombre d’étudiants jaloux");
			System.out.println("3 - Terminer\n");
			switch (scanner.nextLine().trim()) {
				case "1" -> {
					while (true) {
						printAssignments(configuration, assignment);
						printScore(scoreCalculator, configuration, assignment);
						System.out.println("Veuillez saisir les identifiants de deux étudiants pour échanger leurs chambres "
								+ "(ex. : A B), ou 0 pour revenir au menu :");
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
						System.out.println(changed ? "Échange effectué." : "Échange impossible. Veuillez vérifier les identifiants saisis.");
					}
				}
				case "2" -> printScore(scoreCalculator, configuration, assignment);
				case "3" -> {
					System.out.println("Fin de la configuration.");
					scanner.close();
					return;
				}
				default -> System.out.println("Votre choix n’est pas valide. Veuillez réessayer.");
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
		System.out.println("\nAffectations actuelles :");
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
		System.out.println("Nombre d’étudiants jaloux : "
				+ scoreCalculator.calculateScore(configuration, assignment));
	}
}