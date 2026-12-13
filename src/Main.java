import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.util.Set;

public class Main {

    // ===================== DATA =====================

    static final String MIXED = "mixed";
    static final String[] CATEGORIES = {"animals", "countries", "food", "technology", "sports"};

    // WORDS[i] belongs to CATEGORIES[i]. Three words per level in each category.
    static final String[][] WORDS = {
        {"cat", "lion", "zebra", "giraffe", "penguin", "dolphin", "hippopotamus", "crocodile", "chimpanzee"},
        {"peru", "india", "japan", "germany", "ukraine", "portugal", "kyrgyzstan", "kazakhstan", "argentina"},
        {"rice", "cake", "pizza", "banana", "noodles", "pancake", "spaghetti", "chocolate", "watermelon"},
        {"code", "java", "linux", "network", "browser", "software", "algorithm", "processor", "javascript"},
        {"golf", "judo", "rugby", "tennis", "hockey", "cycling", "basketball", "volleyball", "gymnastics"}
    };

    // Gallows parts for stages 0..6 (head, body, legs).
    static final String[] HEADS  = {"      |", "  O   |", "  O   |", "  O   |", "  O   |", "  O   |", "  O   |"};
    static final String[] BODIES = {"      |", "      |", "  |   |", " /|   |", " /|\\  |", " /|\\  |", " /|\\  |"};
    static final String[] LEGS   = {"      |", "      |", "      |", "      |", "      |", " /    |", " / \\  |"};

    // ===================== MAIN =====================

    public static void main(String[] args) throws IOException {
        if (args.length == 3 && args[0].equals("--file")) {
            runFromFile(args[1], args[2]);
        } else if (args.length >= 1 && args[0].equals("--test")) {
            runTests(args.length > 1 ? args[1] : "tests");
        } else {
            playInteractive();
        }
    }

    // ===================== DIFFICULTY & WORDS =====================

    /** Lives for a difficulty: easy = 8, medium = 6, hard = 4, unknown = -1. */
    static int getLives(String difficulty) {
        switch (difficulty) {
            case "easy":   return 8;
            case "medium": return 6;
            case "hard":   return 4;
            default:       return -1;
        }
    }

    /** Checks the word length: easy 3-5, medium 6-8, hard 9 and more letters. */
    static boolean fitsDifficulty(String word, String difficulty) {
        int length = word.length();
        switch (difficulty) {
            case "easy":   return length >= 3 && length <= 5;
            case "medium": return length >= 6 && length <= 8;
            default:       return length >= 9;
        }
    }

    /** All words of a category (or of every category for "mixed"). */
    static List<String> getWords(String category) {
        List<String> result = new ArrayList<>();
        for (int i = 0; i < CATEGORIES.length; i++) {
            if (category.equals(MIXED) || category.equals(CATEGORIES[i])) {
                Collections.addAll(result, WORDS[i]);
            }
        }
        return result;
    }

    /** Picks a random word of the category whose length fits the difficulty. */
    static String chooseWord(String category, String difficulty) {
        List<String> candidates = new ArrayList<>();
        for (String word : getWords(category)) {
            if (fitsDifficulty(word, difficulty)) {
                candidates.add(word);
            }
        }
        return candidates.get(new Random().nextInt(candidates.size()));
    }

    // ===================== GAME LOGIC =====================

    /** Returns an error message if the input is not allowed, or null if it is a valid guess. */
    static String validateGuess(String raw, Set<Character> correct, Set<Character> wrong) {
        String text = raw.trim();
        if (text.isEmpty()) {
            return "Empty input, please type a letter.";
        }
        if (text.length() > 1) {
            return "Please enter only ONE letter.";
        }
        char letter = Character.toLowerCase(text.charAt(0));
        if (letter < 'a' || letter > 'z') {
            return "Only letters a-z are allowed.";
        }
        if (correct.contains(letter) || wrong.contains(letter)) {
            return "You already tried that letter.";
        }
        return null;
    }

    /** Stores the letter as correct or wrong. Returns true if the word contains it. */
    static boolean applyGuess(String word, char letter, Set<Character> correct, Set<Character> wrong) {
        letter = Character.toLowerCase(letter);
        if (word.indexOf(letter) >= 0) {
            correct.add(letter);
            return true;
        }
        wrong.add(letter);
        return false;
    }

    /** Word with hidden letters, e.g. "b a _ a _ a". */
    static String createMask(String word, Set<Character> correct) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < word.length(); i++) {
            if (i > 0) {
                sb.append(' ');
            }
            char c = word.charAt(i);
            sb.append(correct.contains(c) ? c : '_');
        }
        return sb.toString();
    }

    static boolean isWon(String word, Set<Character> correct) {
        for (int i = 0; i < word.length(); i++) {
            if (!correct.contains(word.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    static boolean isLost(int wrongCount, int maxLives) {
        return wrongCount >= maxLives;
    }

    // ===================== DISPLAY =====================

    /** Gallows picture. The stage is scaled so the full picture appears on the last life. */
    static String drawHangman(int wrongCount, int maxLives) {
        int stage = wrongCount == 0 ? 0 : 1 + (wrongCount - 1) * 5 / (maxLives - 1);
        return "  +---+\n"
                + "  |   |\n"
                + HEADS[stage] + "\n"
                + BODIES[stage] + "\n"
                + LEGS[stage] + "\n"
                + "      |\n"
                + "=========";
    }

    /** "z, x, q" or "none". */
    static String formatLetters(Set<Character> letters) {
        if (letters.isEmpty()) {
            return "none";
        }
        StringBuilder sb = new StringBuilder();
        for (char c : letters) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(c);
        }
        return sb.toString();
    }

    static String capitalize(String text) {
        return text.isEmpty() ? text : Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    // ===================== INTERACTIVE MODE =====================

    static void playInteractive() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=====================");
        System.out.println("      HANGMAN        ");
        System.out.println("=====================");

        int wins = 0;
        int games = 0;
        boolean again = true;
        while (again) {
            String category = askCategory(scanner);
            String difficulty = askDifficulty(scanner);
            if (playRound(scanner, category, difficulty)) {
                wins++;
            }
            games++;
            System.out.print("\nPlay again? (y/n): ");
            again = readLine(scanner).trim().equalsIgnoreCase("y");
        }
        System.out.println("Session result: " + wins + " won out of " + games + ". Goodbye!");
    }

    /** Reads a line; if the input is closed, the program ends politely. */
    static String readLine(Scanner scanner) {
        if (!scanner.hasNextLine()) {
            System.out.println("\nInput closed. Goodbye!");
            System.exit(0);
        }
        return scanner.nextLine();
    }

    /** Asks for a number from 1 to max until the player types a valid one. */
    static int askNumber(Scanner scanner, int max) {
        while (true) {
            System.out.print("> ");
            String text = readLine(scanner).trim();
            if (text.matches("\\d+") && Integer.parseInt(text) >= 1 && Integer.parseInt(text) <= max) {
                return Integer.parseInt(text);
            }
            System.out.println("Please enter a number from 1 to " + max + ".");
        }
    }

    static String askCategory(Scanner scanner) {
        System.out.println("\nChoose a category:");
        for (int i = 0; i < CATEGORIES.length; i++) {
            System.out.println("  " + (i + 1) + ") " + capitalize(CATEGORIES[i]));
        }
        System.out.println("  " + (CATEGORIES.length + 1) + ") Mixed (all categories)");
        int choice = askNumber(scanner, CATEGORIES.length + 1);
        return choice == CATEGORIES.length + 1 ? MIXED : CATEGORIES[choice - 1];
    }

    static String askDifficulty(Scanner scanner) {
        System.out.println("\nChoose a difficulty:");
        System.out.println("  1) Easy   - short words, 8 lives");
        System.out.println("  2) Medium - medium words, 6 lives");
        System.out.println("  3) Hard   - long words, 4 lives");
        String[] levels = {"easy", "medium", "hard"};
        return levels[askNumber(scanner, 3) - 1];
    }

    /** Plays one game with the keyboard. Returns true if the player won. */
    static boolean playRound(Scanner scanner, String category, String difficulty) {
        String word = chooseWord(category, difficulty);
        int maxLives = getLives(difficulty);
        Set<Character> correct = new LinkedHashSet<>();
        Set<Character> wrong = new LinkedHashSet<>();

        while (!isWon(word, correct) && !isLost(wrong.size(), maxLives)) {
            printStatus(word, correct, wrong, maxLives);
            System.out.print("Guess a letter: ");
            String input = readLine(scanner);
            String error = validateGuess(input, correct, wrong);
            if (error != null) {
                System.out.println(error);
                continue;
            }
            boolean hit = applyGuess(word, input.trim().charAt(0), correct, wrong);
            System.out.println(hit ? "Good guess!" : "Wrong letter!");
        }
        printStatus(word, correct, wrong, maxLives);
        boolean won = isWon(word, correct);
        System.out.println(won ? "You WON! The word was: " + word : "You LOST. The word was: " + word);
        return won;
    }

    static void printStatus(String word, Set<Character> correct, Set<Character> wrong, int maxLives) {
        System.out.println();
        System.out.println(drawHangman(wrong.size(), maxLives));
        System.out.println("Word:  " + createMask(word, correct));
        System.out.println("Wrong: " + formatLetters(wrong));
        System.out.println("Lives: " + (maxLives - wrong.size()) + "/" + maxLives);
    }

    // ===================== FILE (TEST) MODE =====================

    /**
     * Input file format:
     *   line 1: category, line 2: difficulty, line 3: secret word,
     *   next lines: one guess per line.
     */
    static void runFromFile(String inputPath, String outputPath) throws IOException {
        List<String> result = simulate(Files.readAllLines(Path.of(inputPath)));
        Files.write(Path.of(outputPath), result);
    }

    /** Plays the scripted game and returns the transcript as a list of lines. */
    static List<String> simulate(List<String> lines) {
        List<String> out = new ArrayList<>();
        if (lines.size() < 3) {
            out.add("ERROR: input needs category, difficulty and secret word");
            return out;
        }
        String category = lines.get(0).trim().toLowerCase();
        String difficulty = lines.get(1).trim().toLowerCase();
        String word = lines.get(2).trim().toLowerCase();
        int maxLives = getLives(difficulty);

        if (maxLives < 0) {
            out.add("ERROR: unknown difficulty \"" + lines.get(1).trim() + "\"");
            return out;
        }
        if (!word.matches("[a-z]+")) {
            out.add("ERROR: secret word must contain only letters a-z");
            return out;
        }

        out.add("Category: " + capitalize(category));
        out.add("Difficulty: " + difficulty.toUpperCase() + " (" + maxLives + " lives)");
        out.add("Secret word length: " + word.length());

        Set<Character> correct = new LinkedHashSet<>();
        Set<Character> wrong = new LinkedHashSet<>();
        for (int i = 3; i < lines.size(); i++) {
            if (isWon(word, correct) || isLost(wrong.size(), maxLives)) {
                break; // game is over, ignore the rest of the input
            }
            out.add(processGuess(lines.get(i), word, correct, wrong, maxLives));
        }

        out.add("Wrong letters: " + formatLetters(wrong));
        out.add(buildResult(word, correct, wrong.size(), maxLives));
        return out;
    }

    /** Handles one input line and returns the log line that describes it. */
    static String processGuess(String raw, String word, Set<Character> correct,
                               Set<Character> wrong, int maxLives) {
        String error = validateGuess(raw, correct, wrong);
        String verdict;
        if (error != null) {
            verdict = "INVALID (" + error + ")";
        } else {
            verdict = applyGuess(word, raw.trim().charAt(0), correct, wrong) ? "CORRECT" : "WRONG";
        }
        return "Guess \"" + raw + "\": " + verdict
                + " | " + createMask(word, correct)
                + " | lives: " + (maxLives - wrong.size()) + "/" + maxLives;
    }

    static String buildResult(String word, Set<Character> correct, int wrongCount, int maxLives) {
        if (isWon(word, correct)) {
            return "Result: WIN";
        }
        if (isLost(wrongCount, maxLives)) {
            return "Result: LOSS (word was \"" + word + "\")";
        }
        return "Result: INCOMPLETE (input ended before the game finished)";
    }

    // ===================== TEST RUNNER =====================

    /** Runs every input_NN.txt in the folder and compares it with output_NN.txt. */
    static void runTests(String folder) throws IOException {
        List<Path> inputs = new ArrayList<>();
        try (var stream = Files.list(Path.of(folder))) {
            stream.filter(p -> p.getFileName().toString().matches("input_.*\\.txt")).forEach(inputs::add);
        }
        Collections.sort(inputs);

        int passed = 0;
        for (Path input : inputs) {
            String name = input.getFileName().toString();
            Path expectedFile = Path.of(folder, name.replace("input_", "output_"));
            List<String> actual = simulate(Files.readAllLines(input));
            List<String> expected = Files.exists(expectedFile) ? Files.readAllLines(expectedFile) : null;

            if (actual.equals(expected)) {
                System.out.println("PASS  " + name);
                passed++;
            } else {
                System.out.println("FAIL  " + name);
                System.out.println("  expected: " + expected);
                System.out.println("  actual:   " + actual);
            }
        }
        System.out.println("\n" + passed + "/" + inputs.size() + " tests passed.");
    }
}
