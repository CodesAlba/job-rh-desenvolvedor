package br.gov.ba.alba.repositorypaperless.departamentousuario;

import br.gov.ba.al.paperless.DepartamentoUsuario;

public interface DepartamentoUsuarioRepositoryQueries {
	public DepartamentoUsuario buscarDepartamentoPorCodigo(String codigo);
	
	public DepartamentoUsuario buscarDepartamentoPorNome(String nome);
	
	

}
