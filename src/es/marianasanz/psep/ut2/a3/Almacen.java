package es.marianasanz.psep.ut2.a3;

import java.util.ArrayDeque;

/** El recurso compartido: elige y justifica cómo proteger su estado. */
public class Almacen {
    private final ArrayDeque<Integer> pedidos = new ArrayDeque<>();
    private final int capacidad;
    private boolean cerrado = false;
    private int depositados = 0;
    private int retirados = 0;
    private int maximo = 0;

    public Almacen(int capacidad) {
        if (capacidad < 1) {
            throw new IllegalArgumentException("La capacidad debe ser positiva");
        }
        this.capacidad = capacidad;
    }

    // TODO 1. Esperar espacio y depositar el ID sin superar la capacidad.
    public synchronized void depositar(int id) throws InterruptedException {
        while (pedidos.size() >= capacidad && !cerrado) {
            wait();
        }

        if (cerrado){
            throw new IllegalStateException("El almacen esta cerrado");
        }
        pedidos.addLast(id);
        depositados++;
        maximo = Math.max(maximo, pedidos.size());

        System.out.println("Se ha depositoado el pedido" + id);
        notifyAll();
    }

    // TODO 2. Esperar un pedido o devolver null si está cerrado y vacío.
    public synchronized Integer recoger() throws InterruptedException {
        while (pedidos.isEmpty() && !cerrado) {
            wait();
        }

        if (pedidos.isEmpty()) {
            return null;
        }

        Integer pedido = pedidos.removeFirst();
        retirados++;

        System.out.println("Pedido retirado: " + pedido);

        notifyAll();

        return pedido;



//        if (!cerrado || depositados == 0) {
//            wait();
//            if (cerrado && depositados == 0) {
//                return null;
//            }
//            if (pedidos.size() == 1) {
//                retirados++;
//                System.out.println("Pedido retirado");
//                notifyAll();
//            }
//        }
//        return null;
    }

    // TODO 3. Cerrar la recepción y permitir que los demás comprueben el cierre.
    public synchronized void cerrar() {
        cerrado = true;

        System.out.println("No se aceptaran mas pedidos");

        notifyAll();
    }

    // Proporcionados: main los consulta solo DESPUÉS de todos los join().
    public int getDepositados() { return depositados; }
    public int getRetirados() { return retirados; }
    public int getPendientes() { return pedidos.size(); }
    public int getMaximo() { return maximo; }
}
