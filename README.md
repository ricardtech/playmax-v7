# Play Max v7.3.0

<!-- ricardtech-metrics:start -->
<p align="center">
  <a href="https://github.com/alaxricardsilva/ricardtech-metrics">
    <img src="https://raw.githubusercontent.com/alaxricardsilva/ricardtech-metrics/main/charts/playmax-v7.svg" alt="Métricas do Repositório" />
  </a>
</p>
<!-- ricardtech-metrics:end -->

Aplicativo IPTV nativo para **Android Mobile** e **Smart TV (Android TV / Google TV / TV Box)**, migrado integralmente da base real **v6.2.4** para código-fonte puro **Java + Kotlin + XML/ViewBinding** (**0 arquivos `.smali`**), unificado em um único repositório com **2 Product Flavors** (`mobile` e `tv`).

---

## Arquitetura & Stack Tecnológica

- **Versão**: `7.3.0` (`versionCode = 70300`)
- **Namespace / Pacote Base**: `com.studio.gpcpro`
- **Build System**: Gradle `8.14.1` + Android Gradle Plugin (AGP) `8.8.2` + Kotlin `2.0.0`
- **SDK / JDK**: `compileSdk = 35` · `targetSdk = 34` · `minSdk = 21` · `jvmTarget = 17` (compilado com OpenJDK 21 Headless na `srv01br`)
- **UI & Navegação**: XML + ViewBinding + Material Components `1.12.0` + ConstraintLayout `2.2.0` + ViewPager2 `1.1.0` (sem Jetpack Compose, mantendo baixo consumo de RAM em TV Boxes com < 1 GB)
- **Player & Streaming**: AndroidX Media3 / ExoPlayer `1.5.1` (`media3-exoplayer`, `media3-exoplayer-hls`, `media3-ui`, `media3-datasource-okhttp`), `androidx.media:1.7.0`, Picture-in-Picture (`PipActionsHelper`), estatísticas em tempo real (`PlayerStatsHelper`), seletor de resolução (`LiveQualityDialog` + `LiveChannelCatalog`), EPG XMLTV (`EpgXmltvFallback`)
- **Rede, Segurança & DNS**: OkHttp `4.12.0` (`logging-interceptor`), Retrofit `2.11.0`, Gson `2.11.0` com `TypeAdapter`s lenientes, **DoH Anti-Bloqueio** (`CustomDnsResolver` + `CustomOkHttpDns` com Cloudflare/Google/OpenDNS/Padrão), **Failover DNS1 → DNS2** (`DnsFallbackManager`), criptografia de payload MAC (`MacEncoder`)
- **Autenticação & Perfis**: Acesso exclusivo via endereço MAC (`LoginActivity` + `GerenciaAppRepository` + `SplashActivity.ensureSessionFromGuim`), multiperfil com chave composta `username + serverUrl` (`ProfileSelectorActivity` + `ProfileManager` + `GuimProfileSync`) e sincronização em nuvem (`CloudSyncManager`)
- **Catálogo, TMDB & Busca Cruzada**: Integração TMDB (`TmdbClient`) para elenco e filmografia com **busca cruzada inteligente** (`CatalogCrossSearchHelper`) contra o catálogo IPTV em cache (abertura direta de filmes/séries disponíveis), qualidade padrão **`FHD` em SmartTV e Mobile** (`ChannelGroupPrefs`), **EPG opcional desativado por padrão** com aviso de hardware em *Configurações → Player* (`SettingsHelper`), diagnóstico de rede (`SpeedTestManager`, `SpeedTestDialog`), Heartbeat de sessão 15s (`HeartbeatManager`), telemetria **Aptabase** (`AptabaseClient` com `/api/v0/event` e `/api/v0/error`) e carregamento de imagens **Glide** `4.16.0`
- **Bibliotecas Nativas (JNI)**: `libricard_core.so` e `libstudiolib.so` (`arm64-v8a` e `armeabi-v7a`)

---

## Product Flavors

| Flavor | Application ID | Nome Instalado (`app_name`) | APK Gerado | Destino |
| :--- | :--- | :--- | :--- | :--- |
| `mobile` | `com.ricardtech.playmax` | **Play Max** | `Mobile_v7.3.0.apk` (15 MB) | Smartphones & Tablets Android |
| `tv` | `com.ricardtech.playmaxtv` | **Play Max - SmartTV** | `SmartTV_v7.3.0.apk` (15 MB) | Android TV / Google TV / TV Box |

---

## Métricas do Repositório

- **Total**: **63.375 linhas** de código em **1.150 arquivos-fonte** (`972` `.xml` · `176` `.java` · `1` `.kts` · `1` `.kt`)
- **Arquivos `.smali`**: `0`
- **Activities registradas no `AndroidManifest.xml`**: `17` (`SplashActivity`, `LoginActivity`, `ProfileSelectorActivity`, `HomeActivity`, `LiveChannelsActivity`, `LivePlayerActivity`, `VodBrowserActivity`, `VodDetailsActivity`, `VodPlayerActivity`, `SeriesBrowserActivity`, `EpisodeActivity`, `SearchActivity`, `SettingsActivity`, `ExpiredActivity`, `GameLinkActivity`, `MultiDnsActivity`, `ChatbotActivity`)

---

## Comandos de Build & Verificação (Build Runner `srv01br`)

```bash
# 1. Testes unitários (ambos os flavors)
android-build testMobileDebugUnitTest testTvDebugUnitTest

# 2. Gerar APKs Release assinados (mobile + tv)
android-build assembleMobileRelease assembleTvRelease

# 3. Validar assinatura e badging
/opt/android-sdk/build-tools/35.0.0/aapt2 dump badging PlayMax_Mobile_v7.0.5.apk
/opt/android-sdk/build-tools/35.0.0/apksigner verify --print-certs PlayMax_Mobile_v7.0.5.apk
```

Para detalhes arquiteturais completos e guia de reutilização para novos APKs, consulte [DOCUMENTACAO_PLAYMAX.md](DOCUMENTACAO_PLAYMAX.md).
