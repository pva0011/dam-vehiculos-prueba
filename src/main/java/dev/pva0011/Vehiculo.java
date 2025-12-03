package dev.pva0011;

import java.util.concurrent.Semaphore;

public record Vehiculo(String name, Semaphore semaphore) {
}
