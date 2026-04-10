package com.itau.renegociacao.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "divida")
public class DividaEntity {

    @Id
    private String id;

    @Column(name = "cliente_id", nullable = false)
    private String clienteId;

    @Column(name = "nome_cliente")
    private String nomeCliente;

    @Column(nullable = false)
    private String produto;

    @Column(name = "valor_original", nullable = false)
    private BigDecimal valorOriginal;

    @Column(name = "valor_atualizado", nullable = false)
    private BigDecimal valorAtualizado;

    @Column(name = "data_vencimento")
    private LocalDate dataVencimento;

    @Column(name = "dias_atraso")
    private int diasAtraso;

    @Column(nullable = false)
    private String status;
}
