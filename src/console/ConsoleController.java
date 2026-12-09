package console;

import java.util.Scanner;

import io.ConfigurationParser;
import io.ConfigurationReader;
import model.Configuration;
import model.RoomAssignment;
import model.Student;
import service.AssignmentService;
import service.ScoreCalculator;

public class ConsoleController {

	public void run(String[] args) {
		Scanner sc = new Scanner(System.in);
		Configuration configuration = new Configuration();
		ConfigurationParser parser = new ConfigurationParser();

		System.out.println("Bienvenue au système de repartition de vos debils dans les chambres séparés");
        
        if (args.length > 0) {
            String filePath = args[0];
            System.out.println("Lecture de la configuration depuis le fichier " + filePath);
            ConfigurationReader reader = new ConfigurationReader();
            reader.read(java.nio.file.Path.of(filePath));
        }

		while (true) {
			System.out.println("Veuillez saisir le nombre de cachalotes:");
			var groupSize = parser.parseGroupSize(sc.nextLine());
			if (groupSize.isPresent() && configuration.demarrer(groupSize.get())) {
				break;
			}
		}

		System.out.println("Voila les noms de vos etudiants:");
		System.out.println(configuration.getStudentIds());

		boolean configuring = true;
		while (configuring) {
			System.out.println("\nVeuillez choisir une action:");
			System.out.println("1 - Ajouter une relation entre deux personnes");
			System.out.println("2 - Ajouter les préférences d’une personne");
			System.out.println("3 - Fin de configuration de groupe\n");

			switch (sc.nextLine().trim()) {
				case "1" -> {
					while (true) {
						System.out.println("\nListe de relations : " + configuration.getRelations());
						System.out.println("Entrez une relation de deux personnes (ex: A B) ou 0 pour finir:");
						String line = sc.nextLine();
						if (line.trim().equals("0")) {
							break;
						}
						boolean added = parser.parseStudentPair(line)
								.map(pair -> configuration.newRelation(
										pair.firstStudentId(), pair.secondStudentId()))
								.orElse(false);
						System.out.println(added ? "Relation ajouté" : "Invalid answer");
					}
				}
				case "2" -> {
					while (true) {
						System.out.println("\nListe de préférences : " + configuration.getStudents().stream()
								.map(student -> student.getId() + " " + student.getPreferences()).toList());
						System.out.println("Entrez les preference d'une personne (ex: A 1 2 3) ou 0 pour finir:");
						String line = sc.nextLine();
						if (line.trim().equals("0")) {
							break;
						}
						boolean updated = parser.parsePreferences(line)
								.map(input -> configuration.setPreferences(input.studentId(), input.preferences()))
								.orElse(false);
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
				default -> System.out.println("Invalid answer");
			}
		}

		RoomAssignment assignment = new AssignmentService().solveNaive(configuration);
		ScoreCalculator scoreCalculator = new ScoreCalculator();
		printAssignments(configuration, assignment);
		printScore(scoreCalculator, configuration, assignment);

		while (true) {
			System.out.println("\nVeuillez choisir une action:");
			System.out.println("1 - Echanger les chambres de deux personnes");
			System.out.println("2 - Afficher le nombre de personnes jalouses");
			System.out.println("3 - Fin\n");
			switch (sc.nextLine().trim()) {
				case "1" -> {
					while (true) {
						printAssignments(configuration, assignment);
					printScore(scoreCalculator, configuration, assignment);
					System.out.println("Entrez deux personnes pour echanger les chambres (ex: A B) ou 0 pour finir:");
					String line = sc.nextLine();
					if (line.trim().equals("0")) {
						break;
					}
					boolean changed = parser.parseStudentPair(line)
							.map(pair -> swapIfValid(configuration, assignment,
									pair.firstStudentId(), pair.secondStudentId()))
							.orElse(false);
					System.out.println(changed ? "Echange effectué" : "Invalid answer");
				}
				}
				case "2" -> printScore(scoreCalculator, configuration, assignment);
				case "3" -> {
					System.out.println("Construction finished");
					sc.close();
					return;
				}
				default -> System.out.println("Invalid answer");
			}
		}
	}

	private boolean swapIfValid(Configuration configuration, RoomAssignment assignment,
			char firstId, char secondId) {
		if (firstId == secondId || !configuration.containsStudent(firstId)
				|| !configuration.containsStudent(secondId)) {
			return false;
		}

		assignment.swap(firstId, secondId);
		return true;
	}

	private void printAssignments(Configuration configuration, RoomAssignment assignment) {
		System.out.println("\nLes affectations courantes:");
		for (Student student : configuration.getStudents()) {
			System.out.println(student.getId() + " : " + assignment.roomOf(student.getId()));
		}
	}

	private void printScore(ScoreCalculator scoreCalculator, Configuration configuration,
			RoomAssignment assignment) {
		System.out.println("Le score de jalousité: " + scoreCalculator.calculateScore(configuration, assignment));
	}
}