package com.biblioteca.repository;
import com.biblioteca.model.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ReservaRepository extends JpaRepository<Reserva, Long> {
    List<Reserva> findByUsuarioIdOrderByDataReservaDesc(Long usuarioId);
    boolean existsByLivroIdAndStatus(Long livroId, String status);
}
