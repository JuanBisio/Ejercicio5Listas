package com.frc.isi.app;

import com.frc.isi.entidades.Cliente;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.NoSuchElementException;

public class App {

    public static void main(String[] args) {
        try {
            Cliente[] clientes = cargarClientesDesdeCSV("clientes.csv");

            System.out.println("=== Primeros 10 clientes ===");
            // Mostrar solo los primeros 10 clientes para evitar saturar la salida
            for (int i = 0; i < Math.min(10, clientes.length); i++) {
                System.out.println((i + 1) + ") " + clientes[i]);
            }

            int mayores25 = contarMayoresDe(clientes, 25);
            System.out.println("\nCantidad de clientes mayores de 25: " + mayores25);

            long totalPosteos = totalPosteos(clientes);
            System.out.println("Total de posteos: " + totalPosteos);

            System.out.println("\n=== Puntuaciones ===");
            for (Cliente c : clientes) {
                System.out.printf("%s (DNI %d) -> %.2f%n", c.getNombre(), c.getDni(), c.calcularPuntuacion());
            }

        } catch (NoSuchElementException e) {
            System.err.println("Error de datos: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("No se pudo leer el archivo CSV: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Ocurrió un error inesperado: " + e.getMessage());
        }
    }

    public static Cliente[] cargarClientesDesdeCSV(String resourceName) throws IOException {
        InputStream is = App.class.getClassLoader().getResourceAsStream(resourceName);
        if (is == null) {
            throw new IOException("Archivo no encontrado en resources: " + resourceName);
        }

        ArrayList<Cliente> lista = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is))) {
            String linea;
            int nroLinea = 0;
            while ((linea = br.readLine()) != null) {
                nroLinea++;
                linea = linea.trim();
                if (linea.isEmpty()) continue;

                String[] parts = linea.split(",", -1);
                if (parts.length != 7) {
                    throw new NoSuchElementException("Línea " + nroLinea + ": se esperaban 7 campos, llegaron " + parts.length);
                }

                String nombre = parts[0].trim();
                long dni = Long.parseLong(parts[1].trim());
                short edad = Short.parseShort(parts[2].trim());
                String ocupacion = parts[3].trim();
                int cantidadPosteos = Integer.parseInt(parts[4].trim());
                float horas = Float.parseFloat(parts[5].trim());
                boolean verificado = Boolean.parseBoolean(parts[6].trim());

                lista.add(new Cliente(nombre, dni, edad, ocupacion, cantidadPosteos, horas, verificado));
            }
        }
        return lista.toArray(new Cliente[0]);
    }

    public static int contarMayoresDe(Cliente[] clientes, int edad) {
        int cont = 0;
        for (Cliente c : clientes) {
            if (c.getEdad() > edad) cont++;
        }
        return cont;
    }

    public static long totalPosteos(Cliente[] clientes) {
        long acc = 0;
        for (Cliente c : clientes) {
            acc += c.getCantidadPosteos();
        }
        return acc;
    }
}
