/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectodeaula.modelo;

import com.mycompany.proyectodeaula.utilidades.TurnoEnfermero;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 *
 * @author ASUS
 */
public class Enfermero extends Empleado{
    
   private TurnoEnfermero turno;
   private List<Triaje> triajes = new ArrayList<>();

    public Enfermero() {
        this.triajes = new ArrayList<>();
    }
   
    public Enfermero(int idEmpleado, String cargo, String nombre, String apellido, String id, LocalDate fechanacimiento, TurnoEnfermero turno) {
        super(idEmpleado, cargo, nombre, apellido, id, fechanacimiento);
        this.turno = turno;
        this.triajes = new ArrayList<>();
    }

    public TurnoEnfermero getTurno() {
        return turno;
    }

    public void setTurno(TurnoEnfermero turno) {
        this.turno = turno;
    }

    public synchronized List<Triaje> getTriajes() {
        return Collections.unmodifiableList(
                new ArrayList<>(triajes));
    }
    
     public synchronized void addTriaje(Triaje t) {
        if (t != null) {
            triajes.add(t);
        }
    }
    
    @Override
    public String obtenerRol(){
        return "Enfermero";
    }

    @Override
    public String mostrarResumen() {
        String t;
        if(turno != null) {
            t = turno.getDescripcion();
        }else {
            t = "Sin turno";
        }
        
        return "Enfermero(a) " + nombreCompleto() + "\nTurno: " + t + "\nTriajes realizados: " + triajes.size();
    }
    
}
