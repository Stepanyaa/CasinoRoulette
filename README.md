# CasinoRoulette — Free Modern Casino Plugin for Minecraft! 🎰💎

Bring the atmosphere of a casino to your Minecraft server with **CasinoRoulette** — a configurable, GUI-driven entertainment plugin featuring Roulette, Slots, Crash, Mines, Dice, Fortune Wheel, Daily Wheel, statistics, leaderboards, and flexible in-game economy support.

Create an engaging experience for your players with animated menus, configurable rewards, multiple game modes, and support for modern Bukkit-based server software.

> ⚠️ **DISCLAIMER**
>
> CasinoRoulette is designed for virtual in-game entertainment only.
> The project does not support real-money gambling. All currencies and rewards are intended exclusively for Minecraft gameplay.

## 🚀 Why CasinoRoulette?

- 🎰 **Multiple games** — Roulette, Slot Machine, Crash, Mines, Dice, Fortune Wheel, and Daily Wheel
- 🖥️ **Modern inventory GUIs** — Interactive menus, animations, sounds, and configurable items
- 💰 **Flexible economy support** — Vault, PlayerPoints, Item Economy, or built-in Internal Economy
- ⚙️ **Highly configurable** — Bet limits, payouts, multipliers, rewards, menus, messages, and sounds
- 📊 **Player statistics & leaderboards** — Track activity, winnings, games, and rankings
- 🔌 **PlaceholderAPI support** — Display casino statistics in scoreboards, holograms, chat, and more
- 🌍 **10-language support** — Automatic player language detection and customizable translations
- 🛡️ **Permissions & limits** — Control access to games, leaderboards, statistics, and betting limits
- ⚡ **Folia support** — Dedicated region-aware and asynchronous scheduling
- 🔧 **Economy setup** — Configure your preferred economy provider through server setup

---

## 🎲 Available Games

### 🔴 Roulette
- Interactive roulette GUI with multiple betting options
- Inside and outside bets
- Configurable bet limits and payouts
- Animated game flow and visual feedback
- Configurable zero payout
- Recent results and hot/cold number statistics

### 🎰 Slot Machine
- Animated slot-machine gameplay
- Configurable symbols, rewards, and chances
- Sounds and visual effects
- Flexible economy integration

### ✈️ Crash Game
- Watch the multiplier increase
- Cash out before the crash
- Automatic cashout at a configurable multiplier
- Configurable game behavior and rewards

### 💣 Mines
- Interactive 5×5 game board
- Configurable number of mines
- Increasing multipliers as players reveal safe tiles
- Manual cashout
- Configurable game settings and rewards

### 🎲 Dice
- Over, Under, and Exact Number predictions
- Configurable game parameters
- Interactive GUI gameplay

### 🎡 Fortune Wheel
- Choose a color, select a bet, and spin the wheel
- Configurable colors, limits, and payouts
- Animated GUI experience

### 🎁 Daily Fortune Wheel
- Daily rewards for active players
- Configurable prizes and cooldowns
- A convenient way to reward regular players

---

## ⚡ Platform & Version Support

| Platform | Status |
|---|---|
| Spigot | ✅ Supported |
| Paper | ✅ Supported |
| Purpur | ✅ Supported |
| Bukkit-based forks | ✅ Supported |
| Folia | ✅ Supported |
| Sponge / SpongeVanilla | ⚠️ Experimental |

**Minecraft versions:** `1.16.5 – 26.3`

**Java requirement:** Java 21+ for modern Bukkit-based servers. Older Minecraft versions may require a Java runtime appropriate to the server version.

### ⚡ Folia Support

CasinoRoulette includes a Folia-aware scheduler system.

- Region-aware task scheduling
- Entity-specific scheduling
- Global region scheduling
- Dedicated asynchronous task scheduling
- Folia-compatible GUI operations and animations
- Improved handling of delayed tasks and player-related operations

The plugin distinguishes Paper from Folia and uses the appropriate scheduler implementation for each platform.

### ⚠️ Sponge Status

Sponge support is currently **experimental**.

The plugin can be detected and launched by Sponge / SpongeVanilla, and its data/configuration directory is created correctly. However, the Sponge implementation is not fully playable yet: commands, GUI interaction, and inventory clicks are still under development.

> Do not use Sponge support on a production server yet.
> Full Sponge compatibility is planned for future updates.

---

## 📦 Dependencies

| Plugin / Service | Status | Purpose |
|---|---|---|
| [Vault](https://www.spigotmc.org/resources/vault.34315/) | Optional | Economy bridge |
| Vault-compatible economy plugin | Optional | Server balance integration |
| PlayerPoints | Optional | Alternative point-based economy |
| PlaceholderAPI | Optional | Casino placeholders |
| Internal Economy | Built-in | Independent internal currency |
| Item Economy | Built-in integration | Item-based currency |

---

## 🌍 Available Languages

CasinoRoulette includes 10 language files:

- 🇬🇧 English
- 🇷🇺 Russian
- 🇩🇪 German
- 🇫🇷 French
- 🇹🇷 Turkish
- 🇵🇱 Polish
- 🇧🇷 Portuguese (Brazil)
- 🇪🇸 Spanish
- 🇮🇹 Italian
- 🇺🇦 Ukrainian

**Automatic language detection:**
- Detects each player's client language independently
- Supports automatic language selection
- Allows administrators to force a server-wide language
- Language files can be edited and customized

---

## ⚙️ Configuration & Customization

Configure nearly every part of your casino:

- Minimum and maximum bet amounts
- Game payouts and multipliers
- Roulette settings and zero payout
- Mines board and mine count
- Dice game settings
- Crash automatic cashout
- Wheel rewards and daily rewards
- Economy mode and currency names
- GUI titles, items, lore, and layouts
- Messages and sounds
- Game availability
- Player betting limits
- Leaderboard categories
- Language files

### Economy Setup

Choose your preferred economy provider:

- **AUTO** — Automatically selects an available economy provider
- **VAULT** — Uses your Vault-compatible economy
- **PLAYERPOINTS** — Uses PlayerPoints
- **ITEM** — Uses an item-based economy
- **INTERNAL** — Uses the built-in economy

---

## 📋 Commands

| Command | Description | Permission |
|---|---|---|
| `/casino` | Open the main casino menu | Default |
| `/casino mines` | Open Mines | Default |
| `/casino dice` | Open Dice | Default |
| `/casino wheel` | Open the Fortune Wheel | `casino.wheel` |
| `/casino daily` | Open the Daily Wheel | `casino.dailywheel` |
| `/casino top` | Open the leaderboard | `casino.leaderboard` |
| `/casino leaderboard` | Open the leaderboard | `casino.leaderboard` |
| `/casino stats` | View casino statistics | `casino.stats` |
| `/casino reload` | Reload plugin configuration | `casino.reload` |
| `/dailywheel` | Open the Daily Fortune Wheel | `casino.dailywheel` |

---

## 🔐 Permissions

| Permission | Description | Default |
|---|---|---|
| `casino.admin` | Full administrative access | OP |
| `casino.reload` | Reload configuration and messages | OP |
| `casino.update.notify` | Receive update notifications | OP |
| `casino.limit.vip` | Increased betting-position limit | false |
| `casino.limit.admin` | Maximum betting-position limit | false |
| `casino.leaderboard` | Access casino leaderboards | true |
| `casino.stats` | View casino statistics | true |
| `casino.wheel` | Use the Fortune Wheel | true |
| `casino.dailywheel` | Use the Daily Wheel | true |
| `casino.placeholders` | PlaceholderAPI integration | true |

---

## 💡 Development & Support

CasinoRoulette is actively being improved.

- Found a bug or have a suggestion? → Join our [Discord](https://discord.gg/72mzBTckKC)
- Want to help translate the plugin? → Contact us on Discord
- Want to contribute? → Visit [GitHub](https://github.com/Stepanyaa/CasinoRoulette)

**License:** MIT

---

### ⚠️ Important Reminder

CasinoRoulette is designed exclusively for Minecraft server entertainment.

All currencies and rewards are virtual in-game resources and are not intended for real-money gambling.

**Enjoy responsibly and have fun!** 🎉

---

<details>
<summary><strong>Русская версия (Russian version) ▼</strong></summary>

# CasinoRoulette — Современный бесплатный плагин для Minecraft! 🎰💎

Добавьте атмосферу казино на свой Minecraft-сервер с помощью **CasinoRoulette** — настраиваемого плагина с GUI-меню, рулеткой, слот-машиной, Crash, Mines, Dice, колёсами удачи, статистикой, таблицами лидеров и гибкой системой внутриигровой экономики.

Создайте увлекательный игровой опыт для своих игроков с анимациями, звуками, наградами и поддержкой современных Bukkit-серверов.

> ⚠️ **ВАЖНОЕ ПРЕДУПРЕЖДЕНИЕ**
>
> CasinoRoulette создан исключительно для виртуального развлечения внутри Minecraft.
> Все валюты и награды предназначены только для игрового процесса. Проект не поддерживает азартные игры на реальные деньги.

## 🚀 Почему CasinoRoulette?

- 🎰 **Множество игр** — Roulette, Slot Machine, Crash, Mines, Dice, Fortune Wheel и Daily Wheel
- 🖥️ **Современные GUI-меню** — интерактивные интерфейсы, анимации, звуки и настраиваемые предметы
- 💰 **Гибкая поддержка экономики** — Vault, PlayerPoints, Item Economy или встроенная Internal Economy
- ⚙️ **Глубокая настройка** — лимиты, выплаты, множители, награды, меню, сообщения и звуки
- 📊 **Статистика и таблицы лидеров** — отслеживание активности, выигрышей, игр и рейтингов
- 🔌 **PlaceholderAPI** — вывод данных в скорбордах, голограммах, чате и других плагинах
- 🌍 **10 языков** — автоматическое определение языка игрока
- 🛡️ **Права и лимиты** — настройка доступа к играм, статистике, таблицам лидеров и ставкам
- ⚡ **Поддержка Folia** — регионально-безопасная система планировщиков
- 🔧 **Настройка экономики** — выбор подходящего экономического провайдера

---

## 🎲 Доступные игры

### 🔴 Рулетка
- Интерактивное GUI-меню рулетки
- Внутренние и внешние ставки
- Настраиваемые лимиты и выплаты
- Анимации и визуальные эффекты
- Настраиваемая выплата за ноль
- Последние результаты и статистика горячих/холодных чисел

### 🎰 Слот-машина
- Анимированный игровой автомат
- Настраиваемые символы, награды и шансы
- Звуки и визуальные эффекты
- Поддержка разных систем экономики

### ✈️ Crash Game
- Следите за ростом множителя
- Забирайте выигрыш до краха
- Автоматический вывод при заданном множителе
- Настраиваемые параметры игры и награды

### 💣 Mines
- Игровое поле размером 5×5
- Настраиваемое количество мин
- Увеличение множителя при открытии безопасных клеток
- Возможность забрать выигрыш вручную
- Настройки игрового процесса и наград

### 🎲 Dice
- Режимы Over, Under и Exact Number
- Настраиваемые параметры игры
- Интерактивный игровой интерфейс

### 🎡 Колесо удачи
- Выберите цвет, сделайте ставку и крутите колесо
- Настраиваемые цвета, лимиты и выплаты
- Анимированное GUI-меню

### 🎁 Ежедневное колесо удачи
- Ежедневные награды для игроков
- Настраиваемые призы и время ожидания
- Дополнительный способ поощрять активных игроков

---

## ⚡ Поддержка платформ и версий

| Платформа | Статус |
|---|---|
| Spigot | ✅ Поддерживается |
| Paper | ✅ Поддерживается |
| Purpur | ✅ Поддерживается |
| Bukkit-ядра и форки | ✅ Поддерживаются |
| Folia | ✅ Поддерживается |
| Sponge / SpongeVanilla | ⚠️ Экспериментальная |

**Версии Minecraft:** `1.16.5 – 26.3`

**Требование Java:** Java 21+ для современных Bukkit-серверов. Старые версии Minecraft могут требовать Java, соответствующую версии самого сервера.

### ⚡ Поддержка Folia

CasinoRoulette использует Folia-совместимую систему планировщиков.

- Региональное выполнение задач
- Планировщики для конкретных сущностей
- Глобальный региональный планировщик
- Отдельный асинхронный планировщик
- Совместимая с Folia обработка GUI и анимаций
- Улучшенная обработка отложенных задач

Плагин различает Paper и Folia и использует соответствующую реализацию планировщика.

### ⚠️ Статус Sponge

Поддержка Sponge / SpongeVanilla сейчас экспериментальная.

Плагин определяется и запускается на Sponge, а папка данных и конфигурации создаётся корректно. Однако полноценная работа ещё не завершена: команды, GUI и обработка кликов в меню всё ещё находятся в разработке.

> Не используйте Sponge на основном сервере.
> Полная поддержка планируется в будущих обновлениях.

---

## 📦 Зависимости

| Плагин / Сервис | Статус | Назначение |
|---|---|---|
| [Vault](https://www.spigotmc.org/resources/vault.34315/) | Необязательно | Подключение экономики |
| Vault-совместимая экономика | Необязательно | Использование баланса сервера |
| PlayerPoints | Необязательно | Альтернативная экономика |
| PlaceholderAPI | Необязательно | Плейсхолдеры |
| Internal Economy | Встроено | Внутренняя валюта |
| Item Economy | Встроено | Экономика на предметах |

---

## 🌍 Доступные языки

CasinoRoulette содержит 10 языковых файлов:

- 🇬🇧 English
- 🇷🇺 Русский
- 🇩🇪 Deutsch
- 🇫🇷 Français
- 🇹🇷 Türkçe
- 🇵🇱 Polski
- 🇧🇷 Português (Brasil)
- 🇪🇸 Español
- 🇮🇹 Italiano
- 🇺🇦 Українська

**Автоматическое определение языка:**
- Определяет язык клиента каждого игрока отдельно
- Поддерживает автоматический выбор языка
- Позволяет установить принудительный язык сервера
- Все языковые файлы можно редактировать

---

## ⚙️ Настройка

Вы можете настроить практически всё:

- Минимальные и максимальные ставки
- Выплаты и множители игр
- Параметры рулетки и выплаты за ноль
- Игровое поле Mines и количество мин
- Настройки Dice
- Автоматический вывод в Crash
- Награды колёс удачи
- Экономику и названия валют
- Предметы, названия, lore и расположение элементов GUI
- Сообщения и звуки
- Доступность отдельных игр
- Лимиты игроков
- Категории таблиц лидеров
- Языковые файлы

### Настройка экономики

Доступны следующие режимы:

- **AUTO** — автоматический выбор доступной экономики
- **VAULT** — экономика через Vault
- **PLAYERPOINTS** — использование PlayerPoints
- **ITEM** — экономика на предметах
- **INTERNAL** — встроенная внутренняя экономика

---

## 📋 Команды

| Команда | Описание | Право |
|---|---|---|
| `/casino` | Открыть главное меню | По умолчанию |
| `/casino mines` | Открыть Mines | По умолчанию |
| `/casino dice` | Открыть Dice | По умолчанию |
| `/casino wheel` | Открыть колесо удачи | `casino.wheel` |
| `/casino daily` | Открыть ежедневное колесо | `casino.dailywheel` |
| `/casino top` | Открыть таблицу лидеров | `casino.leaderboard` |
| `/casino leaderboard` | Открыть таблицу лидеров | `casino.leaderboard` |
| `/casino stats` | Просмотреть статистику | `casino.stats` |
| `/casino reload` | Перезагрузить конфигурацию | `casino.reload` |
| `/dailywheel` | Открыть ежедневное колесо | `casino.dailywheel` |

---

## 🔐 Права

| Право | Описание | По умолчанию |
|---|---|---|
| `casino.admin` | Полный доступ к администрированию | OP |
| `casino.reload` | Перезагрузка конфигурации и сообщений | OP |
| `casino.update.notify` | Уведомления об обновлениях | OP |
| `casino.limit.vip` | Увеличенный лимит игровых позиций | false |
| `casino.limit.admin` | Максимальный лимит игровых позиций | false |
| `casino.leaderboard` | Доступ к таблицам лидеров | true |
| `casino.stats` | Доступ к статистике | true |
| `casino.wheel` | Доступ к колесу удачи | true |
| `casino.dailywheel` | Доступ к ежедневному колесу | true |
| `casino.placeholders` | Интеграция с PlaceholderAPI | true |

---

## 💡 Разработка и поддержка

CasinoRoulette активно развивается.

- Нашли ошибку или есть идея? → [Discord](https://discord.gg/72mzBTckKC)
- Хотите помочь с переводом? → Напишите в Discord
- Хотите внести вклад в разработку? → [GitHub](https://github.com/Stepanyaa/CasinoRoulette)

**Лицензия:** MIT

---

### ⚠️ Напоминание

CasinoRoulette предназначен исключительно для развлечения на Minecraft-серверах.

Все валюты и награды являются виртуальными игровыми ресурсами и не предназначены для азартных игр на реальные деньги.

**Играйте ответственно и получайте удовольствие!** 🎉

</details>