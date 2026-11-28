package il.ac.tau.cs.software1.bigram;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;
import java.util.Locale;

public class BigramModel {
    public static final int MAX_VOCABULARY_SIZE = 14500;
    public static final String VOC_FILE_SUFFIX = ".voc";
    public static final String COUNTS_FILE_SUFFIX = ".counts";
    public static final String SOME_NUM = "some_num";
    public static final int ELEMENT_NOT_FOUND = -1;

    String[] mVocabulary;
    int[][] mBigramCounts;

    // DO NOT CHANGE THIS !!!
    public void initModel(String fileName) throws IOException {
        mVocabulary = buildVocabularyIndex(fileName);
        mBigramCounts = buildCountsArray(fileName, mVocabulary);
    }

    ///////////////////////////////////////////////////////////////////////////
    // Helper methods - already implemented for you. Use them!
    ///////////////////////////////////////////////////////////////////////////

    /*
     * Converts a single token (a whitespace-free piece of text from the file)
     * into the form in which it is stored in the vocabulary:
     *   - a token with at least one English letter  -> the token in lowercase
     *   - a token made only of digits (an integer)  -> SOME_NUM
     *   - anything else is not a legal word         -> null
     *
     * @pre: token != null
     */
    public static String normalizeWord(String token) {
        boolean hasLetter = false;
        boolean allDigits = !token.isEmpty();
        for (int i = 0; i < token.length(); i++) {
            char c = token.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
                hasLetter = true;
            }
            if (c < '0' || c > '9') {
                allDigits = false;
            }
        }
        if (hasLetter) {
            return token.toLowerCase(Locale.ROOT);
        }
        if (allDigits) {
            return SOME_NUM;
        }
        return null;
    }

    /*
     * @pre: vocabulary != null
     * @post: $ret = the index of word in vocabulary, or ELEMENT_NOT_FOUND if
     * word is null or does not appear in it
     */
    public static int findIndex(String[] vocabulary, String word) {
        if (word == null) {
            return ELEMENT_NOT_FOUND;
        }
        for (int i = 0; i < vocabulary.length; i++) {
            if (word.equals(vocabulary[i])) {
                return i;
            }
        }
        return ELEMENT_NOT_FOUND;
    }

    ///////////////////////////////////////////////////////////////////////////
    // Questions 1 - 5: implement these
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public String[] buildVocabularyIndex(String fileName) throws IOException { // Question 1
        File from = new File(fileName);
        BufferedReader br = new BufferedReader(new FileReader(from));
        
        StringBuilder sb = new StringBuilder();
        int vocab_size = 0;

        // Read the file line by line, normalize words, and build the vocabulary
        String line;
        while ((line = br.readLine()) != null && vocab_size < MAX_VOCABULARY_SIZE) {
            for (String token : line.trim().split("\\s+")) {
                String normalized = normalizeWord(token);
                if (normalized != null) { 
                    
                    // Check if the normalized word is already in the vocabulary
                    if (findIndex(sb.toString().trim().split("\\s+"), normalized) == ELEMENT_NOT_FOUND) {
                        sb.append(normalized).append(" ");
                        
                        // Increment the vocabulary size and check if it exceeds the maximum allowed size
                        vocab_size++;
                        if (vocab_size >= MAX_VOCABULARY_SIZE) {
                            break;
                        }
                    }
                }
            }
        }
        br.close();
        
        if (vocab_size == 0) {
            return new String[0];
        }
        return sb.toString().trim().split("\\s+");
    }

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public int[][] buildCountsArray(String fileName, String[] vocabulary) throws IOException { // Question 2
        File from = new File(fileName);
        BufferedReader br = new BufferedReader(new FileReader(from));
        
        int[][] counts = new int[vocabulary.length][vocabulary.length];

        // Read the file line by line, normalize words, and build the bigram counts
        String line;
        while ((line = br.readLine()) != null) {

            // Split the line into tokens and normalize them
            String[] tokens = line.trim().split("\\s+");
            String prevWord = normalizeWord(tokens[0]);
            for (int i = 1; i < tokens.length; i++) {
                
                // Check if both the previous and current words in the sentence are valid
                String currentWord = normalizeWord(tokens[i]);
                if (currentWord != null && prevWord != null) {
                    int prevIndex = findIndex(vocabulary, prevWord);
                    int currentIndex = findIndex(vocabulary, currentWord);

                    // If both words are found in the vocabulary, increment the count for the bigram
                    if (prevIndex != ELEMENT_NOT_FOUND && currentIndex != ELEMENT_NOT_FOUND) {
                        counts[prevIndex][currentIndex]++;
                    }
                }
                prevWord = currentWord;
            }
        }
        br.close();
        
        return counts;
    }

    /*
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: fileName is a legal file path
     */
    public void saveModel(String fileName) throws IOException { // Question 3
        File to = new File(fileName);
        BufferedWriter voc = new BufferedWriter(new FileWriter(to + VOC_FILE_SUFFIX));
        
        // Write the vocabulary size and each word with its index to the vocabulary file
        voc.write(mVocabulary.length + " words\n");
        for (int i = 0; i < mVocabulary.length; i++) {
            voc.write(i + "," + mVocabulary[i] + "\n");
        }
        voc.close();

        BufferedWriter counts = new BufferedWriter(new FileWriter(to + COUNTS_FILE_SUFFIX));

        // Write the bigram counts to the counts file
        for (int i = 0; i < mBigramCounts.length; i++) {
            for (int j = 0; j < mBigramCounts[i].length; j++) {
                if (mBigramCounts[i][j] > 0) {
                    counts.write(i + "," + j + ":" + mBigramCounts[i][j] + "\n");
                }
            }
        }
        counts.close();
    }

    /*
     * @pre: fileName is a legal file path
     */
    public void loadModel(String fileName) throws IOException { // Question 4
        File from_voc = new File(fileName + VOC_FILE_SUFFIX);
        BufferedReader voc = new BufferedReader(new FileReader(from_voc));

        // Read the first line (number of words) and initialize the vocabulary array
        String line = voc.readLine();
        mVocabulary = new String[Integer.parseInt(line.split(" ")[0])];
        
        // Read each line and populate the vocabulary array
        while ((line = voc.readLine()) != null) {
            int index = Integer.parseInt(line.split(",")[0]);
            String word = line.split(",")[1];
            mVocabulary[index] = word;
        }
        voc.close();

        File from_counts = new File(fileName + COUNTS_FILE_SUFFIX);
        BufferedReader counts = new BufferedReader(new FileReader(from_counts));
        
        // Initialize the bigram counts matrix with the appropriate dimensions
        mBigramCounts = new int[mVocabulary.length][mVocabulary.length];
        
        // Read each line and populate the bigram counts matrix
        while ((line = counts.readLine()) != null) {
            int index1 = Integer.parseInt(line.split(",")[0]);
            int index2 = Integer.parseInt(line.split(",")[1].split(":")[0]);
            int count = Integer.parseInt(line.split(",")[1].split(":")[1]);
            mBigramCounts[index1][index2] = count;
        }
        counts.close();
    }

    /*
     * @pre: sentence is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: each two words in the sentence are separated with a single space
     * @post: if sentence is probable, according to the model, $ret = true, else, $ret = false
     */
    public boolean isLegalSentence(String sentence) { // Question 5
        // Empty sentence is considered legal
        if (sentence.isEmpty()) {
            return true;
        
        }

        String[] words = sentence.trim().split("\\s+");

        // Check if the first/single word is in the vocabulary
        String prevWord = words[0];
        if (getWordIndex(prevWord) == ELEMENT_NOT_FOUND) {
            return false;
        }

        // Check if each pair of consecutive words in the sentence forms a legal bigram according to the model 
        for (int i = 1; i < words.length; i++) {
            String currentWord = words[i];
            if (getBigramCount(prevWord, currentWord) == 0) {
                return false;
            }
            prevWord = currentWord;
        }
        return true;
    }

    ///////////////////////////////////////////////////////////////////////////
    // Queries on the model - already implemented for you.
    // They start working once Questions 1 - 2 are done.
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @pre: word is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = -1 if word is not in vocabulary, otherwise $ret = the index of word in vocabulary
     */
    public int getWordIndex(String word) {
        return findIndex(mVocabulary, word);
    }

    /*
     * @pre: word1, word2 are in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the count for the bigram <word1, word2>. if one of the words does not
     * exist in the vocabulary, $ret = 0
     */
    public int getBigramCount(String word1, String word2) {
        int index1 = getWordIndex(word1);
        int index2 = getWordIndex(word2);
        if (index1 == ELEMENT_NOT_FOUND || index2 == ELEMENT_NOT_FOUND) {
            return 0;
        }
        return mBigramCounts[index1][index2];
    }

    /*
     * @pre: word is in lowercase, and is in mVocabulary
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the word with the lowest vocabulary index that appears most frequently after word
     * (if a bigram starting with word was never seen, $ret will be null)
     */
    public String getMostFrequentProceeding(String word) {
        int[] row = mBigramCounts[getWordIndex(word)];
        int best = ELEMENT_NOT_FOUND;
        for (int i = 0; i < row.length; i++) {
            if (row[i] > 0 && (best == ELEMENT_NOT_FOUND || row[i] > row[best])) {
                best = i;
            }
        }
        return best == ELEMENT_NOT_FOUND ? null : mVocabulary[best];
    }

    /*
     * @pre: arr1.length = arr2.length
     * @post: if arr1 or arr2 are only filled with zeros, $ret = -1, otherwise calculates CosineSim
     */
    public static double calcCosineSim(int[] arr1, int[] arr2) {
        double dot = 0;
        double norm1 = 0;
        double norm2 = 0;
        for (int i = 0; i < arr1.length; i++) {
            dot += (double) arr1[i] * arr2[i];
            norm1 += (double) arr1[i] * arr1[i];
            norm2 += (double) arr2[i] * arr2[i];
        }
        if (norm1 == 0 || norm2 == 0) {
            return -1;
        }
        return dot / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    /*
     * @pre: word is in vocabulary
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = w implies that w is the word with the largest cosineSimilarity(vector for word, vector for w)
     * among all the other words in vocabulary (the lowest index wins a tie)
     */
    public String getClosestWord(String word) {
        int wordIndex = getWordIndex(word);
        int best = ELEMENT_NOT_FOUND;
        double bestSim = 0;
        for (int i = 0; i < mVocabulary.length; i++) {
            if (i == wordIndex) {
                continue;
            }
            double sim = calcCosineSim(mBigramCounts[wordIndex], mBigramCounts[i]);
            if (best == ELEMENT_NOT_FOUND || sim > bestSim) {
                best = i;
                bestSim = sim;
            }
        }
        // A vocabulary with a single word: the closest word is the word itself
        return best == ELEMENT_NOT_FOUND ? word : mVocabulary[best];
    }
}
