## Programming in Java (351 CS 2204): Assignment 1 & 2
## Full name: Goodreach CHavula
## Registration number: 26313351002
## Department of Computer Science and Information Technology, DMI St. John the Baptist University, Mangochi

# Introduction
Most applications need to take input from a user, hold data in memory, and store it in files. This essay explains how a Student Records Manager, uses event handling for the interface, utility classes for data, and I/O streams for storage.
# Event handling
Swing and AWT use the delegation event model. A component such as a button is the source of an event, and a listener registered with it responds. Each button in the program is registered with an ActionListener, and actionPerformed() decides what to do based on the button's command:
'''JButton b = new JButton("Add");
   b.setActionCommand("Add");
   b.addActionListener(this);

    public void actionPerformed(ActionEvent e) {
    switch (e.getActionCommand()) {
        case "Add":  addRecord();  break;
        case "Undo": undoLast();   break;
        // Save, Load, Display ...
    }
}'''

The window is closed properly with a WindowAdapter, which lets the program override only windowClosing() instead of all seven WindowListener methods:

      '''addWindowListener(new WindowAdapter() {
          public void windowClosing(WindowEvent e) {
              dispose();
              System.exit(0);
          }
      });'''

# Utility classes

The java.util package gives the program several useful tools.
Random, Date and GregorianCalendar. Random generates a unique student ID, and the program checks that the ID is not already used. Date and GregorianCalendar stamp each record with the time it was added:

      '''id = "S" + (1000 + random.nextInt(9000));
      
      Date now = new Date();
      GregorianCalendar cal = new GregorianCalendar();
      cal.setTime(now);
      int year = cal.get(Calendar.YEAR);'''
      
Vector and Enumeration. A Vector is a growable, synchronized array, so it holds the records in memory. An Enumeration steps through them one by one:

      '''Vector<Student> records = new Vector<>();
      Enumeration<Student> en = records.elements();
      while (en.hasMoreElements()) {
          System.out.println(en.nextElement());
      }'''

Stack. A Stack is last-in, first-out, which suits an Undo button. Each added record is pushed, and Undo pops the most recent one:

      '''undoStack.push(student);          // on Add
      if (!undoStack.empty()) {
          Student last = undoStack.peek(); // look at the top
          undoStack.pop();                 // remove it
          records.remove(last);
      }'''
      
StringTokenizer and Scanner. StringTokenizer splits a line of text into fields, and Scanner reads the user's typing at the console for the name search.

# I/O streams
Java has two kinds of streams. Character streams (FileWriter, FileReader, BufferedWriter, BufferedReader) handle text. Byte streams (FileOutputStream, FileInputStream) handle raw bytes. The program saves records to students.txt with a character stream, one record per line with comma-separated fields, and writes a backup students.bak with a byte stream:

      '''try (BufferedWriter writer = new BufferedWriter(new FileWriter("students.txt"))) {
          writer.write(student.toLine());
          writer.newLine();
      }
      try (FileOutputStream out = new FileOutputStream("students.bak")) {
          out.write(allText.getBytes());
      }
      Loading reads the file line by line and uses StringTokenizer to rebuild each record:
      BufferedReader reader = new BufferedReader(new FileReader("students.txt"));
      String line;
      while ((line = reader.readLine()) != null) {
          StringTokenizer st = new StringTokenizer(line, ",");
          String id = st.nextToken();
          String name = st.nextToken();
          // course, mark, date ...
      }'''
      
The try-with-resources form closes each stream automatically, even when an error occurs.

# Error handling

All file operations can throw an IOException, such as a FileNotFoundException when students.txt does not exist yet, and the program catches them and shows a message instead of crashing. Marks are validated too: a non-numeric mark causes Double.parseDouble() to throw a NumberFormatException, which is caught, and marks outside 0 to 100 are rejected. Names and courses may not contain commas, because commas separate the fields in the file.

#Conclusion

This program combines event handling, utility classes and I/O streams into one working application. Listeners connect the interface to the program's logic. Vector, Stack, Random and the date classes manage the data, and character and byte streams make it permanent. Careful exception handling keeps the program stable when input or files go wrong.
