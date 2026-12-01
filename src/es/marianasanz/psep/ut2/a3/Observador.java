package es.marianasanz.psep.ut2.a3;

/**
 * Instrumentación proporcionada para situar la prueba de cancelación.
 * No implementa la coordinación del almacén ni hay que modificarla.
 */
public final class Observador {
    private Observador() { }

    public static void esperarEstado(Thread hilo, Thread.State esperado)
            throws InterruptedException {
        long limite = System.nanoTime() + 5_000_000_000L;
        while (true) {
            Thread.State observado = hilo.getState();
            if (observado == esperado) {
                System.out.printf("Prueba: %s observado en %s.%n", hilo.getName(), observado);
                return;
            }
            if (!hilo.isAlive() || System.nanoTime() >= limite) {
                throw new IllegalStateException("No se observó " + esperado
                        + " en " + hilo.getName() + ". Último estado: " + observado);
            }
            Thread.sleep(2);
        }
    }
}
