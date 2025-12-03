package dev.pva0011;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.Semaphore;
import java.util.stream.Collectors;

/**
 * Simula un problema de concurrencia, iniciando un número determinado de hilos,
 * que intentan acceder a recursos limitados (clientes reservan coches de prueba).
 * El objetivo es que todos los clientes logren probar el vehículo de su eleccion
 * aunque varios de ellos hayan escogido el mismo.
 */
public class Concesionario {
    private static final Random rand = new Random();
    private static final int TEST_CARS_AMOUNT = 4;
    private static final int CUSTOMERS_AMOUNT = 9;
    private static final String CARS_CSV = "posibles_vehiculos.csv";
    private static final String CLIENTS_CSV = "clientes.csv";
    private static final String CSV_DELIMITER = ",";

    public static void main(String[] args) {
        try {
            // Obtener lista randomizada de instancias de Vehiculo
            List<Vehiculo> cars = getRandomCarList();
            // Obtener lista randomizada de nombres de cliente
            List<String> clientNames = getRandomClientNames();

            // Iniciar un Thread a partir de ClientRunnable por cada nombre.
            // Pasar referencia de un vehículo seleccionado al azar al runnable,
            // para que pueda adquirir el permit de su Semaphore.
            for (String name : clientNames) {
                new Thread(new ClienteRunnable(name, cars.get(rand.nextInt(cars.size())))).start();
            }

        } catch (IOException e) {
            throw new RuntimeException("Error al leer ficheros", e);
        }
    }

    /**
     * Helper method para obtener una lista randomizada de instancias de Vehiculo.
     * @return lista de instancias de {@link Vehiculo}
     */
    private static List<Vehiculo> getRandomCarList() throws IOException {
        // readAllLines() devuelve una lista de lineas.
        // flatMap() nos permite combinar todas listas resultantes de dividir
        // cada linea en base a un separador en una sola lista.
        List<String> carNames = Files.readAllLines(Paths.get(CARS_CSV)).stream()
                .flatMap(line -> Arrays.stream(line.split(CSV_DELIMITER)))
                .map(name -> name.trim()) // Eliminar espacios en blanco
                .collect(Collectors.toList());
        // Lanzar excepción si la lista de coches está vacía
        if (carNames.isEmpty()) {
            throw new IllegalStateException("La lista de coches proporcionada está vacía");
        }
        // Randomizamos lista, generamos una lista de instancias de Vehiculo a
        // partir de una sublista, cada cual recibe una instancia de Semaphore
        // binario equitativo, y la devolvemos.
        Collections.shuffle(carNames);
        return carNames.subList(0, TEST_CARS_AMOUNT).stream()
                .map(name -> new Vehiculo(name, new Semaphore(1, true)))
                .toList();
    }

    /**
     * Helper method para obtener una lista randomizada de nombres de cliente.
     * @return lista de strings de nombres
     */
    private static List<String> getRandomClientNames() throws IOException {
        List<String> clientNames = Files.readAllLines(Paths.get(CLIENTS_CSV)).stream()
                .flatMap(line -> Arrays.stream(line.split(CSV_DELIMITER)))
                .map(name -> name.trim())
                .toList()
                .subList(0, CUSTOMERS_AMOUNT);

        if (clientNames.isEmpty()) {
            throw new IllegalStateException("La lista de nombres de cliente proporcionada está vacía");
        }

        return clientNames;
    }
}

