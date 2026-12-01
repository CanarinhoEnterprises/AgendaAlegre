package br.ufes.reserva_espacos.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.ufes.reserva_espacos.entity.RestricaoReserva;

public interface RestricaoReservaRepository extends JpaRepository<RestricaoReserva, Integer> {
    List<RestricaoReserva> findByTipoEspaco_IdTipoEspaco(Integer idTipoEspaco);

    List<RestricaoReserva> findByTipoEspaco_IdTipoEspacoAndAtivaTrue(Integer idTipoEspaco);
}
