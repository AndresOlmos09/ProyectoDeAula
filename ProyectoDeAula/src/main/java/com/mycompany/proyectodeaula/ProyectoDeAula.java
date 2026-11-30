/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.proyectodeaula;

import java.util.Scanner;
import java.util.List;
import java.util.ArrayList;
import com.mycompany.proyectodeaula.modelo.*;
import com.mycompany.proyectodeaula.utilidades.*;
import excepciones.*;
import java.io.IOException;
import java.time.LocalDate;

/**
 *
 * @author anifl
 */
public class ProyectoDeAula {
    private static Scanner teclado = new Scanner(System.in);
    private static SistemaUrgencias sistema = new SistemaUrgencias("Hospital");

    private static GestorArchivos gestorArchivos = new GestorArchivos();

    private static Medico medico;
    private static Enfermero enfermera;
    private static Enfermero enfermera1;
    private static Enfermero enfermera2;

    private static Especialidad urologia;

    public static void main(String[] args) throws IOException {
        inicializarSistema();
        ejecutarMenu();
    }

    private static void inicializarSistema() {

        urologia = new Especialidad("Urología", "Diagnóstico y tratamiento de enfermedades del sistema urinario");

        medico = new Medico("1508", 8, 1357911, "Medico Especialista", "Iverson", "Marrugo", "73574192",
                LocalDate.of(1976, 4, 8));

        enfermera = new Enfermero(246810, "Enfermero jefe", "Ivet", "Arnedo", "45692520",
                LocalDate.of(1978, 10, 18), TurnoEnfermero.NOCHE);

        enfermera1 = new Enfermero(1029, "Enfermero jefe", "Ety", "Contreras", "45556758",
                LocalDate.of(1981, 8, 26), TurnoEnfermero.MAÑANA);

        enfermera2 = new Enfermero(1010, "Enfermero jefe", "Carolina", "Herrera", "1029500384",
                LocalDate.of(2000, 1, 10), TurnoEnfermero.MAÑANA);

        urologia.addMedico(medico);
        sistema.addEspecialidad(urologia);

        try {
            sistema.contratarEmpleado(medico);
            sistema.contratarEmpleado(enfermera);
            sistema.contratarEmpleado(enfermera1);
            sistema.contratarEmpleado(enfermera2);

        } catch (DatosDuplicadosException e) {
            System.out.println(e.getMessage());
        }

        try {
            Paciente emily = new Paciente(311, "O+", "Carlos Jaramillo",
                    "Emily", "Iglesias", "1201226337", LocalDate.of(2007, 2, 18));

            Paciente nicoll = new Paciente(312, "A+", "Andres Olmos",
                    "Nicoll", "Machado", "1050111222", LocalDate.of(2007, 7, 7));

            Paciente fernando = new Paciente(313, "O-", "Lilia Marrugo",
                    "Fernando", "Marrugo", "1050333444", LocalDate.of(2007, 8, 15));

            emily.getHistoriaClinica().setAntecedentesMedicos("Infecciones urinarias previas");
            emily.getHistoriaClinica().setAlergias("Penicilina");

            sistema.registrarPaciente(emily);
            sistema.registrarPaciente(nicoll);
            sistema.registrarPaciente(fernando);

        }catch (DatosDuplicadosException e) {
            System.out.println(e.getMessage());
        }
        realizarTriajesIniciales();
    }

    private static void realizarTriajesIniciales() {
        List<Paciente> pacientes = new ArrayList<>(sistema.getPacientes());

        if (pacientes.size() < 3) {
            return;
        }

        String[] sintomas = {"Dolor al orinar", "Dolor al orinar, fiebre alta y mareo",
            "Molestia leve al orinar"
        };

        String[] presiones = {
            "120/80", "85/50", "118/76"
        };

        double[] temperaturas = {
            38.2, 39.8, 36.8
        };

        int[] frecuencias = {
            83, 125, 76
        };

        Thread hilo1 = new Thread(new TriajeConcurrencia(
            enfermera, pacientes.get(0),  
            sistema.generarIdTriaje(),
            sintomas[0], presiones[0], 
            temperaturas[0], frecuencias[0], sistema));

        Thread hilo2 = new Thread(new TriajeConcurrencia(
            enfermera1, pacientes.get(1),
            sistema.generarIdTriaje(),
            sintomas[1], presiones[1],
            temperaturas[1], frecuencias[1],
            sistema));

        Thread hilo3 = new Thread(new TriajeConcurrencia(
            enfermera2, pacientes.get(2),
            sistema.generarIdTriaje(),
            sintomas[2], presiones[2],
            temperaturas[2], frecuencias[2],
            sistema));

        hilo1.start();
        hilo2.start();
        hilo3.start();

        try {
            hilo1.join();
            hilo2.join();
            hilo3.join();

        }catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Se interrumpió la ejecución de los triajes");
        }
    }

    private static void ejecutarMenu() throws IOException {
        int opcion;
        do {
            System.out.println("\n================================");
            System.out.println("    SISTEMA DE URGENCIAS");
            System.out.println("================================");
            System.out.println("1. Registrar paciente");
            System.out.println("2. Buscar paciente");
            System.out.println("3. Realizar triaje");
            System.out.println("4. Mostrar pacientes por prioridad");
            System.out.println("5. Realizar consulta médica");
            System.out.println("6. Consultar historia clínica");
            System.out.println("7. Mostrar personal");
            System.out.println("8. Guardar información");
            System.out.println("9. Cargar pacientes y triajes");
            System.out.println("0. Salir");
            System.out.print("Seleccione una opción: ");

            opcion = leerEntero();
            switch (opcion) {
                case 1:
                    registrarPaciente();
                    break;
                case 2:
                    buscarPaciente();
                    break;
                case 3:
                    realizarTriaje();
                    break;
                case 4:
                    mostrarPrioridades();
                    break;
                case 5:
                    realizarConsulta();
                    break;
                case 6:
                    consultarHistoria();
                    break;
                case 7:
                    mostrarPersonal();
                    break;
                case 8:
                    guardarInformacion();
                    break;
                case 9:
                    cargarInformacion();
                    break;
                case 0:
                    guardarInformacion();
                    System.out.println("Saliendo del sistema...");
                    break;

                default:
                    System.out.println("Opción no válida");
            }
        } while (opcion != 0);
    }

    private static int leerEntero() {
        while (!teclado.hasNextInt()) {
            System.out.println("Debe ingresar un número");
            teclado.nextLine();
        }
        int numero = teclado.nextInt();
        teclado.nextLine();
        
        return numero;
    }

    private static void registrarPaciente() {
        try {
            System.out.println("\n=== REGISTRAR PACIENTE ===");
            
            System.out.print("Número de historia clínica: ");
            int numeroHistoria = leerEntero();

            System.out.print("Tipo de sangre: ");
            String tipoSangre = teclado.nextLine();

            System.out.print("Contacto de emergencia: ");
            String contacto = teclado.nextLine();

            System.out.print("Nombre: ");
            String nombre = teclado.nextLine();

            System.out.print("Apellido: ");
            String apellido = teclado.nextLine();

            System.out.print("Documento: ");
            String id = teclado.nextLine();

            System.out.print("Año de nacimiento: ");
            int anio = leerEntero();

            System.out.print("Mes de nacimiento: ");
            int mes = leerEntero();

            System.out.print("Día de nacimiento: ");
            int dia = leerEntero();

            LocalDate fecha = LocalDate.of(anio, mes, dia);

            Paciente paciente = new Paciente(numeroHistoria, tipoSangre, contacto, nombre, apellido, id, fecha);

            sistema.registrarPaciente(paciente);
            System.out.println("Paciente registrado correctamente");

        }catch (DatosDuplicadosException | IllegalArgumentException e){
            System.out.println("No se pudo registrar: " + e.getMessage());
        }
    }

    private static void buscarPaciente() {
        System.out.print("Ingrese el documento: ");
        String id = teclado.nextLine();

        try {
            Paciente p = sistema.buscarPaciente(id);
            System.out.println(p.generarFicha());

        } catch (PacienteNoEncontradoException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void realizarTriaje() {
        System.out.print("Documento del paciente: ");
        String id = teclado.nextLine();

        try {
            Paciente p = sistema.buscarPaciente(id);
            System.out.println("Seleccione un enfermero:");
            System.out.println("1. " + enfermera.getNombre());
            System.out.println("2. " + enfermera1.getNombre());
            System.out.println("3. " + enfermera2.getNombre());

            int seleccion = leerEntero();
            Enfermero seleccionado;

            switch(seleccion) {
                case 1:
                    seleccionado = enfermera;
                    break;
                case 2:
                    seleccionado = enfermera1;
                    break;
                case 3:
                    seleccionado = enfermera2;
                    break;
                default:
                    System.out.println("Enfermero no válido");
                    return;
            }

            System.out.print("Síntomas: ");
            String sintomas = teclado.nextLine();

            System.out.print("Presión arterial (120/80): ");
            String presion = teclado.nextLine();

            System.out.print("Temperatura: ");
            double temperatura = leerDouble();

            System.out.print("Frecuencia cardíaca: ");
            int frecuencia = leerEntero();

            Thread hilo = new Thread(new TriajeConcurrencia(seleccionado,
                p, sistema.generarIdTriaje(), sintomas, presion,
                temperatura, frecuencia, sistema));

            hilo.start();
            hilo.join();

        }catch (PacienteNoEncontradoException e) {
            System.out.println(e.getMessage());
        }catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Triaje interrumpido");
        } catch (IllegalArgumentException e) {
            System.out.println("Datos incorrectos: " + e.getMessage());
        }
    }

    private static double leerDouble() {
        while (!teclado.hasNextDouble()) {
            System.out.println("Ingrese un valor numérico");
            teclado.nextLine();
        }

        double numero = teclado.nextDouble();
        teclado.nextLine();
        return numero;
    }

    private static void mostrarPrioridades() {
        System.out.println("\n=== PACIENTES POR PRIORIDAD ===");
        List<Paciente> pacientes = sistema.priorizarPacientes();

        if (pacientes.isEmpty()) {
            System.out.println("No hay pacientes con triajes");
            return;
        }

        for (Paciente p : pacientes) {
            Triaje t = p.getHistoriaClinica().getUltimoTriaje();
            System.out.println("\nPaciente: " + p.getNombre() + " " + p.getApellido());
            System.out.println("Urgencia: " + t.getNivelUrgencia().getDescripcion());
        }
    }

    private static void realizarConsulta() {
        System.out.print("Documento del paciente: ");
        String id = teclado.nextLine();

        try {
            Paciente p = sistema.buscarPaciente(id);

            if (!p.getHistoriaClinica().tieneTriajes()) {
                System.out.println(
                        "El paciente debe tener un triaje");
                return;
            }

            Triaje t = p.getHistoriaClinica().getUltimoTriaje();
            Consulta c = new Consulta(sistema.getRegistroTriajes().size() + 1, LocalDate.now(), p, t);

            c.asignarMedico(medico);

            System.out.print("Diagnóstico: ");
            String diagnostico = teclado.nextLine();

            System.out.print("Tratamiento (puede quedar vacío): ");
            String tratamiento = teclado.nextLine();

            if (tratamiento.isBlank()) {
                System.out.println(c.cerrarConsulta(diagnostico));
            } else {
                System.out.println(
                        c.cerrarConsulta(diagnostico, tratamiento));
            }

        } catch (PacienteNoEncontradoException | ConsultaException | IllegalArgumentException e) {
            System.out.println("No se pudo realizar la consulta: " + e.getMessage());
        }
    }

    private static void consultarHistoria() {
        System.out.print("Documento del paciente: ");
        String id = teclado.nextLine();

        try {
            Paciente p = sistema.buscarPaciente(id);

            System.out.println("\n=== HISTORIA CLÍNICA ===");
            System.out.println(p.generarFicha());

            System.out.println("Antecedentes: " + p.getHistoriaClinica().getAntecedentesMedicos());

            System.out.println("Alergias: " + p.getHistoriaClinica().getAlergias());

            System.out.println("\n=== TRIAJES ===");

            for (Triaje t : p.getHistoriaClinica().getTriaje()) {
                System.out.println(t);
            }

            System.out.println("\n=== CONSULTAS ===");

            for (Consulta c : p.getHistoriaClinica().getConsulta()) {
                System.out.println(c);
            }

        } catch (PacienteNoEncontradoException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void mostrarPersonal() {
        System.out.println("\n=== PERSONAL DEL HOSPITAL ===");

        for (Empleado e : sistema.getEmpleados()) {
            System.out.println(e.obtenerRol() + "\n" + e.mostrarResumen());
            System.out.println("--------------------------");
        }
    }

    private static void guardarInformacion() throws IOException {
        try {
            gestorArchivos.guardarTodo(sistema);
            System.out.println("Información guardada correctamente");

        } catch (ArchivosSistema e) {
            System.out.println("Error al guardar: " + e.getMessage());
        }
    }

    private static void cargarInformacion() {
        try {
            gestorArchivos.cargarPacientes(sistema);
            gestorArchivos.cargarTriajes(sistema);
            gestorArchivos.cargarConsultas(sistema);

            System.out.println("Información cargada correctamente");

        } catch (ArchivosSistema | DatosDuplicadosException e) {
            System.out.println("Error al cargar: " + e.getMessage());
        }
    }    
}