package org.example.models;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cliente")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = "citas")
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Integer id;

    @Column(name = "nombre", length = 80, nullable = false)
    private String nombre;

    @Column(name = "tipo", length = 30, nullable = false)
    private String tipo;

    @Column(name = "fecha_alta")
    private LocalDate fechaAlta;

    @Column(name = "persona_contacto", length = 80, nullable = false)
    private String personaContacto;

    @Column(name = "telefono_contacto", length = 20)
    private String telefonoContacto;

    @Column(name = "ultima_cita")
    private LocalDate ultimaCita;

    @OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Cita> citas = new ArrayList<>();

    public void addCita(Cita cita) {
        citas.add(cita);
        cita.setCliente(this);
        if (cita.getFecha() != null && (ultimaCita == null || cita.getFecha().isAfter(ultimaCita))) {
            ultimaCita = cita.getFecha();
        }
    }

    public void removeCita(Cita cita) {
        citas.remove(cita);
        cita.setCliente(null);
    }
}