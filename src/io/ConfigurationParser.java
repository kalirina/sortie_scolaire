package io;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ConfigurationParser {

	public Optional<Integer> parseGroupSize(String line) {
		if (line == null || line.isBlank()) {
			return Optional.empty();
		}

		try {
			return Optional.of(Integer.parseInt(line.trim()));
		} catch (NumberFormatException exception) {
			return Optional.empty();
		}
	}

	public Optional<StudentPair> parseStudentPair(String line) {
		if (line == null || line.isBlank()) {
			return Optional.empty();
		}

		String[] parts = line.trim().split("\\s+");
		if (parts.length != 2 || parts[0].length() != 1 || parts[1].length() != 1) {
			return Optional.empty();
		}

		return Optional.of(new StudentPair(
				Character.toUpperCase(parts[0].charAt(0)),
				Character.toUpperCase(parts[1].charAt(0))));
	}

	public Optional<PreferenceInput> parsePreferences(String line) {
		if (line == null || line.isBlank()) {
			return Optional.empty();
		}

		String[] parts = line.trim().split("\\s+");
		if (parts.length < 2 || parts[0].length() != 1) {
			return Optional.empty();
		}

		List<Integer> preferences = new ArrayList<>();
		try {
			for (int i = 1; i < parts.length; i++) {
				preferences.add(Integer.parseInt(parts[i]));
			}
		} catch (NumberFormatException exception) {
			return Optional.empty();
		}

		return Optional.of(new PreferenceInput(Character.toUpperCase(parts[0].charAt(0)), preferences));
	}

	public record StudentPair(char firstStudentId, char secondStudentId) {
	}

	public record PreferenceInput(char studentId, List<Integer> preferences) {
		public PreferenceInput {
			preferences = List.copyOf(preferences);
		}
	}
}