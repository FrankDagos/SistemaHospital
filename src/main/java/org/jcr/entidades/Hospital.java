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
@ToString(exclude = {"departamentos", "pacientes"})
public class Hospital implements Serializable {
    @Setter private Long id; // para InMemoryRepository

    private final String nombre;
    private final String direccion;
    private final String telefono;

    // SIN @Builder.Default (porque el @Builder está en el constructor)
    private final List<Departamento> departamentos = new ArrayList<>();
    private final List<Paciente> pacientes = new ArrayList<>();

    @Builder
    public Hospital(String nombre, String direccion, String telefono) {
        this.nombre = validarString(nombre, "El nombre del hospital no puede ser nulo ni vacío");
        this.direccion = validarString(direccion, "La dirección no puede ser nula ni vacía");
        this.telefono = validarString(telefono, "El teléfono no puede ser nulo ni vacío");
    }

    public void agregarDepartamento(Departamento departamento) {
        if (departamento != null) {
            departamento.setHospital(this);
        }
    }

    public void agregarPaciente(Paciente paciente) {
        if (paciente != null) {
            paciente.setHospital(this);
        }
    }

    public List<Departamento> getDepartamentos() { return Collections.unmodifiableList(departamentos); }
    public List<Paciente> getPacientes() { return Collections.unmodifiableList(pacientes); }

    // helpers internos
    List<Departamento> getInternalDepartamentos() { return departamentos; }
    List<Paciente> getInternalPacientes() { return pacientes; }

    private String validarString(String v, String msg) {
        Objects.requireNonNull(v, msg);
        if (v.trim().isEmpty()) throw new IllegalArgumentException(msg);
        return v;
    }
}
