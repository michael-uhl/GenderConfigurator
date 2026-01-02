#!/bin/bash
# Start script for Gender Transform Backend
# Uses Mistral AI as default provider (OpenAI-compatible API)

export OPENROUTER_API_KEY="TeLRyN14qPeEL52rQSKJSHR8FXRe7CJB"
export OPENROUTER_API_URL="https://api.mistral.ai/v1/chat/completions"
export OPENROUTER_MODEL="mistral-small-latest"
export SERVER_PORT=8010

echo "Starting Gender Transform Backend..."
echo "API: Mistral AI"
echo "Model: $OPENROUTER_MODEL"
echo "Port: $SERVER_PORT"

cd "$(dirname "$0")"
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
