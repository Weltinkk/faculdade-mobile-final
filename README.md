# Mobile Parcial: ficha de treino em Jetpack Compose

Aplicativo Android para acompanhar uma ficha de treino. A tela inicial lista os exercícios, com busca por nome e filtro por grupo muscular. Ao tocar em um exercício, o app abre o detalhe, onde você marca cada série concluída. A tela de resumo mostra quantas séries e exercícios já foram feitos e permite finalizar o treino, o que zera o progresso.

Toda a interface é feita em Jetpack Compose, dentro de uma única `Activity`, e a navegação usa o Navigation 3. Os exercícios são dados simulados: um JSON escrito no próprio código (`data/MockData.kt`), carregado de forma assíncrona. O app não acessa internet, API nem banco de dados.

## Versões usadas

| Ferramenta | Versão | Onde está definida |
|---|---|---|
| Android Gradle Plugin (AGP) | 9.3.3 | `gradle/libs.versions.toml` |
| Gradle | 9.5.0 | `gradle/wrapper/gradle-wrapper.properties` (baixado pelo wrapper) |
| JDK do Gradle | 25 | `gradle/gradle-daemon-jvm.properties` (baixado automaticamente se faltar) |
| Kotlin (plugins Compose e Serialization) | 2.5.0 | `gradle/libs.versions.toml` |
| Compose BOM | 2026.09.00 (Compose UI 1.12.1, Material 3 1.4.0) | `gradle/libs.versions.toml` |
| `compileSdk` / `targetSdk` | 37 | `app/build.gradle.kts` |
| `minSdk` | 24 (Android 7.0) | `app/build.gradle.kts` |

O Compose BOM ficou em 2026.09.00 de propósito. As versões seguintes trazem o Compose 1.13, que exige `compileSdk` 37.1 e, com isso, outra plataforma do SDK e uma versão mais nova do Android Studio.

## Pré-requisitos

1. Android Studio Quail 2 (2026.1.2) ou mais recente. É a primeira versão compatível com o AGP 9.3, segundo a tabela de compatibilidade em developer.android.com/build/releases/about-agp. O projeto foi testado no Android Studio 2026.2.3.
2. Android SDK Platform 37 instalado. No Android Studio: Settings > Languages & Frameworks > Android SDK > aba SDK Platforms > marcar "Android 37.0" > Apply.
3. Um emulador ou aparelho com Android 7.0 (API 24) ou mais recente. O projeto foi testado num emulador com API 37 (Medium Phone).
4. Internet no primeiro sync, para baixar o Gradle, o JDK 25 e as dependências. Depois disso o app roda sem internet.

Não é preciso instalar o JDK 25 à mão. O Android Studio lê o `gradle/gradle-daemon-jvm.properties` e baixa esse JDK sozinho se ele não estiver na máquina.

## Configuração local

Nenhuma. O app não usa chave de API, senha, `secrets.properties` nem `.env`. Mesmo assim, `secrets.properties`, `*.jks` e `*.keystore` estão no `.gitignore` para que credenciais nunca entrem no repositório. O app também não grava nada no Logcat.

## Como rodar pelo Android Studio

1. Clone o repositório:
   ```bash
   git clone https://github.com/Weltinkk/faculdade-mobile-parcial.git
   ```
   A versão final fica na branch padrão, `master`, então não é preciso trocar de branch. Se a primeira tela do app for uma lista sem campo de busca e sem os filtros por grupo muscular, o projeto está na versão da parcial (XML); veja a tabela "Se algo der errado".
2. No Android Studio, use File > Open e escolha a pasta `faculdade-mobile-parcial`. Se aparecer a pergunta "Trust and Open Project?", escolha Trust Project.
3. Espere o Gradle sync terminar. Na primeira vez ele baixa tudo e pode levar alguns minutos. O andamento aparece na barra inferior.
4. Na barra superior, escolha um emulador ou aparelho. Para criar um emulador: Tools > Device Manager > Create Virtual Device, escolha um telefone e uma imagem do sistema com API 24 ou mais recente.
5. Confira se a configuração de execução selecionada é `app` e clique em Run (o triângulo verde) ou use Shift+F10 (Ctrl+R no macOS).

O app instala com o nome "Mobile Parcial" e abre na tela "Meu treino".

## Como rodar pela linha de comando

Pela linha de comando, o Gradle precisa saber onde está o Android SDK. O Android Studio cria o arquivo `local.properties` com esse caminho na primeira abertura, mas esse arquivo não fica no repositório. Se você não abriu o projeto no Android Studio, defina a variável `ANDROID_HOME`:

```bash
# macOS (caminho padrão do SDK instalado pelo Android Studio)
export ANDROID_HOME="$HOME/Library/Android/sdk"

# Linux
export ANDROID_HOME="$HOME/Android/Sdk"
```

No Windows, o caminho padrão é `%LOCALAPPDATA%\Android\Sdk`. Use `gradlew.bat` no lugar de `./gradlew`.

O comando `./gradlew` precisa de um Java 17 ou mais recente no `PATH` para iniciar. O Gradle usa esse Java só para começar e baixa o JDK 25 para fazer o build.

Com um emulador aberto ou um aparelho conectado:

```bash
./gradlew assembleDebug    # compila e gera app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug     # instala o app no emulador ou aparelho conectado
./gradlew test             # roda os testes unitários
```

Depois do `installDebug`, abra o app "Mobile Parcial" no emulador ou rode:

```bash
adb shell am start -n com.unaerp.mobileparcial/.MainActivity
```

## Se algo der errado

| Problema | O que fazer |
|---|---|
| Sync ou build falha dizendo que a plataforma Android 37 não está instalada | Instale o Android SDK Platform 37 (pré-requisito 2). Se o erro trouxer um link de instalação, ele faz o mesmo. |
| O Android Studio avisa que a versão do Android Gradle plugin (9.3.3) é incompatível | Atualize o Android Studio para Quail 2 (2026.1.2) ou mais recente. |
| "SDK location not found" pela linha de comando | Defina `ANDROID_HOME` como mostrado acima, ou abra o projeto uma vez no Android Studio. |
| Sync falha ao baixar o JDK, o Gradle ou alguma dependência | Confira a internet e rode o sync de novo em File > Sync Project with Gradle Files. |
| O app abre sem campo de busca e sem filtros | O projeto não está na versão final. Rode `git checkout master` e `git pull`, e faça o sync de novo. |

## Como usar o app

Na tela "Meu treino", você busca pelo nome ou toca nos chips de grupo muscular (Todos, Peito, Costas, Pernas, Ombros, Abdômen) para filtrar. Uma busca sem resultado mostra a mensagem "Nenhum exercício encontrado.". O botão "Ver resumo do treino" abre o resumo.

Na barra superior há dois ícones. O triângulo de alerta simula uma falha no carregamento, para mostrar a tela de erro com o botão "Tentar novamente". A seta circular carrega a lista de novo. Em todos os carregamentos aparece um indicador de progresso por pouco mais de um segundo, porque o repositório imita o tempo de uma chamada de rede.

No detalhe do exercício, cada toque em "Concluir série" soma uma série. Quando todas terminam, o botão muda para "Exercício concluído" e aparece "Ver resumo do treino". O progresso continua salvo ao voltar para a lista e ao girar a tela.

O resumo mostra as séries feitas por exercício, o total e a porcentagem. Se nenhuma série foi concluída, ele mostra uma mensagem avisando. "Finalizar treino" pede confirmação, zera o progresso e volta para a lista.

## Onde está cada requisito da avaliação final

| Requisito | Onde está no código |
|---|---|
| Três telas conectadas, sem layouts XML | `ui/lista/ListaScreen.kt`, `ui/detalhe/DetalheScreen.kt` e `ui/resumo/ResumoScreen.kt`. O projeto não tem a pasta `res/layout`. |
| `LazyColumn` e `LazyRow` | `LazyColumn` na lista de exercícios e no resumo; `LazyRow` nos chips de grupo muscular (`ListaScreen.kt`). |
| `ViewModel` | `ListaViewModel`, `DetalheViewModel` e `ResumoViewModel`. Cada um expõe um `StateFlow` com o estado da tela e recebe as ações do usuário. |
| Operação assíncrona com coroutines | `data/ExercicioRepository.kt`: funções `suspend` com `withContext(Dispatchers.Default)` e `delay`, chamadas dentro de `viewModelScope.launch`. |
| Feedback para cada estado | `ListaUiState`, `DetalheUiState` e `ResumoUiState` (carregando, sucesso, vazio e erro), desenhados pelos componentes em `ui/componentes/`. |
| Navigation 3 em uma única `Activity` | `MainActivity.kt` chama `AppNavigation()` (`navigation/AppNavigation.kt`), que usa `NavDisplay` e `rememberNavBackStack`. As rotas ficam em `navigation/Rotas.kt`. |
| Valores opcionais | `model/Exercicio.kt` tem `cargaKg: Double?`, `observacao: String?` e `tempoDescansoSeg: Int?`. `buscarPorId` devolve `Exercicio?`. A tela trata os nulos com `?.let` e `?:`. |
| `kotlinx.serialization` | `ExercicioRepository` converte o JSON de `MockData.kt` com `Json.decodeFromString<List<Exercicio>>`. As rotas de navegação são `@Serializable`, e o Navigation 3 usa isso para salvar a pilha de telas. |
| Dados sensíveis fora do repositório e dos logs | O app não tem credenciais e não usa `Log`. |

Todos os caminhos acima são relativos a `app/src/main/java/com/unaerp/mobileparcial/`.

## Estrutura do código

```
app/src/main/java/com/unaerp/mobileparcial
├── MainActivity.kt        única Activity do app
├── data/                  MockData (JSON), ExercicioRepository, ProgressoTreino
├── model/                 Exercicio, GrupoMuscular
├── navigation/            Rotas (NavKey) e AppNavigation (NavDisplay)
└── ui/
    ├── Carga.kt           resultado da carga assíncrona, usado pelos ViewModels
    ├── componentes/       estados de carregando, erro e vazio, InfoCard, IconeGrupo
    ├── theme/             cores e tema Material 3
    ├── lista/             tela, ViewModel e estado da lista
    ├── detalhe/           tela, ViewModel e estado do detalhe
    └── resumo/            tela, ViewModel e estado do resumo
```

Os testes unitários ficam em `app/src/test/java/com/unaerp/mobileparcial/`. Eles conferem a leitura do JSON, os campos opcionais nulos, a busca por id inexistente, o erro simulado e a formatação da carga.

## Bibliotecas

Todas as versões estão em `gradle/libs.versions.toml`.

| Biblioteca | Versão | Uso no projeto |
|---|---|---|
| `androidx.core:core-ktx` | 1.19.1 | Extensões Kotlin do Android. |
| `androidx.activity:activity-compose` | 1.13.0 | `ComponentActivity`, `setContent` e `enableEdgeToEdge` na `MainActivity`. |
| `androidx.compose:compose-bom` | 2026.09.00 | Define as versões das bibliotecas do Compose listadas abaixo. |
| `androidx.compose.ui:ui`, `ui-graphics`, `ui-tooling-preview` | pelo BOM (1.12.1) | Base do Compose e `@Preview`. |
| `androidx.compose.material3:material3` | pelo BOM (1.4.0) | Scaffold, TopAppBar, Card, FilterChip, botões e diálogo. |
| `androidx.compose.material:material-icons-core` | pelo BOM (1.7.8) | Ícones de voltar, busca, alerta, recarregar e concluído. |
| `androidx.lifecycle:lifecycle-viewmodel-compose` | 2.11.1 | `viewModel()` dentro dos composables. |
| `androidx.lifecycle:lifecycle-runtime-compose` | 2.11.1 | `collectAsStateWithLifecycle()`. |
| `androidx.lifecycle:lifecycle-viewmodel-navigation3` | 2.11.1 | Um `ViewModel` próprio para cada tela da pilha do Navigation 3. |
| `androidx.navigation3:navigation3-runtime` e `navigation3-ui` | 1.2.2 | `NavKey`, `rememberNavBackStack` e `NavDisplay`. |
| `org.jetbrains.kotlinx:kotlinx-serialization-json` | 1.13.0 | Leitura do JSON de exercícios. |
| `org.jetbrains.kotlinx:kotlinx-coroutines-android` | 1.11.0 | Coroutines. |

Só no build de debug entra o `androidx.compose.ui:ui-tooling`, que mostra os previews no Android Studio. Os testes unitários usam `junit` 4.13.2 e `kotlinx-coroutines-test` 1.11.0. O teste instrumentado de exemplo usa `androidx.test.ext:junit` 1.3.0 e `espresso-core` 3.7.0.

Plugins do Gradle: `com.android.application` 9.3.3, `org.jetbrains.kotlin.plugin.compose` 2.5.0 e `org.jetbrains.kotlin.plugin.serialization` 2.5.0. O AGP 9 já traz o Kotlin embutido, por isso o projeto não declara o plugin `org.jetbrains.kotlin.android`.

## Versão da avaliação parcial

A versão em Android Views (layouts XML e navegação com `Intent`) está no histórico do repositório, no commit `0dd188f`. Para ver essa versão, rode `git checkout 0dd188f`. Para voltar à versão final, rode `git checkout master`.
