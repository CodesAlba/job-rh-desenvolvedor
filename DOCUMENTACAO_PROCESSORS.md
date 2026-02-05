# Documentação dos Processors - Job Sync Spring Batch RH

## 📋 Índice
- [Visão Geral](#visão-geral)
- [Processors Albanet](#processors-albanet)
- [Processors Nopaper](#processors-nopaper)
- [Processors Catraca](#processors-catraca)
- [Processors Paperless](#processors-paperless)
- [Tabela Resumo](#tabela-resumo)

---

## Visão Geral

Os **Processors** são componentes do Spring Batch responsáveis pela transformação de dados entre a leitura (`Reader`) e a escrita (`Writer`). Eles implementam a interface `ItemProcessor<I, O>` onde:
- **I**: Tipo de entrada (Input)
- **O**: Tipo de saída (Output)

O job possui **18 processors** organizados em 4 categorias principais:
- **Albanet**: Processamento de usuários, lotações e fotos
- **Nopaper**: Sincronização com API REST do Nopaper
- **Catraca**: Controle de acesso físico
- **Paperless**: Gestão de processos digitais

---

## Processors Albanet

### 1. ServidorRhProcessor

**Arquivo**: `ServidorRhProcessor.java`

**Responsabilidade**: Processar dados de servidores vindos do Portal RH e preparar para gravação na tabela de sincronização.

**Transformação**: `ServidorDTO` → `ServidorSincronizacaoRh`

**Lógica Principal**:

1. **Verifica se o servidor já existe** no banco através da matrícula
2. **Se NÃO existe**:
   - Cria novo registro
   - Marca como `NOVO SERVIDOR`
   - Define `identificadorAtualizacao = 1`
   - Gera log de inclusão

3. **Se já existe**:
   - Compara todos os campos com o registro existente
   - Detecta alterações em: email, nome, CPF, status, unidade, lotação, refeitório, vacinação, foto
   - Se detecta alteração, atualiza todos os dados
   - Gera log de cada campo alterado
   - Se não há alterações, retorna `null` (não grava)

**Regras de Negócio**:

```java
// Email: Só atualiza se o email atual NÃO for @alba.ba.gov.br
if (!servidor.getEmail().contains("@alba.ba.gov.br")) {
    atualiza = true;
}

// Nome: Se não informado, define padrão
if (servidorDTO.getNome() == null) {
    servidorDTO.setNome("NOME NÃO INFORMADO PELO RH");
}
```

**Campos Processados**:
- `codigo` (matrícula)
- `nome`
- `foto` (Base64)
- `unidade` / `unidade_id`
- `lotacao` / `lotacao_id`
- `status`
- `cpf`
- `email`
- `refeitorio`
- `vacinado`
- `pagina`
- `indicadorAtualizacao`
- `dataUltimaSincronizacao`

**Logging**: Utiliza `LogService` para gerar histórico de alterações

---

### 2. AlbanetProcessor

**Arquivo**: `AlbanetProcessor.java`

**Responsabilidade**: Criar ou atualizar usuários no sistema Albanet.

**Transformação**: `ServidorSincronizacaoRh` → `UsuarioAlbanet`

**Lógica Principal**:

1. **Busca usuário** pelo código (matrícula) com lotação
2. **Se NÃO existe**:
   - Cria novo `UsuarioAlbanet`
   - Define dados do usuário via `UsuarioAlbanetService.setarDadosDoUsuarioAlbanet()`
   - **Envia email de boas-vindas** com senha provisória
   - Retorna novo usuário

3. **Se existe E tem flag de sincronização**:
   - Atualiza dados via `UsuarioAlbanetService.setarDadosDoUsuarioAlbanetUpdate()`
   - Retorna usuário atualizado

**⚠️ Importante para Localhost**:
```java
// Comentar esta linha em ambiente de desenvolvimento
senhaService.enviarEmailUsuarioNovo(userAlbanetNovo);
```

**Serviços Utilizados**:
- `AlbanetUsuarioRepository`: Consulta usuários
- `UsuarioAlbanetService`: Lógica de negócio
- `EmailService`: Envio de emails (desabilitar em localhost)

---

### 3. AtualizacaoUsuarioAlbanetProcessor ⚠️

**Arquivo**: `AtualizacaoUsuarioAlbanetProcessor.java`

**Status**: Declarado mas **NÃO ATIVO** no fluxo atual

**Responsabilidade**: Atualizar dados de usuários existentes no Albanet

**Transformação**: `ServidorSincronizacaoRh` → `UsuarioAlbanet`

---

### 4. LotacaoProcessor

**Arquivo**: `LotacaoProcessor.java`

**Responsabilidade**: Processar lotações (unidades organizacionais) do Portal RH.

**Transformação**: `LotacaoDTO` → `Lotacao`

**Lógica Principal**:

1. **Busca lotação** pelo código RH
2. **Se NÃO existe**:
   - Cria nova lotação
   - Define campos obrigatórios

**Regras de Negócio**:

```java
// Sigla: Define padrão se não informada
if (lotacaoDTO.getSigla() == null || lotacaoDTO.getSigla().isEmpty()) {
    lotacao.setSigla("NAO INFORMADA RH");
}

// Gabinete: Identifica se é gabinete pelo nome
if (lotacao.getNome().contains("GAB")) {
    lotacao.setGabinete("1");
} else {
    lotacao.setGabinete("0");
}

// Valores padrão
lotacao.setAtivo("S");
lotacao.setSetor("1");
```

**Campos Processados**:
- `nome`
- `lotacaoCodigoRH` (ID do Portal RH)
- `codigo` = `lotacaoCodigoRH`.toString()
- `codigoBackup` = `lotacaoCodigoRH`.toString()
- `sigla`
- `ativo` = "S"
- `setor` = "1"
- `gabinete` = "0" ou "1"

---

### 5. FotoProcessor

**Arquivo**: `FotoProcessor.java`

**Responsabilidade**: Processar fotos de servidores (conversão Base64 para bytes).

**Transformação**: `ServidorSincronizacaoRh` → `Foto`

**Lógica Principal**:

1. **Verifica se há foto** no registro
2. **Se existe foto**:
   - Busca usuário Albanet correspondente
   - Decodifica Base64 para byte array
   - Valida tamanho da imagem
   - Cria objeto `Foto`

**Processamento de Imagem**:

```java
// Decodifica Base64
String fotoBase64 = servidorSincronizacaoRh.getFoto();
Base64.Decoder mimeDecoder = java.util.Base64.getMimeDecoder();
byte[] decodeFoto = mimeDecoder.decode(fotoBase64);

// Valida tamanho (máx 5.6MB)
ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(decodeFoto);
int size = byteArrayInputStream.available();
if (size >= 5600000) {
    fotoUsuario.setConteudo(null); // Rejeita foto muito grande
}
```

**Campos Processados**:
- `codigo` (matrícula do usuário)
- `usuarioAlbanet` (referência)
- `conteudo` (byte array da imagem)
- `tipo` = "W" (Web)

**Tratamento de Erros**: Try-catch para falhas na decodificação Base64

**Limite de Tamanho**: Fotos maiores que ~5.6MB são rejeitadas

---

### 6. EmailProvisorioProcessor ⚠️

**Arquivo**: `EmailProvisorioProcessor.java`

**Status**: Declarado mas **NÃO ATIVO** no fluxo atual

**Responsabilidade**: Processar envio de emails provisórios para usuários

**Transformação**: `ServidorSincronizacaoRh` → `UsuarioAlbanet`

---

### 7. EmailExclusaoProcessor

**Arquivo**: `EmailExclusaoProcessor.java`

**Responsabilidade**: Preparar emails de notificação para usuários que serão excluídos.

**Transformação**: `UsuarioAlbanet` → `EmailTemporaria`

**Lógica Principal**:

1. Recebe usuário com status "D" (Demitido)
2. Cria objeto `EmailTemporaria` com:
   - Email do destinatário
   - Assunto: Notificação de exclusão
   - Corpo: Mensagem informando sobre desligamento
   - Data de envio

**Critérios de Seleção** (aplicados no Reader):
- Status = 'D' (Demitido)
- Data de demissão preenchida
- Email corporativo @alba
- Unidade diferente de 40
- Email não pertence a usuário ativo

---

### 8. GrupoAcessoUsuarioProcessor

**Arquivo**: `GrupoAcessoUsuarioProcessor.java`

**Responsabilidade**: Definir grupos de acesso para usuários no sistema.

**Transformação**: `ServidorSincronizacaoRh` → `Usuario`

**Lógica Principal**:

1. Busca usuário por código
2. Define grupos de acesso baseado em:
   - Lotação
   - Unidade
   - Tipo de cargo (Deputado/Servidor)
3. Aplica perfis de permissão

**Tipos de Grupos**:
- Grupos por lotação
- Grupos por unidade
- Grupos administrativos
- Grupos funcionais

---

## Processors Nopaper

### 9. NopaperCargoProcessor

**Arquivo**: `NopaperCargoProcessor.java`

**Responsabilidade**: Processar cargos (positions) para envio ao Nopaper via API.

**Transformação**: `UnidadeUsuario` → `NopaperCargoDTO`

**Lógica Principal**:

1. **Verifica se o cargo já existe** na tabela `UNIDADE_NOPAPER`
2. **Se NÃO existe**:
   - Cria `NopaperCargoDTO`
   - Define tipo de cargo (Deputado ou Servidor)
   - Configura campos para API

**Tipos de Cargo**:

```java
// Constantes de Produção
private static final String ID_TIPO_CARGO_DEPUTADO = "dfac6e21-f1c5-4396-b426-08dc33d01e91";
private static final String ID_TIPO_CARGO_SERVIDOR = "2ec16aac-900d-49b3-b427-08dc33d01e91";

// Constantes de Homologação (comentadas)
// private static final String ID_TIPO_CARGO_SERVIDOR = "e869c80e-7029-4900-59e9-08dc2d792d29";
// private static final String ID_TIPO_CARGO_DEPUTADO = "f143ec03-866e-41d9-59e8-08dc2d792d29";

// Regra de negócio
if (unidadeUsuario.getCodigo().equals("1")) {
    nopaperCargoDTO.setTypeId(ID_TIPO_CARGO_DEPUTADO);
    nopaperCargoDTO.setTypeName("Deputado");
} else {
    nopaperCargoDTO.setTypeId(ID_TIPO_CARGO_SERVIDOR);
    nopaperCargoDTO.setTypeName("Servidor");
}
```

**Campos Processados**:
- `externalId` (código da unidade)
- `typeId` (GUID do tipo de cargo)
- `typeName` ("Deputado" ou "Servidor")
- `name` (nome da unidade)
- `description` (descrição)
- `order` = 999 (ordem de exibição)

---

### 10. NopaperCargoGetProcessor ⚠️

**Arquivo**: `NopaperCargoGetProcessor.java`

**Status**: Declarado mas **NÃO ATIVO** no fluxo atual

**Responsabilidade**: Buscar cargos existentes no Nopaper e popular tabela auxiliar

**Transformação**: `UnidadeUsuario` → `List<UnidadeNopaper>`

---

### 11. NopaperGrupoProcessor

**Arquivo**: `NopaperGrupoProcessor.java`

**Responsabilidade**: Processar grupos (lotações) para envio ao Nopaper via API.

**Transformação**: `Lotacao` → `NopaperGrupoDTO`

**Lógica Principal**:

1. Verifica se o grupo já existe na tabela `GRUPO_NOPAPER`
2. Se não existe, cria `NopaperGrupoDTO` com dados da lotação

**Campos Processados**:
- `externalId` (código da lotação)
- `name` (nome da lotação)
- `typeId` (tipo de grupo)
- `description` (descrição)
- `status` (ativo/inativo)

---

### 12. NopaperGrupoGetProcessor ⚠️

**Arquivo**: `NopaperGrupoGetProcessor.java`

**Status**: Declarado mas **NÃO ATIVO** no fluxo atual

**Responsabilidade**: Buscar grupos existentes no Nopaper e popular tabela auxiliar

**Transformação**: `UnidadeUsuario` → `List<GrupoNopaper>`

---

### 13. NopaperUsuarioProcessor

**Arquivo**: `NopaperUsuarioProcessor.java`

**Responsabilidade**: Processar usuários para sincronização com Nopaper via API REST.

**Transformação**: `ServidorSincronizacaoRh` → `NopaperUsuarioDTO`

**Lógica Principal**:

1. **Busca usuário Albanet** por matrícula
2. **Valida pré-requisitos**:
   - Deve ter lotação válida
   - Deve ter código de unidade
   - Deve existir no sistema `Usuario`
3. **Busca usuário no Nopaper** via API (por CPF)
4. **Se existe no Nopaper**: Define `id` para UPDATE
5. **Se não existe**: Deixa `id` null para INSERT
6. **Monta DTO completo** com todos os campos

**Constantes de Ambiente**:

```java
// PRODUÇÃO ✓ (valores ativos)
private static final String STATUS_ID_ATIVO = "633e55cc-1622-4acc-3ba7-08dc33cddb39";
private static final String STATUS_ID_DEMITIDO = "9b51c94e-eaa5-4865-3baa-08dc33cddb39";
private static final String USER_ACCOUNT_TYPE_ID = "edc1d75e-d514-40e5-6616-08dc33cddbd8";
private static final String POSITION_ID_SEM_UNIDADE = "1554c798-da8c-4265-9c9a-08dc33d01fc3";
private static final String GROUP_ID_NAO_LOTACAO_IDENTIFICADA = "e7b888bc-c377-467c-b2ae-1d6880bc9e0a";

// HOMOLOGAÇÃO (comentadas)
// private static final String STATUS_ID_ATIVO = "b579cca7-3356-4d76-5632-08dc2d77a827";
// private static final String STATUS_ID_DEMITIDO = "84d109f0-1674-4fca-5635-08dc2d77a827";
// private static final String USER_ACCOUNT_TYPE_ID = "31a6d225-ed21-4c46-bc90-08dc2d77a8d8";
// private static final String POSITION_ID_SEM_UNIDADE = "8804cb76-22df-4966-bda0-065a519ece97";
// private static final String GROUP_ID_NAO_LOTACAO_IDENTIFICADA = "c89c400f-ff2c-4cca-a38f-8d8d8fa2dd19";
```

**Campos Processados**:

```java
// Identificação
nopaperUsuarioDTO.setExternalId(usuario.getCodigo().toString());
nopaperUsuarioDTO.setUserName(userAlbanet.getCodigo().toString());
nopaperUsuarioDTO.setRegistration(userAlbanet.getCodigo().toString());
nopaperUsuarioDTO.setDocument(userAlbanet.getCpf());
nopaperUsuarioDTO.setName(userAlbanet.getNome());

// Email
if (userAlbanet.getEmail() == null) {
    nopaperUsuarioDTO.setEmail(usuarioAlbanetService.gerarEmail().toLowerCase());
} else {
    nopaperUsuarioDTO.setEmail(userAlbanet.getEmail().toLowerCase());
}

// Status
nopaperUsuarioDTO.setStatus("Enabled"); // padrão
nopaperUsuarioDTO.setUserStatusId(STATUS_ID_ATIVO);
if (userAlbanet.getStatus().equals("D")) {
    nopaperUsuarioDTO.setStatus("Disabled");
    nopaperUsuarioDTO.setUserStatusId(STATUS_ID_DEMITIDO);
}

// Valores padrão
nopaperUsuarioDTO.setPassword("!Alba1234");
nopaperUsuarioDTO.setLegalType("Person");
nopaperUsuarioDTO.setIdCard("9999999999");
nopaperUsuarioDTO.setPhoneNumber("7199999999");
nopaperUsuarioDTO.setIdCardIssuer("SSP - Secretaria de Segurança Pública");
nopaperUsuarioDTO.setUserAccountTypeId(USER_ACCOUNT_TYPE_ID);
nopaperUsuarioDTO.setUserAccountTypeName("Servidor");
nopaperUsuarioDTO.setPreRegistration(false);
nopaperUsuarioDTO.setIntegrateLinksManually(false);

// Datas (geradas dinamicamente)
nopaperUsuarioDTO.setDate(LocalDateTime.now().minusYears(21).toString());
nopaperUsuarioDTO.setDateIdCard(LocalDateTime.now().minusDays(1).toString());
```

**Grupo Primário** (Lotação):

```java
PrimaryUserGroup primaryGroup = new PrimaryUserGroup();
primaryGroup.setIsPrimary(true);
primaryGroup.setMainResponsibleGroup(false);
primaryGroup.setStatus("Enabled");

// Posição (Cargo/Unidade)
UnidadeNopaper unidade = unidadeNopaperRepository.findByExternalId(userAlbanet.getCodigoUnidade().toString());
if (unidade == null) {
    primaryGroup.setPositionId(POSITION_ID_SEM_UNIDADE);
} else {
    primaryGroup.setPositionId(unidade.getIdNopaper());
}

// Grupo (Lotação)
GrupoNopaper grupo = grupoNopaperRepository.findByExternalId(userAlbanet.getLotacao().getCodigo());
if (grupo == null) {
    primaryGroup.setGroupId(GROUP_ID_NAO_LOTACAO_IDENTIFICADA);
} else {
    primaryGroup.setGroupId(grupo.getIdNopaper());
}
```

**Regras de Negócio**:
- Usuário só é processado se tiver lotação e unidade válidas
- Email gerado automaticamente se não informado
- Data de nascimento simulada (21 anos atrás)
- Data de emissão do RG simulada (1 dia atrás)
- Senha padrão: `!Alba1234`

---

## Processors Catraca

### 14. CatracaAtualizarPessoaProcessor

**Arquivo**: `CatracaAtualizarPessoaProcessor.java`

**Responsabilidade**: Atualizar dados de pessoas no sistema de Catraca.

**Transformação**: `ServidorSincronizacaoRh` → `PessoaCatraca`

**Lógica Principal**:

1. Busca usuário Albanet correspondente
2. Cria ou atualiza dados de pessoa na Catraca
3. Mapeia campos: matrícula, nome, CPF, unidade, status

**Campos Processados**:
- `matricula`
- `nome`
- `cpf`
- `unidade`
- `status` (ativo/inativo)
- `foto` (referência)

---

### 15. CatracaCredencialPessoaProcessor

**Arquivo**: `CatracaCredencialPessoaProcessor.java`

**Responsabilidade**: Processar credenciais de acesso físico das pessoas.

**Transformação**: `ServidorSincronizacaoRh` → `List<CredencialPessoa>`

**Lógica Principal**:

1. Busca usuário Albanet
2. Gera lista de credenciais (cartão, biometria, etc.)
3. Define permissões de acesso

**Output**: Retorna `List<CredencialPessoa>` porque uma pessoa pode ter múltiplas credenciais

**Tipos de Credencial**:
- Cartão RFID
- Biometria
- Senha numérica

---

## Processors Paperless

### 16. PaperlessDepartamentoProcessor

**Arquivo**: `PaperlessDepartamentoProcessor.java`

**Responsabilidade**: Sincronizar departamentos (lotações) no Paperless.

**Transformação**: `Lotacao` → `DepartamentoUsuario`

**Lógica Principal**:

1. Recebe lotação
2. Mapeia para `DepartamentoUsuario` do Paperless
3. Define campos: código, nome, sigla, status

**Campos Processados**:
- `codigo`
- `nome`
- `sigla`
- `ativo`

---

### 17. PaperlessUsuarioProcessor

**Arquivo**: `PaperlessUsuarioProcessor.java`

**Responsabilidade**: Sincronizar usuários no sistema Paperless.

**Transformação**: `ServidorSincronizacaoRh` → `UsuarioProcesso`

**Lógica Principal**:

1. Busca usuário Albanet
2. Cria ou atualiza `UsuarioProcesso`
3. Define departamento, permissões, status

**Campos Processados**:
- `codigo` (matrícula)
- `nome`
- `email`
- `departamento_id`
- `status`
- `perfil`

---

### 18. PaperlessUsuarioPerfilProcessor

**Arquivo**: `PaperlessUsuarioPerfilProcessor.java`

**Responsabilidade**: Sincronizar perfis de acesso dos usuários no Paperless.

**Transformação**: `ServidorSincronizacaoRh` → `List<PerfilUsuario>`

**Lógica Principal**:

1. Busca usuário Albanet
2. Define perfis baseado em:
   - Lotação
   - Unidade
   - Cargo
3. Cria lista de perfis

**Output**: Retorna `List<PerfilUsuario>` porque um usuário pode ter múltiplos perfis

**Tipos de Perfil**:
- Perfil básico
- Perfil administrativo
- Perfil gestor
- Perfil específico por departamento

---

## 📊 Tabela Resumo dos Processors

| # | Processor | Sistema | Input | Output | Função Principal | Ativo |
|---|-----------|---------|-------|--------|------------------|-------|
| 1 | ServidorRhProcessor | RH | ServidorDTO | ServidorSincronizacaoRh | Comparar e marcar alterações | ✅ |
| 2 | AlbanetProcessor | Albanet | ServidorSincronizacaoRh | UsuarioAlbanet | Criar/atualizar usuários | ✅ |
| 3 | AtualizacaoUsuarioAlbanetProcessor | Albanet | ServidorSincronizacaoRh | UsuarioAlbanet | Atualizar usuários existentes | ❌ |
| 4 | LotacaoProcessor | Albanet | LotacaoDTO | Lotacao | Processar lotações | ✅ |
| 5 | FotoProcessor | Albanet | ServidorSincronizacaoRh | Foto | Decodificar Base64 para imagem | ✅ |
| 6 | EmailProvisorioProcessor | Albanet | ServidorSincronizacaoRh | UsuarioAlbanet | Enviar emails provisórios | ❌ |
| 7 | EmailExclusaoProcessor | Albanet | UsuarioAlbanet | EmailTemporaria | Notificar exclusão | ✅ |
| 8 | GrupoAcessoUsuarioProcessor | Albanet | ServidorSincronizacaoRh | Usuario | Definir grupos de acesso | ✅ |
| 9 | NopaperCargoProcessor | Nopaper | UnidadeUsuario | NopaperCargoDTO | Criar cargos (positions) | ✅ |
| 10 | NopaperCargoGetProcessor | Nopaper | UnidadeUsuario | List\<UnidadeNopaper\> | Buscar cargos existentes | ❌ |
| 11 | NopaperGrupoProcessor | Nopaper | Lotacao | NopaperGrupoDTO | Criar grupos | ✅ |
| 12 | NopaperGrupoGetProcessor | Nopaper | UnidadeUsuario | List\<GrupoNopaper\> | Buscar grupos existentes | ❌ |
| 13 | NopaperUsuarioProcessor | Nopaper | ServidorSincronizacaoRh | NopaperUsuarioDTO | Sincronizar usuários | ✅ |
| 14 | CatracaAtualizarPessoaProcessor | Catraca | ServidorSincronizacaoRh | PessoaCatraca | Atualizar pessoas | ✅ |
| 15 | CatracaCredencialPessoaProcessor | Catraca | ServidorSincronizacaoRh | List\<CredencialPessoa\> | Criar credenciais | ✅ |
| 16 | PaperlessDepartamentoProcessor | Paperless | Lotacao | DepartamentoUsuario | Sincronizar departamentos | ✅ |
| 17 | PaperlessUsuarioProcessor | Paperless | ServidorSincronizacaoRh | UsuarioProcesso | Sincronizar usuários | ✅ |
| 18 | PaperlessUsuarioPerfilProcessor | Paperless | ServidorSincronizacaoRh | List\<PerfilUsuario\> | Sincronizar perfis | ✅ |

**Total**: 18 processors (14 ativos, 4 inativos)

--- ## 🔧 Padrões e Boas Práticas

### 1. Retorno Null
Vários processors retornam `null` quando não há dados a processar:
```java
// Se não há alterações, não grava
if (!atualiza) {
    return null;
}
```
Isso evita gravações desnecessárias no banco.

### 2. Validações
Todos os processors validam dados antes de processar:
```java
if (userAlbanet != null && userAlbanet.getLotacao().getCodigo() != null) {
    // processa
}
```

### 3. Logging
Uso extensivo de logs para rastreabilidade:
```java
log.info("-- ServidorRhProcessor ALTERAÇÃO --> " + matricula);
```

### 4. Tratamento de Erros
Try-catch para operações sensíveis:
```java
try {
    decodeFoto = mimeDecoder.decode(fotoBase64);
} catch (Exception e) {
    log.error("Não foi possível decodificar a foto", e);
}
```

### 5. Valores Padrão
Definição de constantes para valores padrão:
```java
private static final String PASSWORD = "!Alba1234";
private static final String LEGAL_TYPE = "Person";
```

### 6. Comparação Inteligente
Comparações ignoram case e espaços:
```java
if (!nome1.trim().equalsIgnoreCase(nome2.trim())) {
    // detecta alteração
}
```

### 7. Geração de Dados
Datas geradas dinamicamente:
```java
// Data de nascimento (21 anos atrás)
setDate(LocalDateTime.now().minusYears(21).toString());
```

---

## 🎯 Fluxo de Transformação Completo

### Exemplo: Servidor do Portal RH → Nopaper

```
📥 Portal RH (API)
    ↓
ServidorDTO
    ↓ [ServidorRhProcessor]
ServidorSincronizacaoRh (tabela intermediária)
    ↓ [AlbanetProcessor]
UsuarioAlbanet (sistema Albanet)
    ↓ [NopaperUsuarioProcessor]
NopaperUsuarioDTO
    ↓ [NopaperUsuarioItemWriter]
📤 Nopaper API (POST/PUT)
```

### Exemplo: Lotação

```
📥 Portal RH (API)
    ↓
LotacaoDTO
    ↓ [LotacaoProcessor]
Lotacao (tabela AUT_LOTACAO)
    ├─ [NopaperGrupoProcessor] → NopaperGrupoDTO → 📤 Nopaper API
    └─ [PaperlessDepartamentoProcessor] → DepartamentoUsuario → 📤 Paperless DB
```

---

## ⚙️ Configurações por Ambiente

### Nopaper

**Produção** (valores ativos no código):
```java
STATUS_ID_ATIVO = "633e55cc-1622-4acc-3ba7-08dc33cddb39"
USER_ACCOUNT_TYPE_ID = "edc1d75e-d514-40e5-6616-08dc33cddbd8"
POSITION_ID_SEM_UNIDADE = "1554c798-da8c-4265-9c9a-08dc33d01fc3"
ID_TIPO_CARGO_DEPUTADO = "dfac6e21-f1c5-4396-b426-08dc33d01e91"
ID_TIPO_CARGO_SERVIDOR = "2ec16aac-900d-49b3-b427-08dc33d01e91"
```

**Homologação** (comentados):
```java
// STATUS_ID_ATIVO = "b579cca7-3356-4d76-5632-08dc2d77a827"
// USER_ACCOUNT_TYPE_ID = "31a6d225-ed21-4c46-bc90-08dc2d77a8d8"
// POSITION_ID_SEM_UNIDADE = "8804cb76-22df-4966-bda0-065a519ece97"
// ID_TIPO_CARGO_SERVIDOR = "e869c80e-7029-4900-59e9-08dc2d792d29"
// ID_TIPO_CARGO_DEPUTADO = "f143ec03-866e-41d9-59e8-08dc2d792d29"
```

### Alternar Ambientes

**Para usar Homologação**:
1. Comentar constantes de produção
2. Descomentar constantes de homologação
3. Reiniciar aplicação

---

## 🚀 Melhorias Sugeridas

1. **Externalizar Constantes**: Mover GUIDs para `application.properties`
2. **Validação Centralizada**: Criar classe utilitária para validações comuns
3. **Factory Pattern**: Criar factories para criação de DTOs
4. **Mapper Automático**: Utilizar MapStruct ou ModelMapper
5. **Constantes Tipadas**: Criar enums para status, tipos, etc.
6. **Testes Unitários**: Adicionar testes para cada processor
7. **Documentação JavaDoc**: Adicionar comentários detalhados nos métodos

---

**Documentação gerada em**: Janeiro/2026  
**Versão do Job**: Spring Batch 2.x  
**Sistema**: job_sync_springbatch_rh  
**Organização**: Assembleia Legislativa do Estado da Bahia (ALBA)
