public class GRULayer {
    private final GRUCell cell;
    private final int hiddenSize;

    public GRULayer(int inputSize, int hiddenSize) {
        this.cell = new GRUCell(inputSize, hiddenSize);
        this.hiddenSize = hiddenSize;
    }

    /**
     * Processes an entire sequence of input vectors through the GRU.
     * @param inputSequence [sequenceLength][inputSize] — embedded token vectors
     * @return [sequenceLength][hiddenSize] — one hidden state per input token
     */
    public float[][] forward(float[][] inputSequence) {
        int sequenceLength = inputSequence.length;
        float[][] hiddenStates = new float[sequenceLength][hiddenSize];

        float[] previousHiddenState = new float[hiddenSize]; // Start with zero state

        for (int t = 0; t < sequenceLength; t++) {
            float[] currentInput = inputSequence[t];
            float[] currentHidden = cell.forward(currentInput, previousHiddenState);
            hiddenStates[t] = currentHidden;
            previousHiddenState = currentHidden; // update for next timestep
        }

        return hiddenStates;
    }
}


