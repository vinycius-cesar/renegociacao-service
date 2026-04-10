package com.itau.renegociacao.service;

import com.itau.renegociacao.api.model.*;
import com.itau.renegociacao.entity.DividaEntity;
import com.itau.renegociacao.entity.OfertaEntity;
import com.itau.renegociacao.repository.DividaJpaRepository;
import com.itau.renegociacao.repository.OfertaJpaRepository;
import com.itau.renegociacao.service.impl.RenegociacaoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RenegociacaoServiceTest {

    @Mock
    private DividaJpaRepository dividaJpaRepository;

    @Mock
    private OfertaJpaRepository ofertaJpaRepository;

    @InjectMocks
    private RenegociacaoServiceImpl renegociacaoService;

    private List<DividaEntity> mockDividas;

    @BeforeEach
    void setUp() {
        mockDividas = List.of(
                DividaEntity.builder()
                        .id("DIV-001")
                        .clienteId("CLI-001")
                        .nomeCliente("Joao Silva")
                        .produto("CARTAO_CREDITO")
                        .valorOriginal(new BigDecimal("2500.00"))
                        .valorAtualizado(new BigDecimal("3200.00"))
                        .dataVencimento(LocalDate.now().minusDays(90))
                        .diasAtraso(90)
                        .status("EM_ATRASO")
                        .build(),
                DividaEntity.builder()
                        .id("DIV-002")
                        .clienteId("CLI-001")
                        .nomeCliente("Joao Silva")
                        .produto("CREDITO_PESSOAL")
                        .valorOriginal(new BigDecimal("5000.00"))
                        .valorAtualizado(new BigDecimal("6800.00"))
                        .dataVencimento(LocalDate.now().minusDays(120))
                        .diasAtraso(120)
                        .status("NEGATIVADO")
                        .build()
        );
    }

    @Test
    @DisplayName("Deve listar e agrupar dividas do cliente")
    void deveListarDividasDoCliente() {
        when(dividaJpaRepository.findByClienteId("CLI-001")).thenReturn(mockDividas);

        AgrupamentoDividaResponse response = renegociacaoService.listarDividas("CLI-001");

        assertThat(response).isNotNull();
        assertThat(response.getClienteId()).isEqualTo("CLI-001");
        assertThat(response.getNomeCliente()).isEqualTo("Joao Silva");
        assertThat(response.getQuantidadeDividas()).isEqualTo(2);
        assertThat(response.getTotalDivida()).isEqualTo(10000.00);
        assertThat(response.getDividas()).hasSize(2);
    }

    @Test
    @DisplayName("Deve simular planos de renegociacao com 4 opcoes")
    void deveSimularRenegociacaoComQuatroPlanos() {
        SimulacaoRequest request = new SimulacaoRequest()
                .clienteId("CLI-001")
                .dividaIds(List.of("DIV-001", "DIV-002"));

        when(dividaJpaRepository.findAllById(List.of("DIV-001", "DIV-002"))).thenReturn(mockDividas);

        SimulacaoResponse response = renegociacaoService.simularRenegociacao(request);

        assertThat(response).isNotNull();
        assertThat(response.getClienteId()).isEqualTo("CLI-001");
        assertThat(response.getTotalDividaOriginal()).isEqualTo(10000.00);
        assertThat(response.getPlanos()).hasSize(4);
    }

    @Test
    @DisplayName("Deve aplicar desconto de 20% no plano a vista")
    void deveAplicarDescontoAVista() {
        SimulacaoRequest request = new SimulacaoRequest()
                .clienteId("CLI-001")
                .dividaIds(List.of("DIV-001", "DIV-002"));

        when(dividaJpaRepository.findAllById(List.of("DIV-001", "DIV-002"))).thenReturn(mockDividas);

        SimulacaoResponse response = renegociacaoService.simularRenegociacao(request);

        PlanoParcelamento planoAVista = response.getPlanos().get(0);
        assertThat(planoAVista.getNumeroParcelas()).isEqualTo(1);
        assertThat(planoAVista.getPercentualDesconto()).isEqualTo(20.0);
        assertThat(planoAVista.getTotalComJuros()).isEqualTo(8000.00);
    }

    @Test
    @DisplayName("Deve efetivar acordo com status EFETIVADO")
    void deveEfetivarAcordo() {
        AcordoRequest request = new AcordoRequest()
                .clienteId("CLI-001")
                .dividaIds(List.of("DIV-001", "DIV-002"))
                .numeroParcelas(1);

        when(dividaJpaRepository.findAllById(List.of("DIV-001", "DIV-002"))).thenReturn(mockDividas);

        AcordoResponse response = renegociacaoService.efetivarAcordo(request);

        assertThat(response).isNotNull();
        assertThat(response.getStatus()).isEqualTo("EFETIVADO");
        assertThat(response.getClienteId()).isEqualTo("CLI-001");
        assertThat(response.getNumeroParcelas()).isEqualTo(1);
        assertThat(response.getAcordoId()).isNotNull();
        assertThat(response.getCodigoAcordo()).startsWith("ACO-");
    }

    @Test
    @DisplayName("Deve listar ofertas do cliente")
    void deveListarOfertasDoCliente() {
        List<OfertaEntity> mockOfertas = List.of(
                OfertaEntity.builder()
                        .id("OFT-001")
                        .clienteId("CLI-001")
                        .tipo("DESCONTO_JUROS")
                        .descricao("30% de desconto nos juros")
                        .percentualDesconto(new BigDecimal("30.00"))
                        .build()
        );

        when(ofertaJpaRepository.findByClienteId("CLI-001")).thenReturn(mockOfertas);

        List<OfertaResponse> response = renegociacaoService.listarOfertas("CLI-001");

        assertThat(response).hasSize(1);
        assertThat(response.get(0).getId()).isEqualTo("OFT-001");
        assertThat(response.get(0).getPercentualDesconto()).isEqualTo(30.00);
    }
}
