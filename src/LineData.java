public class LineData {

    private int from;
    private int to;
    private int[] xs;
    private int[] ys;

    public LineData() {
    }

    public LineData(int from, int to, int[] xs, int[] ys) {
        this.from = from;
        this.to = to;
        this.xs = xs;
        this.ys = ys;
    }

    public int getFrom() {
        return from;
    }

    public void setFrom(int from) {
        this.from = from;
    }

    public int getTo() {
        return to;
    }

    public void setTo(int to) {
        this.to = to;
    }

    public int[] getXs() {
        return xs;
    }

    public void setXs(int[] xs) {
        this.xs = xs;
    }

    public int[] getYs() {
        return ys;
    }

    public void setYs(int[] ys) {
        this.ys = ys;
    }
}
