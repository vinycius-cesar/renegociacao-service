package com.itau.renegociacao.service.impl;

import com.itau.renegociacao.api.model.*;
import com.itau.renegociacao.entity.AcordoEntity;
import com.itau.renegociacao.entity.DividaEntity;
import com.itau.renegociacao.entity.OfertaEntity;
import com.itau.renegociacao.repository.AcordoJpaRepository;
import com.itau.renegociacao.repository.DividaJpaRepository;
import com.itau.renegociacao.repository.OfertaJpaRepository;
import com.itau.renegociacao.exception.ClienteNotFoundException;
import com.itau.renegociacao.exception.DividaNotFoundException;
import com.itau.renegociacao.service.RenegociacaoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class RenegociacaoServiceImpl implements RenegociacaoService {

    public static final String EFETIVADO = "EFETIVADO";
    public static final String ACO = "ACO-";
    private final DividaJpaRepository dividaJpaRepository;
    private final OfertaJpaRepository ofertaJpaRepository;
    private final AcordoJpaRepository acordoJpaRepository;

    private static final double DESCONTO_A_VISTA = 20.0;
    private static final double DESCONTO_3X = 10.0;
    private static final double DESCONTO_6X = 5.0;
    private static final double TAXA_JUROS_3X = 1.5;
    private static final double TAXA_JUROS_6X = 1.8;
    private static final double TAXA_JUROS_12X = 2.0;

    @Override
    public AgrupamentoDividaResponse listarDividas(String clienteId) {
        List<DividaEntity> dividas = dividaJpaRepository.findByClienteId(clienteId);

        if (dividas.isEmpty()) {
            throw new ClienteNotFoundException(clienteId);
        }

        BigDecimal total = dividas.stream()
                .map(DividaEntity::getValorAtualizado)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        String nomeCliente = dividas.get(0).getNomeCliente();

        List<DividaResponse> dividaResponses = dividas.stream()
                .map(this::toDividaResponse)
                .toList();

        return new AgrupamentoDividaResponse()
                .clienteId(clienteId)
                .nomeCliente(nomeCliente)
                .totalDivida(total.doubleValue())
                .quantidadeDividas(dividas.size())
                .dividas(dividaResponses);
    }

    @Override
    public SimulacaoResponse simularRenegociacao(SimulacaoRequest request) {
        List<DividaEntity> dividas = dividaJpaRepository.findAllById(request.getDividaIds());

        if (dividas.isEmpty()) {
            throw new DividaNotFoundException("Nenhuma divida encontrada para os IDs informados.");
        }

        BigDecimal totalOriginal = dividas.stream()
                .map(DividaEntity::getValorAtualizado)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<PlanoParcelamento> planos = new ArrayList<>();
        planos.add(calcularPlano(totalOriginal, 1, DESCONTO_A_VISTA, 0));
        planos.add(calcularPlano(totalOriginal, 3, DESCONTO_3X, TAXA_JUROS_3X));
        planos.add(calcularPlano(totalOriginal, 6, DESCONTO_6X, TAXA_JUROS_6X));
        planos.add(calcularPlano(totalOriginal, 12, 0, TAXA_JUROS_12X));

        return new SimulacaoResponse()
                .clienteId(request.getClienteId())
                .totalDividaOriginal(totalOriginal.doubleValue())
                .planos(planos);
    }

    @Override
    public List<OfertaResponse> listarOfertas(String clienteId) {
        return ofertaJpaRepository.findByClienteId(clienteId).stream()
                .map(this::toOfertaResponse)
                .toList();
    }

    @Override
    public AcordoResponse efetivarAcordo(AcordoRequest request) {
        List<DividaEntity> dividas = dividaJpaRepository.findAllById(request.getDividaIds());

        if (dividas.isEmpty()) {
            throw new DividaNotFoundException("Nenhuma divida encontrada para efetivar o acordo.");
        }

        BigDecimal totalOriginal = dividas.stream()
                .map(DividaEntity::getValorAtualizado)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        PlanoParcelamento plano = calcularPlanoParaNumeroParcelas(totalOriginal, request.getNumeroParcelas());

        String acordoId = UUID.randomUUID().toString();
        String codigoAcordo = ACO + System.currentTimeMillis();
        LocalDate dataVencimento = LocalDate.now().plusDays(30);

        AcordoEntity entity = AcordoEntity.builder()
                .acordoId(acordoId)
                .codigoAcordo(codigoAcordo)
                .clienteId(request.getClienteId())
                .status(EFETIVADO)
                .valorTotal(BigDecimal.valueOf(plano.getTotalComJuros()))
                .numeroParcelas(request.getNumeroParcelas())
                .valorParcela(BigDecimal.valueOf(plano.getValorParcela()))
                .dataVencimentoPrimeiraParcela(dataVencimento)
                .build();

        acordoJpaRepository.save(entity);
        log.info("Acordo {} salvo com sucesso", acordoId);

        return new AcordoResponse()
                .acordoId(acordoId)
                .status(EFETIVADO)
                .clienteId(request.getClienteId())
                .valorTotal(plano.getTotalComJuros())
                .numeroParcelas(request.getNumeroParcelas())
                .valorParcela(plano.getValorParcela())
                .dataVencimentoPrimeiraParcela(dataVencimento)
                .codigoAcordo(codigoAcordo);
    }

    @Override
    public AcordoResponse buscarAcordo(String acordoId) {
        AcordoEntity entity = acordoJpaRepository.findById(acordoId)
                .orElseThrow(() -> new DividaNotFoundException("Acordo nao encontrado: " + acordoId));

        return new AcordoResponse()
                .acordoId(entity.getAcordoId())
                .status(entity.getStatus())
                .clienteId(entity.getClienteId())
                .valorTotal(entity.getValorTotal().doubleValue())
                .numeroParcelas(entity.getNumeroParcelas())
                .valorParcela(entity.getValorParcela().doubleValue())
                .dataVencimentoPrimeiraParcela(entity.getDataVencimentoPrimeiraParcela())
                .codigoAcordo(entity.getCodigoAcordo());
    }

    private PlanoParcelamento calcularPlano(BigDecimal totalOriginal, int parcelas, double desconto, double taxaJurosMensal) {
        BigDecimal descontoBd = BigDecimal.valueOf(desconto / 100);
        BigDecimal valorComDesconto = totalOriginal.multiply(BigDecimal.ONE.subtract(descontoBd));

        if (taxaJurosMensal > 0) {
            BigDecimal taxa = BigDecimal.valueOf(taxaJurosMensal / 100);
            BigDecimal fator = BigDecimal.ONE.add(taxa).pow(parcelas);
            BigDecimal valorParcela = valorComDesconto.multiply(taxa).multiply(fator)
                    .divide(fator.subtract(BigDecimal.ONE), 2, RoundingMode.HALF_UP);
            BigDecimal totalComJuros = valorParcela.multiply(BigDecimal.valueOf(parcelas));

            return new PlanoParcelamento()
                    .numeroParcelas(parcelas)
                    .valorParcela(valorParcela.doubleValue())
                    .totalComJuros(totalComJuros.doubleValue())
                    .percentualDesconto(desconto)
                    .taxaJurosMensal(taxaJurosMensal);
        }

        BigDecimal valorFinal = valorComDesconto.setScale(2, RoundingMode.HALF_UP);
        return new PlanoParcelamento()
                .numeroParcelas(parcelas)
                .valorParcela(valorFinal.doubleValue())
                .totalComJuros(valorFinal.doubleValue())
                .percentualDesconto(desconto)
                .taxaJurosMensal(0.0);
    }

    private PlanoParcelamento calcularPlanoParaNumeroParcelas(BigDecimal total, int numeroParcelas) {
        return switch (numeroParcelas) {
            case 1  -> calcularPlano(total, 1, DESCONTO_A_VISTA, 0);
            case 3  -> calcularPlano(total, 3, DESCONTO_3X, TAXA_JUROS_3X);
            case 6  -> calcularPlano(total, 6, DESCONTO_6X, TAXA_JUROS_6X);
            case 12 -> calcularPlano(total, 12, 0, TAXA_JUROS_12X);
            default -> calcularPlano(total, numeroParcelas, 0, TAXA_JUROS_12X);
        };
    }

    private DividaResponse toDividaResponse(DividaEntity entity) {
        return new DividaResponse()
                .id(entity.getId())
                .produto(DividaResponse.ProdutoEnum.fromValue(entity.getProduto()))
                .valorOriginal(entity.getValorOriginal().doubleValue())
                .valorAtualizado(entity.getValorAtualizado().doubleValue())
                .dataVencimento(entity.getDataVencimento())
                .diasAtraso(entity.getDiasAtraso())
                .status(DividaResponse.StatusEnum.fromValue(entity.getStatus()));
    }

    private OfertaResponse toOfertaResponse(OfertaEntity entity) {
        return new OfertaResponse()
                .id(entity.getId())
                .tipo(OfertaResponse.TipoEnum.fromValue(entity.getTipo()))
                .descricao(entity.getDescricao())
                .percentualDesconto(entity.getPercentualDesconto().doubleValue());
    }
}
