[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/AR7CADm8)
[![Open in Codespaces](https://classroom.github.com/assets/launch-codespace-2972f46106e565e64193e422d61a12cf1da4916b45550586e14ef0a7c637dd04.svg)](https://classroom.github.com/open-in-codespaces?assignment_repo_id=22153440)
# Proposta de aplicativo

## Equipe
* **Nome do Aluno(a) 1:** Matheus Conrado Pires - 536536
* **Nome do Aluno(a) 2:** Jorge Eduardo Silva Sousa - 542051

---

## Título do Projeto
**GameTracker**

## Descrição do Projeto
O **GameTracker** é um aplicativo Android nativo desenvolvido para ajudar jogadores a organizarem sua coleção de jogos e combaterem a desorganização do "backlog". Ele resolve o problema comum de esquecer quais jogos foram comprados mas nunca iniciados, ou perder o controle de quais títulos estão em andamento.

O público-alvo são jogadores que utilizam múltiplas plataformas e desejam centralizar seu progresso em um único lugar. Através do aplicativo, o usuário pode buscar informações atualizadas de jogos (usando a API do RAWG.io), adicionar títulos à sua biblioteca pessoal e categorizá-los conforme o momento atual (jogando, zerado, na fila).

---

## Funcionalidades Principais

- [ ] **Busca de Jogos (API):** Integração com a API do RAWG para pesquisar jogos por nome e visualizar capa, título e plataformas.
- [ ] **Minha Biblioteca (Room):** Persistência de dados local para salvar jogos favoritos e acessá-los mesmo offline.
- [ ] **Gerenciamento de Status:** Opção para categorizar jogos em "Backlog", "Jogando", "Zerado" ou "Abandonado".
- [ ] **Listagem e Filtros:** Visualização em lista com barra de pesquisa interna e filtros dinâmicos (ex: mostrar apenas jogos "Em andamento").

---


## 🛠 Tecnologias e Bibliotecas Utilizadas

O projeto foi desenvolvido nativamente para Android, seguindo os padrões modernos de desenvolvimento do Google e adotando a arquitetura **MVVM (Model-View-ViewModel)** com separação em camadas (Clean Architecture).

**Linguagem e UI:**
* **[Kotlin](https://kotlinlang.org/):** Linguagem de programação principal.
* **[Jetpack Compose](https://developer.android.com/jetpack/compose):** Toolkit moderno e declarativo para construção de interfaces nativas.
* **[Material Design 3](https://m3.material.io/):** Padrão de design utilizado para os componentes visuais, suporte a temas (Claro/Escuro) e tipografia.

**Arquitetura e Assincronismo:**
* **[Coroutines & Flow](https://kotlinlang.org/docs/coroutines-overview.html):** Para gerenciamento eficiente de tarefas em background (assíncronas) e fluxos de dados reativos.
* **[Koin](https://insert-koin.io/):** Framework leve para Injeção de Dependência (DI), facilitando o desacoplamento entre as classes.
* **[ViewModel & StateFlow](https://developer.android.com/topic/libraries/architecture/viewmodel):** Para gerenciamento e preservação do estado da interface do usuário.

**Camada de Dados (Rede e Persistência):**
* **[Retrofit](https://square.github.io/retrofit/):** Cliente HTTP type-safe utilizado para integrar e consumir a API externa.
* **[GSON](https://github.com/google/gson):** Biblioteca para serialização e desserialização dos dados JSON fornecidos pela API.
* **[Room](https://developer.android.com/training/data-storage/room):** Abstração sobre o SQLite utilizada para o armazenamento e persistência local (Offline-first) da biblioteca de jogos do usuário.

**Outras Bibliotecas:**
* **[Navigation Compose](https://developer.android.com/jetpack/compose/navigation):** Para navegação e transição segura entre as telas do aplicativo.
* **[Coil](https://coil-kt.github.io/coil/):** Biblioteca rápida e leve para carregamento de imagens (capas dos jogos) via rede.
* **[RAWG Video Games Database API](https://rawg.io/apidocs):** API pública utilizada para alimentar o catálogo de descobertas e buscas.