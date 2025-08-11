
/**
 * Write a description of class StudentMarksAnalyzer1 here.
 *
 * @author (your name)
 * @version (a version number or a date)
 */
import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class StudentMarksAnalyzer1 {
    private String unitName;
    private String[] lastNames;
    private String[] firstNames;
    private String[] ids;
    private double[][] marks; // [studentIndex][3 assignments]
    private int studentCount;

    public StudentMarksAnalyzer1(int maxStudents) {
        lastNames = new String[maxStudents];
        firstNames = new String[maxStudents];
        ids = new String[maxStudents];
        marks = new double[maxStudents][3];
        studentCount = 0;
    }

    public void loadFile(String fileName) {
        try {
            Scanner sc = new Scanner(new File(fileName));
            if (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.startsWith("Unit:")) {
                    unitName = line.substring(5).trim();
                }
            }
            if (sc.hasNextLine()) sc.nextLine(); // Skip header

            while (sc.hasNextLine()) {
                String line = sc.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length != 6) continue;
                lastNames[studentCount] = parts[0].trim();
                firstNames[studentCount] = parts[1].trim();
                ids[studentCount] = parts[2].trim();
                marks[studentCount][0] = parseDouble(parts[3]);
                marks[studentCount][1] = parseDouble(parts[4]);
                marks[studentCount][2] = parseDouble(parts[5]);
                studentCount++;
            }
            sc.close();
            System.out.println("File loaded successfully.");
        } catch (FileNotFoundException e) {
            System.out.println("File not found: " + fileName);
        }
    }

    private double parseDouble(String s) {
        try {
            return Double.parseDouble(s);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    public void printBelowThreshold(double threshold) {
        System.out.println("Students below total " + threshold + " in " + unitName + ":");
        for (int i = 0; i < studentCount; i++) {
            double total = marks[i][0] + marks[i][1] + marks[i][2];
            if (total < threshold) {
                System.out.println(lastNames[i] + ", " + firstNames[i] + " (ID: " + ids[i] + "), Total: " + total);
            }
        }
    }

    public void printTopAndBottom5() {
        int[] indices = new int[studentCount];
        for (int i = 0; i < studentCount; i++) indices[i] = i;

        // Selection sort descending by total
        for (int i = 0; i < studentCount - 1; i++) {
            int maxIndex = i;
            for (int j = i + 1; j < studentCount; j++) {
                if (getTotal(indices[j]) > getTotal(indices[maxIndex])) {
                    maxIndex = j;
                }
            }
            int temp = indices[i];
            indices[i] = indices[maxIndex];
            indices[maxIndex] = temp;
        }

        System.out.println("Top 5 highest in " + unitName + ":");
        for (int i = 0; i < Math.min(5, studentCount); i++) {
            printStudent(indices[i]);
        }
        System.out.println("Top 5 lowest in " + unitName + ":");
        for (int i = studentCount - 1; i >= Math.max(studentCount - 5, 0); i--) {
            printStudent(indices[i]);
        }
    }

    private double getTotal(int index) {
        return marks[index][0] + marks[index][1] + marks[index][2];
    }

    private void printStudent(int index) {
        System.out.println(lastNames[index] + ", " + firstNames[index] + " (ID: " + ids[index] + "), Total: " + getTotal(index));
    }

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        StudentMarksAnalyzer1 analyzer = new StudentMarksAnalyzer1(100);
        boolean running = true;
        while (running) {
            System.out.println("\nMenu:\n1. Load file\n2. Print below threshold\n3. Print top/bottom 5\n4. Exit");
            String choice = input.nextLine();
            switch (choice) {
                case "1":
                    System.out.print("Enter file name: ");
                    analyzer.loadFile(input.nextLine());
                    break;
                case "2":
                    System.out.print("Enter threshold: ");
                    analyzer.printBelowThreshold(Double.parseDouble(input.nextLine()));
                    break;
                case "3":
                    analyzer.printTopAndBottom5();
                    break;
                case "4":
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
        input.close();
    }
}
