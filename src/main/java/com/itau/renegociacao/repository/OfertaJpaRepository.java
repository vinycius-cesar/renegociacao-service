package com.itau.renegociacao.repository;

import com.itau.renegociacao.entity.OfertaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OfertaJpaRepository extends JpaRepository<OfertaEntity, String> {

    List<OfertaEntity> findByClienteId(String clienteId);
}
