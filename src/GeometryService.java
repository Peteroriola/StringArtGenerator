import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class GeometryService {

    public List<Nail> createCircularNails(int size, int nailCount, double radiusFactor) {
        List<Nail> nails = new ArrayList<>();
        double centerX = size / 2.0;
        double centerY = size / 2.0;
        double radius = size * radiusFactor;

        for (int index = 0; index < nailCount; index++) {
            double theta = 2.0 * Math.PI * index / nailCount;
            int x = (int) Math.round(centerX + radius * Math.cos(theta));
            int y = (int) Math.round(centerY + radius * Math.sin(theta));
            nails.add(new Nail(x, y));
        }

        return nails;
    }

    public LineData rasterizeLine(int from, int to, List<Nail> nails) {
        Nail start = nails.get(from);
        Nail end = nails.get(to);
        List<Point> points = bresenhamLine(start.getX(), start.getY(), end.getX(), end.getY());

        int[] xs = new int[points.size()];
        int[] ys = new int[points.size()];
        for (int index = 0; index < points.size(); index++) {
            xs[index] = points.get(index).x;
            ys[index] = points.get(index).y;
        }

        return new LineData(from, to, xs, ys);
    }

    public int circularDistance(int first, int second, int total) {
        int distance = Math.abs(first - second);
        return Math.min(distance, total - distance);
    }

    private List<Point> bresenhamLine(int x0, int y0, int x1, int y1) {
        List<Point> points = new ArrayList<>();
        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx - dy;

        while (true) {
            points.add(new Point(x0, y0));
            if (x0 == x1 && y0 == y1) {
                break;
            }

            int e2 = 2 * err;
            if (e2 > -dy) {
                err -= dy;
                x0 += sx;
            }
            if (e2 < dx) {
                err += dx;
                y0 += sy;
            }
        }

        return points;
    }
}
