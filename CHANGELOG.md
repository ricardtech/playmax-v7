# Changelog

Todas as mudanças notáveis neste projeto serão documentadas neste arquivo, seguindo o padrão [Keep a Changelog](https://keepachangelog.com/pt-BR/1.0.0/).

## [7.0.9] - 10/12/2026

### Corrigido
- **Foco direto nos canais sem teclado inicial e último canal assistido (`LiveChannelsActivity`)**:
  - Removida a abertura automática do teclado ao focar `etSearch` (`setShowSoftInputOnFocus(false)` + abertura somente no clique/OK).
  - Adicionado helper `focusLastOrFirstChannel(channels)` e corrigida a comparação `streamId.intValue() == i` na retomada de `loadCategories` (`label == 1`), além de refocar no `onResume()` após `restoreLastWatchedState()`: na primeira abertura (`lastStreamId == 0`) o foco vai direto para o primeiro canal da lista, e nas próximas aberturas/retornos permanece selecionado no último canal assistido.

### Alterado
- Versão incrementada para `7.0.9` (`versionCode = 70009`) em `app/build.gradle.kts`, `DeviceMetadataHelper.java`, `HeartbeatManager.java`, `AptabaseClient.java`, `values*/strings.xml` e `BuildConfigFlavorTest.kt` (`versionIs709WithCode70009`).

### 📊 Métricas de Código
- **Total**: **62.848 linhas** de código em **1.150 arquivos-fonte** (`970` `.xml` · `25.300` linhas · `176` `.java` · `37.383` linhas · `3` `.kts` · `138` linhas · `1` `.kt` · `27` linhas).

---

## [7.0.8] - 08/12/2026

### Adicionado
- **Suporte nativo a IPv6 (`AAAA`) com fallback IPv4 (`A`) no DNS (`CustomDnsResolver` & `CustomOkHttpDns`)**:
  - Adicionados `hasGlobalIpv6()`, `resolveDoHRecord(Context, host, recordType)`, `resolveAll(Context, host)` e `prioritizeIpv6(addresses, preferIpv6)` em `CustomDnsResolver.java` com cache separado `IPV6_CACHE`.
  - Quando o aparelho possui conectividade IPv6 global, `CustomOkHttpDns.lookup()` retorna endereços **`AAAA` (IPv6) primeiro** seguidos de **`A` (IPv4)** como fallback imediato para o `OkHttp`.
- **Resolução completa de nomes comerciais de dispositivos (`AptabaseClient.getDeviceName`)**:
  - Expandida a tabela para identificar nomes comerciais de celulares, tablets, SmartTVs e TV Boxes de todas as principais marcas: **Samsung** (`SM-A*`, `SM-S*`, `SM-G*`, `SM-M*`, `SM-F*`, `SM-X*`/`SM-T*`), **Motorola** (`Moto G/E/One`, `Edge`, `Razr`, `ThinkPhone` e códigos `XT*`), **Xiaomi / Redmi / POCO** (códigos `21xx–24xx` + `Pad`), **LG** (`LM-K*`, `LM-G*`, `OLED`/`QNED`/`NanoCell`), **Realme / OPPO / Google Pixel / Asus / Infinix / Tecno / Honor / Huawei / Nokia / OnePlus / Apple**, além de **SmartTVs** (TCL, Philco, Britânia, Philips, Hisense, AOC, Semp, Toshiba, Aiwa, JVC, Qilive/Nagata, Expressluck) e **TV Boxes/Dongles** (Fire TV, Mi Box/Stick, Chromecast, Mecool, HTV, BTV, Aquário, Intelbras IZY Play, Elsys Smarty, MXQ/TX/X96/H96/T95/A95X/HK1/Tanix/Beelink).

### Corrigido
- **Heartbeat em segundo plano e limpeza de `now_playing` (`WebPlayerApplication`, `LivePlayerActivity`, `VodPlayerActivity`)**:
  - Adicionado `ActivityLifecycleCallbacks` em `WebPlayerApplication` para chamar `HeartbeatManager.setNowPlaying("", app)` + `HeartbeatManager.stop()` quando todas as telas vão para segundo plano (ignorando rotações `isChangingConfigurations()`), e retomar `HeartbeatManager.start(app)` ao voltar ao primeiro plano.
  - Garantido `PlayerHeartbeatHelper.stopPlaying(this)` no `onPause()` (fora de PiP) e `onStop()` de `LivePlayerActivity` e `VodPlayerActivity`, evitando que o Painel Unificado continue exibindo "assistindo" após fechar ou minimizar o player.

### Alterado
- Versão incrementada para `7.0.8` (`versionCode = 70008`) em `app/build.gradle.kts`, `DeviceMetadataHelper.java`, `HeartbeatManager.java`, `AptabaseClient.java`, `values*/strings.xml` e `BuildConfigFlavorTest.kt` (`versionIs708WithCode70008`).

### 📊 Métricas de Código
- **Total**: **62.855 linhas** de código em **1.150 arquivos-fonte** (`970` `.xml` · `25.300` linhas · `176` `.java` · `37.390` linhas · `3` `.kts` · `138` linhas · `1` `.kt` · `27` linhas).

---

## [7.0.7] - 07/12/2026

### Corrigido
- **Avanço automático em séries com episódios repetidos ou com erro (`VodPlayerActivity`)**:
  - Corrigida a resolução de índice em `playEpisode(...)` para priorizar referência/URL além de `(seasonNumber, episodeNumber)`, evitando travar no primeiro item duplicado da lista.
  - Adicionados `isDuplicateEpisode(...)` e `findNextNonDuplicateEpisodeIndex()` em `playNextEpisode()` para pular automaticamente entradas duplicadas (mesma URL, mesmo `(seasonNumber, episodeNumber)` ou título equivalente) e corrigido o loop de atualização do `VodEpisodeAdapter`.
  - Em `onPlayerError(...)`, caso falhe após `DnsFallbackManager.tryFailoverPlayer(...)`, o player agora avança automaticamente para o próximo episódio não repetido (até 3 erros consecutivos, resetado em `STATE_READY`).
- **Sessão única e debounce na telemetria (`AptabaseClient`)**:
  - `getSessionId()` passou a gerar e reutilizar um UUID único por abertura do app (mantendo o usuário em `props["Usuário"]`), evitando o acúmulo de centenas/milhares de eventos históricos na mesma linha do tempo.
  - Adicionado debounce de 60 segundos (`shouldSkipDuplicatePlay`) em `trackChannelPlay` e `trackVodPlay` para evitar disparos duplicados em reconexões imediatas.

### Alterado
- Versão incrementada para `7.0.7` (`versionCode = 70007`) em `app/build.gradle.kts`, `DeviceMetadataHelper.java`, `HeartbeatManager.java`, `AptabaseClient.java`, todos os `strings.xml` e `BuildConfigFlavorTest.kt` (`versionIs707WithCode70007`).

### 📊 Métricas de Código
- **Total**: **62.623 linhas** de código em **1.150 arquivos-fonte** (`970` `.xml` · `25.300` linhas · `176` `.java` · `37.158` linhas · `3` `.kts` · `138` linhas · `1` `.kt` · `27` linhas).

---

## [7.0.6] - 05/12/2026

### Corrigido
- **Nome comercial do dispositivo no Aptabase**: `AptabaseClient.getDeviceName()` agora reconhece tablets que reportam `Build.MANUFACTURER`/`Build.MODEL` como `A9+` e devolve **`Rikkai A9+`** (nome comercial), em vez do modelo cru `A9+`. Alinhado ao resolvedor do Painel Unificado (`deviceResolver.ts`).

### Alterado
- Versão incrementada para `7.0.6` (`versionCode = 70006`) em `app/build.gradle.kts`, `DeviceMetadataHelper.java`, `HeartbeatManager.java`, `AptabaseClient.java`, todos os `strings.xml` e **`app/src/test/java/com/ricardtech/playmax/BuildConfigFlavorTest.kt`** (teste `versionIs706WithCode70006`). ⚠️ **Não esquecer este teste** — ele falha o `testMobileDebugUnitTest` se ficar com a versão antiga.

### 📊 Métricas de Código
- **Total**: **62.447 linhas** de código em **1.150 arquivos-fonte** (`970` `.xml` · `25.282` linhas · `176` `.java` · `37.000` linhas · `3` `.kts` · `138` linhas · `1` `.kt` · `27` linhas).

---

## [7.0.5] - 03/12/2026

### Alterado
- Versão incrementada para `7.0.5` (`versionCode = 70005`) em `app/build.gradle.kts`, `strings.xml`, `DeviceMetadataHelper.java`, `HeartbeatManager.java`, `AptabaseClient.java` e `BuildConfigFlavorTest.kt`.

### Removido / Corrigido
- **Player em segundo plano na grade de canais (`LiveChannelsActivity.playInBackground` / `startBgPlayback`)**: removida a reprodução automática de vídeo atrás da lista de canais (`playerViewBg` e `progressPlayer` mantidos em `View.GONE`, fundo preto limpo), evitando alocação dupla de decoder MediaCodec/OOM/crash e reinicialização em SmartTVs/TV Boxes de 1 GB RAM. O canal agora só é aberto ao ser selecionado (`LivePlayerActivity`).

### 📊 Métricas de Código
- **Total**: **62.437 linhas** de código em **1.150 arquivos-fonte** (`970` `.xml` · `176` `.java` · `3` `.kts` · `1` `.kt`).

## [7.0.4] - 03/12/2026

### Alterado
- **Qualidade padrão `FHD` global (`ChannelGroupPrefs.getPreferredQuality`)**: alterado o padrão inicial para `"FHD"` tanto no flavor `tv` (SmartTV) quanto no flavor `mobile`.
- **EPG opcional e desativado por padrão (`ChannelGroupPrefs.isEpgEnabled` / `SettingsHelper` / `LiveChannelsActivity` / `LivePlayerActivity`)**:
  - EPG desativado por padrão para preservar memória e fluidez em SmartTVs/TV Boxes `< 1 GB` RAM; quando ativado, usa apenas `getShortEpg` leve (sem download automático de `xmltv.php`).
  - Adicionado toggle *Guia de Programação (EPG)* em *Configurações → Player* com diálogo de aviso sobre hardware antigo (`< 1 GB` RAM) ao ativar.
  - Exibição de mensagem amigável (*"Este servidor não disponibiliza guia de programação (EPG)."*) quando ativado e indisponível no servidor, sem gerar erro técnico no Aptabase.
- Versão incrementada para `7.0.4` (`versionCode = 70004`) em `app/build.gradle.kts`, `strings.xml`, `DeviceMetadataHelper.java`, `HeartbeatManager.java`, `AptabaseClient.java` e `BuildConfigFlavorTest.kt`.

### Corrigido
- **Elenco TMDB em Filmes e Séries (`VodDetailsActivity` & `EpisodeActivity`)**: corrigido o bug de máquina de estados (`jadx`) em `loadCastFromTmdb` onde `label == 1` caía direto no bloco de detalhes com `movieDetails$default`/`tvShowDetails$default` nulos, impedindo a exibição dos cards de atores e da filmografia cruzada. Também adicionada limpeza de tags `[L]`/`[4K]`/`(ano)` na busca TMDB.
- **Cancelamento de coroutine na Home (`HomeActivity.loadContent`)**: ignorada `CancellationException` no bloco `catch` ao sair da tela antes do término do carregamento, evitando Toast de erro e falso positivo `"Job was cancelled"` no Aptabase.

### 📊 Métricas de Código
- **Total**: **62.488 linhas** de código em **1.150 arquivos-fonte** (`970` `.xml` · `176` `.java` · `3` `.kts` · `1` `.kt`).

## [7.0.3] - 03/12/2026

### Adicionado
- **Busca cruzada inteligente na filmografia de atores (`CatalogCrossSearchHelper`)**: ao clicar em um ator do elenco em `VodDetailsActivity` (Filmes) ou `EpisodeActivity` (Séries), a lista do TMDB é filtrada em memória contra `IptvRepository.cachedVodStreams` e `IptvRepository.cachedSeries` com normalização de títulos (remoção de acentos, anos, tags `[4K]`/`[L]`/`DUBLADO`), exibindo apenas os títulos disponíveis no catálogo (máx. 10 na SmartTV e 15 no Mobile) e abrindo diretamente a tela de detalhes ao clicar no card (`ActorMovieAdapter`).

### Alterado
- **Qualidade padrão na SmartTV (`ChannelGroupPrefs.getPreferredQuality`)**: alterado o padrão inicial de `"HD"` para `"FHD"` no flavor `tv` (`BuildConfig.IS_TV == true`), mantendo `"HD"` como padrão no flavor `mobile`.
- Versão incrementada para `7.0.3` (`versionCode = 70003`) em `app/build.gradle.kts`, `strings.xml`, `DeviceMetadataHelper.java`, `HeartbeatManager.java`, `AptabaseClient.java` e `BuildConfigFlavorTest.kt`.

### 📊 Métricas de Código
- **Total**: **62.459 linhas** de código em **1.150 arquivos-fonte** (`970` `.xml` · `176` `.java` · `3` `.kts` · `1` `.kt`).

## [7.0.2] - 03/12/2026

### Alterado
- Versão incrementada para `7.0.2` (`versionCode = 70002`) em `app/build.gradle.kts`, `strings.xml`, `DeviceMetadataHelper.java`, `HeartbeatManager.java`, `AptabaseClient.java` e `BuildConfigFlavorTest.kt`.

### Corrigido
- **`NullPointerException` em `UserProfile.copy()` na troca de perfil e startup (`ProfileSelectorActivity` & `SplashActivity`)**: substituídas 3 chamadas descompiladas pelo `jadx` que passavam `null` via bitmask `(365 & bit) != 0 ? ... : null` para parâmetros non-null (`name`, `id`, `username`, `serverUrl`) por chamadas explícitas aos getters de `UserProfile`, eliminando o erro `Parameter specified as non-null is null: method UserProfile.copy, parameter name` reportado pelo Aptabase.

### 📊 Métricas de Código
- **Total**: **62.234 linhas** de código em **1.149 arquivos-fonte** (`970` `.xml` · `175` `.java` · `3` `.kts` · `1` `.kt`).

## [7.0.1] - 03/12/2026

### Alterado
- Versão incrementada para `7.0.1` (`versionCode = 70001`) em `app/build.gradle.kts`, `strings.xml`, `DeviceMetadataHelper.java`, `HeartbeatManager.java`, `AptabaseClient.java` e `BuildConfigFlavorTest.kt`.

### Corrigido
- **Auto-login no último perfil autenticado (`SplashActivity.ensureSessionFromGuim`)**: corrigido o fluxo da máquina de estados da coroutine quando `label == 2` retoma, evitando o retorno forçado `false` que enviava o usuário sempre para "Quem Assiste?" ao reabrir o app. Agora autentica o último perfil ativo, exibe o status de sincronização (`syncStatusView != null` corrigido) e abre direto na Home.
- **Multiperfil com mesmo usuário em servidores diferentes (`GuimProfileSync` & `ProfileSelectorActivity`)**: chaves `resolved_url_` e `backup_url_` agora usam chave composta `username|serverUrl`, `selectStartupPlaylist` compara `username + serverUrl` do perfil ativo, `ProfileSelectorActivity` salva `setActiveProfileId(...)`, validação de status usa `"Active".equalsIgnoreCase(...)` e `fetchXtreamAuthSync` fornece preview detalhado de resposta inválida.
- **Tela preta após sincronização (`HomeActivity.loadContent`)**: ocultado o `loadingOverlay` bloqueante quando a Home inicia já alimentada pela sincronização da `SplashActivity`.
- **Temporadas e episódios em séries (`EpisodeActivity.initViews`)**: configurados `rvSeasons` e `rvEpisodes` com `LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)` para exibição lado a lado com navegação D-Pad horizontal.
- **Telemetria de Erros no Aptabase (`AptabaseClient.reportException`)**: exposto `reportException(...)` e integrado nos blocos `catch` e status inválidos de `ProfileSelectorActivity`, `SplashActivity` e `HomeActivity` para envio completo à aba *Erros e Falhas* (`/api/v0/error`).

### 📊 Métricas de Código
- **Total**: **62.234 linhas** de código em **1.149 arquivos-fonte** (`970` `.xml` · `175` `.java` · `3` `.kts` · `1` `.kt`).

## [7.0.0] - 02/12/2026

### Adicionado
- Migração integral da aplicação real **v6.2.4** (`17` Activities, `WebPlayerApplication`, repositórios, adaptadores, diálogos, telemetria e módulos nativos `libricard_core.so` / `libstudiolib.so`) para código-fonte puro Java/Kotlin em `/home/alaxricard/Documentos/APK/PlayMax_v7` (**0 arquivos `.smali`**).
- Configuração unificada de **2 Product Flavors** no `app/build.gradle.kts`:
  - `mobile` (`com.ricardtech.playmax`, `app_name = "Play Max"`) → `PlayMax_Mobile_v7.0.0.apk`
  - `tv` (`com.ricardtech.playmaxtv`, `app_name = "Play Max - SmartTV"`) → `PlayMax_SmartTV_v7.0.0.apk`
- Fluxo completo da `6.2.4` preservado: ativação exclusiva por MAC (`LoginActivity` / `GerenciaAppRepository`), seleção de múltiplos perfis com chave composta `username + serverUrl` (`ProfileSelectorActivity` / `ProfileManager`), failover automático DNS1 → DNS2 (`DnsFallbackManager`), DoH customizado (`CustomDnsResolver`), Heartbeat de 15s (`HeartbeatManager`), medidor real de download/upload (`SpeedTestManager` / `UploadSpeedProbe` / `SpeedTestDialog`), seletor de qualidade (`LiveQualityDialog`), PiP (`PipActionsHelper`), EPG XMLTV (`EpgXmltvFallback`), TMDB (`TmdbClient`) e telemetria **Aptabase** (`AptabaseClient`).
- Suíte de testes unitários JUnit (`BuildConfigFlavorTest`) validando `versionName = 7.0.0`, `versionCode = 70000` e `app_name` por flavor (`testMobileDebugUnitTest` e `testTvDebugUnitTest`).
- Infraestrutura de Build Runner dedicado na VPS `srv01br` (`/opt/android-sdk`, OpenJDK 21 Headless, wrapper `android-build` com `nice -n 19 ionice -c 3`) e script de automação pós-descompilação [jadx-android-fix.py](../../.agents/scripts/jadx-android-fix.py).

### Alterado
- Versão atualizada de `6.2.4` (`60204`) para `7.0.0` (`70000`) em `app/build.gradle.kts`, `strings.xml`, `DeviceMetadataHelper.java`, `HeartbeatManager.java` e `AptabaseClient.java`.
- Recursos visuais e splash restaurados exatamente a partir da base `6.2.4` (`PlayMax_Native_v6/build_apk/res/`, incluindo `splash_banner_tv` em `260dp × 146dp`, `ic_launcher.png`, `ic_app_logo.png`) e `banner_tv.png` de `PlayMax_SmartTV_v6/logos_proposta/horizontal/`.
- Ajustes sintáticos em classes descompiladas (`UserProfile`, `ApiClient`, `MacEncoder`, `GerenciaAppRepository`, `SpeedTestManager`, `SpeedTestDialog`, `UploadSpeedProbe`, `LiveQualityDialog`, `CloudSyncManager`, `HomeActivity`, `LiveChannelsActivity`, `VodBrowserActivity`, `SeriesBrowserActivity`, `VodDetailsActivity`, `EpisodeActivity`, `SearchActivity`, `SplashActivity`, `ProfileSelectorActivity`, `ExpiredActivity`, `TmdbClient`, `CachedDnsServer`, `DnsServer`) para compilação estrita em `javac` sem alterar nenhuma regra de negócio.
- Configurado `lint { checkReleaseBuilds = false; abortOnError = false }` em `app/build.gradle.kts` para contornar `ConcurrentModificationException` interna do `lintVital` no AGP `8.8.2` (`TomlUtilities`).
- Ajustado `targetSdk = 34` em `app/build.gradle.kts` para manter paridade com a `6.2.4` e evitar sobreposição forçada de edge-to-edge/câmera frontal do Android 15.

### Corrigido
- Restaurados os métodos omitidos na descompilação `jadx` (`UnsupportedOperationException`): `CustomDnsResolver.resolveDoH(Context, String)`, `EpgXmltvFallback.fetch`, `LiveChannelsActivity.startBgPlayback`, `VodPlayerActivity.onKeyDown`, `AudioTrack.getLanguageDisplayName`, `SubtitleTrack.getLanguageDisplayName`, `AptabaseClient.getSessionId` e `AptabaseClient.uncaughtException`.
- Corrigida lógica invertida em `GerenciaAppRepository.checkLicense()` (remoção de ramo duplicado que forçava `isActive = false` mesmo com `mac_registered = true`), `getDnsList()` e 5 checagens invertidas (`== null`) em `SplashActivity.java`.
- Corrigida máquina de estados das coroutines (`invokeSuspend`) em `HomeActivity.java`, `SearchActivity.java`, `VodBrowserActivity.java` e `SeriesBrowserActivity.java` para eliminar `ClassCastException: LiveStream cannot be cast to SeriesItem`.
- Adicionadas regras de preservação R8/Gson/Kotlin em `app/proguard-rules.pro` (`android.enableR8.fullMode=false` em `gradle.properties`).

### Removido
- Eliminados 100% dos arquivos `.smali` e artefatos redundantes de descompilação (`res/values/public.xml`, 40 drawables `$*`, `avd_*`/`m3_avd_*`/`mtrl_*`, 1.279 `<attr>` e 1.282 `<style>` de bibliotecas, layouts de terceiros e `app_name` estático em `values*/strings.xml`).

### 📊 Métricas de Código
- **Total**: **62.191 linhas** de código em **1.149 arquivos-fonte** (`970` `.xml` · `175` `.java` · `3` `.kts` · `1` `.kt`).
