package com.reservas.sistema_reservas;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findByUsuarioId(Long usuarioId);

    void deleteByUsuarioId(Long usuarioId);

    @Query("""
            SELECT r FROM Reserva r
            WHERE r.sala.id = :salaId
            AND r.fecha = :fecha
            AND r.horaInicio < :horaFin
            AND r.horaFin > :horaInicio
            """)
    List<Reserva> buscarReservasSuperpuestas(@Param("salaId") Long salaId,
                                             @Param("fecha") LocalDate fecha,
                                             @Param("horaInicio") LocalTime horaInicio,
                                             @Param("horaFin") LocalTime horaFin);

    @Query("""
            SELECT r FROM Reserva r
            WHERE r.sala.id = :salaId
            AND r.fecha = :fecha
            AND r.id <> :reservaId
            AND r.horaInicio < :horaFin
            AND r.horaFin > :horaInicio
            """)
    List<Reserva> buscarReservasSuperpuestasEditando(@Param("reservaId") Long reservaId,
                                                     @Param("salaId") Long salaId,
                                                     @Param("fecha") LocalDate fecha,
                                                     @Param("horaInicio") LocalTime horaInicio,
                                                     @Param("horaFin") LocalTime horaFin);
}
