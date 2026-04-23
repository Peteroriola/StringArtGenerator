public class StringArtConfig {

    private int canvasSize = 800;
    private int nailCount = 240;
    private int threadsToDraw = 3500;
    private double threadDarkness = 0.16;
    private int minNailDistance = 12;
    private int maxLineRepeat = 2;
    private boolean drawNails = true;
    private boolean continuousThread = true;
    private double nailRadiusFactor = 0.46;
    private double minUsefulScore = 0.002;

    public int getCanvasSize() {
        return canvasSize;
    }

    public void setCanvasSize(int canvasSize) {
        this.canvasSize = canvasSize;
    }

    public int getNailCount() {
        return nailCount;
    }

    public void setNailCount(int nailCount) {
        this.nailCount = nailCount;
    }

    public int getThreadsToDraw() {
        return threadsToDraw;
    }

    public void setThreadsToDraw(int threadsToDraw) {
        this.threadsToDraw = threadsToDraw;
    }

    public double getThreadDarkness() {
        return threadDarkness;
    }

    public void setThreadDarkness(double threadDarkness) {
        this.threadDarkness = threadDarkness;
    }

    public int getMinNailDistance() {
        return minNailDistance;
    }

    public void setMinNailDistance(int minNailDistance) {
        this.minNailDistance = minNailDistance;
    }

    public int getMaxLineRepeat() {
        return maxLineRepeat;
    }

    public void setMaxLineRepeat(int maxLineRepeat) {
        this.maxLineRepeat = maxLineRepeat;
    }

    public boolean isDrawNails() {
        return drawNails;
    }

    public void setDrawNails(boolean drawNails) {
        this.drawNails = drawNails;
    }

    public boolean isContinuousThread() {
        return continuousThread;
    }

    public void setContinuousThread(boolean continuousThread) {
        this.continuousThread = continuousThread;
    }

    public double getNailRadiusFactor() {
        return nailRadiusFactor;
    }

    public void setNailRadiusFactor(double nailRadiusFactor) {
        this.nailRadiusFactor = nailRadiusFactor;
    }

    public double getMinUsefulScore() {
        return minUsefulScore;
    }

    public void setMinUsefulScore(double minUsefulScore) {
        this.minUsefulScore = minUsefulScore;
    }
}
