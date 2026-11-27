import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.*;

/* ---------- One student record ---------- */
class Student {
    final String id;
    final String name;
    final String course;
    final double mark;
    final String addedOn; // date and time the record was added

    Student(String id, String name, String course, double mark, String addedOn) {
        this.id = id;
        this.name = name;
        this.course = course;
        this.mark = mark;
        this.addedOn = addedOn;
    }

    /** One line of students.txt: fields separated by commas. */
    String toLine() {
        return id + "," + name + "," + course + "," + mark + "," + addedOn;
    }

    @Override
    public String toString() {
        return String.format("%-7s %-18s %-14s %6.1f   %s", id, name, course, mark, addedOn);
    }
}

public class StudentManager extends JFrame implements ActionListener {

    // Data structures (static so the console menu can use them too)
    private static final Vector<Student> records = new Vector<>();
    private static final Stack<Student> undoStack = new Stack<>();
    private static final Random random = new Random();

    private static final String TEXT_FILE = "students.txt";
    private static final String BACKUP_FILE = "students.bak";

    private final JTextField nameField = new JTextField(15);
    private final JTextField courseField = new JTextField(15);
    private final JTextField markField = new JTextField(15);
    private final JTextArea output = new JTextArea(14, 50);

    public StudentManager() {
        super("Student Records Manager");
        setLayout(new BorderLayout(5, 5));

        // Input fields
        JPanel form = new JPanel(new GridLayout(3, 2, 5, 5));
        form.add(new JLabel("Name:"));
        form.add(nameField);
        form.add(new JLabel("Course:"));
        form.add(courseField);
        form.add(new JLabel("Mark (0-100):"));
        form.add(markField);

        // Buttons, each handled by this class's ActionListener
        JPanel buttons = new JPanel(new FlowLayout());
        for (String label : new String[]{"Add", "Save", "Load", "Display", "Undo"}) {
            JButton b = new JButton(label);
            b.setActionCommand(label);
            b.addActionListener(this);
            buttons.add(b);
        }

        JPanel top = new JPanel(new BorderLayout());
        top.add(form, BorderLayout.CENTER);
        top.add(buttons, BorderLayout.SOUTH);

        output.setEditable(false);
        output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(output), BorderLayout.CENTER);

        // WindowListener (via WindowAdapter) so the window closes properly
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                dispose();
                System.exit(0);
            }
        });

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    /* ---------- Event handling ---------- */
    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
            case "Add":     addRecord();    break;
            case "Save":    saveRecords();  break;
            case "Load":    loadRecords();  break;
            case "Display": displayRecords(); break;
            case "Undo":    undoLast();     break;
        }
    }

    private void log(String message) {
        output.append(message + "\n");
    }

    /* ---------- Add ---------- */
    private void addRecord() {
        String name = nameField.getText().trim();
        String course = courseField.getText().trim();
        String markText = markField.getText().trim();

        if (name.isEmpty() || course.isEmpty() || markText.isEmpty()) {
            log("Error: name, course and mark are all required.");
            return;
        }
        if (name.contains(",") || course.contains(",")) {
            log("Error: name and course must not contain commas.");
            return;
        }
        double mark;
        try {
            mark = Double.parseDouble(markText);
        } catch (NumberFormatException ex) {
            log("Error: '" + markText + "' is not a valid number for the mark.");
            return;
        }
        if (mark < 0 || mark > 100) {
            log("Error: mark must be between 0 and 100.");
            return;
        }

        Student s = new Student(generateId(), name, course, mark, timestamp());
        records.add(s);
        undoStack.push(s);
        log("Added: " + s);
        nameField.setText("");
        courseField.setText("");
        markField.setText("");
    }

    /** Unique ID such as S4821, made with Random. */
    private static String generateId() {
        String id;
        do {
            id = "S" + (1000 + random.nextInt(9000));
        } while (idExists(id));
        return id;
    }

    private static boolean idExists(String id) {
        for (Student s : records) {
            if (s.id.equals(id)) return true;
        }
        return false;
    }

    /** Date and GregorianCalendar give the date/time stamp. */
    private static String timestamp() {
        Date now = new Date();
        GregorianCalendar cal = new GregorianCalendar();
        cal.setTime(now);
        return String.format("%04d-%02d-%02d %02d:%02d:%02d",
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH),
                cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), cal.get(Calendar.SECOND));
    }

    /* ---------- Display (Enumeration) ---------- */
    private void displayRecords() {
        output.setText("");
        if (records.isEmpty()) {
            log("No records to display.");
            return;
        }
        log(String.format("%-7s %-18s %-14s %6s   %s", "ID", "Name", "Course", "Mark", "Added on"));
        Enumeration<Student> en = records.elements();
        while (en.hasMoreElements()) {
            log(en.nextElement().toString());
        }
        log("Total records: " + records.size());
    }

    /* ---------- Undo (Stack) ---------- */
    private void undoLast() {
        if (undoStack.empty()) {
            log("Nothing to undo.");
            return;
        }
        log("Undoing the most recent record: " + undoStack.peek().name);
        Student removed = undoStack.pop();
        records.remove(removed);
        log("Removed " + removed.id + ". Records left: " + records.size());
    }

    /* ---------- Save: character stream + byte stream ---------- */
    private void saveRecords() {
        if (records.isEmpty()) {
            log("Nothing to save.");
            return;
        }
        StringBuilder all = new StringBuilder();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(TEXT_FILE))) {
            Enumeration<Student> en = records.elements();
            while (en.hasMoreElements()) {
                String line = en.nextElement().toLine();
                writer.write(line);
                writer.newLine();
                all.append(line).append("\n");
            }
            log("Saved " + records.size() + " record(s) to " + TEXT_FILE);
        } catch (IOException ex) {
            log("Error saving " + TEXT_FILE + ": " + ex.getMessage());
            return;
        }

        // Backup copy written as raw bytes
        try (FileOutputStream out = new FileOutputStream(BACKUP_FILE)) {
            out.write(all.toString().getBytes());
            log("Backup written to " + BACKUP_FILE);
        } catch (IOException ex) {
            log("Error writing backup " + BACKUP_FILE + ": " + ex.getMessage());
        }
    }

    /* ---------- Load: FileReader + StringTokenizer ---------- */
    private void loadRecords() {
        Vector<Student> loaded = new Vector<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(TEXT_FILE))) {
            String line;
            int lineNo = 0;
            while ((line = reader.readLine()) != null) {
                lineNo++;
                if (line.trim().isEmpty()) continue;
                StringTokenizer st = new StringTokenizer(line, ",");
                if (st.countTokens() != 5) {
                    log("Line " + lineNo + " skipped: expected 5 fields.");
                    continue;
                }
                String id = st.nextToken();
                String name = st.nextToken();
                String course = st.nextToken();
                String markText = st.nextToken();
                String added = st.nextToken();
                try {
                    loaded.add(new Student(id, name, course, Double.parseDouble(markText), added));
                } catch (NumberFormatException ex) {
                    log("Line " + lineNo + " skipped: invalid mark '" + markText + "'.");
                }
            }
        } catch (FileNotFoundException ex) {
            log("Error: " + TEXT_FILE + " not found. Save some records first.");
            return;
        } catch (IOException ex) {
            log("Error reading " + TEXT_FILE + ": " + ex.getMessage());
            return;
        }
        records.clear();
        records.addAll(loaded);
        undoStack.clear(); // undo history no longer matches the loaded data
        log("Loaded " + records.size() + " record(s) from " + TEXT_FILE);
    }

    /* ---------- Console search (Scanner) ---------- */
    private static void consoleSearch() {
        Scanner sc = new Scanner(System.in);
        System.out.println("Console search: type a student name (or 'exit' to stop).");
        while (true) {
            System.out.print("Search> ");
            if (!sc.hasNextLine()) break;
            String query = sc.nextLine().trim();
            if (query.equalsIgnoreCase("exit")) break;
            if (query.isEmpty()) continue;
            boolean found = false;
            for (Student s : records) {
                if (s.name.toLowerCase().contains(query.toLowerCase())) {
                    System.out.println(s);
                    found = true;
                }
            }
            if (!found) System.out.println("No student found with name containing '" + query + "'.");
        }
        System.out.println("Console search closed. The window is still open.");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(StudentManager::new);
        consoleSearch();
    }
}