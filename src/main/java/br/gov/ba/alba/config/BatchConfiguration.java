package br.gov.ba.alba.config;

import java.text.SimpleDateFormat;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.core.job.flow.FlowExecutionStatus;
import org.springframework.batch.core.job.flow.JobExecutionDecider;
import org.springframework.batch.core.launch.support.RunIdIncrementer;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import br.gov.ba.alba.listener.InicializacaoFinalizacaoListener;
import br.gov.ba.alba.processor.AlbanetProcessor;
import br.gov.ba.alba.processor.AtualizacaoUsuarioAlbanetProcessor;
import br.gov.ba.alba.processor.CatracaAtualizarPessoaProcessor;
import br.gov.ba.alba.processor.CatracaCredencialPessoaProcessor;
import br.gov.ba.alba.processor.EmailExclusaoProcessor;
import br.gov.ba.alba.processor.EmailProvisorioProcessor;
import br.gov.ba.alba.processor.FotoProcessor;
import br.gov.ba.alba.processor.GrupoAcessoUsuarioProcessor;
import br.gov.ba.alba.processor.LotacaoProcessor;
import br.gov.ba.alba.processor.NopaperCargoGetProcessor;
import br.gov.ba.alba.processor.NopaperCargoProcessor;
import br.gov.ba.alba.processor.NopaperGrupoGetProcessor;
import br.gov.ba.alba.processor.NopaperGrupoProcessor;
import br.gov.ba.alba.processor.NopaperUsuarioProcessor;
import br.gov.ba.alba.processor.PaperlessDepartamentoProcessor;
import br.gov.ba.alba.processor.PaperlessUsuarioPerfilProcessor;
import br.gov.ba.alba.processor.PaperlessUsuarioProcessor;
import br.gov.ba.alba.processor.ServidorRhProcessor;
import br.gov.ba.alba.repository.ServidorSincronizacaoRhRepository;
import br.gov.ba.alba.service.ControleSincronizacaoRhService;
import br.gov.ba.alba.service.ReadRHService;

@Configuration
@EnableBatchProcessing
@EnableAutoConfiguration
public class BatchConfiguration {

	@Autowired
	public JobBuilderFactory jobBuilderFactory;

	@Autowired
	public StepBuilderFactory stepBuilderFactory;

	@Autowired
	private ControleSincronizacaoRhService controleSincronizacaoRhService;

	@Bean
	public RestTemplate restTemplate() {
		return new RestTemplate();
	}

	@Bean
	public SimpleDateFormat getDateFormat() {
		return new SimpleDateFormat();
	}

	@Qualifier("servidorRhProcessor")
	@Bean
	public ServidorRhProcessor atualizarServidorRhProcessor(
			@Qualifier("servidorSincronizacaoRhRepository") ServidorSincronizacaoRhRepository servidorSincronizacaoRhRepository) {
		return new ServidorRhProcessor();
	}

	@Qualifier("lotacaoProcessor")
	@Bean
	public LotacaoProcessor lotacaoProcessor() {
		return new LotacaoProcessor();
	}

	@Qualifier("albanetProcessor")
	@Bean
	public AlbanetProcessor albanetProcessor() {
		return new AlbanetProcessor();
	}

	@Qualifier("emailProvisorioSProcessor")
	@Bean
	public EmailProvisorioProcessor emailProvisorioSProcessor() {
		return new EmailProvisorioProcessor();
	}

	@Qualifier("fotoProcessor")
	@Bean
	public FotoProcessor fotoProcessor() {
		return new FotoProcessor();
	}

	@Qualifier("grupoAcessoUsuarioProcessor")
	@Bean
	public GrupoAcessoUsuarioProcessor grupoAcessoUsuarioProcessor() {
		return new GrupoAcessoUsuarioProcessor();
	}

	@Qualifier("catracaCredencialPessoaProcessor")
	@Bean
	public CatracaCredencialPessoaProcessor catracaCredencialPessoaProcessor() {
		return new CatracaCredencialPessoaProcessor();
	}

	@Qualifier("catracaPessoaProcessor")
	@Bean
	public CatracaAtualizarPessoaProcessor catracaPessoaProcessor() {
		return new CatracaAtualizarPessoaProcessor();
	}

	@Qualifier("paperlessDepartamentoProcessor")
	@Bean
	public PaperlessDepartamentoProcessor paperlessDepartamentoProcessor() {
		return new PaperlessDepartamentoProcessor();
	}

	@Qualifier("paperlessUsuarioProcessor")
	@Bean
	public PaperlessUsuarioProcessor paperlessUsuarioProcessor() {
		return new PaperlessUsuarioProcessor();
	}

	@Qualifier("paperlessUsuarioPerfilProcessor")
	@Bean
	public PaperlessUsuarioPerfilProcessor paperlessUsuarioPerfilProcessor() {
		return new PaperlessUsuarioPerfilProcessor();
	}

	@Qualifier("atualizacaoUsuarioAlbanetProcessor")
	@Bean
	public AtualizacaoUsuarioAlbanetProcessor atualizacaoUsuarioAlbanetProcessor() {
		return new AtualizacaoUsuarioAlbanetProcessor();
	}

	@Qualifier("nopaperCargoProcessor")
	@Bean
	public NopaperCargoProcessor nopaperCargoProcessor() {
		return new NopaperCargoProcessor();
	}

	@Qualifier("nopaperGrupoProcessor")
	@Bean
	public NopaperGrupoProcessor nopaperGrupoProcessor() {
		return new NopaperGrupoProcessor();
	}

	@Qualifier("nopaperUsuarioProcessor")
	@Bean
	public NopaperUsuarioProcessor nopaperUsuarioProcessor() {
		return new NopaperUsuarioProcessor();
	}

	@Qualifier("nopaperCargoGetProcessor")
	@Bean
	public NopaperCargoGetProcessor nopaperCargoGetProcessor() {
		return new NopaperCargoGetProcessor();
	}

	@Qualifier("nopaperGrupoGetProcessor")
	@Bean
	public NopaperGrupoGetProcessor nopaperGrupoGetProcessor() {
		return new NopaperGrupoGetProcessor();
	}

	@Qualifier("emailExclusaoProcessor")
	@Bean
	public EmailExclusaoProcessor emailExclusaoProcessor() {
		return new EmailExclusaoProcessor();
	}

	@Bean
	public Step configurarPaginacaoReversaStep(ReadRHService readRHService) {
		return stepBuilderFactory.get("configurarPaginacaoReversaStep")
				.tasklet((contribution, chunkContext) -> {
					readRHService.setPagina(readRHService.getTotalPaginas());
					readRHService.zerarContadorPaginas();
					return RepeatStatus.FINISHED;
				})
				.build();
	}

	@Bean
	public Step desmarcarIndicadorStep() {
		return stepBuilderFactory.get("desmarcarIndicadorStep")
				.tasklet((contribution, chunkContext) -> {
					controleSincronizacaoRhService.desmarcarIndicadorDeAtualizacao();
					return RepeatStatus.FINISHED;
				})
				.build();
	}

	// tag::jobstep[]
	@Qualifier("sincronizacaoRhJob")
	@Bean
	public Job job(InicializacaoFinalizacaoListener listener,
			@Qualifier("servicoRhStep") Step servicoRhStep, // Leitura: JSON serviço servidor RH; Grava: tabela
															// ServidorServiceRH
			@Qualifier("lotacaoStep") Step lotacaoStep, // Leitura: JSON serviço lotacao RH; Grava: tabela aut_lotacao
			@Qualifier("atualizacaoUsuarioAlbanetStep") Step atualizacaoUsuarioAlbanetStep, // Leitura:
																							// usuariosRhItemReader;
																							// Grava: tabela aut_usuario
			@Qualifier("usuarioAlbanetStep") Step usuarioAlbanetStep, // Leitura: ServidorServiceRH; Grava: tabela
																		// aut_usuario
			@Qualifier("enviarEmailProvisorioStep") Step enviarEmailProvisorioStep, // Leitura: ServidorServiceRH;
																					// Update senha: tabela aut_usuario
																					// - envia email
			@Qualifier("enviarEmailExclusaoStep") Step enviarEmailExclusaoStep,
			@Qualifier("fotoUsuarioStep") Step fotoUsuarioStep, // Leitura: ServidorServiceRH; Grava: tabela aut_foto
			@Qualifier("acessoUsuarioStep") Step acessoUsuarioStep, // Leitura: ServidorServiceRH; Grava: tabela grupo
																	// de acesso do controle de acesso
			@Qualifier("catracaPessoaStep") Step catracaPessoaStep, // Leitura: ServidorServiceRH; Grava: atualiza
																	// PessoaCatraca (nome do usuario e situação
																	// catraca)
			@Qualifier("catracaCredencialPessoaStep") Step catracaCredencialPessoaStep, // Leitura: ServidorServiceRH;
																						// Grava: tabela
																						// CredencialPessoa
			@Qualifier("paperlessDepartamentoStep") Step paperlessDepartamentoStep, // Leitura: aut_lotacao; Grava:
																					// Departamento Paperless
			@Qualifier("paperlessUsuarioStep") Step paperlessUsuarioStep, // Leitura: ServidorServiceRH; Grava: Atualiza
																			// usuario Paperless (em teste)
			@Qualifier("paperlessUsuarioPerfilStep") Step paperlessUsuarioPerfilStep, // Leitura: ServidorServiceRH;
																						// Grava: PerfilUsuario
																						// Paperless (não testado)
			@Qualifier("nopeperCargoStep") Step nopeperCargoStep, // Grava: método post JSON Nopaper
			@Qualifier("nopeperCarregarTabelaUnidadeStep") Step nopeperCarregarTabelaUnidadeStep, // carregar tabela
																									// UNIDADE_NOPAPER
			@Qualifier("nopeperGrupoStep") Step nopeperGrupoStep, // Grava: método post JSON Nopaper
			@Qualifier("nopeperCarregarTabelaGrupoStep") Step nopeperCarregarTabelaGrupoStep, // carregar tabela
																								// GRUPO_NOPAPER
			@Qualifier("nopeperUsuarioStep") Step nopeperUsuarioStep, // Grava: método post JSON Nopaper
			@Qualifier("configurarPaginacaoReversaStep") Step configurarPaginacaoReversaStep,
			@Qualifier("desmarcarIndicadorStep") Step desmarcarIndicadorStep,
			@Qualifier("readRHService") ReadRHService readRHService) throws Exception { // Leitura: ServidorServiceRH;
																						// desmarcar os indicadores de
																						// sincronização
		return jobBuilderFactory.get("job")
				.incrementer(new RunIdIncrementer())
				.listener(listener)

				.start(configurarPaginacaoReversaStep)
				.next(servicoRhStep)
				.next(paginationDecider(readRHService)).on("CONTINUE").to(servicoRhStep)
				.from(paginationDecider(readRHService)).on("PROCESS_DATA").to(lotacaoStep)

				.next(enviarEmailExclusaoStep)
				.next(usuarioAlbanetStep)

				.next(nopeperCargoStep)
				.next(nopeperGrupoStep)
				.next(nopeperUsuarioStep)

				.next(acessoUsuarioStep)

				.next(catracaPessoaStep)
				.next(catracaCredencialPessoaStep)

				.next(fotoUsuarioStep)

				.next(paperlessDepartamentoStep)
				.next(paperlessUsuarioStep)
				.next(paperlessUsuarioPerfilStep)

				.next(desmarcarIndicadorStep)
				.next(mainLoopDecider(readRHService)).on("CONTINUE").to(servicoRhStep)
				.from(mainLoopDecider(readRHService)).on("COMPLETED").end()

				.end()
				.build();
	}

	@Bean
	public JobExecutionDecider paginationDecider(@Qualifier("readRHService") ReadRHService readRHService) {
		return new JobExecutionDecider() {

			int count = 0;

			@Override
			public FlowExecutionStatus decide(JobExecution jobExecution, StepExecution stepExecution) {

				if (readRHService.getPagina() == readRHService.getTotalPaginas()) {
					boolean temParalelismo = controleSincronizacaoRhService.verificarJobExecution();
					if (temParalelismo) {
						readRHService.configurarParadadoJob();
						return new FlowExecutionStatus("STOPPED");
					}
				}

				readRHService.obterPaginaAnterior();

				count = readRHService.incrementarContadorPaginas();

				if (count >= 20 || readRHService.getPagina() < 1) {
					return new FlowExecutionStatus("PROCESS_DATA");
				} else {
					return new FlowExecutionStatus("CONTINUE");
				}
			}
		};
	}

	@Bean
	public JobExecutionDecider mainLoopDecider(@Qualifier("readRHService") ReadRHService readRHService) {
		return new JobExecutionDecider() {

			@Override
			public FlowExecutionStatus decide(JobExecution jobExecution, StepExecution stepExecution) {
				if (readRHService.getPagina() >= 1) {
					readRHService.zerarContadorPaginas();
					return new FlowExecutionStatus("CONTINUE");
				} else {
					return new FlowExecutionStatus("COMPLETED");
				}
			}
		};
	}

	// end::jobstep[]

}
