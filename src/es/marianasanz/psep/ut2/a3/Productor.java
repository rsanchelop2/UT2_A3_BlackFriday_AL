package es.marianasanz.psep.ut2.a3;

/** Proporcionado: genera IDs únicos y realiza el cierre incluso si se interrumpe. */
public class Productor implements Runnable {
    private final Almacen almacen;
    private final int cantidad;
    private final long pausa;

    public Productor(Almacen almacen, int cantidad, long pausa) {
        this.almacen = almacen;
        this.cantidad = cantidad;
        this.pausa = pausa;
    }

    @Override
    public void run() {
        try {
            for (int id = 1; id <= cantidad; id++) {
                Thread.sleep(pausa); // Preparar el pedido, fuera del monitor del almacén.
                almacen.depositar(id);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            almacen.cerrar();
        }
    }
}
