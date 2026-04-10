package com.itau.renegociacao.repository;

import com.itau.renegociacao.entity.DividaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DividaJpaRepository extends JpaRepository<DividaEntity, String> {

    List<DividaEntity> findByClienteId(String clienteId);
}
