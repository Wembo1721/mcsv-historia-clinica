package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.event.CitaCreadaEvent;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.event.HistoriaCreadaEvent;

public interface NotificacionEventPort {
    void publicarHistoriaCreada(HistoriaCreadaEvent event);
    void publicarCitaCreada(CitaCreadaEvent event);  // 🆕 NUEVA LÍNEA
}