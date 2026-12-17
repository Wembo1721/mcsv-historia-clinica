package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out;

import java.util.List;

public interface WhatsappPort {
    void enviarNotificacionCita(String to, List<String> parametros);
    void enviarNotificacionHistoria(String to, List<String> parametros);
}
