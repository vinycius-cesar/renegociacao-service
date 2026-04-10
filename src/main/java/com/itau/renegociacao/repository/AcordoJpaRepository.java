package com.itau.renegociacao.repository;

import com.itau.renegociacao.entity.AcordoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AcordoJpaRepository extends JpaRepository<AcordoEntity, String> {
}
