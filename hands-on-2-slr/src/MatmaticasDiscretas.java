public class MatmaticasDiscretas {
    public double sumX(double[] x) {
        double totalX = 0.0;
        for (int i = 0; i < x.length; i++) {
            totalX += x[i];
        }
        return totalX;
    }

    public double sumY(double[] y) {
        double totalY = 0.0;
        for (int i = 0; i < y.length; i++) {
            totalY += y[i];
        }
        return totalY;
    }
    public double sumSquaredX(double[] x) {
        double totalSquaredX = 0.0;
        for (int i = 0; i < x.length; i++) {
            totalSquaredX += (x[i] * x[i]);
        }
        return totalSquaredX;
    }
    public double sumXY(double[] x, double[] y) {
        double totalXY = 0.0;
        for (int i = 0; i < x.length; i++) {
            totalXY += (x[i] * y[i]);
        }
        return totalXY;
    }
}
