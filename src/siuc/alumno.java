package siuc;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class alumno {

    private static final String ARCHIVO_ALUMNOS = "alumnos.txt";

    private String codigo;
    private String nombre;
    private String carrera;
    private double promedio;
    private double matricula;

    public alumno() {
    }

    public alumno(String codigo, String nombre, String carrera, double promedio, double matricula) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.carrera = carrera;
        this.promedio = promedio;
        this.matricula = matricula;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCarrera() {
        return carrera;
    }

    public void setCarrera(String carrera) {
        this.carrera = carrera;
    }

    public double getPromedio() {
        return promedio;
    }

    public void setPromedio(double promedio) {
        this.promedio = promedio;
    }

    public double getMatricula() {
        return matricula;
    }

    public void setMatricula(double matricula) {
        this.matricula = matricula;
    }

    public String aLineaArchivo() {
        return codigo + "|" + nombre + "|" + carrera + "|" + promedio + "|" + matricula;
    }

    public static alumno desdeLineaArchivo(String linea) {
        String[] partes = linea.split("\\|");
        if (partes.length < 5) {
            return null;
        }
        try {
            String cod = partes[0].trim();
            String nom = partes[1].trim();
            String car = partes[2].trim();
            double prom = Double.parseDouble(partes[3].trim());
            double mat = Double.parseDouble(partes[4].trim());
            return new alumno(cod, nom, car, prom, mat);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static void prepararArchivo() {
        File archivo = new File(ARCHIVO_ALUMNOS);
        if (!archivo.exists()) {
            try {
                archivo.createNewFile();
            } catch (IOException e) {
                System.err.println("Error creando alumnos.txt: " + e.getMessage());
            }
        }
    }

    public static List<alumno> leerAlumnos() {
        prepararArchivo();
        List<alumno> lista = new ArrayList<>();
        File archivo = new File(ARCHIVO_ALUMNOS);

        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (!linea.trim().isEmpty()) {
                    alumno item = desdeLineaArchivo(linea);
                    if (item != null) {
                        lista.add(item);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error leyendo alumnos.txt: " + e.getMessage());
        }
        return lista;
    }

    public static void guardarAlumnos(List<alumno> lista) {
        prepararArchivo();
        File archivo = new File(ARCHIVO_ALUMNOS);

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivo, false))) {
            for (alumno item : lista) {
                bw.write(item.aLineaArchivo());
                bw.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error guardando alumnos.txt: " + e.getMessage());
        }
    }

    public static void agregarAlumno(alumno nuevo) {
        List<alumno> lista = leerAlumnos();
        lista.add(nuevo);
        guardarAlumnos(lista);
    }

    public static boolean actualizarAlumno(String codigoOriginal, alumno editado) {
        List<alumno> lista = leerAlumnos();
        for (int i = 0; i < lista.size(); i++) {
            if (lista.get(i).getCodigo().equalsIgnoreCase(codigoOriginal)) {
                lista.set(i, editado);
                guardarAlumnos(lista);
                return true;
            }
        }
        return false;
    }

    public static boolean borrarAlumno(String codigo) {
        List<alumno> lista = leerAlumnos();
        boolean borrado = lista.removeIf(item -> item.getCodigo().equalsIgnoreCase(codigo));
        if (borrado) {
            guardarAlumnos(lista);
        }
        return borrado;
    }

    public static alumno buscarAlumnoPorCodigo(String codigo) {
        for (alumno item : leerAlumnos()) {
            if (item.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return item;
            }
        }
        return null;
    }

    public static int quitarDuplicados() {
        List<alumno> lista = leerAlumnos();
        List<alumno> limpios = new ArrayList<>();
        Set<String> vistos = new HashSet<>();
        int eliminados = 0;

        for (alumno item : lista) {
            String llaveCodigo = "COD:" + item.getCodigo().toLowerCase();
            String llavePersona = "NOM:" + item.getNombre().toLowerCase() + "|" + item.getCarrera().toLowerCase();

            if (vistos.contains(llaveCodigo) || vistos.contains(llavePersona)) {
                eliminados++;
            } else {
                vistos.add(llaveCodigo);
                vistos.add(llavePersona);
                limpios.add(item);
            }
        }

        if (eliminados > 0) {
            guardarAlumnos(limpios);
        }
        return eliminados;
    }
}
