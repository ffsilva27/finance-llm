# Finance LLM

> Assistente financeiro inteligente desenvolvido em Java e Spring Boot, explorando LLMs, AI Tools, RAG e Model Context Protocol (MCP).

## Sobre o projeto

O **Finance LLM** é um projeto de estudos voltado à aplicação prática de Inteligência Artificial Generativa no desenvolvimento backend.

A proposta é construir um assistente financeiro capaz de interagir com funcionalidades de negócio, consultar informações financeiras e utilizar uma base de conhecimento especializada para fornecer respostas contextualizadas.

O projeto explora a integração entre aplicações Java e modelos de linguagem, aplicando conceitos de engenharia de software e arquiteturas utilizadas em soluções modernas de IA.

A solução é organizada em três frentes principais:

- **AI Tools (Function Calling):** permite que o modelo de linguagem execute operações disponibilizadas pela aplicação, como consultar saldos e registrar transações.
- **RAG (Retrieval-Augmented Generation):** permite que o assistente consulte documentos financeiros, recupere informações relevantes e utilize esse conteúdo como contexto para suas respostas.
- **MCP (Model Context Protocol):** frente de evolução planejada para disponibilizar funcionalidades e recursos da aplicação por meio de um servidor MCP, permitindo a integração com clientes compatíveis com o protocolo.

## Funcionalidades

### AI Tools

Integração entre o modelo de linguagem e as funcionalidades de negócio da aplicação.

- Consulta de saldo.
- Consulta de transações.
- Registro de receitas e despesas.
- Identificação do usuário da conversa.
- Execução de operações por meio de Function Calling.
- Interação por API REST e Telegram.

### RAG — Retrieval-Augmented Generation

Utilização de uma base de conhecimento financeiro para enriquecer as respostas do assistente.

O pipeline contempla:

- Leitura de documentos financeiros em Markdown.
- Extração e organização de metadados.
- Segmentação semântica dos documentos.
- Contagem de tokens utilizando tokenizer local.
- Divisão dos documentos em chunks com controle de tamanho e overlap.
- Geração local de embeddings.
- Persistência vetorial utilizando PostgreSQL e pgvector.
- Recuperação semântica dos trechos mais relevantes.
- Aplicação de threshold de relevância na recuperação.
- Montagem dinâmica de contexto para envio ao modelo de linguagem.
- Integração da busca documental como uma Tool do assistente.

A recuperação de contexto acontece sob demanda. O próprio modelo de linguagem decide quando utilizar a ferramenta de consulta documental, de acordo com a necessidade de cada interação.

### MCP — Model Context Protocol

Evolução planejada para disponibilizar funcionalidades e recursos do Finance LLM por meio de um servidor MCP.

A proposta é permitir que clientes compatíveis descubram e utilizem as capacidades disponibilizadas pela aplicação, explorando a interoperabilidade entre sistemas e modelos de IA.

## Arquitetura

O projeto utiliza uma separação de responsabilidades entre configuração, domínio e infraestrutura, mantendo as integrações externas isoladas das regras de negócio.

Estrutura principal:

```text
src/main/java/com/study/llm
├── configuration
├── controller
├── domain
└── infrastructure
    ├── rag
    │   ├── reader
    │   ├── section
    │   ├── chunk
    │   ├── embedding
    │   └── persistence
    └── tools
```

A estrutura é evoluída conforme as responsabilidades são implementadas, mantendo a organização por contexto e finalidade.

### Fluxo de interação do assistente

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
             +---------+---------+
             |                   |
             v                   v
         AI Tools               RAG
             |                   |
             v                   v
      Regras de negócio    Recuperação de
             |             contexto relevante
             |                   |
             v                   v
       Banco de dados       Base vetorial
                                 |
                                 v
                         Contexto para o LLM
```

O modelo de linguagem decide quando utilizar as ferramentas disponíveis ou quando consultar a base de conhecimento, de acordo com a solicitação do usuário.

### Pipeline de preparação e recuperação do RAG

```text
Documentos financeiros
          |
          v
Leitura e extração de metadados
          |
          v
Segmentação semântica
          |
          v
Chunking
          |
          v
Geração de embeddings
          |
          v
PostgreSQL + pgvector
          |
          v
Recuperação semântica
          |
          v
Filtro por relevância
          |
          v
Montagem do contexto
          |
          v
LLM
```

O pipeline separa a preparação e indexação dos documentos da recuperação de contexto realizada durante as conversas.

### MCP Server — arquitetura planejada

```text
Cliente compatível com MCP
          |
          v
       MCP Client
          |
          v
       MCP Server
          |
          v
   Funcionalidades do
     Finance LLM
          |
          v
  Serviços e integrações
       da aplicação
```

O servidor MCP será implementado em uma etapa futura, reaproveitando os serviços e as regras de negócio já existentes.

## Tecnologias

| Tecnologia | Utilização |
|---|---|
| Java 21 | Linguagem principal |
| Spring Boot | Framework da aplicação |
| LangChain4j | Integração com LLMs e embeddings |
| OpenRouter | Provedor do modelo de chat |
| multilingual-e5-small | Modelo de embeddings |
| Hugging Face Tokenizer | Contagem de tokens |
| ONNX | Execução local do modelo de embeddings |
| PostgreSQL | Banco de dados relacional |
| pgvector | Armazenamento e busca vetorial |
| Docker Compose | Gerenciamento do ambiente local |
| Caffeine | Gerenciamento de memória |
| Telegram Bot API | Interface de conversação |
| Maven | Gerenciamento de dependências |

## Decisões técnicas

- **Java como linguagem principal:** implementação das funcionalidades, integrações e pipeline de IA utilizando o ecossistema Java.
- **LangChain4j:** integração com modelos de linguagem e abstrações para trabalhar com embeddings e Function Calling.
- **Embeddings locais:** utilização do `multilingual-e5-small`, executado via ONNX, evitando dependência de APIs pagas para geração dos vetores.
- **Modelo de embeddings:** utilização de vetores com 384 dimensões, respeitando os prefixos `passage:` para documentos e `query:` para consultas.
- **Chunking:** divisão dos documentos em blocos de até 450 tokens, com overlap de 75 tokens, buscando preservar o contexto entre fragmentos.
- **PostgreSQL + pgvector:** utilização do banco relacional também para armazenamento e recuperação vetorial.
- **Recuperação sob demanda:** consulta à base de conhecimento conforme a necessidade da interação, evitando carregar indiscriminadamente documentos no contexto do modelo.
- **Threshold de relevância:** utilização de um limite de distância na busca semântica para evitar o retorno de trechos pouco relacionados à consulta.
- **Preparação incremental:** desenvolvimento do pipeline RAG em etapas independentes, facilitando testes, manutenção e evolução.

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

Exemplo:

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

A execução do processo de ingestão dos documentos pode ser controlada pela propriedade:

```yaml
rag:
  run-ingest: true
```

Quando habilitada, a aplicação executa o processo de ingestão da base documental. Para execuções posteriores, a propriedade pode permanecer desabilitada caso não seja necessário reprocessar os documentos.

### Banco de dados

O PostgreSQL fica disponível localmente em:

```text
localhost:5432
```

Configurações do ambiente local:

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

O volume persistente é mantido. Para apagar também os dados armazenados, é necessário remover explicitamente o volume.

## AI Tools

As ferramentas disponíveis permitem que o modelo interaja com funcionalidades reais da aplicação.

| Tool | Descrição |
|---|---|
| BalanceTools | Consulta de saldo |
| TransactionTools | Consulta e registro de transações |
| UserIdentifierTool | Identificação do usuário |
| RagTools | Pesquisa de conhecimento financeiro na base documental utilizando RAG |

A `RagTools` disponibiliza a busca semântica como uma ferramenta para o modelo de linguagem. Dessa forma, a consulta documental é realizada quando necessária, sem exigir que toda mensagem do usuário acione o RAG.

## Roadmap

O roadmap acompanha a evolução das funcionalidades previstas para o projeto.

### AI Tools

- [x] Integração com LLM.
- [x] Function Calling.
- [x] Consulta de saldo.
- [x] Consulta e registro de transações.
- [x] Identificação do usuário.
- [x] Persistência com PostgreSQL.
- [x] Integração com REST API.
- [x] Integração com Telegram.

### RAG — Preparação e indexação

- [x] Leitura e preparação de documentos financeiros.
- [x] Extração e organização de metadados.
- [x] Segmentação semântica dos documentos.
- [x] Tokenização local.
- [x] Chunking com controle de tamanho e overlap.
- [x] Geração local de embeddings.
- [x] Persistência vetorial com PostgreSQL e pgvector.

### RAG — Recuperação e integração

- [x] Recuperação semântica de contexto.
- [x] Configuração de threshold de relevância.
- [x] Montagem de contexto documental.
- [x] Integração do RAG ao assistente.
- [x] Tool de consulta financeira baseada em RAG.
- [x] Validação manual da chamada da ferramenta pelo modelo de linguagem.

### MCP — Model Context Protocol

- [ ] Estudo dos fundamentos do MCP.
- [ ] Compreensão da arquitetura Host, Client e Server.
- [ ] Estudo de JSON-RPC 2.0 e dos transportes disponíveis.
- [ ] Implementação do MCP Server em Java.
- [ ] Exposição de funcionalidades por meio de Tools.
- [ ] Implementação de Resources e Prompts.
- [ ] Integração com cliente compatível, como o Cursor.

## Objetivo de aprendizado

O Finance LLM é um laboratório para explorar conceitos de Inteligência Artificial Generativa sob a perspectiva de engenharia de software backend.

Entre os principais conceitos estudados estão:

- Integração de LLMs em aplicações Java.
- Function Calling e AI Tools.
- Engenharia de Prompt.
- Retrieval-Augmented Generation (RAG).
- Embeddings e busca vetorial.
- Estratégias de chunking e recuperação de contexto.
- Persistência e recuperação semântica com pgvector.
- Model Context Protocol (MCP).
- Integração entre IA e regras de negócio.
- Arquitetura e organização de aplicações backend com IA.

## Licença

Projeto desenvolvido para fins de estudo.
