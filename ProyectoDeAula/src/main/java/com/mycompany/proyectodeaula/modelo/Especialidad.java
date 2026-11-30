/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectodeaula.modelo;

import excepciones.DatosInvalidosException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author Emily
 */
public class Especialidad {

    private String nombreEspecialidad;
    private String descripcion;
    private List<Medico> medicos;

    public Especialidad() {
        this.medicos = new ArrayList<>();
    }

    public Especialidad(String nombreEspecialidad, String descripcion) {
        this.nombreEspecialidad = nombreEspecialidad;
        this.descripcion = descripcion;
        this.medicos = new ArrayList<>();
    }

    public String getNombreEspecialidad() {
        return nombreEspecialidad;
    }

    public void setNombreEspecialidad(String nombreEspecialidad) {
        this.nombreEspecialidad = nombreEspecialidad;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public List<Medico> getMedicos() {
        return Collections.unmodifiableList(
                new ArrayList<>(medicos));
    }

    public void addMedico(Medico m) {
        if (m == null) {
            throw new DatosInvalidosException(
                    "El medico no puede ser null");
        }

        if (medicos.contains(m)) {
            throw new DatosInvalidosException(
                    "El medico ya pertenece a esta especialidad");
        }

        if (m.getEspecialidad() != null
                && m.getEspecialidad() != this) {

            throw new DatosInvalidosException(
                    "El medico ya pertenece a "
                    + m.getEspecialidad().getNombreEspecialidad());
        }

        medicos.add(m);
        m.setEspecialidad(this);
    }

    public Optional<Medico> getMedicoByNumeroColegiado(String nc) {
        for (Medico m : medicos) {
            if (m.getNumeroColegiado() != null
                    && m.getNumeroColegiado().equals(nc)) {
                return Optional.of(m);
            }
        }

        return Optional.empty();
    }
}