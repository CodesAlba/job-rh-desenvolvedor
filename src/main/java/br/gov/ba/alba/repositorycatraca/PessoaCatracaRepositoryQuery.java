package br.gov.ba.alba.repositorycatraca;

import java.util.List;

import br.gov.ba.al.catraca.PessoaCatraca;

public interface PessoaCatracaRepositoryQuery {
	public List<PessoaCatraca> selectPessoa();
	public PessoaCatraca buscarPessoaCatracaPorMatriculaRh(Long matriculaComUnidade, Long matriculaSemUnidade);

}
