package ui.console;

import game.board.Position;
import java.io.PrintWriter;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Scanner;

/** Reads console input using streams owned by the caller. */
public final class ConsoleInput {
    private final Scanner input;
    private final PrintWriter output;

    public ConsoleInput(Scanner input, PrintWriter output) {
        this.input = Objects.requireNonNull(input, "input");
        this.output = Objects.requireNonNull(output, "output");
    }

    public OptionalInt readInt(String prompt, int min, int max) {
        if (min > max) {
            throw new IllegalArgumentException("Minimum must not exceed maximum.");
        }

        String line;
        while ((line = readLine(prompt)) != null) {
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return OptionalInt.of(value);
                }
            } catch (NumberFormatException ignored) {
                // Use the same retry message for invalid syntax and out-of-range values.
            }
            output.println("Enter an integer from " + min + " to " + max + ".");
        }
        return OptionalInt.empty();
    }

    public Optional<Position> readPosition(String prompt) {
        String line;
        while ((line = readLine(prompt)) != null) {
            String[] parts = line.split("\\s+");
            if (parts.length == 2) {
                try {
                    int row = Integer.parseInt(parts[0]);
                    int col = Integer.parseInt(parts[1]);
                    return Optional.of(new Position(row, col));
                } catch (NumberFormatException ignored) {
                    // Retry if either coordinate cannot be parsed as an integer.
                }
            }
            output.println("Enter two integers separated by whitespace: row col.");
        }
        return Optional.empty();
    }

    private String readLine(String prompt) {
        output.print(prompt);
        output.flush();
        return input.hasNextLine() ? input.nextLine().strip() : null;
    }
}
