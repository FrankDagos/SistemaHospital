package org.jcr.entidades;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Getter
@ToString(exclude = {"citas"})
public class Sala implements Serializable {
    @Setter private Long id; // para InMemoryRepository

    private final String numero;
    private final String tipo;
    private final Departamento departamento;

    // SIN @Builder.Default
    private final List<Cita> citas = new ArrayList<>();

    @Builder
    public Sala(String numero, String tipo, Departamento departamento) {
        this.numero = validarString(numero, "El número de sala no puede ser nulo ni vacío");
        this.tipo = validarString(tipo, "El tipo de sala no puede ser nulo ni vacío");
        this.departamento = Objects.requireNonNull(departamento, "El departamento no puede ser nulo");
    }

    public void addCita(Cita cita) { this.citas.add(cita); }
    public List<Cita> getCitas() { return Collections.unmodifiableList(new ArrayList<>(citas)); }

    private String validarString(String v, String msg) {
        Objects.requireNonNull(v, msg);
        if (v.trim().isEmpty()) throw new IllegalArgumentException(msg);
        return v;
    }
}
