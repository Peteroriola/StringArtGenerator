public class StringArtCandidate {

    private LineData line;
    private double score;

    public StringArtCandidate() {
    }

    public StringArtCandidate(LineData line, double score) {
        this.line = line;
        this.score = score;
    }

    public LineData getLine() {
        return line;
    }

    public void setLine(LineData line) {
        this.line = line;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }
}
