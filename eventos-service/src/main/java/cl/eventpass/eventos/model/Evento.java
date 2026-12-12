package cl.eventpass.eventos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "eventos")
public class Evento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nombre;

    @Column(nullable = false)
    private String lugar;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Column(nullable = false)
    private int aforoTotal;

    /** Se modifica SOLO mediante las consultas atomicas del repositorio. */
    @Column(nullable = false)
    private int aforoDisponible;

    @Column(nullable = false)
    private int precio;

    /** Lado inverso de la relacion: un evento tiene muchas reservas (la FK vive en Reserva.evento). */
    @OneToMany(mappedBy = "evento")
    private List<Reserva> reservas = new ArrayList<>();

    protected Evento() {
        // requerido por JPA
    }

    public Evento(String nombre, String lugar, LocalDateTime fecha, int aforoTotal, int precio) {
        this.nombre = nombre;
        this.lugar = lugar;
        this.fecha = fecha;
        this.aforoTotal = aforoTotal;
        this.aforoDisponible = aforoTotal;
        this.precio = precio;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getLugar() { return lugar; }
    public LocalDateTime getFecha() { return fecha; }
    public int getAforoTotal() { return aforoTotal; }
    public int getAforoDisponible() { return aforoDisponible; }
    public int getPrecio() { return precio; }
    public List<Reserva> getReservas() { return reservas; }
}
