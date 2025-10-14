#!/bin/bash

# Script de testes da API

echo "========================================"
echo "Testando API REST"
echo "========================================"
echo ""

API_URL="http://localhost:8080"

echo "1️⃣  Testando estatísticas iniciais..."
curl -s "$API_URL/api/estatisticas" | python3 -m json.tool
echo ""
echo ""

echo "2️⃣  Cadastrando alunos..."
echo "Cadastrando João Silva..."
ALUNO1=$(curl -s -X POST "$API_URL/api/aluno" \
  -H "Content-Type: application/json" \
  -d '{"nome":"João Silva","matricula":"2024001","email":"joao@email.com","dataNascimento":"2000-05-15"}')
echo "$ALUNO1" | python3 -m json.tool
echo ""

echo "Cadastrando Maria Santos..."
ALUNO2=$(curl -s -X POST "$API_URL/api/aluno" \
  -H "Content-Type: application/json" \
  -d '{"nome":"Maria Santos","matricula":"2024002","email":"maria@email.com","dataNascimento":"2001-08-20"}')
echo "$ALUNO2" | python3 -m json.tool
echo ""

echo "Cadastrando Pedro Oliveira..."
ALUNO3=$(curl -s -X POST "$API_URL/api/aluno" \
  -H "Content-Type: application/json" \
  -d '{"nome":"Pedro Oliveira","matricula":"2024003","email":"pedro@email.com","dataNascimento":"1999-12-10"}')
echo "$ALUNO3" | python3 -m json.tool
echo ""
echo ""

echo "3️⃣  Adicionando notas aos alunos..."
echo "Notas para João (Aprovado - média 8.0)..."
curl -s -X POST "$API_URL/api/aluno/nota" \
  -H "Content-Type: application/json" \
  -d '{"alunoId":1,"nota":8.0}' > /dev/null
curl -s -X POST "$API_URL/api/aluno/nota" \
  -H "Content-Type: application/json" \
  -d '{"alunoId":1,"nota":8.5}' > /dev/null
curl -s -X POST "$API_URL/api/aluno/nota" \
  -H "Content-Type: application/json" \
  -d '{"alunoId":1,"nota":7.5}' > /dev/null
echo "✅ Notas adicionadas"
echo ""

echo "Notas para Maria (Recuperação - média 6.0)..."
curl -s -X POST "$API_URL/api/aluno/nota" \
  -H "Content-Type: application/json" \
  -d '{"alunoId":2,"nota":6.0}' > /dev/null
curl -s -X POST "$API_URL/api/aluno/nota" \
  -H "Content-Type: application/json" \
  -d '{"alunoId":2,"nota":6.5}' > /dev/null
curl -s -X POST "$API_URL/api/aluno/nota" \
  -H "Content-Type: application/json" \
  -d '{"alunoId":2,"nota":5.5}' > /dev/null
echo "✅ Notas adicionadas"
echo ""

echo "Notas para Pedro (Reprovado - média 4.0)..."
curl -s -X POST "$API_URL/api/aluno/nota" \
  -H "Content-Type: application/json" \
  -d '{"alunoId":3,"nota":4.0}' > /dev/null
curl -s -X POST "$API_URL/api/aluno/nota" \
  -H "Content-Type: application/json" \
  -d '{"alunoId":3,"nota":3.5}' > /dev/null
curl -s -X POST "$API_URL/api/aluno/nota" \
  -H "Content-Type: application/json" \
  -d '{"alunoId":3,"nota":4.5}' > /dev/null
echo "✅ Notas adicionadas"
echo ""
echo ""

echo "4️⃣  Listando todos os alunos..."
curl -s "$API_URL/api/alunos" | python3 -m json.tool
echo ""
echo ""

echo "5️⃣  Listando alunos APROVADOS..."
curl -s "$API_URL/api/alunos?status=APROVADO" | python3 -m json.tool
echo ""
echo ""

echo "6️⃣  Listando alunos em RECUPERAÇÃO..."
curl -s "$API_URL/api/alunos?status=RECUPERACAO" | python3 -m json.tool
echo ""
echo ""

echo "7️⃣  Listando alunos REPROVADOS..."
curl -s "$API_URL/api/alunos?status=REPROVADO" | python3 -m json.tool
echo ""
echo ""

echo "8️⃣  Estatísticas finais..."
curl -s "$API_URL/api/estatisticas" | python3 -m json.tool
echo ""
echo ""

echo "9️⃣  Buscando aluno por matrícula..."
curl -s "$API_URL/api/aluno?matricula=2024001" | python3 -m json.tool
echo ""
echo ""

echo "========================================"
echo "✅ Testes concluídos com sucesso!"
echo "========================================"
