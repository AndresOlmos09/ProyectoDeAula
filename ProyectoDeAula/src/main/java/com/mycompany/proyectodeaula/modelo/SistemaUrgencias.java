/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectodeaula.modelo;

import excepciones.DatosDuplicadosException;
import excepciones.DatosInvalidosException;
import excepciones.PacienteNoEncontradoException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 *
 * @author ASUS
 */
public class SistemaUrgencias {
    
    private String nombreHospital;
    private List<Paciente> pacientes;
    private List<Empleado> empleados;
    private List<Especialidad> especialidades;

    private final List<Triaje> registroTriajes = new ArrayList<>();
    private int siguienteIdTriaje = 1;

    public SistemaUrgencias() {
        this.pacientes = new ArrayList<>();
        this.empleados = new ArrayList<>();
        this.especialidades = new ArrayList<>();
    }

    public SistemaUrgencias(String nombreHospital) {
        this.nombreHospital = nombreHospital;
        this.pacientes = new ArrayList<>();
        this.empleados = new ArrayList<>();
        this.especialidades = new ArrayList<>();
    }

    public String getNombreHospital() {
        return nombreHospital;
    }

    public void setNombreHospital(String nombreHospital) {
        this.nombreHospital = nombreHospital;
    }

    public synchronized void registrarPaciente(Paciente p1)
            throws DatosDuplicadosException {

        if (p1 == null || p1.getId() == null || p1.getId().isBlank()) {

            throw new DatosInvalidosException("El paciente y su documento son obligatorios");
        }

        if (getPacienteByDocumento(p1.getId()) != null) {
            throw new DatosDuplicadosException( "Ya existe un paciente con documento "  + p1.getId());
        }

        pacientes.add(p1);
    }

    public synchronized Paciente buscarPaciente(String doc)
            throws PacienteNoEncontradoException {

        Paciente p = getPacienteByDocumento(doc);

        if (p == null) {
            throw new PacienteNoEncontradoException(doc);
        }

        return p;
    }

    
public synchronized Paciente getPacienteByDocumento(String doc1) {
    if (doc1 == null || doc1.isBlank()) {
        return null;
    }

    doc1 = doc1.trim();

    for (Paciente p : pacientes) {
        if (p.getId() != null && p.getId().trim().equals(doc1)) {
            return p;
        }
    }

    return null;
}


    public synchronized List<Paciente> getPacientes() {
        return Collections.unmodifiableList(
                new ArrayList<>(pacientes));
    }

    public synchronized void contratarEmpleado(
            Empleado empleadoNuevo)
            throws DatosDuplicadosException {

        if (empleadoNuevo == null) {
            throw new DatosInvalidosException("El empleado no puede ser null");
        }

        for (Empleado e : empleados) {
            if (e.getIdEmpleado() == empleadoNuevo.getIdEmpleado() || (e.getId() != null && e.getId().equals(empleadoNuevo.getId()))) {
                throw new DatosDuplicadosException("Empleado ya registrado: " + empleadoNuevo.getId());
            }
        }

        empleados.add(empleadoNuevo);
    }

    public synchronized Empleado getEmpleadoById(int doc2) {
        for (Empleado e : empleados) {
            if (e.getIdEmpleado() == doc2) {
                return e;
            }
        }
        return null;
    }

    public synchronized List<Empleado> getEmpleados() {
        return Collections.unmodifiableList(
                new ArrayList<>(empleados));
    }

    public synchronized void addEspecialidad(Especialidad esp1) {
        if (esp1 == null) {
            throw new DatosInvalidosException("La especialidad no puede ser null");
        }

        if (!especialidades.contains(esp1)) {
            especialidades.add(esp1);
        }
    }

    public synchronized List<Especialidad> getEspecialidades() {
        return Collections.unmodifiableList(new ArrayList<>(especialidades));
    }

    public synchronized List<Paciente> priorizarPacientes() {

        List<Paciente> lista = new ArrayList<>();

        for (Paciente p : pacientes) {
            if (p.getHistoriaClinica().tieneTriajes()) {
                lista.add(p);
            }
        }

        lista.sort(Comparator.comparingInt((Paciente p) -> p.getHistoriaClinica().getUltimoTriaje().getNivelUrgencia().getPrioridad()).
                    thenComparing(p -> p.getHistoriaClinica().getUltimoTriaje().getFechaHora(),Comparator.nullsLast(Comparator.naturalOrder())));

        return lista;
    }

    public synchronized int generarIdTriaje() {
        return siguienteIdTriaje++;
    }

    public synchronized void registrarTriaje(Triaje t) {
        if (t != null) {
            registroTriajes.add(t);
        }
    }

    public synchronized List<Triaje> getRegistroTriajes() {
        return new ArrayList<>(registroTriajes);
    }
}