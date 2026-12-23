# Changelog

Todas as mudanças notáveis neste projeto serão documentadas neste arquivo, seguindo o padrão [Keep a Changelog](https://keepachangelog.com/pt-BR/1.0.0/).

## [7.3.1] - 23/12/2026

### Corrigido
- **Nome Comercial Motorola (`AptabaseClient.getDeviceName`)**:
  - Removidos parênteses/hífens na normalização de `Build.MODEL` e corrigida a formatação do fallback (`"Motorola Moto G" + ...`), garantindo que aparelhos como `moto g(60)` sejam exibidos corretamente como **`Motorola Moto G60`**.
- **Rastreamento de Bloqueio CRM / CDN Proxy no Aptabase (`AptabaseClient.trackCdnProxyBlock`, `ApiClient$gerenciaOkHttpClient...`)**:
  - Quando chamadas Xtream (`player_api.php` / `get.php`) recebem HTTP `403` do CDN Proxy / Omni Gestor (assinatura expirada, teste expirado, cliente bloqueado/inativo ou não encontrado), o evento `"Acesso Bloqueado pelo CDN Proxy"` passa a ser registrado diretamente na sessão real do usuário/aparelho no Aptabase do Play Max (com cooldown de 60s).

### Alterado
- Versão incrementada para `7.3.1` (`versionCode = 70301`) em `app/build.gradle.kts`.

### 📊 Métricas de Código
- **Total**: **63.425 linhas** de código em **1.150 arquivos-fonte** (`972` `.xml` · `176` `.java` · `1` `.kts` · `1` `.kt`).

---

## [7.3.0] - 19/12/2026

### Corrigido
- **Remover do Histórico voltando após sincronização (`DetailActionHelper`, `CloudSyncManager`)**:
  - **Causa Raiz:**
    1. `DetailActionHelper.removeProgress` obtinha o usuário via `AptabaseClient.getCurrentUsername()` (que pode retornar vazio) em vez de `new SessionManager(context).getUsername()` usado pelo `CloudSyncManager`, fazendo o `DELETE /api/v2/progress` nem sempre ser enviado.
    2. O método usava `editor.apply()` assíncrono, não disparava o broadcast `com.studio.gpcpro.PROGRESS_UPDATED` e não registrava o ID removido localmente (`vod_progress_deleted`), permitindo que o `GET /api/v2/progress` em paralelo (race condition ao voltar para a tela) ou episódios salvos sob `episode_id` recolocassem o item no histórico.
    3. Em `CloudSyncManager.syncProgress`, a chave sintética `<seriesId>_s1_e1` não era adicionada a `remoteKeys`, fazendo a thread de merge bidirecional da `v7.2.8` re-subir itens para a nuvem.
  - **Correção (100% no APK, mantendo a API `/api/v2/progress` do Painel intacta):**
    - `DetailActionHelper.removeProgress` agora utiliza `SessionManager(context).getUsername()` (com fallback para `AptabaseClient`), aplica `commit()`, grava o ID em `vod_progress_deleted`, envia `PROGRESS_UPDATED` imediatamente e exclui tanto `stream_id=<i>` quanto quaisquer entradas extras cujo `series_id == i`.
    - `CloudSyncManager.syncProgress` ignora itens presentes em `vod_progress_deleted` (disparando `DELETE` de limpeza remota), inclui `<seriesId>_s1_e1` em `remoteKeys` e limpa o ID de `vod_progress_deleted` automaticamente em `saveProgressCloud` caso o usuário volte a assistir o conteúdo.

### Alterado
- Versão incrementada para `7.3.0` (`versionCode = 70300`) exclusivamente em `app/build.gradle.kts` (seguindo regra semântica sem `.10`).

### 📊 Métricas de Código
- **Total**: **63.375 linhas** de código em **1.150 arquivos-fonte** (`972` `.xml` · `25.308` linhas · `176` `.java` · `37.911` linhas · `1` `.kts` · `122` linhas · `1` `.kt` · `34` linhas).

---

## [7.2.9] - 18/12/2026

### Melhorado
- **Abertura Instantânea de Canais & Troca de Categorias em Memória (`LiveChannelsActivity`, `LiveChannelsActivity$ensureAllLiveCatalogLoaded$liveChannels$1`)**:
  - **Causa Raiz:** `LiveChannelsActivity$ensureAllLiveCatalogLoaded$liveChannels$1` chamava `CloudSyncManager.syncAllBlocking(...)` na frente do carregamento do catálogo, deixando a tela de Canais em `0 Agrupados` até concluir a chamada HTTP ao Painel Unificado; além disso, `doLoadChannelsByCategory(...)` exibia `"Carregando..."` e consultava o repositório novamente a cada troca de categoria mesmo com `allLiveCatalog` já carregado.
  - **Correção:** Alterado para `CloudSyncManager.syncAll(...)` (assíncrono em segundo plano, preservando favoritos e histórico sem bloquear a UI) e adicionado filtro instantâneo em memória a partir de `allLiveCatalog` + helper `applyLoadedChannels(Category, List<LiveStream>)`, mantendo agrupamentos (`LiveGroupHelper`), contagens (`CategoryCountHelper`) e foco D-Pad funcionando imediatamente.

### Alterado
- Versão incrementada para `7.2.9` (`versionCode = 70209`) exclusivamente em `app/build.gradle.kts`.

### 📊 Métricas de Código
- **Total**: **63.248 linhas** de código em **1.150 arquivos-fonte** (`972` `.xml` · `25.308` linhas · `176` `.java` · `37.784` linhas · `1` `.kts` · `122` linhas · `1` `.kt` · `34` linhas).

---

## [7.2.8] - 17/12/2026

### Melhorado
- **Migração do Data Source de Streaming para `OkHttpDataSource.Factory` (`LivePlayerConfigHelper`, `VodPlayerActivity`)**:
  - Causa raiz: `LivePlayerConfigHelper.buildLivePlayer(...)` e `VodPlayerActivity.setupPlayer()` ainda utilizavam `DefaultHttpDataSource.Factory` (`HttpURLConnection`), que não reaproveita `ConnectionPool` nem usa `CustomOkHttpDns` (DoH), causando engasgos em playlists HLS (`.m3u8`) e troca de segmentos `.ts` sob latência/TTFB alto.
  - Implementado `LivePlayerConfigHelper.createStreamingDataSourceFactory(Context, int connectTimeoutMs, int readTimeoutMs)` com `OkHttpClient` singleton compartilhado (`ConnectionPool(5, 5, TimeUnit.MINUTES)`, `retryOnConnectionFailure(true)`, `followRedirects(true)`, `followSslRedirects(true)` e `CustomOkHttpDns`), reutilizando pool e threads entre Live e VOD.
- **Ajuste de Buffer Ao Vivo sem Impacto em Smart TVs Low-RAM (`LivePlayerConfigHelper.buildLivePlayer`)**:
  - Ramo normal (`> 1,2 GB` RAM): `minBufferMs = 15000`, `maxBufferMs = 40000`, `bufferForPlaybackMs = 2000`, `bufferForPlaybackAfterRebufferMs = 6000` (mantendo `targetBufferBytes = 25165824` / 25 MB).
  - Ramo `isLowRam` (`< 1 GB` / `<= 1,12 GB` RAM): mantido estritamente protegido em `targetBufferBytes = 10485760` (10 MB), `minBufferMs = 5000`, `maxBufferMs = 12000`, `bufferForPlaybackMs = 1500` e `bufferForPlaybackAfterRebufferMs = 4000`.

### Alterado
- Versão incrementada para `7.2.8` (`versionCode = 70208`) exclusivamente em `app/build.gradle.kts`.

### 📊 Métricas de Código
- **Total**: **63.225 linhas** de código em **1.150 arquivos-fonte** (`972` `.xml` · `25.308` linhas · `176` `.java` · `37.761` linhas · `1` `.kts` · `122` linhas · `1` `.kt` · `34` linhas).

---

## [7.2.7] - 11/12/2026

### Corrigido
- **Separação definitiva do fluxo OTA Mobile vs Smart TV (`UpdateDialog`, `AndroidManifest`)**:
  - **Mobile (`!BuildConfig.IS_TV` e não-TV)**: restaurado o encaminhamento para o navegador externo (`Intent.ACTION_VIEW`), mantendo o APK Mobile **sem** `REQUEST_INSTALL_PACKAGES` (apenas `INTERNET`, `ACCESS_NETWORK_STATE`, `WAKE_LOCK` e `POST_NOTIFICATIONS`). Validado em teste real no Android 16 que o `Instalador do pacote` fecha silenciosamente ao tentar instalar via `FileProvider` sem `REQUEST_INSTALL_PACKAGES`.
  - **Smart TV (`BuildConfig.IS_TV || UiModeManager.UI_MODE_TYPE_TELEVISION || PackageManager.FEATURE_LEANBACK`)**: mantido o download interno com `OkHttpClient` + `ProgressBar` e instalação nativa via `FileProvider` + `REQUEST_INSTALL_PACKAGES` isolado exclusivamente em `app/src/tv/AndroidManifest.xml`.

### Alterado
- Versão incrementada para `7.2.7` (`versionCode = 70207`) exclusivamente em `app/build.gradle.kts`.

### 📊 Métricas de Código
- **Total**: **63.191 linhas** de código em **1.150 arquivos-fonte** (`972` `.xml` · `25.308` linhas · `176` `.java` · `37.727` linhas · `1` `.kts` · `122` linhas · `1` `.kt` · `34` linhas).

---

## [7.2.6] - 11/12/2026

### Alterado
- **Teste de atualização OTA interna no Mobile sem `REQUEST_INSTALL_PACKAGES` (`UpdateDialog`)**:
  - `UpdateDialog.shouldDownloadInternally(Context)` ajustado para retornar `true` em ambos os flavors (`mobile` e `tv`), mantendo `<uses-permission android:name="android.permission.REQUEST_INSTALL_PACKAGES" />` **isolado exclusivamente** em `app/src/tv/AndroidManifest.xml` (Mobile continua apenas com `INTERNET`, `ACCESS_NETWORK_STATE`, `WAKE_LOCK` e `POST_NOTIFICATIONS`).
  - Versão incrementada para `7.2.6` (`versionCode = 70206`) exclusivamente em `app/build.gradle.kts` para validação de fluxo OTA `7.2.5 → 7.2.6`.

### 📊 Métricas de Código
- **Total**: **63.175 linhas** de código em **1.150 arquivos-fonte** (`972` `.xml` · `25.309` linhas · `176` `.java` · `37.710` linhas · `1` `.kts` · `122` linhas · `1` `.kt` · `34` linhas).

---

## [7.2.5] - 11/12/2026

### Corrigido
- **Atualização in-app na Smart TV e instalação externa no Mobile (`UpdateDialog`, `AndroidManifest`, `file_paths.xml`)**:
  - Na **Smart TV** (`BuildConfig.IS_TV || UiModeManager.UI_MODE_TYPE_TELEVISION || PackageManager.FEATURE_LEANBACK`), clicar em **"ATUALIZAR AGORA"** agora baixa o `.apk` internamente via `OkHttpClient` (seguindo redirects HTTP/HTTPS como `loja.ricardtv.top/go/playmax_tv` → `download.ricardtv.top`), exibe o progresso real em `%` e MB no `ProgressBar` do diálogo e abre automaticamente o instalador nativo via `FileProvider` (`${applicationId}.fileprovider`) com permissão `REQUEST_INSTALL_PACKAGES` isolada exclusivamente em `app/src/tv/AndroidManifest.xml`.
  - No **Mobile** (`!IS_TV`), mantém o redirecionamento para o navegador externo (`Intent.ACTION_VIEW`), evitando bloqueio de autoinstalação pelo Google Play Protect.

### Alterado
- Versão incrementada para `7.2.5` (`versionCode = 70205`) exclusivamente em `app/build.gradle.kts`.

### 📊 Métricas de Código
- **Total**: **63.192 linhas** de código em **1.150 arquivos-fonte** (`972` `.xml` · `25.309` linhas · `176` `.java` · `37.727` linhas · `1` `.kts` · `122` linhas · `1` `.kt` · `34` linhas).

---

## [7.2.4] - 11/12/2026

### Corrigido
- **Envio de telemetria Aptabase fora do Brasil / via VPN (`AptabaseClient`)**:
  - Removido `CustomDnsResolver.applyDnsToOkHttp(...)` de `AptabaseClient.getHttpClient()`, que forçava DoH e prioridade IPv6 mesmo quando o dispositivo estava em VPN IPv4 ou fora do Brasil (causando falha silenciosa e envio para `aptabase_offline`). Agora usa `OkHttpClient` padrão (`Dns.SYSTEM`, `12s` timeout).
  - `AptabaseClient.postJson()` agora registra o código HTTP e trecho do corpo no logcat em caso de erro não-2xx e faz retry automático sem `User-Agent` customizado se receber `HTTP 403` (WAF/Cloudflare).

### Alterado
- Versão incrementada para `7.2.4` (`versionCode = 70204`) exclusivamente em `app/build.gradle.kts`.

### 📊 Métricas de Código
- **Total**: **62.987 linhas** de código em **1.148 arquivos-fonte** (`970` `.xml` · `25.289` linhas · `176` `.java` · `37.542` linhas · `1` `.kts` · `122` linhas · `1` `.kt` · `34` linhas).

---

## [7.2.3] - 10/12/2026

### Corrigido
- **Preservação do nome comercial no `User-Agent` (`LivePlayerConfigHelper.getUserAgent`)**:
  - Reescrito `getUserAgent(Context)` em Java limpo, removendo o bug de descompilação JADX que sobrescrevia `deviceName` (`"Rikkai A9+"`, `"TCL Smart TV C06"`) com `Build.DEVICE` (`"A9"`, `"C06"`) sempre que `deviceName` já continha `Build.MODEL`.
  - Agora o `User-Agent` enviado ao CDN Proxy preserva integralmente o nome comercial (`PlayMax-Mobile (Linux; Android (Tablet); Rikkai A9+)` e `PlayMax-SmartTV (Linux; Android TV; TCL Smart TV C06)`).

### Alterado
- Versão incrementada para `7.2.3` (`versionCode = 70203`) exclusivamente em `app/build.gradle.kts`.

### 📊 Métricas de Código
- **Total**: **62.959 linhas** de código em **1.148 arquivos-fonte** (`970` `.xml` · `25.289` linhas · `176` `.java` · `37.514` linhas · `1` `.kts` · `122` linhas · `1` `.kt` · `34` linhas).

---

## [7.2.2] - 10/12/2026

### Melhorado
- **Centralização única de versão no Gradle (`app/build.gradle.kts`)**:
  - `app_version` e `app_version_build` agora são gerados automaticamente via `resValue` em `defaultConfig` a partir de `appVersionName` e `appVersionCode`, removendo as chaves duplicadas dos 6 arquivos `values*/strings.xml`.
  - `BuildConfigFlavorTest.kt` atualizado (`versionFollowsSemanticFormat`) para validar o formato semântico dinamicamente sem exigir edição manual a cada release.

### Alterado
- Versão incrementada para `7.2.2` (`versionCode = 70202`) exclusivamente em `app/build.gradle.kts`.

### 📊 Métricas de Código
- **Total**: **63.006 linhas** de código em **1.148 arquivos-fonte** (`970` `.xml` · `25.289` linhas · `176` `.java` · `37.561` linhas · `1` `.kts` · `122` linhas · `1` `.kt` · `34` linhas).

---

## [7.2.1] - 10/12/2026

### Melhorado
- **Identificação de Smart TV TCL (`C06`) no `User-Agent` e Aptabase (`AptabaseClient`)**:
  - `AptabaseClient.getDeviceName()` agora mapeia `Build.MODEL` `C06` (e variantes `C06*`) para `"TCL Smart TV C06"`, exibindo corretamente a marca **TCL** tanto na telemetria do Aptabase quanto no `User-Agent` (`PlayMax-SmartTV (Linux; Android TV; TCL Smart TV C06)`) enviado ao CDN Proxy.

### Alterado
- Versão incrementada para `7.2.1` (`versionCode = 70201`) em `app/build.gradle.kts`, `values*/strings.xml` e `BuildConfigFlavorTest.kt` (`versionIs721WithCode70201`).

### 📊 Métricas de Código
- **Total**: **63.014 linhas** de código em **1.148 arquivos-fonte** (`970` `.xml` · `25.301` linhas · `176` `.java` · `37.561` linhas · `1` `.kts` · `118` linhas · `1` `.kt` · `34` linhas).

---

## [7.2.0] - 10/12/2026

### Corrigido
- **Último canal selecionado com Agrupamento de Canais ativado (`LiveChannelsActivity`)**:
  - Em `openPlayer()`, `saveLastChannel` salvava o `streamId` da variante escolhida por `LiveGroupHelper.resolvePlayableStream()` (ex.: stream FHD) em vez do `channel` exibido na lista agrupada — fazendo com que `focusLastOrFirstChannel()` nunca encontrasse o canal ao voltar para a lista.
  - Agora `saveLastChannel(channel, ...)` salva o item da lista e `focusLastOrFirstChannel()` também confere todas as variantes em `LiveGroupHelper.getVariants(item)`.

### Alterado
- Versão incrementada para `7.2.0` (`versionCode = 70200`) em `app/build.gradle.kts`, `values*/strings.xml` e `BuildConfigFlavorTest.kt` (`versionIs720WithCode70200`).

### 📊 Métricas de Código
- **Total**: **63.014 linhas** de código em **1.148 arquivos-fonte** (`970` `.xml` · `25.301` linhas · `176` `.java` · `37.561` linhas · `1` `.kts` · `118` linhas · `1` `.kt` · `34` linhas).

---

## [7.1.9] - 10/12/2026

### Corrigido
- **Restauração definitiva do último canal selecionado após `restoreInitialCategory` e `doLoadChannelsByCategory` (`LiveChannelsActivity`)**:
  - `doLoadChannelsByCategory` e o fallback inicial de `loadCategories` agora chamam `focusLastOrFirstChannel(...)` após `channelAdapter.submitList(...)`, evitando que o reload assíncrono da categoria inicial apague o `selectedPosition` e o foco D-Pad que haviam sido definidos antes.

### Alterado
- Versão incrementada para `7.1.9` (`versionCode = 70109`) em `app/build.gradle.kts`, `values*/strings.xml` e `BuildConfigFlavorTest.kt` (`versionIs719WithCode70109`).

### 📊 Métricas de Código
- **Total**: **63.014 linhas** de código em **1.148 arquivos-fonte** (`970` `.xml` · `25.301` linhas · `176` `.java` · `37.561` linhas · `1` `.kts` · `118` linhas · `1` `.kt` · `34` linhas).

---

## [7.1.8] - 10/12/2026

### Corrigido
- **Restauração do último canal selecionado no Mobile e SmartTV (`LiveChannelAdapter` & `LiveChannelsActivity`)**:
  - Adicionado `LiveChannelAdapter.selectPosition(int)` para destacar visualmente o último canal assistido (`lastStreamId`) após `submitList()`, tanto ao retornar do player (`onResume()`) quanto ao fechar e reabrir o aplicativo no **Mobile** e na **SmartTV**.
- **Bloqueio de foco inicial na busca e teclado automático (`LiveChannelsActivity` & `AndroidManifest.xml`)**:
  - Adicionado `android:windowSoftInputMode="stateAlwaysHidden"` na `LiveChannelsActivity` e `etSearch.clearFocus()` + `rvChannels.requestFocus()` na inicialização, impedindo que o foco D-Pad caia no campo de busca ou abra o teclado ao entrar na tela de canais.

### Alterado
- Versão incrementada para `7.1.8` (`versionCode = 70108`) em `app/build.gradle.kts`, `values*/strings.xml` e `BuildConfigFlavorTest.kt` (`versionIs718WithCode70108`).

### 📊 Métricas de Código
- **Total**: **63.012 linhas** de código em **1.148 arquivos-fonte** (`970` `.xml` · `25.301` linhas · `176` `.java` · `37.559` linhas · `1` `.kts` · `118` linhas · `1` `.kt` · `34` linhas).

---

## [7.1.7] - 10/12/2026

### Corrigido
- **Crash `NullPointerException` em `SessionManager.setDeviceId()` na `SplashActivity`**:
  - `SplashActivity.ensureSessionFromGuim()` passava `str2` (`deviceIdShort`) potencialmente `null` para `SessionManager.setDeviceId()`, disparando `Intrinsics.checkNotNullParameter(value, "value")` logo após a autenticação Xtream bem-sucedida.
  - `SessionManager.setDeviceId()` agora aceita `null` com fallback para `""` e `SplashActivity` preenche automaticamente com `gerenciaRepo.getCurrentMac()` quando `str2` for nulo ou vazio.

### Alterado
- Versão incrementada para `7.1.7` (`versionCode = 70107`) em `app/build.gradle.kts`, `values*/strings.xml` e `BuildConfigFlavorTest.kt` (`versionIs717WithCode70107`).

### 📊 Métricas de Código
- **Total**: **62.988 linhas** de código em **1.148 arquivos-fonte** (`970` `.xml` · `25.300` linhas · `176` `.java` · `37.536` linhas · `1` `.kts` · `118` linhas · `1` `.kt` · `34` linhas).

---

## [7.1.6] - 10/12/2026

### Corrigido
- **Loop infinito `SplashActivity ↔ LoginActivity` por `NullPointerException` em `GerenciaAppRepository.getDeviceIdShort()`**:
  - `getDeviceIdShort(String deviceId)` possuía `Intrinsics.checkNotNullParameter(deviceId, "deviceId")` herdado da descompilação JADX, disparando `NullPointerException` quando chamado com `null` na `SplashActivity.ensureSessionFromGuim`.
  - Agora retorna `deviceId != null ? deviceId : ""`, permitindo que `checkLicense` faça o fallback normal para `upperCase` (MAC) e conclua a autenticação Xtream abrindo a `HomeActivity` no Tablet `A9+` e na SmartTV.

### Alterado
- Versão incrementada para `7.1.6` (`versionCode = 70106`) em `app/build.gradle.kts`, `values*/strings.xml` e `BuildConfigFlavorTest.kt` (`versionIs716WithCode70106`).

### 📊 Métricas de Código
- **Total**: **62.984 linhas** de código em **1.148 arquivos-fonte** (`970` `.xml` · `25.300` linhas · `176` `.java` · `37.532` linhas · `1` `.kts` · `118` linhas · `1` `.kt` · `34` linhas).

---

## [7.1.5] - 10/12/2026

### Corrigido
- **Parsing direto de JSON em `GerenciaAppRepository.checkLicense()` (`/api/v2/auth`)**:
  - `checkLicense()` passou a suportar diretamente o JSON retornado pelo **Painel Unificado** (`mac_registered`, `authenticated`, `urls`, `success`) quando não há envelope criptografado `"data"`, mantendo retrocompatibilidade com `MacEncoder.decodeResponse(...)` e tratando `JSONException` sem crash.
  - Elimina o falso bloqueio `"MAC ainda não liberado. Solicite ao revendedor no painel."` mesmo quando o servidor já havia registrado `Decisão: Liberado`.
- **Eliminação de sessões UUID `Anônimo (1 eventos · 0s)` no Aptabase (`AptabaseClient`)**:
  - Removido `this.fallbackSessionId = UUID.randomUUID().toString()` no construtor de `AptabaseClient`, permitindo que `getSessionId()` leia e persista `stable_session_id` em `aptabase_prefs`.
  - `AptabaseClient.track(...)` agora não dispara eventos sem usuário identificado (`currentUsername` vazio), evitando que `"Abertura do Aplicativo"` (disparado em `WebPlayerApplication.onCreate()` antes do login) gere sessões anônimas avulsas no painel Aptabase.
  - `reportError(...)` também bloqueia `"Abertura do Aplicativo"` / `"Aplicativo Iniciado"` sem usuário e `sendErrorSync(...)` passa a reutilizar `getSessionId()`.

### Alterado
- Versão incrementada para `7.1.5` (`versionCode = 70105`) em `app/build.gradle.kts`, `values*/strings.xml` e `BuildConfigFlavorTest.kt` (`versionIs715WithCode70105`).

### 📊 Métricas de Código
- **Total**: **62.985 linhas** de código em **1.148 arquivos-fonte** (`970` `.xml` · `25.300` linhas · `176` `.java` · `37.533` linhas · `1` `.kts` · `118` linhas · `1` `.kt` · `34` linhas).

---

## [7.1.4] - 10/12/2026

### Corrigido
- **Loop infinito em `getHardwareMacAddress()` (`GerenciaAppRepository`)**:
  - Reescrito `getHardwareMacAddress()` em Java limpo, eliminando o `while (true)` gerado pela descompilação JADX que travava indefinidamente na `SplashActivity` em aparelhos Android 10 / MediaTek (como o Tablet `Rikkai A9+`).
- **Crash `ClassCastException` na inicialização (`SplashActivity`)**:
  - Protegido o retorno de `IptvRepository.authenticate(...)` (`Result<XtreamAuthResponse>`) com verificação `instanceof XtreamAuthResponse` antes do cast em `ensureSessionFromGuim`, eliminando o crash `T2.k$b cannot be cast to XtreamAuthResponse` observado na SmartTV.
- **Troca instantânea entre Todos / Favoritos / Histórico (`VodBrowserActivity` & `SeriesBrowserActivity`)**:
  - Substituídos `CloudSyncManager.syncFavoritesBlocking` e `syncProgressBlocking` por `syncFavorites` e `syncProgress` assíncronos em background, eliminando o spinner de espera de rede a cada clique em Favoritos/Histórico.
- **Aptabase com Stack Trace completo e redução de sessões `Anônimo` (`AptabaseClient`)**:
  - `reportError` agora captura automaticamente `Thread.currentThread().getStackTrace()` (destacando `Origem: Classe.método(Arquivo:linha)`) e metadados completos (`Nome Comercial`, `Android (SDK)`, `Versão App`, `Origem`) quando `stack` for nulo ou vazio.
  - `getSessionId()` agora persiste `stable_session_id` em `aptabase_prefs` e o evento `"Aplicativo Iniciado"` só é enviado após haver usuário identificado (`currentUsername`).

### Alterado
- Versão incrementada para `7.1.4` (`versionCode = 70104`) em `app/build.gradle.kts`, `values*/strings.xml` e `BuildConfigFlavorTest.kt` (`versionIs714WithCode70104`).

### 📊 Métricas de Código
- **Total**: **62.976 linhas** de código em **1.148 arquivos-fonte** (`970` `.xml` · `25.300` linhas · `176` `.java` · `37.524` linhas · `1` `.kts` · `118` linhas · `1` `.kt` · `34` linhas).

---

## [7.1.3] - 10/12/2026

### Corrigido
- **Abertura instantânea do Histórico sem travar no spinner (`CloudSyncManager`)**:
  - Movido o upload de itens pendentes de `vod_progress` para uma thread assíncrona em background dentro de `AnonymousClass2.run()`, evitando bloquear `syncProgressBlocking()` durante a abertura da categoria **Histórico** em `VodBrowserActivity` e `SeriesBrowserActivity`.
- **Versão dinâmica via `BuildConfig` em todo o aplicativo**:
  - `DeviceMetadataHelper.java`, `HeartbeatManager.java` e `AptabaseClient.java` agora leem `BuildConfig.VERSION_NAME` e `BuildConfig.VERSION_CODE` dinamicamente em vez de strings fixas (`7.0.9` / `70009`).
  - Atualizados todos os 6 `values*/strings.xml` (`app_version` e `app_version_build`) para `v7.1.3 (Build 70103)`, corrigindo a exibição desatualizada em *Configurações → Conta*.

### Alterado
- Versão incrementada para `7.1.3` (`versionCode = 70103`) em `app/build.gradle.kts` e `BuildConfigFlavorTest.kt` (`versionIs713WithCode70103`).

### 📊 Métricas de Código
- **Total**: **63.019 linhas** de código em **1.148 arquivos-fonte** (`970` `.xml` · `25.300` linhas · `176` `.java` · `37.567` linhas · `1` `.kts` · `118` linhas · `1` `.kt` · `34` linhas).

---

## [7.1.2] - 10/12/2026

### Corrigido
- **Sincronização 100% do Histórico local com a API v2 (`CloudSyncManager`)**:
  - `syncProgress` (`AnonymousClass2`) agora aceita qualquer `Number` (`Long`/`Integer`) com `pos >= 0` (incluindo itens iniciados ou finalizados em `0ms`) além de chaves `series_<id>_last_key`, elevando o total sincronizado na API `/api/v2/progress` de `12` para **`58` itens** no dispositivo real `SM_A536E`.
- **Abertura imediata do Histórico sem depender de `onResume` (`VodBrowserActivity` & `SeriesBrowserActivity`)**:
  - Adicionado `cancelCurrentContentJob()` para cancelar cargas anteriores ao trocar de categoria e exibido `progressLoading` durante `doLoadByCategory()`, `loadFavorites()` e `loadHistory()`, eliminando a necessidade de desligar e ligar a tela para renderizar o Histórico.

### Alterado
- Versão incrementada para `7.1.2` (`versionCode = 70102`) em `app/build.gradle.kts` e `BuildConfigFlavorTest.kt` (`versionIs712WithCode70102`).

### 📊 Métricas de Código
- **Total**: **63.009 linhas** de código em **1.148 arquivos-fonte** (`970` `.xml` · `25.300` linhas · `176` `.java` · `37.557` linhas · `1` `.kts` · `118` linhas · `1` `.kt` · `34` linhas).

---

## [7.1.1] - 10/12/2026

### Corrigido
- **Sincronização bidirecional não destrutiva no `CloudSyncManager` (Merge + Upload em lote para API v2)**:
  - Removida a sobrescrita cega de `vod_favorites` / `live_channel_state` e removido `editorEdit.clear()` de `vod_progress` na sincronização com `https://painel.ricardtv.top/api/v2/favorites` e `/api/v2/progress`.
  - Adicionados `postJsonSync(...)` e `appendMissingFavorites(...)`: antes de gravar localmente, o app identifica todos os favoritos e históricos locais ausentes na nuvem e realiza o **upload em lote (`POST /api/v2/favorites` com array `favorites`)** e upload individual de progressos locais pendentes (`POST /api/v2/progress`), aplicando união (merge) entre nuvem e aparelho sem perda de dados.
  - Validado em dispositivo real (`SM_A536E`) via ADB com recuperação e envio automático de **516 favoritos** (`304` filmes + `214` séries + `1` canal) e **`12` itens de progresso** para a API do Painel Unificado.

### Alterado
- Versão incrementada para `7.1.1` (`versionCode = 70101`) em `app/build.gradle.kts` e `BuildConfigFlavorTest.kt` (`versionIs711WithCode70101`).

### 📊 Métricas de Código
- **Total**: **62.960 linhas** de código em **1.148 arquivos-fonte** (`970` `.xml` · `25.300` linhas · `176` `.java` · `37.508` linhas · `1` `.kts` · `118` linhas · `1` `.kt` · `34` linhas).

---

## [7.1.0] - 10/12/2026

### Corrigido
- **Separação estrita do cabeçalho `User-Agent` por flavor (`PlayMax-SmartTV` vs `PlayMax-Mobile`)**:
  - `LivePlayerConfigHelper.getUserAgent(Context)`: substituído o prefixo fixo `"PlayMax-Mobile"` por `BuildConfig.IS_TV ? "PlayMax-SmartTV" : "PlayMax-Mobile"`, garantindo que streams `.m3u8`, segmentos `.ts`, VOD (`VodPlayerActivity`), banners (`BannerAdapter`), sincronização de perfis (`GuimProfileSync`) e chamadas Retrofit/OkHttp do Painel (`ApiClient`) enviem exatamente `PlayMax-SmartTV (Linux; Android TV; <Dispositivo>)` na SmartTV e `PlayMax-Mobile (...)` no Mobile, sem misturar identificadores no CDN Proxy.
  - `ApiClient.USER_AGENT`: atualizado de constante fixa `"PlayMax-Mobile"` para `BuildConfig.IS_TV ? "PlayMax-SmartTV" : "PlayMax-Mobile"`.
  - `AptabaseClient.postJson`: atualizado para enviar `"PlayMax-SmartTV/<versão> ..."` no flavor `tv` e `"PlayMax-Mobile/<versão> ..."` no flavor `mobile`.

### Adicionado
- Teste unitário `userAgentPrefixMatchesPlatformFlag()` em `BuildConfigFlavorTest.kt` validando `ApiClient.USER_AGENT` para os flavors `mobile` e `tv`.

### Alterado
- Versão incrementada para `7.1.0` (`versionCode = 70100`) em `app/build.gradle.kts` e `BuildConfigFlavorTest.kt` (`versionIs710WithCode70100`).

### 📊 Métricas de Código
- **Total**: **62.840 linhas** de código em **1.148 arquivos-fonte** (`970` `.xml` · `25.300` linhas · `176` `.java` · `37.388` linhas · `1` `.kts` · `118` linhas · `1` `.kt` · `34` linhas).

---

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
