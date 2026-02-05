# Documentação dos Steps - Job Sync Spring Batch RH

## 📋 Índice
- [Visão Geral](#visão-geral)
- [Fluxo de Execução](#fluxo-de-execução)
- [Steps de Controle](#steps-de-controle)
- [Steps de Sincronização Albanet](#steps-de-sincronização-albanet)
- [Steps de Sincronização Nopaper](#steps-de-sincronização-nopaper)
- [Steps de Sincronização Catraca](#steps-de-sincronização-catraca)
- [Steps de Sincronização Paperless](#steps-de-sincronização-paperless)
- [Diagrama de Fluxo](#diagrama-de-fluxo)

---

## Visão Geral

O **job_sync_springbatch_rh** é um job Spring Batch responsável por sincronizar dados de servidores do Portal RH da ALBA para diversos sistemas:
- **Albanet**: Sistema de usuários internos
- **Nopaper**: Sistema de gestão documental
- **Catraca**: Sistema de controle de acesso físico
- **Paperless**: Sistema de processos digitais

O job executa **18 steps** organizados em uma sequência específica, com paginação reversa e controle de paralelismo.

---

## Fluxo de Execução

### Ordem de Execução dos Steps

```
1. parallelismStep (verifica execução paralela)
   ↓
2. initializationStep (configura leitura do serviço RH)
   ↓
3. configurarPaginacaoReversaStep (configura paginação reversa)
   ↓
4. servicoRhStep (loop com paginação - lê dados do RH)
   ↓ (após processar 20 páginas)
5. lotacaoStep (processa lotações)
   ↓
6. enviarEmailExclusaoStep (envia emails de exclusão)
   ↓
7. usuarioAlbanetStep (cria usuários no Albanet)
   ↓
8. nopeperCargoStep (sincroniza cargos no Nopaper)
   ↓
9. nopeperGrupoStep (sincroniza grupos no Nopaper)
   ↓
10. nopeperUsuarioStep (sincroniza usuários no Nopaper)
   ↓
11. acessoUsuarioStep (configura acessos de usuários)
   ↓
12. catracaPessoaStep (sincroniza pessoas na Catraca)
   ↓
13. catracaCredencialPessoaStep (sincroniza credenciais na Catraca)
   ↓
14. fotoUsuarioStep (sincroniza fotos de usuários)
   ↓
15. paperlessDepartamentoStep (sincroniza departamentos no Paperless)
   ↓
16. paperlessUsuarioStep (sincroniza usuários no Paperless)
   ↓
17. paperlessUsuarioPerfilStep (sincroniza perfis de usuários no Paperless)
   ↓
18. desmarcarIndicadorStep (desmarca indicador de atualização)
   ↓
   (retorna ao passo 4 se houver mais páginas)
```

---

## Steps de Controle

### 1. parallelismStep
**Arquivo**: `BatchConfiguration.java` (linha 202)

**Objetivo**: Verificar se já existe uma execução do job em andamento para evitar processamento paralelo.

**Funcionamento**:
- Verifica através do `jobExecutionId` se o job já está em execução
- **Retorna `STOPPED`**: Se já existe execução em andamento → Job é finalizado
- **Retorna `CONTINUE`**: Se não há execução paralela → Job prossegue

**Serviço utilizado**: `ControleSincronizacaoRhService.verificarJobExecution()`

---

### 2. initializationStep
**Arquivo**: `BatchConfiguration.java` (linha 252)

**Objetivo**: Configurar a leitura de dados do serviço de RH.

**Funcionamento**:
- Configura autenticação com o Portal RH
- Define os endpoints:
  - **Servidores**: `/lista-servidores?page=`
  - **Lotações**: `/lista-lotacoes`
- Configura método HTTP: `POST`

**Credenciais**: `AutenticacaoForm.USUARIO` e `AutenticacaoForm.SENHA`

---

### 3. configurarPaginacaoReversaStep
**Arquivo**: `BatchConfiguration.java` (linha 181)

**Objetivo**: Configurar a paginação reversa para processar dados do RH.

**Funcionamento**:
- Obtém o total de páginas disponíveis
- Define a página inicial como a última página (paginação reversa)
- Zera o contador de páginas processadas

**Serviço utilizado**: `ReadRHService`

---

### 4. desmarcarIndicadorStep
**Arquivo**: `BatchConfiguration.java` (linha 192)

**Objetivo**: Desmarcar o indicador de atualização dos registros processados.

**Funcionamento**:
- Executa ao final de cada ciclo de processamento
- Desmarca `srh_indicador_atualizacao = 0` para os registros já processados
- Permite que novos registros sejam identificados na próxima execução

**Serviço utilizado**: `ControleSincronizacaoRhService.desmarcarIndicadorDeAtualizacao()`

---

## Steps de Sincronização Albanet

### 5. servicoRhStep
**Arquivo**: `AlbanetFactoryStep.java` (linha 38)

**Objetivo**: Ler dados de servidores do Portal RH e salvar na tabela de sincronização.

**Reader**: `servidorItemReader` - Lê dados do serviço REST do Portal RH  
**Processor**: `ServidorRhProcessor` - Transforma `ServidorDTO` em `ServidorSincronizacaoRh`  
**Writer**: `servidorSincronizacaoRhItemWriter` - Grava na tabela `SERVICO_SINCRONIZACAO_RH`

**Configurações**:
- **Chunk size**: 1
- **Skip limit**: 50.000
- **Exceções toleradas**: `SQLException`, `DeadlockLoserDataAccessException`, `SQLIntegrityConstraintViolationException`, `DataIntegrityViolationException`

**Decider**: `paginationDecider`
- Processa páginas de forma reversa
- A cada 20 páginas processadas, retorna `PROCESS_DATA` para processar os dados
- Caso contrário, retorna `CONTINUE` para ler a próxima página

---

### 6. lotacaoStep
**Arquivo**: `AlbanetFactoryStep.java` (linha 58)

**Objetivo**: Sincronizar lotações (unidades organizacionais) do Portal RH para a base ALBA.

**Reader**: `lotacaoDTOItemReader` - Lê lotações do serviço RH  
**Processor**: `LotacaoProcessor` - Transforma `LotacaoDTO` em `Lotacao`  
**Writer**: `lotacaoItemWriter` - Grava na tabela `AUT_LOTACAO`

**Configurações**:
- **Chunk size**: 1
- **Skip limit**: 5.000
- **Exceções toleradas**: `DeadlockLoserDataAccessException`, `SQLIntegrityConstraintViolationException`, `DataIntegrityViolationException`

---

### 7. enviarEmailExclusaoStep
**Arquivo**: `AlbanetFactoryStep.java` (linha 175)

**Objetivo**: Enviar emails de notificação para usuários que serão excluídos do sistema.

**Reader**: `usuarioAlbanetReader` - Busca usuários demissionados com status 'D' e email @alba  
**Processor**: `EmailExclusaoProcessor` - Prepara `EmailTemporaria` com dados de exclusão  
**Writer**: `envioEmailItemWriter` - Envia o email de notificação

**Configurações**:
- **Chunk size**: 1
- **Sem tolerância a falhas** (erros interrompem o processamento deste step)

**Critérios de seleção**:
```sql
WHERE usu_status = 'D' 
  AND usu_dt_demissao IS NOT NULL
  AND usu_email LIKE '%@alba%'
  AND uni_codigo <> 40
  AND usu_email NOT IN (
    SELECT u.usu_email 
    FROM AUT_USUARIO u 
    WHERE usu_status = 'A' 
      AND u.usu_email LIKE '%@alba%'
  )
```

---

### 8. usuarioAlbanetStep
**Arquivo**: `AlbanetFactoryStep.java` (linha 78)

**Objetivo**: Criar ou atualizar usuários no sistema Albanet.

**Reader**: `usuariosRhItemReader` - Lê da tabela `SERVICO_SINCRONIZACAO_RH` onde `srh_indicador_atualizacao = 1`  
**Processor**: `AlbanetProcessor` - Transforma `ServidorSincronizacaoRh` em `UsuarioAlbanet`  
**Writer**: `usuarioAlbanetItemWriter` - Grava na tabela `AUT_USUARIO`

**Configurações**:
- **Chunk size**: 1
- **Skip limit**: 1.000
- **Exceções toleradas**: `DeadlockLoserDataAccessException`, `SQLIntegrityConstraintViolationException`, `DataIntegrityViolationException`

**Observação**: Em ambiente de **localhost**, comentar o envio de email:
```java
// senhaService.enviarEmailUsuarioNovo(userAlbanetNovo);
```

---

### 9. enviarEmailProvisorioStep ⚠️
**Arquivo**: `AlbanetFactoryStep.java` (linha 97)

**Status**: Step declarado mas **NÃO está ativo** no fluxo de execução atual

**Objetivo**: Enviar emails provisórios para novos usuários (funcionalidade desabilitada).

**Reader**: `sincronizacaoItemReader`  
**Processor**: `EmailProvisorioProcessor`  
**Writer**: `usuarioAlbanetItemWriter`

**Configurações**:
- **Chunk size**: 1
- **Skip limit**: 1.000

---

### 10. fotoUsuarioStep
**Arquivo**: `AlbanetFactoryStep.java` (linha 117)

**Objetivo**: Sincronizar fotos de servidores do Portal RH para o sistema Albanet.

**Reader**: `sincronizacaoItemReader` - Lê servidores com indicador de atualização  
**Processor**: `FotoProcessor` - Processa e converte imagem para `Foto`  
**Writer**: `fotoUsuarioItemWriter` - Grava na tabela de fotos

**Configurações**:
- **Chunk size**: 1
- **Skip limit**: 1.000
- **Exceções toleradas**: `DeadlockLoserDataAccessException`, `SQLIntegrityConstraintViolationException`, `DataIntegrityViolationException`, `SQLGrammarException`

---

### 11. acessoUsuarioStep
**Arquivo**: `AlbanetFactoryStep.java` (linha 137)

**Objetivo**: Configurar grupos de acesso dos usuários no sistema.

**Reader**: `sincronizacaoItemReader` - Lê servidores com indicador de atualização  
**Processor**: `GrupoAcessoUsuarioProcessor` - Define grupos de acesso para `Usuario`  
**Writer**: `grupoAcessoUsuarioItemWriter` - Grava permissões de acesso

**Configurações**:
- **Chunk size**: 1
- **Skip limit**: 3.000
- **Exceções toleradas**: `DeadlockLoserDataAccessException`, `SQLIntegrityConstraintViolationException`, `DataIntegrityViolationException`

---

### 12. atualizacaoUsuarioAlbanetStep ⚠️
**Arquivo**: `AlbanetFactoryStep.java` (linha 156)

**Status**: Step declarado mas **NÃO está ativo** no fluxo de execução atual

**Objetivo**: Atualizar dados de usuários existentes no Albanet.

**Reader**: `usuariosRhItemReader`  
**Processor**: `AtualizacaoUsuarioAlbanetProcessor`  
**Writer**: `usuarioAlbanetItemWriter`

**Configurações**:
- **Chunk size**: 100 (maior que outros steps para performance)
- **Skip limit**: 1.000

---

## Steps de Sincronização Nopaper

### 13. nopeperCargoStep
**Arquivo**: `NopeperFactoryStep.java` (linha 91)

**Objetivo**: Sincronizar cargos (positions) das unidades para o sistema Nopaper via API REST.

**Reader**: `unidadeItemReader` - Lê todas as unidades da tabela `AUT_UNIDADE`  
**Processor**: `NopaperCargoProcessor` - Cria `NopaperCargoDTO` para cada unidade  
**Writer**: `nopaperCargoItemWriter` - Executa POST para API Nopaper

**Configurações**:
- **Chunk size**: 1
- **Skip limit**: 1.000
- **Exceções toleradas**: `HttpClientErrorException`

**Ambiente**:
- **Produção**: `STATUS_ID = "cc17374e-9586-4721-561f-08daf00060ac"`
- **Homologação**: `STATUS_ID = "dc7ce01b-8084-4201-ba26-08dad13ec0ff"`

---

### 14. nopeperCarregarTabelaUnidadeStep ⚠️
**Arquivo**: `NopeperFactoryStep.java` (linha 41)

**Status**: Step declarado mas **NÃO está ativo** no fluxo de execução atual

**Objetivo**: Carregar tabela auxiliar `UNIDADE_NOPAPER` com dados do Nopaper.

**Reader**: `unidadeItemReader`  
**Processor**: `NopaperCargoGetProcessor` - Executa GET na API Nopaper  
**Writer**: `unidadeNopaperItemWriter` - Insere na tabela `UNIDADE_NOPAPER`

**Configurações**:
- **Chunk size**: 1
- **Skip limit**: 5.000

---

### 15. nopeperGrupoStep
**Arquivo**: `NopeperFactoryStep.java` (linha 111)

**Objetivo**: Sincronizar grupos (lotações) para o sistema Nopaper via API REST.

**Reader**: `lotacaoItemReader` - Lê todas as lotações da tabela `AUT_LOTACAO`  
**Processor**: `NopaperGrupoProcessor` - Cria `NopaperGrupoDTO` para cada lotação  
**Writer**: `nopaperGrupoItemWriter` - Executa POST para API Nopaper

**Configurações**:
- **Chunk size**: 1
- **Skip limit**: 5.000
- **Exceções toleradas**: `HttpClientErrorException`

**Ambiente**:
- **Produção**: `GROUP_ID_NAO_LOTACAO_IDENTIFICADA = "e7b888bc-c377-467c-b2ae-1d6880bc9e0a"`
- **Homologação**: `GROUP_ID_NAO_LOTACAO_IDENTIFICADA = "c89c400f-ff2c-4cca-a38f-8d8d8fa2dd19"`

---

### 16. nopeperCarregarTabelaGrupoStep ⚠️
**Arquivo**: `NopeperFactoryStep.java` (linha 65)

**Status**: Step declarado mas **NÃO está ativo** no fluxo de execução atual

**Objetivo**: Carregar tabela auxiliar `GRUPO_NOPAPER` com dados do Nopaper.

**Reader**: `unidadeItemReader`  
**Processor**: `NopaperGrupoGetProcessor` - Executa GET na API Nopaper  
**Writer**: `grupoNopaperItemWriter` - Insere na tabela `GRUPO_NOPAPER`

**Configurações**:
- **Chunk size**: 5.000
- **Skip limit**: 10.000

---

### 17. nopeperUsuarioStep
**Arquivo**: `NopeperFactoryStep.java` (linha 131)

**Objetivo**: Sincronizar usuários para o sistema Nopaper via API REST.

**Reader**: `usuariosRhItemReader` - Lê servidores com indicador de atualização  
**Processor**: `NopaperUsuarioProcessor` - Cria `NopaperUsuarioDTO`  
**Writer**: `nopaperUsuarioItemWriter` - Executa POST/PUT para API Nopaper

**Configurações**:
- **Chunk size**: 1
- **Skip limit**: 10.000
- **Exceções toleradas**: `HttpClientErrorException`

**Constantes de Ambiente** (definidas em `NopaperUsuarioProcessor.java`):

#### Produção (comentar em localhost):
```java
private static final String STATUS_ID = "cc17374e-9586-4721-561f-08daf00060ac";
private static final String USER_ACCOUNT_TYPE_ID = "0beb4ed2-2251-4d48-84c0-4ddd99e7d5d1";
private static final String POSITION_ID_SEM_UNIDADE = "d4443866-5c66-4e07-ae26-1da1bb349b9e";
private static final String GROUP_ID_NAO_LOTACAO_IDENTIFICADA = "e7b888bc-c377-467c-b2ae-1d6880bc9e0a";
```

#### Homologação (descomentar em localhost):
```java
private static final String STATUS_ID = "dc7ce01b-8084-4201-ba26-08dad13ec0ff";
private static final String USER_ACCOUNT_TYPE_ID = "6d58a4f1-9b68-465b-95d8-c148d6706058";
private static final String POSITION_ID_SEM_UNIDADE = "8804cb76-22df-4966-bda0-065a519ece97";
private static final String GROUP_ID_NAO_LOTACAO_IDENTIFICADA = "c89c400f-ff2c-4cca-a38f-8d8d8fa2dd19";
```

---

## Steps de Sincronização Catraca

### 18. catracaPessoaStep
**Arquivo**: `CatracaFactoryStep.java` (linha 30)

**Objetivo**: Sincronizar dados de pessoas (servidores) no sistema de Catraca.

**Reader**: `sincronizacaoItemReader` - Lê servidores com indicador de atualização  
**Processor**: `CatracaAtualizarPessoaProcessor` - Transforma em `PessoaCatraca`  
**Writer**: `catracaPessoaItemWriter` - Grava no banco da Catraca

**Configurações**:
- **Chunk size**: 50 (processamento em lote para performance)
- **Skip limit**: 1.000
- **Exceções toleradas**: `DeadlockLoserDataAccessException`, `SQLIntegrityConstraintViolationException`, `DataIntegrityViolationException`

**Banco de dados**: Utiliza `DataSource` configurado em `CatracaDataSourceConfiguration`

---

### 19. catracaCredencialPessoaStep
**Arquivo**: `CatracaFactoryStep.java` (linha 50)

**Objetivo**: Sincronizar credenciais de acesso físico das pessoas na Catraca.

**Reader**: `sincronizacaoItemReader` - Lê servidores com indicador de atualização  
**Processor**: `CatracaCredencialPessoaProcessor` - Gera lista de `CredencialPessoa`  
**Writer**: `catracaItemWriter` - Grava credenciais no banco da Catraca

**Configurações**:
- **Chunk size**: 1
- **Skip limit**: 1.000
- **Exceções toleradas**: `DeadlockLoserDataAccessException`, `SQLIntegrityConstraintViolationException`, `DataIntegrityViolationException`

**Observação**: Retorna `List<CredencialPessoa>` pois uma pessoa pode ter múltiplas credenciais

---

## Steps de Sincronização Paperless

### 20. paperlessDepartamentoStep
**Arquivo**: `PaperlessFactoryStep.java` (linha 36)

**Objetivo**: Sincronizar departamentos (lotações) no sistema Paperless.

**Reader**: `lotacaoItemReader` - Lê todas as lotações da tabela `AUT_LOTACAO`  
**Processor**: `PaperlessDepartamentoProcessor` - Transforma `Lotacao` em `DepartamentoUsuario`  
**Writer**: `paperlessDepartamentoItemWriter` - Grava no banco do Paperless

**Configurações**:
- **Chunk size**: 1
- **Skip limit**: 1.000
- **Exceções toleradas**: `SQLException`, `DeadlockLoserDataAccessException`, `SQLIntegrityConstraintViolationException`, `DataIntegrityViolationException`

**Banco de dados**: Utiliza `DataSource` configurado em `PaperlessDataSourceConfiguration`

---

### 21. paperlessUsuarioStep
**Arquivo**: `PaperlessFactoryStep.java` (linha 57)

**Objetivo**: Sincronizar usuários no sistema Paperless.

**Reader**: `sincronizacaoItemReader` - Lê servidores com indicador de atualização  
**Processor**: `PaperlessUsuarioProcessor` - Transforma em `UsuarioProcesso`  
**Writer**: `paperlessUsuarioItemWriter` - Grava no banco do Paperless

**Configurações**:
- **Chunk size**: 1
- **Skip limit**: 1.000
- **Exceções toleradas**: `SQLException`, `DeadlockLoserDataAccessException`, `SQLIntegrityConstraintViolationException`, `DataIntegrityViolationException`

---

### 22. paperlessUsuarioPerfilStep
**Arquivo**: `PaperlessFactoryStep.java` (linha 78)

**Objetivo**: Sincronizar perfis de acesso dos usuários no sistema Paperless.

**Reader**: `sincronizacaoItemReader` - Lê servidores com indicador de atualização  
**Processor**: `PaperlessUsuarioPerfilProcessor` - Gera lista de `PerfilUsuario`  
**Writer**: `paperlessUsuarioPerfilItemWriter` - Grava perfis no banco do Paperless

**Configurações**:
- **Chunk size**: 1
- **Skip limit**: 1.000
- **Exceções toleradas**: `DeadlockLoserDataAccessException`, `SQLIntegrityConstraintViolationException`, `DataIntegrityViolationException`

**Observação**: Retorna `List<PerfilUsuario>` pois um usuário pode ter múltiplos perfis

---

## Diagrama de Fluxo

```mermaid
flowchart TD
    Start([Início do Job]) --> P1[parallelismStep]
    P1 -->|STOPPED| End1([Fim - Job já em execução])
    P1 -->|CONTINUE| P2[initializationStep]
    P2 --> P3[configurarPaginacaoReversaStep]
    P3 --> Loop1[servicoRhStep]
    
    Loop1 --> Dec1{paginationDecider}
    Dec1 -->|CONTINUE| Loop1
    Dec1 -->|PROCESS_DATA| P4[lotacaoStep]
    
    P4 --> P5[enviarEmailExclusaoStep]
    P5 --> P6[usuarioAlbanetStep]
    
    P6 --> N1[nopeperCargoStep]
    N1 --> N2[nopeperGrupoStep]
    N2 --> N3[nopeperUsuarioStep]
    
    N3 --> P7[acessoUsuarioStep]
    
    P7 --> C1[catracaPessoaStep]
    C1 --> C2[catracaCredencialPessoaStep]
    
    C2 --> P8[fotoUsuarioStep]
    
    P8 --> PL1[paperlessDepartamentoStep]
    PL1 --> PL2[paperlessUsuarioStep]
    PL2 --> PL3[paperlessUsuarioPerfilStep]
    
    PL3 --> P9[desmarcarIndicadorStep]
    
    P9 --> Dec2{mainLoopDecider}
    Dec2 -->|CONTINUE| Loop1
    Dec2 -->|COMPLETED| End2([Fim - Processamento Concluído])
    
    style P1 fill:#e1f5ff
    style P2 fill:#e1f5ff
    style P3 fill:#e1f5ff
    style P9 fill:#e1f5ff
    style Loop1 fill:#fff4e1
    style P4 fill:#fff4e1
    style P5 fill:#ffe1e1
    style P6 fill:#ffe1e1
    style P7 fill:#ffe1e1
    style P8 fill:#ffe1e1
    style N1 fill:#e8f5e9
    style N2 fill:#e8f5e9
    style N3 fill:#e8f5e9
    style C1 fill:#f3e5f5
    style C2 fill:#f3e5f5
    style PL1 fill:#fff3e0
    style PL2 fill:#fff3e0
    style PL3 fill:#fff3e0
```

### Legenda de Cores:
- 🔵 **Azul claro**: Steps de controle e configuração
- 🟡 **Amarelo claro**: Steps de leitura do Portal RH
- 🔴 **Vermelho claro**: Steps de sincronização Albanet
- 🟢 **Verde claro**: Steps de sincronização Nopaper
- 🟣 **Roxo claro**: Steps de sincronização Catraca
- 🟠 **Laranja claro**: Steps de sincronização Paperless

---

## 📊 Tabela Resumo dos Steps

| # | Nome do Step | Sistema | Reader | Processor | Writer | Chunk | Skip Limit |
|---|--------------|---------|--------|-----------|--------|-------|------------|
| 1 | parallelismStep | Controle | - | - | - | - | - |
| 2 | initializationStep | Controle | - | - | - | - | - |
| 3 | configurarPaginacaoReversaStep | Controle | - | - | - | - | - |
| 4 | servicoRhStep | RH | servidorItemReader | ServidorRhProcessor | servidorSincronizacaoRhItemWriter | 1 | 50.000 |
| 5 | lotacaoStep | RH | lotacaoDTOItemReader | LotacaoProcessor | lotacaoItemWriter | 1 | 5.000 |
| 6 | enviarEmailExclusaoStep | Albanet | usuarioAlbanetReader | EmailExclusaoProcessor | envioEmailItemWriter | 1 | 0 |
| 7 | usuarioAlbanetStep | Albanet | usuariosRhItemReader | AlbanetProcessor | usuarioAlbanetItemWriter | 1 | 1.000 |
| 8 | nopeperCargoStep | Nopaper | unidadeItemReader | NopaperCargoProcessor | nopaperCargoItemWriter | 1 | 1.000 |
| 9 | nopeperGrupoStep | Nopaper | lotacaoItemReader | NopaperGrupoProcessor | nopaperGrupoItemWriter | 1 | 5.000 |
| 10 | nopeperUsuarioStep | Nopaper | usuariosRhItemReader | NopaperUsuarioProcessor | nopaperUsuarioItemWriter | 1 | 10.000 |
| 11 | acessoUsuarioStep | Albanet | sincronizacaoItemReader | GrupoAcessoUsuarioProcessor | grupoAcessoUsuarioItemWriter | 1 | 3.000 |
| 12 | catracaPessoaStep | Catraca | sincronizacaoItemReader | CatracaAtualizarPessoaProcessor | catracaPessoaItemWriter | 50 | 1.000 |
| 13 | catracaCredencialPessoaStep | Catraca | sincronizacaoItemReader | CatracaCredencialPessoaProcessor | catracaItemWriter | 1 | 1.000 |
| 14 | fotoUsuarioStep | Albanet | sincronizacaoItemReader | FotoProcessor | fotoUsuarioItemWriter | 1 | 1.000 |
| 15 | paperlessDepartamentoStep | Paperless | lotacaoItemReader | PaperlessDepartamentoProcessor | paperlessDepartamentoItemWriter | 1 | 1.000 |
| 16 | paperlessUsuarioStep | Paperless | sincronizacaoItemReader | PaperlessUsuarioProcessor | paperlessUsuarioItemWriter | 1 | 1.000 |
| 17 | paperlessUsuarioPerfilStep | Paperless | sincronizacaoItemReader | PaperlessUsuarioPerfilProcessor | paperlessUsuarioPerfilItemWriter | 1 | 1.000 |
| 18 | desmarcarIndicadorStep | Controle | - | - | - | - | - |

---

## 🔧 Configurações e Pontos de Atenção

### Execução em Localhost

Para executar o job em ambiente de desenvolvimento, seguir as orientações do arquivo `README.txt`:

#### 1. Albanet
Comentar no arquivo `AlbanetProcessor.java`:
```java
// senhaService.enviarEmailUsuarioNovo(userAlbanetNovo);
```

#### 2. Nopaper
**Comentar** (valores de produção):
```java
// private static final String STATUS_ID = "cc17374e-9586-4721-561f-08daf00060ac";
// private static final String USER_ACCOUNT_TYPE_ID = "0beb4ed2-2251-4d48-84c0-4ddd99e7d5d1";
// private static final String POSITION_ID_SEM_UNIDADE = "d4443866-5c66-4e07-ae26-1da1bb349b9e";
// private static final String GROUP_ID_NAO_LOTACAO_IDENTIFICADA = "e7b888bc-c377-467c-b2ae-1d6880bc9e0a";
```

**Descomentar** (valores de homologação):
```java
private static final String STATUS_ID = "dc7ce01b-8084-4201-ba26-08dad13ec0ff";
private static final String USER_ACCOUNT_TYPE_ID = "6d58a4f1-9b68-465b-95d8-c148d6706058";
private static final String POSITION_ID_SEM_UNIDADE = "8804cb76-22df-4966-bda0-065a519ece97";
private static final String GROUP_ID_NAO_LOTACAO_IDENTIFICADA = "c89c400f-ff2c-4cca-a38f-8d8d8fa2dd19";
```

#### 3. Application.properties
Confirmar URLs dos serviços:
```properties
app.restservice.base.rh=http://portalrh.alba.ba.gov.br/api/v1
app.restservice.base.nopaper=https://service-nopaper-alba-rel.azurewebsites.net/public/v1
```

Confirmar banco de dados (Homologação):
```properties
database.driver=com.microsoft.sqlserver.jdbc.SQLServerDriver
database.url=jdbc:sqlserver://albanet143.alba.ba.gov.br;database=Intranet
```

Para produção:
```properties
database.driver=com.microsoft.sqlserver.jdbc.SQLServerDriver
database.url=jdbc:sqlserver://albanet122.alba.ba.gov.br;database=Intranet
```

### Paginação Reversa

O job utiliza **paginação reversa** para processar dados do Portal RH:
- Obtém o total de páginas disponíveis
- Inicia da última página e processa em ordem reversa
- A cada **20 páginas** processadas, executa as sincronizações nos sistemas
- Após processar todas as páginas, o `mainLoopDecider` verifica se há mais dados

### Tolerância a Falhas

Todos os steps de processamento implementam **fault tolerance**:
- Permitem um número configurável de erros (`skipLimit`)
- Continuam o processamento mesmo com falhas individuais
- Registram erros sem interromper o job completo

### DataSources Múltiplos

O job se conecta a **4 bancos de dados diferentes**:
1. **Intranet (Produção)**: Banco principal com dados de usuários Albanet
2. **Catraca**: Banco do sistema de controle de acesso
3. **Paperless**: Banco do sistema de processos digitais
4. **Portal RH**: API REST (não é banco de dados direto)

Configurações em:
- `DataSourceConfiguration.java`
- `CatracaDataSourceConfiguration.java`
- `PaperlessDataSourceConfiguration.java`

---

## 📝 Tabelas de Banco de Dados

### Tabelas Leitura (Input)
- `SERVICO_SINCRONIZACAO_RH` (srh_indicador_atualizacao = 1)
- `AUT_LOTACAO`
- `AUT_UNIDADE`
- `AUT_USUARIO`

### Tabelas Escrita (Output)

#### Albanet
- `SERVICO_SINCRONIZACAO_RH`
- `AUT_LOTACAO`
- `AUT_USUARIO`
- Tabela de fotos (nome não especificado)
- Tabelas de grupos/permissões

#### Nopaper (via API REST)
- Positions (Cargos)
- Groups (Grupos)
- Users (Usuários)

#### Catraca
- Tabela de pessoas
- Tabela de credenciais

#### Paperless
- Tabela de departamentos
- Tabela de usuários
- Tabela de perfis

---

## 🚀 Melhorias Sugeridas

1. **Externalizar constantes**: Mover IDs de ambiente (produção/homologação) para `application.properties`
2. **Monitoramento**: Implementar logs estruturados para acompanhamento em produção
3. **Retry Policy**: Configurar retries automáticos para chamadas de API REST
4. **Health Check**: Adicionar validações de conectividade antes de iniciar processamento
5. **Métricas**: Implementar counters para acompanhar quantidade de registros processados/falhados
6. **Notification**: Enviar notificação ao final do job com estatísticas de execução

---

**Documentação gerada em**: Janeiro/2026  
**Versão do Job**: Spring Batch 2.x  
**Sistema**: job_sync_springbatch_rh  
**Organização**: Assembleia Legislativa do Estado da Bahia (ALBA)
