package siuc;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class recibo {

    private static final String ARCHIVO_RECIBOS = "recibos.txt";

    private String numeroRecibo;
    private String fecha;
    private String codigoAlumno;
    private String nombreAlumno;
    private String carreraAlumno;
    private String motivo;
    private double valor;
    private String pinFactura;

    public recibo() {
    }

    public recibo(String numeroRecibo, String fecha, String codigoAlumno, String nombreAlumno,
                  String carreraAlumno, String motivo, double valor, String pinFactura) {
        this.numeroRecibo = numeroRecibo;
        this.fecha = fecha;
        this.codigoAlumno = codigoAlumno;
        this.nombreAlumno = nombreAlumno;
        this.carreraAlumno = carreraAlumno;
        this.motivo = motivo;
        this.valor = valor;
        this.pinFactura = pinFactura;
    }

    public String getNumeroRecibo() {
        return numeroRecibo;
    }

    public void setNumeroRecibo(String numeroRecibo) {
        this.numeroRecibo = numeroRecibo;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getCodigoAlumno() {
        return codigoAlumno;
    }

    public void setCodigoAlumno(String codigoAlumno) {
        this.codigoAlumno = codigoAlumno;
    }

    public String getNombreAlumno() {
        return nombreAlumno;
    }

    public void setNombreAlumno(String nombreAlumno) {
        this.nombreAlumno = nombreAlumno;
    }

    public String getCarreraAlumno() {
        return carreraAlumno;
    }

    public void setCarreraAlumno(String carreraAlumno) {
        this.carreraAlumno = carreraAlumno;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    public String getPinFactura() {
        return pinFactura;
    }

    public void setPinFactura(String pinFactura) {
        this.pinFactura = pinFactura;
    }

    public String aLineaArchivo() {
        return numeroRecibo + "|" + fecha + "|" + codigoAlumno + "|" + nombreAlumno
                + "|" + carreraAlumno + "|" + motivo + "|" + valor + "|" + pinFactura;
    }

    public static recibo desdeLineaArchivo(String linea) {
        String[] partes = linea.split("\\|");
        if (partes.length < 8) {
            return null;
        }
        try {
            String num = partes[0].trim();
            String fec = partes[1].trim();
            String codAl = partes[2].trim();
            String nomAl = partes[3].trim();
            String carAl = partes[4].trim();
            String mot = partes[5].trim();
            double val = Double.parseDouble(partes[6].trim());
            String pin = partes[7].trim();
            return new recibo(num, fec, codAl, nomAl, carAl, mot, val, pin);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static String generarPinFactura(String numeroRecibo, String codigoAlumno, double valor) {
        String base = numeroRecibo + "-" + codigoAlumno + "-" + Math.round(valor);
        int acumulado = 0;
        for (int i = 0; i < base.length(); i++) {
            acumulado += base.charAt(i) * (i + 1);
        }
        int digitos = (acumulado % 9000) + 1000;
        return "PIN-" + digitos;
    }

    public static void prepararArchivo() {
        File archivo = new File(ARCHIVO_RECIBOS);
        if (!archivo.exists()) {
            try {
                archivo.createNewFile();
            } catch (IOException e) {
                System.err.println("Error creando recibos.txt: " + e.getMessage());
            }
        }
    }

    public static recibo crearDesdeCodigoAlumno(String numeroRecibo, String fecha, String codigoAlumno,
                                                 String motivo, double valor) {
        alumno encontrado = alumno.buscarAlumnoPorCodigo(codigoAlumno);
        if (encontrado == null) {
            return null;
        }
        String pin = generarPinFactura(numeroRecibo, encontrado.getCodigo(), valor);
        return new recibo(
            numeroRecibo.trim(),
            fecha.trim(),
            encontrado.getCodigo(),
            encontrado.getNombre(),
            encontrado.getCarrera(),
            motivo.trim(),
            valor,
            pin
        );
    }

    public static void guardarRecibo(recibo nuevoRecibo) {
        prepararArchivo();
        File archivo = new File(ARCHIVO_RECIBOS);

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(archivo, true))) {
            bw.write(nuevoRecibo.aLineaArchivo());
            bw.newLine();
        } catch (IOException e) {
            System.err.println("Error guardando recibos.txt: " + e.getMessage());
        }
    }

    public static List<recibo> leerRecibos() {
        prepararArchivo();
        List<recibo> lista = new ArrayList<>();
        File archivo = new File(ARCHIVO_RECIBOS);

        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                if (!linea.trim().isEmpty()) {
                    recibo item = desdeLineaArchivo(linea);
                    if (item != null) {
                        lista.add(item);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error leyendo recibos.txt: " + e.getMessage());
        }
        return lista;
    }

    public static recibo buscarReciboPorNumero(String numeroRecibo) {
        for (recibo item : leerRecibos()) {
            if (item.getNumeroRecibo().equalsIgnoreCase(numeroRecibo.trim())) {
                return item;
            }
        }
        return null;
    }

    public String formatearParaImpresion() {
        return "========================================\n"
                + "              SIUC - RECIBO\n"
                + "========================================\n"
                + "Recibo Nro : " + numeroRecibo + "\n"
                + "Fecha      : " + fecha + "\n"
                + "PIN Control: " + pinFactura + "\n"
                + "----------------------------------------\n"
                + "Codigo     : " + codigoAlumno + "\n"
                + "Nombre     : " + nombreAlumno + "\n"
                + "Carrera    : " + carreraAlumno + "\n"
                + "----------------------------------------\n"
                + "Motivo     : " + motivo + "\n"
                + "Valor      : $" + valor + "\n"
                + "========================================";
    }
}