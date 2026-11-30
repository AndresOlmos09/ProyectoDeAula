package com.mycompany.proyectodeaula.modelo;

import com.mycompany.proyectodeaula.utilidades.NivelUrgencia;
import excepciones.DatosInvalidosException;
import interfaces.ConvertirACsv;
import java.time.LocalDateTime;

/**
 *
 * @author ASUS
 */

public class Triaje implements ConvertirACsv {
    private static final String[] SINTOMAS_ALARMA = {
        "dificultad para respirar", "dolor en el pecho", "inconsciente",
        "convulsion", "convulsión", "sangrado abundante"
    };

    private int idTriaje;
    private LocalDateTime fechaHora;
    private String sintomasReportados;
    private NivelUrgencia nivelUrgencia;
    private String presionArterial;
    private double temperatura;
    private int frecuenciaCardiaca;

    public Triaje() {
    }

    public Triaje(int idTriaje, LocalDateTime fechaHora, String sintomasReportados, NivelUrgencia nivelUrgencia,
                  String presionArterial, double temperatura, int frecuenciaCardiaca) {
        this.idTriaje = idTriaje;
        this.fechaHora = fechaHora;
        this.sintomasReportados = sintomasReportados;
        this.nivelUrgencia = nivelUrgencia;
        this.presionArterial = presionArterial;
        this.temperatura = temperatura;
        this.frecuenciaCardiaca = frecuenciaCardiaca;
        
        validar();

        if (nivelUrgencia == null) {
            throw new DatosInvalidosException(
                    "El nivel de urgencia no puede ser null");
        }

        this.nivelUrgencia = clasificarUrgencia();
    }

    public Triaje(int idTriaje, LocalDateTime fechaHora, String sintomasReportados, String presionArterial,
                  double temperatura, int frecuenciaCardiaca) {
        this.idTriaje = idTriaje;
        this.fechaHora = fechaHora;
        this.sintomasReportados = sintomasReportados;
        this.presionArterial = presionArterial;
        this.temperatura = temperatura;
        this.frecuenciaCardiaca = frecuenciaCardiaca;
        validar();
        clasificarUrgencia();
    }

   public int getIdTriaje() {
        return idTriaje;
    }

    public void setIdTriaje(int idTriaje) {
        this.idTriaje = idTriaje;
    }
    
    public LocalDateTime getFechaHora() {
        return fechaHora; 
    }
    
    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public String getSintomasReportados() {
        return sintomasReportados;
    }

    public void setSintomasReportados(String sintomasReportados) {
        this.sintomasReportados = sintomasReportados;
    }

    public NivelUrgencia getNivelUrgencia() {
        return nivelUrgencia;
    }
    
    public void setNivelUrgencia(NivelUrgencia nivelUrgencia){
        
        if (nivelUrgencia == null) {
            throw new DatosInvalidosException(
                    "El nivel de urgencia no puede ser null");
        }
        
        this.nivelUrgencia=nivelUrgencia;
    }

    public String getPresionArterial() {
        return presionArterial;
    }

    public void setPresionArterial(String presionArterial) {
        this.presionArterial = presionArterial;
        validar();
        clasificarUrgencia();
    }
    
    public double getTemperatura() { 
        return temperatura; 
    }
    
    public void setTemperatura(double temperatura) {
        this.temperatura = temperatura; 
        validar();
        clasificarUrgencia();
    }
    
    public int getFrecuenciaCardiaca() {
        return frecuenciaCardiaca; 
    }
    
    public void setFrecuenciaCardiaca(int frecuenciaCardiaca) {
        this.frecuenciaCardiaca = frecuenciaCardiaca; 
        validar();
        clasificarUrgencia();
    }
    
    private void validar() {
        if (temperatura < 30 || temperatura > 45|| Double.isNaN(temperatura)
                || Double.isInfinite(temperatura)){
            throw new DatosInvalidosException("Temperatura fuera de rango (30-45 °C): " + temperatura);
        }
        if (frecuenciaCardiaca < 20 || frecuenciaCardiaca > 250) {
            throw new DatosInvalidosException("Frecuencia cardíaca fuera de rango (20-250 lpm): " + frecuenciaCardiaca);
        }
        
        if (fechaHora != null && fechaHora.isAfter(LocalDateTime.now())) {
            throw new DatosInvalidosException(
                    "La fecha del triaje no puede ser futura");
        }
        
        parsearPresion(); 
    }

    private int[] parsearPresion() {
        if (presionArterial == null) {
            throw new DatosInvalidosException("La presión arterial no puede ser null");
        }
        String[] partes = presionArterial.trim().split("/");
        if (partes.length != 2) {
            throw new DatosInvalidosException("Presión inválida (use sistólica/diastólica): " + presionArterial);
        }
        try {
            int sistolica = Integer.parseInt(partes[0].trim());
            int diastolica = Integer.parseInt(partes[1].trim());
            if (sistolica <= 0 || diastolica <= 0 || diastolica > sistolica|| sistolica > 300 || diastolica > 200) {
                throw new DatosInvalidosException("Valores de presión incoherentes: " + presionArterial);
            }
            return new int[]{sistolica, diastolica};
            
        } catch (NumberFormatException e) {
            throw new DatosInvalidosException("Presión con valores no numéricos: " + presionArterial, e);
        }
    }

    private boolean contieneSintomaAlarma() {
        if (sintomasReportados == null) {
            return false;
        }
        String texto = sintomasReportados.toLowerCase();
        for (String s : SINTOMAS_ALARMA) {
            if (texto.contains(s)) {
                return true;
            }
        }
        return false;
    }

    public NivelUrgencia clasificarUrgencia() {
        int[] pa = parsearPresion();
        int sistolica = pa[0];
        int diastolica = pa[1];

        if (temperatura >= 39.5 || temperatura < 35.0
                || frecuenciaCardiaca > 120 || frecuenciaCardiaca < 40
                || sistolica < 90 || sistolica >= 180
                || contieneSintomaAlarma()) {
            nivelUrgencia = NivelUrgencia.ROJO;
        } else if (temperatura >= 38.0 || frecuenciaCardiaca > 100
                || sistolica >= 140 || diastolica >= 90) {
            nivelUrgencia = NivelUrgencia.AMARILLO;
        } else {
            nivelUrgencia = NivelUrgencia.VERDE;
        }
        return nivelUrgencia;
    }
    
    @Override
    public String toString() {
        return "Triaje #" + idTriaje + "\n" 
                + "Nivel de Urgencia: " + nivelUrgencia + "\n" 
                + "Síntomas: " + sintomasReportados + "\n" 
                + "Presion Arterial: " + presionArterial + "\n" 
                + "Temperatura: " + temperatura + " °C" + "\n" 
                + "Frecuencia Cardíaca: " + frecuenciaCardiaca + " lpm";
    }
    
    public boolean esUrgente() {
        return nivelUrgencia == NivelUrgencia.ROJO || nivelUrgencia == NivelUrgencia.AMARILLO;
    }

    @Override
    public String convertirCsv() {
        return idTriaje + "," + fechaHora + "," + limpiar(sintomasReportados) + "," + nivelUrgencia + "," + limpiar(presionArterial) + "," + temperatura + "," + frecuenciaCardiaca;
    }
   
}