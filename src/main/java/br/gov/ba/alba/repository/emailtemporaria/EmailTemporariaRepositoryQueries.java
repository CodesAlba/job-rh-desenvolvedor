package br.gov.ba.alba.repository.emailtemporaria;

import br.gov.ba.al.albamodel.producao.EmailTemporaria;
import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;

public interface EmailTemporariaRepositoryQueries {

	public void criarTabelaTemporariaEmail();

	public void deletarLinhasTabelaEmail();

	public Boolean verificarSeJaEnviouEmail(UsuarioAlbanet usuarioAlbanet);

}
