package console;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Scanner;
import java.util.List;

import io.AssignmentOutput;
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

		Path configurationPath = null;
		// Si un fichier est fourni, on lit la configuration depuis ce fichier. Sinon, on la construit manuellement à l'aide du menu.
		if (args.length == 1) {
			try {
				configurationPath = Path.of(args[0]);
				configuration = new ConfigurationInput().read(configurationPath);
			} catch (NoSuchFileException exception) {
				System.err.println("Erreur : le fichier \"" + args[0] + "\" est introuvable.");
				scanner.close();
				return;
			} catch (IOException | IllegalArgumentException exception) {
				System.err.println("Erreur lors du chargement du fichier \"" + args[0] + "\" : "
						+ exception.getMessage());
				scanner.close();
				return;
			}
			System.out.println("La configuration a été chargée depuis le fichier " + args[0] + ".");
		} else if (!configurationMenu(scanner, configuration, parser)) {
			scanner.close();
			return;
		}

		RoomAssignment assignment = new AssignmentService().solveNaive(configuration);
		ScoreCalculator scoreCalculator = new ScoreCalculator();
		if (configurationPath == null) {
			manualAssignmentMenu(scanner, configuration, assignment, scoreCalculator, parser);
		} else {
			assignmentMenu(scanner, configuration, assignment, scoreCalculator, parser, configurationPath);
		}
		scanner.close();
	}

	/**
	 * Configure le groupe en recueillant sa taille, ses relations et les préférences des étudiants.
	 *
	 * @param scanner lecteur des saisies de l'utilisateur
	 * @param configuration configuration du groupe à renseigner
	 * @param parser analyseur des saisies de l'utilisateur
	 * @return true si la configuration a été terminée
	 */
	private boolean configurationMenu(Scanner scanner, Configuration configuration, ConfigurationParser parser) {
		// Initialise le programme avec le nombre total d'étudiants.
		while (true) {
			System.out.println("Veuillez saisir le nombre total d’étudiants :");
			if (!scanner.hasNextLine()) {
				return false;
			}
			var groupSize = parser.parseGroupSize(scanner.nextLine());
			if (groupSize.isPresent() && configuration.demarrer(groupSize.get())) {
				break;
			}
			System.out.println("Veuillez entrer un entier strictement positif.");
		}

		System.out.println("Voici les noms de vos étudiants :");
		System.out.println(configuration.getStudents().stream().map(Student::getName).toList());

		// Configure le groupe à l'aide du menu.
		while (true) {
			System.out.println("\nVeuillez choisir une action :");
			System.out.println("1 - Ajouter une relation entre deux étudiants");
			System.out.println("2 - Saisir les préférences d’un étudiant");
			System.out.println("3 - Terminer la configuration du groupe\n");

			if (!scanner.hasNextLine()) {
				return false;
			}
			switch (scanner.nextLine().trim()) {
				case "1" -> {
					System.out.println("\nRelations actuelles : " + configuration.getRelations().stream().map(relation -> "(" + configuration.getStudent(relation.getFirstStudentId()).getName() + ", " + configuration.getStudent(relation.getSecondStudentId()).getName() + ")").toList());
					System.out.println("Veuillez saisir les noms de deux étudiants (ex. : Alice Bob) :");
					if (!scanner.hasNextLine()) {
						return false;
					}
					String line = scanner.nextLine();
					boolean added = false;
					var pair = parser.parseStudentPair(line);
					if (pair.isPresent()) {
						var studentPair = pair.get();
						Student firstStudent = configuration.getStudentByName(studentPair.firstStudentName());
						Student secondStudent = configuration.getStudentByName(studentPair.secondStudentName());

						if (firstStudent != null && secondStudent != null) {
							added = configuration.newRelation(firstStudent.getId(), secondStudent.getId());
						}
					}
					System.out.println(added ? "Relation ajoutée." : "Impossible d’ajouter cette relation. Veuillez vérifier votre saisie.");
				}
				case "2" -> {
					System.out.println("\nPréférences actuelles : " + configuration.getStudents().stream().map(student -> student.getName() + " " + student.getPreferences().stream().map(configuration::getRoomName).toList()).toList());
					System.out.println("Veuillez saisir le nom d’un étudiant, suivi de ses préférences (ex. : A 1 2 3) :");
					if (!scanner.hasNextLine()) {
						return false;
					}
					String line = scanner.nextLine();
					boolean updated = false;
					var input = parser.parsePreferences(line);
					if (input.isPresent()) {
						var preferenceInput = input.get();
						Student student = configuration.getStudentByName(preferenceInput.studentName());

						if (student != null) {
							List<Integer> roomIds = preferenceInput.preferences().stream().map(configuration::getRoomId).toList();
							updated = configuration.setPreferences(student.getId(), roomIds);
						}
					}
					System.out.println(updated ? "Préférences enregistrées." : "Préférences invalides. Veuillez vérifier votre saisie.");
				}
				case "3" -> {
					if (configuration.readyToConstruction()) {
						return true;
					}
					List<String> missingNames = configuration.getStudents().stream()
							.filter(student -> student.getPreferences().size() != configuration.getNumberStudents())
							.map(Student::getName).toList();
					System.out.println("Préférences manquantes : " + String.join(", ", missingNames) + ".");
				}
				default -> System.out.println("Votre choix n’est pas valide. Veuillez réessayer.");
			}
		}
	}

	/**
	 * Permet de modifier manuellement l'affectation en mode sans fichier.
	 *
	 * @param scanner lecteur des saisies de l'utilisateur
	 * @param configuration configuration du groupe
	 * @param assignment affectation courante
	 * @param scoreCalculator calculateur du coût
	 * @param parser analyseur des noms saisis
	 */
	private void manualAssignmentMenu(Scanner scanner, Configuration configuration, RoomAssignment assignment,
			ScoreCalculator scoreCalculator, ConfigurationParser parser) {
		printAssignments(configuration, assignment);
		while (true) {
			System.out.println("\nVeuillez choisir une action :");
			System.out.println("1 - Échanger les chambres de deux étudiants");
			System.out.println("2 - Afficher le nombre d'étudiants jaloux");
			System.out.println("3 - Fin\n");

			if (!scanner.hasNextLine()) {
				return;
			}
			switch (scanner.nextLine().trim()) {
				case "1" -> {
					System.out.println("Veuillez saisir les noms de deux étudiants (ex. : A B) :");
					if (!scanner.hasNextLine()) {
						return;
					}
					var pair = parser.parseStudentPair(scanner.nextLine());
					if (pair.isPresent()) {
						Student first = configuration.getStudentByName(pair.get().firstStudentName());
						Student second = configuration.getStudentByName(pair.get().secondStudentName());
						if (first != null && second != null && first.getId() != second.getId()) {
							assignment.swap(first.getId(), second.getId());
							System.out.println("Chambres échangées.");
						} else {
							System.out.println("Échange impossible : choisissez deux étudiants distincts et existants.");
						}
					} else {
						System.out.println("Échange impossible : saisie invalide.");
					}
				}
				case "2" -> printScore(scoreCalculator, configuration, assignment);
				case "3" -> {
					System.out.println("Fin du programme.");
					return;
				}
				default -> System.out.println("Votre réponse est incorrecte. Veuillez choisir une option de 1 à 3.");
			}
			printAssignments(configuration, assignment);
		}
	}

	/**
	 * Propose les actions disponibles sur la solution courante.
	 *
	 * @param scanner lecteur des saisies de l'utilisateur
	 * @param configuration configuration du groupe
	 * @param assignment affectation courante
	 * @param scoreCalculator calculateur du coût
	 * @param parser analyseur des nombres saisis
	 * @param configurationPath chemin du fichier de configuration, s'il a été fourni
	 */
	private void assignmentMenu(Scanner scanner, Configuration configuration, RoomAssignment assignment,
			ScoreCalculator scoreCalculator, ConfigurationParser parser, Path configurationPath) {
		while (true) {
			System.out.println("\nVeuillez choisir une action :");
			System.out.println("1 - Afficher l’affectation actuelle");
			System.out.println("2 - Résolution automatique");
			System.out.println("3 - Sauvegarder la solution actuelle");
			System.out.println("4 - Fin\n");

			if (!scanner.hasNextLine()) {
				return;
			}
			switch (scanner.nextLine().trim()) {
				case "1" -> {
					printAssignments(configuration, assignment);
					printScore(scoreCalculator, configuration, assignment);
				}
				case "2" -> {
					Optional<RoomAssignment> result = resolveAutomatically(
							scanner, configuration, parser);
					if (result.isPresent()) {
						assignment = result.get();
						printScore(scoreCalculator, configuration, assignment);
					}
				}
				case "3" -> saveAssignment(scanner, configuration, assignment,
						scoreCalculator, configurationPath);
				case "4" -> {
					System.out.println("Fin du programme.");
					return;
				}
				default -> System.out.println("Votre réponse est incorrecte. Veuillez choisir une option de 1 à 4.");
			}
		}
	}

	/**
	 * Demande quel algorithme utiliser pour calculer une nouvelle affectation.
	 *
	 * @param scanner lecteur des saisies de l'utilisateur
	 * @param configuration configuration du groupe
	 * @param parser analyseur des nombres saisis
	 * @return la nouvelle affectation, ou une valeur vide si la saisie est interrompue
	 */
	private Optional<RoomAssignment> resolveAutomatically(
			Scanner scanner, Configuration configuration, ConfigurationParser parser) {
		AssignmentService assignmentService = new AssignmentService();
		while (true) {
			System.out.println("Choisissez l’algorithme : 1 - approximatif, 2 - optimisé");
			if (!scanner.hasNextLine()) {
				return Optional.empty();
			}
			switch (scanner.nextLine().trim()) {
				case "1" -> {
					Optional<Integer> k = readPositiveInteger(
							scanner, parser, "Nombre d’essais (k) :");
					return k.map(value -> assignmentService.solveApproximated(configuration, value));
				}
				case "2" -> {
					return Optional.of(assignmentService.solveOptimized(configuration));
				}
				default -> System.out.println("Choix invalide. Saisissez 1 ou 2.");
			}
		}
	}

	/**
	 * Lit un entier strictement positif, en redemandant la saisie si nécessaire.
	 *
	 * @param scanner lecteur des saisies de l'utilisateur
	 * @param parser analyseur des nombres saisis
	 * @param prompt texte affiché avant la saisie
	 * @return l'entier saisi, ou une valeur vide si la saisie est interrompue
	 */
	private Optional<Integer> readPositiveInteger(
			Scanner scanner, ConfigurationParser parser, String prompt) {
		while (true) {
			System.out.println(prompt);
			if (!scanner.hasNextLine()) {
				return Optional.empty();
			}
			Optional<Integer> value = parser.parseGroupSize(scanner.nextLine());
			if (value.isPresent() && value.get() > 0) {
				return value;
			}
			System.out.println("Saisie invalide. Veuillez entrer un entier strictement positif.");
		}
	}

	/**
	 * Enregistre l'affectation courante dans le fichier choisi par l'utilisateur.
	 *
	 * @param scanner lecteur des saisies de l'utilisateur
	 * @param configuration configuration du groupe
	 * @param assignment affectation à enregistrer
	 * @param scoreCalculator calculateur du coût
	 * @param configurationPath chemin du fichier de configuration, s'il a été fourni
	 */
	private void saveAssignment(Scanner scanner, Configuration configuration, RoomAssignment assignment,
			ScoreCalculator scoreCalculator, Path configurationPath) {
		System.out.println("Nom du fichier de sortie :");
		if (!scanner.hasNextLine()) {
			return;
		}

		Path outputPath;
		try {
			String fileName = scanner.nextLine().trim();
			if (fileName.isEmpty()) {
				System.out.println("Le nom du fichier ne peut pas être vide.");
				return;
			}
			outputPath = Path.of(fileName);
		} catch (InvalidPathException exception) {
			System.out.println("Chemin de fichier invalide : " + exception.getMessage());
			return;
		}

		try {
			if (isConfigurationFile(outputPath, configurationPath)) {
				System.out.println("Le fichier de sortie doit être différent du fichier de configuration.");
				return;
			}

			new AssignmentOutput().write(outputPath, configuration, assignment);
			System.out.println("Solution enregistrée dans " + outputPath + ".");
		} catch (IOException exception) {
			System.out.println("Impossible d’enregistrer la solution : " + exception.getMessage());
		}
	}

	/**
	 * Vérifie que le fichier de sortie n'est pas le fichier de configuration.
	 *
	 * @param outputPath chemin du fichier de sortie
	 * @param configurationPath chemin du fichier de configuration
	 * @return {@code true} si les deux chemins désignent le même fichier
	 * @throws IOException si les chemins ne peuvent pas être comparés
	 */
	private boolean isConfigurationFile(Path outputPath, Path configurationPath) throws IOException {
		if (configurationPath == null) {
			return false;
		}

		Path absoluteOutput = outputPath.toAbsolutePath().normalize();
		Path absoluteConfiguration = configurationPath.toAbsolutePath().normalize();
		return absoluteOutput.equals(absoluteConfiguration)
				|| (Files.exists(absoluteOutput) && Files.isSameFile(absoluteOutput, absoluteConfiguration));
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
			System.out.println(student.getName() + ":" + configuration.getRoomName(assignment.roomOf(student.getId())));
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