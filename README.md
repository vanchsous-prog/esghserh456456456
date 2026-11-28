# Living Buddy AI 1.3.0 — Minecraft 1.21.11 / Fabric

## Этап 3: привязка друга к владельцу
- При первом взаимодействии с мобом (ПКМ пустой рукой) он привязывается к игроку.
- Имя моба меняется на `<Имя игрока>'s Buddy`.
- UUID владельца сохраняется в NBT мира.
- После перезахода друг помнит владельца.
- Если друг уже привязан, другие игроки не могут перехватить его.
- AI следования теперь выбирает владельца, а не случайного ближайшего игрока.
- Если моб ещё не привязан, он временно следует за ближайшим игроком.

## Призыв
```mcfunction
/summon living_buddy_ai:living_buddy ~ ~ ~
```
Затем подойди к нему и нажми ПКМ, чтобы стать владельцем.

## Что уже есть в предыдущих этапах
- 3D-модель и текстура компаньона.
- Базовый AI следования и прогулки.
- HUD-эмоции и реакции.
- Меню R и простые русские реакции на сообщения.
- Поиск руды/брёвен в области вокруг игрока (наблюдение, без автоматической добычи).

## Что ещё не готово
- Настоящее меню R пока меняет только локальный прототип задач, а не серверный AI моба.
- Отдельный инвентарь моба и добыча блоков не реализованы.
- Дом пока не сохраняется как точка маршрута.
- Глаза на 3D-модели пока статичные; синхронизированная анимация моргания будет следующим этапом.
- JAR не собран и не проверен запуском Minecraft в этой среде.

## Сборка
Нужен JDK 21 и Gradle. В корне проекта:
```bash
gradle build
```
JAR будет в `build/libs/`.


## Local AI chat prototype (1.4.0-local-ai)

The companion HUD face overlay is disabled. Unmatched Buddy-addressed chat messages are sent to a local Ollama instance only.

1. Install Ollama from its official website.
2. Run `ollama pull qwen2.5:3b`.
3. Start Ollama (`ollama serve`, if it is not already running).
4. In Minecraft chat, address Buddy using a phrase containing `Buddy`, `друг`, or a supported trigger.

Local endpoint: `http://127.0.0.1:11434/api/chat`. Model: `qwen2.5:3b`.

**Prototype limitations:** this version only provides local text replies. It does not yet execute mining, construction, inventory operations, or speech recognition/TTS. Voice integration requires a separate Plasmo Voice addon and local speech engines. Do not use this prototype as if it were an autonomous action agent.
