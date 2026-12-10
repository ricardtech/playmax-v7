# Release Notes — Play Max v7.0.0

**Data:** 02/12/2026  
**Versão:** `7.0.0` (`versionCode = 70000`)  
**Artefatos Gerados e Validados:**
- `PlayMax_Mobile_v7.0.0.apk` (`com.ricardtech.playmax` · Label: `Play Max` · 14 MB · Assinado)
- `PlayMax_SmartTV_v7.0.0.apk` (`com.ricardtech.playmaxtv` · Label: `Play Max - SmartTV` · 14 MB · Assinado)

---

## Principais Entregas da Versão 7.0.0

1. **Migração Integral da Base Real v6.2.4 (Zero `.smali`)**
   - Todas as **17 Activities** e fluxos da versão `6.2.4` foram migrados para código-fonte puro Java/Kotlin (`175` arquivos `.java`, `1` `.kt`, `970` `.xml`, `3` `.kts`), totalizando **62.312 linhas** em **1.149 arquivos-fonte**.
2. **Dois Flavors Oficiais com Nomes e IDs Corretos**
   - **Mobile**: `com.ricardtech.playmax` exibindo **Play Max** após instalado.
   - **SmartTV**: `com.ricardtech.playmaxtv` exibindo **Play Max - SmartTV** após instalado.
3. **Identidade Visual & Splash Corrigidos**
   - Restauradas as logos originais da `6.2.4` (`PlayMax_Native_v6/build_apk/res/`) e o `banner_tv.png` correto (`PlayMax_SmartTV_v6/logos_proposta/horizontal/`), mantendo a splash com `260dp × 146dp` (`@drawable/splash_banner_tv`).
4. **Funcionalidades da v6.2.4 100% Preservadas**
   - Ativação exclusiva via endereço MAC (`LoginActivity` / `GerenciaAppRepository`), sem pedir usuário e senha.
   - Suporte a múltiplos perfis do painel (`ProfileSelectorActivity` com chave composta `username + serverUrl`).
   - Failover automático DNS1 → DNS2 (`DnsFallbackManager`), DoH customizado (`CustomDnsResolver`), Heartbeat 15s (`HeartbeatManager`), Medidor real de velocidade download/upload (`SpeedTestManager` / `UploadSpeedProbe`), Seletor de Qualidade (`LiveQualityDialog`), EPG XMLTV, TMDB, PiP e Telemetria **Aptabase**.

---

## Verificações Executadas

- **Testes Unitários:** `testMobileDebugUnitTest` e `testTvDebugUnitTest` aprovados na `srv01br` (`BUILD SUCCESSFUL`).
- **Build Release (R8 + Assinatura):** `assembleMobileRelease` e `assembleTvRelease` aprovados (`BUILD SUCCESSFUL`).
- **Inspeção `aapt2 dump badging`:** confirmados `com.ricardtech.playmax` (`Play Max`, `7.0.0`, `70000`) e `com.ricardtech.playmaxtv` (`Play Max - SmartTV`, `7.0.0`, `70000`).
- **Assinatura `apksigner verify`:** ambos os APKs verificados com certificado `CN=Ricard Tech, OU=Mobile and TV, O=Ricard Tech, L=Curitiba, ST=PR, C=BR` (`SHA-256: 3c8a6f8e2d5fc5fb70bfd7c729d7e0f19a5e54f52033ddbf2cbb495f2c1fdd19`).
- **Auditoria de Código:** `0` arquivos `.smali` no repositório.
