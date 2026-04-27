package br.gov.ba.alba.service;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.EntityManager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.core.launch.JobExecutionNotRunningException;
import org.springframework.batch.core.launch.JobOperator;
import org.springframework.batch.core.launch.NoSuchJobExecutionException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;
import br.gov.ba.alba.repository.AlbanetUsuarioRepository;
import br.gov.ba.alba.repository.ServidorSincronizacaoRhRepository;

@Service
public class ControleSincronizacaoRhService implements ControlUpdate {

	private static final Logger log = LoggerFactory.getLogger(ControleSincronizacaoRhService.class);

	@Autowired
	@Qualifier("entityManagerFactory")
	private EntityManager manager;

	@Autowired
	JobOperator jobOperator;

	@Autowired
	private ServidorSincronizacaoRhRepository servidorSincronizacaoRhRepository;

	@Autowired
	private AlbanetUsuarioRepository usuarioAlbanetRepository;

	@Override
	public void stopJobExecution(final Long jobExecutionId)
			throws NoSuchJobExecutionException, JobExecutionNotRunningException {

		try {
			jobOperator.stop(jobExecutionId);

		} catch (NoSuchJobExecutionException e1) {
			e1.printStackTrace();

		} catch (JobExecutionNotRunningException e1) {
			e1.printStackTrace();
		}
	}

	@Override
	@Transactional(transactionManager = "transactionManager")
	public void desmarcarIndicadorDeAtualizacao() {

		int batchSize = 100;
		boolean continuar = true;

		while (continuar) {
			List<ServidorSincronizacaoRh> listaServidoresMarcados = servidorSincronizacaoRhRepository
					.buscarServidoresMarcadosParaAtualizacaoPaginado(batchSize);

			if (listaServidoresMarcados == null || listaServidoresMarcados.isEmpty()) {
				continuar = false;
				break;
			}

			for (ServidorSincronizacaoRh servidorSincronizacaoRh : listaServidoresMarcados) {
				Boolean atualizacaoOk = verificarSeUsuarioJaFoiAtualizado(servidorSincronizacaoRh);
				if (atualizacaoOk) {
					servidorSincronizacaoRh.setIndicadorAtualizacao(0);
					log.info("-- FinalizacaoSincronizacaoRhService -------------------->"
							+ servidorSincronizacaoRh.getCodigo() + " = "
							+ servidorSincronizacaoRh.getIndicadorAtualizacao());
				} else {
					// Marca temporariamente com status 2 para não ser buscado novamente neste loop
					// caso a verificação de consistência falhe.
					servidorSincronizacaoRh.setIndicadorAtualizacao(2);
					log.warn("-- FinalizacaoSincronizacaoRhService (Falha Consistência) ->"
							+ servidorSincronizacaoRh.getCodigo());
				}
				servidorSincronizacaoRhRepository.save(servidorSincronizacaoRh);
			}

			servidorSincronizacaoRhRepository.flush();
			manager.clear();
		}

		// Ao final, volta os servidores com status 2 (falha na consistência) para status 1 
		// para que possam ser processados novamente em outra execução do Job.
		manager.createQuery("update ServidorSincronizacaoRh s set s.indicadorAtualizacao = 1 where s.indicadorAtualizacao = 2")
				.executeUpdate();
	}

	public Boolean verificarSeUsuarioJaFoiAtualizado(ServidorSincronizacaoRh servidorSincronizacaoRh) {

		Boolean servidorAtualizado = true;

		UsuarioAlbanet userAlbanet = usuarioAlbanetRepository
				.buscarUsuarioComLotacao(Long.valueOf(servidorSincronizacaoRh.getCodigo()));

		if (userAlbanet == null) {
			servidorAtualizado = false;
		}

		if (userAlbanet != null) {

			if (!(servidorSincronizacaoRh.getCpf() == null)) {
				if (userAlbanet.getCpf() == null) {
					servidorAtualizado = false;
				} else if (!servidorSincronizacaoRh.getCpf().replace(".", "").replace("-", "").trim()
						.equalsIgnoreCase(userAlbanet.getCpf().replace(".", "").replace("-", "").trim())) {
					servidorAtualizado = false;
				}
			}

			if (!(servidorSincronizacaoRh.getEmail() == null)) {
				if (userAlbanet.getEmailRh() == null) {
					servidorAtualizado = false;
				} else if (!servidorSincronizacaoRh.getEmail().toLowerCase().trim()
						.equals(userAlbanet.getEmailRh().trim().toLowerCase())
						&& !(userAlbanet.getEmailRh().trim().contains("@alba.ba.gov.br"))
						&& !(userAlbanet.getEmailRh().trim().contains("@ALBA.BA.GOV.BR"))) {
					servidorAtualizado = false;
				}
			}

			if (!(servidorSincronizacaoRh.getNome() == null)
					&& !servidorSincronizacaoRh.getNome().trim().equalsIgnoreCase(userAlbanet.getNome().trim())) {
				servidorAtualizado = false;
			}

			if (!(servidorSincronizacaoRh.getStatus() == null)
					&& !servidorSincronizacaoRh.getStatus().trim().equalsIgnoreCase(userAlbanet.getStatus().trim())) {
				servidorAtualizado = false;
			}

			if (!(servidorSincronizacaoRh.getUnidade_id() == null)
					&& !servidorSincronizacaoRh.getUnidade_id().equals(userAlbanet.getCodigoUnidade())) {
				servidorAtualizado = false;
			}

			if (!userAlbanet.isSincronizacao()) {
				servidorAtualizado = true;
			}

		}
		return servidorAtualizado;
	}

	@Override
	public boolean verificarSeExistemIndicadoresMarcadosParaAtualizacao() {

		boolean temIndicadorMarcado = false;

		List<ServidorSincronizacaoRh> listaServidoresMarcados = new ArrayList<ServidorSincronizacaoRh>();

		listaServidoresMarcados = servidorSincronizacaoRhRepository.buscarServidoresMarcadosParaAtualizacao();

		if (!listaServidoresMarcados.isEmpty()) {
			temIndicadorMarcado = true;
		}
		return temIndicadorMarcado;
	}

	@Override
	public boolean verificarJobExecution(Long jobExecutionId) {
		return servidorSincronizacaoRhRepository.existeJobEmExecucao(jobExecutionId);
	}

}
