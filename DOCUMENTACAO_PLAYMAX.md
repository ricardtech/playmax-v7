# Blueprint Técnico & Documentação Completa — Play Max v7.0.9 (Mobile & Smart TV)

> **Propósito deste documento:** Servir como **manual técnico autossuficiente (Blueprint de Engenharia)** para que qualquer engenheiro ou IA (ChatGPT, Claude, OpenRouter, Antigravity) consiga **recriar, manter, depurar ou migrar novos aplicativos Android Mobile e Smart TV** usando exatamente a mesma arquitetura, contratos, regras de negócio e proteções do **Play Max v7.0.9**.

---

## 1. Visão Geral, Stack e Métricas do Repositório

O `PlayMax_v7` consolida dois aplicativos nativos em um único repositório Gradle multi-flavor (**zero arquivos `.smali`**):
- **Mobile**: `com.ricardtech.playmax` (`Play Max`)
- **Smart TV / TV Box**: `com.ricardtech.playmaxtv` (`Play Max - SmartTV`)

### Métricas Reais (`v7.0.9` / `Build 70009`)
- **Total**: **62.848 linhas** de código em **1.150 arquivos-fonte**:
  - `970` `.xml` (`25.300` linhas)
  - `176` `.java` (`37.383` linhas)
  - `3` `.kts` (`138` linhas)
  - `1` `.kt` (`27` linhas)
- **Activities (`17`)**: `SplashActivity`, `LoginActivity`, `ProfileSelectorActivity`, `HomeActivity`, `LiveChannelsActivity`, `LivePlayerActivity`, `VodBrowserActivity`, `VodDetailsActivity`, `VodPlayerActivity`, `SeriesBrowserActivity`, `EpisodeActivity`, `SearchActivity`, `SettingsActivity`, `ExpiredActivity`, `GameLinkActivity`, `MultiDnsActivity`, `ChatbotActivity`.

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
  - `GET https://painel.ricardtv.top/api.php?action=heartbeat&...&app_name=Play+Max&version_code=70009`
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
> 2. Antes de carregar as abas **Favoritos** ou **Histórico**, chamar `CloudSyncManager.syncFavoritesBlocking(context)` / `CloudSyncManager.syncProgressBlocking(context)` em `Dispatchers.IO` para garantir que itens salvos em outro aparelho apareçam imediatamente.
> 3. No `VodPlayerActivity` (ao pausar, sair ou periodicamente durante a reprodução), sempre passar por `WatchProgressHelper.saveProgress(...)`, que persiste localmente e envia o `POST /api/v2/progress` em thread separada sem travar a UI.

