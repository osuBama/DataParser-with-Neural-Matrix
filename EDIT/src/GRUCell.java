import java.util.Random;

public class GRUCell {
    int inputSize;
    int hiddenSize;
    Random random = new Random();

    // Update gate parameters
    float[][] updateGateInputWeights;
    float[][] updateGateRecurrentWeights;
    float[] updateGateBias;

    // Reset gate parameters
    float[][] resetGateInputWeights;
    float[][] resetGateRecurrentWeights;
    float[] resetGateBias;

    // Candidate hidden state parameters
    float[][] candidateInputWeights;
    float[][] candidateRecurrentWeights;
    float[] candidateBias;

    public GRUCell(int inputSize, int hiddenSize) {
        this.inputSize = inputSize;
        this.hiddenSize = hiddenSize;

        updateGateInputWeights = initializeMatrix(hiddenSize, inputSize);
        updateGateRecurrentWeights = initializeMatrix(hiddenSize, hiddenSize);
        updateGateBias = new float[hiddenSize];

        resetGateInputWeights = initializeMatrix(hiddenSize, inputSize);
        resetGateRecurrentWeights = initializeMatrix(hiddenSize, hiddenSize);
        resetGateBias = new float[hiddenSize];

        candidateInputWeights = initializeMatrix(hiddenSize, inputSize);
        candidateRecurrentWeights = initializeMatrix(hiddenSize, hiddenSize);
        candidateBias = new float[hiddenSize];
    }

    public float[] forward(float[] inputVector, float[] previousHiddenState) {
        float[] updateGate = applySigmoid(addVectors(
                multiplyMatrixVector(updateGateInputWeights, inputVector),
                multiplyMatrixVector(updateGateRecurrentWeights, previousHiddenState),
                updateGateBias
        ));

        float[] resetGate = applySigmoid(addVectors(
                multiplyMatrixVector(resetGateInputWeights, inputVector),
                multiplyMatrixVector(resetGateRecurrentWeights, previousHiddenState),
                resetGateBias
        ));

        float[] resetApplied = multiplyElementWise(resetGate, previousHiddenState);

        float[] candidateHiddenState = applyTanh(addVectors(
                multiplyMatrixVector(candidateInputWeights, inputVector),
                multiplyMatrixVector(candidateRecurrentWeights, resetApplied),
                candidateBias
        ));

        float[] oneMinusUpdateGate = subtractFromOnes(updateGate);

        float[] retainedPrevious = multiplyElementWise(oneMinusUpdateGate, previousHiddenState);
        float[] addedCandidate = multiplyElementWise(updateGate, candidateHiddenState);

        return addVectors(retainedPrevious, addedCandidate); // new hidden state
    }

    //Utility:

    private float[][] initializeMatrix(int rows, int cols) {
        float[][] matrix = new float[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                matrix[i][j] = (float) (random.nextGaussian() * 0.1); // small random values
            }
        }
        return matrix;
    }

    private float[] multiplyMatrixVector(float[][] matrix, float[] vector) {
        float[] result = new float[matrix.length];
        for (int row = 0; row < matrix.length; row++) {
            float sum = 0f;
            for (int col = 0; col < vector.length; col++) {
                sum += matrix[row][col] * vector[col];
            }
            result[row] = sum;
        }
        return result;
    }

    private float[] addVectors(float[] a, float[] b, float[] bias) {
        float[] result = new float[a.length];
        for (int i = 0; i < a.length; i++) {
            result[i] = a[i] + b[i] + bias[i];
        }
        return result;
    }

    private float[] addVectors(float[] a, float[] b) {
        float[] result = new float[a.length];
        for (int i = 0; i < a.length; i++) {
            result[i] = a[i] + b[i];
        }
        return result;
    }

    private float[] multiplyElementWise(float[] a, float[] b) {
        float[] result = new float[a.length];
        for (int i = 0; i < a.length; i++) {
            result[i] = a[i] * b[i];
        }
        return result;
    }

    private float[] subtractFromOnes(float[] gate) {
        float[] result = new float[gate.length];
        for (int i = 0; i < gate.length; i++) {
            result[i] = 1.0f - gate[i];
        }
        return result;
    }

    private float[] applySigmoid(float[] input) {
        float[] result = new float[input.length];
        for (int i = 0; i < input.length; i++) {
            result[i] = (float) (1.0 / (1.0 + Math.exp(-input[i])));
        }
        return result;
    }

    private float[] applyTanh(float[] input) {
        float[] result = new float[input.length];
        for (int i = 0; i < input.length; i++) {
            result[i] = (float) Math.tanh(input[i]);
        }
        return result;
    }
}