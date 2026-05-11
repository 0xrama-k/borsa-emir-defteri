package util;

public class BenchmarkResult {
    private final int datasetSize;
    private final String operation;
    private final long optimizedAverageNs;
    private final long naiveAverageNs;

    public BenchmarkResult(int datasetSize, String operation, long optimizedAverageNs, long naiveAverageNs) {
        this.datasetSize = datasetSize;
        this.operation = operation;
        this.optimizedAverageNs = optimizedAverageNs;
        this.naiveAverageNs = naiveAverageNs;
    }

    public int getDatasetSize() {
        return datasetSize;
    }

    public String getOperation() {
        return operation;
    }

    public long getOptimizedAverageNs() {
        return optimizedAverageNs;
    }

    public long getNaiveAverageNs() {
        return naiveAverageNs;
    }
}
