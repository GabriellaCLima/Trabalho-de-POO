# 🏠 Recanto do Sagrado Coração — Sistema de Gestão

![Java](https://img.shields.io/badge/Java-17%2B-orange?style=flat-square&logo=java)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue?style=flat-square&logo=mysql)
![Swing](https://img.shields.io/badge/UI-Java%20Swing-lightgrey?style=flat-square)
![Status](https://img.shields.io/badge/Status-Em%20Desenvolvimento-yellow?style=flat-square)
![Licença](https://img.shields.io/badge/Licença-Acadêmico-green?style=flat-square)

---

## 📌 Sobre o Projeto

Sistema desktop desenvolvido em **Java** para a
**Casa de Repouso de Idosas Recanto do Sagrado Coração (RSC)**,
localizada em Fortaleza/CE.

O projeto foi desenvolvido como **Trabalho de Extensão** da disciplina
**Programação Orientada a Objetos (613N01)** do curso de
**ADS/SI** da **Unichristus — 2026.1**.

A aplicação permite o gerenciamento completo das residentes,
incluindo prontuários médicos, controle de vacinas,
eventos sentinelas e geração de relatórios com os
indicadores exigidos pela **RDC/ANVISA nº 502/2021**.

---

## 🏛️ Instituição Beneficiada

| Campo | Informação |
|---|---|
| **Nome** | Recanto do Sagrado Coração |
| **Razão Social** | Associação de Assistência Social Catarina Labouré – AASCL |
| **CNPJ** | 07.370.422/0001-06 |
| **Endereço** | Av. da Universidade, 3106 — Benfica, Fortaleza/CE |
| **Telefone** | (85) 3281-4139 |
| **E-mail** | ssocialrecanto@gmail.com |

---

## 🎓 Informações Acadêmicas

| Campo | Informação |
|---|---|
| **Instituição** | Unichristus — Centros Universitários Christus |
| **Curso** | ADS / SI |
| **Disciplina** | Programação Orientada a Objetos |
| **Código** | 613N01 |
| **Período** | 2026.1 |
| **Professor** | Prof. Me. Maurício Moreira Neto |
| **Entrega** | 10/06/2026 |

---

## ⚙️ Tecnologias Utilizadas

| Tecnologia | Versão | Função |
|---|---|---|
| **Java JDK** | 17 ou superior | Linguagem principal |
| **Java Swing** | — | Interface gráfica desktop |
| **MySQL** | 8.0 | Banco de dados relacional |
| **JDBC** | — | Conexão Java ↔ MySQL |
| **Git / GitHub** | — | Versionamento do código |

---

## 🗂️ Estrutura do Projeto

```
src/
├── Main.java                          # Ponto de entrada
│
├── dao/                               # Acesso ao banco de dados
│   ├── IdosaDAO.java
│   ├── EventoSentinelaDAO.java
│   ├── VacinaDAO.java
│   ├── ProfissionalSaudeDAO.java
│   ├── ConsultaDAO.java
│   ├── PrescricaoDAO.java
│   ├── ExameDAO.java
│   └── ProntuarioDAO.java
│
├── model/                             # Entidades do sistema
│   ├── Idosa.java
│   ├── EventoSentinela.java
│   ├── EventoSentinelaTipo.java       # Enum com 11 tipos
│   ├── Vacina.java
│   ├── ProfissionalSaude.java
│   ├── TipoConsulta.java              # Enum: Rotina/Emergência/Especializada
│   ├── Consulta.java
│   ├── Prescricao.java
│   ├── Exame.java
│   └── Prontuario.java
│
├── service/                           # Regras de negócio
│   └── RelatorioService.java          # Indicadores ANVISA RDC 502/2021
│
├── ui/
│   └── telas/                         # Telas da aplicação
│       ├── TelaMenu.java              # Menu principal
│       ├── TelaIdosas.java            # CRUD de idosas
│       ├── TelaFormIdosa.java         # Formulário inserir/editar idosa
│       ├── TelaEventoSentinela.java   # Registro de eventos sentinelas
│       ├── TelaVacinas.java           # Controle de vacinas
│       ├── TelaConsulta.java          # Consultas médicas
│       ├── TelaProntuario.java        # Prontuário completo
│       ├── TelaRelatorioPeriodo.java  # Relatórios e percentuais
│       └── TelaProfissionalSaude.java # CRUD de profissionais
│
└── util/
    └── DB.java                        # Conexão com o banco de dados
```

---

## 🗄️ Banco de Dados

### Configuração da conexão (`util/DB.java`)

```java
URL  = "jdbc:mysql://localhost:3306/recanto_poo?useSSL=false&serverTimezone=UTC"
USER = "alunoteste"
PASS = "aluno12"
```

> ⚠️ Altere as credenciais conforme seu ambiente local.

---

### Script completo de criação do banco

```sql
CREATE DATABASE IF NOT EXISTS recanto_poo;
USE recanto_poo;

-- Idosas
CREATE TABLE IF NOT EXISTS idosa (
  id              INT AUTO_INCREMENT PRIMARY KEY,
  nome_completo   VARCHAR(120) NOT NULL,
  cpf             VARCHAR(14)  NOT NULL,
  data_nascimento DATE         NOT NULL,
  nome_mae        VARCHAR(120),
  cartao_sus      VARCHAR(30),
  data_entrada    DATE         NOT NULL
);

-- Eventos Sentinelas
CREATE TABLE IF NOT EXISTS evento_sentinela (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  idosa_id    INT         NOT NULL,
  tipo        VARCHAR(80) NOT NULL,
  data_evento DATE        NOT NULL,
  CONSTRAINT fk_evento_idosa
    FOREIGN KEY (idosa_id) REFERENCES idosa(id)
    ON DELETE CASCADE
);

CREATE INDEX idx_evento_idosa_data ON evento_sentinela(idosa_id, data_evento);
CREATE INDEX idx_evento_tipo_data  ON evento_sentinela(tipo, data_evento);

-- Vacinas
CREATE TABLE IF NOT EXISTS vacina (
  id             INT AUTO_INCREMENT PRIMARY KEY,
  idosa_id       INT          NOT NULL,
  identificacao  VARCHAR(100) NOT NULL,
  data_aplicacao DATE         NOT NULL,
  CONSTRAINT fk_vacina_idosa
    FOREIGN KEY (idosa_id) REFERENCES idosa(id)
    ON DELETE CASCADE
);

CREATE INDEX idx_vacina_idosa        ON vacina(idosa_id);
CREATE INDEX idx_vacina_identificacao ON vacina(identificacao);

-- Profissionais de Saúde
CREATE TABLE IF NOT EXISTS profissional_saude (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  nome          VARCHAR(120) NOT NULL,
  especialidade VARCHAR(80),
  registro      VARCHAR(30)
);

CREATE INDEX idx_profissional_nome ON profissional_saude(nome);

-- Consultas
CREATE TABLE IF NOT EXISTS consulta (
  id              INT AUTO_INCREMENT PRIMARY KEY,
  idosa_id        INT         NOT NULL,
  profissional_id INT         NOT NULL,
  data_hora       DATETIME    NOT NULL,
  tipo            VARCHAR(50) NOT NULL,
  motivo          TEXT,
  diagnostico_cid VARCHAR(20),
  anotacoes       TEXT,
  CONSTRAINT fk_consulta_idosa
    FOREIGN KEY (idosa_id) REFERENCES idosa(id)
    ON DELETE CASCADE,
  CONSTRAINT fk_consulta_profissional
    FOREIGN KEY (profissional_id) REFERENCES profissional_saude(id)
    ON DELETE RESTRICT
);

CREATE INDEX idx_consulta_idosa       ON consulta(idosa_id);
CREATE INDEX idx_consulta_profissional ON consulta(profissional_id);
CREATE INDEX idx_consulta_data        ON consulta(data_hora);

-- Prescrições
CREATE TABLE IF NOT EXISTS prescricao (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  idosa_id    INT          NOT NULL,
  medicamento VARCHAR(120) NOT NULL,
  dosagem     VARCHAR(80),
  frequencia  VARCHAR(80),
  data_inicio DATE         NOT NULL,
  data_fim    DATE,
  CONSTRAINT fk_prescricao_idosa
    FOREIGN KEY (idosa_id) REFERENCES idosa(id)
    ON DELETE CASCADE
);

CREATE INDEX idx_prescricao_idosa       ON prescricao(idosa_id);
CREATE INDEX idx_prescricao_data_inicio ON prescricao(data_inicio);

-- Exames
CREATE TABLE IF NOT EXISTS exame (
  id               INT AUTO_INCREMENT PRIMARY KEY,
  idosa_id         INT          NOT NULL,
  descricao        VARCHAR(120) NOT NULL,
  data_solicitacao DATE         NOT NULL,
  data_resultado   DATE,
  resultado        TEXT,
  CONSTRAINT fk_exame_idosa
    FOREIGN KEY (idosa_id) REFERENCES idosa(id)
    ON DELETE CASCADE
);

CREATE INDEX idx_exame_idosa            ON exame(idosa_id);
CREATE INDEX idx_exame_data_solicitacao ON exame(data_solicitacao);

-- Prontuário
CREATE TABLE IF NOT EXISTS prontuario (
  id                    INT AUTO_INCREMENT PRIMARY KEY,
  idosa_id              INT NOT NULL UNIQUE,
  historico_internacoes TEXT,
  CONSTRAINT fk_prontuario_idosa
    FOREIGN KEY (idosa_id) REFERENCES idosa(id)
    ON DELETE CASCADE
);

CREATE INDEX idx_prontuario_idosa ON prontuario(idosa_id);
```

---

## 🚀 Como Executar

### Pré-requisitos

- ✅ Java JDK 17 ou superior instalado
- ✅ MySQL 8.0 instalado e rodando
- ✅ Driver JDBC MySQL (`mysql-connector-j`) no classpath

### Passo a passo

```bash
# 1. Clone o repositório
git clone https://github.com/SEU_USUARIO/recanto-poo.git
cd recanto-poo

# 2. Execute o script SQL no MySQL
mysql -u root -p < banco/recanto_poo.sql

# 3. Ajuste as credenciais em src/util/DB.java
# URL, USER e PASS conforme seu ambiente

# 4. Compile o projeto
javac -cp "lib/mysql-connector-j.jar" -d out -sourcepath src src/Main.java

# 5. Execute
java -cp "out:lib/mysql-connector-j.jar" Main
```

> 💡 Se estiver usando **IntelliJ IDEA** ou **Eclipse**,
> importe como projeto Java e adicione o driver MySQL
> nas dependências do projeto.

---

## 📋 Funcionalidades

### 👵 Cadastro de Idosas
- [x] Cadastrar, editar e excluir idosas
- [x] Campos: nome, CPF, nascimento, nome da mãe, cartão SUS, data de entrada

### ⚠️ Eventos Sentinelas
- [x] Registrar eventos por idosa e data
- [x] 11 tipos: tentativa de suicídio, quedas, diarreia, escabiose,
  desidratação, úlcera por pressão, desnutrição, óbito,
  pressão arterial, glicemia, temperatura

### 💉 Controle de Vacinas
- [x] Registrar vacinas por idosa
- [x] Calcular percentual de vacinação por tipo de vacina

### 🩺 Consultas Médicas
- [x] Registrar consultas com profissional, tipo, motivo, CID-10 e anotações
- [x] Buscar por data e por profissional
- [x] Gerar encaminhamento para exame/especialista

### 📋 Prontuário Médico
- [x] Visualizar prontuário completo por idosa
- [x] Gerenciar prescrições (ativas/encerradas)
- [x] Solicitar exames e vincular resultados
- [x] Registrar histórico de internações
- [x] Gerar resumo do histórico

### 📊 Relatórios por Período
- [x] Relatório individual da idosa (dados + medicamentos + vacinas)
- [x] Percentual de idosas com incidentes por tipo
- [x] Percentual de vacinação por tipo de vacina

### 📈 Indicadores ANVISA — RDC nº 502/2021
- [x] Taxa de mortalidade
- [x] Taxa de incidência de diarreia aguda
- [x] Taxa de incidência de escabiose
- [x] Taxa de incidência de desidratação
- [x] Taxa de prevalência de úlcera de decúbito
- [x] Taxa de prevalência de desnutrição

### 👨‍⚕️ Profissionais de Saúde
- [x] Cadastrar, editar e excluir profissionais
- [x] Campos: nome, especialidade, registro (CRM/COREN/CRF)

---

## 🏗️ Arquitetura

O projeto segue o padrão de camadas **MVC simplificado**:

```
┌─────────────────────────────────────┐
│           UI (Swing)                │  ← Telas / Apresentação
├─────────────────────────────────────┤
│         Service Layer               │  ← Regras de negócio
├─────────────────────────────────────┤
│           DAO Layer                 │  ← Acesso ao banco
├─────────────────────────────────────┤
│           Model Layer               │  ← Entidades / POJOs
├─────────────────────────────────────┤
│        MySQL Database               │  ← Persistência
└─────────────────────────────────────┘
```

### Padrões utilizados
- **DAO (Data Access Object)** — separação da lógica de acesso ao banco
- **Model** — entidades com encapsulamento (POO)
- **Service** — camada de regras de negócio e cálculos
- **Enum** — `EventoSentinelaTipo` e `TipoConsulta`

---

## 📊 Indicadores ANVISA — Fórmulas

| Nº | Indicador | Fórmula |
|---|---|---|
| 1 | Taxa de mortalidade | (Óbitos / Residentes) × 100 |
| 2 | Taxa de incidência de diarreia aguda | (Novos casos / Residentes) × 100 |
| 3 | Taxa de incidência de escabiose | (Novos casos / Residentes) × 100 |
| 4 | Taxa de incidência de desidratação | (Casos / Residentes) × 100 |
| 5 | Taxa de prevalência de úlcera de decúbito | (Casos presentes / Residentes) × 100 |
| 6 | Taxa de prevalência de desnutrição | (Casos com diagnóstico / Residentes) × 100 |

> 📌 **Referência de população:** número de residentes no dia **15 de cada mês**
> conforme RDC/ANVISA nº 502, de 27 de maio de 2021.

---

## 🔗 Links Úteis

- 📁 [Repositório GitHub](https://github.com/SEU_USUARIO/recanto-poo)
- 📄 [Documentação do Semestre 2025.2](https://tinyurl.com/anexos-poo)
- 🏠 [Facebook — Recanto do Sagrado Coração](https://www.facebook.com/RECANTOSAGRADOCORA/)
- ☕ [Java JDK 17](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html)
- 🐬 [MySQL](https://www.mysql.com/)
- 🐙 [GitHub](https://github.com/)

---

## 📝 Licença

Este projeto foi desenvolvido exclusivamente para fins
**acadêmicos e de extensão universitária**.
Todos os dados utilizados são fictícios ou de uso interno
da instituição beneficiada.

---

> Desenvolvido com 💙 para o **Recanto do Sagrado Coração**
> — Unichristus 2026.1