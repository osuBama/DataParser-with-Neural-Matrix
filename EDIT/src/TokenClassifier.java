import java.util.Random;

public class TokenClassifier {
    private final int hiddenSize;
    private final float[] outputWeights; // [hiddenSize]
    private float outputBias;
    private final Random random = new Random();

    public TokenClassifier(int hiddenSize) {
        this.hiddenSize = hiddenSize;
        this.outputWeights = new float[hiddenSize];
        for (int i = 0; i < hiddenSize; i++) {
            outputWeights[i] = (float)(random.nextGaussian() * 0.1);
        }
        this.outputBias = (float)(random.nextGaussian() * 0.1);
    }

    /**
     * Applies a sigmoid classifier to each hidden state.
     * @param hiddenStates [sequenceLength][hiddenSize]
     * @return [sequenceLength] — one sigmoid probability per token
     */
    public float[] classify(float[][] hiddenStates) {
        int sequenceLength = hiddenStates.length;
        float[] predictions = new float[sequenceLength];

        for (int t = 0; t < sequenceLength; t++) {
            predictions[t] = sigmoid(dot(hiddenStates[t], outputWeights) + outputBias);
        }

        return predictions;
    }

    private float dot(float[] a, float[] b) {
        float sum = 0f;
        for (int i = 0; i < a.length; i++) {
            sum += a[i] * b[i];
        }
        return sum;
    }

    private float sigmoid(float x) {
        return (float)(1.0 / (1.0 + Math.exp(-x)));
    }
}
