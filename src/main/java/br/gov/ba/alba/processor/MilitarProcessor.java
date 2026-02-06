package br.gov.ba.alba.processor;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;

import br.gov.ba.al.albamodel.Militar;
import br.gov.ba.al.albamodel.Usuario;
import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.alba.repository.MilitarRepository;
import br.gov.ba.alba.repository.UsuarioRepository;

public class MilitarProcessor implements ItemProcessor<ServidorSincronizacaoRh, Militar> {

	private static final Long MILITAR = 10l;

	@Autowired
	private UsuarioRepository usuarioRepository;

	@Autowired
	private MilitarRepository militarRepository;

	public Militar process(final ServidorSincronizacaoRh servidorSincronizacaoRh) throws Exception {

		Militar militar = new Militar();

		if (servidorSincronizacaoRh.getUnidade_id().equals(MILITAR)) {
			Usuario usuarioMilitar = usuarioRepository.buscarUsuarioMilitar(servidorSincronizacaoRh.getCodigo());
			if (usuarioMilitar != null) {
				Militar militarBanco = militarRepository.buscarPessoaFisicaMilitar(usuarioMilitar.getPessoaFisica());
				if (militarBanco != null) {
					return null;
				}
				if (militar.getCodigo() == null) {
					militar.setPessoaFisica(usuarioMilitar.getPessoaFisica());
					System.out.print("======INCLUSÃO DE MILITAR==========>  " + servidorSincronizacaoRh.getCodigo());
				}
			}
		}
		return militar;
	}

}
