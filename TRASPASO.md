# TRASPASO — WortBlitz (contexto completo para otra IA o desarrollador)

> Léelo entero antes de tocar código. Última versión: **v1.6** (versionCode 7). Fecha: 2026-12-11.

## 1. Qué es y para quién
- Juego para aprender **alemán básico hablado**, hecho para **Gabriel** (hispanohablante, vive en Zaragoza). Responde siempre **en español**.
- Objetivo de Gabriel: hablar alemán básico en ~6 meses. Estudia con Duolingo hace 2 años, se considera "flojo", por eso el juego debe ser **adictivo pero que enseñe de verdad**.
- Contenido pedido: palabras más usadas, escribir de memoria, artículos der/die/das, escuchar, hablar, frases; presentarse, trabajo (mantenimiento en un hotel), charla diaria, sorprender a su novia, curiosidades graciosas.
- Es open source (MIT).

## 2. Arquitectura
- **Un solo archivo**: `www/index.html` (~1900 líneas, HTML+CSS+JS, sin dependencias). Es la fuente de verdad. `WortBlitz-juego-web.html` es la misma versión para claude.ai (con capacidades extra opcionales: `db` sincronización, `tts`, dictado, `sample` = chat con la IA "Lena").
- Estado en `localStorage` clave **`wortblitz_v2`** (objeto `S`).
- Android: **Capacitor 8** (`@capacitor/core, cli, android, local-notifications, preferences`). appId `com.wortblitz.aleman`. Gradle 8.14.3, SDK platform 36 / build-tools 36.0.0.
- Widget Android: `WortWidget.java`, `WidgetBridge.java` (plugin), layouts `wort_widget{,_s,_m,_row}.xml`, `res/xml/wort_widget_info.xml` (redimensionable 2–6 celdas, pensado para Samsung S25 Ultra). Comparte datos por SharedPreferences "CapacitorStorage": `wb_streak, wb_min, wb_goal, wb_day, wb_last, wb_freeze`.
- Tras editar `www/index.html`: `npx cap sync android` y recompilar.
- **Firma**: el keystore NO está en el repo. `build.gradle` lee `WB_STORE_FILE/WB_STORE_PASS/WB_KEY_ALIAS/WB_KEY_PASS` de `~/.gradle/gradle.properties`; sin ellas firma con debug. Gabriel tiene el keystore original (alias `wortblitz`); sin él no puede actualizar encima del APK ya instalado.

## 3. Mapa de `www/index.html`
| Qué | Dónde (buscar) |
|---|---|
| Vocabulario (484 palabras) | `const RAW=` formato `de\|es\|tema\|género\|literal`. Temas f,b,p,t,n,a,x,o,c,v,k,w,g,i,j,h,r,z. Género m/f/n/pl |
| Frases | `const SENT=[` |
| Verbos / conjugación | `const VERBS=[` |
| Temas (nombres y emojis) | `const THEMES=` |
| Misiones, ligas | `const MISSIONS=`, `const LEAGUES=` |
| Modos de juego | `const MODES={` (session, theme, boss, racha, crono, art, type, listen, speak, order, conj, zombie, fix) |
| Repetición espaciada | `INT=[0,6e5,864e5,3d,7d,16d,40d]`, `grade(k,ok,kind)`, `resting(w)` |
| Comparación tolerante | `function norm(s)` |
| Zombie Wörter | funciones `z*` (`zStart, zKill, zFail, zEnd, zInput, zEnter, zMsg, zSize, zRefill, zBagPick`) |
| Zombis de frases (v1.6) | `sW, gradeS, zSentPick, zSentRefill, sDistract`; tipo `"frase"` en `zSpawn`/`zKill`/`zFail`; registro propio `S.sw` |
| Registro de atención | `alogStart/alogAns/alogEnd`, `alogStats()`, `renderAtt()` |
| Meta diaria / notificaciones / widget | `goalMet()`, `streakDone()`, Capacitor LocalNotifications, `WidgetBridge` |

## 4. Reglas de diseño (decisiones del usuario — NO romper)
1. **Sin mejoras permanentes que faciliten el juego.** Solo cosméticos (monedas 🪙 permanentes). El oro 🔶 es solo de la partida. Los torres se desbloquean **aprendiendo** palabras (`TREQ`).
2. **Economía dura y pocos premios.** El único regalo diario es por completar la primera misión del día. Reducir, no aumentar, ganancias y precios.
3. **Palabra aprendida descansa**: escrita bien ≥3 veces (`s.tw`) → no aparece mientras `due>now`. Opción múltiple NO cuenta para descansar.
4. **No repetir palabras**: bolsa barajada (`Z.bag`), las falladas se reinsertan tras ~6.
5. **Nunca mostrar la respuesta** salvo que el jugador toque el zombi (`hint=3`, mitad de puntos).
6. **Distractores del mismo tipo** (con artículo si es sustantivo, frase con frase) — si no, se adivina por el artículo.
7. **Tolerancia al escribir**: mayúsculas/minúsculas, ä=a=ae, ö=o=oe, ü=u=ue, ß=ss, comas, puntos, apóstrofos y guiones se ignoran. En Difícil el artículo es obligatorio. (Efecto conocido: "schon"/"schön" colisionan.)
8. **El campo de zombis debe verse siempre con el teclado abierto**: sección `#zomb` en posición fija, flex en columna, `visualViewport`, ajuste `S.set.kbh`, factor `Z.k`.
9. Los avisos/toasts durante la partida van **arriba** (`.toast.top`) para no tapar opciones.
10. El modo "Invasión de palabras" se eliminó a propósito.
11. La racha solo sube si se cumple la **meta diaria en minutos** (10/15/30/60+).

## 5. Errores resueltos (no reintroducir)
- Hueco en el array `MISSIONS` (`},,`) rompía la carga ciertos días → render protegido con `if(!d)return""`.
- `zb.up` compartía objeto por defecto → copiar objeto.
- Zombi "eco" fallaba sin palabras conocidas → requiere ≥3 conocidas.
- En Capacitor `registerPlugin` no existe en JS plano → usar fallback `Capacitor.nativePromise`.

- **Zombis de frases (v1.6)**: desde la noche 3 sale como máximo 1 zombi `frase` a la vez (frase en español → escribes la alemana de `SENT`). Su progreso va en `S.sw[frase]={ok,ko,tw,b,due}`, **separado de `S.w`**: no cuenta para el descanso de palabras, ni para `mastCount`/cobertura, ni da bono de "palabra nueva". Descansa con la misma regla (3 escritas bien). En Fácil las opciones son otras frases del mismo tipo (pregunta/afirmación) y longitud parecida. La pista (tocar) muestra la frase por palabras y da ½ puntos. Las falladas no entran en el "Repaso de fallos" de palabras.

- **Hueco al bajar el teclado (v1.6)**: si `#zIn` sigue enfocado pero el teclado se cierra (gesto atrás), `zSize()` detecta que `visualViewport.height` vuelve a ~la altura completa tras haberse encogido (`zKbdSeen`) y pone `zKbd=false`; sin hueco vacío. La regla 8 no cambia.

## 6. Estado y límites
- Probado con jsdom (lienzo y Capacitor simulados) y en Chrome móvil simulado. **No probado en un Android real** (widget y notificaciones solo compilados y con manifest verificado).
- Chat Lena, sincronización en la nube y dictado solo funcionan dentro de Claude.
- El progreso de la app y el de la versión web de Claude NO se comparten (hay exportar/importar código en Ajustes).
- El % de "alemán cotidiano que entiendes" es aproximado.

## 7. Ideas pendientes (sin confirmar por el usuario)
Zombis solo audio, zombis de conjugación, plurales y casos, diálogos de supervivencia, mini lecturas, ampliar vocabulario a ~1000 palabras.

## 8. Cómo trabajar con Gabriel
Español, directo y breve (lo usa desde el móvil). Prueba antes de entregar. Entrega siempre el cambio completo (APK/archivo), no fragmentos. No cambies las reglas de la sección 4 sin preguntarle.
