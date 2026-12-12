public class DataSet {
    private double[] X;//Publicidad
    private double[] Y;//Ventas

    public DataSet(){
        //Datos del caso Benetton
        this.X = new double[]{43.60, 50.44, 59.01, 66.30, 82.36, 92.15, 100.51, 110.06, 111.51};
        this.Y = new double[]{1261.08, 1475.28, 1657.52, 2059.05, 2303.76, 2512.64, 2751.46, 2787.67, 2939.13};
    }

    public double[] getX() {
        return this.X;
    }
    public double[] getY() {
        return this.Y;
    }
}
