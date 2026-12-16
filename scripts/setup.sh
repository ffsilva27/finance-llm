#!/usr/bin/env bash

# Exit on error
set -e

# Models directory and tokenizer file
MODELS_DIR="models/multilingual-e5-small"
TOKENIZER_FILE="$MODELS_DIR/tokenizer.json"
MODEL_FILE="$MODELS_DIR/model.onnx"

# Download a file if it does not exist
download_file() {
    local url="$1"
    local destination="$2"
    local temporary="${destination}.tmp"

    # Check if the file already exists
    if [ -f "$destination" ]; then
        echo "Arquivo já existe: $destination"
        return
    fi

    echo "Baixando arquivo: $destination"

    # Remove temporary file if it exists
    rm -f "$temporary"

    # Download the file
    curl -fL --retry 3 "$url" -o "$temporary"

    # Move the temporary file to the destination
    mv "$temporary" "$destination"

    echo "Download concluído: $destination"
}

# Check if a command is available
check_command() {
    if ! command -v "$1" >/dev/null 2>&1; then
        echo "Erro: comando '$1' não encontrado."
        exit 1
    fi
}

echo "=================================="
echo "       FINANCE-LLM SETUP"
echo "=================================="
echo

echo "Verificando dependências..."

check_command curl
check_command docker

# Check if Docker Compose is available
if ! docker compose version >/dev/null 2>&1; then
    echo "Erro: Docker Compose não está disponível."
    exit 1
fi

echo "Todas as dependências foram encontradas."

echo "---------------------------------------------------------"

echo
echo "Verificando se o Docker está em execução..."

# Check if Docker is running
if ! docker info >/dev/null 2>&1; then
    echo "Erro: Docker não está em execução."
    echo "Inicie o Docker Desktop e execute o setup novamente."
    exit 1
fi

echo "Docker está em execução."

echo "---------------------------------------------------------"

echo
echo "Verificando modelos..."

# Create models directory if it does not exist
mkdir -p "$MODELS_DIR"

# Download tokenizer file
download_file \
    "https://huggingface.co/intfloat/multilingual-e5-small/resolve/main/onnx/tokenizer.json" \
    "$TOKENIZER_FILE"

# Download model file
download_file \
    "https://huggingface.co/intfloat/multilingual-e5-small/resolve/main/onnx/model.onnx" \
    "$MODEL_FILE"

echo "---------------------------------------------------------"

echo
echo "Verificando banco de dados..."

if docker compose ps --status running --services | grep -q "^postgres$"; then
    echo "PostgreSQL já está em execução."
else
    echo "Iniciando PostgreSQL..."
    docker compose up -d postgres
fi

echo "Aguardando PostgreSQL ficar saudável..."

for attempt in {1..30}; do
    STATUS=$(docker inspect \
        --format='{{.State.Health.Status}}' \
        finance-postgres 2>/dev/null || echo "starting")

    if [ "$STATUS" = "healthy" ]; then
        echo "PostgreSQL está pronto!"
        break
    fi

    if [ "$attempt" -eq 30 ]; then
        echo "Erro: PostgreSQL não ficou saudável no tempo esperado."
        docker compose logs postgres
        exit 1
    fi

    sleep 2
done

echo "---------------------------------------------------------"

echo
echo "Habilitando extensão pgvector..."

docker compose exec -T postgres \
    psql -v ON_ERROR_STOP=1 \
    -U postgres \
    -d finance \
    -c "CREATE EXTENSION IF NOT EXISTS vector;"

echo "Extensão pgvector habilitada com sucesso!"

echo "---------------------------------------------------------"

echo
echo "=================================="
echo "     SETUP CONCLUÍDO COM SUCESSO"
echo "=================================="
echo
echo "Modelos locais disponíveis."
echo "PostgreSQL disponível em localhost:5432."
echo "Banco de dados: finance"
echo
echo "Ambiente pronto para executar o projeto!"