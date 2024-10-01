package com.ufcg.psoft.commerce.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ufcg.psoft.commerce.model.Entregador;

public interface EntregadorRepository extends JpaRepository<Entregador, Long> {
    List<Entregador> findAllByEstabelecimentosId(Long estabelecimentoId);

    Optional<Entregador> findByIdAndEstabelecimentosId(Long id, Long estabelecimentoId);

    boolean existsByIdAndEstabelecimentosId(Long id, Long estabelecimentoId);
}
