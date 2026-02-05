# Documentação das APIs REST - Job Sync Spring Batch RH

## 📋 Índice
- [Visão Geral](#visão-geral)
- [Portal RH API](#portal-rh-api)
- [Nopaper API](#nopaper-api)
- [Configurações](#configurações)
- [Autenticação](#autenticação)
- [Retry e Tolerância a Falhas](#retry-e-tolerância-a-falhas)
- [Exemplos de Requisições](#exemplos-de-requisições)

---

## Visão Geral

O job **job_sync_springbatch_rh** consome **2 APIs REST externas**:

| API | Propósito | Operações | Protocolo |
|-----|-----------|-----------|-----------|
| **Portal RH** | Leitura de dados de servidores e lotações | GET (via POST) | HTTPS |
| **Nopaper** | Sincronização de cargos, grupos e usuários | GET, POST, PUT | HTTPS |

**Tecnologia**: Spring `RestTemplate`

**Configuração**: Arquivo `application.properties`

---

## Portal RH API

### 📍 Informações Gerais

**URL Base (Produção)**:
```
https://portalrh.alba.ba.gov.br/api/v1
```

**Serviço**: `ReadRHService.java`

**Método HTTP**: POST (para todas as operações, incluindo leitura)

**Formato**: JSON

**Autenticação**: Email + Password (via body da requisição)

---

### 🔐 Autenticação

A autenticação é feita através do envio de credenciais em **TODAS as requisições**:

```json
{
  "email": "usuario@portal.rh",
  "password": "senha_secreta"
}
```

**Credenciais**: Definidas em `AutenticacaoForm.java`
```java
public static final String USUARIO = "usuario_configurado";
public static final String SENHA = "senha_configurada";
```

---

### 📡 Endpoints

#### 1. Lista de Servidores (Paginado)

**Endpoint**: `/lista-servidores?page={pagina}`

**Método**: `POST`

**Função**: Obter lista de servidores com paginação reversa

**Request Body**:
```json
{
  "email": "usuario@portal.rh",
  "password": "senha"
}
```

**Response** (`DadosServidorDTO`):
```json
{
  "data": [
    {
      "matricula": "123456",
      "nome": "João da Silva",
      "cpf": "12345678900",
      "email": "joao.silva@alba.ba.gov.br",
      "status": "A",
      "unidade": "Diretoria Administrativa",
      "unidade_id": 10,
      "lotacao": "Departamento de TI",
      "lotacao_id": 25,
      "refeitorio": "S",
      "vacinado": "S",
      "foto": "base64_encoded_image..."
    }
  ],
  "paginacao": [
    {
      "pagina_atual": 1,
      "ultima_pagina": 150,
      "total_registros": 7500,
      "registros_por_pagina": 50
    }
  ]
}
```

**Campos Retornados**:
- `matricula`: String - Matrícula do servidor
- `nome`: String - Nome completo
- `cpf`: String - CPF (somente números)
- `email`: String - Email corporativo ou pessoal
- `status`: String - "A" (Ativo) ou "D" (Demitido)
- `unidade`: String - Nome da unidade
- `unidade_id`: Integer - Código da unidade
- `lotacao`: String - Nome da lotação
- `lotacao_id`: Integer - Código da lotação
- `refeitorio`: String - "S" ou "N"
- `vacinado`: String - "S" ou "N"
- `foto`: String - Imagem em Base64

**Paginação**:
- Página inicial: 0
- Registros por página: ~50
- Total de páginas: Calculado dinamicamente

---

#### 2. Lista de Lotações

**Endpoint**: `/lista-lotacoes`

**Método**: `POST`

**Função**: Obter lista completa de lotações (sem paginação)

**Request Body**:
```json
{
  "email": "usuario@portal.rh",
  "password": "senha"
}
```

**Response** (`DadosLotacaoDTO`):
```json
{
  "data": [
    {
      "id": 25,
      "nome": "Departamento de Tecnologia da Informação",
      "sigla": "DTI"
    },
    {
      "id": 30,
      "nome": "Gabinete da Presidência",
      "sigla": "GAB-PRES"
    }
  ]
}
```

**Campos Retornados**:
- `id`: Integer - Código da lotação (usado como chave)
- `nome`: String - Nome completo da lotação
- `sigla`: String - Sigla da lotação (pode ser null)

---

### 🔄 Estratégia de Paginação

O job utiliza **paginação reversa**:

1. **Obter total de páginas**:
```java
// Faz requisição para página 0
String url = BASE_RH + "/lista-servidores?page=0";
// Extrai total_paginas da resposta
int totalPaginas = response.getPaginacao()[0].getUltima_pagina();
```

2. **Processar em ordem reversa**:
```java
// Inicia da última página
pagina = totalPaginas; // Ex: 150

// Processa 20 páginas por vez
while (pagina >= 1) {
    // Lê página atual
    List<ServidorDTO> servidores = readCollection(pagina);
    
    // Decrementa contador
    pagina--;
    contadorPaginas++;
    
    // A cada 20 páginas, processa dados
    if (contadorPaginas >= 20) {
        // Executa sincronização
        // Reinicia contador
        contadorPaginas = 0;
    }
}
```

**Vantagens da Paginação Reversa**:
- Processa dados mais recentes primeiro
- Permite interrupção sem perder progresso
- Otimiza sincronização incremental

---

### 🔁 Retry Policy

```java
@Retryable(
    value = {
        HttpServerErrorException.class,
        SocketException.class
    },
    maxAttempts = 5000,
    backoff = @Backoff(delay = 800000) // 13,3 minutos
)
public List<ServidorDTO> readCollection(int pagina) {
    // requisição
}
```

**Configuração**:
- **Max Attempts**: 5.000 tentativas
- **Delay**: 800.000ms (13 minutos e 20 segundos)
- **Exceções tratadas**: Erros HTTP 5xx e falhas de rede

---

### 📊 Implementação

**Classe**: `ReadRHService.java`

**Métodos Principais**:

```java
// Configurar leitura
public boolean configurarLeitura(
    String usuario, 
    String senha, 
    String url, 
    String urlLotacao, 
    String metodo
) throws JsonMappingException, JsonProcessingException

// Calcular total de páginas
private void calculoTotalPaginas() 
    throws JsonMappingException, JsonProcessingException

// Ler servidores (com retry)
@Retryable(...)
public List<ServidorDTO> readCollection(int pagina) 
    throws HttpServerErrorException, SocketException

// Ler lotações
public List<LotacaoDTO> readCollectionLotacao(int pagina) 
    throws JsonMappingException, JsonProcessingException

// Controle de paginação
public int obterProximaPagina()
public int obterPaginaAnterior()
public int incrementarContadorPaginas()
public int zerarContadorPaginas()
```

---

## Nopaper API

### 📍 Informações Gerais

**URL Base (Produção)**:
```
https://alba-api.nopapercloud.app/api/v1
```

**URL Base (Homologação)**:
```
https://service-nopaper-alba-rel.azurewebsites.net/public/v1
```

**Serviço**: `NopaperRestService.java`

**Métodos HTTP**: GET, POST, PUT

**Formato**: JSON

**Autenticação**: Bearer Token (JWT)

---

### 🔐 Autenticação

**Método**: Bearer Token via Header

```http
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**Token Configurado** (em `application.properties`):
```properties
app.restservice.BearerAuth.nopaper=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJlbWFpbCI6ImhlbnJpcXVlQGRvdGNvZGUuY29tLmJyIiwiZ2l2ZW5fbmFtZSI6IkhlbnJpcXVlIE1hdXJpIiwibmFtZWlkIjoiMTAyYWRkZDMtZGMxYi00MmVjLTllZGEtMzI5MGVlZDNkMDE2IiwidW5pcXVlX25hbWUiOiIxMDJhZGRkMy1kYzFiLTQyZWMtOWVkYS0zMjkwZWVkM2QwMTYiLCJyb2xlIjoiQWRtaW5pc3RyYWRvciIsIm5iZiI6MTcwODcyNjI0MSwiZXhwIjoxNzk3NTkwMjQxLCJpYXQiOjE3MDg3MjYyNDF9.qIN8Gh6dgYZsMyyo-s38ik1SYS7o52odCO71Le3LjZY
```

**Payload do Token**:
```json
{
  "email": "henrique@dotcode.com.br",
  "given_name": "Henrique Mauri",
  "nameid": "102addd3-dc1b-42ec-9eda-3290eed3d016",
  "role": "Administrador",
  "nbf": 1708726241,
  "exp": 1797590241,
  "iat": 1708726241
}
```

**Validade**: Até 2026-10-17

**Header Service**: `HttpHeadersService.java`
```java
public HttpHeaders retornaHeaders() {
    HttpHeaders headers = new HttpHeaders();
    headers.set("Authorization", "Bearer " + BEARER_TOKEN);
    headers.setContentType(MediaType.APPLICATION_JSON);
    return headers;
}
```

---

### 📡 Endpoints

#### 1. Positions (Cargos)

##### POST - Criar Cargo

**Endpoint**: `/positions`

**Método**: `POST`

**Função**: Criar novo cargo (position) no Nopaper

**Request Body** (`ItemsCargo`):
```json
{
  "externalId": "10",
  "typeId": "2ec16aac-900d-49b3-b427-08dc33d01e91",
  "typeName": "Servidor",
  "name": "Diretoria Administrativa",
  "description": "Diretoria Administrativa",
  "order": 999
}
```

**Response** (`NopaperResponse`):
```json
{
  "success": true,
  "message": "Position created successfully",
  "data": "a1b2c3d4-e5f6-7890-abcd-ef1234567890"
}
```

**Campos Request**:
- `externalId`: String - Código da unidade no sistema ALBA
- `typeId`: GUID - ID do tipo de cargo (Deputado ou Servidor)
- `typeName`: String - Nome do tipo ("Deputado" ou "Servidor")
- `name`: String - Nome do cargo/unidade
- `description`: String - Descrição
- `order`: Integer - Ordem de exibição (padrão: 999)

**Campos Response**:
- `success`: Boolean - Indica sucesso da operação
- `message`: String - Mensagem descritiva
- `data`: String - GUID do position criado

**Tipos de Cargo (Produção)**:
```java
ID_TIPO_CARGO_DEPUTADO = "dfac6e21-f1c5-4396-b426-08dc33d01e91"
ID_TIPO_CARGO_SERVIDOR = "2ec16aac-900d-49b3-b427-08dc33d01e91"
```

**Tipos de Cargo (Homologação)**:
```java
ID_TIPO_CARGO_DEPUTADO = "f143ec03-866e-41d9-59e8-08dc2d792d29"
ID_TIPO_CARGO_SERVIDOR = "e869c80e-7029-4900-59e9-08dc2d792d29"
```

---

##### GET - Listar Cargos

**Endpoint**: `/positions`

**Método**: `GET`

**Função**: Obter lista de todos os cargos cadastrados

**Response** (`NopaperResquestCargo`):
```json
{
  "data": {
    "items": [
      {
        "id": "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
        "externalId": "10",
        "typeId": "2ec16aac-900d-49b3-b427-08dc33d01e91",
        "name": "Diretoria Administrativa",
        "order": 999
      }
    ],
    "totalItems": 45
  }
}
```

---

#### 2. Groups (Grupos/Lotações)

##### POST - Criar Grupo

**Endpoint**: `/groups`

**Método**: `POST`

**Função**: Criar novo grupo (lotação) no Nopaper

**Request Body** (`NopaperGrupoDTO`):
```json
{
  "externalId": "25",
  "typeId": "group-type-id",
  "name": "Departamento de Tecnologia da Informação",
  "description": "DTI"
}
```

**Response** (`NopaperResponse`):
```json
{
  "success": true,
  "message": "Group created successfully",
  "data": "group-guid-created"
}
```

**Campos Request**:
- `externalId`: String - Código da lotação no sistema ALBA
- `typeId`: GUID - Tipo de grupo
- `name`: String - Nome da lotação
- `description`: String - Descrição/sigla

**Campos Response**:
- `data`: String - GUID do grupo criado

---

##### GET - Listar Grupos (Paginado)

**Endpoint**: `/groups?Page={pagina}`

**Método**: `GET`

**Função**: Obter lista de grupos com paginação

**Response** (`NopaperResquestGrupo`):
```json
{
  "data": {
    "items": [
      {
        "id": "group-guid",
        "externalId": "25",
        "name": "Departamento de TI",
        "typeId": "type-guid"
      }
    ],
    "totalItems": 150,
    "currentPage": 1,
    "pageSize": 50
  }
}
```

**Paginação**:
- Tamanho da página: 50 itens
- Cálculo de páginas: `totalPaginas = (totalItems / 50) + 1`

---

#### 3. Users (Usuários)

##### POST - Criar Usuário

**Endpoint**: `/users/import`

**Método**: `POST`

**Função**: Importar/criar novo usuário no Nopaper

**Request Body** (`NopaperUsuarioInsertDTO`):
```json
{
  "externalId": "123456",
  "userName": "123456",
  "registration": "123456",
  "name": "João da Silva",
  "document": "12345678900",
  "email": "joao.silva@alba.ba.gov.br",
  "institutionalEmail": "joao.silva@alba.ba.gov.br",
  "password": "!Alba1234",
  "status": "Enabled",
  "userStatusId": "633e55cc-1622-4acc-3ba7-08dc33cddb39",
  "legalType": "Person",
  "idCard": "9999999999",
  "phoneNumber": "7199999999",
  "date": "2003-01-08T14:00:00",
  "dateIdCard": "2026-01-07T14:00:00",
  "idCardIssuer": "SSP - Secretaria de Segurança Pública",
  "userAccountTypeId": "edc1d75e-d514-40e5-6616-08dc33cddbd8",
  "userAccountTypeName": "Servidor",
  "preRegistration": false,
  "integrateLinksManually": false,
  "primaryUserGroupId": "primary-group-guid",
  "primaryUserGroup": {
    "groupId": "lotacao-guid",
    "positionId": "cargo-guid",
    "isPrimary": true,
    "mainResponsibleGroup": false,
    "status": "Enabled"
  }
}
```

**Response** (`NopaperResponse`):
```json
{
  "success": true,
  "message": "User imported successfully",
  "data": "user-guid-created"
}
```

**Campos Principais**:
- `externalId`: Código único no sistema origem
- `userName`: Login do usuário (usa matrícula)
- `registration`: Matrícula
- `document`: CPF (somente números)
- `name`: Nome completo
- `email`: Email pessoal
- `institutionalEmail`: Email corporativo
- `password`: Senha padrão (`!Alba1234`)
- `status`: "Enabled" ou "Disabled"
- `userStatusId`: GUID do status
- `legalType`: "Person" (pessoa física)
- `primaryUserGroup`: Grupo/lotação principal do usuário

**Status IDs (Produção)**:
```java
STATUS_ID_ATIVO = "633e55cc-1622-4acc-3ba7-08dc33cddb39"
STATUS_ID_DEMITIDO = "9b51c94e-eaa5-4865-3baa-08dc33cddb39"
```

**Status IDs (Homologação)**:
```java
STATUS_ID_ATIVO = "b579cca7-3356-4d76-5632-08dc2d77a827"
STATUS_ID_DEMITIDO = "84d109f0-1674-4fca-5635-08dc2d77a827"
```

---

##### PUT - Atualizar Usuário

**Endpoint**: `/users/{id}`

**Método**: `PUT`

**Função**: Atualizar dados de usuário existente

**Request Body** (`NopaperUsuarioUpdateDTO`):
```json
{
  "id": "user-guid-to-update",
  "externalId": "123456",
  "userName": "123456",
  "name": "João da Silva Santos",
  "document": "12345678900",
  "email": "joao.santos@alba.ba.gov.br",
  "status": "Enabled",
  "userStatusId": "633e55cc-1622-4acc-3ba7-08dc33cddb39",
  "primaryUserGroup": {
    "groupId": "new-lotacao-guid",
    "positionId": "new-cargo-guid",
    "isPrimary": true,
    "status": "Enabled"
  }
}
```

**Response**: Status HTTP 200 (sem body)

**Observação**: O campo `id` no body deve corresponder ao `{id}` na URL

---

##### GET - Buscar Usuário por CPF

**Endpoint**: `/users?Filter=document=={cpf}`

**Método**: `GET`

**Função**: Verificar se usuário já existe pelo CPF

**Exemplo**: `/users?Filter=document==12345678900`

**Response** (`NopaperResquest`):
```json
{
  "data": {
    "totalItems": 1,
    "items": [
      {
        "id": "existing-user-guid",
        "externalId": "123456",
        "userName": "123456",
        "document": "12345678900",
        "name": "João da Silva",
        "email": "joao.silva@alba.ba.gov.br"
      }
    ]
  }
}
```

**Uso**: Determinar se deve fazer INSERT (usuário novo) ou UPDATE (usuário existente)

```java
Items existingUser = getUsuarioNopaper(externalId, cpf);
if (existingUser != null && existingUser.getId() != null) {
    // Usuário existe - fazer UPDATE
    nopaperUsuarioDTO.setId(existingUser.getId());
} else {
    // Usuário não existe - fazer INSERT
    nopaperUsuarioDTO.setId(null);
}
```

---

### 🔁 Retry Policy

```java
@Retryable(
    value = {
        HttpServerErrorException.class,
        SocketException.class,
        ResourceAccessException.class
    },
    maxAttempts = 5000,
    backoff = @Backoff(delay = 800000) // 13,3 minutos
)
```

**Configuração**:
- **Max Attempts**: 5.000 tentativas
- **Delay**: 800.000ms (13 minutos e 20 segundos)
- **Exceções tratadas**: Erros HTTP, falhas de rede, timeout

---

### 📊 Implementação

**Classe**: `NopaperRestService.java`

**Métodos Principais**:

```java
// Criar/atualizar usuário (lógica automática)
public void writeUsuarioNopaper(NopaperUsuarioDTO dto)

// INSERT usuário
@Retryable(...)
public void postInsertUsuario(NopaperUsuarioDTO dto)

// UPDATE usuário
@Retryable(...)
public void postUpdateUsuario(NopaperUsuarioDTO dto)

// Buscar usuário por CPF
@Retryable(...)
public Items getUsuarioNopaper(String externalId, String cpf)

// Criar cargo
@Retryable(...)
public void postCargoNopaper(NopaperCargoDTO dto)

// Listar cargos
public List<ItemsCargo> getCargoNopaper()

// Criar grupo
@Retryable(...)
public void postGrupoNopaper(NopaperGrupoDTO dto)

// Listar grupos (paginado)
public List<ItemsGrupo> getGrupoNopaper(int totalPaginas)

// Calcular total de páginas de grupos
public int calcularTotalPaginas()
```

---

## Configurações

### application.properties

```properties
# Portal RH
app.restservice.base.rh=https://portalrh.alba.ba.gov.br/api/v1

# Nopaper (Produção)
app.restservice.base.nopaper=https://alba-api.nopapercloud.app/api/v1

# Nopaper (Homologação) - comentado
# app.restservice.base.nopaper=https://service-nopaper-alba-rel.azurewebsites.net/public/v1

# Bearer Token Nopaper
app.restservice.BearerAuth.nopaper=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

---

## Autenticação

### Portal RH

**Tipo**: Credenciais no Body (JSON)

**Headers**:
```http
Content-Type: application/json
```

**Body**:
```json
{
  "email": "usuario",
  "password": "senha"
}
```

**Implementação**:
```java
AutenticacaoForm autenticacaoForm = new AutenticacaoForm();
autenticacaoForm.setEmail(usuario);
autenticacaoForm.setPassword(senha);

HttpEntity requestEntity = new HttpEntity<>(autenticacaoForm, null);

String response = restTemplate.exchange(
    url, 
    HttpMethod.POST, 
    requestEntity, 
    String.class
).getBody();
```

---

### Nopaper

**Tipo**: Bearer Token (JWT)

**Headers**:
```http
Authorization: Bearer eyJhbGc...
Content-Type: application/json
```

**Implementação**:
```java
HttpHeaders headers = new HttpHeaders();
headers.set("Authorization", "Bearer " + bearerToken);
headers.setContentType(MediaType.APPLICATION_JSON);

HttpEntity requestEntity = new HttpEntity<>(dto, headers);

ResponseEntity<NopaperResponse> response = restTemplate.postForEntity(
    url, 
    requestEntity, 
    NopaperResponse.class
);
```

---

## Retry e Tolerância a Falhas

### Estratégia de Retry

**Framework**: Spring Retry (`@Retryable`)

**Configuração Padrão**:
```java
@Retryable(
    value = {
        HttpServerErrorException.class,     // HTTP 500, 502, 503, 504
        SocketException.class,               // Falha de rede
        ResourceAccessException.class        // Timeout
    },
    maxAttempts = 5000,
    backoff = @Backoff(delay = 800000)      // 13min 20s entre tentativas
)
```

**Cálculo**:
- **Tempo máximo de retry**: 5.000 tentativas × 13,3 min = ~66.600 minutos (~46 dias)
- **Cenário real**: Geralmente resolve em poucas tentativas

---

### Método de Recovery

```java
@Recover
public void recover(HttpServerErrorException e) {
    log.debug("##### -- ReadRHService --- RECOVER --- #####");
    // Registra falha após todas as tentativas
}
```

---

### Exceções Toleradas nos Steps

Além dos retries, os steps do Spring Batch têm tolerância configurada:

```java
.faultTolerant()
.skipLimit(10000)
.skip(HttpClientErrorException.class)
.skip(HttpServerErrorException.class)
.skip(SocketException.class)
.skip(ResourceAccessException.class)
```

**Fluxo Completo**:
1. **Retry**: Tenta 5.000 vezes com delay de 13min
2. **Skip**: Se falhar definitivamente, pula o item
3. **Continue**: Processa próximo item sem interromper o job

---

## Exemplos de Requisições

### Portal RH - Lista Servidores

```bash
curl -X POST "https://portalrh.alba.ba.gov.br/api/v1/lista-servidores?page=1" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "usuario",
    "password": "senha"
  }'
```

---

### Nopaper - Criar Cargo

```bash
curl -X POST "https://alba-api.nopapercloud.app/api/v1/positions" \
  -H "Authorization: Bearer eyJhbGc..." \
  -H "Content-Type: application/json" \
  -d '{
    "externalId": "10",
    "typeId": "2ec16aac-900d-49b3-b427-08dc33d01e91",
    "typeName": "Servidor",
    "name": "Diretoria Administrativa",
    "description": "Diretoria Administrativa",
    "order": 999
  }'
```

---

### Nopaper - Criar Usuário

```bash
curl -X POST "https://alba-api.nopapercloud.app/api/v1/users/import" \
  -H "Authorization: Bearer eyJhbGc..." \
  -H "Content-Type: application/json" \
  -d '{
    "externalId": "123456",
    "userName": "123456",
    "name": "João da Silva",
    "document": "12345678900",
    "email": "joao.silva@alba.ba.gov.br",
    "password": "!Alba1234",
    "status": "Enabled",
    "userStatusId": "633e55cc-1622-4acc-3ba7-08dc33cddb39",
    "primaryUserGroup": {
      "groupId": "lotacao-guid",
      "positionId": "cargo-guid",
      "isPrimary": true,
      "status": "Enabled"
    }
  }'
```

---

### Nopaper - Atualizar Usuário

```bash
curl -X PUT "https://alba-api.nopapercloud.app/api/v1/users/{user-guid}" \
  -H "Authorization: Bearer eyJhbGc..." \
  -H "Content-Type: application/json" \
  -d '{
    "id": "{user-guid}",
    "externalId": "123456",
    "userName": "123456",
    "name": "João da Silva Santos",
    "status": "Enabled"
  }'
```

---

### Nopaper - Buscar Usuário

```bash
curl -X GET "https://alba-api.nopapercloud.app/api/v1/users?Filter=document==12345678900" \
  -H "Authorization: Bearer eyJhbGc..." \
  -H "Content-Type: application/json"
```

---

## 📊 Fluxo de Dados Completo

### Sincronização de Usuário

```mermaid
sequenceDiagram
    participant Job as Spring Batch Job
    participant RH as Portal RH API
    participant DB as Database ALBA
    participant NP as Nopaper API

    Job->>RH: POST /lista-servidores?page=150
    RH-->>Job: ServidorDTO[]
    
    Job->>DB: INSERT/UPDATE ServidorSincronizacaoRh
    DB-->>Job: OK
    
    Job->>DB: SELECT UsuarioAlbanet
    DB-->>Job: UsuarioAlbanet
    
    Job->>NP: GET /users?Filter=document==CPF
    NP-->>Job: Usuário existente ou null
    
    alt Usuário existe
        Job->>NP: PUT /users/{id}
        NP-->>Job: 200 OK
    else Usuário novo
        Job->>NP: POST /users/import
        NP-->>Job: 201 Created (user-guid)
    end
    
    Job->>DB: UPDATE indicador_atualizacao = 0
    DB-->>Job: OK
```

---

## 🔒 Segurança

### Credenciais

**Portal RH**:
- Armazenadas em código: `AutenticacaoForm.USUARIO` e `SENHA`
- ⚠️ **Recomendação**: Mover para variáveis de ambiente

**Nopaper**:
- Bearer Token em `application.properties`
- ⚠️ **Recomendação**: Usar vault ou gerenciador de segredos

### HTTPS

Todas as APIs utilizam **HTTPS** para criptografia em trânsito.

### Validação de Certificados

RestTemplate valida certificados SSL por padrão.

---

## 🚀 Melhorias Sugeridas

1. **Externalizar Credenciais**: Usar variáveis de ambiente ou AWS Secrets Manager
2. **Cache**: Implementar cache para consultas GET (cargos, grupos)
3. **Circuit Breaker**: Adicionar Resilience4j para proteção contra falhas em cascata
4. **Rate Limiting**: Implementar controle de taxa para não sobrecarregar APIs
5. **Monitoramento**: Adicionar métricas de latência e disponibilidade das APIs
6. **Logging Estruturado**: Registrar payloads de request/response (com máscara de dados sensíveis)
7. **Versionamento**: Preparar para mudanças de versão das APIs
8. **Documentação OpenAPI**: Gerar Swagger para facilitar testes

---

## 📝 Troubleshooting

### Erro: "Bad Request" ou "TLS required"
**Causa**: Problema com autenticação ou certificado SSL  
**Solução**: Verificar credenciais e configuração de certificados

### Erro: "HttpServerErrorException: 500"
**Causa**: Erro interno da API  
**Solução**: Aguardar retry automático ou verificar logs da API

### Erro: "SocketException"
**Causa**: Falha de rede ou timeout  
**Solução**: Verificar conectividade e firewall

### Erro: "Unauthorized (401)"
**Causa**: Token expirado ou inválido  
**Solução**: Renovar Bearer Token no Nopaper

### Timeout em requisições
**Causa**: API lenta ou sobrecarga  
**Solução**: Aumentar timeout do RestTemplate

---

**Documentação gerada em**: Janeiro/2026  
**Versão do Job**: Spring Batch 2.x  
**Sistema**: job_sync_springbatch_rh  
**Organização**: Assembleia Legislativa do Estado da Bahia (ALBA)
