package part_1;

import java.util.List;

public class Student {
	private final char id;
	private final List<Integer> preferences;
	
	public Student(char id, List<Integer> preferences) {
		this.id = id;
		this.preferences = preferences;
	}
	
	public char getId() {
		return id;
	}
	public List<Integer> getPreferences() {
		return List.copyOf(preferences);
	}
}
