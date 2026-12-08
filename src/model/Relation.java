package model;

import java.util.Objects;

public class Relation {

	private final char firstStudentId;
	private final char secondStudentId;

	public Relation(char firstStudentId, char secondStudentId) {
		if (firstStudentId == secondStudentId) {
			throw new IllegalArgumentException("A student cannot be related to themselves");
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

	public boolean contains(char id) {
		return firstStudentId == id || secondStudentId == id;
	}

	public char getOtherStudentId(char id) {
		if (firstStudentId == id) {
			return secondStudentId;
		}
		if (secondStudentId == id) {
			return firstStudentId;
		}
		throw new IllegalArgumentException("Student is not part of this relation");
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
		return Objects.hash(firstStudentId + secondStudentId, firstStudentId * secondStudentId);
	}

}
