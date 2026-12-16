package model;

import java.util.Objects;

/**
 * Représente une relation non orientée entre deux étudiants.
 */
public class Relation {

	private final char firstStudentId;
	private final char secondStudentId;

	/**
	 * Crée une relation entre deux étudiants différents.
	 *
	 * @param firstStudentId identifiant du premier étudiant
	 * @param secondStudentId identifiant du second étudiant
	 * @throws IllegalArgumentException si les deux identifiants sont identiques
	 */
	public Relation(char firstStudentId, char secondStudentId) {
		if (firstStudentId == secondStudentId) {
			throw new IllegalArgumentException("Un étudiant ne peut pas être lié à lui-même");
		}
		this.firstStudentId = firstStudentId;
		this.secondStudentId = secondStudentId;
	}

	/**
	 * Retourne l'identifiant du premier étudiant.
	 *
	 * @return l'identifiant du premier étudiant
	 */
	public char getFirstStudentId() {
		return firstStudentId;
	}

	/**
	 * Retourne l'identifiant du second étudiant.
	 *
	 * @return l'identifiant du second étudiant
	 */
	public char getSecondStudentId() {
		return secondStudentId;
	}

	/**
	 * Retourne une représentation textuelle de la relation.
	 *
	 * @return les identifiants des étudiants entre parenthèses
	 */
	@Override
	public String toString() {
		char first = (char) Math.min(firstStudentId, secondStudentId);
		char second = (char) Math.max(firstStudentId, secondStudentId);
		return "(" + first + ", " + second + ")";
	}

	/**
	 * Vérifie si l'identifiant fait partie de la relation.
	 *
	 * @param id l'identifiant recherché
	 * @return {@code true} si l'étudiant fait partie de la relation
	 */
	public boolean contains(char id) {
		return firstStudentId == id || secondStudentId == id;
	}

	/**
	 * Renvoie l'identifiant de l'autre étudiant de la relation.
	 *
	 * @param id l'identifiant d'un étudiant de la relation
	 * @return l'identifiant de l'autre étudiant
	 * @throws IllegalArgumentException si l'étudiant ne fait pas partie de la relation
	 */
	public char getOtherStudentId(char id) {
		if (firstStudentId == id) {
			return secondStudentId;
		}
		if (secondStudentId == id) {
			return firstStudentId;
		}
		throw new IllegalArgumentException("L'étudiant ne fait pas partie de cette relation");
	}

	/**
	 * Compare cette relation à un autre objet, sans tenir compte de l'ordre des étudiants.
	 *
	 * @param object objet à comparer
	 * @return {@code true} si l'objet représente la même relation
	 */
	@Override
	public boolean equals(Object object) {
		if (this == object) {
			return true;
		}
		if (!(object instanceof Relation relation)) {
			return false;
		}
		return (firstStudentId == relation.firstStudentId && secondStudentId == relation.secondStudentId)
				|| (firstStudentId == relation.secondStudentId && secondStudentId == relation.firstStudentId);
	}

	/**
	 * Calcule le code de hachage de cette relation.
	 *
	 * @return le code de hachage
	 */
	@Override
	public int hashCode() {
		// Pour éviter que l'ordre des étudiants dans la relation n'affecte le code de hachage
		char first = (char) Math.min(firstStudentId, secondStudentId);
		char second = (char) Math.max(firstStudentId, secondStudentId);
		return Objects.hash(first, second);	
	}

}
