package dev.pva0011;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Random;

/**
 * Simula tanto el período de prueba del vehículo por parte del cliente como el
 * período durante el que este no estará disponible tras ser devuelto.
 */
public class ClienteRunnable implements Runnable {
    private static final Logger log = LoggerFactory.getLogger(ClienteRunnable.class);
    public static final Random rand = new Random();
    private final String clientName;
    private final Vehiculo car;

    public ClienteRunnable(String clientName, Vehiculo car) {
        this.clientName = clientName;
        this.car = car;
    }

    @Override
    public void run() {
        try {
            // Intentar adquirir el permit del coche
            car.semaphore().acquire();
            log.info("Cliente {} se dispone a probar el \"{}\"", clientName, car.name());
            // Simular período de prueba del coche (Entre 8 y 16 segundos)
            Thread.sleep(rand.nextInt(8000, 16000));
            log.info("Cliente {} terminó de probar el \"{}\"", clientName, car.name());
            // Simular tiempo de no disponibilidad (Entre 2 y 5 segundos)
            Thread.sleep(rand.nextInt(2000, 5000));
        } catch (InterruptedException e) {
            // Restaurar flag de interrupción del Thread (al atrapar la
            // excepción se limpia el estado). Esto permite a código del
            // exterior conocer el estado del Thread.
            Thread.currentThread().interrupt();
        } finally {
            // Devolver el permit del coche
            car.semaphore().release();
        }
    }
}
