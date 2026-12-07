#!/usr/bin/env bash
set -eu

temporario=$(mktemp -d)
trap 'rm -rf -- "$temporario"' EXIT

# Confere se o programa continua aceitando comandos depois de um erro.
saida=$(java -cp "${1:-out}" Main --terminal "$temporario/dados.txt" <<'COMANDOS'
trabalho
2030
99
nova-edicao
2030
2030-06-10
2030-06-11
Edição de teste
edicoes
sair
COMANDOS
)

if [[ "$saida" != *'Erro: Edição inexistente: 2030'* ||
      "$saida" != *'2030 | 2030-06-10 a 2030-06-11 | Edição de teste'* ]]; then
    printf '%s\n' "$saida" >&2
    exit 1
fi

printf '%s\n' 'Teste do terminal aprovado.'
