# ☕ Java Code Analyzer

> CLI tool para análise de qualidade de código Java com sugestões de refatoração via IA (Claude).

**Criado por [bart.code](https://github.com/oBartcode)**

---

## ✨ Funcionalidades

- 🔍 **Análise estática** — detecta code smells automaticamente
- 📊 **Score de qualidade** — pontuação de 0 a 100
- 🧮 **Complexidade ciclomática** — por método
- 🤖 **Sugestões com IA** — integração com a API da Anthropic (Claude)
- 📝 **Relatório Markdown** — exporta para `.md` com tabelas e detalhes
- 📁 **Análise em lote** — analisa diretórios inteiros recursivamente

## 🐛 Code Smells Detectados

| Tipo | Severidade | Descrição |
|------|-----------|-----------|
| GOD CLASS | 🔴 HIGH | Arquivo com mais de 300 linhas |
| LONG METHOD | 🔴 HIGH | Método com mais de 50 linhas |
| HIGH COMPLEXITY | 🔴 HIGH | Complexidade ciclomática > 10 |
| EMPTY CATCH BLOCK | 🔴 HIGH | Exceção sendo ignorada |
| MODERATE COMPLEXITY | 🟡 MEDIUM | Complexidade ciclomática > 5 |
| LONG PARAMETER LIST | 🟡 MEDIUM | Método com mais de 5 parâmetros |
| MAGIC NUMBER | 🟢 LOW | Número literal sem constante |
| TODO/FIXME | 🟢 LOW | Comentários de pendências |

---

## 🚀 Instalação

### Pré-requisitos
- Java 21+
- Maven 3.8+

### Build
```bash
git clone https://github.com/oBartcode/java-code-analyzer.git
cd java-code-analyzer
mvn package -q
```

O JAR executável será gerado em `target/analyzer.jar`.

---

## 📖 Uso

```bash
# Analisar um arquivo (sem IA)
java -jar target/analyzer.jar MinhaClasse.java --no-ai

# Analisar com sugestões da IA
export ANTHROPIC_API_KEY=sk-ant-...
java -jar target/analyzer.jar MinhaClasse.java

# Analisar e exportar relatório Markdown
java -jar target/analyzer.jar MinhaClasse.java -o relatorio.md

# Analisar diretório inteiro recursivamente
java -jar target/analyzer.jar src/main/java -r --no-ai

# Passar chave diretamente
java -jar target/analyzer.jar MinhaClasse.java --api-key sk-ant-...
```

### Opções

| Flag | Descrição |
|------|-----------|
| `--no-ai` | Pula sugestões da IA |
| `-o`, `--output` | Caminho do relatório `.md` |
| `-k`, `--api-key` | Chave da API Anthropic |
| `-r`, `--recursive` | Analisa diretório recursivamente |
| `-h`, `--help` | Mostra ajuda |
| `-V`, `--version` | Mostra versão |

---

## 🖥️ Exemplo de Saída

```
╔══════════════════════════════════════════════════╗
║        JAVA CODE ANALYZER — bart.code            ║
╚══════════════════════════════════════════════════╝

📄 Arquivo: UserService.java
📏 Total de linhas: 312
🏛️  Classes: 1
🔧 Métodos: 8

⭐ Score de Qualidade: 45/100 (Crítico)

── Complexidade dos Métodos ──────────────────────
  processOrder                   CC: 14   Linhas: 87
  validateInput                  CC: 6    Linhas: 23

── Code Smells Encontrados ───────────────────────
🔴 GOD CLASS (linha 1)
   Arquivo com 312 linhas. Considere dividir em classes menores.
🔴 LONG METHOD (linha 45)
   Método 'processOrder' tem 87 linhas (max: 50).
🔴 HIGH COMPLEXITY (linha 45)
   Método 'processOrder' tem complexidade ciclomática 14.

── Sugestões da IA (Claude) ──────────────────────
1. Extraia a lógica de validação para uma classe `OrderValidator`...
```

---

## 🧪 Testes

```bash
mvn test
```

---

## 📁 Estrutura do Projeto

```
java-code-analyzer/
├── src/
│   ├── main/java/com/bartcode/analyzer/
│   │   ├── cli/        # Main + CLI (picocli)
│   │   ├── analyzer/   # Lógica de análise estática
│   │   ├── ai/         # Integração Anthropic API
│   │   ├── report/     # Geração de relatórios
│   │   └── model/      # Modelos de dados
│   └── test/
├── pom.xml
└── README.md
```

---

## 🛠️ Tecnologias

- **Java 21** (LTS)
- **Maven** — build e dependências
- **picocli** — CLI elegante
- **OkHttp** — HTTP client para a API
- **Gson** — parsing de JSON
- **JUnit 5** — testes

---

## 📄 Licença

MIT — livre para usar, modificar e distribuir.

---

_Feito com ☕ por [bart.code](https://github.com/oBartcode)_
