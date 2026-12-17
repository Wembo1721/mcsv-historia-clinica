package com.compuredes.psicologia.mcsvhistoriasclinicas.infrastructure.adapter.out.persistence;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class ResponsableDocumentoBackfill implements ApplicationRunner {
    private static final Logger logger = LoggerFactory.getLogger(ResponsableDocumentoBackfill.class);

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        int forms = entityManager.createNativeQuery("""
                UPDATE fichas_clinicas_psicologicas documento
                SET responsable_id = paciente.responsable_id
                FROM pacientes paciente
                WHERE documento.paciente_id = paciente.id_pa
                  AND documento.responsable_id IS NULL
                  AND paciente.responsable_id IS NOT NULL
                """).executeUpdate();

        if (forms > 0) {
            logger.info("Responsables enlazados en fichas clínicas existentes: {}.", forms);
        }
    }
}
