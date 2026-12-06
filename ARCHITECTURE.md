# DroidMaster architecture

## Android application: MVVM

Compose views render state and send user actions to lifecycle scoped ViewModels.
The ViewModels expose immutable `StateFlow` state, coordinate use cases and
repositories, and use `viewModelScope` for work tied to the Activity lifecycle.
Room and DataStore remain behind the storage layer.

```mermaid
flowchart LR
    View[Compose Views] -->|actions| VM[ChatViewModel / ConversationViewModel]
    VM --> Repo[ConversationRepository]
    Repo --> Room[(Room)]
    VM --> Assistant[ChatAssistant]
    Assistant --> Gemini[Gemini API]
    VM --> Store[Room / DataStore repositories]
```

Chat, conversation, appearance, and API key settings state are implemented in
`app/src/main/java/presentation/viewmodel`. `MainActivity` obtains these
ViewModels through `ViewModelProvider` and a manual factory. Sharing operations
are a stateless `ShareConversationUseCase` in `domain/usecase`. The old chat and
conversation controller type names remain as compatibility aliases for tests.

The main Compose views keep their existing layout and call the matching
ViewModel for screen state and actions. Short-lived UI state, such as settings
form fields and the partial streamed message shown during recomposition, stays
in Compose; chat and API-key operations use their existing ViewModels and
stores.

## Ktor backend: MVC

The backend is a separate Gradle module. Ktor routes in `backend/.../http` are
the controllers, `backend/.../service` contains account use cases, the model
contains account/domain types, and `backend/.../storage` contains repository
contracts and PostgreSQL/JDBI persistence.

```mermaid
flowchart LR
    Client[Android client] --> Routes[Ktor routes / controllers]
    Routes --> Service[UserService]
    Service --> Repo[UserRepository]
    Repo --> DB[(PostgreSQL)]
```

The server stores account credentials only. Gemini API keys and their recovery
phrases remain on the device. Run the server with `DATABASE_URL`,
`DATABASE_USER`, `DATABASE_PASSWORD`, and `JWT_SECRET` configured. The CI
workflow checks the backend module with `:backend:check`.

## Migration note

The main Android flows now use ViewModels/StateFlow, settings operations use
ViewModels, and sharing is a use case. Short lived presentation details such as
the currently open drawer or text being edited remain in Compose state. The
account MVC code lives in the backend module. Compatibility aliases are kept in
the test source set until the existing controller-based tests are renamed.
