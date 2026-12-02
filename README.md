
# Finance LLM

> Assistente financeiro desenvolvido em Java e Spring Boot, explorando integração com LLMs, AI Tools, RAG e MCP para aplicações financeiras.

## Sobre o projeto

O **Finance LLM** é um projeto de estudos voltado à aplicação prática de Inteligência Artificial Generativa no desenvolvimento backend.

O objetivo é explorar como integrar modelos de linguagem a aplicações Java, permitindo que eles interajam com funcionalidades de negócio e consultem bases de conhecimento especializadas.

O projeto está organizado em duas frentes principais:

- **AI Tools (Function Calling):** permite que o modelo execute operações disponibilizadas pela aplicação, como consultar saldos e registrar transações.
- **RAG (Retrieval-Augmented Generation):** permite que o assistente utilize documentos financeiros como fonte de contexto para responder perguntas.

A proposta é estudar essas técnicas utilizando ferramentas do ecossistema Java, priorizando componentes locais e tecnologias open source sempre que possível.

## Funcionalidades

### AI Tools

- Consulta de saldo.
- Consulta de transações.
- Registro de receitas e despesas.
- Identificação do usuário da conversa.
- Interação por API REST e Telegram.

### RAG

Pipeline de preparação de documentos financeiros:

- Leitura de documentos Markdown.
- Extração de metadados.
- Identificação de seções semânticas.
- Contagem de tokens utilizando tokenizer local.
- Divisão de documentos em chunks.
- Geração de embeddings.
- Armazenamento e recuperação de contexto utilizando PostgreSQL e pgvector.

> O pipeline RAG está em desenvolvimento. Atualmente, o projeto contempla leitura dos documentos, extração de metadados, segmentação semântica e preparação para chunking. As etapas de chunking completo, geração de embeddings e recuperação vetorial ainda estão em implementação.

## Arquitetura

O projeto utiliza uma separação de responsabilidades entre configuração, domínio e infraestrutura.

```text
src/main/java/com/study/llm
├── configuration
├── controller
├── domain
└── infrastructure
    └── rag
        ├── reader
        ├── section
        └── chunk
```

### Fluxo de AI Tools

```text
Usuário
   |
   v
REST API / Telegram
   |
   v
FinanceAssistant
   |
   v
LLM
   |
   v
Tool Calling
   |
   v
Domain Services
   |
   v
Banco de dados
```

### Fluxo planejado de RAG

```text
Documentos financeiros
        |
        v
Leitura e extração
        |
        v
Segmentação semântica
        |
        v
Chunking
        |
        v
Embeddings
        |
        v
PostgreSQL + pgvector
        |
        v
Recuperação de contexto
        |
        v
LLM
```

## Tecnologias

| Tecnologia | Utilização |
|---|---|
| Java 21 | Linguagem principal |
| Spring Boot | Framework da aplicação |
| LangChain4j | Integração com LLMs e embeddings |
| OpenRouter | Provedor do modelo de chat |
| multilingual-e5-small | Modelo local escolhido para embeddings |
| Hugging Face Tokenizer | Contagem de tokens |
| ONNX | Execução local do modelo de embeddings |
| PostgreSQL | Banco de dados |
| pgvector | Armazenamento vetorial |
| Docker Compose | Ambiente do banco |
| Caffeine | Gerenciamento de memória |
| Telegram Bot API | Interface de conversação |
| Maven | Gerenciamento de dependências |

## Decisões técnicas

- **Java como linguagem principal:** toda a implementação da aplicação, incluindo o pipeline RAG, prioriza o ecossistema Java.
- **Embeddings locais:** utilização planejada do modelo `multilingual-e5-small`, com execução via ONNX, evitando dependência de APIs pagas para essa etapa.
- **PostgreSQL + pgvector:** utilização do banco relacional também como mecanismo de armazenamento vetorial.
- **Preparação incremental:** implementação do RAG em etapas, priorizando a preservação do contexto dos documentos.

## Preparação do ambiente

### Pré-requisitos

- Java 21
- Docker Desktop
- Docker Compose
- curl

O projeto utiliza Maven Wrapper, portanto não é necessário instalar o Maven separadamente.

### Clonar o repositório

```bash
git clone https://github.com/ffsilva27/finance-llm.git

cd finance-llm
```

### Preparar o ambiente

Execute:

```bash
chmod +x scripts/setup.sh

./scripts/setup.sh
```

O script realiza automaticamente:

1. Verificação das dependências necessárias.
2. Verificação da disponibilidade do Docker.
3. Download do tokenizer e do modelo ONNX, caso ainda não existam.
4. Inicialização do PostgreSQL com pgvector via Docker Compose.
5. Verificação de saúde do banco de dados.

Os modelos são armazenados localmente no diretório `models/`, que não é versionado no Git.

Na primeira execução, será necessário baixar o modelo de embeddings, que possui aproximadamente 448 MB.

O script pode ser executado novamente sem baixar arquivos já existentes ou iniciar novamente um banco que já esteja em execução.

### Configuração da aplicação

A aplicação utiliza variáveis de ambiente para acessar credenciais externas. Não versione tokens ou chaves de API no repositório.

Exemplo das variáveis utilizadas:

```bash
export OPENROUTER_API_KEY="sua-chave"
export TELEGRAM_TOKEN="seu-token"
```

#### Configuração persistente no macOS (Zsh)

Para não precisar configurar as variáveis a cada novo terminal, adicione-as ao arquivo `~/.zshrc`:

```bash
nano ~/.zshrc
```

Inclua as variáveis:

```bash
export OPENROUTER_API_KEY="sua-chave"
export TELEGRAM_TOKEN="seu-token"
```

Salve o arquivo e carregue as configurações:

```bash
source ~/.zshrc
```

As variáveis estarão disponíveis nos terminais que carregarem essa configuração.

**Importante:** substitua os valores de exemplo pelas suas credenciais e nunca compartilhe ou versione esses valores.

### Executar a aplicação

```bash
./mvnw spring-boot:run
```

A ingestão dos documentos pode ser controlada pela propriedade:

```yaml
rag:
  run-ingest: true
```

### Banco de dados

O PostgreSQL fica disponível em:

```text
localhost:5432
```

Configurações locais:

```text
Database: finance
Username: postgres
Password: postgres
```

Essas credenciais são destinadas exclusivamente ao ambiente local configurado pelo Docker Compose.

Para parar o banco:

```bash
docker compose down
```

O volume persistente é mantido. Para apagar também os dados armazenados, seria necessário remover explicitamente o volume.

## AI Tools

As ferramentas disponíveis permitem que o modelo interaja com funcionalidades reais da aplicação.

| Tool | Descrição |
|---|---|
| BalanceTools | Consulta de saldo |
| TransactionTools | Consulta e registro de transações |
| UserIdentifierTool | Identificação do usuário |

## Roadmap

- [x] Integração com LLM.
- [x] Tool Calling.
- [x] Persistência com PostgreSQL.
- [x] Integração com Telegram.
- [x] Leitura e preparação de documentos financeiros.
- [x] Segmentação semântica dos documentos.
- [x] Tokenização local.
- [ ] Chunking com controle de tamanho e overlap.
- [ ] Geração de embeddings.
- [ ] Persistência vetorial com pgvector.
- [ ] Recuperação semântica de contexto.
- [ ] Integração do RAG ao assistente.
- [ ] Tool de consulta financeira baseada em RAG.
- [ ] MCP Server.
- [ ] Observabilidade.
- [ ] Testes de integração.

## Objetivo de aprendizado

O Finance LLM é um laboratório para explorar conceitos de IA Generativa sob a perspectiva de engenharia de software backend.

Entre os principais conceitos estudados estão:

- Integração de LLMs em aplicações Java.
- Function Calling e AI Tools.
- Engenharia de Prompt.
- Retrieval-Augmented Generation (RAG).
- Embeddings e busca vetorial.
- Model Context Protocol (MCP).
- Integração entre IA e regras de negócio.

## Licença

Projeto desenvolvido para fins de estudo.
