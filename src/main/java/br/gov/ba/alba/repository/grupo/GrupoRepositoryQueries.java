package br.gov.ba.alba.repository.grupo;

import java.util.List;
import java.util.Optional;

import br.gov.ba.al.albamodel.acessoalba.Grupo;

public interface GrupoRepositoryQueries {	
	
	public Grupo buscarGrupoPermissoesPorCodigoGrupo(Long codigo);
	
	public Grupo buscarPermissoesPorGrupo(Long codigo);
	public Grupo buscarGrupo(Long codigo);	
	public Optional<Grupo> buscarGrupoNome(String nome);
	
	public List<Object> buscarGruposPorUsuario(Long codigoUsuario);
	
	public List<Grupo> buscarGruposPorCodigoDoSistema(Long codigo);
	public List<Grupo> buscarGrupoPorNome();
	
}
