package cl.eventpass.eventos.repository;

import cl.eventpass.eventos.model.Evento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface EventoRepository extends JpaRepository<Evento, Long> {

    boolean existsByNombre(String nombre);

    /** Para validar el nombre unico al actualizar, ignorando al propio evento. */
    boolean existsByNombreAndIdNot(String nombre, Long id);

    List<Evento> findAllByOrderByFechaAsc();

    /**
     * Descuento ATOMICO de aforo: la condicion "aforoDisponible >= :cantidad" se evalua dentro del
     * mismo UPDATE, por lo que nunca se vende mas que la capacidad aunque haya miles de
     * solicitudes concurrentes. Devuelve 1 si descuenta, 0 si no hay cupos.
     */
    @Modifying(clearAutomatically = true)
    @Query("update Evento e set e.aforoDisponible = e.aforoDisponible - :cantidad "
            + "where e.id = :id and e.aforoDisponible >= :cantidad")
    int descontarAforo(@Param("id") Long id, @Param("cantidad") int cantidad);

    /**
     * Actualiza los datos del evento en UN SOLO UPDATE atomico. El aforo disponible se ajusta con la
     * diferencia del aforo total (asi no se pisa un descuento concurrente de otra orden) y la condicion
     * impide dejar un aforo total menor que las entradas ya reservadas. Devuelve 1 si actualiza y 0 si el
     * evento no existe o el nuevo aforo es menor que lo ya vendido.
     */
    @Modifying(clearAutomatically = true)
    @Query("update Evento e set e.nombre = :nombre, e.lugar = :lugar, e.fecha = :fecha, "
            + "e.aforoTotal = :aforo, e.aforoDisponible = e.aforoDisponible + :aforo - e.aforoTotal, "
            + "e.precio = :precio "
            + "where e.id = :id and e.aforoDisponible + :aforo - e.aforoTotal >= 0")
    int actualizarDatos(@Param("id") Long id, @Param("nombre") String nombre, @Param("lugar") String lugar,
                        @Param("fecha") LocalDateTime fecha, @Param("aforo") int aforo,
                        @Param("precio") int precio);

    /** Devuelve cupos (compensacion) sin superar nunca el aforo total. */
    @Modifying(clearAutomatically = true)
    @Query("update Evento e set e.aforoDisponible = e.aforoDisponible + :cantidad "
            + "where e.id = :id and e.aforoDisponible + :cantidad <= e.aforoTotal")
    int devolverAforo(@Param("id") Long id, @Param("cantidad") int cantidad);
}
