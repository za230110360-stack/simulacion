public class SLR {
    private double pendiente;//Beta 1
    private double interseccion;//Beta 0

    //constructor que calcula automaticamente los parametros usando el Dataset y MatematicasDSiscretas
    public SLR(DataSet data, MatmaticasDiscretas dm) {
        double[] x = data.getX();
        double[] y = data.getY();
        int n = x.length;

        double sumX = dm.sumX(x);
        double sumY = dm.sumY(y);
        double sumXY = dm.sumXY(x, y);
        double sumX2 = dm.sumSquaredX(x);

        //Claculo de la pendiente(Beta1)
        double numeradorB1 = (n * sumXY) - (sumX * sumY);
        double denominadorB1 = (n * sumX2) - (sumX * sumX);
        this.pendiente = numeradorB1 / denominadorB1;

        //Calculo de la interseccio (Beta 0)
        this.interseccion = (sumY - (this.pendiente * sumX)) / n;
    }

        //metodos getters para consultar los calculos
        public double getPendiente(){
            return this.pendiente;
        }
        public double getInterseccion() {
            return this.interseccion;
        }
        //metodo para predecir un valor de Y dado un nueo X
        public double toPredict(double x) {
            return (this.pendiente * x) + this.interseccion;
        }
    }

