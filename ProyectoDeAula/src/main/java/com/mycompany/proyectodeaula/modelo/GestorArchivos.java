/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectodeaula.modelo;

import com.mycompany.proyectodeaula.utilidades.NivelUrgencia;
import com.mycompany.proyectodeaula.utilidades.EstadoConsulta;
import excepciones.ArchivosSistema;
import excepciones.DatosDuplicadosException;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 *
 * @author Usuario
 */
public class GestorArchivos {

    private final String carpeta = "datos";

    public GestorArchivos() {
        File directorio = new File(carpeta);

        if (!directorio.exists()) {
            directorio.mkdirs();
        }
    }

    private String ruta(String nombreArchivo) {
        return carpeta + File.separator + nombreArchivo;
    }

    public void guardarPacientes(List<Paciente> pacientes) throws ArchivosSistema, IOException {

        try (BufferedWriter escritor = new BufferedWriter(
                new FileWriter(ruta("pacientes.csv")))) {

            for (Paciente p : pacientes) {
                escritor.write(p.convertirCsv());
                escritor.newLine();
            }

        }catch (IOException e){
            throw new ArchivosSistema("Error al guardar pacientes", e);
        }
    }

    public void guardarTriajes(List<Paciente> pacientes) throws ArchivosSistema {

        try (BufferedWriter escritor = new BufferedWriter(new FileWriter(ruta("triajes.csv")))) {
            for (Paciente p : pacientes){
                for (Triaje t : p.getHistoriaClinica().getTriaje()) {
                    escritor.write(p.getId() + "," + t.convertirCsv());
                    escritor.newLine();
                }
            }

        }catch (IOException e){
            throw new ArchivosSistema("Error al guardar triajes", e);
        }
    }

    public void guardarConsultas(List<Paciente> pacientes) throws ArchivosSistema {
        try (BufferedWriter escritor = new BufferedWriter(new FileWriter(ruta("consultas.csv")))) {
            for (Paciente p : pacientes) {
                for (Consulta c : p.getHistoriaClinica().getConsulta()) {
                    escritor.write(p.getId() + "," + c.convertirCsv());
                    escritor.newLine();
                }
            }

        } catch (IOException e) {
            throw new ArchivosSistema("Error al guardar consultas", e);
        }
    }

    public void guardarTodo(SistemaUrgencias sistema) throws ArchivosSistema, IOException {
        guardarPacientes(sistema.getPacientes());
        guardarTriajes(sistema.getPacientes());
        guardarConsultas(sistema.getPacientes());
    }

    public void cargarPacientes(SistemaUrgencias sistema) throws ArchivosSistema, DatosDuplicadosException {
        File archivo = new File(ruta("pacientes.csv"));

        if (!archivo.exists()){
            throw new ArchivosSistema("No existe el archivo de pacientes");
        }

        try (BufferedReader lector = new BufferedReader(
                new FileReader(archivo))) {

            String linea;

            while ((linea = lector.readLine()) != null) {
                if (linea.isEmpty()) {
                    continue;
                }

                String[] datos = linea.split(",", -1);

                if (datos.length != 7) {
                    throw new IOException(
                            "Registro de paciente incorrecto: " + linea);
                }

                
    if (sistema.getPacienteByDocumento(datos[0]) == null) {

        Paciente paciente = new Paciente(
                Integer.parseInt(datos[4]), datos[5], datos[6],
                datos[1], datos[2], datos[0], LocalDate.parse(datos[3])
        );

        sistema.registrarPaciente(paciente);
    }

            }

        }catch (IOException | NumberFormatException | java.time.format.DateTimeParseException e) {
            throw new ArchivosSistema("Error al cargar pacientes", e);
        }
    }

    public void cargarTriajes(SistemaUrgencias sistema) throws ArchivosSistema {

        File archivo = new File(ruta("triajes.csv"));

        if (!archivo.exists()) {
            throw new ArchivosSistema("No existe el archivo de triajes");
        }

        try (BufferedReader lector = new BufferedReader(
                new FileReader(archivo))) {

            String linea;

            while ((linea = lector.readLine()) != null) {

                if (linea.isEmpty()){
                    continue;
                }

                String[] datos = linea.split(",", -1);

                if (datos.length != 8) {
                    throw new IOException("Registro de triaje incorrecto: " + linea);
                }

                Paciente paciente = sistema.buscarPaciente(datos[0]);
                
                try {
                    paciente.getHistoriaClinica().getTriajeById(Integer.parseInt(datos[1]));
                    continue;
                } catch (IllegalArgumentException e) {
                  
                }   

                Triaje triaje = new Triaje(Integer.parseInt(datos[1]), LocalDateTime.parse(datos[2]),
                        datos[3], NivelUrgencia.valueOf(datos[4]), datos[5], 
                        Double.parseDouble(datos[6]), Integer.parseInt(datos[7])
                );

                paciente.getHistoriaClinica().addTriaje(triaje);
                sistema.registrarTriaje(triaje);
            }

        }catch (Exception e) {
            if (e instanceof ArchivosSistema) {
                throw (ArchivosSistema) e;
            }
            throw new ArchivosSistema("Error al cargar triajes", e);
        }
    }
    
    public void cargarConsultas(SistemaUrgencias sistema) throws ArchivosSistema {
        File archivo = new File(ruta("consultas.csv"));

        if (!archivo.exists()) {
            throw new ArchivosSistema("No existe el archivo de consultas");
        }

        try(BufferedReader lector = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                if (linea.isEmpty()) {
                    continue;
                }

                String[] datos = linea.split(",", -1);

                if (datos.length != 8) {
                    throw new IOException("Registro de consulta incorrecto");
                }

                Paciente paciente = sistema.buscarPaciente(datos[0]);
                int idConsulta = Integer.parseInt(datos[1]);
                
                
                boolean existe = false;

                for (Consulta c : paciente.getHistoriaClinica().getConsulta()) {
                    if (c.getIdConsulta() == idConsulta) {
                        existe = true;
                        break;
                    }
                }

                if (existe) { continue;
                }

                
                LocalDate fecha = LocalDate.parse(datos[2]);
                String idMedico = datos[4];
                String diagnostico = datos[6];
                String tratamiento = datos[7];

                Medico medicoEncontrado = null;

                for (Empleado e : sistema.getEmpleados()) {
                    if (e instanceof Medico && e.getId().equals(idMedico)) {
                        medicoEncontrado = (Medico) e;
                        break;
                    }
                }

                if (medicoEncontrado == null) {
                    throw new IOException("No se encontró el médico de la consulta");
                }

                Triaje triaje = paciente.getHistoriaClinica().getUltimoTriaje();

                Consulta consulta = new Consulta(idConsulta, fecha, paciente, triaje);

                consulta.asignarMedico(medicoEncontrado);

                if (datos[5].equals("CERRADA")) {
                    if (tratamiento.isEmpty()) {
                        consulta.cerrarConsulta(diagnostico);
                    } else {
                        consulta.cerrarConsulta(diagnostico, tratamiento);
                    }
                }
            }
        } catch (Exception e) {
            throw new ArchivosSistema("Error al cargar consultas", e);
        }
    }
}