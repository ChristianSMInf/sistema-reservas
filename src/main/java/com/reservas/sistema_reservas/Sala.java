package com.reservas.sistema_reservas;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
public class Sala {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String descripcion;
    private int capacidad;
    private boolean disponible;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "sala_equipamientos",
            joinColumns = @JoinColumn(name = "sala_id"),
            inverseJoinColumns = @JoinColumn(name = "equipamiento_id")
    )
    @JsonIgnoreProperties("salas")
    private Set<Equipamiento> equipamientos = new HashSet<>();

    public Sala() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public int getCapacidad() { return capacidad; }
    public void setCapacidad(int capacidad) { this.capacidad = capacidad; }

    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }

    public Set<Equipamiento> getEquipamientos() { return equipamientos; }
    public void setEquipamientos(Set<Equipamiento> equipamientos) { this.equipamientos = equipamientos; }
}
