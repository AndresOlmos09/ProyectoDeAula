/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectodeaula.modelo;

import java.time.LocalDateTime;
import excepciones.DatosInvalidosException;

/**
 *
 * @author MI EQUIPO
 */
public class TriajeConcurrencia implements Runnable{
    
    private Enfermero enfermero;
    private Paciente paciente;
    private int idTriaje;
    private String sintomas;
    private String presion;
    private double temperatura;
    private int frecuencia;
    private SistemaUrgencias sistema;
    
    public TriajeConcurrencia(Enfermero enfermero, Paciente paciente, int idTriaje, String sintomas, String presion, double temperatura, int frecuencia) {
        this.enfermero = enfermero;
        this.paciente = paciente;
        this.idTriaje = idTriaje;
        this.sintomas = sintomas;
        this.presion = presion;
        this.temperatura = temperatura;
        this.frecuencia = frecuencia;
    }
    
    public TriajeConcurrencia(
            Enfermero enfermero,
            Paciente paciente,
            int idTriaje,
            String sintomas,
            String presion,
            double temperatura,
            int frecuencia,
            SistemaUrgencias sistema) {

        this.enfermero = enfermero;
        this.paciente = paciente;
        this.idTriaje = idTriaje;
        this.sintomas = sintomas;
        this.presion = presion;
        this.temperatura = temperatura;
        this.frecuencia = frecuencia;
        this.sistema = sistema;
    }

    @Override
    public void run() {

        try {
            if (enfermero == null || paciente == null) {
                throw new DatosInvalidosException(
                        "El enfermero y el paciente son obligatorios");
            }

            System.out.println(
                    enfermero.getNombre()
                    + " inició el triaje de "
                    + paciente.getNombre());

            Thread.sleep(3000);

            Triaje t = paciente.getHistoriaClinica().addTriaje(
                    idTriaje,
                    LocalDateTime.now(),
                    sintomas,
                    presion,
                    temperatura,
                    frecuencia
            );

            enfermero.addTriaje(t);

            if (sistema != null) {
                sistema.registrarTriaje(t);
            }

            System.out.println(
                    enfermero.getNombre()
                    + " finalizó el triaje de "
                    + paciente.getNombre());

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.out.println(
                    "Triaje interrumpido para "
                    + (paciente != null
                    ? paciente.getNombre() : "paciente desconocido"));

        } catch (DatosInvalidosException e) {

            System.out.println(
                    "Triaje inválido para "
                    + (paciente != null
                    ? paciente.getNombre() : "paciente desconocido")
                    + ": " + e.getMessage());
        }
    }  
}