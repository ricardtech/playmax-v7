# Blueprint Técnico & Documentação Completa — Play Max v7.2.9 (Mobile & Smart TV)

> **Propósito deste documento:** Servir como **manual técnico autossuficiente (Blueprint de Engenharia)** para que qualquer engenheiro ou IA (ChatGPT, Claude, OpenRouter, Antigravity) consiga **recriar, manter, depurar ou migrar novos aplicativos Android Mobile e Smart TV** usando exatamente a mesma arquitetura, contratos, regras de negócio e proteções do **Play Max v7.2.9**.

---

## 1. Visão Geral, Stack e Métricas do Repositório

O `PlayMax_v7` consolida dois aplicativos nativos em um único repositório Gradle multi-flavor (**zero arquivos `.smali`**):
- **Mobile**: `com.ricardtech.playmax` (`Play Max`)
- **Smart TV / TV Box**: `com.ricardtech.playmaxtv` (`Play Max - SmartTV`)

### Métricas Reais (`v7.2.9` / `Build 70209`)
- **Total**: **63.248 linhas** de código em **1.150 arquivos-fonte**:
  - `972` `.xml` (`25.308` linhas)
  - `176` `.java` (`37.784` linhas)
  - `1` `.kts` (`122` linhas)
  - `1` `.kt` (`34` linhas)
- **Activities (`17`)**: `SplashActivity`, `LoginActivity`, `ProfileSelectorActivity`, `HomeActivity`, `LiveChannelsActivity`, `LivePlayerActivity`, `VodBrowserActivity`, `VodDetailsActivity`, `VodPlayerActivity`, `SeriesBrowserActivity`, `EpisodeActivity`, `SearchActivity`, `SettingsActivity`, `ExpiredActivity`, `GameLinkActivity`, `MultiDnsActivity`, `ChatbotActivity`.

- **Identificação estrita de `User-Agent` por Flavor (`BuildConfig.IS_TV`)**: `LivePlayerConfigHelper.getUserAgent(Context)`, `ApiClient.USER_AGENT` e `AptabaseClient.postJson` utilizam obrigatoriamente o prefixo `PlayMax-SmartTV` no flavor `tv` e `PlayMax-Mobile` no flavor `mobile` em todas as requisições (`.m3u8`, `.ts`, VOD, API do Painel, banners e telemetria), evitando classificação incorreta no CDN Proxy.

### Toolchain & SDK (`app/build.gradle.kts` & `gradle.properties`)
- **Gradle `8.14.1` + AGP `8.8.2` + Kotlin `2.0.0` + OpenJDK 21 Headless** *(evite Gradle 9.x/AGP 9.x que travam no `D8/R8` em ambientes com pouca RAM)*.
- `compileSdk = 35` · `targetSdk = 34` *(mantido em `34` propositalmente para evitar edge-to-edge obrigatório do Android 15 que sobrepõe barras/câmera frontal)* · `minSdk = 21` · `jvmTarget = 17`.
- `lint { checkReleaseBuilds = false; abortOnError = false }` *(evita `ConcurrentModificationException` interna do `lintVital` no AGP `8.8.2`)*.
- `android.enableR8.fullMode=false` em `gradle.properties`.

### Regras Obrigatórias do R8 (`app/proguard-rules.pro`)
Sem essas regras, o build Release quebra Retrofit/Gson/Coroutines silenciosamente:
```proguard
-keep,includedescriptorclasses class com.studio.gpcpro.iptv.api.** { *; }
-keep class com.studio.gpcpro.iptv.model.** { *; }
-keep class com.studio.gpcpro.iptv.data.** { *; }
-keep class kotlin.Metadata { *; }
-keep class com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.reflect.TypeToken
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
```

### Product Flavors & Assinatura
- `mobile`: `applicationId = "com.ricardtech.playmax"`, `resValue("string", "app_name", "Play Max")`, `buildConfigField("boolean", "IS_TV", "false")`.
- `tv`: `applicationId = "com.ricardtech.playmaxtv"`, `resValue("string", "app_name", "Play Max - SmartTV")`, `buildConfigField("boolean", "IS_TV", "true")`.
- Splash (`layout/activity_splash.xml`): `@drawable/splash_banner_tv` em `260.0dip × 146.0dip`.
- Certificado Release: `CN=Ricard Tech, OU=Mobile and TV, O=Ricard Tech, L=Curitiba, ST=PR, C=BR` (`SHA-256: 3c8a6f8e2d5fc5fb70bfd7c729d7e0f19a5e54f52033ddbf2cbb495f2c1fdd19`).

---

## 2. Autenticação por MAC, Multiperfil (1..10+) e Auto-Login

### Arquivos-Chave
- `SplashActivity.java` (`ensureSessionFromGuim`, `routeAfterStartupChecks`, `startSync`)
- `GerenciaAppRepository.java` (`checkLicense`, `getDnsList`) + `MacEncoder.java`
- `GuimProfileSync.java` (`sync`, `selectStartupPlaylist`, `authenticateProfileWithFallback`, `fetchXtreamAuthSync`)
- `ProfileSelectorActivity.java` + `ProfileManager.java` + `UserProfile.java` + `SessionManager.java`

### Como Funciona Passo a Passo
1. **`SplashActivity.ensureSessionFromGuim()`**:
   - Obtém o MAC determinístico e chama `GerenciaAppRepository.checkLicense()` (`api/v4/guim.php`).
   - Se a licença não estiver ativa: abre `LoginActivity` (tela exclusiva de ativação por MAC + QR Code + botão **RECARREGAR**) ou `ExpiredActivity`.
   - Se ativa: chama `GuimProfileSync.sync(context, licenseStatus)`, sincronizando todos os perfis retornados (1, 2, 10 ou mais) sem apagar preferências locais.
   - Chama `GuimProfileSync.selectStartupPlaylist(context, licenseStatus)`, que lê `ProfileManager.getActiveProfile()` e faz match pela chave composta **`username + baseUrl(serverUrl)`** (essencial quando 2+ servidores usam o mesmo `username`).
   - Autentica via Xtream (`"Active".equalsIgnoreCase(status)`), salva sessão em `SessionManager`, grava `profileManager.setActiveProfileId(...)` e executa `startSync()`.
2. **`SplashActivity.startSync()` → `HomeActivity`**:
   - Sincroniza canais, filmes e séries em cache (`IptvRepository.cachedVodStreams`, `cachedSeries`) exibindo o status na Splash (`syncStatusView`).
   - Ao abrir `HomeActivity` com `channels_count` ou cache preenchido, `HomeActivity.loadContent()` mantém `loadingOverlay` em `View.GONE` (sem tela preta intermediária).
3. **Isolamento Multiperfil (`GuimProfileSync`)**:
   - Preferências por perfil (`resolved_url_` e `backup_url_`) usam obrigatoriamente a chave composta `username + "|" + baseUrl(serverUrl)`.
   - `fetchXtreamAuthSync` lê o corpo antes do `Gson` e lança `IOException` com preview do payload se houver HTML/Cloudflare/JSON inválido.
   - `UserProfile.copy(...)` deve ser chamado com getters explícitos (nunca bitmask `jadx`).

---

## 3. DNS Anti-Bloqueio (DoH), Failover e Teste de Velocidade

### 3.1. DNS DoH (`CustomDnsResolver.java` + `CustomOkHttpDns.java`)
Perfis configuráveis em `SharedPreferences`:
- `0`: **Cloudflare DoH** (`https://cloudflare-dns.com/dns-query` / `1.1.1.1`)
- `1`: **Google DoH** (`https://dns.google/resolve` / `8.8.8.8`)
- `2`: **OpenDNS DoH**
- `3`: **DNS Padrão do Provedor**

Métodos públicos principais em `CustomDnsResolver` & `CustomOkHttpDns`:
- `applyDnsToOkHttp(OkHttpClient.Builder)`: injeta `CustomOkHttpDns` em qualquer `OkHttpClient` (API, Xtream, Aptabase, ExoPlayer `OkHttpDataSource`).
- `hasGlobalIpv6()`: detecta via `NetworkInterface` (cache de 15s) se o dispositivo possui IPv6 global ativo.
- `resolveDoHRecord(Context, String host, int recordType)`: resolve `AAAA` (`28`) ou `A` (`1`) via DoH (`IPV6_CACHE` / `IP_CACHE`).
- `resolveAll(Context, String host)` / `prioritizeIpv6(InetAddress[], boolean)`: retorna lista ordenada para o `CustomOkHttpDns.lookup()` priorizando **IPv6 (`AAAA`) primeiro** e **IPv4 (`A`) como fallback** em redes Dual-Stack (tanto via DoH quanto via `DNS Padrão` do sistema).
- `resolveDoH(Context, String host)` / `resolveHost(Context, String host)`: resolve IPv4 via DoH/UDP quando necessário.
- `resolveStreamUrl(Context, String url)`: pré-resolve o host da URL de streaming antes de entregar ao player.
- `getSelectedDnsIndex(Context)` / `getSelectedDnsServer(Context)`.

### 3.2. Failover DNS1 → DNS2 (`DnsFallbackManager.java` & `ApiClient.java`)
- `DnsFallbackManager.setPrimaryDns`, `setActiveDns`, `setBackupDns`.
- O interceptor do `ApiClient` captura `IOException` ou HTTP `>= 500` e alterna automaticamente para o DNS secundário (`backupUrl`).

### 3.3. Teste de Velocidade (`SpeedTestDialog.java`, `SpeedTestManager.java`, `UploadSpeedProbe.java`)
- `SpeedTestManager.runDiagnostic(serverUrl, callback)`:
  - Mede latência/ping e taxa de **Download** real contra o servidor ativo.
  - Possui `UploadSpeedProbe` opcional (observação para SmartTV `< 1 GB` RAM: o que determina fluidez de IPTV é **Download + Ping**).
  - Permite alternar o perfil de DNS DoH diretamente pelo diálogo (`SpeedTestDialog`) e testar novamente.

---

## 4. Agrupamento de Canais & Configurações → Player (`SettingsHelper`)

### 4.1. Agrupamento de Canais (`LiveGroupHelper.java` & `CategoryCountHelper.java`)
- `LiveGroupHelper.processChannels(context, list)`: agrupa variações do mesmo canal (`SD`, `HD`, `FHD`, `4K`) em um único card (`[FHD • 7Q]`) quando `ChannelGroupPrefs.isGroupingEnabled(context)` está ativo.
- `LiveGroupHelper.resolvePlayableStream(context, liveStream)`: escolhe automaticamente a fonte compatível com `ChannelGroupPrefs.getPreferredQuality(context)`.
- `LiveGroupHelper.filterFavorites`, `filterHistory`, `isFavorite`, `toggleFavorite`.

### 4.2. Painel *Configurações → Player* (`SettingsHelper.java` & `activity_settings.xml`)
Controles persistidos em `ChannelGroupPrefs` (`playmax_quality_prefs`), `StreamFormatHelper` e sincronizados via `CloudSyncManager.savePreferencesCloud(activity)`:
1. **Formato de Transmissão**: `optFormatHls` (`.m3u8` — padrão recomendado) vs `optFormatTs` (`.ts` — legado).
2. **Agrupar qualidades (SD, HD, FHD)**: `optGroupChannels` (`dotGroupChannels`, `tvGroupChannelsState`).
3. **Qualidade preferida ao abrir**: `optPreferredQuality` (`tvPreferredQualityState`) — alterna entre `FHD` → `SD` → `HD`. **Padrão inicial: `"FHD"` em SmartTV e Mobile**.
4. **Troca automática na instabilidade**: `optAutoFallback` (`dotAutoFallback`, `tvAutoFallbackState`).
5. **Guia de Programação (EPG)**: `optEpgEnabled` (`dotEpgEnabled`, `tvEpgEnabledState`) — **desativado por padrão (`false`)**.
   - Ao clicar para ativar, exibe `AlertDialog` alertando que em TV Box / SmartTVs antigas (`< 1 GB` RAM) o EPG pode causar lentidão ou travamentos por limitação do aparelho (e não do app).
6. **Forçar Atualização do EPG**: `btnForceUpdateEpg` — bloqueado com Toast amigável caso `ChannelGroupPrefs.isEpgEnabled(activity)` seja `false`.

---

## 5. Política de EPG & Grade de Canais Leve (`< 1 GB` RAM)

- **Grade de Canais Sem Player em Segundo Plano & Foco D-Pad Direto (`LiveChannelsActivity`)**:
  - Reprodução automática de fundo (`playerViewBg` / `startBgPlayback`) removida por completo para manter fundo preto limpo e evitar alocação dupla de decoder MediaCodec / OOM / travamentos em SmartTVs de 1 GB RAM. O vídeo só inicia ao selecionar o canal (`LivePlayerActivity`).
  - `etSearch` usa `setShowSoftInputOnFocus(false)` + abertura de teclado apenas no clique/OK, evitando pop-up automático do teclado ao entrar.
  - `focusLastOrFirstChannel()` foca o último canal assistido (`lastStreamId` restaurado via `restoreLastChannel()`) ou o primeiro canal (`0`) na primeira abertura, mantendo o foco no retorno (`onResume()`).

### 5.2. Comportamento do EPG (`LiveChannelsActivity` & `LivePlayerActivity`)
- Se `ChannelGroupPrefs.isEpgEnabled(context) == false`: nenhuma chamada de rede EPG é feita; exibe `"Guia de programação (EPG) desativado.\nAtive em Configurações → Player."`.
- Se `true`: consulta **apenas `IptvRepository.getShortEpg(...)`** (leve, por canal), **sem** baixar `xmltv.php` completo automaticamente ao zapear.
- Se `getShortEpg` retornar vazio: exibe `"Este servidor não disponibiliza guia de programação (EPG)."` — **nunca** trata ausência de EPG como erro técnico nem envia para o Aptabase.

---

## 6. Players (Canais, Filmes e Séries): Qualidade + Tráfego em Tempo Real

### Arquivos-Chave
- `LivePlayerActivity.java` (Canais ao Vivo)
- `VodPlayerActivity.java` (Filmes e Episódios de Séries)
- `LivePlayerConfigHelper.java` + `LiveQualityDialog.java` + `PipActionsHelper.java` + `WatchProgressHelper.java`
- `PlayerStatsHelper.java`

### Como Funciona a Qualidade & Tráfego em Tempo Real
Tanto no `LivePlayerActivity` quanto no `VodPlayerActivity`, o `PlayerStatsHelper` exibe no overlay do player:
1. **Qualidade / Resolução**:
   - `PlayerStatsHelper.inferResolutionFromName(textView, title)`: infere etiqueta inicial (`4K`, `FHD`, `HD`, `SD`) a partir do nome do canal/filme/episódio.
   - `PlayerStatsHelper.updateResolution(textView, width, height)`: atualiza dinamicamente quando o `ExoPlayer` reporta `onVideoSizeChanged` (ex.: `1920x1080 FHD`, `1280x720 HD`).
2. **Tráfego de Rede em Tempo Real**:
   - `PlayerStatsHelper.startBitrateMonitor(textView)`: monitora `TrafficStats` (`getNetworkRxBytes()`) a cada `1000ms` na UI e exibe a taxa instantânea (`⚡ X.X Mbps`).
   - `PlayerStatsHelper.stopBitrateMonitor()`: chamado obrigatoriamente em `onDestroy`/`onPause` para evitar vazamento de `Handler`/memória.
3. **Troca de Qualidade no Player**: `LiveQualityDialog` permite trocar entre fontes agrupadas (`SD`/`HD`/`FHD`) sem sair do canal.
4. **Motor HTTP & Buffer de Streaming (`LivePlayerConfigHelper` + `VodPlayerActivity` — `v7.2.8`)**:
   - `LivePlayerConfigHelper.createStreamingDataSourceFactory(Context, int connectTimeoutMs, int readTimeoutMs)` centraliza um `OkHttpClient` singleton compartilhado (`ConnectionPool(5, 5, TimeUnit.MINUTES)`, `retryOnConnectionFailure(true)`, `followRedirects(true)`, `followSslRedirects(true)` e `CustomOkHttpDns`), retornando `OkHttpDataSource.Factory` com o `User-Agent` específico do flavor (`PlayMax-Mobile` ou `PlayMax-SmartTV`).
   - `LivePlayerConfigHelper.buildLivePlayer(Context)` usa `DefaultLoadControl` com proteção de memória por dispositivo:
     - **Low-RAM (`isLowRam(context) == true`, `< 1 GB` / `<= 1,12 GB`)**: `minBufferMs = 5000`, `maxBufferMs = 12000`, `bufferForPlaybackMs = 1500`, `bufferForPlaybackAfterRebufferMs = 4000`, `targetBufferBytes = 10485760` (`10 MB`).
     - **Normal (`> 1,2 GB` RAM)**: `minBufferMs = 15000`, `maxBufferMs = 40000`, `bufferForPlaybackMs = 2000`, `bufferForPlaybackAfterRebufferMs = 6000`, `targetBufferBytes = 25165824` (`25 MB`).

---

## 7. Catálogo VOD/Séries, TMDB e Busca Cruzada Inteligente

### Arquivos-Chave
- `VodBrowserActivity.java` & `SeriesBrowserActivity.java`
- `VodDetailsActivity.java` (Detalhes de Filme) & `EpisodeActivity.java` (Detalhes de Série + Temporadas/Episódios)
- `TmdbClient.java` (`BASE_URL = "https://api.themoviedb.org/3/"`, `POSTER_SIZE = "w342"`, `PROFILE_SIZE = "w185"`)
- `CastAdapter.java` + `ActorMovieAdapter.java` + `CatalogCrossSearchHelper.java`

### Regras Implementadas
1. **Temporadas e Episódios Lado a Lado (`EpisodeActivity.initViews`)**:
   - `rvSeasons` e `rvEpisodes` usam obrigatoriamente `new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)` (com `onInterceptFocusSearch` para D-Pad esquerdo/direito).
2. **Elenco TMDB (`loadCastFromTmdb`)**:
   - Antes de consultar `TmdbService.searchMovie` / `searchTv`, limpa tags IPTV com regex `\\[[^\\]]*\\]|\\(\\d{4}\\)` (removendo `[L]`, `[4K]`, `(2026)`).
   - Popula `rvCast` (`CastAdapter`) em horizontal.
3. **Busca Cruzada Inteligente (`CatalogCrossSearchHelper`)**:
   - Ao clicar em um ator (`onActorClicked`), consulta `TmdbService.getPersonCombinedCredits(actor.getId())`.
   - `CatalogCrossSearchHelper.filterAvailableCredits(credits, maxItems)` normaliza os títulos (NFD sem acentos, sem colchetes/parênteses, sem tags `4k|uhd|fhd|hd|sd|dublado|legendado|dual`) e cruza **em memória** com `IptvRepository.cachedVodStreams` e `IptvRepository.cachedSeries` (zero chamadas extras ao servidor IPTV).
   - Limite de proteção de RAM: **10 cards na SmartTV** (`BuildConfig.IS_TV`) e **15 no Mobile**.
   - Ao clicar em qualquer card (`ActorMovieAdapter`), `CatalogCrossSearchHelper.openCatalogMatch(context, item)` abre diretamente `VodDetailsActivity` (filme) ou `EpisodeActivity` (série).

---

## 8. Telemetria de Eventos e Erros/Falhas (`AptabaseClient.java`)

### 8.1 Identificação Comercial do Dispositivo — `getDeviceName()` ( Mobile + SmartTV )

**⚠️ ESTA É A ÚNICA FUNÇÃO QUE DEFINE O NOME DO DISPOSITIVO ENVIADO AO APTABASE.**
Ela está em `app/src/main/java/com/studio/gpcpro/telemetry/AptabaseClient.java` e é usada por **ambos os flavors** (`mobile` e `tv`) em dois pontos:
1. `systemProps.deviceModel` → `POST /api/v0/event` (linha ~646)
2. Propriedade `"Dispositivo"` nos erros e no heartbeat (linha ~1054)

**Não criar outra função de identificação.** Para adicionar um modelo, acrescente um `if` nesta função, na ordem (específico → genérico), e atualize esta seção + o `deviceResolver.ts` do Painel Unificado para manter os dois sistemas consistentes.

**Ordem de resolução implementada (v7.0.8 — catálogo comercial completo):**
1. **Tablets específicos & SmartTVs/TV Boxes/Dongles**: Rikkai A9+, Qilive/Nagata, Expressluck, Amazon Fire TV (`AFTMM`/`AFTKA`/`AFTSS`/`AFTB`/`AFT`), Xiaomi Mi Box S (`MIBOX`/`MDZ-`), Mi TV Stick (`MISTICK`), Google Chromecast/Streamer (`SABRINA`/`BOREAL`), Mecool (`KM2`/`KM7`/`KT1`), Intelbras IZY Play, Aquário (`STV-`), Elsys Smarty, HTV, BTV, Tanix, Beelink, H96, X96, T95, A95X, HK1, TX3/TX6/TX9, MXQ, além de Smart TVs TCL, Philco (`PTV`), Britânia, Philips (`PUS`/`PUG`), Hisense, AOC, Semp, Toshiba, Aiwa e JVC.
2. **Samsung**: tabela comercial completa `SM-S93x/S92x/S91x/S90x` (S22–S25 + FE), `SM-G99x/G78x` (S20–S21), `SM-A03x–A73x` (toda a linha Galaxy A), `SM-M13x–M55x` (linha Galaxy M), `SM-F9xx/F7xx` (Z Fold/Flip) e `SM-X/T/P` (Galaxy Tab A7/A8/A9/S6/S9).
3. **Motorola**: códigos `XT20xx–XT24xx` (Moto G13..G100, Edge 30/40/50, Razr 50 Ultra) + normalização automática de `Moto G<num>`, `Moto E<num>`, `Moto One<num>`, `Edge`, `Razr` e `ThinkPhone`.
4. **Xiaomi / Redmi / POCO**: códigos `21xx–24xx` (Redmi Note 10–14 Pro, Redmi 12/13C/14C/A2/A3, POCO X5/X6/F5/F6, Xiaomi Pad 5/6 e Redmi Pad).
5. **LG**: `LM-K*` (`K22`, `K41S`, `K42`, `K51S`, `K52`, `K61`, `K62`, `LG Velvet`) e Smart TVs `OLED` / `QNED` / `NanoCell`.
6. **Outras marcas**: Realme (`RMX*`), OPPO (`CPH*`), Google Pixel, Asus (`Zenfone`/`ROG`), Infinix, Tecno, Honor, Huawei, Nokia, OnePlus, Vivo, Sony, Lenovo e Apple (`iPad`).
7. **Fallback limpo**: `Fabricante Modelo` sem duplicar prefixo.

**Por que o Aptabase mostrava só "A9+" / "Multilaser Android TV"?**
Porque antes destes mapeamentos a função entrava no fallback e entregava o `Build.MODEL`/`Build.MANUFACTURER` cru. O Painel Unificado resolve isso no frontend (`deviceResolver.ts`, 884 linhas, catálogo completo); o APK não tinha o catálogo equivalente. Agora os casos mais comuns estão alinhados nos dois sistemas.

**Nota sobre dados antigos**: eventos já gravados no ClickHouse mantêm o nome antigo. Para renomear registros existentes:
```sql
ALTER TABLE aptabase_events.events UPDATE device_model = 'Rikkai A9+' WHERE device_model = 'A9+';
```

### 8.2 Eventos e Erros
- **Eventos (`/api/v0/event`)**: `track`, `trackLivePlay`, `trackChannelPlay`, `trackVodPlay`, `trackMoviePlay`, `trackSeriesPlay`, `trackProfileSelect`, `trackSpeedTest`, `trackLoginError`.
- **Erros e Falhas (`/api/v0/error`)**:
  - `AptabaseClient.reportError(msg, type, stackTrace, severity)`
  - `AptabaseClient.reportException(errorType, contextMessage, throwable, severity)` (captura `Log.getStackTraceString(throwable)` e metadados de rede/DNS/usuário/MAC).
  - `uncaughtException` para crashes fatais.
  - **Regra de higiene:** ignorar `CancellationException` em coroutines canceladas por navegação normal (como em `HomeActivity.loadContent`) e não enviar ausências esperadas (ex.: servidor sem EPG).

---

## 9. Checklist Obrigatório de Migração Pós-`jadx` (Para Qualquer IA)

Se outro APK for descompilado com `jadx` para seguir esta arquitetura, **verifique obrigatoriamente estes 5 bugs silenciosos que o `jadx` gera**:
1. **`UnsupportedOperationException("Method not decompiled")`**: restaurar manualmente (ex.: `CustomDnsResolver.resolveDoH`, `AptabaseClient.getSessionId`/`uncaughtException`).
2. **Checagens invertidas (`== null`)**: auditar `if (view == null) { view.setText(...); }` e inverter para `!= null`.
3. **Ramos `else` duplicados**: auditar métodos de licença/login para garantir que não sobrescrevam `isActive = true` com `false`.
4. **Máquinas de estado `invokeSuspend` quebradas (`label == 1` fall-through)**: toda coroutine com 2+ `suspend` calls (`i == 0`, `i == 1`, `i == 2`) precisa de `if (i <= 1)` separando as etapas — caso contrário `i == 1` cai direto no bloco final com variável nula (`ClassCastException` ou `NullPointerException`, como ocorreu em `HomeActivity`, `SplashActivity`, `VodDetailsActivity` e `EpisodeActivity`).
5. **Chamadas `.copy()` com bitmask (`(365 & 2) != 0 ? field : null`)**: substituir todas as chamadas `.copy(...)` de data classes Kotlin por argumentos explícitos via getters.

Automação auxiliar disponível em: `/home/alaxricard/Documentos/.agents/scripts/jadx-android-fix.py`.

---

## 10. Pipeline de Build Remoto (`srv01br`), Testes e Releases

### 10.1 Pipeline completo (copiar e colar — validado)

```bash
# 1. Sincronizar projeto para a VPS de build ( usa mais RAM/CPU que o notebook )
rsync -az --delete --exclude '.gradle' --exclude 'build' --exclude 'app/build' --exclude '*.apk' \
  /home/alaxricard/Documentos/APK/PlayMax_v7/ srv01br:/tmp/PlayMax_v7/

# 2. Executar testes unitários e gerar AMBOS os APKs Release assinados
ssh srv01br "cd /tmp/PlayMax_v7 && android-build testMobileDebugUnitTest testTvDebugUnitTest assembleMobileRelease assembleTvRelease --console=plain" \
  > /tmp/srv_release.log 2>&1; echo EXIT=$?; tail -n 25 /tmp/srv_release.log

# 3. Conferir que as 4 tarefas rodaram (testes + builds)
grep -E "testMobileDebugUnitTest|testTvDebugUnitTest|assembleMobileRelease|assembleTvRelease" /tmp/srv_release.log

# 4. Baixar os APKs para a máquina local (nomes com versão explícita)
scp srv01br:/tmp/PlayMax_v7/app/build/outputs/apk/mobile/release/app-mobile-release.apk \
    /home/alaxricard/Documentos/APK/PlayMax_v7/PlayMax_Mobile_v7.0.7.apk
scp srv01br:/tmp/PlayMax_v7/app/build/outputs/apk/tv/release/app-tv-release.apk \
    /home/alaxricard/Documentos/APK/PlayMax_v7/PlayMax_SmartTV_v7.0.7.apk

# 5. Verificar badging (package, SDK, label) e assinatura dos DOIS APKs no servidor
ssh srv01br '/opt/android-sdk/build-tools/35.0.0/aapt2 dump badging /tmp/PlayMax_v7/app/build/outputs/apk/mobile/release/app-mobile-release.apk | grep -E "^(package:|targetSdkVersion:|application-label:)"; \
/opt/android-sdk/build-tools/35.0.0/aapt2 dump badging /tmp/PlayMax_v7/app/build/outputs/apk/tv/release/app-tv-release.apk | grep -E "^(package:|targetSdkVersion:|application-label:)"; \
/opt/android-sdk/build-tools/35.0.0/apksigner verify --print-certs /tmp/PlayMax_v7/app/build/outputs/apk/mobile/release/app-mobile-release.apk | head -n 3; \
/opt/android-sdk/build-tools/35.0.0/apksigner verify --print-certs /tmp/PlayMax_v7/app/build/outputs/apk/tv/release/app-tv-release.apk | head -n 3'
```

**Certificado Release esperado (ambos os flavors)**: `CN=Ricard Tech, OU=Mobile and TV, O=Ricard Tech, L=Curitiba, ST=PR, C=BR` — SHA-256 `3c8a6f8e2d5fc5fb70bfd7c729d7e0f19a5e54f52033ddbf2cbb495f2c1fdd19`.

**⚠️ Atenção ao `rsync --delete`**: ele apaga no servidor tudo que não existe mais na pasta local. Antes de rodar, confirme que `keystore/` e `local.properties` estão presentes localmente (o keystore é necessário para assinar).

---

## 11. APIs e Rotas do Painel Unificado (`https://painel.ricardtv.top/`) & Onde Implementar

Para que qualquer aplicativo da família (Play Max, IBO One, YouTivi, etc.) compartilhe **licença por MAC, favoritos, histórico com ponto exato de parada (cross-device), preferências e telemetria de dispositivo online**, estas são todas as rotas consumidas e alimentadas pelo APK no Painel Unificado:

### 11.1. Licença, Registro, DNS, Banners e Assets (`GerenciaAppService.java` & `GerenciaAppRepository.java`)
| Rota | Método | Headers / Payload | Onde Implementar no APK |
| :--- | :--- | :--- | :--- |
| `api/v4/guim.php` | `POST` | Header `device-id` + payload codificado via `MacEncoder` | `GerenciaAppRepository.checkLicense()` chamado em `SplashActivity.ensureSessionFromGuim()`, `LoginActivity` e `ExpiredActivity` |
| `api/v2/auth` | `POST` | Header `device-id` + `RequestBody` | `GerenciaAppService.checkLicense()` (fallback/compatibilidade) |
| `api/v5/register.php` | `POST` | Header `device-id` + metadados do aparelho | `GerenciaAppService.registerDevice()` (`LoginActivity` / `SplashActivity`) |
| `api/v5/getdns_list` | `POST` | Header `device-id` + `RequestBody` | `GerenciaAppRepository.getDnsList()` (lista de DNSs do painel) |
| `api/allads.php` | `GET` | Header `device-id` (e legado `mac-address`) | `HomeActivity` (banners rotativos da vitrine) |
| `api/bg.php` e `api/logo.php` | `GET` | Header `device-id` | `SplashActivity` / `HomeActivity` / `LoginActivity` (fundo e logo dinâmicos) |

### 11.2. Heartbeat de Sessão & Dispositivo Online (`HeartbeatManager.java`, `PlayerHeartbeatHelper.java` & `WebPlayerApplication.java`)
- **Rotas:**
  - `GET https://painel.ricardtv.top/api.php?action=heartbeat&...&app_name=Play+Max&version_code=<BuildConfig.VERSION_CODE>`
  - Fallback automático: `GET https://painel.ricardtv.top/api/v2/heartbeat?action=heartbeat&...` (enviado com `CustomDnsResolver` a cada `15s`).
- **O que envia:** `device_id` / MAC, usuário ativo, `app_name`, `version_code`, status de reprodução (`now_playing` — canal/filme/série atual).
- **Onde implementar no APK:**
  - `HomeActivity.onCreate()` e `LoginActivity.onCreate()` → `HeartbeatManager.start(this)`
  - `WebPlayerApplication` (`ActivityLifecycleCallbacks`) → pausa `HeartbeatManager.stop()` e limpa `HeartbeatManager.setNowPlaying("", app)` ao ir para segundo plano (`startedActivityCount == 0`, ignorando rotações `isChangingConfigurations()`), retomando `HeartbeatManager.start(app)` ao retornar ao primeiro plano.
  - `VodPlayerActivity` / `LivePlayerActivity` → `PlayerHeartbeatHelper` chama `HeartbeatManager.setNowPlaying(title, context)` ao iniciar e `stopPlaying(this)` em `onPause()` (fora de PiP), `onStop()` e `onDestroy()`.

### 11.3. Sincronização em Nuvem Cross-Device (`CloudSyncManager.java`)
Permite que o usuário comece um filme/série no Celular e continue do **segundo exato** na SmartTV (ou em qualquer outro APK compatível), além de manter favoritos e histórico sincronizados por `profile_id` (`username` da sessão):

| Recurso | Rota | Método | Query / JSON Payload | Onde Implementar no APK |
| :--- | :--- | :--- | :--- | :--- |
| **Buscar Favoritos** | `/api/v2/favorites` | `GET` | `?profile_id=<username>` | `CloudSyncManager.syncFavoritesBlocking()` / `syncAll()` (`HomeActivity`, `FavoritesManager`, `VodBrowserActivity`, `SeriesBrowserActivity`, `LiveChannelsActivity`) |
| **Salvar Favorito** | `/api/v2/favorites` | `POST` | `{"profile_id", "stream_id", "stream_type": "movie"\|"series"\|"live", "is_favorite": true\|false}` | `FavoritesManager` (`toggleFavorite`, `toggleSeriesFavorite`, `toggleLiveFavorite`) → `CloudSyncManager.toggleFavoriteCloud(...)` |
| **Buscar Histórico / Progresso** | `/api/v2/progress` | `GET` | `?profile_id=<username>` | `CloudSyncManager.syncProgressBlocking()` / `syncAll()` (`VodBrowserActivity$loadHistory`, `SeriesBrowserActivity$loadHistory`, `LiveChannelsActivity`) |
| **Salvar Progresso (Filme)** | `/api/v2/progress` | `POST` | `{"profile_id", "stream_type": "movie", "stream_id": <int>, "current_time": <ms>, "duration": <ms>, "device": "Play Max"}` | `VodPlayerActivity` → `WatchProgressHelper.saveProgress(...)` → `CloudSyncManager.saveProgressCloud(...)` |
| **Salvar Progresso (Série)** | `/api/v2/progress` | `POST` | `{"profile_id", "stream_type": "series", "stream_id": <seriesId>, "series_id": <seriesId>, "season_num": <int>, "episode_num": <int>, "current_time": <ms>, "duration": <ms>, "device": "Play Max"}` | `VodPlayerActivity` (episódio) → `WatchProgressHelper.saveProgress(...)` → `CloudSyncManager.saveProgressCloud(...)` |
| **Salvar Canal Assistido** | `/api/v2/progress` | `POST` | `{"profile_id", "stream_id": <int>, "stream_type": "live", "current_time": 1, "duration": 0, "device": "Play Max"}` | `FavoritesManager.addLiveToHistory(...)` → `CloudSyncManager.saveLiveWatchedCloud(...)` |
| **Buscar Preferências** | `/api/v2/preferences` | `GET` | `?profile_id=<username>` | `CloudSyncManager.syncAll()` (`group_channels`, `preferred_quality`, `auto_fallback`) |
| **Salvar Preferências** | `/api/v2/preferences` | `POST` | `{"profile_id", "group_channels": <bool>, "preferred_quality": "FHD"\|"HD"\|"SD", "auto_fallback": <bool>}` | `SettingsHelper` (ao alterar qualquer opção em *Configurações → Player*) → `CloudSyncManager.savePreferencesCloud(activity)` |

> **Dica de implementação para novos APKs (ou pós-`jadx`):**
> 1. Sempre disparar `CloudSyncManager.syncAll(this)` em `HomeActivity.onCreate()` e `onResume()` das telas de catálogo (`VodBrowserActivity`, `SeriesBrowserActivity`, `LiveChannelsActivity`).
> 2. Ao carregar as abas **Favoritos** ou **Histórico**, disparar `CloudSyncManager.syncFavorites(context)` / `CloudSyncManager.syncProgress(context)` de forma assíncrona em background (sem bloquear a UI com spinner de rede a cada troca de aba).
> 3. No `VodPlayerActivity` (ao pausar, sair ou periodicamente durante a reprodução), sempre passar por `WatchProgressHelper.saveProgress(...)`, que persiste localmente e envia o `POST /api/v2/progress` em thread separada sem travar a UI.

---

## 12. Registro Completo de Correções Críticas & Armadilhas Pós-JADX (`v7.1.3` → `v7.2.3`)

> **Use esta seção como checklist de diagnóstico rápido** antes de investigar qualquer regressão no `PlayMax_v7` ou ao migrar outro aplicativo da família (`IBO One`, `YouTivi`, etc.) a partir de código descompilado por JADX.

### 12.1. Autenticação do Painel Unificado (`/api/v2/auth`) e Inicialização (`SplashActivity`)
| Sintoma | Causa Raiz | Correção Definitiva & Arquivo |
| :--- | :--- | :--- |
| App exibe **`"MAC ainda não liberado"`** mesmo com o Painel Rust logando **`Decisão: Liberado`** | O backend Rust (`/api/v2/auth`) retorna **JSON direto** (`mac_registered`, `authenticated`, `urls`, `success`) sem o envelope `"data"` criptografado do antigo `guim.php`. `checkLicense()` só lia `optString("data")` e retornava `LicenseStatus(false, ...)`. | [GerenciaAppRepository.java](file:///home/alaxricard/Documentos/APK/PlayMax_v7/app/src/main/java/com/studio/gpcpro/iptv/data/GerenciaAppRepository.java#L458-L473): suporta JSON direto **e** envelope `"data"` via `MacEncoder.decodeResponse()`, tratando `JSONException` sem crash. |
| **App trava infinito na logo (Splash)** em Android 10 / MediaTek (ex.: `Rikkai A9+`) | O JADX gerou um `while (true)` infinito em `getHardwareMacAddress()`. | [GerenciaAppRepository.java](file:///home/alaxricard/Documentos/APK/PlayMax_v7/app/src/main/java/com/studio/gpcpro/iptv/data/GerenciaAppRepository.java): reescrito com iteração Java limpa sobre `NetworkInterface`. |
| **Crash `ClassCastException`** na SmartTV ao falhar/expirar resposta Xtream | Cast direto `(XtreamAuthResponse) objWithContext2` quebrava quando `IptvRepository.authenticate()` retornava `kotlin.Result.Failure` (`T2.k$b`). | [SplashActivity.java](file:///home/alaxricard/Documentos/APK/PlayMax_v7/app/src/main/java/com/studio/gpcpro/iptv/ui/splash/SplashActivity.java): verificado `instanceof XtreamAuthResponse` antes do cast. |
| **Loop infinito `SplashActivity ↔ LoginActivity`** | `SplashActivity.ensureSessionFromGuim()` chamava `getDeviceIdShort(null)`, que tinha `Intrinsics.checkNotNullParameter` e lançava `NullPointerException`, retornando `ok=false` para a `LoginActivity` (que via `isActive=true` e reabria a Splash). | [GerenciaAppRepository.java](file:///home/alaxricard/Documentos/APK/PlayMax_v7/app/src/main/java/com/studio/gpcpro/iptv/data/GerenciaAppRepository.java#L187-L189): `getDeviceIdShort` aceita `null` retornando `""`. |
| **Crash fatal `SessionManager.setDeviceId, parameter value`** após autenticar | `SplashActivity.ensureSessionFromGuim()` passava `str2` (`deviceIdShort`) nulo para `SessionManager.setDeviceId(value)` com `checkNotNullParameter`. | [SessionManager.java](file:///home/alaxricard/Documentos/APK/PlayMax_v7/app/src/main/java/com/studio/gpcpro/iptv/data/SessionManager.java#L116-L118) e [SplashActivity.java](file:///home/alaxricard/Documentos/APK/PlayMax_v7/app/src/main/java/com/studio/gpcpro/iptv/ui/splash/SplashActivity.java#L411-L416): fallback seguro para `gerenciaRepo.getCurrentMac()` e `""`. |

### 12.2. Canais Ao Vivo — Último Canal Selecionado, Agrupamento & Busca/Teclado
| Sintoma | Causa Raiz | Correção Definitiva & Arquivo |
| :--- | :--- | :--- |
| **Último canal não fica selecionado** ao voltar do player ou reabrir o app (Mobile e TV) | 1. `LiveChannelAdapter.submitList()` zerava `selectedPosition = -1`.<br>2. `CategoryCountHelper.restoreInitialCategory()` disparava `doLoadChannelsByCategory()` que chamava `submitList()` **sem** chamar `focusLastOrFirstChannel()`.<br>3. Com **Agrupamento de Canais** ativo, `openPlayer()` chamava `saveLastChannel(liveStreamResolvePlayableStream, ...)` (salvando o `streamId` da variante FHD em vez do `channel` exibido na lista agrupada). | [LiveChannelAdapter.java](file:///home/alaxricard/Documentos/APK/PlayMax_v7/app/src/main/java/com/studio/gpcpro/iptv/ui/live/adapter/LiveChannelAdapter.java#L59-L73) (`selectPosition`) + [LiveChannelsActivity.java](file:///home/alaxricard/Documentos/APK/PlayMax_v7/app/src/main/java/com/studio/gpcpro/iptv/ui/live/LiveChannelsActivity.java): chamar `focusLastOrFirstChannel()` em `doLoadChannelsByCategory` e no fallback de `loadCategories`, e salvar `saveLastChannel(channel, strBuildStreamUrl)` (item da lista). |
| **Foco cai no campo de busca (`etSearch`) ou abre teclado** ao abrir Canais na TV | `LiveChannelsActivity` abria com `etSearch` recebendo o primeiro foco disponível antes do carregamento da lista. | [AndroidManifest.xml](file:///home/alaxricard/Documentos/APK/PlayMax_v7/app/src/main/AndroidManifest.xml#L82-L87) (`windowSoftInputMode="stateAlwaysHidden"`) + [LiveChannelsActivity.java](file:///home/alaxricard/Documentos/APK/PlayMax_v7/app/src/main/java/com/studio/gpcpro/iptv/ui/live/LiveChannelsActivity.java#L332-L335) (`etSearch.clearFocus()`, `rvChannels.requestFocus()`). |

### 12.3. Telemetria Aptabase & `User-Agent` (CDN Proxy)
| Sintoma | Causa Raiz | Correção Definitiva & Arquivo |
| :--- | :--- | :--- |
| **Sessões `Anônimo (UUID · 1 eventos · 0s)`** poluindo `Atividade` e `Usuários e Sessões` | 1. O construtor de `AptabaseClient` definia `this.fallbackSessionId = UUID.randomUUID().toString()`, anulando a leitura de `stable_session_id` em `getSessionId()`.<br>2. `WebPlayerApplication.onCreate()` enviava `"Abertura do Aplicativo"` antes do login, mas `AptabaseClient` só filtrava `"Aplicativo Iniciado"`. | [AptabaseClient.java](file:///home/alaxricard/Documentos/APK/PlayMax_v7/app/src/main/java/com/studio/gpcpro/telemetry/AptabaseClient.java): `fallbackSessionId = null` no construtor, `track()` bloqueia envios enquanto `currentUsername.isEmpty()`, `reportError()` bloqueia aberturas pré-login e `sendErrorSync()` reutiliza `getSessionId()`. |
| **Erros sem Stack Trace** no painel Aptabase | Chamadas tratadas como `"Diagnóstico de Rede"` passavam `null` em `stack`. | [AptabaseClient.java](file:///home/alaxricard/Documentos/APK/PlayMax_v7/app/src/main/java/com/studio/gpcpro/telemetry/AptabaseClient.java): captura automática de `Thread.currentThread().getStackTrace()` com `Origem: Classe.método(Arquivo:linha)` + metadados completos. |
| **Aptabase não registra fora do Brasil / via VPN** | `AptabaseClient.getHttpClient()` usava `CustomDnsResolver.applyDnsToOkHttp()` (forçando DoH + IPv6 mesmo em VPN IPv4/redes fora do Brasil) e `postJson()` silenciava respostas não-2xx sem fallback. | [AptabaseClient.java](file:///home/alaxricard/Documentos/APK/PlayMax_v7/app/src/main/java/com/studio/gpcpro/telemetry/AptabaseClient.java#L311-L395): `OkHttpClient` padrão (`Dns.SYSTEM`, `12s` timeout), log de status HTTP não-2xx e retry automático sem `User-Agent` customizado em `HTTP 403`. |
| **`User-Agent` cortado no CDN Proxy** (`A9` em vez de `Rikkai A9+`; `C06` em vez de `TCL Smart TV C06`) | 1. Bloco JADX invertido em `LivePlayerConfigHelper.getUserAgent()` sobrescrevia `deviceName` com `Build.DEVICE` quando `deviceName` já continha `Build.MODEL`.<br>2. `C06` não estava mapeado para TCL em `AptabaseClient.getDeviceName()`. | [AptabaseClient.java](file:///home/alaxricard/Documentos/APK/PlayMax_v7/app/src/main/java/com/studio/gpcpro/telemetry/AptabaseClient.java#L133-L138) (`C06*` → `TCL Smart TV C06`) + [LivePlayerConfigHelper.java](file:///home/alaxricard/Documentos/APK/PlayMax_v7/app/src/main/java/com/studio/gpcpro/iptv/utils/LivePlayerConfigHelper.java#L57-L69) reescrito em Java limpo. |

### 12.4. Performance de Catálogo & Centralização de Versão
- **Favoritos / Histórico instantâneos**: `VodBrowserActivity$loadFavorites$1$allVods$1.java`, `VodBrowserActivity$loadHistory$1$allVods$1.java`, `SeriesBrowserActivity$loadFavorites$1$allSeries$1.java` e `SeriesBrowserActivity$loadHistory$1$allSeries$1.java` utilizam `CloudSyncManager.syncFavorites(...)` / `syncProgress(...)` assíncronos em background (sem `*Blocking` na UI).
- **Versionamento centralizado em 1 único arquivo**: `appVersionCode` e `appVersionName` ficam definidos exclusivamente em [app/build.gradle.kts](file:///home/alaxricard/Documentos/APK/PlayMax_v7/app/build.gradle.kts#L13-L18), que gera `@string/app_version` e `@string/app_version_build` via `resValue` (removidos dos 6 `values*/strings.xml`), enquanto `AptabaseClient`, `HeartbeatManager` e `DeviceMetadataHelper` leem `BuildConfig.VERSION_NAME` / `BuildConfig.VERSION_CODE` dinamicamente.

### 12.5. Telemetria Aptabase fora do Brasil / via VPN & Cloudflare WAF (`v7.2.4`)
- **Causa raiz identificada**: `AptabaseClient.getHttpClient()` aplicava `CustomDnsResolver.applyDnsToOkHttp(...)` (DoH + prioridade IPv6 com timeout reduzido), causando falha silenciosa de conexão em redes IPv4/VPN ou fora do Brasil e jogando os eventos para a fila offline `aptabase_offline`. Em paralelo, o WAF da Cloudflare em `ricardtech.top` aplicava `managed_challenge` para tráfego fora do Brasil.
- **Correção no APK (`AptabaseClient.java`)**:
  - `getHttpClient()` passou a usar `OkHttpClient` com `Dns.SYSTEM` e timeouts de `12s` (`connect`/`read`/`write`).
  - `postJson()` registra o código HTTP e trecho do corpo no logcat quando recebe resposta não-2xx e executa **retry automático sem `User-Agent` customizado** ao receber `HTTP 403`.
- **Correção na Cloudflare**: exclusão explícita de `telemetry.ricardtech.top/api/v0/event` e `/api/v0/error` da regra de `managed_challenge` para acessos internacionais.

### 12.6. Atualização OTA In-App na Smart TV vs Navegador Externo no Mobile (`v7.2.5`)
- **Problema anterior**: `UpdateDialog.java` fechava o diálogo e disparava sempre `Intent(Intent.ACTION_VIEW, Uri.parse(downloadUrl))` ao clicar em **"ATUALIZAR AGORA"**, impedindo a atualização em Smart TVs e TV Boxes que não possuem navegador web instalado (apesar de o diálogo já possuir `ProgressBar` e `TextView` ocultos).
- **Fluxo corrigido em `UpdateDialog.java` (`shouldDownloadInternally`)**:
  - **Smart TV (`BuildConfig.IS_TV || UiModeManager.UI_MODE_TYPE_TELEVISION || PackageManager.FEATURE_LEANBACK`)**:
    1. Ao clicar em **"ATUALIZAR AGORA"**, bloqueia duplo clique com `AtomicBoolean`, exibe `linearLayout2` com `ProgressBar` + status (`"Conectando ao servidor..."`) e altera o botão para `"BAIXANDO..."`.
    2. `downloadAndInstallApk(...)` executa em thread dedicada (`PlayMax-ApkUpdater`) usando `OkHttpClient` com `followRedirects(true)`, `followSslRedirects(true)`, `connectTimeout(20s)` e `readTimeout(90s)`, seguindo automaticamente redirects como `https://loja.ricardtv.top/go/playmax_tv` → `https://download.ricardtv.top/Play%20Max/SmartTV_v7.x.apk`.
    3. Valida que o `Content-Type` não seja `text/html`, grava o binário em `getCacheDir()/updates/playmax_update.apk` e atualiza o `ProgressBar` em `%` e MB baixados na thread principal.
    4. Ao concluir, `installApkFile(...)` gera uma URI `content://` via `FileProvider.getUriForFile(activity, activity.getPackageName() + ".fileprovider", apkFile)` (configurado em `app/src/main/res/xml/file_paths.xml`, `AndroidManifest.xml` com `${applicationId}.fileprovider` e `<uses-permission android:name="android.permission.REQUEST_INSTALL_PACKAGES" />` **isolado exclusivamente** em `app/src/tv/AndroidManifest.xml` — nunca no flavor `mobile`) e dispara `Intent.ACTION_VIEW` (`application/vnd.android.package-archive`, `FLAG_GRANT_READ_URI_PERMISSION | FLAG_ACTIVITY_NEW_TASK`) para abrir o instalador nativo do Android TV.
    5. Em caso de erro de rede, exibe a mensagem no diálogo e restaura o botão para `"TENTAR NOVAMENTE"` sem fechar o `UpdateDialog`.
  - **Mobile (`v7.2.7` — decisão definitiva após teste OTA em Android 16)**: no teste real da `v7.2.6` sem `REQUEST_INSTALL_PACKAGES`, o download interno completou (`100%`), porém o `Instalador do pacote` do Android fechou silenciosamente ao tentar abrir o `.apk` via `FileProvider` porque o Android 8+ exige `REQUEST_INSTALL_PACKAGES` para instalação in-app. Como no Mobile `REQUEST_INSTALL_PACKAGES` agrava o bloqueio do Google Play Protect, o fluxo definitivo do flavor `mobile` em `UpdateDialog.shouldDownloadInternally(...)` (`false`) encaminha para o navegador externo (`Intent.ACTION_VIEW`), mantendo o manifest Mobile apenas com `INTERNET`, `ACCESS_NETWORK_STATE`, `WAKE_LOCK` e `POST_NOTIFICATIONS`., evitando que o **Google Play Protect** bloqueie a autoinstalação direta iniciada pelo próprio APK.

### 12.7. Migração do Player HLS/VOD para `OkHttpDataSource` & Buffer Anti-Travamento (`v7.2.8`)
- **Causa raiz identificada**:
  - `LivePlayerConfigHelper.buildLivePlayer(Context)` (`15000/30000 ms`) e `VodPlayerActivity.setupPlayer()` (`30000/30000 ms`) instanciavam `DefaultHttpDataSource.Factory` (`HttpURLConnection` nativo), ignorando o `media3-datasource-okhttp:1.5.1` já declarado no `app/build.gradle.kts`, sem `ConnectionPool` compartilhado e sem `CustomOkHttpDns` (DoH). Em playlists `.m3u8` com renovação contínua de segmentos `.ts` e TTFB alto, a ausência de pool e o DNS do sistema causavam engasgos e loops de rebuffer.
- **Arquivos, classes e métodos alterados**:
  - [LivePlayerConfigHelper.java](file:///home/alaxricard/Documentos/APK/PlayMax_v7/app/src/main/java/com/studio/gpcpro/iptv/utils/LivePlayerConfigHelper.java): adicionados `getSharedStreamingClient(Context)` e `createStreamingDataSourceFactory(Context, int, int)` retornando `OkHttpDataSource.Factory` com `ConnectionPool(5, 5, TimeUnit.MINUTES)`, `retryOnConnectionFailure(true)`, `followRedirects(true)`, `followSslRedirects(true)` e `CustomOkHttpDns`; `buildLivePlayer(Context)` atualizado para usar `createStreamingDataSourceFactory` e `DefaultLoadControl` (`15000/40000/2000/6000` ms no modo normal; `5000/12000/1500/4000` ms e teto de `10 MB` preservado no modo `isLowRam`).
  - [VodPlayerActivity.java](file:///home/alaxricard/Documentos/APK/PlayMax_v7/app/src/main/java/com/studio/gpcpro/iptv/ui/vod/VodPlayerActivity.java#L943-L956): `setupPlayer()` migrado de `DefaultHttpDataSource.Factory` para `LivePlayerConfigHelper.createStreamingDataSourceFactory(vodPlayerActivity, 30000, 30000)`.
  - [app/build.gradle.kts](file:///home/alaxricard/Documentos/APK/PlayMax_v7/app/build.gradle.kts#L13-L14): `appVersionCode = 70208`, `appVersionName = "7.2.8"`.

### 12.8. Abertura Instantânea de Canais & Filtro em Memória (`v7.2.9`)
- **Causa raiz identificada**: `LiveChannelsActivity$ensureAllLiveCatalogLoaded$liveChannels$1` chamava `CloudSyncManager.syncAllBlocking(...)` antes de ler `getLiveStreams`, bloqueando a lista de canais (`0 Agrupados`) até concluir a chamada HTTP ao Painel Unificado; além disso, `doLoadChannelsByCategory(...)` disparava `"Carregando..."` e reconsultava o repositório a cada troca de categoria.
- **Arquivos, classes e métodos alterados**:
  - [LiveChannelsActivity$ensureAllLiveCatalogLoaded$liveChannels$1.java](file:///home/alaxricard/Documentos/APK/PlayMax_v7/app/src/main/java/com/studio/gpcpro/iptv/ui/live/LiveChannelsActivity$ensureAllLiveCatalogLoaded$liveChannels$1.java#L53-L54): substituído `CloudSyncManager.syncAllBlocking(liveChannelsActivity)` por `CloudSyncManager.syncAll(liveChannelsActivity)` (assíncrono em background).
  - [LiveChannelsActivity.java](file:///home/alaxricard/Documentos/APK/PlayMax_v7/app/src/main/java/com/studio/gpcpro/iptv/ui/live/LiveChannelsActivity.java#L671-L725): `doLoadChannelsByCategory(Category)` agora filtra instantaneamente em memória a partir de `allLiveCatalog` quando disponível e delega a atualização da UI para `applyLoadedChannels(Category, List<LiveStream>)`, preservando `LiveGroupHelper.processChannels`, `CategoryCountHelper` e foco D-Pad.
  - [app/build.gradle.kts](file:///home/alaxricard/Documentos/APK/PlayMax_v7/app/build.gradle.kts#L13-L14): `appVersionCode = 70209`, `appVersionName = "7.2.9"`.

---

## 13. Inventário Completo de Pacotes & Classes do Projeto (`112` classes principais)

### 13.1. Núcleo, Aplicação, JNI & Picture-in-Picture
| Classe | Pacote | Responsabilidade |
| :--- | :--- | :--- |
| `WebPlayerApplication` | `com.studio.gpcpro` | Inicializa `AptabaseClient`, `RicardCore`, controla `ActivityLifecycleCallbacks` (pausa `HeartbeatManager` em background e limpa `now_playing`). |
| `RicardCore` | `com.ricardtech.core` | Ponte JNI para `libricard_core.so` (verificações nativas de integridade). |
| `StudioLib` | `com.studio.gpcpro.iptv.api` | Ponte JNI para `libstudiolib.so` (`getBaseUrl()` do Painel Unificado e `checkIntegrity()`). |
| `PipActionsHelper` / `PipBroadcastReceiver` / `PipClickListener` | `com.ricardtech.pip` | Controles de Picture-in-Picture (Play/Pause/Fechar) no Android Mobile. |
| `BootReceiver` / `BootStartService` / `BootJobService` | `com.studio.gpcpro.iptv.receiver` | Auto-start opcional em TV Box / Android TV (`BootReceiver.PREFS_NAME`). |

### 13.2. APIs, Repositórios & Gerenciamento de Estado (`api/` & `data/`)
| Camada | Classes Principais |
| :--- | :--- |
| **Clientes HTTP / Retrofit** | `ApiClient` (OkHttp + `CustomDnsResolver` + `TypeAdapter`s lenientes + `USER_AGENT`), `GerenciaAppService`, `XtreamService`, `TmdbClient`, `TmdbService`, `MacEncoder`. |
| **Repositórios & Sessão** | `GerenciaAppRepository` (`checkLicense`, `getDnsList`, `registerDevice`, `getHardwareMacAddress`, `getCurrentMac`), `IptvRepository` (autenticação Xtream e catálogo), `SessionManager`, `ProfileManager`, `GuimProfileSync`. |
| **Dados & Controle Local** | `FavoritesManager`, `ParentalManager`, `RemoteLanguageCache`, `LicenseStatus`, `GuimPlaylistUrl`, `DnsServer`, `CachedDnsServer`, `EpgXmltvFallback`. |

### 13.3. Telas (`17` Activities) & Adapters (`15` Adapters)
| Activity | Adapters / Helpers Associados | Função |
| :--- | :--- | :--- |
| `SplashActivity` | `GerenciaAppRepository`, `GuimProfileSync`, `RemoteLanguageCache` | Valida MAC/licença, sincroniza perfis, autentica Xtream e redireciona (`HomeActivity` ou `LoginActivity`). |
| `LoginActivity` | `GerenciaAppRepository` | Exibe MAC do dispositivo, QR Code e botão Recarregar quando MAC não liberado/expirado. |
| `ProfileSelectorActivity` | `ProfileManager`, `GuimProfileSync` | Seleção e troca entre múltiplos perfis (`1..10+`). |
| `HomeActivity` | `BannerAdapter`, `ChannelAdapter`, `ContentAdapter`, `SeriesAdapter`, `UpdateChecker`, `NoticeDialog` | Vitrine principal (banners, canais, filmes e séries recentes, avisos e OTA). |
| `LiveChannelsActivity` | `LiveCategoryAdapter`, `LiveChannelAdapter`, `EpgAdapter`, `LiveGroupHelper`, `CategoryCountHelper` | Grade de categorias + canais ao vivo, agrupamento FHD/HD/SD, EPG sob demanda, restauração de `last_channel`. |
| `LivePlayerActivity` | `LiveQualityDialog`, `LiveQualityFallbackHelper`, `PlayerStatsHelper`, `PlayerHeartbeatHelper` | Player Media3/ExoPlayer para TV ao vivo com troca de qualidade, failover DNS e stats em tempo real. |
| `VodBrowserActivity` | `VodGridAdapter`, `CloudSyncManager` | Catálogo de filmes, Favoritos e Histórico com sync em background. |
| `VodDetailsActivity` | `CastAdapter`, `ActorMovieAdapter`, `DetailActionHelper`, `CatalogCrossSearchHelper` | Detalhes do filme, elenco TMDB, filmografia do ator e busca cruzada no catálogo IPTV. |
| `VodPlayerActivity` | `VodMenuAdapter`, `VodAudioAdapter`, `VodSubtitleAdapter`, `VodSpeedAdapter`, `VodGestureTouchListener`, `VodAspectHelper`, `WatchProgressHelper` | Player de filmes/episódios com áudio, legenda, velocidade, gestos e salvamento de progresso. |
| `SeriesBrowserActivity` | `SeriesGridAdapter`, `CloudSyncManager` | Catálogo de séries, Favoritos e Histórico. |
| `EpisodeActivity` | `SeasonDetailAdapter`, `EpisodeDetailAdapter`, `VodSeasonAdapter`, `VodEpisodeAdapter`, `DetailActionHelper` | Temporadas horizontais, episódios, detalhes e abertura no `VodPlayerActivity`. |
| `SearchActivity` | `VodGridAdapter`, `SeriesGridAdapter` | Busca global em canais, filmes e séries. |
| `SettingsActivity` | `SettingsHelper`, `ChannelGroupPrefs`, `ParentalControlDialog` | Idioma, DNS DoH, Agrupamento, Qualidade preferida (`FHD`), Troca automática, EPG opcional e Controle Parental. |
| `ExpiredActivity` | `GerenciaAppRepository` | Tela de licença expirada com QR Code / link de renovação. |
| `MultiDnsActivity` / `ChatbotActivity` / `GameLinkActivity` | `SpeedTestDialog`, `SpeedTestManager`, `UploadSpeedProbe` | Seleção de servidor DNS, teste de velocidade e suporte/atalhos. |

---

## 14. Mapa Completo de `SharedPreferences` & Chaves Persistidas

| Arquivo XML (`getSharedPreferences`) | Classe(s) Dona(s) | Chaves / Uso |
| :--- | :--- | :--- |
| `iptv_session` | `SessionManager`, `AptabaseClient`, `HeartbeatManager`, `SpeedTestDialog` | `server_url`, `username`, `password`, `device_id`, `mac_address`, `dns_id`, `selected_dns_index`, `is_logged_in`, cache do `XtreamAuthResponse`. |
| `webplayer_profiles` | `ProfileManager`, `GuimProfileSync`, `SplashActivity` | Lista de `UserProfile`, perfil ativo (`username + serverUrl`), `resolved_url_<key>`, `last_access_invalid_message`. |
| `last_channel` | `LiveChannelsActivity` | `last_stream_id`, `last_stream_name`, `last_stream_icon`, `last_stream_num`, `last_stream_url`, `last_category_id`. |
| `vod_favorites` / `vod_progress` / `live_channel_state` | `FavoritesManager`, `CloudSyncManager` | Favoritos de filmes/séries/canais, progresso de reprodução (`ms`) e histórico de canais assistidos (espelhados na API do Painel Unificado). |
| `aptabase_prefs` / `aptabase_offline` | `AptabaseClient` | `stable_session_id` (UUID persistente da instalação) e fila offline de eventos/erros quando sem internet. |
| `playmax_device_identity` | `GerenciaAppRepository` | Identidade/MAC fallback estável quando `NetworkInterface` não expõe hardware MAC. |
| `settings_prefs` | `SettingsActivity`, `RemoteLanguageCache`, `ChannelGroupPrefs` | `language`, preferências de agrupamento (`group_channels`), qualidade (`FHD`/`HD`/`SD`), failover automático e EPG opcional. |
| `iptv_dns_prefs` / `player_prefs` / `parental_prefs` | `SpeedTestDialog`, `DnsFallbackManager`, `VodAspectHelper`, `ParentalManager` | DNS ativo, failover DNS1→DNS2, `vod_resize_mode` e PIN/categorias bloqueadas do controle parental. |

---

## 15. Contratos Xtream Codes (`XtreamService.java` & `IptvRepository.java`)

Todas as chamadas de catálogo consomem `<server_url>/player_api.php?username=<u>&password=<p>&action=<acao>`:
- **Autenticação**: `player_api.php?username=<u>&password=<p>` → `XtreamAuthResponse` (`user_info`, `server_info`).
- **Canais Ao Vivo**: `get_live_categories`, `get_live_streams` (e `get_live_streams&category_id=<id>`), `get_short_epg&stream_id=<id>&limit=6`.
- **Filmes (VOD)**: `get_vod_categories`, `get_vod_streams`, `get_vod_info&vod_id=<id>`.
- **Séries**: `get_series_categories`, `get_series`, `get_series_info&series_id=<id>`.
- **Streams & XMLTV**:
  - Live: `<server_url>/live/<u>/<p>/<stream_id>.m3u8` (ou `.ts` conforme `StreamFormatHelper` / `hls_preferred`).
  - VOD: `<server_url>/movie/<u>/<p>/<stream_id>.<ext>`.
  - Série: `<server_url>/series/<u>/<p>/<episode_id>.<ext>`.
  - EPG completo (somente sob demanda, desativado por padrão): `<server_url>/xmltv.php?username=<u>&password=<p>` via `EpgXmltvFallback`.

---

## 16. Guia de Adaptação para Outros Apps da Família (ex.: **IBO Player Pro**, **IBO One**, **YouTivi**)

Ao aplicar esta mesma arquitetura/framework no **IBO Player Pro** (ou qualquer outro app gerenciado pelo Painel Unificado), altere **apenas** a camada de identidade do app e mantenha todo o núcleo compartilhado:

1. **Identidade única em `app/build.gradle.kts`**:
   - `applicationId` (ex.: pacote do IBO Player Pro), `appVersionCode`, `appVersionName`, `resValue("string", "app_name", ...)`, `resValue("string", "app_version", ...)`, `resValue("string", "app_version_build", ...)` e `BuildConfig.IS_TV`.
2. **Prefixo de `User-Agent` (`LivePlayerConfigHelper.getUserAgent` & `ApiClient.USER_AGENT` & `AptabaseClient.postJson`)**:
   - Trocar `"PlayMax-SmartTV"` / `"PlayMax-Mobile"` pelo identificador correspondente do app (ex.: `"IBOPlayerPro-SmartTV"` / `"IBOPlayerPro-Mobile"`), preservando o formato `(Linux; <OS>; <Nome Comercial>)` para o CDN Proxy e o Painel Unificado identificarem corretamente.
3. **Chave do Aptabase (`WebPlayerApplication.onCreate`)**:
   - Atualizar `AptabaseClient.init(this, "<APP_KEY_DO_APP>", "https://telemetry.ricardtech.top")` mantendo todas as correções da **Seção 12.3** (`fallbackSessionId = null`, bloqueio de eventos pré-login e stack trace automático).
4. **Módulos que devem ser reutilizados sem alterar contrato**:
   - `GerenciaAppRepository` (suporte a JSON direto de `/api/v2/auth` + envelope legado `"data"` + `getDeviceIdShort` null-safe + `getHardwareMacAddress` sem loop infinito).
   - `CustomDnsResolver` + `CustomOkHttpDns` (DoH + IPv6) e `DnsFallbackManager` (DNS1 → DNS2).
   - `CloudSyncManager` (`/api/v2/favorites`, `/api/v2/progress`, `/api/v2/preferences`) e `HeartbeatManager` (`/api/v2/heartbeat` pausado em background).
   - `LiveChannelsActivity` + `LiveChannelAdapter` (`selectPosition`, `focusLastOrFirstChannel` em `doLoadChannelsByCategory`, `saveLastChannel(channel, ...)` e `stateAlwaysHidden`).
   - `UpdateDialog` + `UpdateChecker` (`BuildConfig.IS_TV` / TV faz download interno com `OkHttpClient` + `ProgressBar` e instala via `FileProvider` + `REQUEST_INSTALL_PACKAGES`; Mobile encaminha ao navegador externo para evitar bloqueio do Google Play Protect).



