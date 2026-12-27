# 🪚 Chainsaw Man: Devil's Heart

![Minecraft](https://img.shields.io/badge/Minecraft-1.20.1-62B47A)
![Forge](https://img.shields.io/badge/Forge-47.4.10-E04E14)
![Java](https://img.shields.io/badge/Java-17-007396)
![Status](https://img.shields.io/badge/status-in%20development-red)

**[🇷🇺 Русский](#-русский)** · **[🇬🇧 English](#-english)**

---

## 🇷🇺 Русский

Атмосферный мод по мотивам аниме и манги «Человек-бензопила»: контракт с демоном-псом, рывок стартера, топливо из крови и сделки с демонами. Работает на чистом Forge, без обязательных зависимостей.

> ⚠️ Мод в разработке. Ниже описаны **запланированные** механики; готовность смотрите в дорожной карте.

### Механики

**Почита и слияние**
- Маленький оранжевый демон-пёс редко встречается в лесах или призывается ритуалом.
- Приручается сырым мясом или тостом с джемом (`jam_toast`).
- Слияние происходит, когда владелец приручённого Почиты получает смертельный урон, либо при низком здоровье применяет на него «Договор крови».
- Статус «Гибрид Бензопилы» постоянный и сохраняется после смерти.

**Форма бензопилы**
- Рывок стартера: звук мотора, 2 единицы урона.
- Пилы на голове и предплечьях, вращающиеся зубья, капли крови.
- Скорость +40%, прыжок на 2 блока, сопротивление отбрасыванию, усиленный ближний бой.
- Атака пилами по площади пробивает щиты; на рывке спиливает листву и дерево.

**Кровь**
- Шкала от 0 до 100 и индикатор режима на экране.
- Форма расходует 2 единицы в секунду.
- При нуле трансформация отключается: «Истощение» (Замедление II, Слабость II, Голод) на 15 секунд, пока не выпьете крови.
- Сгустки крови из живых существ (не из нежити и големов): +15–25 крови и +2 ХП.
- Пакет с кровью (`blood_pack`) позволяет носить запас с собой.

**Спецприёмы**
- *Рывок-мясорубка:* 8 блоков вперёд, урон всем на пути, кровотечение и подбрасывание. Цена: 20 крови.
- *Цепной захват:* до 20 блоков. Притягивает вас к блоку или врага к вам.

**Контракты**
- *Демон Лисы* (`fox_contract`): гигантская белая трёхглазая голова кусает цель. Плата: −4 максимального здоровья (2 сердца) на 30 секунд.
- *Демон Будущего* (`future_contract`): 25% шанс уклониться от атаки.

### Управление

| Действие | Клавиша по умолчанию |
|---|---|
| Трансформация | `R` |
| Атака пилами | `ЛКМ` / удержание `ПКМ` |
| Рывок-мясорубка | `V` или `Shift` + `ПКМ` |
| Цепной захват | `G` |
| Контракт Лисы | `C` |

Клавиши меняются в настройках управления.

### Установка (для игроков)

1. Установите Minecraft Forge 47.4.x для 1.20.1.
2. Скачайте `.jar` из Releases или артефактов вкладки Actions.
3. Положите файл в папку `.minecraft/mods`.
4. Запустите профиль Forge.

### Сборка (для разработчиков)

Нужны JDK 17 и Git.

```bash
git clone https://github.com/<your-name>/<your-repo>.git
cd <your-repo>
./gradlew build        # Windows: gradlew.bat build
./gradlew runClient    # тестовый клиент
```

Готовый мод появится в `build/libs/`. Первая сборка долгая: скачиваются Minecraft и Forge.

### Дорожная карта

- [x] **Этап 0:** конфигурация и документация
- [ ] **Этап 1:** ядро, Capability, сетевые пакеты, клавиши
- [ ] **Этап 2:** трансформация, рендер пил, HUD, частицы, звуки
- [ ] **Этап 3:** бой, сгустки крови, рывок, захват
- [ ] **Этап 4:** Почита и контракты
- [ ] **Этап 5:** модели, текстуры, `sounds.json`, локализация

### Отказ от ответственности

Неофициальный некоммерческий фанатский проект. Права на «Человек-бензопилу» принадлежат Тацуки Фудзимото, Shueisha и соответствующим правообладателям. Проект не связан с Mojang и Microsoft.

---

## 🇬🇧 English

An atmospheric mod inspired by the Chainsaw Man anime and manga: a pact with a devil dog, a starter cord on your chest, blood as fuel and deals with devils. Runs on pure Forge with no required dependencies.

> ⚠️ Work in progress. The mechanics below are **planned**; see the roadmap for status.

### Features

**Pochita and fusion**
- A small orange devil dog that spawns rarely in forests or can be summoned by a ritual.
- Tame it with raw meat or jam toast (`jam_toast`).
- Fusion happens when the owner of a tamed Pochita takes lethal damage, or uses a Blood Pact on it at low health.
- The Chainsaw Hybrid status is permanent and survives death.

**Chainsaw form**
- Pull the starter: engine roar, 2 points of damage.
- Saws on the head and forearms, spinning teeth, dripping blood.
- +40% speed, 2-block jumps, knockback resistance, stronger melee.
- Cleave attacks pierce shields; dashing shreds leaves and wood.

**Blood**
- A 0–100 gauge and mode indicator on screen.
- The form drains 2 units per second.
- At zero you revert and get Exhaustion (Slowness II, Weakness II, Hunger) for 15 seconds, until you drink blood.
- Blood orbs drop from living mobs (not undead or golems): +15–25 blood and +2 HP.
- Blood packs (`blood_pack`) let you carry a reserve.

**Special moves**
- *Shredder Dash:* 8 blocks forward, damages everything in the way, applies Bleeding and launches targets. Costs 20 blood.
- *Chain Grapple:* up to 20 blocks. Pulls you to a block or a mob to you.

**Contracts**
- *Fox Devil* (`fox_contract`): a giant white three-eyed head bites the target. Price: −4 max health (2 hearts) for 30 seconds.
- *Future Devil* (`future_contract`): 25% chance to dodge an attack.

### Controls

| Action | Default key |
|---|---|
| Transform | `R` |
| Saw attack | `LMB` / hold `RMB` |
| Shredder Dash | `V` or `Shift` + `RMB` |
| Chain Grapple | `G` |
| Fox contract | `C` |

All keys can be rebound in the Controls menu.

### Installation

1. Install Minecraft Forge 47.4.x for 1.20.1.
2. Download the `.jar` from Releases or the Actions tab artifacts.
3. Put it into `.minecraft/mods`.
4. Launch the Forge profile.

### Building from source

Requires JDK 17 and Git.

```bash
./gradlew build        # Windows: gradlew.bat build
./gradlew runClient    # dev client
```

The jar appears in `build/libs/`. The first build takes a while.

### Roadmap

- [x] **Stage 0:** project setup and docs
- [ ] **Stage 1:** core, capability, networking, key mappings
- [ ] **Stage 2:** transformation, saw rendering, HUD, particles, sounds
- [ ] **Stage 3:** combat, blood orbs, dash, grapple
- [ ] **Stage 4:** Pochita and contracts
- [ ] **Stage 5:** models, textures, `sounds.json`, localization

### Disclaimer

Unofficial non-commercial fan project. Chainsaw Man belongs to Tatsuki Fujimoto, Shueisha and the respective rights holders. Not affiliated with Mojang or Microsoft.
