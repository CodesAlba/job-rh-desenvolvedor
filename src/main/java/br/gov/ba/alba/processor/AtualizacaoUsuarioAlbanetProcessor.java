package br.gov.ba.alba.processor;

import java.util.List;
import java.util.Optional;

import javax.persistence.EntityManagerFactory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import br.gov.ba.al.albamodel.producao.Lotacao;
import br.gov.ba.al.albamodel.producao.ServidorSincronizacaoRh;
import br.gov.ba.al.albamodel.producao.UsuarioAlbanet;
import br.gov.ba.al.paperless.DepartamentoUsuario;
import br.gov.ba.al.paperless.UsuarioProcesso;
import br.gov.ba.alba.repository.AlbanetUsuarioRepository;
import br.gov.ba.alba.repository.LotacaoRepository;
import br.gov.ba.alba.repositorypaperless.DepartamentoUsuarioRepository;
import br.gov.ba.alba.repositorypaperless.UsuarioProcessoRepository;
import br.gov.ba.alba.service.PaperlessService;
import br.gov.ba.alba.service.UsuarioAlbanetService;


	public class AtualizacaoUsuarioAlbanetProcessor implements ItemProcessor<ServidorSincronizacaoRh, UsuarioAlbanet> {
		
		static final Long REDA_REG_ESP_DE_DIREITO_ADMINISTRAT  = 1024l;
		
		private static final Logger log = LoggerFactory.getLogger(PaperlessUsuarioProcessor.class);
		@Autowired
		private AlbanetUsuarioRepository usuarioAlbanetRepository;	
		
		@Autowired
		private UsuarioAlbanetService usuarioAlbanetService;
		
	    @Autowired
	    @Qualifier("paperlessEntityManagerFactory")
	    private EntityManagerFactory paperlessEntityManagerFactory;
		
		@Autowired
		private UsuarioProcessoRepository usuarioProcessoRepository;
		
		@Autowired
		private PaperlessService paperlessService;
		
		@Autowired
		private DepartamentoUsuarioRepository departamentoUsuarioRepository;
		
		@Autowired
		private LotacaoRepository lotacaoRepository;
		
		

		@Override
		public UsuarioAlbanet process(final ServidorSincronizacaoRh servidorSincronizacaoRh) throws Exception { 
			
			UsuarioAlbanet userAlbanet = new UsuarioAlbanet();
			UsuarioProcesso usuarioPaperless = usuarioProcessoRepository.buscarUsuarioPaperlessPorCadastro(servidorSincronizacaoRh.getCodigo());

			if (usuarioPaperless != null) {			
				if (servidorSincronizacaoRh.getStatus().equals("A") && 
						servidorSincronizacaoRh.getLotacao_id().equals(REDA_REG_ESP_DE_DIREITO_ADMINISTRAT)  &&
							usuarioPaperless.getCodDepartamento() != null   &&
								!usuarioPaperless.getCodDepartamento().equals(357L) ) {
					
				    log.info("-- Paperless Usuario ---->" +usuarioPaperless.getLoginUsuario()+" = "+usuarioPaperless.getCodDepartamento()+" - "+usuarioPaperless.getNomeUsuario()+" lotacao RH "+ servidorSincronizacaoRh.getLotacao());
				
				    Optional<DepartamentoUsuario> departamento = departamentoUsuarioRepository.findById(usuarioPaperless.getCodDepartamento());
					
					userAlbanet = usuarioAlbanetRepository.buscarUsuarioComLotacao(Long.valueOf(servidorSincronizacaoRh.getCodigo()));  
				
					if(userAlbanet != null) {				
				  		List<Lotacao> lotacao  = lotacaoRepository.findByCodigo(departamento.get().getCodDepartamentoCliente());
						userAlbanet.setLotacao(lotacao.get(0));
						log.info("----------------------->"+usuarioPaperless.getLoginUsuario()+" = "+usuarioPaperless.getCodDepartamento()+" - "+usuarioPaperless.getNomeUsuario()+" lotacao RH "+ servidorSincronizacaoRh.getLotacao());
					}
				}			
			}	

			return null;
		}
	
	

}
