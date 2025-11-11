## Word Assistant (Java)

A small Java program that reads a list of words and their descriptions from a CSV file, stores them in a custom-built hash map (`FHmapSC`), and lets you search any substring interactively through a simple Swing GUI.  

You can think of it as a mini autocomplete dictionary — type part of a word, and it instantly finds all words containing that sequence.


## Features

- Custom data structures:
  - **FHlinkedList** — doubly linked list (Foothill / Weiss–style)
  - **FHmapSC** — hash map with separate chaining and rehashing  
- Full substring indexing — stores *every possible substring* of each word
- GUI built with Java Swing for quick search and display
- Reads CSV input from the `resources/` folder (`"word","description"` format)
- Cleanly separated model, data structure, and UI logic


### Requirements
- **Java 17 or newer**
- Command line or any Java IDE (IntelliJ / VS Code / Eclipse)

### Compile and Run
```bash
# Compile all source files
javac -d out $(find src -name "*.java")

# Run the GUI
java -cp out wordassistant.SearchDestination