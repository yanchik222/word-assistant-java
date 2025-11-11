package assistant;

import java.util.ArrayList;

/**
 * The WordAssistant class is responsible for managing a hash table of word sequences.
 * It uses an FHmapSC to store substrings of words and allows for searching these sequences.
 */
public class WordAssistant {

    private final FHmapSC<String, Word> sequenceTable;

    /**
     * Constructs a WordAssistant and initializes the sequenceTable with sequences from the provided list of words.
     * @param words an FHlinkedList of Word objects.
     */
    public WordAssistant (FHlinkedList<Word> words) {
        sequenceTable = new FHmapSC<>();

        for (Word word : words) {
            String term = word.getTerm().toLowerCase();

            for (int i = 0; i < term.length(); i++) {
                for (int j = i + 1; j <= term.length(); j++) {
                    String sequence = term.substring(i, j);
                    sequenceTable.insert(sequence, word);
                }
            }
        }
        System.out.println(sequenceTable.toString());
    }

    /**
     * Finds a sequence in the sequenceTable
     * @param requestedSequence requestedSequence the sequence to search for
     * @return an ArrayList of Word objects associated with the sequence if found.
     */
    public ArrayList<Word> findSequenceInTable(String requestedSequence) {

        String key = requestedSequence.toLowerCase();

        return sequenceTable.containsKey(key);

    }

    /**
     * Returns the sequenceTable.
     * @return the sequenceTable, an FHmapSC instance containing sequences of words
     */
    public FHmapSC<String, Word> getSequenceTable() {
        return sequenceTable;
    }
}
/