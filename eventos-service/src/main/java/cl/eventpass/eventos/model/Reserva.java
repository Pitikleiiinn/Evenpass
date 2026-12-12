package cl.eventpass.eventos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Cupos reservados para una orden. La clave primaria es el id de la orden, lo que hace la
 * reserva IDEMPOTENTE: si SQS entrega el mismo mensaje dos veces, el aforo se descuenta una sola vez.
 */
@Entity
@Table(name = "reservas")
public class Reserva {

    @Id
    @Column(length = 64)
    private String ordenId;

    /** Muchas reservas pertenecen a un evento (FK evento_id; la misma columna que antes guardaba el id suelto). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "evento_id", nullable = false)
    private Evento evento;

    @Column(nullable = false)
    private int cantidad;

    @Column(nullable = false)
    private Instant creadaEn;

    protected Reserva() {
        // requerido por JPA
    }

    public Reserva(String ordenId, Evento evento, int cantidad) {
        this.ordenId = ordenId;
        this.evento = evento;
        this.cantidad = cantidad;
        this.creadaEn = Instant.now();
    }

    public String getOrdenId() { return ordenId; }
    public Evento getEvento() { return evento; }
    /** Atajo para no cargar el evento completo: devuelve solo su id. */
    public Long getEventoId() { return evento.getId(); }
    public int getCantidad() { return cantidad; }
    public Instant getCreadaEn() { return creadaEn; }
}
