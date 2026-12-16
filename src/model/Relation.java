package model;

import java.util.Objects;

/**
 * Représente une relation non orientée entre deux étudiants.
 */
public class Relation {

	private final char firstStudentId;
	private final char secondStudentId;

	public Relation(char firstStudentId, char secondStudentId) {
		if (firstStudentId == secondStudentId) {
			throw new IllegalArgumentException("Un étudiant ne peut pas être lié à lui-même");
		}
		this.firstStudentId = firstStudentId;
		this.secondStudentId = secondStudentId;
	}

	public char getFirstStudentId() {
		return firstStudentId;
	}

	public char getSecondStudentId() {
		return secondStudentId;
	}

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

	@Override
	public int hashCode() {
		// Pour éviter que l'ordre des étudiants dans la relation n'affecte le code de hachage
		char first = (char) Math.min(firstStudentId, secondStudentId);
		char second = (char) Math.max(firstStudentId, secondStudentId);
		return Objects.hash(first, second);	
	}

}
