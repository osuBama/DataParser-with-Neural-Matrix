import java.io.*;
import java.util.*;

public class WordTokenizer {
    // Example subword vocabulary

    private  Set<String> vocab = new HashSet<>();
    private  Set<String> badVocab = new HashSet<>();

    private String tokenizedFile = "C:\\Users\\Osubama\\Downloads\\DateGrabber\\EDIT\\pretokenizedSet.txt";
    private HashMap<String, Integer> goodEmbed = new HashMap<>();

    private String fileStringMem;

    public String getFileStringMem() {
        return fileStringMem;
    }

    public void setFileStringMem(String fileStringMem) {
        this.fileStringMem = fileStringMem;
    }

    private HashMap<String, Integer> badEmbed = new HashMap<>();

    private float[][] goodVectorMatrix;

    private float[][] badVectorMatrix;

    public void printEmbedded(HashMap<String, Integer> sourceEmbed){
        System.out.println(Collections.singletonList(sourceEmbed));
    }


    private String goodData = "C:\\Users\\Osubama\\Downloads\\random_emails_diverse_usernames.txt";
    private String badData = "C:\\Users\\Osubama\\Downloads\\DateGrabber\\EDIT\\tokenizerWrongData.txt";


    //READS FROM FILE AND ADDS TO STRING COLLECTION
    private  String fileData(String path) throws IOException {
        String stringFromFile = "";

        try {
            FileReader fr = new FileReader(path);
            BufferedReader bf = new BufferedReader(fr);
            while ( bf.readLine() != null)
                stringFromFile += bf.readLine();
            System.out.println("File read successfully");

        } catch (IOException e){
            System.out.println("Oh boy I cant read shit from file!");
        }

        //setFileStringMem(stringFromFile);
        return stringFromFile;
    }

    //TOKENIZES WORDLIST FROM FILE
    private HashSet<String> fileTokenizer(String input) throws IOException {
        String[] inputArray = input.split("\\s*=\\s*");
        System.out.println("Input array initialized");
        System.out.println("Working from file " + input);

        HashMap<String, Integer> subwordCounts = new HashMap<>();

        System.out.println("Tokenizing strings from input");
        for (String token : inputArray) {
            token = token.trim();
            int maxLength = 10; // Limit subword length
            for (int i = 0; i < token.length(); i++) {
                for (int j = i + 1; j <= Math.min(token.length(), i + maxLength); j++) {
                    String sub = "";
                    if (token.length() >= 3 || token.contains("@") || token.contains(".")) {
                        sub = token.substring(i, j);
                        subwordCounts.put(sub, subwordCounts.getOrDefault(sub, 0) + 1);
                    }
                }
            }
        }

        System.out.println("Sorting by frequency");
        List<Map.Entry<String, Integer>> sorted = new ArrayList<>(subwordCounts.entrySet());
        sorted.sort((a, b) -> b.getValue() - a.getValue());

        // Write to file
        System.out.println("Writing to file");
        File tokenFile = new File("tokenized_output.txt");
        BufferedWriter bw = new BufferedWriter(new FileWriter(tokenFile));
        HashSet<String> targetSet = new HashSet<>();

        int limit = Math.min(5000, sorted.size());  // Define token limit here
        for (int i = 0; i < limit; i++) {
            String subword = sorted.get(i).getKey();
            bw.write(subword);
            bw.newLine();
            targetSet.add(subword);
        }

        bw.close();
        System.out.println("Done tokenizing!");
        return targetSet;
    }



    //MAIN FUNCTION OF CLASS, SPLITS FILE STRINGS AND THEN ADDS TO INDEX, AND THEN VECTORIZES THEM
    public float[][] populateVocab(String filePath, HashMap<String, Integer> targetEmbed) {
        try {
            HashSet<String> outputVocab = fileTokenizer(fileData(filePath));
            System.out.println("Tokenized vocab!");
            float[][] vectorizedFloat;
            vectorizedFloat = vectorizeWordVocab(vocabHasher(outputVocab));
            System.out.println("Vectorized vocab!");
            return vectorizedFloat;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }


    //PRINT VECTOR MATRIX FOR DEBUGGING
    public void printMatrix(float[][] matrix) {
        for (int i = 0; i < matrix.length; i++) {
            System.out.print("Row " + i + ": ");
            for (int j = 0; j < matrix[i].length; j++) {
                System.out.printf("%.4f ", matrix[i][j]);
            }
            System.out.println();
        }
    }


    //ADDS SUBTOKENS TO INDEX NUMBERS
    private HashMap<String, Integer> vocabHasher(HashSet<String> inputHashSet){
        HashMap<String, Integer> mappedSet = new HashMap<String, Integer>();
        int tokenNumber = inputHashSet.size();
        for (String word : inputHashSet){
            if (word.length() >= 3 || word.contains("@") || word.contains(".")){
                mappedSet.put(word, tokenNumber);
                System.out.println("Added " + word + " with value " + tokenNumber);
                tokenNumber--;
            } else if (tokenNumber == -1){
                System.out.println("Rejected " + word);
            }
        }
        System.out.println("Mapped subtokenized hashset");
        return mappedSet;
    }

    //VECTORIZES TOKEN INDEX
    private float[][] vectorizeWordVocab( HashMap<String, Integer> inputHashmap){
        int vectorSize = inputHashmap.size();

        float[][] targetFloat = new float[vectorSize][32];
        for (int i = 0; i < vectorSize; i++) {
            System.out.println("Parsing email number " + i);
            for (int j = 0; j < 32; j++) {
                targetFloat[i][j] = (float)(Math.random() * 2 - 1);
            }
        }

        return targetFloat;
    }

    // Greedy subword tokenizer - PURELY BEING USED TO COMPARE A STRING TO DATA IN MAIN
    public  List<String> tokenize(String input) {
        List<String> tokens = new ArrayList<>();
        int i = 0;

        while (i < input.length()) {
            boolean matched = false;
            // Try to match lon possible substring from current index
            for (int j = input.length(); j > i; j--) {
                String sub = input.substring(i, j);
                if (vocab.contains(sub)) {
                    tokens.add(sub);
                    i = j;
                    matched = true;
                    System.out.println("Found string!");
                    System.out.println("Matched: " + tokens + " to " + sub );
                    break;
                }
            }
            if (!matched) {
                // Fallback: use single character
                tokens.add(String.valueOf(input.charAt(i)));
                i++;
            }
        }

        return tokens;
    }
    public Set<String> getVocab() {
        return vocab;
    }

    public void setVocab(Set<String> vocab) {
        this.vocab = vocab;
    }

    public Set<String> getBadVocab() {
        return badVocab;
    }

    public void setBadVocab(Set<String> badVocab) {
        this.badVocab = badVocab;
    }

    public HashMap<String, Integer> getGoodEmbed() {
        return goodEmbed;
    }

    public void setGoodEmbed(HashMap<String, Integer> goodEmbed) {
        this.goodEmbed = goodEmbed;
    }

    public HashMap<String, Integer> getBadEmbed() {
        return badEmbed;
    }

    public void setBadEmbed(HashMap<String, Integer> badEmbed) {
        this.badEmbed = badEmbed;
    }

    public float[][] getGoodVectorMatrix() {
        return goodVectorMatrix;
    }

    public void setGoodVectorMatrix(float[][] goodVectorMatrix) {
        this.goodVectorMatrix = goodVectorMatrix;
    }

    public float[][] getBadVectorMatrix() {
        return badVectorMatrix;
    }

    public void setBadVectorMatrix(float[][] badVectorMatrix) {
        this.badVectorMatrix = badVectorMatrix;
    }

    public String getGoodData() {
        return goodData;
    }

    public void setGoodData(String goodData) {
        this.goodData = goodData;
    }

    public String getBadData() {
        return badData;
    }

    public void setBadData(String badData) {
        this.badData = badData;
    }

}
