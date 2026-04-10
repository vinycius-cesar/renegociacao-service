package com.itau.renegociacao.service;

import com.itau.renegociacao.api.model.*;

import java.util.List;

public interface RenegociacaoService {

    AgrupamentoDividaResponse listarDividas(String clienteId);

    SimulacaoResponse simularRenegociacao(SimulacaoRequest request);

    List<OfertaResponse> listarOfertas(String clienteId);

    AcordoResponse efetivarAcordo(AcordoRequest request);

    AcordoResponse buscarAcordo(String acordoId);
}
