public class Main {
    public static void main(String[] args) {

        DataSet data = new DataSet();
        MatmaticasDiscretas dm = new MatmaticasDiscretas();
        SLR slr = new SLR(data, dm);

        System.out.println("=== CASO BENETTON - REGRESION LINEAL SIMPLE ===");
        System.out.println("Suma de X X (Publicidad): " + dm.sumX(data.getX()));
        System.out.println("Suma de Y (Ventas): " + dm.sumY(data.getY()));
        System.out.println("Sum de cuadrados de X: " + dm.sumSquaredX(data.getX()));
        System.out.println("Suma de  XY: " + dm.sumXY(data.getX(), data.getY()));

        System.out.println("\n--- PARAMETROS OPTIMOS ---");
        System.out.println("Beta 0 (Interseccion): " + slr.getInterseccion());
        System.out.println("Beta 1 (Pendiente): " + slr.getPendiente());

    }
}