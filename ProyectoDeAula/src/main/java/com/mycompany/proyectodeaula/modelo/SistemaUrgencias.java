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

    //Constructores
    public SistemaUrgencias(){
        this.pacientes = new ArrayList<>();
        this.empleados = new ArrayList<>();
        this.especialidades = new ArrayList<>();
    }
    
    public SistemaUrgencias(String nombreHospital){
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
    
    public void registrarPaciente(Paciente p1) throws DatosDuplicadosException {
        if (p1 == null) {
            throw new DatosInvalidosException("El paciente no puede ser null");
        }
        if (getPacienteByDocumento(p1.getId()) != null) {
            throw new DatosDuplicadosException("Ya existe un paciente con documento " + p1.getId());
        }
        pacientes.add(p1);
    }
    
    public Paciente buscarPaciente(String doc) throws PacienteNoEncontradoException {
        Paciente p = getPacienteByDocumento(doc);
        if (p == null) {
            throw new PacienteNoEncontradoException(doc);
        }
        return p;
    }
    
    public Paciente getPacienteByDocumento(String doc1) {
        for (Paciente p : pacientes) {
            if (p.getId()!= null && p.getId().equals(doc1)) {
                return p;
            }
        }
        return null;
    }

    public List<Paciente> getPacientes() {
        return Collections.unmodifiableList(pacientes);
    }
    
    public void contratarEmpleado(Empleado empleadoNuevo) throws DatosDuplicadosException{
        for (Empleado e : empleados) {
            if (e.getIdEmpleado() == empleadoNuevo.getIdEmpleado()
                    || (e.getId() != null && e.getId().equals(empleadoNuevo.getId()))) {
                throw new DatosDuplicadosException("Empleado ya registrado: " + empleadoNuevo.getId());
            }
        }
        empleados.add(empleadoNuevo);
    }
    
    public Empleado getEmpleadoById(int doc2){
        for(Empleado e: empleados){
            if(e.getIdEmpleado() == doc2){
                return e;
            }
        }
        return null;
    }

    public List<Empleado> getEmpleados() {
        return Collections.unmodifiableList(empleados);
    }
    
    public void addEspecialidad(Especialidad esp1) {
        especialidades.add(esp1);
    }

    public List<Especialidad> getEspecialidades() {
        return Collections.unmodifiableList(especialidades);
    }
    
    public List<Paciente> priorizarPacientes(){
        List<Paciente> lista=new ArrayList<>();
            for(Paciente p: pacientes){
                if(p.getHistoriaClinica().tieneTriajes()){
                    lista.add(p);
                }
            }
             
            lista.sort(Comparator.comparingInt((Paciente p) -> p.getHistoriaClinica().getUltimoTriaje().getNivelUrgencia().getPrioridad()).
                    thenComparing(p -> p.getHistoriaClinica().getUltimoTriaje().getFechaHora()));
           
            return lista;
    }   
    
    public synchronized int generarIdTriaje() {
        return siguienteIdTriaje++;
    }

    public synchronized void registrarTriaje(Triaje t) {
        registroTriajes.add(t);
    }

    public synchronized List<Triaje> getRegistroTriajes() {
        return new ArrayList<>(registroTriajes);
    }
}