# Chainsaw Man: Devil's Heart

Фанатский мод для **Minecraft 1.20.1 (Forge)**: превращение в гибрида с клинками, боевая система на крови, питомец-демон и контракты.

[English version](#english)

## Что нужно

| Компонент | Версия | Клиент | Сервер |
|---|---|---|---|
| Java | 17 | да | да |
| Minecraft Forge | 1.20.1 (47.x) | да | да |
| Этот мод | одна и та же сборка | да | да |
| [playerAnimator](https://modrinth.com/mod/playeranimator/version/xe2EVE6q) | 1.0.2-rc1+1.20 (Forge) | **да** | не требуется |

## Установка

**Клиент:** установите Forge 1.20.1, положите `.jar` мода и playerAnimator в папку `mods`.

**Сервер:** установите Forge Server 1.20.1, положите `.jar` мода в `mods`, перезапустите сервер. PvP включается параметром `pvp=true` в `server.properties`.

## Управление

| Клавиша | Действие |
|---|---|
| `R` | Превратиться или вернуться в человеческий облик |
| `V` (удерживать) | Вихрь-рывок |
| `G` | Цепной гарпун |
| `C` | Призвать пасть Демона Лисы |
| `ЛКМ` в форме | Удары клинками по площади |
| `Shift` + `ПКМ` по питомцу | Слияние при здоровье ниже 4 ХП |

Клавиши меняются в «Настройки → Управление».

## Как стать гибридом

1. Найдите в лесу Малого демон-питомца (спавнится редко, чаще в новых чанках).
2. Приручите его тостом с джемом (хлеб + сладкие ягоды) или сырым мясом (шанс 1/3).
3. Слияние: получите смертельный урон рядом с питомцем (до 16 блоков) или нажмите `Shift` + `ПКМ` по нему при здоровье ниже 4 ХП.

Падение в бездну и `/kill` слияние не отменяет. Тотем бессмертия срабатывает раньше питомца.

## Форма трансформации

- Превращение стоит 1 сердце и расходует 2 крови в секунду.
- Скорость +40%, урон +6, сопротивление отбрасыванию, прыжок на 2 блока.
- На спринте авто-шаг на 1 блок без прыжка. Спринт и вихрь срезают траву и дикую листву.
- Атаки бьют веером (3,5 блока), пробивают щиты и вызывают кровотечение.
- Когда кровь кончается, форма спадает и наступает истощение на 15 секунд.

## Способности

**Вихрь-рывок (`V`).** Пока клавиша зажата, вы несётесь по направлению взгляда и крутитесь, задевая врагов в радиусе 3 блоков каждые 4 тика. Расход 12 крови в секунду сверх расхода формы. В воздухе можно держаться около 3 секунд, затем вихрь снижается.

**Цепь (`G`).** Дальность 20 блоков, стоит 15 крови. Притягивает вас к блоку или цель к вам (кроме боссов), наносит цели 4 урона (игроку 3). Притягивание к блоку прерывается приседанием.

## Кровь

- При ударе по живым существам (кроме скелетов и големов) и по игрокам вылетают сферы крови.
- Сфера даёт +15 крови и Регенерацию. Сферы подряд усиливают её с I до IV.
- Пакет с кровью (пустая бутылка + красный краситель + сырое мясо или гнилая плоть) даёт +35 крови.
- После смерти остаётся 50 крови.

## Контракты

| Контракт | Эффект | Плата | Рецепт (бесформенный) |
|---|---|---|---|
| Демон Лисы | 30 урона по площади (игрокам 14), дальность 12 блоков | -2 сердца на 30 секунд | бумага, незеритовый лом, Око Эндера, сладкие ягоды |
| Демон Будущего | 25% уклониться от атаки существа | 5 крови за уклонение | бумага, незеритовый лом, Око Эндера, кристалл Края |

Контракты также встречаются в сундуках данжей, крепостей Края и адских крепостей.

## PvP

Урон по игрокам учитывает `pvp` на сервере и настройки команд. Вихрь и пасть Лисы наносят игрокам меньше урона, чем мобам. Из игроков тоже выпадают сферы крови.

## Команды (нужны права оператора)

```
/chainsawman status
/chainsawman hybrid <true|false>
/chainsawman blood <0-100>
/chainsawman contract <fox_contract|future_contract> <true|false>
```

## Достижения

Откройте экран достижений клавишей `L`: «Сладкий друг», «Сердце Дьявола», «Жажда крови», «Цена силы».

---

<a name="english"></a>

## English

A fan mod for **Minecraft 1.20.1 (Forge)**: a bladed hybrid form, blood-based combat, a devil pet and devil contracts.

**Requirements:** Java 17, Forge 1.20.1 (47.x), this mod on both sides, and playerAnimator 1.0.2-rc1+1.20 (Forge) on every client. A dedicated server does not need playerAnimator.

**Install:** put the mod jar into `mods` on the server and on each client; clients also add playerAnimator. Use the same build everywhere.

**Controls:** `R` transform, hold `V` vortex dash, `G` chain harpoon, `C` Fox Devil, left click in form for area slashes.

**Becoming a hybrid:** tame the Little Devil Pet from forests with jam toast (bread + sweet berries) or raw meat, then take lethal damage near it, or Shift + right click it below 4 HP.

**Form:** drains 2 blood per second; +40% speed, +6 damage, 1-block step while sprinting, bleeding and shield-piercing sweeps.

**Abilities:** the vortex drains an extra 12 blood per second and hits everything within 3 blocks. The chain (15 blood, 20 blocks) pulls you to a block or pulls a target to you and deals 4 damage (3 to players).

**Blood:** orbs give +15 blood and stacking Regeneration (I to IV); a blood pack gives +35.

**Contracts:** Fox deals 30 area damage (14 to players) for 2 hearts over 30 seconds. Future gives a 25% chance to dodge an entity attack for 5 blood.
