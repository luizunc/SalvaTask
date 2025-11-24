# SalvaTask 📱

Aplicativo de gerenciamento de tarefas desenvolvido em Android nativo com Kotlin.

## 📁 Estrutura do Projeto

```
app/src/main/java/com/salva/salvatask/
│
├── core/                    # Código central e reutilizável
│   ├── api/                 # Clientes de API, serviços HTTP
│   │   └── ApiClient.kt
│   │
│   ├── components/           # Componentes reutilizáveis
│   │   ├── CustomButton.kt
│   │   └── CustomCard.kt
│   │
│   ├── model/                # Modelos de dados
│   │   ├── BaseModel.kt
│   │   ├── Tarefa.kt
│   │   ├── Usuario.kt
│   │   └── Mensagem.kt
│   │
│   ├── navigation/           # Gerenciamento de navegação
│   │   └── NavigationManager.kt
│   │
│   ├── services/             # Serviços (auth, storage, analytics)
│   │   └── StorageService.kt
│   │
│   └── utils/              # Utilitários, helpers, constantes
│       ├── Constants.kt
│       ├── DateFormatter.kt
│       └── Validators.kt
│
├── data/                     # Camada de dados
│   ├── repository/           # Repositórios
│   │   └── AutenticacaoRepository.kt
│   └── SupabaseConfig.kt     # Configuração do Supabase
│
├── feature/                  # Features/Módulos da aplicação
│   ├── homepage/             # Tela inicial
│   │   └── HomeFragment.kt
│   │
│   ├── login/                # Autenticação
│   │   └── TelaLoginActivity.kt
│   │
│   ├── registro/             # Registro de usuário
│   │   └── TelaRegistroActivity.kt
│   │
│   ├── tarefas/              # Gerenciamento de tarefas
│   │   ├── TarefasFragment.kt
│   │   ├── CriarTarefaActivity.kt
│   │   ├── TarefaAdapter.kt
│   │   └── TarefaItem.kt
│   │
│   ├── inbox/                # Mensagens
│   │   ├── InboxFragment.kt
│   │   ├── MensagemAdapter.kt
│   │   └── MensagemItem.kt
│   │
│   └── perfil/               # Perfil do usuário
│       └── PerfilFragment.kt
│
└── MainActivity.kt           # Activity principal

```

## 🏗️ Arquitetura

### Core
- **api/**: Clientes HTTP, interceptors, configurações de API
- **components/**: Componentes UI reutilizáveis
- **model/**: Modelos de dados e entidades
- **navigation/**: Gerenciamento centralizado de navegação
- **services/**: Serviços de integração (auth, storage, analytics)
- **utils/**: Funções utilitárias, formatação, validações

### Features
Cada feature contém:
- Activities/Fragments
- Adapters (se necessário)
- ViewModels (se necessário)
- Layouts específicos

### Data
- Repositórios para acesso a dados
- Configurações de serviços externos (Supabase)

## 🛠️ Tecnologias

- **Kotlin**: Linguagem principal
- **Android Jetpack**: Componentes modernos do Android
- **Material Design**: Componentes de UI
- **Supabase**: Backend e autenticação
- **Coroutines**: Programação assíncrona

## 📦 Dependências Principais

- Material Components
- AndroidX (Core, AppCompat, Fragment, Activity)
- Supabase (Postgrest, GoTrue, Realtime)
- RecyclerView & CardView

## 🚀 Como Executar

1. Clone o repositório
2. Abra no Android Studio
3. Configure as credenciais do Supabase em `SupabaseConfig.kt`
4. Execute o projeto

## 📝 Estrutura Profissional

O projeto segue uma estrutura profissional e modular, adaptada para Android/Kotlin:

### 📂 Core (Código Central)
- **api/**: Cliente centralizado de API (Supabase)
- **components/**: Componentes UI reutilizáveis (CustomButton, CustomCard)
- **model/**: Modelos de dados (Tarefa, Usuario, Mensagem)
- **navigation/**: Gerenciamento centralizado de navegação (NavigationManager)
- **services/**: Serviços (StorageService para SharedPreferences)
- **utils/**: Utilitários (Constants, DateFormatter, Validators)

### 📂 Features (Módulos)
Cada feature é um módulo independente com:
- Activities/Fragments
- Adapters para RecyclerView
- Layouts específicos
- Lógica de negócio isolada

### 📂 Data (Camada de Dados)
- **repository/**: Repositórios para acesso a dados
- **SupabaseConfig.kt**: Configuração do cliente Supabase

## 🎯 Princípios

- ✅ **Clean Architecture**: Separação clara de responsabilidades
- ✅ **Modularidade**: Código organizado por features
- ✅ **Reutilização**: Componentes e utilitários compartilhados
- ✅ **Manutenibilidade**: Estrutura fácil de entender e modificar
- ✅ **Escalabilidade**: Fácil adicionar novas features

