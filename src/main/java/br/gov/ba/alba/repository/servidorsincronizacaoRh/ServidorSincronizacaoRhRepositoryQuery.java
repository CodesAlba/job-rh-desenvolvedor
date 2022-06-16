package br.gov.ba.alba.repository.servidorsincronizacaoRh;

import java.util.List;

import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;

public interface ServidorSincronizacaoRhRepositoryQuery {

	public List<ServidorSincronizacaoRh> buscarServidoresMarcadosParaAtualizacao();

}
