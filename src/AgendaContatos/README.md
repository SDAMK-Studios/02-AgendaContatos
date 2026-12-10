# 📇 Agenda de Contatos em Java

> Uma aplicação de console em Java para gerenciamento de contatos, desenvolvida passo a passo para demonstrar a evolução do uso de variáveis simples a estruturas de dados dinâmicas, arquitetura em camadas, padrão MVC (Model-View-Controller), persistência em arquivos de texto, orientação a objetos, integração com banco de dados relacional (MySQL via JDBC) e interface gráfica nativa.

---

## 📌 Sobre o Projeto

Este projeto tem como objetivo demonstrar a evolução de um sistema CRUD (*Create, Read, Update, Delete*) básico feito em terminal no ecossistema Java. Acompanhando o histórico de versões, é possível observar melhorias graduais em **arquitetura de dados**, **otimização de memória**, **decomposição em classes**, **padrão MVC**, **persistência de dados (Arquivos e MySQL/JDBC)**, **orientação a objetos** e **usabilidade**.

---

## 🚀 Histórico de Evolução & Versões

### 🔹 v0.0.0 — *Armazenamento Estático Simples*
> **Conceito principal:** Estrutura básica de repetição, menus e variáveis primárias.

Nesta primeira versão, o sistema suportava apenas **1 único contato por vez**, armazenado diretamente em variáveis simples `String`.

- **Funcionalidades:**
  - `1` Adicionar contato
  - `2` Listar contato
  - `3` Procurar contato (com `equalsIgnoreCase`)
  - `4` Excluir contato (limpando o valor das variáveis)
  - `5` Sair
- **Características Técnicas:**
  - Utilização do `Scanner` e estrutura condicional `switch-case`.
  - Armazenamento em memória através de variáveis estáticas (`nome`, `celular`, `email`).

---

### 🔹 v0.1.0 — *Armazenamento Multi-Contato com Arrays Vetoriais*
> **Conceito principal:** Gerenciamento de múltiplos dados utilizando Vetores/Arrays fixos.

A segunda versão expandiu o sistema para aceitar uma quantidade de contatos pré-definida (`capacidade = 2`), utilizando **Arrays paralelos**.

- **Novidades e Melhorias:**
  - Substituição das variáveis simples por **Arrays** (`String[]`).
  - Criação de um contador de controle (`cont`) para mapear o limite de posições preenchidas.
  - **Remoção avançada em Array:** Lógica de deslocamento (*shift*) de elementos para não deixar posições `null` vazias no meio da lista.
  - Estrutura de repetição `for` para varredura e busca nos vetores.

---

### 🔹 v0.2.0 — *Refatoração com Coleções Dinâmicas (`ArrayList`)*
> **Conceito principal:** Transição para Coleções do Java (`java.util.List` / `java.util.ArrayList`).

Com a necessidade de superar o limite fixo de tamanho dos vetores, a terceira versão introduziu o uso de **`ArrayList`**, tornando o sistema dinâmico e sem limite pré-determinado de cadastros.

- **Novidades e Otimizações:**
  - Fim dos Arrays fixos e remoção da variável estática de capacidade.
  - Manipulação nativa através de métodos do `ArrayList`:
    - `.add()` para inclusão de novos registros.
    - `.get(index)` para leitura e iteração.
    - `.size()` para verificação dinâmica de tamanho.
    - `.remove(index)` para exclusão automatizada sem necessidade de deslocamento manual.

---

### 🔹 v0.3.0 — *Inclusão da Funcionalidade de Edição & Boas Práticas*
> **Conceito principal:** CRUD completo (Create, Read, Update, Delete) e encerramento correto de recursos.

Inclusão da opção de **alteração/edição** de contatos existentes e melhoria no controle de fluxo.

- **Novidades:**
  - 🆕 **Opção 4 — Alterar contato:** Permite localizar um contato pelo nome e atualizar seus dados (`.set(posicao, novoValor)`).
  - Ajuste na numeração do menu principal (Opção 6 agora é "Sair").
  - Encerramento do recurso de leitura no terminal via `sc.close()`.

---

### 🔹 v1.0.0 — *Modularização e Organização do Código*
> **Conceito principal:** Arquitetura limpa, decomposição em métodos estáticos especialistas e organização em pacotes.

A versão **1.0.0** representa o primeiro marco estável do projeto. Todo o fluxo procedural presente no método `main` foi refatorado e isolado em métodos reaproveitáveis e com responsabilidade única.

- **Novidades e Refatorações:**
  - 📦 **Estruturação em Pacotes:** Organização da classe principal sob o pacote `br.edu.principal`.
  - 🧩 **Modularização do Código:** Separação do CRUD e das exibições em métodos `public static`.
  - ⚡ **Uso de Switch Expressions:** Adoção da sintaxe moderna do `switch-case` com setas (`->`) para um código mais limpo.

---

### 🔹 v1.0.1 — *Correção de Bug no Fluxo de Encerramento (Bug Fix)*
> **Conceito principal:** Correção de repasse de parâmetros primitivos (passagem por valor) no controle do loop principal.

Versão de correção focada na estabilidade do encerramento da aplicação.

- **Correções Realizadas:**
  - 🐛 **Fix no encerramento da aplicação:** Correção da função `sair()`, alterando seu retorno para `boolean` (`public static boolean sair()`) a fim de reatribuir o estado da variável de controle (`continuar = sair()`) e encerrar o loop da `main`.

---

### 🔹 v1.1.1 — *Arquitetura Multi-Classe e Interface Gráfica Básica*
> **Conceito principal:** Princípio de Responsabilidade Única (SRP) com múltiplas classes e introdução ao Java Swing.

A versão **1.1.1** reorganiza a arquitetura da aplicação dividindo as responsabilidades entre classes distintas, além de adicionar um recurso de interface gráfica.

- **Novidades e Refatorações:**
  - 🏛️ **Arquitetura Multi-Classe (Separação de Responsabilidades):**
    - `Principal.java`: Responsável unicamente pela inicialização da aplicação e controle do menu principal.
    - `Agenda.java`: Classe especialista que contém todas as regras de negócio do CRUD (`adicionar`, `listar`, `pesquisar`, `atualizar`, `excluir`).
    - `Uteis.java`: Classe utilitária com métodos de suporte à interface de linha de comando (`mostraInicializacao`, `mostraMenu`, `selecionaOpcao`, `sair`, `sobre`).
  - 🆕 **Opção 7 — Sobre:** Adição de uma nova opção no menu.
  - 🖼️ **Introdução ao Java Swing:** Integração com o pacote `javax.swing.JOptionPane` no método `Uteis.sobre()`, exibindo os créditos do autor através de uma janela modal (*pop-up*) nativa do Java.

---

### 🔹 v2.1.0 — *Persistência de Dados em Arquivos de Texto (I/O) & Refatoração da Camada de Persistência*
> **Conceito principal:** Armazenamento permanente em disco (`java.io`), tratamento de exceções, validação de registros e criação da classe especialista `Persistencia`.

A versão **2.1.0** traz a persistência de dados para a aplicação, garantindo que os contatos salvos não sejam perdidos ao encerrar o sistema. Os dados passam a ser gravados e lidos de um arquivo texto local (`contatos.txt`).

- **Novidades e Funcionalidades de Persistência:**
  - 💾 **Salvar Contatos:** Utilização de `PrintWriter` e `FileWriter` no formato delimitado (`nome;celular;email`) para gravar todos os contatos em disco ao encerrar o programa na opção `6 - Sair`.
  - 📂 **Carregar Contatos:** Leitura automática de `contatos.txt` via `BufferedReader` e `FileReader` no momento em que a aplicação é iniciada.
  - 🛡️ **Tratamento de Exceções e Erros de I/O:** Captura segura de exceções (`try-catch` com `IOException`) evitando que a aplicação quebre durante operações de arquivo.
  - 🔍 **Validação de Registros Corrompidos:** Checagem das linhas usando `.split(";")` para ignorar formatos inválidos ou corrompidos, além do uso de `File.exists()` para evitar erros caso o arquivo ainda não tenha sido criado.
- **Arquitetura e Refatorações:**
  - 🏛️ **Nova Classe `Persistencia.java`:** Criação de uma classe especialista em operações de I/O, isolando completamente o gerenciamento do arquivo `contatos.txt` das regras de negócio e da interface.
  - 🏷️ **Atualização de Interface e Identificação:** Atualização do banner inicial em `Uteis.mostraInicializacao()` exibindo a versão **v2.1.0**.

---

### 🔹 v3.0.0 — *Iniciação à Programação Orientada a Objetos (POO)*
> **Conceito principal:** Transição do modelo procedural baseado em listas paralelas para a modelagem orientada a objetos com a classe `Contato`.

A versão **3.0.0** representa o início do paradigma de Orientação a Objetos no projeto. Estruturas como a classe `Contato` passam a encapsular os atributos e abstrações do sistema, preparando a aplicação para manipulação de listas de objetos (`List<Contato>`).

- **Novidades e Refatorações:**
  - 🧱 **Criação da Classe Dominial `Contato.java`:** Definição da classe base do modelo de domínio no pacote `br.edu.principal`.
  - 🔄 **Evolução do Encapsulamento:** Preparação da arquitetura para a substituição de listas paralelas independentes (`nomes`, `celulares`, `emails`) por uma única coleção tipada do objeto de modelo.

---

### 🔹 v3.1.0 — *Instanciação e Manipulação Prática de Objetos `Contato`*
> **Conceito principal:** Prática direta de instanciação de objetos, atribuição de atributos e iteração sobre coleções de objetos `ArrayList<Contato>`.

A versão **3.1.0** consolida a utilização prática da classe `Contato` através de testes e manipulação direta de instâncias e coleções de objetos dentro do fluxo principal da aplicação.

- **Novidades e Implementações:**
  - 🧪 **Instanciação de Objetos:** Criação e preenchimento de múltiplos objetos da classe `Contato` (`contato1`, `contato2`, `contato3`) definindo diretamente seus atributos (`nome`, `celular`, `email`).
  - 📦 **Coleção de Objetos Dinâmica:** Criação de uma lista tipada `List<Contato> contatos = new ArrayList<>()` para armazenar e agrupar os objetos criados.
  - 🔄 **Iteração com For-Each e For Tradicional:**
    - Leitura e exibição dos dados dos contatos utilizando o laço *for-each* (`for (Contato contato : contatos)`).
    - Iteração indexada com *for* tradicional utilizando `.size()` e acessando os elementos via `.get(i)`.
  - 🎯 **Acesso Direto aos Atributos:** Demonstração de acesso encadeado e direto às propriedades do objeto (`contatos.get(0).nome`).

---

### 🔹 v3.2.0 — *Refatoração Completa do CRUD e Persistência para Objetos (`List<Contato>`)*
> **Conceito principal:** Substituição definitiva das listas paralelas (`String`) por uma única lista tipada de objetos `List<Contato>` em toda a aplicação.

A versão **3.2.0** conclui a transição para a Programação Orientada a Objetos, unificando a manipulação de dados na classe `Contato` em todas as camadas do sistema (CRUD, Persistência e Execução).

- **Novidades e Refatorações:**
  - 🎯 **CRUD Totalmente Orientado a Objetos (`Agenda.java`):**
    - `adicionar()`: Instancia novos objetos `Contato`, popula seus atributos e adiciona à `List<Contato>`.
    - `listar()` e `pesquisar()`: Iteração limpa com *for-each* navegando pelos objetos da lista.
    - `atualizar()`: Localiza a referência do objeto `Contato` e altera diretamente seus campos.
    - `excluir()`: Remoção direta do objeto da lista com `contatos.remove(contatoExcluir)`.
  - 💾 **Persistência Orientada a Objetos (`Persistencia.java`):**
    - `salvarContatos()`: Grava diretamente os atributos dos objetos `Contato` em formato delimitado (`nome;celular;email`).
    - `carregarContatos()`: Instancia e popula objetos `Contato` a partir da leitura do arquivo texto antes de adicioná-los à lista principal.
  - 🚀 **Simplificação do Fluxo Principal (`Principal.java`):**
    - Eliminação das listas paralelas de `String`. Todo o fluxo utiliza exclusivamente `List<Contato> contatos = new ArrayList<>()`.

---

### 🔹 v3.3.0 — *Consolidação do Encapsulamento de Atributos e Refatoração de Métodos Auxiliares*
> **Conceito principal:** Aplicação estrita do princípio de encapsulamento (Getters e Setters) na classe de domínio e otimização de procedimentos utilitários de saída.

A versão **3.3.0** trouxe melhorias refinadas de segurança de dados e padronização estrutural:
- 🔒 **Encapsulamento Rígido (`Contato.java`):** Atributos da classe `Contato` tornados estritamente privados (`private`), exigindo o uso de métodos acessores (`get...`) e modificadores (`set...`).
- 🛠️ **Refatoração de Procedimentos Utilitários:** O método `Uteis.sair()` foi convertido para `void` e o fluxo da `main` simplificado com o uso de `return;` no `case 6`.

---

### 🔹 v4.1.0 — *Arquitetura em Camadas (DAO), Sobrescrita de `toString()` e Robustez no Tratamento de Arquivos*
> **Conceito principal:** Organização profissional de pacotes (`br.edu.modelo`, `br.edu.servico`, `br.edu.dao`, `br.edu.uteis`, `br.edu.principal`), implementação do padrão DAO (*Data Access Object*) e polimorfismo com a sobrescrita do método `toString()`.

A versão **4.1.0** eleva o padrão de arquitetura de software da aplicação, estruturando o projeto em pacotes focados por responsabilidade e separando nitidamente as regras de acesso a dados da lógica de negócio e da interface.

- **Novidades e Refatorações da Versão 4.1.0:**
  - 📦 **Organização Avançada em Pacotes:**
    - `br.edu.modelo`: Contém a classe de domínio `Contato`.
    - `br.edu.servico`: Contém a classe de regras de negócio `Agenda`.
    - `br.edu.dao`: Contém a classe especialista em persistência `ContatoDAO`.
    - `br.edu.uteis`: Contém a classe de suporte e interface `Uteis`.
    - `br.edu.principal`: Contém a classe executável `Principal`.
  - 🏛️ **Padrão DAO (`ContatoDAO.java`):**
    - Classe orientada a objetos para persistência parametrizada com o caminho do arquivo.
    - Uso de *try-with-resources* para fechamento automático de arquivos e validação rigorosa de colunas divididas (`.split(";", -1)`).
  - 🔄 **Sobrescrita do Método `toString()` em `Contato.java`:**
    - Implementação da anotação `@Override` para padronizar a exibição textual dos dados do contato de maneira polimórfica.

---

### 🔹 v5.0.0 — *Arquitetura MVC (Model-View-Controller) e Separação de Camadas*
> **Conceito principal:** Implementação rigorosa do padrão de arquitetura **MVC (Model-View-Controller)**, desacoplando completamente a interação com o usuário (Camada de Visão) da lógica de negócios e controle de fluxo.

A versão **5.0.0** representa a maturação arquitetural completa da aplicação, dividindo as responsabilidades em pacotes especializados (`br.edu.modelo`, `br.edu.visao`, `br.edu.controle`, `br.edu.dao`, `br.edu.uteis`, `br.edu.principal`).

- **Novidades e Refatorações da Versão 5.0.0:**
  - 🏛️ **Introdução da Camada de Visão (`AgendaView.java`):**
    - Criação do pacote `br.edu.visao` contendo a classe `AgendaView`, responsável por isolar toda a interação de I/O no terminal.
  - 🎮 **Introdução da Camada de Controle (`AgendaController.java`):**
    - Criação do pacote `br.edu.controle` contendo a classe `AgendaController`, responsável por gerenciar o estado da lista de contatos e processar as regras de negócio.
  - 🚀 **Desacoplamento do Fluxo Principal (`Principal.java`):**
    - O método `main` foi totalmente simplificado como um orquestrador limpo dos componentes MVC e DAO.

---

### 🔹 v5.1.0 — *Refatoração da Camada de Visão (Loop de Controle no View) e Padronização de Versão*
> **Conceito principal:** Delegação completa do ciclo de execução principal (`iniciar()`) para a camada de Visão (`AgendaView`), centralizando o loop de menus, tratamento de opções e métodos auxiliares de execução em um fluxo coeso.

A versão **5.1.0** traz melhorias refinadas na organização do fluxo de interface e na experiência de apresentação de informações do sistema:

- **Novidades e Refatorações da Versão 5.1.0:**
  - 🖥️ **Centralização do Ciclo de Execução no `AgendaView`:** Introdução do método `iniciar()`, que assume o controle do laço de repetição (`do-while`) do menu principal e despacha as chamadas para métodos especialistas de execução (`executarInclusao`, `executarListagem`, `executarPesquisa`, `executarAtualizacao`, `executarExclusao`, `executarSaida`).
  - 🚀 **Simplificação Extrema no `Principal.java`:** O método `main` passa a atuar exclusivamente como instanciador de dependências, delegando imediatamente o controle do fluxo para `view.iniciar()`.
  - ℹ️ **Atualização da Tela Sobre e Inicialização:** O banner inicial (`mostrarInicializacao()`) e a opção de informações do sistema (`mostrarSobre()`) foram atualizados para exibir de forma padronizada a versão **V5.1.0**, detalhando a arquitetura MVC e persistência DAO utilizada.

---

### 🔹 v10.0.0 — *Persistência Relacional com MySQL, JDBC, Inicialização Automática e Busca Híbrida (ID/Nome)*
> **Conceito principal:** Migração definitiva da persistência em arquivos de texto para o banco de dados relacional **MySQL** utilizando **JDBC**, com verificação/criação automática do schema e da tabela, e operações CRUD identificadas por chave primária (`id`).

A versão **10.0.0** marca a transição do sistema para um banco de dados relacional profissional (`dbAgenda`), mantendo o padrão arquitetural **MVC + DAO** e introduzindo uma nova camada dedicada à gestão de conexões e provisionamento do banco (`br.edu.conexao`).

- **Novidades e Refatorações da Versão 10.0.0:**
  - 🗄️ **Nova Camada de Conexão e Provisionamento (`br.edu.conexao`):**
    - `Conexao.java`: Gerencia a conexão JDBC com o servidor MySQL (`jdbc:mysql://localhost:3306/dbAgenda`) utilizando `DriverManager` e o driver `mysql-connector-j`.
    - `InicializadorBanco.java`: Consulta os metadados do MySQL (`INFORMATION_SCHEMA.SCHEMATA` e `INFORMATION_SCHEMA.TABLES`) na inicialização e solicita confirmação ao usuário para criar automaticamente o banco `dbAgenda` (`utf8mb4`) e a tabela `tbContato` caso ainda não existam.
  - 💾 **Refatoração do `ContatoDAO.java` para SQL e JDBC:**
    - Substituição completa da leitura/escrita de `.txt` por comandos SQL parametrizados (`PreparedStatement`) contra a tabela `tbContato` (`id`, `nome`, `cel`, `email`), prevenindo *SQL Injection*.
    - Uso de *Text Blocks* (`"""`) e *try-with-resources* para gerenciamento automático de `Connection`, `PreparedStatement` e `ResultSet`.
  - 🆔 **Identificação por Chave Primária e Busca Híbrida:**
    - Inclusão do atributo `id` (`AUTO_INCREMENT`) na classe de domínio `Contato`.
    - Novo fluxo de localização (`localizarContato()`) na `AgendaView` e no `AgendaController`, permitindo buscar, alterar e excluir contatos tanto pelo **ID exato** (`WHERE id = ?`) quanto por **nome parcial** (`WHERE nome LIKE ?`).
  - ℹ️ **Atualização das Informações do Sistema:**
    - Atualização do método `mostrarSobre()` na `AgendaView` exibindo a versão **V10.0.0**, arquitetura **MVC** e persistência **DAO / JDBC / MySQL**.

---

## 📂 Estrutura de Pacotes (v10.0.0)

```text
src/
└── br/edu/
    ├── conexao/
    │   ├── Conexao.java              # Gerenciamento de conexões JDBC com o MySQL
    │   └── InicializadorBanco.java   # Verificação e criação automática do banco dbAgenda e tabela tbContato
    ├── controle/
    │   └── AgendaController.java     # Camada Controller (intermediação View <-> DAO)
    ├── dao/
    │   └── ContatoDAO.java           # Camada DAO (operações SQL CRUD via PreparedStatement)
    ├── modelo/
    │   └── Contato.java              # Camada Model (entidade de domínio com id, nome, celular, email)
    ├── principal/
    │   └── Principal.java            # Ponto de entrada, provisionamento do banco e injeção de dependências
    └── visao/
        └── AgendaView.java           # Camada View (menus, leituras e interações no console)