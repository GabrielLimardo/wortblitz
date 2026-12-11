# WortBlitz ⚡ — aprende alemán jugando

Juego open source para aprender alemán básico hablado (pensado para hispanohablantes). Vocabulario más usado, artículos *der/die/das*, escritura de memoria, escucha, pronunciación y frases reales para el día a día.

<p align="center">
  <img src="docs/screenshots/inicio.png" width="250" alt="Inicio">
  <img src="docs/screenshots/zombie-menu.png" width="250" alt="Menú Zombie Wörter">
  <img src="docs/screenshots/zombie-juego.png" width="250" alt="Zombie Wörter en juego">
</p>

## Características
- 🧟 **Zombie Wörter**: tower defense en el que escribes la palabra en alemán para eliminar zombis. Fácil (opción múltiple), Normal (escribir) y Difícil (con artículo). Elige categoría.
- 💬 Zombis de frases (desde la noche 3): escribe la frase completa en alemán.
- 🧠 Repetición espaciada: las palabras que escribes bien varias veces "descansan" un tiempo.
- 🎯 Sesión del día, misiones, ligas, racha por minutos diarios (10/15/30/60+).
- 🎨 Artículo blitz, ⌨️ escribir de memoria, 🎧 escuchar, 🗣️ hablar, 🧩 ordenar frases, 🔁 conjugar.
- 🙋 Frases para presentarte, trabajo, charla diaria, ❤️ pareja y 😂 expresiones graciosas con traducción literal.
- 🧠 Registro de atención: descubre cuándo y por qué pierdes el foco.
- Los premios solo son cosméticos: nada hace el juego más fácil.
- Android (Capacitor) con notificaciones y widget redimensionable.

## Probarlo
Abre `www/index.html` en el navegador (móvil o PC). No necesita instalar nada.

## Compilar el APK
1. Instala Node.js y Android Studio.
2. `npm install` y `npx cap sync android`
3. Abre `android/` en Android Studio → *Build → Build APK(s)*.
4. Para firmar la versión release, define `WB_STORE_FILE`, `WB_STORE_PASS`, `WB_KEY_ALIAS` y `WB_KEY_PASS` en `~/.gradle/gradle.properties` (sin ellas se firma con la llave debug).

## Estructura
- `www/index.html`: todo el juego (HTML/JS/CSS en un archivo).
- `android/`: proyecto Android (widget y notificaciones).
- `WortBlitz-juego-web.html`: versión para Claude (con chat IA, voz y sincronización).

## Contribuir
Pull requests bienvenidos: más vocabulario, frases, modos de juego, traducciones.

## Licencia
[MIT](LICENSE)
