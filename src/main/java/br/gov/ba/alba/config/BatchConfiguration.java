package br.gov.ba.alba.config;

import java.text.SimpleDateFormat;

import org.springframework.batch.core.ExitStatus;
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
import br.gov.ba.alba.processor.MilitarProcessor;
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

	@Qualifier("militarProcessor")
	@Bean
	public MilitarProcessor militarProcessor() {
		return new MilitarProcessor();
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

	@Bean
	public Step parallelismStep() {
		return stepBuilderFactory.get("parallelismStep").tasklet((contribution, chunkContext) -> {
			Long jobExecutionId = chunkContext.getStepContext().getStepExecution().getJobExecutionId();

			if (controleSincronizacaoRhService.verificarJobExecution(jobExecutionId)) {
				contribution.setExitStatus(new ExitStatus("STOPPED"));
			} else {
				contribution.setExitStatus(new ExitStatus("CONTINUE"));
			}
			return RepeatStatus.FINISHED;
		})
				.build();
	}

	@Bean
	public JobExecutionDecider paginationDecider(@Qualifier("readRHService") ReadRHService readRHService) {
		return new JobExecutionDecider() {
			int count = 0;

			@Override
			public FlowExecutionStatus decide(JobExecution jobExecution, StepExecution stepExecution) {
				readRHService.obterPaginaAnterior();
				count = readRHService.incrementarContadorPaginas();
//				if (count >= 20 || readRHService.getPagina() < 1) {
				if (readRHService.getPagina() < 1) {
					count = 0;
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

	@Bean
	public Step initializationStep(ReadRHService readRHService) {
		return stepBuilderFactory.get("initializationStep")
				.tasklet((contribution, chunkContext) -> {
					try {
						readRHService.configurarLeitura(br.gov.ba.alba.form.AutenticacaoForm.USUARIO,
								br.gov.ba.alba.form.AutenticacaoForm.SENHA,
								"/lista-servidores?page=", "/lista-lotacoes", "POST", "");
					} catch (Exception e) {
						throw new RuntimeException("Erro ao configurar leitura", e);
					}
					return RepeatStatus.FINISHED;
				})
				.build();
	}

	// tag::jobstep[]
	@Qualifier("sincronizacaoRhJob")
	@Bean
	public Job job(InicializacaoFinalizacaoListener listener,
			@Qualifier("servicoRhStep") Step servicoRhStep,

			@Qualifier("lotacaoStep") Step lotacaoStep,

			@Qualifier("atualizacaoUsuarioAlbanetStep") Step atualizacaoUsuarioAlbanetStep,

			@Qualifier("usuarioAlbanetStep") Step usuarioAlbanetStep,

			@Qualifier("enviarEmailProvisorioStep") Step enviarEmailProvisorioStep,

			@Qualifier("enviarEmailExclusaoStep") Step enviarEmailExclusaoStep,

			@Qualifier("fotoUsuarioStep") Step fotoUsuarioStep,

			@Qualifier("acessoUsuarioStep") Step acessoUsuarioStep,
			
			@Qualifier("militarStep") Step militarStep,

			@Qualifier("catracaPessoaStep") Step catracaPessoaStep,

			@Qualifier("catracaCredencialPessoaStep") Step catracaCredencialPessoaStep,

			@Qualifier("paperlessDepartamentoStep") Step paperlessDepartamentoStep,

			@Qualifier("paperlessUsuarioStep") Step paperlessUsuarioStep,

			@Qualifier("paperlessUsuarioPerfilStep") Step paperlessUsuarioPerfilStep,

			@Qualifier("nopeperCargoStep") Step nopeperCargoStep,

			@Qualifier("nopeperCarregarTabelaUnidadeStep") Step nopeperCarregarTabelaUnidadeStep,

			@Qualifier("nopeperGrupoStep") Step nopeperGrupoStep,

			@Qualifier("nopeperCarregarTabelaGrupoStep") Step nopeperCarregarTabelaGrupoStep,

			@Qualifier("nopeperUsuarioStep") Step nopeperUsuarioStep,

			@Qualifier("configurarPaginacaoReversaStep") Step configurarPaginacaoReversaStep,

			@Qualifier("desmarcarIndicadorStep") Step desmarcarIndicadorStep,

			@Qualifier("parallelismStep") Step parallelismStep,

			@Qualifier("initializationStep") Step initializationStep,

			@Qualifier("readRHService") ReadRHService readRHService) throws Exception {

		return jobBuilderFactory.get("job")
				.incrementer(new RunIdIncrementer())
				.listener(listener)

				.start(parallelismStep).on("STOPPED").end()
				.from(parallelismStep).on("CONTINUE").to(initializationStep)
				.next(configurarPaginacaoReversaStep)

				.next(servicoRhStep)
				.next(paginationDecider(readRHService)).on("CONTINUE").to(servicoRhStep)
				.from(paginationDecider(readRHService)).on("PROCESS_DATA").to(lotacaoStep)

//				.next(enviarEmailExclusaoStep) 
				
				.next(usuarioAlbanetStep)				
				.next(acessoUsuarioStep)				
				.next(militarStep)	
				
//				.next(nopeperCargoStep)
//				.next(nopeperGrupoStep)
//				.next(nopeperUsuarioStep)	
				
				.next(catracaPessoaStep)
				.next(catracaCredencialPessoaStep)	
				
//				.next(fotoUsuarioStep)		
				
//				.next(paperlessDepartamentoStep)
				.next(paperlessUsuarioStep)
				.next(paperlessUsuarioPerfilStep)	
				
				.next(desmarcarIndicadorStep)

				.next(mainLoopDecider(readRHService)).on("CONTINUE").to(servicoRhStep)
				.from(mainLoopDecider(readRHService)).on("COMPLETED").end()

				.end()
				.build();
	}

	// end::jobstep[]

}
