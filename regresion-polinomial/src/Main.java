import java.util.Scanner;
import java.util.Locale;

public class Main {

    private static final Scanner lector =
            new Scanner(System.in).useLocale(Locale.US);

    private static Agente agente;

    private static boolean ejecutando = true;

    private static final String SEPARADOR =
            "------------------------------------------------------";

    public static void main(String[] args) {
        inicializarSistema();
        mostrarBienvenida();

        while (ejecutando) {
            mostrarMenuPrincipal();

            int seleccion = leerEntero(
                    "Elija una opcion del menu: ", 0, 6
            );

            procesarOpcion(seleccion);
        }

        finalizarSistema();
    }

    private static void inicializarSistema() {
        agente = new Agente();
    }

    private static void mostrarBienvenida() {
        limpiarPantalla();

        System.out.println(SEPARADOR);
        System.out.println(" MODULO DE ANALISIS PREDICTIVO");
        System.out.println(" AGENTE DE REGRESION POLINOMIAL");
        System.out.println(SEPARADOR);

        System.out.println(
                "Entorno de modelado matematico en Java"
        );

        System.out.println(
                "Metodo de ajuste: Minimos cuadrados (Factorizacion QR)"
        );

        System.out.println(
                "Metricas soportadas: MAE | MSE | RMSE | R2"
        );

        System.out.println(SEPARADOR);
        System.out.println("Cargando modulos del sistema...");
        System.out.println("Nucleo de calculo: LISTO");
        System.out.println("Consola interactiva: LISTA");
        System.out.println("Agente predictor: LISTO");
        System.out.println("Sistema en linea y listo para operar.");
    }

    private static void mostrarMenuPrincipal() {
        System.out.println("\n\n" + SEPARADOR);
        System.out.println(" OPCIONES DISPONIBLES");
        System.out.println(SEPARADOR);

        System.out.println("1. Correr demostracion precargada");
        System.out.println("2. Entrenar modelo con datos propios");
        System.out.println("3. Calcular prediccion individual");
        System.out.println("4. Calcular predicciones en lote");
        System.out.println("5. Ver reporte completo del modelo");
        System.out.println("6. Ver especificaciones del agente");
        System.out.println("0. Finalizar ejecucion");

        System.out.println(SEPARADOR);

        System.out.println(
                "Estado del agente: "
                        + (agente.estaEntrenado()
                        ? "ENTRENADO Y LISTO"
                        : "SIN ENTRENAR")
        );

        System.out.println(SEPARADOR);
    }

    private static void procesarOpcion(int seleccion) {
        switch (seleccion) {
            case 1:
                ejecutarDemostracion();
                break;

            case 2:
                ejecutarEntrenamientoPersonalizado();
                break;

            case 3:
                ejecutarPrediccionIndividual();
                break;

            case 4:
                ejecutarPrediccionesMultiples();
                break;

            case 5:
                mostrarReporte();
                break;

            case 6:
                mostrarInformacionAgente();
                break;

            case 0:
                ejecutando = false;
                break;

            default:
                System.out.println("Seleccion no reconocida.");
        }
    }

    private static void ejecutarDemostracion() {
        mostrarEncabezado("EJECUCION DE PRUEBA RAPIDA");

        double[] datosX = {1, 2, 3, 4, 5, 6, 7};

        double[] datosY = {
                4.2, 7.9, 12.1, 18.2,
                26.1, 35.8, 48.2
        };

        int grado = 2;

        System.out.println(
                "\nDatos de muestra para entrenamiento:"
        );

        mostrarTablaDatos(datosX, datosY);

        System.out.println("\nParametros de configuracion:");
        System.out.println("Modelo: Regresion polinomial");
        System.out.println("Grado seleccionado: " + grado);
        System.out.println("Total de puntos: " + datosX.length);
        System.out.println("\nAjustando modelo...");

        try {
            agente.entrenar(datosX, datosY, grado);

            System.out.println(
                    "\nAjuste del modelo finalizado con exito."
            );

            System.out.println("\nEcuacion resultante:");
            System.out.println(agente.obtenerEcuacion());

            mostrarMetricas();

            double valorPrueba = 8;
            double prediccion = agente.predecir(valorPrueba);

            System.out.println("\nEjemplo de estimacion:");

            System.out.printf(
                    Locale.US,
                    "Valor X evaluado: %.4f%n", valorPrueba
            );

            System.out.printf(
                    Locale.US,
                    "Valor Y estimado: %.6f%n", prediccion
            );

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    private static void ejecutarEntrenamientoPersonalizado() {
        mostrarEncabezado("ENTRENAMIENTO CON DATOS PERSONALIZADOS");

        System.out.println(
                "\nIngrese los pares de datos para ajustar el polinomio."
        );

        int totalDatos = leerEntero(
                "Numero de observaciones a registrar: ", 2, 10000
        );

        double[] datosX = new double[totalDatos];
        double[] datosY = new double[totalDatos];

        System.out.println("\nREGISTRO DE PARES ORDENADOS");
        System.out.println(SEPARADOR);

        for (int i = 0; i < totalDatos; i++) {
            System.out.println("\nPar #" + (i + 1));

            datosX[i] = leerDouble("Ingrese X: ");
            datosY[i] = leerDouble("Ingrese Y: ");
        }

        System.out.println("\nObservaciones registradas correctamente.");

        mostrarTablaDatos(datosX, datosY);

        int grado = leerEntero(
                "\nGrado polinomial deseado: ", 1, totalDatos - 1
        );

        System.out.println("\nResumen de parametros:");
        System.out.println("Puntos registrados: " + totalDatos);
        System.out.println("Grado del ajuste: " + grado);
        System.out.println("Solucionador: Minimos cuadrados QR");
        System.out.println("\nCalculando coeficientes...");

        try {
            agente.entrenar(datosX, datosY, grado);

            System.out.println(
                    "\nENTRENAMIENTO COMPLETADO CON EXITO"
            );

            System.out.println("\nEcuacion calculada:");
            System.out.println(agente.obtenerEcuacion());

            mostrarMetricas();

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    private static void ejecutarPrediccionIndividual() {
        mostrarEncabezado("ESTIMACION DE VALOR INDIVIDUAL");

        if (!verificarModelo()) {
            return;
        }

        double entradaX = leerDouble("Digite el valor de X a predecir: ");

        try {
            double estimado = agente.predecir(entradaX);

            System.out.println("\nRESULTADO OBTENIDO");
            System.out.println(SEPARADOR);

            System.out.printf(
                    Locale.US,
                    "Entrada X : %.6f%n", entradaX
            );

            System.out.printf(
                    Locale.US,
                    "Salida Y  : %.6f%n", estimado
            );

            System.out.println(SEPARADOR);

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    private static void ejecutarPrediccionesMultiples() {
        mostrarEncabezado("ESTIMACION DE MULTIPLES VALORES");

        if (!verificarModelo()) {
            return;
        }

        int totalValores = leerEntero(
                "Cuantos valores desea predecir: ",
                1, 10000
        );

        double[] entradas = new double[totalValores];

        System.out.println("\nINGRESO DE VALORES X");

        for (int i = 0; i < totalValores; i++) {
            entradas[i] = leerDouble(
                    "Dato X #" + (i + 1) + ": "
            );
        }

        try {
            double[] predicciones =
                    agente.predecirMultiples(entradas);

            System.out.println("\nRESULTADOS DE ESTIMACION");
            System.out.println(SEPARADOR);

            System.out.printf(
                    "%-15s %-20s%n",
                    "ENTRADA X", "ESTIMACION Y"
            );

            System.out.println(SEPARADOR);

            for (int i = 0; i < totalValores; i++) {
                System.out.printf(
                        Locale.US,
                        "%-15.4f %-20.6f%n",
                        entradas[i], predicciones[i]
                );
            }

            System.out.println(SEPARADOR);

        } catch (Exception e) {
            mostrarError(e);
        }
    }

    private static void mostrarReporte() {
        mostrarEncabezado("REPORTE DETALLADO DEL MODELO");

        if (!verificarModelo()) {
            return;
        }

        try {
            System.out.println(agente.generarReporte());
        } catch (Exception e) {
            mostrarError(e);
        }
    }

    private static void mostrarMetricas() {
        if (!agente.estaEntrenado()) {
            return;
        }

        Agente.Metricas m =
                agente.obtenerMetricas();

        System.out.println("\nMETRICAS DE AJUSTE");
        System.out.println(SEPARADOR);

        System.out.printf(
                Locale.US, "MAE  : %.8f%n", m.getMAE()
        );

        System.out.printf(
                Locale.US, "MSE  : %.8f%n", m.getMSE()
        );

        System.out.printf(
                Locale.US, "RMSE : %.8f%n", m.getRMSE()
        );

        System.out.printf(
                Locale.US, "R2   : %.8f%n", m.getR2()
        );

        System.out.println(SEPARADOR);
    }

    private static void mostrarInformacionAgente() {
        mostrarEncabezado("FICHA TECNICA DEL AGENTE");

        System.out.println(
                "\nIdentificador: Agente de Regresion Polinomial"
        );

        System.out.println(
                "Diseno: Orientado a objetos"
        );

        System.out.println("Lenguaje: Java");
        System.out.println("Paradigma: Aprendizaje supervisado");
        System.out.println("Tecnica: Regresion polinomial");
        System.out.println("Criterio de ajuste: Minimos cuadrados");
        System.out.println("Metodo numerico: Factorizacion QR");
        System.out.println("Preprocesamiento: Normalizacion de X");
        System.out.println("Metricas: MAE, MSE, RMSE y R2");
        System.out.println("Modo de consulta: Individual y por lote");

        System.out.println("\nESTADO ACTUAL");
        System.out.println(SEPARADOR);

        if (agente.estaEntrenado()) {
            System.out.println("Condicion: ENTRENADO");

            System.out.println(
                    "Grado activo: " + agente.obtenerGrado()
            );

            System.out.println(
                    "Observaciones procesadas: "
                            + agente.obtenerCantidadDatos()
            );

        } else {
            System.out.println("Condicion: PENDIENTE DE ENTRENAMIENTO");
        }

        System.out.println(SEPARADOR);
    }

    private static void mostrarTablaDatos(
            double[] x, double[] y) {

        System.out.println(SEPARADOR);

        System.out.printf(
                "%-12s %-15s %-15s%n",
                "INDICE", "DATO X", "DATO Y"
        );

        System.out.println(SEPARADOR);

        for (int i = 0; i < x.length; i++) {
            System.out.printf(
                    Locale.US,
                    "%-12d %-15.4f %-15.4f%n",
                    i + 1, x[i], y[i]
            );
        }

        System.out.println(SEPARADOR);
    }

    private static boolean verificarModelo() {
        if (!agente.estaEntrenado()) {
            System.out.println(
                    "\nAVISO: AUN NO HAY UN MODELO ENTRENADO."
            );

            System.out.println(
                    "Seleccione la opcion 1 o 2 para entrenar primero."
            );

            return false;
        }

        return true;
    }

    private static int leerEntero(
            String mensaje, int minimo, int maximo) {

        while (true) {
            System.out.print(mensaje);

            String texto = lector.nextLine().trim();

            try {
                int numero = Integer.parseInt(texto);

                if (numero < minimo || numero > maximo) {
                    System.out.println(
                            "El valor debe estar entre "
                                    + minimo + " y " + maximo + "."
                    );

                    continue;
                }

                return numero;

            } catch (NumberFormatException e) {
                System.out.println(
                        "Formato incorrecto. Ingrese un numero entero."
                );
            }
        }
    }

    private static double leerDouble(String mensaje) {
        while (true) {
            System.out.print(mensaje);

            String texto = lector.nextLine().trim();

            try {
                double numero = Double.parseDouble(texto);

                if (!Double.isFinite(numero)) {
                    System.out.println(
                            "Debe ingresar un numero real valido."
                    );

                    continue;
                }

                return numero;

            } catch (NumberFormatException e) {
                System.out.println(
                        "Formato incorrecto. Intente de nuevo."
                );
            }
        }
    }

    private static void mostrarEncabezado(String titulo) {
        System.out.println("\n\n" + SEPARADOR);
        System.out.println(" " + titulo);
        System.out.println(SEPARADOR);
    }

    private static void mostrarError(Exception e) {
        System.out.println("\nSE PRODUJO UN ERROR EN LA OPERACION");
        System.out.println(SEPARADOR);

        System.out.println(
                "Excepcion: " + e.getClass().getSimpleName()
        );

        System.out.println(
                "Detalle: " + e.getMessage()
        );

        System.out.println(SEPARADOR);
    }

    private static void limpiarPantalla() {
        for (int i = 0; i < 2; i++) {
            System.out.println();
        }
    }

    private static void finalizarSistema() {
        System.out.println("\n\n" + SEPARADOR);
        System.out.println("FINALIZANDO MODULO PREDICTIVO");
        System.out.println(SEPARADOR);
        System.out.println("Sesion terminada correctamente.");
        System.out.println("Hasta luego.");
        lector.close();
    }
}