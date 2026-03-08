import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Scanner;

/**
 * Cafeteria Line Manager
 * Simulates a cafeteria queue with normal and VIP arrivals
 * Uses ArrayDeque for the queue and HashMap for arrival times
 *
 * @author Aida Mamatibramova
 * @studentID 250104020
 */
public class ProjectMain {
    // Data structures
    private static ArrayDeque<String> line = new ArrayDeque<>();
    private static HashMap<String, Integer> arrivalTimes = new HashMap<>();

    // Time and statistics
    private static int currentTime = 0;
    private static int servedCount = 0;
    private static long totalWaitMinutes = 0;

    // Optional stretch goal
    private static int maxLineSize = 0;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        printHelpMenu();

        while (true) {
            System.out.print("\n> ");
            String input = scanner.nextLine().trim();

            if (input.isEmpty()) continue;

            String[] parts = input.split("\\s+");
            String command = parts[0].toUpperCase();

            try {
                switch (command) {
                    case "HELP":
                        printHelpMenu();
                        break;
                    case "ARRIVE":
                        handleArrive(parts, false);
                        break;
                    case "VIP_ARRIVE":
                        handleArrive(parts, true);
                        break;
                    case "SERVE":
                        handleServe();
                        break;
                    case "LEAVE":
                        handleLeave(parts);
                        break;
                    case "PEEK":
                        handlePeek();
                        break;
                    case "SIZE":
                        handleSize();
                        break;
                    case "TICK":
                        handleTick(parts);
                        break;
                    case "STATS":
                        handleStats();
                        break;
                    case "PRINT":
                        handlePrint();
                        break;
                    case "EXIT":
                        System.out.println("Goodbye!");
                        scanner.close();
                        return;
                    default:
                        System.out.println("Unknown command. Type HELP for available commands.");
                }
            } catch (Exception e) {
                System.out.println("Error processing command. Please check your input.");
            }
        }
    }

    /**
     * Prints the help menu with all available commands
     */
    private static void printHelpMenu() {
        System.out.println("\n=== Cafeteria Line Manager ===");
        System.out.println("Available commands:");
        System.out.println("  HELP                 - Show this menu");
        System.out.println("  ARRIVE <name>        - Add person to back of line");
        System.out.println("  VIP_ARRIVE <name>    - Add VIP to front of line");
        System.out.println("  SERVE                - Serve next person in line");
        System.out.println("  LEAVE <name>         - Remove person from line");
        System.out.println("  PEEK                 - Show next person to serve");
        System.out.println("  SIZE                 - Show current line size");
        System.out.println("  PRINT                - Print entire line");
        System.out.println("  TICK <minutes>       - Advance time by minutes");
        System.out.println("  STATS                - Show serving statistics");
        System.out.println("  EXIT                 - Exit program");
        System.out.println("================================");
    }

    /**
     * Handles ARRIVE and VIP_ARRIVE commands
     * @param parts command parts
     * @param isVIP true for VIP_ARRIVE, false for regular ARRIVE
     */
    private static void handleArrive(String[] parts, boolean isVIP) {
        // Check if name provided
        if (parts.length < 2) {
            System.out.println("Error: Please provide a name. Usage: " +
                    (isVIP ? "VIP_ARRIVE <name>" : "ARRIVE <name>"));
            return;
        }

        String name = parts[1];

        // Validate name
        if (name.trim().isEmpty() || name.contains(" ")) {
            System.out.println("Error: Name cannot be empty or contain spaces.");
            return;
        }

        // Check for duplicates
        if (arrivalTimes.containsKey(name)) {
            System.out.println("Error: Name '" + name + "' already in system.");
            return;
        }

        // Record arrival time
        arrivalTimes.put(name, currentTime);

        // Add to line
        if (isVIP) {
            line.addFirst(name);
            System.out.print("VIP ");
        } else {
            line.addLast(name);
        }

        System.out.println(name + " arrived at time " + currentTime +
                ". Line size = " + line.size());

        // Update max line size if needed
        if (line.size() > maxLineSize) {
            maxLineSize = line.size();
        }
    }

    /**
     * Handles SERVE command
     */
    private static void handleServe() {
        if (line.isEmpty()) {
            System.out.println("No one to serve. Line is empty.");
            return;
        }

        String person = line.removeFirst();
        int arrivalTime = arrivalTimes.remove(person);
        int waitTime = currentTime - arrivalTime;

        servedCount++;
        totalWaitMinutes += waitTime;

        System.out.println("Served: " + person + " (waited " + waitTime + " min.)");
    }

    /**
     * Handles LEAVE command
     */
    private static void handleLeave(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Error: Please provide a name. Usage: LEAVE <name>");
            return;
        }

        String name = parts[1];

        // Check if person is in line
        if (!line.contains(name)) {
            System.out.println("Not found. '" + name + "' is not in line.");
            return;
        }

        // Remove first occurrence (ArrayDeque doesn't have removeFirstOccurrence directly)
        // We need to rebuild the queue without the person
        ArrayDeque<String> newLine = new ArrayDeque<>();
        boolean removed = false;

        for (String person : line) {
            if (!removed && person.equals(name)) {
                removed = true; // Skip this one (first occurrence)
                arrivalTimes.remove(name);
            } else {
                newLine.addLast(person);
            }
        }

        line = newLine;
        System.out.println(name + " left the line voluntarily. Line size = " + line.size());
    }

    /**
     * Handles PEEK command
     */
    private static void handlePeek() {
        if (line.isEmpty()) {
            System.out.println("Line is empty.");
        } else {
            System.out.println("Next: " + line.peekFirst());
        }
    }

    /**
     * Handles SIZE command
     */
    private static void handleSize() {
        System.out.println("Line size: " + line.size());
    }

    /**
     * Handles TICK command
     */
    private static void handleTick(String[] parts) {
        if (parts.length < 2) {
            System.out.println("Error: Please provide minutes. Usage: TICK <minutes>");
            return;
        }

        try {
            int minutes = Integer.parseInt(parts[1]);

            if (minutes < 0) {
                System.out.println("Error: Minutes cannot be negative.");
                return;
            }

            currentTime += minutes;
            System.out.println("Time advanced by " + minutes +
                    " minutes. Current time = " + currentTime);

        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid number. Please provide a valid integer.");
        }
    }

    /**
     * Handles STATS command
     */
    private static void handleStats() {
        double avgWait = (servedCount > 0) ?
                (double) totalWaitMinutes / servedCount : 0.00;

        System.out.printf("Served count = %d. Avg wait = %.2f min.%n",
                servedCount, avgWait);

        // Optional stretch goal - show max line size
        System.out.println("Max line size observed: " + maxLineSize);
    }

    /**
     * Handles PRINT command - prints line from front to back
     */
    private static void handlePrint() {
        if (line.isEmpty()) {
            System.out.println("Line is empty.");
            return;
        }

        System.out.print("Line (front -> back): [");
        boolean first = true;
        for (String person : line) {
            if (!first) {
                System.out.print(", ");
            }
            System.out.print(person);
            first = false;
        }
        System.out.println("]");
    }
}
