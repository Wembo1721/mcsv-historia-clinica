package com.compuredes.psicologia.mcsvhistoriasclinicas.domain.service;

import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.exception.PacienteValidationException;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.exception.ResourceNotFoundException;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.Paciente;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.model.Responsable;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.in.*;
import com.compuredes.psicologia.mcsvhistoriasclinicas.domain.port.out.PacienteRepositoryPort;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class PacienteService   extends BaseCrudService<Paciente, Integer>
implements PacienteUseCase, PacienteQueryUseCase {

    private final PacienteRepositoryPort pacienteRepository;
    private final AuditoriaEstadoPacienteService auditoriaEstadoPacienteService;

    public PacienteService(PacienteRepositoryPort pacienteRepository,
                           AuditoriaEstadoPacienteService auditoriaEstadoPacienteService) {
        super(pacienteRepository);
        this.pacienteRepository = pacienteRepository;
        this.auditoriaEstadoPacienteService = auditoriaEstadoPacienteService;
    }

    private Paciente cambiarEstado(Paciente paciente, String nuevoEstado, String origenAuditoria) {
        String estadoAnterior = paciente.getEstado();
        paciente.setEstado(nuevoEstado);

        // Guardar cambios
        Paciente actualizado = pacienteRepository.guardar(paciente);

        // Registrar cambio en auditoría
        auditoriaEstadoPacienteService.registrarCambio(
                actualizado.getIdPa(),        // id del paciente
                estadoAnterior,
                actualizado.getEstado(),
                origenAuditoria
        );

        return actualizado;
    }


    @Override
    protected Paciente merge(Paciente actual, Paciente cambios) {
        actual.setCedula(cambios.getCedula());
        actual.setNombres(cambios.getNombres());
        actual.setApellidos(cambios.getApellidos());
        actual.setFechaNacimiento(cambios.getFechaNacimiento());
        actual.setTelefono(cambios.getTelefono());
        actual.setCodigoPais(cambios.getCodigoPais());
        actual.setEmail(cambios.getEmail());
        actual.setDireccion(cambios.getDireccion());
        actual.setEstado(cambios.getEstado());
        actual.setResponsable(mergeResponsable(actual.getResponsable(), cambios.getResponsable()));
        actual.setParentescoResponsable(cambios.getParentescoResponsable());
        return actual;
    }

    private Responsable mergeResponsable(Responsable actual, Responsable cambios) {
        if (cambios == null) {
            return null;
        }
        if (actual == null) {
            return cambios;
        }

        actual.setCedula(cambios.getCedula());
        actual.setNombres(cambios.getNombres());
        actual.setApellidos(cambios.getApellidos());
        actual.setFechaNacimiento(cambios.getFechaNacimiento());
        actual.setTelefono(cambios.getTelefono());
        actual.setCodigoPais(cambios.getCodigoPais());
        actual.setEmail(cambios.getEmail());
        actual.setDireccion(cambios.getDireccion());
        return actual;
    }

    @Override
    public Optional<Paciente> actualizar(Integer id, Paciente cambios) {
        return pacienteRepository.buscarPorId(id).map(actual -> {
            Paciente actualizado = merge(actual, cambios);
            normalizarYValidarResponsable(actualizado);
            return pacienteRepository.guardar(actualizado);
        });
    }

   @Override
   public Paciente crear(Paciente paciente) {
       paciente.setFechaCreacion(LocalDateTime.now());
       normalizarYValidarResponsable(paciente);

       // Estado por defecto: ACTIVO
       if (paciente.getEstado() == null || paciente.getEstado().isBlank()) {
           paciente.setEstado("ACTIVO");
       }

       return super.crear(paciente);
   }

   private void normalizarYValidarResponsable(Paciente paciente) {
       LocalDate fechaNacimiento = paciente.getFechaNacimiento();
       if (fechaNacimiento == null) {
           throw new PacienteValidationException("La fecha de nacimiento del paciente es obligatoria.");
       }

       LocalDate hoy = LocalDate.now();
       if (fechaNacimiento.isAfter(hoy)) {
           throw new PacienteValidationException("La fecha de nacimiento del paciente no puede ser futura.");
       }

       boolean esMenor = fechaNacimiento.plusYears(18).isAfter(hoy);
       if (!esMenor) {
           paciente.setResponsable(null);
           paciente.setParentescoResponsable(null);
           return;
       }

       Responsable responsable = paciente.getResponsable();
       if (responsable == null
               || esVacio(responsable.getCedula())
               || esVacio(responsable.getNombres())
               || esVacio(responsable.getApellidos())
               || responsable.getFechaNacimiento() == null
               || esVacio(responsable.getTelefono())
               || esVacio(responsable.getEmail())) {
           throw new PacienteValidationException(
                   "Para registrar a un paciente menor de edad se requieren los datos de identificación y contacto de su responsable."
           );
       }
       if (esVacio(paciente.getParentescoResponsable())) {
           throw new PacienteValidationException(
                   "Para registrar a un paciente menor de edad se debe indicar el parentesco con su responsable."
           );
       }

       if (responsable.getFechaNacimiento().isAfter(hoy)) {
           throw new PacienteValidationException("La fecha de nacimiento del responsable no puede ser futura.");
       }
   }

   private boolean esVacio(String valor) {
       return valor == null || valor.isBlank();
   }
    @Override
    public Optional<Paciente> buscarPorCedula(String cedula) {
        return pacienteRepository.buscarPorCedula(cedula);
    }

    @Override
    public List<Paciente> buscarPorApellidos(String apellidos) {
        return pacienteRepository.buscarPorApellidos(apellidos);
    }

    @Override
    public Paciente cambiarEstadoPorId(Integer id, String nuevoEstado, String origenAuditoria) {
        Paciente paciente = pacienteRepository.buscarPorId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente", "id", id.toString()));

        return cambiarEstado(paciente, nuevoEstado, origenAuditoria);
    }

    @Override
    public Paciente cambiarEstadoPorCedula(String cedula, String nuevoEstado, String origenAuditoria) {
        Paciente paciente = pacienteRepository.buscarPorCedula(cedula)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente", "cedula", cedula));

        return cambiarEstado(paciente, nuevoEstado, origenAuditoria);
    }

    @Override
    public List<Paciente> listarEnTratamiento() {
        return pacienteRepository.listarEnTratamiento();
    }

}
