package es.marianasanz.psep.ut2.a3;

import java.util.ArrayList;
import java.util.List;

public class Repartidor implements Runnable {
    private final Almacen almacen;
    private final long pausa;
    private final List<Integer> recogidos = new ArrayList<>();
    private boolean cancelado = false;

    public Repartidor(Almacen almacen, long pausa) {
        this.almacen = almacen;
        this.pausa = pausa;
    }

    // Consultados por main después de terminar este trabajador.
    public List<Integer> getRecogidos() { return List.copyOf(recogidos); }
    public boolean isCancelado() { return cancelado; }

    // TODO 4. Recoger y registrar IDs hasta el cierre; atender la interrupción.
    @Override
    public void run() {
        try {
            Integer IdPedido;
            while ((IdPedido = almacen.recoger()) != null) {
                recogidos.add(IdPedido);
                Thread.sleep(pausa);
            }
        } catch (InterruptedException e) {
            cancelado = true;
            Thread.currentThread().interrupt();
        }
    }
}
