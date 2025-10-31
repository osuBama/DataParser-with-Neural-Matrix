import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

public class main {
    public static void main(String[] args) {

        WordTokenizer wt = new WordTokenizer();

        String goodFilepath = wt.getGoodData();
        String badFilepath = wt.getBadData();

        HashMap<String, Integer> badDataEmbedder = new HashMap<>();
        HashMap<String, Integer> goodDataEmbedder = new HashMap<>();

        wt.populateVocab(goodFilepath, goodDataEmbedder);
        wt.populateVocab(badFilepath, badDataEmbedder);





        //wt.printMatrix(wt.populateVocab(filepath, embedder));





    }
}