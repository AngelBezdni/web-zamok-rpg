# Промпты навыков защиты

Этот файл задаёт картинки для трёх действий защиты в бою:
**Полечить**, **Усилить защиту** и **Встать на защиту**.

На карте навыка видно само действие. Текст, ману и описание игра рисует поверх картинки. На изображении букв быть не должно.

Лечение конкретной карты по-прежнему может показывать её собственный навык лечения. Эти три файла нужны как общие карты действий защиты, когда у кнопки нет своей картинки, и как эталон для генерации.

## Куда сохранять

| Навык | Файл | Куда положить |
| --- | --- | --- |
| Полечить | `defend-heal.png` | `C:\MVP\rpg-site\card-images\skills\defend-heal.png` |
| Усилить защиту | `defend-buff.png` | `C:\MVP\rpg-site\card-images\skills\defend-buff.png` |
| Встать на защиту | `defend-protect.png` | `C:\MVP\rpg-site\card-images\skills\defend-protect.png` |

Формат всех файлов: PNG.

Картинка рисуется не под огромный экран и не под постер. Готовая карта в бою показывается маленькой картой навыка. Действие должно быть хорошо видно и не размазываться.

- Вертикаль **5:7**, файл **750×1050**.
- Крупный силуэт, одно понятное действие, высокий контраст, простой фон.
- Края резкие. Без мыла, без смаза, без размытия.
- Без текста, букв, цифр, рамки редкости и водяного знака.

## Правила в бою

Эти числа игра показывает в описании при наведении.

| Навык | Кто может | Цель | Сила | Длительность | Мана |
| --- | --- | --- | --- | --- | --- |
| Полечить | Карта с открытым навыком лечения | Живой союзник | Восстанавливает стойкость навыка лечения этой карты, не выше максимума цели | Сразу, без хода ожидания | **3–5**, по силе лечения: до 4 стойкости — 3, до 7 — 4, от 8 — 5 |
| Усилить защиту | Любая живая своя карта; герой только если открыт навык защиты | Живой союзник | К броску защиты добавляется **2** | Только текущий обмен ударами | 3 |
| Встать на защиту | Танк, воин, маг или герой с навыком защиты | Другой живой союзник | Защитник принимает удар вместо цели, если атака проходит | Только текущий обмен ударами, затем карты снова встают в ряд | 5 |

## Навыки

### 1. Полечить

- Код: `defend-heal`
- Тип: Лечение
- Мана: 3–5, по силе лечения выбранной карты
- Действие: Лечит выбранного союзника. Восстанавливает столько стойкости, сколько даёт навык лечения этой карты. Лечение срабатывает сразу и не держится ходами.
- Файл: `defend-heal.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\defend-heal.png`
- Промпт:

```
Anime fantasy skill card art, skill Полечить, a battle healer kneeling beside a wounded ally, warm golden healing light pouring into the ally's chest, bandages and a small vial, the healer performing the skill, cinematic lighting, detailed costume, no text, no letters, no numbers, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

### 2. Усилить защиту

- Код: `defend-buff`
- Тип: Усиление
- Мана: 3
- Действие: Усиливает защиту выбранного союзника. К броску защиты добавляется 2. Действует только на текущий обмен ударами.
- Файл: `defend-buff.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\defend-buff.png`
- Промпт:

```
Anime fantasy skill card art, skill Усилить защиту, a defender raising a glowing blue ward over an ally, a bright shield of light thickening around the ally, sparks of protective magic, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no numbers, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

### 3. Встать на защиту

- Код: `defend-protect`
- Тип: Защита
- Мана: 5
- Действие: Защитник встаёт перед выбранным союзником на текущий обмен ударами. Если удар проходит, защитник принимает его вместо цели. После разрешения боя карты снова встают в ряд.
- Файл: `defend-protect.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\defend-protect.png`
- Промпт:

```
Anime fantasy skill card art, skill Встать на защиту, an armored guardian stepping in front of a threatened ally, shield raised toward an incoming blow, the guardian covering the ally with their body, cinematic lighting, detailed costume, no text, no letters, no numbers, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```
