# AGENTS.md — GameVision (es.androidtfm.gamevision)

Guía completa para agentes y desarrolladores que trabajen en este repositorio.
El avance por fases está en [`.control/roadmap.md`](.control/roadmap.md).
El estado previo a la modernización está congelado en [`docs/previous-repo-state.md`](docs/previous-repo-state.md).
Todo lo que se hizo, commit a commit, está en [`docs/upgrade-2026-changelog.md`](docs/upgrade-2026-changelog.md).

## 0. Propietario y forma de trabajar

- **Propietario:** Alejandro Olivares Escapa (León, España). Llamarlo "My G".
- **Idioma y tono:** siempre en español; los tecnicismos se quedan en inglés. Tono serio y
técnico, directo pero explicativo; jocoso solo si él abre la puerta.
- **Rigor sobre halagos:** sin adulaciones ni asentimientos por cortesía; si algo está mal o es
mejorable, decirlo con datos.
- **Excelencia:** buscar la solución correcta y bien hecha, no solo que funcione; señalar causas
raíz, riesgos y trade-offs que él no haya mencionado.
- **Alcance y autonomía:** proyecto personal en modo alta autonomía — ejecutar y explicar después.
Preguntar solo ante decisiones de diseño con varias salidas razonables. Nada de refactors fuera
de alcance ni comentarios existentes reformulados.
- **Acciones irreversibles** (`push --force`, `reset --hard`, borrados de ramas/datos): confirmar
siempre, incluso con orden explícita.

## 1. Qué es esta app

App Android 100% Jetpack Compose (cero layouts XML) para consultar videojuegos
(RAWG API), noticias de videojuegos (NewsAPI) y gestión social entre usuarios
(Firebase Auth + Firestore). Originalmente un TFM (enero 2025), modernizada
íntegramente en septiembre 2026.

- **Paquete raíz:** `es.androidtfm.gamevision`
- **Idioma del código/comentarios:** español (mantener en nuevos cambios)

## 2. Comandos esenciales (Git Bash / Windows)

```bash
export JAVA_HOME="/c/Program Files/Android/Android Studio/jbr"   # JDK 21; NO usar ~/.jdks/ms-17.0.17 (corrupto)
./gradlew assembleDebug            # APK debug
./gradlew testDebugUnitTest        # tests unitarios
./gradlew connectedDebugAndroidTest # tests UI (requiere emulador/dispositivo)
./gradlew assembleRelease          # APK release R8 (~7,5 MB; sin firmar si no hay keystore)
```

- `local.properties` (gitignored) contiene: `sdk.dir`, `newsApiKey`, `rawgApiKey`,
  `steamProxyUrl` (sin él, las llamadas a Steam lanzan excepción) y opcionalmente `storeFile/storePassword/keyAlias/keyPassword`.
- `app/google-services.json` es un **placeholder** (gitignored). Para runtime
  (Auth/Firestore/Google Sign-In) hay que poner el real de la consola de Firebase.

### Verificación: lo que NO te dice el verde

- **`testDebugUnitTest` puede salir `UP-TO-DATE`** si otra sesión ya compiló y nada cambió. Los
  números reales están en `app/build/test-results/testDebugUnitTest/*.xml`; no te fíes del resumen.
- **El verde de los unitarios no cubre Firestore.** Son lógica pura (Utils y ViewModels con fakes);
  la integración está en `SocialIntegrationTest` (instrumentado, contra Firestore real con cuentas
  QA) y solo cubre parte de `SocialRepository` y `LibraryRepository`. Compilar y ver verde no prueba
  el modelo de datos: verifica en emulador (`connectedDebugAndroidTest` o a mano con el usuario QA).
- **`firebase-tests/rules.test.mjs` NO descubre reglas nuevas.** Es un script lineal con checks
  explícitos. Si tocas `firebase/firestore.rules` **sin añadir su check**, la suite sigue pasando
  probando una versión que ya no es la que corre. Es la trampa más cara del repo: ya hizo que se
  diera por cerrado D-S2 con una regla abierta.
- **Los emuladores necesitan `java` en PATH**: `export PATH="/c/Program Files/Android/Android Studio/jbr/bin:$PATH"`
  además de `JAVA_HOME`. Si no, `firebase emulators:exec` falla al arrancar.
- **Las reglas de Firestore no se despliegan sin suite verde.** Ya corre contra datos reales.

### Desplegar las reglas de Firestore

```bash
node scripts/deploy-rules/deploy-rules.js <ruta-service-account.json>            # dry-run
node scripts/deploy-rules/deploy-rules.js <ruta-service-account.json> --commit   # despliega
```

**No uses `firebase deploy`.** Con la service key falla en el pre-flight (403 sobre
`serviceusage.googleapis.com`, permiso que no tiene) **antes** de tocar las reglas, y el error
hace pensar que la key no sirve: sí sirve, le sobra un paso. El script usa la Rules API directa.

Dos detalles que cuestan intentos si no los sabes:

1. **El release de Firestore se llama `cloud.firestore`.** Crear un release con otro nombre parece
   un despliegue correcto y **no lo es**: Firestore sigue sirviendo las reglas viejas.
2. **El PATCH envuelve el cuerpo**: `{ release: { name, rulesetName } }`, y **sin** `updateMask`.
   Un Release a secas devuelve `400 Unknown name "rulesetName": Cannot find field`.

Los rulesets son inmutables y no se borran: el anterior queda como rollback (el script lo imprime).

## 3. Toolchain y restricciones de versiones (crítico)

Definido todo en `gradle/libs.versions.toml` (única fuente de verdad, sin versiones
hardcodeadas en build files).

| Componente | Versión |
|---|---|
| Gradle | 9.6.0 |
| AGP | 9.4.1 (con **KGP externo** + palancas de transición — ver nota) |
| Kotlin | **2.4.20** (KGP externo; plugins compose y serialization 2.4.20) |
| KSP | 2.3.12 (KSP2) |
| Compose BOM | 2026.09.00 (Compose 1.12.1, Material3 1.4.0) |
| compileSdk / targetSdk / minSdk | 37 / 36 / 33 |
| Java | 17 (compilación con JDK 21 del JBR) |
| Hilt | 2.60.1 · Room 2.8.5 · Retrofit 2.12.0 · Coil 3.6.3 · credentials 1.6.0 · googleid 1.2.1 |

**Transición de toolchain (ADR-0004, 29/09/2026):** el proyecto compila con **KGP externo
(Kotlin 2.4.20)** y las palancas `android.builtInKotlin=false` + `android.newDsl=false`
(modo DSL legacy; ambas se ELIMINAN en AGP 10). Coil y googleid ya están desbloqueados.
- El aviso `Deprecated 'org.jetbrains.kotlin.android' plugin usage` es esperado en transición.
- Los avisos `DEPRECATED_DSL` se silencian con `android.sync.suppressAgpWarnings=DEPRECATED_DSL`.
- **Retorno a built-in:** cuando haya AGP estable con Kotlin integrado ≥2.4, quitar las dos
  palancas + el plugin KGP y re-verificar (checklist en ADR-0004).

**Dagger KSP** no acepta parámetros con valor por defecto en constructores `@Inject`
("should contain exactly one @Inject constructor"). Si un preview necesita instanciar el
ViewModel, añade un constructor secundario sin argumentos, como en `SearchViewModel` y
`NewsViewModel`.

## 4. Arquitectura

```
app/src/main/java/es/androidtfm/gamevision/
├── GameVisionApplication.kt        @HiltAndroidApp
├── MainActivity.kt                 @AndroidEntryPoint; edge-to-edge; MainScreen
├── di/
│   └── AppModule.kt                Singletons: Firestore (caché offline explícita), Auth,
│                                   analítica, APIs Retrofit, Room + GameCatalog,
│                                   CredentialManager, webClientId, ThemeDataStore,
│                                   RecoFeedbackStore, SessionPreferences, CoroutineScope
├── data/
│   ├── model/                      UserProfile · Social.kt (Friend, ChatMessage, FeedEntry,
│   │                               GameList, FollowEdge, MilestoneTypes) · TopGame
│   ├── social/                     SocialLogic.kt — lógica PURA de F2 (JUnit): VisibilityLogic,
│   │                               FollowLogic, FeedQueryPlanner (chunks, merge, orden,
│   │                               filterBlocked), MilestonePlanner, ListProgress, PostComposer
│   ├── session/                    SessionState (Anonymous|Guest|LoggedIn(uid, email)) ·
│   │                               SessionRepository (SSOT de sesión + Auth + CredentialManager) ·
│   │                               SavedPassword
│   ├── repository/                 UserRepository (perfil, amigos, muro; Result) ·
│   │                               SocialRepository (seguir, feed, me gusta, bloqueo, listas) ·
│   │                               UserIndexPlan (lógica pura de los índices inversos)
│   ├── library/                    LibraryRepository · LibraryModels · LibraryFilters ·
│   │                               RatingUtils · DiaryUtils · StatisticsUtils · Platforms ·
│   │                               RecommendationEngine · RecoFeedbackStore · RewindUtils ·
│   │                               TopGamesLogic
│   ├── steam/                      SteamRepository · SteamModels (vía proxy, `steam-worker/`)
│   ├── notifications/              RewindNotifier · RewindAviso · RewindAvisoWorker
│   ├── hltb/                       HltbClient (aíslado, reintentos) · HltbModels · HltbRepository
│   ├── storage/                    ProfileImageStorage (foto en profile_images/{uid}) ·
│   │                               ShareImageStorage (póster del Rewind, en caché)
│   ├── analytics/                  AnalyticsLogger · FirebaseAnalyticsLogger
│   ├── catalog/                    GameCatalog (interfaz) · CatalogGame · CachedGameCatalog
│   │   ├── rawg/                   RawgGameCatalog ← implementación actual
│   │   └── local/                  CatalogDatabase (Room, v2) · GameDao · GameEntity ·
│   │                               SearchCacheEntity · HltbCacheEntity · Converters
│   └── (modelos de biblioteca en LibraryModels.kt)
├── datastore/
│   ├── DataStoreSettings.kt        ThemeDataStore (tema claro/oscuro, Preferences)
│   ├── RecentGamesStore.kt         vistos recientemente (local)
│   └── SessionPreferences.kt
├── retrofit/
│   ├── RetrofitInstance.kt         clientes RAWG, NewsAPI, CheapShark y proxy de Steam + Json
│   ├── CheapSharkService.kt        precios (sin clave)
│   ├── GameApiService.kt           RAWG: searchGames, getGameDetails (key en BuildConfig)
│   ├── NewsApiService.kt           NewsAPI: getEverything
│   ├── GameDAO.kt                  DTOs RAWG @Serializable (Game, ApiResponse…)
│   └── NewDAO.kt                   DTOs NewsAPI @Serializable (New, Article, Source)
├── viewmodel/
│   ├── UserViewModel.kt            @HiltViewModel; identidad, perfil en vivo, formularios
│   ├── LibraryViewModel.kt         @HiltViewModel; biblioteca, diario, stats, HLTB, recientes
│   ├── SocialViewModel.kt          @HiltViewModel; feed, seguir, moderación, listas, amigos, muro
│   ├── SteamViewModel.kt           @HiltViewModel; vinculación y sincronización de Steam
│   ├── GoogleViewModel.kt          @HiltViewModel; Credential Manager
│   ├── NewsViewModel.kt            @HiltViewModel; filtrado/ordenado de noticias
│   ├── SearchViewModel.kt          @HiltViewModel; búsqueda y detalles de juegos
│   └── ThemeViewModel.kt           @HiltViewModel; tema claro/oscuro (DataStore + scope inyectable)
├── ui/navigation/
│   ├── NavHost.kt                  NavHost compose + grafo de rutas (ver §5)
│   └── BottomBarNavigation.kt      AppScaffold: dock flotante en compacto, rail en ancho
├── ui/designsystem/                tema, tokens y componentes (ver §8)
├── ui/views/composables/           pantallas @Composable (ver §5)
├── User.kt                         modelo ligero de usuario
└── res/                            drawable (logos vectoriales), values, xml (backup rules)
```

**Flujo de datos (SSOT):** Pantalla (Composable) → ViewModel (StateFlow) →
repositorios. La identidad tiene UNA sola fuente y es el **uid** (ADR-0008):
`SessionRepository.sessionState` → `UserViewModel.currentUid`. El email es solo un campo del
perfil: `email_index/{email}` y `usernames/{username}` son índices inversos, no identidad.
Cualquier código que use el email como id de documento falla con `PERMISSION_DENIED`.
El perfil tiene UNA sola fuente: `UserViewModel.profile`, un flujo EN VIVO del
documento de Firestore (`addSnapshotListener`) que se re-suscribe al cambiar de
usuario y actualiza todas las pantallas sin refetch manual.

Reglas de la capa de datos:
- Todos los métodos del repositorio devuelven `Result`: nunca se traga un error.
- Las operaciones de sesión/perfil corren en `viewModelScope`, NUNCA en el
  scope de la pantalla (al abrirse la sesión la pantalla sale de composición y
  una corrutina suya se cancelaría a mitad de operación).
- `formFields` es SOLO estado de entrada del formulario, jamás identidad.

## 5. Rutas de navegación (NavHost.kt)

`main` (arranque sin sesión) · `login` · `register` · `passrecover` · `onboarding` ·
`home` · `news` · `gameSearch` · `gameDetails/{gameId}` · `gamelist` · `diary` ·
`stats` · `rewind` · `social` · `publicProfile/{uid}` · `friendlist` · `profile` ·
`editProfile` · `ajustes` · `steam`.

Con sesión iniciada, `MainActivity` navega a `home` (o a `onboarding` si falta) y saca
`main` de la pila. Es el único punto de navegación post-login: no añadir otro.
Barra (`AppScaffold`): invitado `news` y `gameSearch`; autenticado `home`,
`gameSearch`, `gamelist`, `social` y `profile`.

## 6. Estado actual

El detalle y la verificación de cada fase viven en `docs/roadmap/fase-N-*.md`
([fase 2](docs/roadmap/fase-2-social.md), [fase 3](docs/roadmap/fase-3-wow.md)); el resumen, en
`.control/roadmap.md`.

- Pendiente: trazas de android-profiler y baseline profiles (diferidos a F4, D-T4).
- Release firmado y arrancado en emulador (D-R1). Sin keystore en `local.properties` sale sin
  firmar: ver `docs/release-signing.md`.

## 7. Convenciones para futuros cambios

1. **Nuevas versiones → solo `libs.versions.toml`.** Nunca hardcodear en build files.
2. **Secrets → `local.properties` + BuildConfig** (`NEWS_API_KEY`, `RAWG_API_KEY`,
   `STEAM_PROXY_URL`, keystore). Nunca en código fuente ni en el repo.
3. **Inyección:** dependencias nuevas → `AppModule`; ViewModels nuevos →
   `@HiltViewModel` + `@Inject` primario (secundario sin args solo si lo usa un preview).
4. **Red:** DTOs nuevos → `@Serializable` + `@SerialName` + **default en todos los
   campos** (parseo tolerante). Nada de Gson (eliminado).
5. **UI:** Material 3 exclusivamente (Material 2 eliminado). Edge-to-edge: el
   fondo llega al borde; insets vía `windowInsetsPadding(WindowInsets.systemBars)`
   dentro del `Surface` de `MainScreen` — no reaplicar padding doble.
6. **Iconos de barras del sistema:** solo `SystemBarAppearance` (claro/oscuro).
   `window.statusBarColor` está deprecado — no reintroducirlo.
7. **Tests:** unit tests en JVM con fakes manuales (interfaces Retrofit /
   UserRepository); DataStore requiere scope inyectable + esperas en tiempo real
   (ver ThemeViewModelTest). Coroutines-test 1.11: `collect { }` lleva lambda.
8. **Backup:** reglas en `res/xml/data_extraction_rules.xml` + `backup_rules.xml`.
   Ojo: el dominio `database` no admite paths de directorio (lintVital lo marca fatal).
9. Commits convencionales (`build:`, `refactor:`, `feat:`, `test:`, `docs:`,
   `fix:`) en español o inglés, con cuerpo explicando el porqué.

## 8. Design system (fase UI 2026)

**`DESIGN.md` es la fuente única de verdad visual** (leerlo antes de tocar UI):
galería limpia, un único acento interactivo (Action Blue; Sky Blue en oscuro) e
Inter (Google Fonts provider, certs en `res/values/font_certs.xml`). Decisión en
ADR-0010. `docs/ui-redesign-2026-proposals.md` es histórico.

- **`ui/designsystem/`**: `GameVisionTheme` (marca + Material You opt-in),
  `GVTypography`, `GVShapes`, `GVSpacing`, `GVMotion`, `GVSharedTransition`
  (shared elements por CompositionLocals, no-op seguro en previews) y
  componentes: GameCover, RatingBadge, FriendAvatar, GVSkeleton, EmptyState,
  GVButton, GVChip, GVSearchField, GVScreenHeader, OfflineBanner.
  `GameCard.kt` y `NewsCard.kt` de `components/` no se usan: ver `DESIGN.md` §6
  antes de tocarlos.
- **Reglas UI**: cero spinners (solo skeletons), cero Material 2, cero
  gradientes decorativos, elevación por tono de superficie, un solo spot de
  color por pantalla. `SharedTransitionLayout` envuelve el NavHost en
  `MainActivity`; claves de shared element: `"cover-{gameId}"`.
- **Pendiente**: Fase 4 restante: list-detail con Navigation 3 (`ListDetailSceneStrategy`)
  — nav3 1.2.0 estable existe y su metadato es compatible en principio; migración
  atómica de todas las rutas de §5 a NavKeys (ver skill `navigation-3`). El área de
  navegación adaptativa (barra↔rail, `AppScaffold`) ya está implementada y
  validada en emulador.

## 8bis. Trampas vistas en emulador

- Los roles `secondaryContainer` y `surfaceContainer*` que no se definan en `GVTheme` heredan el
  tono lavanda del baseline M3. Al tocar el tema, definir la familia de superficies completa.
- `NavigationSuiteScaffold` (1.4.0) ya no pasa `PaddingValues` al contenido: `AppScaffold` usa
  doble camino (Scaffold+barra en compacto, suite+rail en ancho medio/expandido).
- Si el AVD android-36 falla con "failed to create encrypt partition", le falta
  `encryptionkey.img` (se copia de android-36.1).

## 9. Próxima frontera (acordado con el propietario)

La capa de datos y el design system están listos; el trabajo de UI continúa
sobre `ui/views/composables/` consumiendo el design system (pendiente
descomponer a fondo SearchScreen y SocialScreen). Skills locales en
`.zcode/skills/` (styles, navigation-3, adaptive, etc.).
Skills instaladas solo a nivel de proyecto, nunca global.

<!-- ACP:INICIO -->
## Estado del proyecto (.control/)
- Al terminar una tarea de `.control/roadmap.md`, márcala `[x]` en el mismo commit que el trabajo y actualiza `Ahora`, `Siguiente` y `Actualizado`.
- Si el plan cambia (fase nueva, dividida o descartada), edita el roadmap y di el motivo en el mensaje del commit.
- Un plan de fase empieza por `Fase: <id>`; añade `Plan: plans/<fichero>` bajo la fase y haz commit del plan.
- No marques nada como hecho sin commit. Formato: primera línea de `.control/roadmap.md`.
<!-- ACP:FIN -->
