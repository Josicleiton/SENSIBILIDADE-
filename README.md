# GAMING FIX

App Android (Java) para preparar o aparelho para o Free Fire (`com.dts.freefireth`), com suporte a Root/Magisk e Shizuku.
Dispositivo de referência: Infinix Hot 60i, Android 15, XOS 15.1.2.

## Compilar

**Pelo GitHub (sem Android Studio):** faça push para `main`. A aba **Actions** compila o APK; baixe em *Artifacts > GAMING-FIX-debug-apk*.

**Localmente:** Android Studio (JDK 17) > abrir a pasta > *Build > Build APK(s)*. Ou, com Gradle 8.9: `gradle assembleDebug`.

## Permissões (AndroidManifest)

| Permissão | Motivo |
|---|---|
| `ACCESS_NETWORK_STATE`, `INTERNET` | Network Booster (Etapa 5) |
| `<queries>` | Ver se Free Fire, Magisk e Shizuku estão instalados |
| Root (via `su`) | Concedido em tempo de execução pelo Magisk |
| Shizuku | Concedido em tempo de execução pelo app Shizuku |

## Estado do projeto

Veja `docs/FUNCOES.md`. O projeto avança por etapas e cada função é classificada conforme o que realmente executa.
