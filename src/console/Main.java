package console;

/**
 * Point d'entrée de l'application en ligne de commande.
 */
public class Main {

	/**
	 * Lance le contrôleur de la console.
	 *
	 * @param args arguments fournis au lancement
	 */
	public static void main(String[] args) {
		new ConsoleController().run(args);
	}
}