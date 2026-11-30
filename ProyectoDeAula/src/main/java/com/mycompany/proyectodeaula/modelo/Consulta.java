/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.proyectodeaula.modelo;

import com.mycompany.proyectodeaula.utilidades.EstadoConsulta;
import excepciones.ConsultaException;
import excepciones.DatosInvalidosException;
import interfaces.ConvertirACsv;
import interfaces.Identificable;
import java.time.LocalDate;

/**
 *
 * @author MI EQUIPO
 */
public class Consulta implements ConvertirACsv, Identificable {

    private int idConsulta;
    private LocalDate fecha;
    private String diagnostico;
    private String tratamiento;
    private EstadoConsulta estado;
    private Paciente paciente;
    private Medico medico;
    private Triaje triaje;
    private HistoriaClinica historiaClinica;

    public Consulta() {
        this.estado = EstadoConsulta.ABIERTA;
    }

    public Consulta(int idConsulta, LocalDate fecha,
                    Paciente paciente, Triaje triaje) {

        if (paciente == null) {
            throw new DatosInvalidosException(
                    "La consulta requiere un paciente");
        }

        if (triaje == null
                || !paciente.getHistoriaClinica()
                        .getTriaje().contains(triaje)) {

            throw new DatosInvalidosException(
                    "El triaje no pertenece a este paciente");
        }
        this.idConsulta = idConsulta;
        this.fecha = fecha;
        this.paciente = paciente;
        this.triaje = triaje;
        this.estado = EstadoConsulta.ABIERTA;
        this.historiaClinica = paciente.getHistoriaClinica();
        this.historiaClinica.addConsulta(this);
    }

    public int getIdConsulta() {
        return idConsulta;
    }

    public void setIdConsulta(int idConsulta) {
        this.idConsulta = idConsulta;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate Fecha) {
        this.fecha = Fecha;
    }

    public String getDiagnostico() {
        return diagnostico;
    }

    public String getTratamiento() {
        return tratamiento;
    }

    public EstadoConsulta getEstado() {
        return estado;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        if (paciente == null) {
            throw new DatosInvalidosException("El paciente no puede ser null");
        }

        if (this.paciente != null) {
            throw new DatosInvalidosException("La consulta ya tiene un paciente asignado");
        }

        this.paciente = paciente;
        this.historiaClinica = paciente.getHistoriaClinica();
        this.historiaClinica.addConsulta(this);
    }

    public Medico getMedico() {
        return medico;
    }

    public Triaje getTriaje() {
        return triaje;
    }

    public HistoriaClinica getHistoriaClinica() {
        return historiaClinica;
    }

    public void asignarMedico(Medico medico) {
        if (medico == null) {
            throw new DatosInvalidosException("El medico no puede ser null");
        }

        if (this.medico != null) {
            throw new DatosInvalidosException("La consulta ya tiene un médico asignado");
        }

        if (estado == EstadoConsulta.CERRADA) {
            throw new DatosInvalidosException(
                    "No se puede asignar un médico a una consulta cerrada");
        }

        this.medico = medico;
        medico.addConsultas(this);
    }

    private void verificarAbierta() throws ConsultaException {
        if (estado == EstadoConsulta.CERRADA) {
            throw new ConsultaException(
                    "La consulta " + idConsulta + " ya está cerrada");
        }
    }

    public void registrarDiagnostico(String diagnostico)
            throws ConsultaException {

        verificarAbierta();

        if (diagnostico == null || diagnostico.isEmpty()) {
            throw new ConsultaException(
                    "El diagnóstico no puede estar vacío");
        }

        this.diagnostico = diagnostico;
    }

    public void registrarDiagnostico(
            String diagnostico, String tratamiento)
            throws ConsultaException {

        registrarDiagnostico(diagnostico);

        this.tratamiento = tratamiento;
    }

    public String cerrarConsulta() throws ConsultaException {
        verificarAbierta();
        if (paciente == null || medico == null || triaje == null) {
            throw new ConsultaException("La consulta necesita paciente, médico y triaje");
        }

        if (diagnostico == null || diagnostico.isEmpty()) {
            throw new ConsultaException("No se puede cerrar sin diagnóstico");
        }

        estado = EstadoConsulta.CERRADA;

        String t;

        if (tratamiento == null || tratamiento.isEmpty()) {
            t = "Sin tratamiento";
        } else {
            t = tratamiento;
        }
        return "Consulta cerrada. Diagnóstico: " + diagnostico + ". Tratamiento: " + t;
    }

    public String cerrarConsulta(String diagnostico) throws ConsultaException {
            registrarDiagnostico(diagnostico);
            return cerrarConsulta();
    }

    public String cerrarConsulta(String diagnostico, String tratamiento) throws ConsultaException {
        registrarDiagnostico(diagnostico, tratamiento);
        return cerrarConsulta();
    }

    @Override
    public String toString() {
        String nombrePaciente;

        if (paciente != null) {
            nombrePaciente = paciente.nombreCompleto();
        } else {
            nombrePaciente = "Sin paciente";
        }

        return "Consulta: " + idConsulta + "\nFecha: " + fecha + "\nPaciente: " + nombrePaciente
                + "\nEstado: " + estado.getDescripcion();
    }

    @Override
    public String convertirCsv() {
        String idPaciente = "";
        if (paciente != null) {
            idPaciente = paciente.getId();
        }

        String idMedico = "";
        if (medico != null) {
            idMedico = medico.getId();
        }

        return idConsulta + "," + fecha + "," + limpiar(idPaciente) + "," + limpiar(idMedico) + ","
                + estado + "," + limpiar(diagnostico) + "," + limpiar(tratamiento);
    }

    @Override
    public String obtenerIdentificador() {
        return String.valueOf(idConsulta);
    }
}