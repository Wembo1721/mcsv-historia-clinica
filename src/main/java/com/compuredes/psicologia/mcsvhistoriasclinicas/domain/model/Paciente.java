package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
public class Paciente {
    private Integer idPa;
    private String cedula;
    private String nombres;
    private String apellidos;
    private LocalDate fechaNacimiento;
    private String telefono;
    private CodigoPais codigoPais;
    private String email;
    private String direccion;
    private String estado;
    private LocalDateTime fechaCreacion;
    private Responsable responsable;
    private String parentescoResponsable;

    public String getTelefonoFormateadoWhatsApp() {
        return formatearTelefono(this.telefono, this.codigoPais);
    }

    public String getTelefonoParaNotificacionesWhatsApp() {
        if (this.responsable != null
                && this.fechaNacimiento != null
                && this.fechaNacimiento.plusYears(18).isAfter(LocalDate.now())
                && this.responsable.getTelefono() != null
                && !this.responsable.getTelefono().isBlank()) {
            return formatearTelefono(this.responsable.getTelefono(), this.responsable.getCodigoPais());
        }

        return getTelefonoFormateadoWhatsApp();
    }

    private String formatearTelefono(String telefono, CodigoPais codigoPais) {
        if (telefono == null) return null;
        if (codigoPais == null) return telefono;

        return codigoPais.formatear(telefono);
    }
}
