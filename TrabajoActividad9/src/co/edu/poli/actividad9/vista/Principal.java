package co.edu.poli.actividad9.vista;
import java.util.Scanner;

import co.edu.poli.actividad9.model.Escultura;
import co.edu.poli.actividad9.model.ObraDeArte;
import co.edu.poli.actividad9.model.Pintura;
import co.edu.poli.actividad9.servicios.ImplementacionOperacionCRUD;
import co.edu.poli.actividad9.servicios.PinturaAlOleo;

public class Principal {
    private static final String RUTA = "obras.dat";

    public static void main(String[] args) {
        ImplementacionOperacionCRUD servicio = new ImplementacionOperacionCRUD();
        Scanner sc = new Scanner(System.in);

        System.out.println("==== Museo - CRUD + Archivo (8 opciones) ====");

        while (true) {
            imprimirMenu();
            System.out.print("Opcion: ");
            int op = leerEntero(sc);

            switch (op) {
                case 1 -> opCrear(sc, servicio);
                case 2 -> opListarTodos(servicio);
                case 3 -> opListarUno(sc, servicio);
                case 4 -> opModificar(sc, servicio);
                case 5 -> opEliminar(sc, servicio);
                case 6 -> System.out.println(servicio.serializar(RUTA));
                case 7 -> System.out.println(servicio.deserializar(RUTA));
                case 8 -> {
                    System.out.println("Saliendo...");
                    sc.close();
                    return;
                }
                default -> System.out.println("Opcion invalida");
            }
        }
    }

    // =================== Operaciones CRUD ===================

    private static void opCrear(Scanner sc, ImplementacionOperacionCRUD crud) {
        System.out.println("Tipo: 1-Escultura  2-Pintura  3-PinturaAlOleo");
        int t = leerEntero(sc);

        System.out.print("serial (int): "); int serial = leerEntero(sc);
        System.out.print("nombre (String): "); String nombre = sc.nextLine().trim();
        System.out.print("peso (double): "); double peso = leerDouble(sc);
        System.out.print("anioCreacion (int): "); int anio = leerEntero(sc);

        switch (t) {
            case 1 -> {
                System.out.print("material (String): "); String mat = sc.nextLine().trim();
                System.out.print("altura (double): "); double alt = leerDouble(sc);
                System.out.println(crud.create(new Escultura(serial, nombre, peso, anio, mat, alt)));
            }
            case 2 -> {
                System.out.print("lienzo (String): "); String lienzo = sc.nextLine().trim();
                System.out.print("tecnica (String): "); String tec = sc.nextLine().trim();
                System.out.println(crud.create(new Pintura(serial, nombre, peso, anio, lienzo, tec)));
            }
            case 3 -> {
                System.out.print("lienzo (String): "); String lienzo = sc.nextLine().trim();
                System.out.print("tecnica (String): "); String tec = sc.nextLine().trim();
                System.out.print("barnizada (true/false): "); boolean barn = leerBoolean(sc);
                System.out.print("tiempoSecado (int): "); int dias = leerEntero(sc);
                Pintura p = new PinturaAlOleo(serial, nombre, peso, anio, lienzo, tec, barn, dias);
                System.out.println(crud.create(p));
            }
            default -> System.out.println("Tipo invalido");
        }
    }

    private static void opListarTodos(ImplementacionOperacionCRUD crud) {
        ObraDeArte[] arr = crud.readAll();
        if (arr == null) { System.out.println("(sin datos)"); return; }
        for (int i = 0; i < arr.length; i++) {
            System.out.printf("[%d] %s%n", i, arr[i]);
        }
    }

    private static void opListarUno(Scanner sc, ImplementacionOperacionCRUD crud) {
        System.out.print("ID (serial): "); int id = leerEntero(sc);
        System.out.println(crud.readId(id));
    }

    private static void opModificar(Scanner sc, ImplementacionOperacionCRUD crud) {
        System.out.print("ID a modificar: "); int id = leerEntero(sc);
        ObraDeArte actual = crud.readId(id);
        if (actual == null) { System.out.println("No existe " + id); return; }

        System.out.print("nuevo nombre: "); String nombre = sc.nextLine().trim();
        System.out.print("nuevo peso (double): "); double peso = leerDouble(sc);
        System.out.print("nuevo anio (int): "); int anio = leerEntero(sc);

        ObraDeArte nueva = new Pintura(id, nombre, peso, anio, "Lienzo", "Mixta");
        System.out.println(crud.update(id, nueva));
    }

    private static void opEliminar(Scanner sc, ImplementacionOperacionCRUD crud) {
        System.out.print("ID a eliminar: "); int id = leerEntero(sc);
        ObraDeArte eliminado = crud.delete(id);
        if (eliminado == null) System.out.println("No existe " + id);
        else System.out.println("Eliminada: " + eliminado);
    }

    // =================== Utilidades ===================

    private static void imprimirMenu() {
        System.out.println("""
            [1] Create (crear objeto)
            [2] Read All (listar todos)
            [3] Read Id (listar por ID)
            [4] Update (modificar por ID)
            [5] Delete (eliminar por ID)
            [6] Serializar (guardar archivo)
            [7] Deserializar (leer archivo)
            [8] Salir
            """);
    }

    /** Lee un entero; si no es válido, muestra "Caracter incorrecto" y vuelve a pedir. */
    private static int leerEntero(Scanner sc) {
        while (true) {
            String s = sc.nextLine().trim();
            try {
                return Integer.parseInt(s);
            } catch (Exception e) {
                System.out.println("Caracter incorrecto");
                // vuelve a leer; no salimos del programa
            }
        }
    }

    /** Lee un double; si no es válido, muestra "Caracter incorrecto" y vuelve a pedir. */
    private static double leerDouble(Scanner sc) {
        while (true) {
            String s = sc.nextLine().trim();
            try {
                // opcional: permitir coma decimal
                if (s.contains(",")) s = s.replace(',', '.');
                return Double.parseDouble(s);
            } catch (Exception e) {
                System.out.println("Caracter incorrecto");
            }
        }
    }

    /** Lee un boolean; si no es válido, muestra "Caracter incorrecto" y vuelve a pedir. */
    private static boolean leerBoolean(Scanner sc) {
        while (true) {
            String s = sc.nextLine().trim().toLowerCase();
            if (s.equals("true") || s.equals("t") || s.equals("si") || s.equals("sí")) return true;
            if (s.equals("false") || s.equals("f") || s.equals("no")) return false;
            System.out.println("Caracter incorrecto");
        }
    }
}