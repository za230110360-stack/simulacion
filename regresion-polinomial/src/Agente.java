import java.util.Arrays;
import java.util.Locale;

public class Agente {

    private double[] coeficientes;
    private double promedioX;
    private double rangoX;
    private double[] valoresX;
    private double[] valoresY;
    private int gradoPolinomio;
    private boolean modeloEntrenado;
    private Metricas metricas;

    private static final double TOLERANCIA = 1e-12;
    private static final double RANGO_MINIMO = 1e-12;

    public Agente() {
        this.modeloEntrenado = false;
        this.gradoPolinomio = 0;
        this.coeficientes = null;
        this.metricas = null;
    }

    public void entrenar(double[] x, double[] y, int grado) {
        validarDatos(x, y, grado);

        this.valoresX = Arrays.copyOf(x, x.length);
        this.valoresY = Arrays.copyOf(y, y.length);
        this.gradoPolinomio = grado;

        calcularNormalizacion();

        double[][] matriz = construirMatrizDiseno();

        double[] solucion = resolverMinimosCuadrados(
                matriz, valoresY
        );

        this.coeficientes = solucion;
        this.modeloEntrenado = true;

        calcularMetricas();
    }

    private void validarDatos(double[] x, double[] y, int grado) {
        if (x == null || y == null) {
            throw new IllegalArgumentException(
                    "Los arreglos de entrada no pueden ser nulos."
            );
        }

        if (x.length != y.length) {
            throw new IllegalArgumentException(
                    "Los vectores X e Y deben tener la misma longitud."
            );
        }

        if (grado < 1) {
            throw new IllegalArgumentException(
                    "El grado del polinomio debe ser mayor o igual a 1."
            );
        }

        if (x.length < grado + 1) {
            throw new IllegalArgumentException(
                    "Cantidad de observaciones insuficiente para el grado indicado."
            );
        }

        for (int i = 0; i < x.length; i++) {
            if (!Double.isFinite(x[i])
                    || !Double.isFinite(y[i])) {
                throw new IllegalArgumentException(
                        "Se detectaron valores numericos no validos."
                );
            }
        }
    }

    private void calcularNormalizacion() {
        double acumulado = 0;

        for (double dato : valoresX) {
            acumulado += dato;
        }

        promedioX = acumulado / valoresX.length;

        double distanciaMaxima = 0;

        for (double dato : valoresX) {
            distanciaMaxima = Math.max(
                    distanciaMaxima,
                    Math.abs(dato - promedioX)
            );
        }

        if (distanciaMaxima < RANGO_MINIMO) {
            throw new IllegalArgumentException(
                    "Todos los valores de entrada X son identicos."
            );
        }

        rangoX = distanciaMaxima;
    }

    private double normalizar(double valor) {
        return (valor - promedioX) / rangoX;
    }

    private double[][] construirMatrizDiseno() {
        int filas = valoresX.length;
        int columnas = gradoPolinomio + 1;

        double[][] matriz = new double[filas][columnas];

        for (int i = 0; i < filas; i++) {
            double z = normalizar(valoresX[i]);
            double potencia = 1.0;

            for (int j = 0; j < columnas; j++) {
                matriz[i][j] = potencia;
                potencia *= z;
            }
        }

        return matriz;
    }

    private double[] resolverMinimosCuadrados(
            double[][] matrizOriginal,
            double[] vectorOriginal) {

        int filas = matrizOriginal.length;
        int columnas = matrizOriginal[0].length;

        if (filas < columnas) {
            throw new IllegalArgumentException(
                    "Sistema sin suficientes observaciones."
            );
        }

        double[][] matriz = new double[filas][columnas];

        double[] vector = Arrays.copyOf(
                vectorOriginal, vectorOriginal.length
        );

        for (int i = 0; i < filas; i++) {
            matriz[i] = Arrays.copyOf(
                    matrizOriginal[i], columnas
            );
        }

        for (int k = 0; k < columnas; k++) {
            double norma = 0;

            for (int i = k; i < filas; i++) {
                norma = Math.hypot(norma, matriz[i][k]);
            }

            if (norma < TOLERANCIA) {
                throw new ArithmeticException(
                        "Dependencia lineal detectada en la matriz."
                );
            }

            double alpha = matriz[k][k] >= 0
                    ? -norma : norma;

            double[] reflector = new double[filas - k];

            reflector[0] = matriz[k][k] - alpha;

            for (int i = k + 1; i < filas; i++) {
                reflector[i - k] = matriz[i][k];
            }

            double normaReflector = 0;

            for (double valor : reflector) {
                normaReflector += valor * valor;
            }

            if (normaReflector < TOLERANCIA) {
                throw new ArithmeticException(
                        "Error numerico en la factorizacion QR."
                );
            }

            for (int j = k; j < columnas; j++) {
                double producto = 0;

                for (int i = k; i < filas; i++) {
                    producto += reflector[i - k] * matriz[i][j];
                }

                double factor = 2.0 * producto / normaReflector;

                for (int i = k; i < filas; i++) {
                    matriz[i][j] -= factor * reflector[i - k];
                }
            }

            double productoVector = 0;

            for (int i = k; i < filas; i++) {
                productoVector += reflector[i - k] * vector[i];
            }

            double factorVector =
                    2.0 * productoVector / normaReflector;

            for (int i = k; i < filas; i++) {
                vector[i] -= factorVector * reflector[i - k];
            }

            matriz[k][k] = alpha;

            for (int i = k + 1; i < filas; i++) {
                matriz[i][k] = 0;
            }
        }

        double[] solucion = new double[columnas];

        for (int i = columnas - 1; i >= 0; i--) {
            double suma = vector[i];

            for (int j = i + 1; j < columnas; j++) {
                suma -= matriz[i][j] * solucion[j];
            }

            if (Math.abs(matriz[i][i]) < TOLERANCIA) {
                throw new ArithmeticException(
                        "Matriz singular encontrada."
                );
            }

            solucion[i] = suma / matriz[i][i];
        }

        return solucion;
    }

    public double predecir(double valorX) {
        verificarEntrenamiento();

        if (!Double.isFinite(valorX)) {
            throw new IllegalArgumentException(
                    "El valor de entrada X no es valido."
            );
        }

        double z = normalizar(valorX);
        double estimado = 0;
        double potencia = 1.0;

        for (double coef : coeficientes) {
            estimado += coef * potencia;
            potencia *= z;
        }

        return estimado;
    }

    public double[] predecirMultiples(double[] entradas) {
        verificarEntrenamiento();

        if (entradas == null) {
            throw new IllegalArgumentException(
                    "El arreglo de valores no puede ser nulo."
            );
        }

        double[] predicciones = new double[entradas.length];

        for (int i = 0; i < entradas.length; i++) {
            predicciones[i] = predecir(entradas[i]);
        }

        return predicciones;
    }

    private void calcularMetricas() {
        double sumaErroresAbs = 0;
        double sumaErroresCuad = 0;
        double promedioReal = 0;

        for (double valor : valoresY) {
            promedioReal += valor;
        }

        promedioReal /= valoresY.length;

        double sumaTotal = 0;

        for (int i = 0; i < valoresY.length; i++) {
            double prediccion = predecirInterno(valoresX[i]);
            double residuo = valoresY[i] - prediccion;

            sumaErroresAbs += Math.abs(residuo);
            sumaErroresCuad += residuo * residuo;

            double desviacion = valoresY[i] - promedioReal;
            sumaTotal += desviacion * desviacion;
        }

        double mae = sumaErroresAbs / valoresY.length;
        double mse = sumaErroresCuad / valoresY.length;
        double rmse = Math.sqrt(mse);

        double r2;

        if (sumaTotal < TOLERANCIA) {
            r2 = sumaErroresCuad < TOLERANCIA
                    ? 1.0 : Double.NaN;
        } else {
            r2 = 1.0 - sumaErroresCuad / sumaTotal;
        }

        metricas = new Metricas(mae, mse, rmse, r2);
    }

    private double predecirInterno(double valorX) {
        double z = normalizar(valorX);
        double estimado = 0;
        double potencia = 1;

        for (double coef : coeficientes) {
            estimado += coef * potencia;
            potencia *= z;
        }

        return estimado;
    }

    public Metricas obtenerMetricas() {
        verificarEntrenamiento();
        return metricas;
    }

    public String obtenerEcuacion() {
        verificarEntrenamiento();

        StringBuilder ecuacion = new StringBuilder();

        for (int i = 0; i < coeficientes.length; i++) {
            if (i > 0) {
                ecuacion.append(
                        coeficientes[i] >= 0 ? " + " : " - "
                );
            } else if (coeficientes[i] < 0) {
                ecuacion.append("-");
            }

            double magnitud = Math.abs(coeficientes[i]);

            ecuacion.append(
                    String.format(Locale.US, "%.6f", magnitud)
            );

            if (i == 1) {
                ecuacion.append("z");
            } else if (i > 1) {
                ecuacion.append("z^").append(i);
            }
        }

        ecuacion.append(
                "\nDonde z = (x - "
                        + String.format(Locale.US, "%.6f", promedioX)
                        + ") / "
                        + String.format(Locale.US, "%.6f", rangoX)
        );

        return ecuacion.toString();
    }

    public String generarReporte() {
        verificarEntrenamiento();

        StringBuilder reporte = new StringBuilder();

        reporte.append("\n");
        reporte.append("----------------------------------------\n");
        reporte.append("     RESUMEN DE EVALUACION DEL AGENTE   \n");
        reporte.append("----------------------------------------\n");

        reporte.append("Estado actual: MODELO ENTRENADO\n");
        reporte.append("Total de observaciones: ").append(valoresX.length).append("\n");
        reporte.append("Grado del polinomio: ").append(gradoPolinomio).append("\n");
        reporte.append("Numero de coeficientes: ")
                .append(coeficientes.length).append("\n");

        reporte.append("Media de X: ")
                .append(String.format(Locale.US, "%.6f", promedioX))
                .append("\n");

        reporte.append("Factor de escala X: ")
                .append(String.format(Locale.US, "%.6f", rangoX))
                .append("\n");

        reporte.append("\nECUACION POLINOMIAL AJUSTADA:\n");
        reporte.append(obtenerEcuacion());

        reporte.append("\n\nMETRICAS DE PRECISION:\n");

        reporte.append(String.format(
                Locale.US, "MAE  : %.8f%n", metricas.getMAE()
        ));

        reporte.append(String.format(
                Locale.US, "MSE  : %.8f%n", metricas.getMSE()
        ));

        reporte.append(String.format(
                Locale.US, "RMSE : %.8f%n", metricas.getRMSE()
        ));

        reporte.append(String.format(
                Locale.US, "R2   : %.8f%n", metricas.getR2()
        ));

        reporte.append("\n----------------------------------------\n");

        return reporte.toString();
    }

    private void verificarEntrenamiento() {
        if (!modeloEntrenado) {
            throw new IllegalStateException(
                    "El modelo del agente aun no ha sido entrenado."
            );
        }
    }

    public boolean estaEntrenado() {
        return modeloEntrenado;
    }

    public int obtenerGrado() {
        verificarEntrenamiento();
        return gradoPolinomio;
    }

    public double[] obtenerCoeficientes() {
        verificarEntrenamiento();

        return Arrays.copyOf(
                coeficientes, coeficientes.length
        );
    }

    public int obtenerCantidadDatos() {
        verificarEntrenamiento();
        return valoresX.length;
    }

    public static class Metricas {

        private final double mae;
        private final double mse;
        private final double rmse;
        private final double r2;

        public Metricas(
                double mae,
                double mse,
                double rmse,
                double r2) {

            this.mae = mae;
            this.mse = mse;
            this.rmse = rmse;
            this.r2 = r2;
        }

        public double getMAE() {
            return mae;
        }

        public double getMSE() {
            return mse;
        }

        public double getRMSE() {
            return rmse;
        }

        public double getR2() {
            return r2;
        }
    }
}