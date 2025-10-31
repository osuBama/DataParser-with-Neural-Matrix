public class EmailDetectorModel {
    private final GRULayer gruLayer;
    private final TokenClassifier tokenClassifier;

    public EmailDetectorModel(int inputSize, int hiddenSize) {
        this.gruLayer = new GRULayer(inputSize, hiddenSize);
        this.tokenClassifier = new TokenClassifier(hiddenSize);
    }

    /**
     * Predicts which tokens in the sequence are part of an email.
     * @param embeddedTokens [sequenceLength][inputSize] — vectorized tokens
     * @return [sequenceLength] — 0 or 1 for each token
     */
    public int[] predict(float[][] embeddedTokens) {
        float[][] hiddenStates = gruLayer.forward(embeddedTokens);
        float[] probabilities = tokenClassifier.classify(hiddenStates);

        int[] predictions = new int[probabilities.length];
        for (int i = 0; i < probabilities.length; i++) {
            predictions[i] = probabilities[i] > 0.5f ? 1 : 0;
        }

        return predictions;
    }

    /**
     * You can call this if you want the raw sigmoid probabilities instead of binary output.
     */
    public float[] predictProbabilities(float[][] embeddedTokens) {
        float[][] hiddenStates = gruLayer.forward(embeddedTokens);
        return tokenClassifier.classify(hiddenStates);
    }
}
