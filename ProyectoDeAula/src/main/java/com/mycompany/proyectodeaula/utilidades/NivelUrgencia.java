/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectodeaula.utilidades;

/**
 *
 * @author Usuario
 */
public enum NivelUrgencia {
    ROJO("Atención inmediata", 1),
    AMARILLO("Urgente", 2),
    VERDE("No urgente", 3);
    
    private final String descripcion;
    private final int prioridad;

    NivelUrgencia(String descripcion, int prioridad) {
        this.descripcion = descripcion;
        this.prioridad = prioridad;
    }

    public String getDescripcion() {
        return descripcion;
    }
    
    public int getPrioridad() {
        return prioridad;
    }
    
}
