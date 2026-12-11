package es.marianasanz.psep.ut2.a3;

import java.util.HashSet;
import java.util.Set;

public class AppPedidos {
    public static void main(String[] args) throws InterruptedException {
        int cantidad = args.length > 0 ? Integer.parseInt(args[0]) : 24;
        String modo = args.length > 1 ? args[1] : "normal";
        if (cantidad < 0 || !(modo.equals("normal") || modo.equals("rapido")
                || modo.equals("cancelar"))) {
            throw new IllegalArgumentException(
                    "Uso: AppPedidos [cantidad >= 0] [normal|rapido|cancelar]");
        }

        Almacen almacen = new Almacen(3);
        Repartidor[] tareas = {
                new Repartidor(almacen, 350),
                new Repartidor(almacen, 350),
                new Repartidor(almacen, 350)
        };
        Thread[] hilos = new Thread[tareas.length];
        Thread productor = new Thread(
                new Productor(almacen, cantidad, modo.equals("rapido") ? 0 : 100),
                "Productor");

        System.out.printf("BLACK FRIDAY: %d pedidos, capacidad 3, tres repartidores. Modo: %s%n",
                cantidad, modo);
        try {
            // TODO 5. Primero crear TODOS los Thread (uno por tarea), guardarlos en
            // hilos y nombrarlos Repartidor-0, Repartidor-1 y Repartidor-2.
            // No arrancar ninguno todavía: los arrancas un poco más abajo
            // Retira esta llamada cuando hayas completado el apartado.

            for (int i = 0; i < tareas.length; i++) {
                String nombre = "Repartidor-" + i;
                hilos[i] = new Thread(tareas[i], nombre);
            }



            // TODO 7A. Mostrar getName() y getState() de los tres repartidores
            // después de crearlos TODOS y antes de arrancar cualquiera.
            // Identificar el momento en el mensaje. Estado esperado: NEW.
            for (Thread hilo : hilos) {
                System.out.println("[Antes de arrancar] " + hilo.getName() + " esta en el estado: " + hilo.getState());
            }

            // TODO 5 (continuación). Arrancar TODOS los repartidores aquí.
            for (Thread hilo : hilos) {
                hilo.start();
            }

            // Proporcionado: la cancelación ocurre ANTES de iniciar la producción.
            if (modo.equals("cancelar")) {
                Observador.esperarEstado(hilos[0], Thread.State.WAITING);
                // TODO 7B. Mostrar getName() y getState() de hilos[0] aquí,
                // antes de cancelar: espera pedidos en el almacén vacío.
                // Identificar el momento en el mensaje. Estado esperado: WAITING.
                System.out.println("[Antes de cancelar] " + hilos[0].getName() + " esta en el estado: " + hilos[0].getState());

                cancelar(hilos[0]);
                hilos[0].join();
            }

            productor.start();
            productor.join();
            for (Thread hilo : hilos) {
                hilo.join();
            }
            // TODO 7C. Después de todos los join(), mostrar getName() y getState()
            // del productor y de los tres repartidores, identificando el momento.
            // Estado esperado: TERMINATED en los cuatro hilos.
            System.out.println("[Despues de join()] " + productor.getName() + " esta en el estado: " + productor.getState());
            for (Thread hilo : hilos) {
                System.out.println("[Despues de join()] " + hilo.getName() + " esta en el estado: " + hilo.getState());
            }

            mostrarResumen(almacen, tareas);
        } finally {
            // Limpieza proporcionada para fallos de la prueba o interrupción de main.
            // No sustituye el cierre normal que realiza Productor.
            productor.interrupt();
            for (Thread hilo : hilos) {
                if (hilo != null) {
                    hilo.interrupt();
                }
            }
            productor.join();
            for (Thread hilo : hilos) {
                if (hilo != null) {
                    hilo.join();
                }
            }
        }
    }

    // TODO 6. Solicitar la cancelación sin cerrar el almacén.
    private static void cancelar(Thread hilo) {
        hilo.interrupt();
    }

    private static void pendiente() {
        throw new UnsupportedOperationException("Completa TODO 5");
    }

    /** Proporcionado: el resumen se consulta después de esperar a todos los hilos. */
    private static void mostrarResumen(Almacen almacen, Repartidor[] tareas) {
        Set<Integer> unicos = new HashSet<>();
        int contados = 0;
        int cancelados = 0;
        for (int i = 0; i < tareas.length; i++) {
            contados += tareas[i].getRecogidos().size();
            unicos.addAll(tareas[i].getRecogidos());
            if (tareas[i].isCancelado()) {
                cancelados++;
            }
            System.out.printf("Repartidor-%d: %s | cancelado=%s%n",
                    i, tareas[i].getRecogidos(), tareas[i].isCancelado());
        }
        System.out.printf(
                "PRODUCIDOS=%d RETIRADOS=%d CONTADOS=%d UNICOS=%d PENDIENTES=%d MAXIMO=%d CANCELADOS=%d%n",
                almacen.getDepositados(), almacen.getRetirados(), contados, unicos.size(),
                almacen.getPendientes(), almacen.getMaximo(), cancelados);
    }
}
