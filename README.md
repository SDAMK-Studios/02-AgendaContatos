# 📇 AgendaContatos

A **AgendaContatos** é a segunda aplicação integrante do ecossistema do projeto, operando de forma conectada e integrada ao jogo **pokeIF**.

Trata-se de um sistema focado no ecossistema de operações **CRUD** (Criação, Leitura, Atualização e Remoção) com persistência de dados local. A aplicação foi concebida para assegurar que todas as informações registradas permaneçam salvas com total segurança mesmo após o encerramento do programa, respaldada por estratégias de **redundância e tolerância a falhas** desenvolvidas pela equipe.

---

## 🎯 Objetivos e Funcionalidades

* **Operações CRUD Completas:** Gerenciamento estruturado de registros de contatos.
* **Atributos de Cadastro:** Cada contato conta com informações essenciais cadastradas:
  * Nome completo
  * Número de telefone
  * Endereço de e-mail
* **Mecanismo de Pesquisa:** Sistema de consulta rápida com filtro principal por **Nome**, com planejamento para expansão de busca por **Telefone** e **E-mail**.
* **Persistência Offline & Segurança:** Armazenamento local de dados via **MySQL**, garantindo funcionamento confiável e sem dependência de conexão com a internet.

## 📌 Versão do Projeto

* **Versão Atual:** `V0.0.0` *(Fase inicial de estruturação de pastas, padronização de repositórios e documentação teórica)*.

## 🚀 Como Executar o Projeto

A **AgendaContatos** é distribuída de forma integrada à aplicação principal **pokeIF**:

1. Faça o download do pacote comprimido (`.zip`) contendo a aplicação.
2. Extraia o conteúdo no diretório de sua preferência.
3. A aplicação estará **pronta para uso**, armazenada e executável de forma 100% offline no seu aparelho.

## 📁 Estrutura do Diretório

A organização do repositório segue uma estrutura padronizada para separar código-fonte, recursos visuais, documentação técnica e materiais de suporte:

```text
02-AgendaContatos/
├── database/
│   ├── DER/
│   ├── DL/
│   ├── scripts/
│   └── README.md
│
├── docs/
│   ├── diagrams/
│   ├── presentations/
│   ├── ui-ux/
│       ├── mockups/
│           └── README.md
│       ├── prototypes/
│           └── README.md
│       └── wireframes/
│           └── README.md
│   ├── uml/
│   └── README.md
│
├── resources/
│   ├── icons/
│   ├── images/
│       └── logo_SDAMK_STUDIOS.png
│   └── README.md
│
├── src/
│   ├── README.md
│
├── support/
│   ├── documents/
│   ├── references/
│   ├── tutorials/
│   ├── videos/
│   └── README.md
│
├── .gitignore
├── LICENSE
├── README.md
