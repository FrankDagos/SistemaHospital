package org.jcr.entidades;

import lombok.Builder;
import lombok.Getter;
import lombok.Getter;
import lombok.ToString;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Getter
@ToString(exclude = {"paciente"})
public class HistoriaClinica implements Serializable {
    private final String numeroHistoria;
    private final Paciente paciente;
    private final LocalDateTime fechaCreacion;

    // SIN @Builder.Default
    private final List<String> diagnosticos = new ArrayList<>();
    private final List<String> tratamientos = new ArrayList<>();
    private final List<String> alergias = new ArrayList<>();

    @Builder
    public HistoriaClinica(Paciente paciente) {
        this.paciente = Objects.requireNonNull(paciente, "El paciente no puede ser nulo");
        this.fechaCreacion = LocalDateTime.now();
        this.numeroHistoria = "HC-" + paciente.getDni() + "-" + fechaCreacion.getYear();
    }

    public void agregarDiagnostico(String d) { if (d != null && !d.trim().isEmpty()) diagnosticos.add(d); }
    public void agregarTratamiento(String t) { if (t != null && !t.trim().isEmpty()) tratamientos.add(t); }
    public void agregarAlergia(String a)      { if (a != null && !a.trim().isEmpty()) alergias.add(a); }

    public List<String> getDiagnosticos() { return Collections.unmodifiableList(diagnosticos); }
    public List<String> getTratamientos() { return Collections.unmodifiableList(tratamientos); }
    public List<String> getAlergias()     { return Collections.unmodifiableList(alergias); }
}
