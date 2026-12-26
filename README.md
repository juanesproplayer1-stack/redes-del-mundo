# Redes del Mundo 🌐

App de Android liviana todo-en-uno que reúne **más de 70 redes sociales del mundo** en un solo lugar, con buscador, categorías, favoritas y opción para agregar redes personalizadas.

## 📲 Descargar APK

- **Archivo en este repositorio:** [`redes-del-mundo.apk`](./redes-del-mundo.apk) (Android 7.0+, firmado y verificado v2/v3).
- Para instalarlo, descargalo en tu teléfono y activá *Instalar apps desconocidas* si Android lo solicita.

## ✨ Características

- **+70 redes sociales de todo el mundo** organizadas por categoría:
  - **Principales:** Instagram, Facebook, X (Twitter), TikTok, Threads, Bluesky, Mastodon, Snapchat, Tumblr, BeReal, Nostr.
  - **Mensajería:** WhatsApp Web, Telegram Web, Messenger, Discord, Signal, LINE, Viber, KakaoTalk, Zalo, WeChat, Slack, Element.
  - **Video y Fotos:** YouTube, Twitch, Kick, Pinterest, Vimeo, Dailymotion, Rumble, Flickr, DeviantArt, VSCO, 500px, Kwai, Bigo Live.
  - **Comunidad y Foros:** Reddit, Quora, 9GAG, Hacker News, Stack Overflow, Lemmy, Goodreads, Meetup, Nextdoor, Product Hunt, Menéame, ForoCoches, Letterboxd.
  - **Trabajo y Creadores:** LinkedIn, GitHub, GitLab, Behance, Dribbble, Medium, Substack, Patreon, Ko-fi.
  - **Asia y Mundo:** Weibo, Xiaohongshu, Bilibili, Zhihu, Douban, Douyin, VK, OK.ru, Pixiv, Ameba, Naver Café, ShareChat, Moj, XING.
  - **Música y Audio:** Spotify, SoundCloud, Bandcamp, Last.fm, Mixcloud, Clubhouse.
- **Buscador instantáneo** por nombre, país o categoría.
- **Favoritas (★)** guardadas en el dispositivo y mostradas primero.
- **Redes personalizadas (+ Agregar):** sumá cualquier otra página o foro que quieras.
- **Navegador integrado** con barra superior (`← Inicio`, título, recargar `↻`, abrir en navegador externo `↗`), progreso de carga, subida de archivos y cookies persistentes.

## ⚠️ Nota importante

Algunas plataformas restringen el inicio de sesión mediante Google/Apple SSO dentro de `WebView` embebidos. Si pasa eso, tocá el botón **↗** en la barra superior para abrir la red en tu navegador externo.

## 🛠️ Compilar desde cero

Requiere Java 11+ y Android SDK (`build-tools;35.0.0`, `platforms;android-35`):

```bash
chmod +x build-apk.sh
./build-apk.sh
```
