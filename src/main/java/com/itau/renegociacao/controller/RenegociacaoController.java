package com.itau.renegociacao.controller;

import com.itau.renegociacao.api.RenegociacaoApi;
import com.itau.renegociacao.api.model.*;
import com.itau.renegociacao.service.RenegociacaoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
public class RenegociacaoController implements RenegociacaoApi {

    private final RenegociacaoService renegociacaoService;

    @Override
    public ResponseEntity<AgrupamentoDividaResponse> listarDividas(String clienteId) {
        log.info("Listando dividas para clienteId: {}", clienteId);
        return ResponseEntity.ok(renegociacaoService.listarDividas(clienteId));
    }

    @Override
    public ResponseEntity<SimulacaoResponse> simularRenegociacao(SimulacaoRequest simulacaoRequest) {
        log.info("Simulando renegociacao para clienteId: {}", simulacaoRequest.getClienteId());
        return ResponseEntity.ok(renegociacaoService.simularRenegociacao(simulacaoRequest));
    }

    @Override
    public ResponseEntity<List<OfertaResponse>> listarOfertas(String clienteId) {
        log.info("Listando ofertas para clienteId: {}", clienteId);
        return ResponseEntity.ok(renegociacaoService.listarOfertas(clienteId));
    }

    @Override
    public ResponseEntity<AcordoResponse> efetivarAcordo(AcordoRequest acordoRequest) {
        log.info("Efetivando acordo para clienteId: {}", acordoRequest.getClienteId());
        return ResponseEntity.status(201).body(renegociacaoService.efetivarAcordo(acordoRequest));
    }

    @Override
    public ResponseEntity<AcordoResponse> buscarAcordo(String acordoId) {
        log.info("Buscando acordo: {}", acordoId);
        return ResponseEntity.ok(renegociacaoService.buscarAcordo(acordoId));
    }
}
