# Промпты карт заклинаний и навыков

Этот файл задаёт картинки для **12 заклинаний** и **навыков 20 персонажей**.
На карте навыка персонаж выполняет само действие. На карте заклинания видно само заклинание.
Текст, рамку редкости, ману и описание игра рисует поверх картинки. На изображении букв быть не должно.

Портреты героев уже лежат отдельно и здесь не повторяются.

## Куда сохранять

| Что | Папка | Имя файла |
| --- | --- | --- |
| Карта заклинания | `C:\MVP\rpg-site\card-images\spells` | `код-заклинания.png` |
| Карта обычного навыка | `C:\MVP\rpg-site\card-images\skills` | `раса-код-героя-sслот.png` |
| Карта навыка героя | `C:\MVP\rpg-site\card-images\skills` | `раса-код-героя-h-ветка-ступень.png` |
| Спрайт выхода с карты | `C:\MVP\rpg-site\card-images\battle` | `раса-код-героя-поза.png` |

Формат всех файлов: PNG.

Картинка рисуется не под огромный экран и не под постер. Готовая карта в игре показывается размером с обычную игральную карту из колоды, примерно **63×88 мм**. На таком размере действие, лицо и силуэт должны быть хорошо видны и не размазываться.

- Карты заклинаний и навыков: вертикаль **5:7**, файл **750×1050**. Этого хватает, чтобы карта оставалась чёткой в размере игральной колоды.
- Крупный силуэт, одно понятное действие, высокий контраст, простой фон. Мелкие детали, дальний план и крошечные фигуры на карте такого размера пропадают.
- Края резкие. Без мыла, без смаза, без размытия.
- Боевые спрайты: полный рост, прозрачный фон, высота **1050**. Персонаж должен читаться, даже когда на столе боя он размером с игральную карту.

Пока файла нет, бой может показать текущую текстовую кнопку. Когда файлы появятся, их подключат к руке заклинаний и к навыкам боя.

## Как это будет выглядеть в бою

1. Выбранный герой показывает активные навыки маленькими картами с картинкой, а не текстовыми кнопками.
2. Наведение на карту навыка открывает виджет с точным описанием действия, целью, числами и стоимостью манны.
3. Заклинания в руке выглядят как игральные карты: картинка на всю карту, сверху мана, снизу имя.
4. Наведение на заклинание открывает тот же виджет с описанием действия.

Обычные навыки открываются по одному на звезду. Навыки героя видны только когда этот персонаж главный герой.

## Сводка файлов

### Заклинания

| Заклинание | Код | Файл | Куда положить |
| --- | --- | --- | --- |
| Огненная стрела | `fire-bolt` | `fire-bolt.png` | `C:\MVP\rpg-site\card-images\spells\fire-bolt.png` |
| Ледяная стрела | `frost-bolt` | `frost-bolt.png` | `C:\MVP\rpg-site\card-images\spells\frost-bolt.png` |
| Тёмный удар | `shadow-strike` | `shadow-strike.png` | `C:\MVP\rpg-site\card-images\spells\shadow-strike.png` |
| Касание смерти | `death-touch` | `death-touch.png` | `C:\MVP\rpg-site\card-images\spells\death-touch.png` |
| Малое исцеление | `minor-heal` | `minor-heal.png` | `C:\MVP\rpg-site\card-images\spells\minor-heal.png` |
| Свет жизни | `life-light` | `life-light.png` | `C:\MVP\rpg-site\card-images\spells\life-light.png` |
| Щит крови | `blood-shield` | `blood-shield.png` | `C:\MVP\rpg-site\card-images\spells\blood-shield.png` |
| Порча | `blight` | `blight.png` | `C:\MVP\rpg-site\card-images\spells\blight.png` |
| Оковы | `shackles` | `shackles.png` | `C:\MVP\rpg-site\card-images\spells\shackles.png` |
| Тлен | `decay` | `decay.png` | `C:\MVP\rpg-site\card-images\spells\decay.png` |
| Печать гнили | `rot-seal` | `rot-seal.png` | `C:\MVP\rpg-site\card-images\spells\rot-seal.png` |
| Проклятие бездны | `abyss-curse` | `abyss-curse.png` | `C:\MVP\rpg-site\card-images\spells\abyss-curse.png` |

### Навыки 20 персонажей

| Герой | Навык | Файл | Куда положить |
| --- | --- | --- | --- |
| Алая графиня | 1. Укус двора | `vampire-alaya-grafinya-s1.png` | `C:\MVP\rpg-site\card-images\skills\vampire-alaya-grafinya-s1.png` |
| Алая графиня | 2. Алая вуаль | `vampire-alaya-grafinya-s2.png` | `C:\MVP\rpg-site\card-images\skills\vampire-alaya-grafinya-s2.png` |
| Алая графиня | 3. Кровавая метка | `vampire-alaya-grafinya-s3.png` | `C:\MVP\rpg-site\card-images\skills\vampire-alaya-grafinya-s3.png` |
| Алая графиня | 4. Пир графини | `vampire-alaya-grafinya-s4.png` | `C:\MVP\rpg-site\card-images\skills\vampire-alaya-grafinya-s4.png` |
| Алая графиня | 5. Печать бала | `vampire-alaya-grafinya-s5.png` | `C:\MVP\rpg-site\card-images\skills\vampire-alaya-grafinya-s5.png` |
| Алая графиня | Герой. Укус короны | `vampire-alaya-grafinya-h-blade-1.png` | `C:\MVP\rpg-site\card-images\skills\vampire-alaya-grafinya-h-blade-1.png` |
| Алая графиня | Герой. Пир короны | `vampire-alaya-grafinya-h-blade-3.png` | `C:\MVP\rpg-site\card-images\skills\vampire-alaya-grafinya-h-blade-3.png` |
| Алая графиня | Герой. Вуаль крови | `vampire-alaya-grafinya-h-ward-1.png` | `C:\MVP\rpg-site\card-images\skills\vampire-alaya-grafinya-h-ward-1.png` |
| Алая графиня | Герой. Вуаль ночи | `vampire-alaya-grafinya-h-ward-3.png` | `C:\MVP\rpg-site\card-images\skills\vampire-alaya-grafinya-h-ward-3.png` |
| Алая графиня | Герой. Метка двора | `vampire-alaya-grafinya-h-will-1.png` | `C:\MVP\rpg-site\card-images\skills\vampire-alaya-grafinya-h-will-1.png` |
| Алая графиня | Герой. Печать пира | `vampire-alaya-grafinya-h-will-3.png` | `C:\MVP\rpg-site\card-images\skills\vampire-alaya-grafinya-h-will-3.png` |
| Ночной цирюльник | 1. Надрез | `vampire-nochnoy-tsiryulnik-s1.png` | `C:\MVP\rpg-site\card-images\skills\vampire-nochnoy-tsiryulnik-s1.png` |
| Ночной цирюльник | 2. Переливание | `vampire-nochnoy-tsiryulnik-s2.png` | `C:\MVP\rpg-site\card-images\skills\vampire-nochnoy-tsiryulnik-s2.png` |
| Ночной цирюльник | 3. Сонная жила | `vampire-nochnoy-tsiryulnik-s3.png` | `C:\MVP\rpg-site\card-images\skills\vampire-nochnoy-tsiryulnik-s3.png` |
| Ночной цирюльник | 4. Кровопускание | `vampire-nochnoy-tsiryulnik-s4.png` | `C:\MVP\rpg-site\card-images\skills\vampire-nochnoy-tsiryulnik-s4.png` |
| Ночной цирюльник | 5. Чума жил | `vampire-nochnoy-tsiryulnik-s5.png` | `C:\MVP\rpg-site\card-images\skills\vampire-nochnoy-tsiryulnik-s5.png` |
| Ночной цирюльник | Герой. Надрез героя | `vampire-nochnoy-tsiryulnik-h-blade-1.png` | `C:\MVP\rpg-site\card-images\skills\vampire-nochnoy-tsiryulnik-h-blade-1.png` |
| Ночной цирюльник | Герой. Глубокий надрез | `vampire-nochnoy-tsiryulnik-h-blade-3.png` | `C:\MVP\rpg-site\card-images\skills\vampire-nochnoy-tsiryulnik-h-blade-3.png` |
| Ночной цирюльник | Герой. Переливание героя | `vampire-nochnoy-tsiryulnik-h-ward-1.png` | `C:\MVP\rpg-site\card-images\skills\vampire-nochnoy-tsiryulnik-h-ward-1.png` |
| Ночной цирюльник | Герой. Полное переливание | `vampire-nochnoy-tsiryulnik-h-ward-3.png` | `C:\MVP\rpg-site\card-images\skills\vampire-nochnoy-tsiryulnik-h-ward-3.png` |
| Ночной цирюльник | Герой. Чума жил героя | `vampire-nochnoy-tsiryulnik-h-will-1.png` | `C:\MVP\rpg-site\card-images\skills\vampire-nochnoy-tsiryulnik-h-will-1.png` |
| Ночной цирюльник | Герой. Моровая жила | `vampire-nochnoy-tsiryulnik-h-will-3.png` | `C:\MVP\rpg-site\card-images\skills\vampire-nochnoy-tsiryulnik-h-will-3.png` |
| Князь углей | 1. Удар углей | `demon-knyaz-ugley-s1.png` | `C:\MVP\rpg-site\card-images\skills\demon-knyaz-ugley-s1.png` |
| Князь углей | 2. Пепельный плевок | `demon-knyaz-ugley-s2.png` | `C:\MVP\rpg-site\card-images\skills\demon-knyaz-ugley-s2.png` |
| Князь углей | 3. Жар преисподней | `demon-knyaz-ugley-s3.png` | `C:\MVP\rpg-site\card-images\skills\demon-knyaz-ugley-s3.png` |
| Князь углей | 4. Клеймо князя | `demon-knyaz-ugley-s4.png` | `C:\MVP\rpg-site\card-images\skills\demon-knyaz-ugley-s4.png` |
| Князь углей | 5. Пепельный тлен | `demon-knyaz-ugley-s5.png` | `C:\MVP\rpg-site\card-images\skills\demon-knyaz-ugley-s5.png` |
| Князь углей | Герой. Удар князя | `demon-knyaz-ugley-h-blade-1.png` | `C:\MVP\rpg-site\card-images\skills\demon-knyaz-ugley-h-blade-1.png` |
| Князь углей | Герой. Клеймо князя | `demon-knyaz-ugley-h-blade-3.png` | `C:\MVP\rpg-site\card-images\skills\demon-knyaz-ugley-h-blade-3.png` |
| Князь углей | Герой. Пепельный щит | `demon-knyaz-ugley-h-ward-1.png` | `C:\MVP\rpg-site\card-images\skills\demon-knyaz-ugley-h-ward-1.png` |
| Князь углей | Герой. Пепельный панцирь | `demon-knyaz-ugley-h-ward-3.png` | `C:\MVP\rpg-site\card-images\skills\demon-knyaz-ugley-h-ward-3.png` |
| Князь углей | Герой. Жар героя | `demon-knyaz-ugley-h-will-1.png` | `C:\MVP\rpg-site\card-images\skills\demon-knyaz-ugley-h-will-1.png` |
| Князь углей | Герой. Пепельный тлен героя | `demon-knyaz-ugley-h-will-3.png` | `C:\MVP\rpg-site\card-images\skills\demon-knyaz-ugley-h-will-3.png` |
| Серый следопыт | 1. Рывок | `werewolf-seryy-sledopyt-s1.png` | `C:\MVP\rpg-site\card-images\skills\werewolf-seryy-sledopyt-s1.png` |
| Серый следопыт | 2. Рваный след | `werewolf-seryy-sledopyt-s2.png` | `C:\MVP\rpg-site\card-images\skills\werewolf-seryy-sledopyt-s2.png` |
| Серый следопыт | 3. Вой стаи | `werewolf-seryy-sledopyt-s3.png` | `C:\MVP\rpg-site\card-images\skills\werewolf-seryy-sledopyt-s3.png` |
| Серый следопыт | 4. Засада | `werewolf-seryy-sledopyt-s4.png` | `C:\MVP\rpg-site\card-images\skills\werewolf-seryy-sledopyt-s4.png` |
| Серый следопыт | 5. Клык луны | `werewolf-seryy-sledopyt-s5.png` | `C:\MVP\rpg-site\card-images\skills\werewolf-seryy-sledopyt-s5.png` |
| Серый следопыт | Герой. Рывок следопыта | `werewolf-seryy-sledopyt-h-blade-1.png` | `C:\MVP\rpg-site\card-images\skills\werewolf-seryy-sledopyt-h-blade-1.png` |
| Серый следопыт | Герой. Клык следопыта | `werewolf-seryy-sledopyt-h-blade-3.png` | `C:\MVP\rpg-site\card-images\skills\werewolf-seryy-sledopyt-h-blade-3.png` |
| Серый следопыт | Герой. Зализывание ран | `werewolf-seryy-sledopyt-h-ward-1.png` | `C:\MVP\rpg-site\card-images\skills\werewolf-seryy-sledopyt-h-ward-1.png` |
| Серый следопыт | Герой. Шкура вожака | `werewolf-seryy-sledopyt-h-ward-3.png` | `C:\MVP\rpg-site\card-images\skills\werewolf-seryy-sledopyt-h-ward-3.png` |
| Серый следопыт | Герой. Вой следопыта | `werewolf-seryy-sledopyt-h-will-1.png` | `C:\MVP\rpg-site\card-images\skills\werewolf-seryy-sledopyt-h-will-1.png` |
| Серый следопыт | Герой. Метка стаи | `werewolf-seryy-sledopyt-h-will-3.png` | `C:\MVP\rpg-site\card-images\skills\werewolf-seryy-sledopyt-h-will-3.png` |
| Жрица полнолуния | 1. Лунный толчок | `werewolf-zhritsa-polnoluniya-s1.png` | `C:\MVP\rpg-site\card-images\skills\werewolf-zhritsa-polnoluniya-s1.png` |
| Жрица полнолуния | 2. Обряд стаи | `werewolf-zhritsa-polnoluniya-s2.png` | `C:\MVP\rpg-site\card-images\skills\werewolf-zhritsa-polnoluniya-s2.png` |
| Жрица полнолуния | 3. Песнь охоты | `werewolf-zhritsa-polnoluniya-s3.png` | `C:\MVP\rpg-site\card-images\skills\werewolf-zhritsa-polnoluniya-s3.png` |
| Жрица полнолуния | 4. Коготь жрицы | `werewolf-zhritsa-polnoluniya-s4.png` | `C:\MVP\rpg-site\card-images\skills\werewolf-zhritsa-polnoluniya-s4.png` |
| Жрица полнолуния | 5. Полнолунный мор | `werewolf-zhritsa-polnoluniya-s5.png` | `C:\MVP\rpg-site\card-images\skills\werewolf-zhritsa-polnoluniya-s5.png` |
| Жрица полнолуния | Герой. Коготь жрицы | `werewolf-zhritsa-polnoluniya-h-blade-1.png` | `C:\MVP\rpg-site\card-images\skills\werewolf-zhritsa-polnoluniya-h-blade-1.png` |
| Жрица полнолуния | Герой. Удар полнолуния | `werewolf-zhritsa-polnoluniya-h-blade-3.png` | `C:\MVP\rpg-site\card-images\skills\werewolf-zhritsa-polnoluniya-h-blade-3.png` |
| Жрица полнолуния | Герой. Обряд героя | `werewolf-zhritsa-polnoluniya-h-ward-1.png` | `C:\MVP\rpg-site\card-images\skills\werewolf-zhritsa-polnoluniya-h-ward-1.png` |
| Жрица полнолуния | Герой. Полный обряд | `werewolf-zhritsa-polnoluniya-h-ward-3.png` | `C:\MVP\rpg-site\card-images\skills\werewolf-zhritsa-polnoluniya-h-ward-3.png` |
| Жрица полнолуния | Герой. Песнь героя | `werewolf-zhritsa-polnoluniya-h-will-1.png` | `C:\MVP\rpg-site\card-images\skills\werewolf-zhritsa-polnoluniya-h-will-1.png` |
| Жрица полнолуния | Герой. Полнолунный мор героя | `werewolf-zhritsa-polnoluniya-h-will-3.png` | `C:\MVP\rpg-site\card-images\skills\werewolf-zhritsa-polnoluniya-h-will-3.png` |
| Великий каган | 1. Удар кагана | `orc-velikiy-kagan-s1.png` | `C:\MVP\rpg-site\card-images\skills\orc-velikiy-kagan-s1.png` |
| Великий каган | 2. Клич орды | `orc-velikiy-kagan-s2.png` | `C:\MVP\rpg-site\card-images\skills\orc-velikiy-kagan-s2.png` |
| Великий каган | 3. Ярмо орды | `orc-velikiy-kagan-s3.png` | `C:\MVP\rpg-site\card-images\skills\orc-velikiy-kagan-s3.png` |
| Великий каган | 4. Сокрушение врат | `orc-velikiy-kagan-s4.png` | `C:\MVP\rpg-site\card-images\skills\orc-velikiy-kagan-s4.png` |
| Великий каган | 5. Казнь кагана | `orc-velikiy-kagan-s5.png` | `C:\MVP\rpg-site\card-images\skills\orc-velikiy-kagan-s5.png` |
| Великий каган | Герой. Удар кагана | `orc-velikiy-kagan-h-blade-1.png` | `C:\MVP\rpg-site\card-images\skills\orc-velikiy-kagan-h-blade-1.png` |
| Великий каган | Герой. Казнь героя | `orc-velikiy-kagan-h-blade-3.png` | `C:\MVP\rpg-site\card-images\skills\orc-velikiy-kagan-h-blade-3.png` |
| Великий каган | Герой. Клич героя | `orc-velikiy-kagan-h-ward-1.png` | `C:\MVP\rpg-site\card-images\skills\orc-velikiy-kagan-h-ward-1.png` |
| Великий каган | Герой. Знамя кагана | `orc-velikiy-kagan-h-ward-3.png` | `C:\MVP\rpg-site\card-images\skills\orc-velikiy-kagan-h-ward-3.png` |
| Великий каган | Герой. Ярмо героя | `orc-velikiy-kagan-h-will-1.png` | `C:\MVP\rpg-site\card-images\skills\orc-velikiy-kagan-h-will-1.png` |
| Великий каган | Герой. Ярмо кагана | `orc-velikiy-kagan-h-will-3.png` | `C:\MVP\rpg-site\card-images\skills\orc-velikiy-kagan-h-will-3.png` |
| Капитан строя | 1. Удар строя | `human-kapitan-stroya-s1.png` | `C:\MVP\rpg-site\card-images\skills\human-kapitan-stroya-s1.png` |
| Капитан строя | 2. Перевязка | `human-kapitan-stroya-s2.png` | `C:\MVP\rpg-site\card-images\skills\human-kapitan-stroya-s2.png` |
| Капитан строя | 3. Приказ стоять | `human-kapitan-stroya-s3.png` | `C:\MVP\rpg-site\card-images\skills\human-kapitan-stroya-s3.png` |
| Капитан строя | 4. Прорыв линии | `human-kapitan-stroya-s4.png` | `C:\MVP\rpg-site\card-images\skills\human-kapitan-stroya-s4.png` |
| Капитан строя | 5. Знамя капитана | `human-kapitan-stroya-s5.png` | `C:\MVP\rpg-site\card-images\skills\human-kapitan-stroya-s5.png` |
| Капитан строя | Герой. Удар капитана | `human-kapitan-stroya-h-blade-1.png` | `C:\MVP\rpg-site\card-images\skills\human-kapitan-stroya-h-blade-1.png` |
| Капитан строя | Герой. Прорыв героя | `human-kapitan-stroya-h-blade-3.png` | `C:\MVP\rpg-site\card-images\skills\human-kapitan-stroya-h-blade-3.png` |
| Капитан строя | Герой. Перевязка героя | `human-kapitan-stroya-h-ward-1.png` | `C:\MVP\rpg-site\card-images\skills\human-kapitan-stroya-h-ward-1.png` |
| Капитан строя | Герой. Полевая перевязка | `human-kapitan-stroya-h-ward-3.png` | `C:\MVP\rpg-site\card-images\skills\human-kapitan-stroya-h-ward-3.png` |
| Капитан строя | Герой. Приказ героя | `human-kapitan-stroya-h-will-1.png` | `C:\MVP\rpg-site\card-images\skills\human-kapitan-stroya-h-will-1.png` |
| Капитан строя | Герой. Знамя приказа | `human-kapitan-stroya-h-will-3.png` | `C:\MVP\rpg-site\card-images\skills\human-kapitan-stroya-h-will-3.png` |
| Сестра лазарета | 1. Посох сестры | `human-sestra-lazareta-s1.png` | `C:\MVP\rpg-site\card-images\skills\human-sestra-lazareta-s1.png` |
| Сестра лазарета | 2. Малая перевязка | `human-sestra-lazareta-s2.png` | `C:\MVP\rpg-site\card-images\skills\human-sestra-lazareta-s2.png` |
| Сестра лазарета | 3. Успокоительный отвар | `human-sestra-lazareta-s3.png` | `C:\MVP\rpg-site\card-images\skills\human-sestra-lazareta-s3.png` |
| Сестра лазарета | 4. Укол ланцета | `human-sestra-lazareta-s4.png` | `C:\MVP\rpg-site\card-images\skills\human-sestra-lazareta-s4.png` |
| Сестра лазарета | 5. Полевой обряд | `human-sestra-lazareta-s5.png` | `C:\MVP\rpg-site\card-images\skills\human-sestra-lazareta-s5.png` |
| Сестра лазарета | Герой. Посох героя | `human-sestra-lazareta-h-blade-1.png` | `C:\MVP\rpg-site\card-images\skills\human-sestra-lazareta-h-blade-1.png` |
| Сестра лазарета | Герой. Укол героя | `human-sestra-lazareta-h-blade-3.png` | `C:\MVP\rpg-site\card-images\skills\human-sestra-lazareta-h-blade-3.png` |
| Сестра лазарета | Герой. Малая перевязка героя | `human-sestra-lazareta-h-ward-1.png` | `C:\MVP\rpg-site\card-images\skills\human-sestra-lazareta-h-ward-1.png` |
| Сестра лазарета | Герой. Полевой обряд героя | `human-sestra-lazareta-h-ward-3.png` | `C:\MVP\rpg-site\card-images\skills\human-sestra-lazareta-h-ward-3.png` |
| Сестра лазарета | Герой. Отвар героя | `human-sestra-lazareta-h-will-1.png` | `C:\MVP\rpg-site\card-images\skills\human-sestra-lazareta-h-will-1.png` |
| Сестра лазарета | Герой. Крепкий отвар | `human-sestra-lazareta-h-will-3.png` | `C:\MVP\rpg-site\card-images\skills\human-sestra-lazareta-h-will-3.png` |
| Тихая стрела | 1. Тихий выстрел | `elf-tihaya-strela-s1.png` | `C:\MVP\rpg-site\card-images\skills\elf-tihaya-strela-s1.png` |
| Тихая стрела | 2. Второй выстрел | `elf-tihaya-strela-s2.png` | `C:\MVP\rpg-site\card-images\skills\elf-tihaya-strela-s2.png` |
| Тихая стрела | 3. Опутывание | `elf-tihaya-strela-s3.png` | `C:\MVP\rpg-site\card-images\skills\elf-tihaya-strela-s3.png` |
| Тихая стрела | 4. Стрела кроны | `elf-tihaya-strela-s4.png` | `C:\MVP\rpg-site\card-images\skills\elf-tihaya-strela-s4.png` |
| Тихая стрела | 5. Яд листвы | `elf-tihaya-strela-s5.png` | `C:\MVP\rpg-site\card-images\skills\elf-tihaya-strela-s5.png` |
| Тихая стрела | Герой. Тихий выстрел героя | `elf-tihaya-strela-h-blade-1.png` | `C:\MVP\rpg-site\card-images\skills\elf-tihaya-strela-h-blade-1.png` |
| Тихая стрела | Герой. Стрела кроны героя | `elf-tihaya-strela-h-blade-3.png` | `C:\MVP\rpg-site\card-images\skills\elf-tihaya-strela-h-blade-3.png` |
| Тихая стрела | Герой. Укрытие листвы | `elf-tihaya-strela-h-ward-1.png` | `C:\MVP\rpg-site\card-images\skills\elf-tihaya-strela-h-ward-1.png` |
| Тихая стрела | Герой. Покров листвы | `elf-tihaya-strela-h-ward-3.png` | `C:\MVP\rpg-site\card-images\skills\elf-tihaya-strela-h-ward-3.png` |
| Тихая стрела | Герой. Опутывание героя | `elf-tihaya-strela-h-will-1.png` | `C:\MVP\rpg-site\card-images\skills\elf-tihaya-strela-h-will-1.png` |
| Тихая стрела | Герой. Яд листвы героя | `elf-tihaya-strela-h-will-3.png` | `C:\MVP\rpg-site\card-images\skills\elf-tihaya-strela-h-will-3.png` |
| Ткач туманов | 1. Игла тумана | `elf-tkach-tumanov-s1.png` | `C:\MVP\rpg-site\card-images\skills\elf-tkach-tumanov-s1.png` |
| Ткач туманов | 2. Роса кроны | `elf-tkach-tumanov-s2.png` | `C:\MVP\rpg-site\card-images\skills\elf-tkach-tumanov-s2.png` |
| Ткач туманов | 3. Пелена | `elf-tkach-tumanov-s3.png` | `C:\MVP\rpg-site\card-images\skills\elf-tkach-tumanov-s3.png` |
| Ткач туманов | 4. Узел тумана | `elf-tkach-tumanov-s4.png` | `C:\MVP\rpg-site\card-images\skills\elf-tkach-tumanov-s4.png` |
| Ткач туманов | 5. Сон рощи | `elf-tkach-tumanov-s5.png` | `C:\MVP\rpg-site\card-images\skills\elf-tkach-tumanov-s5.png` |
| Ткач туманов | Герой. Игла героя | `elf-tkach-tumanov-h-blade-1.png` | `C:\MVP\rpg-site\card-images\skills\elf-tkach-tumanov-h-blade-1.png` |
| Ткач туманов | Герой. Узел героя | `elf-tkach-tumanov-h-blade-3.png` | `C:\MVP\rpg-site\card-images\skills\elf-tkach-tumanov-h-blade-3.png` |
| Ткач туманов | Герой. Роса героя | `elf-tkach-tumanov-h-ward-1.png` | `C:\MVP\rpg-site\card-images\skills\elf-tkach-tumanov-h-ward-1.png` |
| Ткач туманов | Герой. Роса рощи | `elf-tkach-tumanov-h-ward-3.png` | `C:\MVP\rpg-site\card-images\skills\elf-tkach-tumanov-h-ward-3.png` |
| Ткач туманов | Герой. Пелена героя | `elf-tkach-tumanov-h-will-1.png` | `C:\MVP\rpg-site\card-images\skills\elf-tkach-tumanov-h-will-1.png` |
| Ткач туманов | Герой. Сон рощи героя | `elf-tkach-tumanov-h-will-3.png` | `C:\MVP\rpg-site\card-images\skills\elf-tkach-tumanov-h-will-3.png` |
| Костяной ратник | 1. Удар кости | `undead-kostyanoy-ratnik-s1.png` | `C:\MVP\rpg-site\card-images\skills\undead-kostyanoy-ratnik-s1.png` |
| Костяной ратник | 2. Сбор праха | `undead-kostyanoy-ratnik-s2.png` | `C:\MVP\rpg-site\card-images\skills\undead-kostyanoy-ratnik-s2.png` |
| Костяной ратник | 3. Скрежет | `undead-kostyanoy-ratnik-s3.png` | `C:\MVP\rpg-site\card-images\skills\undead-kostyanoy-ratnik-s3.png` |
| Костяной ратник | 4. Щитовой толчок | `undead-kostyanoy-ratnik-s4.png` | `C:\MVP\rpg-site\card-images\skills\undead-kostyanoy-ratnik-s4.png` |
| Костяной ратник | 5. Костяной таран | `undead-kostyanoy-ratnik-s5.png` | `C:\MVP\rpg-site\card-images\skills\undead-kostyanoy-ratnik-s5.png` |
| Костяной ратник | Герой. Удар кости героя | `undead-kostyanoy-ratnik-h-blade-1.png` | `C:\MVP\rpg-site\card-images\skills\undead-kostyanoy-ratnik-h-blade-1.png` |
| Костяной ратник | Герой. Таран героя | `undead-kostyanoy-ratnik-h-blade-3.png` | `C:\MVP\rpg-site\card-images\skills\undead-kostyanoy-ratnik-h-blade-3.png` |
| Костяной ратник | Герой. Сбор праха героя | `undead-kostyanoy-ratnik-h-ward-1.png` | `C:\MVP\rpg-site\card-images\skills\undead-kostyanoy-ratnik-h-ward-1.png` |
| Костяной ратник | Герой. Щит ратника | `undead-kostyanoy-ratnik-h-ward-3.png` | `C:\MVP\rpg-site\card-images\skills\undead-kostyanoy-ratnik-h-ward-3.png` |
| Костяной ратник | Герой. Скрежет героя | `undead-kostyanoy-ratnik-h-will-1.png` | `C:\MVP\rpg-site\card-images\skills\undead-kostyanoy-ratnik-h-will-1.png` |
| Костяной ратник | Герой. Скрежет строя | `undead-kostyanoy-ratnik-h-will-3.png` | `C:\MVP\rpg-site\card-images\skills\undead-kostyanoy-ratnik-h-will-3.png` |
| Некромант праха | 1. Костяной шип | `undead-nekromant-prakha-s1.png` | `C:\MVP\rpg-site\card-images\skills\undead-nekromant-prakha-s1.png` |
| Некромант праха | 2. Подъём слуги | `undead-nekromant-prakha-s2.png` | `C:\MVP\rpg-site\card-images\skills\undead-nekromant-prakha-s2.png` |
| Некромант праха | 3. Саван | `undead-nekromant-prakha-s3.png` | `C:\MVP\rpg-site\card-images\skills\undead-nekromant-prakha-s3.png` |
| Некромант праха | 4. Жатва | `undead-nekromant-prakha-s4.png` | `C:\MVP\rpg-site\card-images\skills\undead-nekromant-prakha-s4.png` |
| Некромант праха | 5. Прах могил | `undead-nekromant-prakha-s5.png` | `C:\MVP\rpg-site\card-images\skills\undead-nekromant-prakha-s5.png` |
| Некромант праха | Герой. Шип героя | `undead-nekromant-prakha-h-blade-1.png` | `C:\MVP\rpg-site\card-images\skills\undead-nekromant-prakha-h-blade-1.png` |
| Некромант праха | Герой. Костяная жатва | `undead-nekromant-prakha-h-blade-3.png` | `C:\MVP\rpg-site\card-images\skills\undead-nekromant-prakha-h-blade-3.png` |
| Некромант праха | Герой. Подъём героя | `undead-nekromant-prakha-h-ward-1.png` | `C:\MVP\rpg-site\card-images\skills\undead-nekromant-prakha-h-ward-1.png` |
| Некромант праха | Герой. Подъём стража | `undead-nekromant-prakha-h-ward-3.png` | `C:\MVP\rpg-site\card-images\skills\undead-nekromant-prakha-h-ward-3.png` |
| Некромант праха | Герой. Саван героя | `undead-nekromant-prakha-h-will-1.png` | `C:\MVP\rpg-site\card-images\skills\undead-nekromant-prakha-h-will-1.png` |
| Некромант праха | Герой. Прах могил героя | `undead-nekromant-prakha-h-will-3.png` | `C:\MVP\rpg-site\card-images\skills\undead-nekromant-prakha-h-will-3.png` |
| Вестник рассвета | 1. Луч рассвета | `angel-vestnik-rassveta-s1.png` | `C:\MVP\rpg-site\card-images\skills\angel-vestnik-rassveta-s1.png` |
| Вестник рассвета | 2. Копьё света | `angel-vestnik-rassveta-s2.png` | `C:\MVP\rpg-site\card-images\skills\angel-vestnik-rassveta-s2.png` |
| Вестник рассвета | 3. Ослепление | `angel-vestnik-rassveta-s3.png` | `C:\MVP\rpg-site\card-images\skills\angel-vestnik-rassveta-s3.png` |
| Вестник рассвета | 4. Удар зари | `angel-vestnik-rassveta-s4.png` | `C:\MVP\rpg-site\card-images\skills\angel-vestnik-rassveta-s4.png` |
| Вестник рассвета | 5. Печать света | `angel-vestnik-rassveta-s5.png` | `C:\MVP\rpg-site\card-images\skills\angel-vestnik-rassveta-s5.png` |
| Вестник рассвета | Герой. Луч героя | `angel-vestnik-rassveta-h-blade-1.png` | `C:\MVP\rpg-site\card-images\skills\angel-vestnik-rassveta-h-blade-1.png` |
| Вестник рассвета | Герой. Удар зари героя | `angel-vestnik-rassveta-h-blade-3.png` | `C:\MVP\rpg-site\card-images\skills\angel-vestnik-rassveta-h-blade-3.png` |
| Вестник рассвета | Герой. Благословение героя | `angel-vestnik-rassveta-h-ward-1.png` | `C:\MVP\rpg-site\card-images\skills\angel-vestnik-rassveta-h-ward-1.png` |
| Вестник рассвета | Герой. Свет рассвета | `angel-vestnik-rassveta-h-ward-3.png` | `C:\MVP\rpg-site\card-images\skills\angel-vestnik-rassveta-h-ward-3.png` |
| Вестник рассвета | Герой. Ослепление героя | `angel-vestnik-rassveta-h-will-1.png` | `C:\MVP\rpg-site\card-images\skills\angel-vestnik-rassveta-h-will-1.png` |
| Вестник рассвета | Герой. Печать света героя | `angel-vestnik-rassveta-h-will-3.png` | `C:\MVP\rpg-site\card-images\skills\angel-vestnik-rassveta-h-will-3.png` |
| Хранительница имён | 1. Касание храма | `angel-khranitelnitsa-imen-s1.png` | `C:\MVP\rpg-site\card-images\skills\angel-khranitelnitsa-imen-s1.png` |
| Хранительница имён | 2. Имя защиты | `angel-khranitelnitsa-imen-s2.png` | `C:\MVP\rpg-site\card-images\skills\angel-khranitelnitsa-imen-s2.png` |
| Хранительница имён | 3. Запрет удара | `angel-khranitelnitsa-imen-s3.png` | `C:\MVP\rpg-site\card-images\skills\angel-khranitelnitsa-imen-s3.png` |
| Хранительница имён | 4. Кара имени | `angel-khranitelnitsa-imen-s4.png` | `C:\MVP\rpg-site\card-images\skills\angel-khranitelnitsa-imen-s4.png` |
| Хранительница имён | 5. Круг хранительницы | `angel-khranitelnitsa-imen-s5.png` | `C:\MVP\rpg-site\card-images\skills\angel-khranitelnitsa-imen-s5.png` |
| Хранительница имён | Герой. Касание героя | `angel-khranitelnitsa-imen-h-blade-1.png` | `C:\MVP\rpg-site\card-images\skills\angel-khranitelnitsa-imen-h-blade-1.png` |
| Хранительница имён | Герой. Кара героя | `angel-khranitelnitsa-imen-h-blade-3.png` | `C:\MVP\rpg-site\card-images\skills\angel-khranitelnitsa-imen-h-blade-3.png` |
| Хранительница имён | Герой. Имя защиты героя | `angel-khranitelnitsa-imen-h-ward-1.png` | `C:\MVP\rpg-site\card-images\skills\angel-khranitelnitsa-imen-h-ward-1.png` |
| Хранительница имён | Герой. Круг хранительницы героя | `angel-khranitelnitsa-imen-h-ward-3.png` | `C:\MVP\rpg-site\card-images\skills\angel-khranitelnitsa-imen-h-ward-3.png` |
| Хранительница имён | Герой. Запрет героя | `angel-khranitelnitsa-imen-h-will-1.png` | `C:\MVP\rpg-site\card-images\skills\angel-khranitelnitsa-imen-h-will-1.png` |
| Хранительница имён | Герой. Запрет удара героя | `angel-khranitelnitsa-imen-h-will-3.png` | `C:\MVP\rpg-site\card-images\skills\angel-khranitelnitsa-imen-h-will-3.png` |
| Пепельный виверн | 1. Пепельный коготь | `dragon-pepelnyy-vivern-s1.png` | `C:\MVP\rpg-site\card-images\skills\dragon-pepelnyy-vivern-s1.png` |
| Пепельный виверн | 2. Короткое пламя | `dragon-pepelnyy-vivern-s2.png` | `C:\MVP\rpg-site\card-images\skills\dragon-pepelnyy-vivern-s2.png` |
| Пепельный виверн | 3. Жар чешуи | `dragon-pepelnyy-vivern-s3.png` | `C:\MVP\rpg-site\card-images\skills\dragon-pepelnyy-vivern-s3.png` |
| Пепельный виверн | 4. Пикирование | `dragon-pepelnyy-vivern-s4.png` | `C:\MVP\rpg-site\card-images\skills\dragon-pepelnyy-vivern-s4.png` |
| Пепельный виверн | 5. Хвост виверна | `dragon-pepelnyy-vivern-s5.png` | `C:\MVP\rpg-site\card-images\skills\dragon-pepelnyy-vivern-s5.png` |
| Пепельный виверн | Герой. Коготь героя | `dragon-pepelnyy-vivern-h-blade-1.png` | `C:\MVP\rpg-site\card-images\skills\dragon-pepelnyy-vivern-h-blade-1.png` |
| Пепельный виверн | Герой. Пикирование героя | `dragon-pepelnyy-vivern-h-blade-3.png` | `C:\MVP\rpg-site\card-images\skills\dragon-pepelnyy-vivern-h-blade-3.png` |
| Пепельный виверн | Герой. Чешуя героя | `dragon-pepelnyy-vivern-h-ward-1.png` | `C:\MVP\rpg-site\card-images\skills\dragon-pepelnyy-vivern-h-ward-1.png` |
| Пепельный виверн | Герой. Панцирь виверна | `dragon-pepelnyy-vivern-h-ward-3.png` | `C:\MVP\rpg-site\card-images\skills\dragon-pepelnyy-vivern-h-ward-3.png` |
| Пепельный виверн | Герой. Жар виверна | `dragon-pepelnyy-vivern-h-will-1.png` | `C:\MVP\rpg-site\card-images\skills\dragon-pepelnyy-vivern-h-will-1.png` |
| Пепельный виверн | Герой. Пепельное пламя | `dragon-pepelnyy-vivern-h-will-3.png` | `C:\MVP\rpg-site\card-images\skills\dragon-pepelnyy-vivern-h-will-3.png` |
| Искра морока | 1. Укол искры | `fairy-iskra-moroka-s1.png` | `C:\MVP\rpg-site\card-images\skills\fairy-iskra-moroka-s1.png` |
| Искра морока | 2. Пыльца | `fairy-iskra-moroka-s2.png` | `C:\MVP\rpg-site\card-images\skills\fairy-iskra-moroka-s2.png` |
| Искра морока | 3. Морок | `fairy-iskra-moroka-s3.png` | `C:\MVP\rpg-site\card-images\skills\fairy-iskra-moroka-s3.png` |
| Искра морока | 4. Вспышка | `fairy-iskra-moroka-s4.png` | `C:\MVP\rpg-site\card-images\skills\fairy-iskra-moroka-s4.png` |
| Искра морока | 5. Сон-трава | `fairy-iskra-moroka-s5.png` | `C:\MVP\rpg-site\card-images\skills\fairy-iskra-moroka-s5.png` |
| Искра морока | Герой. Укол искры героя | `fairy-iskra-moroka-h-blade-1.png` | `C:\MVP\rpg-site\card-images\skills\fairy-iskra-moroka-h-blade-1.png` |
| Искра морока | Герой. Вспышка морока | `fairy-iskra-moroka-h-blade-3.png` | `C:\MVP\rpg-site\card-images\skills\fairy-iskra-moroka-h-blade-3.png` |
| Искра морока | Герой. Пыльца героя | `fairy-iskra-moroka-h-ward-1.png` | `C:\MVP\rpg-site\card-images\skills\fairy-iskra-moroka-h-ward-1.png` |
| Искра морока | Герой. Облако пыльцы | `fairy-iskra-moroka-h-ward-3.png` | `C:\MVP\rpg-site\card-images\skills\fairy-iskra-moroka-h-ward-3.png` |
| Искра морока | Герой. Морок героя | `fairy-iskra-moroka-h-will-1.png` | `C:\MVP\rpg-site\card-images\skills\fairy-iskra-moroka-h-will-1.png` |
| Искра морока | Герой. Сон-трава героя | `fairy-iskra-moroka-h-will-3.png` | `C:\MVP\rpg-site\card-images\skills\fairy-iskra-moroka-h-will-3.png` |
| Королева росы | 1. Капля росы | `fairy-koroleva-rosy-s1.png` | `C:\MVP\rpg-site\card-images\skills\fairy-koroleva-rosy-s1.png` |
| Королева росы | 2. Сад королевы | `fairy-koroleva-rosy-s2.png` | `C:\MVP\rpg-site\card-images\skills\fairy-koroleva-rosy-s2.png` |
| Королева росы | 3. Венец сна | `fairy-koroleva-rosy-s3.png` | `C:\MVP\rpg-site\card-images\skills\fairy-koroleva-rosy-s3.png` |
| Королева росы | 4. Шип розы | `fairy-koroleva-rosy-s4.png` | `C:\MVP\rpg-site\card-images\skills\fairy-koroleva-rosy-s4.png` |
| Королева росы | 5. Росяной мор | `fairy-koroleva-rosy-s5.png` | `C:\MVP\rpg-site\card-images\skills\fairy-koroleva-rosy-s5.png` |
| Королева росы | Герой. Капля героя | `fairy-koroleva-rosy-h-blade-1.png` | `C:\MVP\rpg-site\card-images\skills\fairy-koroleva-rosy-h-blade-1.png` |
| Королева росы | Герой. Шип героя | `fairy-koroleva-rosy-h-blade-3.png` | `C:\MVP\rpg-site\card-images\skills\fairy-koroleva-rosy-h-blade-3.png` |
| Королева росы | Герой. Сад героя | `fairy-koroleva-rosy-h-ward-1.png` | `C:\MVP\rpg-site\card-images\skills\fairy-koroleva-rosy-h-ward-1.png` |
| Королева росы | Герой. Сад королевы героя | `fairy-koroleva-rosy-h-ward-3.png` | `C:\MVP\rpg-site\card-images\skills\fairy-koroleva-rosy-h-ward-3.png` |
| Королева росы | Герой. Венец героя | `fairy-koroleva-rosy-h-will-1.png` | `C:\MVP\rpg-site\card-images\skills\fairy-koroleva-rosy-h-will-1.png` |
| Королева росы | Герой. Росяной мор героя | `fairy-koroleva-rosy-h-will-3.png` | `C:\MVP\rpg-site\card-images\skills\fairy-koroleva-rosy-h-will-3.png` |
| Лиса семи хвостов | 1. Хвост-клинок | `kitsune-lisa-semi-khvostov-s1.png` | `C:\MVP\rpg-site\card-images\skills\kitsune-lisa-semi-khvostov-s1.png` |
| Лиса семи хвостов | 2. Лисий обман | `kitsune-lisa-semi-khvostov-s2.png` | `C:\MVP\rpg-site\card-images\skills\kitsune-lisa-semi-khvostov-s2.png` |
| Лиса семи хвостов | 3. Смена личины | `kitsune-lisa-semi-khvostov-s3.png` | `C:\MVP\rpg-site\card-images\skills\kitsune-lisa-semi-khvostov-s3.png` |
| Лиса семи хвостов | 4. Седьмой хвост | `kitsune-lisa-semi-khvostov-s4.png` | `C:\MVP\rpg-site\card-images\skills\kitsune-lisa-semi-khvostov-s4.png` |
| Лиса семи хвостов | 5. Наваждение | `kitsune-lisa-semi-khvostov-s5.png` | `C:\MVP\rpg-site\card-images\skills\kitsune-lisa-semi-khvostov-s5.png` |
| Лиса семи хвостов | Герой. Хвост героя | `kitsune-lisa-semi-khvostov-h-blade-1.png` | `C:\MVP\rpg-site\card-images\skills\kitsune-lisa-semi-khvostov-h-blade-1.png` |
| Лиса семи хвостов | Герой. Седьмой хвост героя | `kitsune-lisa-semi-khvostov-h-blade-3.png` | `C:\MVP\rpg-site\card-images\skills\kitsune-lisa-semi-khvostov-h-blade-3.png` |
| Лиса семи хвостов | Герой. Лисий обман героя | `kitsune-lisa-semi-khvostov-h-ward-1.png` | `C:\MVP\rpg-site\card-images\skills\kitsune-lisa-semi-khvostov-h-ward-1.png` |
| Лиса семи хвостов | Герой. Хвосты защиты | `kitsune-lisa-semi-khvostov-h-ward-3.png` | `C:\MVP\rpg-site\card-images\skills\kitsune-lisa-semi-khvostov-h-ward-3.png` |
| Лиса семи хвостов | Герой. Наваждение героя | `kitsune-lisa-semi-khvostov-h-will-1.png` | `C:\MVP\rpg-site\card-images\skills\kitsune-lisa-semi-khvostov-h-will-1.png` |
| Лиса семи хвостов | Герой. Полное наваждение | `kitsune-lisa-semi-khvostov-h-will-3.png` | `C:\MVP\rpg-site\card-images\skills\kitsune-lisa-semi-khvostov-h-will-3.png` |
| Тень фонаря | 1. Удар из тени | `kitsune-ten-fonarya-s1.png` | `C:\MVP\rpg-site\card-images\skills\kitsune-ten-fonarya-s1.png` |
| Тень фонаря | 2. Двойник | `kitsune-ten-fonarya-s2.png` | `C:\MVP\rpg-site\card-images\skills\kitsune-ten-fonarya-s2.png` |
| Тень фонаря | 3. Гаснущий свет | `kitsune-ten-fonarya-s3.png` | `C:\MVP\rpg-site\card-images\skills\kitsune-ten-fonarya-s3.png` |
| Тень фонаря | 4. Прыжок фонаря | `kitsune-ten-fonarya-s4.png` | `C:\MVP\rpg-site\card-images\skills\kitsune-ten-fonarya-s4.png` |
| Тень фонаря | 5. Тлеющий фитиль | `kitsune-ten-fonarya-s5.png` | `C:\MVP\rpg-site\card-images\skills\kitsune-ten-fonarya-s5.png` |
| Тень фонаря | Герой. Удар тени героя | `kitsune-ten-fonarya-h-blade-1.png` | `C:\MVP\rpg-site\card-images\skills\kitsune-ten-fonarya-h-blade-1.png` |
| Тень фонаря | Герой. Прыжок героя | `kitsune-ten-fonarya-h-blade-3.png` | `C:\MVP\rpg-site\card-images\skills\kitsune-ten-fonarya-h-blade-3.png` |
| Тень фонаря | Герой. Двойник героя | `kitsune-ten-fonarya-h-ward-1.png` | `C:\MVP\rpg-site\card-images\skills\kitsune-ten-fonarya-h-ward-1.png` |
| Тень фонаря | Герой. Двойник фонаря | `kitsune-ten-fonarya-h-ward-3.png` | `C:\MVP\rpg-site\card-images\skills\kitsune-ten-fonarya-h-ward-3.png` |
| Тень фонаря | Герой. Гаснущий фитиль | `kitsune-ten-fonarya-h-will-1.png` | `C:\MVP\rpg-site\card-images\skills\kitsune-ten-fonarya-h-will-1.png` |
| Тень фонаря | Герой. Тлеющий фитиль героя | `kitsune-ten-fonarya-h-will-3.png` | `C:\MVP\rpg-site\card-images\skills\kitsune-ten-fonarya-h-will-3.png` |
| Базальтовый страж | 1. Каменный удар | `golem-bazaltovyy-strazh-s1.png` | `C:\MVP\rpg-site\card-images\skills\golem-bazaltovyy-strazh-s1.png` |
| Базальтовый страж | 2. Скол брони | `golem-bazaltovyy-strazh-s2.png` | `C:\MVP\rpg-site\card-images\skills\golem-bazaltovyy-strazh-s2.png` |
| Базальтовый страж | 3. Обвал | `golem-bazaltovyy-strazh-s3.png` | `C:\MVP\rpg-site\card-images\skills\golem-bazaltovyy-strazh-s3.png` |
| Базальтовый страж | 4. Удар плиты | `golem-bazaltovyy-strazh-s4.png` | `C:\MVP\rpg-site\card-images\skills\golem-bazaltovyy-strazh-s4.png` |
| Базальтовый страж | 5. Трещина | `golem-bazaltovyy-strazh-s5.png` | `C:\MVP\rpg-site\card-images\skills\golem-bazaltovyy-strazh-s5.png` |
| Базальтовый страж | Герой. Каменный удар героя | `golem-bazaltovyy-strazh-h-blade-1.png` | `C:\MVP\rpg-site\card-images\skills\golem-bazaltovyy-strazh-h-blade-1.png` |
| Базальтовый страж | Герой. Удар плиты героя | `golem-bazaltovyy-strazh-h-blade-3.png` | `C:\MVP\rpg-site\card-images\skills\golem-bazaltovyy-strazh-h-blade-3.png` |
| Базальтовый страж | Герой. Скол героя | `golem-bazaltovyy-strazh-h-ward-1.png` | `C:\MVP\rpg-site\card-images\skills\golem-bazaltovyy-strazh-h-ward-1.png` |
| Базальтовый страж | Герой. Врата стража | `golem-bazaltovyy-strazh-h-ward-3.png` | `C:\MVP\rpg-site\card-images\skills\golem-bazaltovyy-strazh-h-ward-3.png` |
| Базальтовый страж | Герой. Обвал героя | `golem-bazaltovyy-strazh-h-will-1.png` | `C:\MVP\rpg-site\card-images\skills\golem-bazaltovyy-strazh-h-will-1.png` |
| Базальтовый страж | Герой. Трещина героя | `golem-bazaltovyy-strazh-h-will-3.png` | `C:\MVP\rpg-site\card-images\skills\golem-bazaltovyy-strazh-h-will-3.png` |

### Спрайты для выхода персонажа с карты

| Герой | Поза | Файл | Куда положить |
| --- | --- | --- | --- |
| Алая графиня | стойка | `vampire-alaya-grafinya-idle.png` | `C:\MVP\rpg-site\card-images\battle\vampire-alaya-grafinya-idle.png` |
| Алая графиня | удар | `vampire-alaya-grafinya-attack.png` | `C:\MVP\rpg-site\card-images\battle\vampire-alaya-grafinya-attack.png` |
| Алая графиня | лечение или проклятие | `vampire-alaya-grafinya-cast.png` | `C:\MVP\rpg-site\card-images\battle\vampire-alaya-grafinya-cast.png` |
| Ночной цирюльник | стойка | `vampire-nochnoy-tsiryulnik-idle.png` | `C:\MVP\rpg-site\card-images\battle\vampire-nochnoy-tsiryulnik-idle.png` |
| Ночной цирюльник | удар | `vampire-nochnoy-tsiryulnik-attack.png` | `C:\MVP\rpg-site\card-images\battle\vampire-nochnoy-tsiryulnik-attack.png` |
| Ночной цирюльник | лечение или проклятие | `vampire-nochnoy-tsiryulnik-cast.png` | `C:\MVP\rpg-site\card-images\battle\vampire-nochnoy-tsiryulnik-cast.png` |
| Князь углей | стойка | `demon-knyaz-ugley-idle.png` | `C:\MVP\rpg-site\card-images\battle\demon-knyaz-ugley-idle.png` |
| Князь углей | удар | `demon-knyaz-ugley-attack.png` | `C:\MVP\rpg-site\card-images\battle\demon-knyaz-ugley-attack.png` |
| Князь углей | лечение или проклятие | `demon-knyaz-ugley-cast.png` | `C:\MVP\rpg-site\card-images\battle\demon-knyaz-ugley-cast.png` |
| Серый следопыт | стойка | `werewolf-seryy-sledopyt-idle.png` | `C:\MVP\rpg-site\card-images\battle\werewolf-seryy-sledopyt-idle.png` |
| Серый следопыт | удар | `werewolf-seryy-sledopyt-attack.png` | `C:\MVP\rpg-site\card-images\battle\werewolf-seryy-sledopyt-attack.png` |
| Серый следопыт | лечение или проклятие | `werewolf-seryy-sledopyt-cast.png` | `C:\MVP\rpg-site\card-images\battle\werewolf-seryy-sledopyt-cast.png` |
| Жрица полнолуния | стойка | `werewolf-zhritsa-polnoluniya-idle.png` | `C:\MVP\rpg-site\card-images\battle\werewolf-zhritsa-polnoluniya-idle.png` |
| Жрица полнолуния | удар | `werewolf-zhritsa-polnoluniya-attack.png` | `C:\MVP\rpg-site\card-images\battle\werewolf-zhritsa-polnoluniya-attack.png` |
| Жрица полнолуния | лечение или проклятие | `werewolf-zhritsa-polnoluniya-cast.png` | `C:\MVP\rpg-site\card-images\battle\werewolf-zhritsa-polnoluniya-cast.png` |
| Великий каган | стойка | `orc-velikiy-kagan-idle.png` | `C:\MVP\rpg-site\card-images\battle\orc-velikiy-kagan-idle.png` |
| Великий каган | удар | `orc-velikiy-kagan-attack.png` | `C:\MVP\rpg-site\card-images\battle\orc-velikiy-kagan-attack.png` |
| Великий каган | лечение или проклятие | `orc-velikiy-kagan-cast.png` | `C:\MVP\rpg-site\card-images\battle\orc-velikiy-kagan-cast.png` |
| Капитан строя | стойка | `human-kapitan-stroya-idle.png` | `C:\MVP\rpg-site\card-images\battle\human-kapitan-stroya-idle.png` |
| Капитан строя | удар | `human-kapitan-stroya-attack.png` | `C:\MVP\rpg-site\card-images\battle\human-kapitan-stroya-attack.png` |
| Капитан строя | лечение или проклятие | `human-kapitan-stroya-cast.png` | `C:\MVP\rpg-site\card-images\battle\human-kapitan-stroya-cast.png` |
| Сестра лазарета | стойка | `human-sestra-lazareta-idle.png` | `C:\MVP\rpg-site\card-images\battle\human-sestra-lazareta-idle.png` |
| Сестра лазарета | удар | `human-sestra-lazareta-attack.png` | `C:\MVP\rpg-site\card-images\battle\human-sestra-lazareta-attack.png` |
| Сестра лазарета | лечение или проклятие | `human-sestra-lazareta-cast.png` | `C:\MVP\rpg-site\card-images\battle\human-sestra-lazareta-cast.png` |
| Тихая стрела | стойка | `elf-tihaya-strela-idle.png` | `C:\MVP\rpg-site\card-images\battle\elf-tihaya-strela-idle.png` |
| Тихая стрела | удар | `elf-tihaya-strela-attack.png` | `C:\MVP\rpg-site\card-images\battle\elf-tihaya-strela-attack.png` |
| Тихая стрела | лечение или проклятие | `elf-tihaya-strela-cast.png` | `C:\MVP\rpg-site\card-images\battle\elf-tihaya-strela-cast.png` |
| Ткач туманов | стойка | `elf-tkach-tumanov-idle.png` | `C:\MVP\rpg-site\card-images\battle\elf-tkach-tumanov-idle.png` |
| Ткач туманов | удар | `elf-tkach-tumanov-attack.png` | `C:\MVP\rpg-site\card-images\battle\elf-tkach-tumanov-attack.png` |
| Ткач туманов | лечение или проклятие | `elf-tkach-tumanov-cast.png` | `C:\MVP\rpg-site\card-images\battle\elf-tkach-tumanov-cast.png` |
| Костяной ратник | стойка | `undead-kostyanoy-ratnik-idle.png` | `C:\MVP\rpg-site\card-images\battle\undead-kostyanoy-ratnik-idle.png` |
| Костяной ратник | удар | `undead-kostyanoy-ratnik-attack.png` | `C:\MVP\rpg-site\card-images\battle\undead-kostyanoy-ratnik-attack.png` |
| Костяной ратник | лечение или проклятие | `undead-kostyanoy-ratnik-cast.png` | `C:\MVP\rpg-site\card-images\battle\undead-kostyanoy-ratnik-cast.png` |
| Некромант праха | стойка | `undead-nekromant-prakha-idle.png` | `C:\MVP\rpg-site\card-images\battle\undead-nekromant-prakha-idle.png` |
| Некромант праха | удар | `undead-nekromant-prakha-attack.png` | `C:\MVP\rpg-site\card-images\battle\undead-nekromant-prakha-attack.png` |
| Некромант праха | лечение или проклятие | `undead-nekromant-prakha-cast.png` | `C:\MVP\rpg-site\card-images\battle\undead-nekromant-prakha-cast.png` |
| Вестник рассвета | стойка | `angel-vestnik-rassveta-idle.png` | `C:\MVP\rpg-site\card-images\battle\angel-vestnik-rassveta-idle.png` |
| Вестник рассвета | удар | `angel-vestnik-rassveta-attack.png` | `C:\MVP\rpg-site\card-images\battle\angel-vestnik-rassveta-attack.png` |
| Вестник рассвета | лечение или проклятие | `angel-vestnik-rassveta-cast.png` | `C:\MVP\rpg-site\card-images\battle\angel-vestnik-rassveta-cast.png` |
| Хранительница имён | стойка | `angel-khranitelnitsa-imen-idle.png` | `C:\MVP\rpg-site\card-images\battle\angel-khranitelnitsa-imen-idle.png` |
| Хранительница имён | удар | `angel-khranitelnitsa-imen-attack.png` | `C:\MVP\rpg-site\card-images\battle\angel-khranitelnitsa-imen-attack.png` |
| Хранительница имён | лечение или проклятие | `angel-khranitelnitsa-imen-cast.png` | `C:\MVP\rpg-site\card-images\battle\angel-khranitelnitsa-imen-cast.png` |
| Пепельный виверн | стойка | `dragon-pepelnyy-vivern-idle.png` | `C:\MVP\rpg-site\card-images\battle\dragon-pepelnyy-vivern-idle.png` |
| Пепельный виверн | удар | `dragon-pepelnyy-vivern-attack.png` | `C:\MVP\rpg-site\card-images\battle\dragon-pepelnyy-vivern-attack.png` |
| Пепельный виверн | лечение или проклятие | `dragon-pepelnyy-vivern-cast.png` | `C:\MVP\rpg-site\card-images\battle\dragon-pepelnyy-vivern-cast.png` |
| Искра морока | стойка | `fairy-iskra-moroka-idle.png` | `C:\MVP\rpg-site\card-images\battle\fairy-iskra-moroka-idle.png` |
| Искра морока | удар | `fairy-iskra-moroka-attack.png` | `C:\MVP\rpg-site\card-images\battle\fairy-iskra-moroka-attack.png` |
| Искра морока | лечение или проклятие | `fairy-iskra-moroka-cast.png` | `C:\MVP\rpg-site\card-images\battle\fairy-iskra-moroka-cast.png` |
| Королева росы | стойка | `fairy-koroleva-rosy-idle.png` | `C:\MVP\rpg-site\card-images\battle\fairy-koroleva-rosy-idle.png` |
| Королева росы | удар | `fairy-koroleva-rosy-attack.png` | `C:\MVP\rpg-site\card-images\battle\fairy-koroleva-rosy-attack.png` |
| Королева росы | лечение или проклятие | `fairy-koroleva-rosy-cast.png` | `C:\MVP\rpg-site\card-images\battle\fairy-koroleva-rosy-cast.png` |
| Лиса семи хвостов | стойка | `kitsune-lisa-semi-khvostov-idle.png` | `C:\MVP\rpg-site\card-images\battle\kitsune-lisa-semi-khvostov-idle.png` |
| Лиса семи хвостов | удар | `kitsune-lisa-semi-khvostov-attack.png` | `C:\MVP\rpg-site\card-images\battle\kitsune-lisa-semi-khvostov-attack.png` |
| Лиса семи хвостов | лечение или проклятие | `kitsune-lisa-semi-khvostov-cast.png` | `C:\MVP\rpg-site\card-images\battle\kitsune-lisa-semi-khvostov-cast.png` |
| Тень фонаря | стойка | `kitsune-ten-fonarya-idle.png` | `C:\MVP\rpg-site\card-images\battle\kitsune-ten-fonarya-idle.png` |
| Тень фонаря | удар | `kitsune-ten-fonarya-attack.png` | `C:\MVP\rpg-site\card-images\battle\kitsune-ten-fonarya-attack.png` |
| Тень фонаря | лечение или проклятие | `kitsune-ten-fonarya-cast.png` | `C:\MVP\rpg-site\card-images\battle\kitsune-ten-fonarya-cast.png` |
| Базальтовый страж | стойка | `golem-bazaltovyy-strazh-idle.png` | `C:\MVP\rpg-site\card-images\battle\golem-bazaltovyy-strazh-idle.png` |
| Базальтовый страж | удар | `golem-bazaltovyy-strazh-attack.png` | `C:\MVP\rpg-site\card-images\battle\golem-bazaltovyy-strazh-attack.png` |
| Базальтовый страж | лечение или проклятие | `golem-bazaltovyy-strazh-cast.png` | `C:\MVP\rpg-site\card-images\battle\golem-bazaltovyy-strazh-cast.png` |

---

## Заклинания

### 1. Огненная стрела

- Код: `fire-bolt`
- Тип: Урон
- Редкость: `RARE`
- Мана: 2
- Действие: Наносит 4 урона выбранной карте соперника.
- Файл: `fire-bolt.png`
- Куда положить: `C:\MVP\rpg-site\card-images\spells\fire-bolt.png`
- Промпт:

```
Anime fantasy spell card art, spell Огненная стрела, a burning arrow of orange fire flying toward a distant enemy silhouette, sparks and heat haze, cinematic lighting, detailed illustration, full card artwork, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

### 2. Ледяная стрела

- Код: `frost-bolt`
- Тип: Урон
- Редкость: `RARE`
- Мана: 2
- Действие: Наносит 3 урона выбранной карте соперника.
- Файл: `frost-bolt.png`
- Куда положить: `C:\MVP\rpg-site\card-images\spells\frost-bolt.png`
- Промпт:

```
Anime fantasy spell card art, spell Ледяная стрела, a crystal ice arrow trailing frost mist, blue-white shards, cold moonlight, cinematic lighting, detailed illustration, full card artwork, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

### 3. Тёмный удар

- Код: `shadow-strike`
- Тип: Урон
- Редкость: `EPIC`
- Мана: 4
- Действие: Наносит 6 урона выбранной карте соперника.
- Файл: `shadow-strike.png`
- Куда положить: `C:\MVP\rpg-site\card-images\spells\shadow-strike.png`
- Промпт:

```
Anime fantasy spell card art, spell Тёмный удар, a dark blade cutting through violet shadow, black smoke and a single crimson glint, cinematic lighting, detailed illustration, full card artwork, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

### 4. Касание смерти

- Код: `death-touch`
- Тип: Урон
- Редкость: `LEGENDARY`
- Мана: 5
- Действие: Наносит 8 урона выбранной карте соперника.
- Файл: `death-touch.png`
- Куда положить: `C:\MVP\rpg-site\card-images\spells\death-touch.png`
- Промпт:

```
Anime fantasy spell card art, spell Касание смерти, a skeletal pale hand reaching forward, grave dust, dying candlelight, fatal chill, cinematic lighting, detailed illustration, full card artwork, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

### 5. Малое исцеление

- Код: `minor-heal`
- Тип: Лечение
- Редкость: `RARE`
- Мана: 2
- Действие: Восстанавливает 4 стойкости выбранной своей карте.
- Файл: `minor-heal.png`
- Куда положить: `C:\MVP\rpg-site\card-images\spells\minor-heal.png`
- Промпт:

```
Anime fantasy spell card art, spell Малое исцеление, a small golden healing spark above an open palm, warm light, soft bandages, cinematic lighting, detailed illustration, full card artwork, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

### 6. Свет жизни

- Код: `life-light`
- Тип: Лечение
- Редкость: `EPIC`
- Мана: 3
- Действие: Восстанавливает 7 стойкости выбранной своей карте.
- Файл: `life-light.png`
- Куда положить: `C:\MVP\rpg-site\card-images\spells\life-light.png`
- Промпт:

```
Anime fantasy spell card art, spell Свет жизни, a radiant column of living light knitting wounds, green-gold glow, gentle rays, cinematic lighting, detailed illustration, full card artwork, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

### 7. Щит крови

- Код: `blood-shield`
- Тип: Лечение
- Редкость: `LEGENDARY`
- Мана: 5
- Действие: Восстанавливает 10 стойкости выбранной своей карте.
- Файл: `blood-shield.png`
- Куда положить: `C:\MVP\rpg-site\card-images\spells\blood-shield.png`
- Промпт:

```
Anime fantasy spell card art, spell Щит крови, a crimson blood barrier sealing a wound, ruby droplets turning into a protective dome, cinematic lighting, detailed illustration, full card artwork, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

### 8. Порча

- Код: `blight`
- Тип: Ослабление
- Редкость: `RARE`
- Мана: 3
- Действие: Ослабляет карту соперника на 2 на 2 хода.
- Файл: `blight.png`
- Куда положить: `C:\MVP\rpg-site\card-images\spells\blight.png`
- Промпт:

```
Anime fantasy spell card art, spell Порча, a sickly green stain spreading over a weapon, wilting petals, weakened steel, cinematic lighting, detailed illustration, full card artwork, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

### 9. Оковы

- Код: `shackles`
- Тип: Ослабление
- Редкость: `EPIC`
- Мана: 4
- Действие: Ослабляет карту соперника на 3 на 2 хода.
- Файл: `shackles.png`
- Куда положить: `C:\MVP\rpg-site\card-images\spells\shackles.png`
- Промпт:

```
Anime fantasy spell card art, spell Оковы, iron shackles clamping a sword arm, heavy chains, dim dungeon light, cinematic lighting, detailed illustration, full card artwork, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

### 10. Тлен

- Код: `decay`
- Тип: Тлен
- Редкость: `RARE`
- Мана: 3
- Действие: Вешает тлен 2 на 3 хода.
- Файл: `decay.png`
- Куда положить: `C:\MVP\rpg-site\card-images\spells\decay.png`
- Промпт:

```
Anime fantasy spell card art, spell Тлен, grave mold and ash crawling across a target mark, slow rot, muted brown-green, cinematic lighting, detailed illustration, full card artwork, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

### 11. Печать гнили

- Код: `rot-seal`
- Тип: Тлен
- Редкость: `EPIC`
- Мана: 4
- Действие: Вешает тлен 3 на 2 хода.
- Файл: `rot-seal.png`
- Куда положить: `C:\MVP\rpg-site\card-images\spells\rot-seal.png`
- Промпт:

```
Anime fantasy spell card art, spell Печать гнили, a wax seal of rot stamped on armor, dripping decay, sick amber glow, cinematic lighting, detailed illustration, full card artwork, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

### 12. Проклятие бездны

- Код: `abyss-curse`
- Тип: Тлен
- Редкость: `LEGENDARY`
- Мана: 5
- Действие: Вешает тлен 4 на 3 хода.
- Файл: `abyss-curse.png`
- Куда положить: `C:\MVP\rpg-site\card-images\spells\abyss-curse.png`
- Промпт:

```
Anime fantasy spell card art, spell Проклятие бездны, a void curse opening under a victim, black-violet abyss, falling embers, cinematic lighting, detailed illustration, full card artwork, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

---

## Навыки персонажей

### 1. Алая графиня

- Код: `alaya-grafinya`
- Раса: Вампиры (`vampire`)
- Портрет для сверки лица: `C:\MVP\rpg-site\card-images\vampire-alaya-grafinya.png`

#### Навык 1. Укус двора

- Механика: Удар
- Файл: `vampire-alaya-grafinya-s1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\vampire-alaya-grafinya-s1.png`
- Промпт:

```
Anime fantasy skill card art, race VAMPIRE, hero Алая графиня, crimson countess of a night court, pale skin, dark red gown, noble vampire duel pose, skill Укус двора, action: vampire bite strike at a chosen enemy, blood-red flash, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 2. Алая вуаль

- Механика: Лечение
- Файл: `vampire-alaya-grafinya-s2.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\vampire-alaya-grafinya-s2.png`
- Промпт:

```
Anime fantasy skill card art, race VAMPIRE, hero Алая графиня, crimson countess of a night court, pale skin, dark red gown, noble vampire duel pose, skill Алая вуаль, action: crimson veil wrapping a wounded ally, healing blood mist, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 3. Кровавая метка

- Механика: Удар
- Файл: `vampire-alaya-grafinya-s3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\vampire-alaya-grafinya-s3.png`
- Промпт:

```
Anime fantasy skill card art, race VAMPIRE, hero Алая графиня, crimson countess of a night court, pale skin, dark red gown, noble vampire duel pose, skill Кровавая метка, action: blood mark slash on a chosen enemy, glowing red sigil, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 4. Пир графини

- Механика: Удар
- Файл: `vampire-alaya-grafinya-s4.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\vampire-alaya-grafinya-s4.png`
- Промпт:

```
Anime fantasy skill card art, race VAMPIRE, hero Алая графиня, crimson countess of a night court, pale skin, dark red gown, noble vampire duel pose, skill Пир графини, action: countess feast strike, heavy crimson blow, banquet of blood, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 5. Печать бала

- Механика: Тлен
- Файл: `vampire-alaya-grafinya-s5.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\vampire-alaya-grafinya-s5.png`
- Промпт:

```
Anime fantasy skill card art, race VAMPIRE, hero Алая графиня, crimson countess of a night court, pale skin, dark red gown, noble vampire duel pose, skill Печать бала, action: ballroom seal burning slowly on a chosen enemy, lingering curse, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навыки героя

Эти карты нужны только когда персонаж главный герой.

##### Клинок, ступень 1. Укус короны

- Механика: Удар
- Файл: `vampire-alaya-grafinya-h-blade-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\vampire-alaya-grafinya-h-blade-1.png`
- Промпт:

```
Anime fantasy skill card art, race VAMPIRE, hero Алая графиня, crimson countess of a night court, pale skin, dark red gown, noble vampire duel pose, skill Укус короны, action: crowned vampire bite, stronger royal strike, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Клинок, ступень 3. Пир короны

- Механика: Удар
- Файл: `vampire-alaya-grafinya-h-blade-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\vampire-alaya-grafinya-h-blade-3.png`
- Промпт:

```
Anime fantasy skill card art, race VAMPIRE, hero Алая графиня, crimson countess of a night court, pale skin, dark red gown, noble vampire duel pose, skill Пир короны, action: royal feast execution strike, crown and blood, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 1. Вуаль крови

- Механика: Лечение
- Файл: `vampire-alaya-grafinya-h-ward-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\vampire-alaya-grafinya-h-ward-1.png`
- Промпт:

```
Anime fantasy skill card art, race VAMPIRE, hero Алая графиня, crimson countess of a night court, pale skin, dark red gown, noble vampire duel pose, skill Вуаль крови, action: blood veil healing a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 3. Вуаль ночи

- Механика: Лечение
- Файл: `vampire-alaya-grafinya-h-ward-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\vampire-alaya-grafinya-h-ward-3.png`
- Промпт:

```
Anime fantasy skill card art, race VAMPIRE, hero Алая графиня, crimson countess of a night court, pale skin, dark red gown, noble vampire duel pose, skill Вуаль ночи, action: night veil restoring a chosen ally more strongly, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 1. Метка двора

- Механика: Ослабление
- Файл: `vampire-alaya-grafinya-h-will-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\vampire-alaya-grafinya-h-will-1.png`
- Промпт:

```
Anime fantasy skill card art, race VAMPIRE, hero Алая графиня, crimson countess of a night court, pale skin, dark red gown, noble vampire duel pose, skill Метка двора, action: court mark weakening a chosen enemy's next blows, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 3. Печать пира

- Механика: Ослабление
- Файл: `vampire-alaya-grafinya-h-will-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\vampire-alaya-grafinya-h-will-3.png`
- Промпт:

```
Anime fantasy skill card art, race VAMPIRE, hero Алая графиня, crimson countess of a night court, pale skin, dark red gown, noble vampire duel pose, skill Печать пира, action: feast seal crushing a chosen enemy's strike, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Спрайты боя

##### стойка

- Файл: `vampire-alaya-grafinya-idle.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\vampire-alaya-grafinya-idle.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race VAMPIRE, hero Алая графиня, crimson countess of a night court, pale skin, dark red gown, noble vampire duel pose, standing ready, full body, calm battle stance, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### удар

- Файл: `vampire-alaya-grafinya-attack.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\vampire-alaya-grafinya-attack.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race VAMPIRE, hero Алая графиня, crimson countess of a night court, pale skin, dark red gown, noble vampire duel pose, mid-attack, lunging forward, striking pose, motion, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### лечение или проклятие

- Файл: `vampire-alaya-grafinya-cast.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\vampire-alaya-grafinya-cast.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race VAMPIRE, hero Алая графиня, crimson countess of a night court, pale skin, dark red gown, noble vampire duel pose, casting pose, one hand raised, magic leaving the palm, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

### 2. Ночной цирюльник

- Код: `nochnoy-tsiryulnik`
- Раса: Вампиры (`vampire`)
- Портрет для сверки лица: `C:\MVP\rpg-site\card-images\vampire-nochnoy-tsiryulnik.png`

#### Навык 1. Надрез

- Механика: Удар
- Файл: `vampire-nochnoy-tsiryulnik-s1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\vampire-nochnoy-tsiryulnik-s1.png`
- Промпт:

```
Anime fantasy skill card art, race VAMPIRE, hero Ночной цирюльник, pale night barber vampire with silver razors, dark apron, cold clinic light, skill Надрез, action: precise razor cut on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 2. Переливание

- Механика: Лечение
- Файл: `vampire-nochnoy-tsiryulnik-s2.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\vampire-nochnoy-tsiryulnik-s2.png`
- Промпт:

```
Anime fantasy skill card art, race VAMPIRE, hero Ночной цирюльник, pale night barber vampire with silver razors, dark apron, cold clinic light, skill Переливание, action: blood transfusion restoring a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 3. Сонная жила

- Механика: Ослабление
- Файл: `vampire-nochnoy-tsiryulnik-s3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\vampire-nochnoy-tsiryulnik-s3.png`
- Промпт:

```
Anime fantasy skill card art, race VAMPIRE, hero Ночной цирюльник, pale night barber vampire with silver razors, dark apron, cold clinic light, skill Сонная жила, action: sleepy vein hex weakening a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 4. Кровопускание

- Механика: Удар
- Файл: `vampire-nochnoy-tsiryulnik-s4.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\vampire-nochnoy-tsiryulnik-s4.png`
- Промпт:

```
Anime fantasy skill card art, race VAMPIRE, hero Ночной цирюльник, pale night barber vampire with silver razors, dark apron, cold clinic light, skill Кровопускание, action: bloodletting slash on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 5. Чума жил

- Механика: Тлен
- Файл: `vampire-nochnoy-tsiryulnik-s5.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\vampire-nochnoy-tsiryulnik-s5.png`
- Промпт:

```
Anime fantasy skill card art, race VAMPIRE, hero Ночной цирюльник, pale night barber vampire with silver razors, dark apron, cold clinic light, skill Чума жил, action: plague of veins lingering on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навыки героя

Эти карты нужны только когда персонаж главный герой.

##### Клинок, ступень 1. Надрез героя

- Механика: Удар
- Файл: `vampire-nochnoy-tsiryulnik-h-blade-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\vampire-nochnoy-tsiryulnik-h-blade-1.png`
- Промпт:

```
Anime fantasy skill card art, race VAMPIRE, hero Ночной цирюльник, pale night barber vampire with silver razors, dark apron, cold clinic light, skill Надрез героя, action: hero razor cut, sharper night barber strike, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Клинок, ступень 3. Глубокий надрез

- Механика: Удар
- Файл: `vampire-nochnoy-tsiryulnik-h-blade-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\vampire-nochnoy-tsiryulnik-h-blade-3.png`
- Промпт:

```
Anime fantasy skill card art, race VAMPIRE, hero Ночной цирюльник, pale night barber vampire with silver razors, dark apron, cold clinic light, skill Глубокий надрез, action: deep razor cut, heavier bloodletting, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 1. Переливание героя

- Механика: Лечение
- Файл: `vampire-nochnoy-tsiryulnik-h-ward-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\vampire-nochnoy-tsiryulnik-h-ward-1.png`
- Промпт:

```
Anime fantasy skill card art, race VAMPIRE, hero Ночной цирюльник, pale night barber vampire with silver razors, dark apron, cold clinic light, skill Переливание героя, action: hero transfusion healing a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 3. Полное переливание

- Механика: Лечение
- Файл: `vampire-nochnoy-tsiryulnik-h-ward-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\vampire-nochnoy-tsiryulnik-h-ward-3.png`
- Промпт:

```
Anime fantasy skill card art, race VAMPIRE, hero Ночной цирюльник, pale night barber vampire with silver razors, dark apron, cold clinic light, skill Полное переливание, action: full transfusion restoring a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 1. Чума жил героя

- Механика: Тлен
- Файл: `vampire-nochnoy-tsiryulnik-h-will-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\vampire-nochnoy-tsiryulnik-h-will-1.png`
- Промпт:

```
Anime fantasy skill card art, race VAMPIRE, hero Ночной цирюльник, pale night barber vampire with silver razors, dark apron, cold clinic light, skill Чума жил героя, action: hero vein plague on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 3. Моровая жила

- Механика: Тлен
- Файл: `vampire-nochnoy-tsiryulnik-h-will-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\vampire-nochnoy-tsiryulnik-h-will-3.png`
- Промпт:

```
Anime fantasy skill card art, race VAMPIRE, hero Ночной цирюльник, pale night barber vampire with silver razors, dark apron, cold clinic light, skill Моровая жила, action: stronger pestilent vein rot on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Спрайты боя

##### стойка

- Файл: `vampire-nochnoy-tsiryulnik-idle.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\vampire-nochnoy-tsiryulnik-idle.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race VAMPIRE, hero Ночной цирюльник, pale night barber vampire with silver razors, dark apron, cold clinic light, standing ready, full body, calm battle stance, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### удар

- Файл: `vampire-nochnoy-tsiryulnik-attack.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\vampire-nochnoy-tsiryulnik-attack.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race VAMPIRE, hero Ночной цирюльник, pale night barber vampire with silver razors, dark apron, cold clinic light, mid-attack, lunging forward, striking pose, motion, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### лечение или проклятие

- Файл: `vampire-nochnoy-tsiryulnik-cast.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\vampire-nochnoy-tsiryulnik-cast.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race VAMPIRE, hero Ночной цирюльник, pale night barber vampire with silver razors, dark apron, cold clinic light, casting pose, one hand raised, magic leaving the palm, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

### 3. Князь углей

- Код: `knyaz-ugley`
- Раса: Демоны (`demon`)
- Портрет для сверки лица: `C:\MVP\rpg-site\card-images\demon-knyaz-ugley.png`

#### Навык 1. Удар углей

- Механика: Удар
- Файл: `demon-knyaz-ugley-s1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\demon-knyaz-ugley-s1.png`
- Промпт:

```
Anime fantasy skill card art, race DEMON, hero Князь углей, demon prince of coals, ash crown, ember armor, furnace glow, skill Удар углей, action: coal hammer strike on a chosen enemy, flying embers, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 2. Пепельный плевок

- Механика: Удар
- Файл: `demon-knyaz-ugley-s2.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\demon-knyaz-ugley-s2.png`
- Промпт:

```
Anime fantasy skill card art, race DEMON, hero Князь углей, demon prince of coals, ash crown, ember armor, furnace glow, skill Пепельный плевок, action: ash spit blast at a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 3. Жар преисподней

- Механика: Ослабление
- Файл: `demon-knyaz-ugley-s3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\demon-knyaz-ugley-s3.png`
- Промпт:

```
Anime fantasy skill card art, race DEMON, hero Князь углей, demon prince of coals, ash crown, ember armor, furnace glow, skill Жар преисподней, action: hell heat weakening a chosen enemy's arms, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 4. Клеймо князя

- Механика: Удар
- Файл: `demon-knyaz-ugley-s4.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\demon-knyaz-ugley-s4.png`
- Промпт:

```
Anime fantasy skill card art, race DEMON, hero Князь углей, demon prince of coals, ash crown, ember armor, furnace glow, skill Клеймо князя, action: prince brand searing a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 5. Пепельный тлен

- Механика: Тлен
- Файл: `demon-knyaz-ugley-s5.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\demon-knyaz-ugley-s5.png`
- Промпт:

```
Anime fantasy skill card art, race DEMON, hero Князь углей, demon prince of coals, ash crown, ember armor, furnace glow, skill Пепельный тлен, action: ash rot lingering on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навыки героя

Эти карты нужны только когда персонаж главный герой.

##### Клинок, ступень 1. Удар князя

- Механика: Удар
- Файл: `demon-knyaz-ugley-h-blade-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\demon-knyaz-ugley-h-blade-1.png`
- Промпт:

```
Anime fantasy skill card art, race DEMON, hero Князь углей, demon prince of coals, ash crown, ember armor, furnace glow, skill Удар князя, action: hero coal strike of the demon prince, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Клинок, ступень 3. Клеймо князя

- Механика: Удар
- Файл: `demon-knyaz-ugley-h-blade-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\demon-knyaz-ugley-h-blade-3.png`
- Промпт:

```
Anime fantasy skill card art, race DEMON, hero Князь углей, demon prince of coals, ash crown, ember armor, furnace glow, skill Клеймо князя, action: hero brand strike, heavier royal burn, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 1. Пепельный щит

- Механика: Лечение
- Файл: `demon-knyaz-ugley-h-ward-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\demon-knyaz-ugley-h-ward-1.png`
- Промпт:

```
Anime fantasy skill card art, race DEMON, hero Князь углей, demon prince of coals, ash crown, ember armor, furnace glow, skill Пепельный щит, action: ash shield restoring a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 3. Пепельный панцирь

- Механика: Лечение
- Файл: `demon-knyaz-ugley-h-ward-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\demon-knyaz-ugley-h-ward-3.png`
- Промпт:

```
Anime fantasy skill card art, race DEMON, hero Князь углей, demon prince of coals, ash crown, ember armor, furnace glow, skill Пепельный панцирь, action: thicker ash carapace healing a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 1. Жар героя

- Механика: Ослабление
- Файл: `demon-knyaz-ugley-h-will-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\demon-knyaz-ugley-h-will-1.png`
- Промпт:

```
Anime fantasy skill card art, race DEMON, hero Князь углей, demon prince of coals, ash crown, ember armor, furnace glow, skill Жар героя, action: hero hell heat weakening a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 3. Пепельный тлен героя

- Механика: Тлен
- Файл: `demon-knyaz-ugley-h-will-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\demon-knyaz-ugley-h-will-3.png`
- Промпт:

```
Anime fantasy skill card art, race DEMON, hero Князь углей, demon prince of coals, ash crown, ember armor, furnace glow, skill Пепельный тлен героя, action: hero ash rot lingering on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Спрайты боя

##### стойка

- Файл: `demon-knyaz-ugley-idle.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\demon-knyaz-ugley-idle.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race DEMON, hero Князь углей, demon prince of coals, ash crown, ember armor, furnace glow, standing ready, full body, calm battle stance, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### удар

- Файл: `demon-knyaz-ugley-attack.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\demon-knyaz-ugley-attack.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race DEMON, hero Князь углей, demon prince of coals, ash crown, ember armor, furnace glow, mid-attack, lunging forward, striking pose, motion, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### лечение или проклятие

- Файл: `demon-knyaz-ugley-cast.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\demon-knyaz-ugley-cast.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race DEMON, hero Князь углей, demon prince of coals, ash crown, ember armor, furnace glow, casting pose, one hand raised, magic leaving the palm, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

### 4. Серый следопыт

- Код: `seryy-sledopyt`
- Раса: Оборотни (`werewolf`)
- Портрет для сверки лица: `C:\MVP\rpg-site\card-images\werewolf-seryy-sledopyt.png`

#### Навык 1. Рывок

- Механика: Удар
- Файл: `werewolf-seryy-sledopyt-s1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\werewolf-seryy-sledopyt-s1.png`
- Промпт:

```
Anime fantasy skill card art, race WEREWOLF, hero Серый следопыт, gray wolf tracker werewolf in a torn cloak, hunter stance, moonlit forest, skill Рывок, action: short wolf lunge at a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 2. Рваный след

- Механика: Удар
- Файл: `werewolf-seryy-sledopyt-s2.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\werewolf-seryy-sledopyt-s2.png`
- Промпт:

```
Anime fantasy skill card art, race WEREWOLF, hero Серый следопыт, gray wolf tracker werewolf in a torn cloak, hunter stance, moonlit forest, skill Рваный след, action: torn-trail claw strike on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 3. Вой стаи

- Механика: Ослабление
- Файл: `werewolf-seryy-sledopyt-s3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\werewolf-seryy-sledopyt-s3.png`
- Промпт:

```
Anime fantasy skill card art, race WEREWOLF, hero Серый следопыт, gray wolf tracker werewolf in a torn cloak, hunter stance, moonlit forest, skill Вой стаи, action: pack howl shaking a chosen enemy's guard, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 4. Засада

- Механика: Удар
- Файл: `werewolf-seryy-sledopyt-s4.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\werewolf-seryy-sledopyt-s4.png`
- Промпт:

```
Anime fantasy skill card art, race WEREWOLF, hero Серый следопыт, gray wolf tracker werewolf in a torn cloak, hunter stance, moonlit forest, skill Засада, action: ambush leap onto a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 5. Клык луны

- Механика: Тлен
- Файл: `werewolf-seryy-sledopyt-s5.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\werewolf-seryy-sledopyt-s5.png`
- Промпт:

```
Anime fantasy skill card art, race WEREWOLF, hero Серый следопыт, gray wolf tracker werewolf in a torn cloak, hunter stance, moonlit forest, skill Клык луны, action: moon fang wound lingering on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навыки героя

Эти карты нужны только когда персонаж главный герой.

##### Клинок, ступень 1. Рывок следопыта

- Механика: Удар
- Файл: `werewolf-seryy-sledopyt-h-blade-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\werewolf-seryy-sledopyt-h-blade-1.png`
- Промпт:

```
Anime fantasy skill card art, race WEREWOLF, hero Серый следопыт, gray wolf tracker werewolf in a torn cloak, hunter stance, moonlit forest, skill Рывок следопыта, action: hero tracker lunge at a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Клинок, ступень 3. Клык следопыта

- Механика: Удар
- Файл: `werewolf-seryy-sledopyt-h-blade-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\werewolf-seryy-sledopyt-h-blade-3.png`
- Промпт:

```
Anime fantasy skill card art, race WEREWOLF, hero Серый следопыт, gray wolf tracker werewolf in a torn cloak, hunter stance, moonlit forest, skill Клык следопыта, action: hero tracker fang strike, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 1. Зализывание ран

- Механика: Лечение
- Файл: `werewolf-seryy-sledopyt-h-ward-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\werewolf-seryy-sledopyt-h-ward-1.png`
- Промпт:

```
Anime fantasy skill card art, race WEREWOLF, hero Серый следопыт, gray wolf tracker werewolf in a torn cloak, hunter stance, moonlit forest, skill Зализывание ран, action: wolf licking wounds of a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 3. Шкура вожака

- Механика: Лечение
- Файл: `werewolf-seryy-sledopyt-h-ward-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\werewolf-seryy-sledopyt-h-ward-3.png`
- Промпт:

```
Anime fantasy skill card art, race WEREWOLF, hero Серый следопыт, gray wolf tracker werewolf in a torn cloak, hunter stance, moonlit forest, skill Шкура вожака, action: pack-leader hide restoring a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 1. Вой следопыта

- Механика: Ослабление
- Файл: `werewolf-seryy-sledopyt-h-will-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\werewolf-seryy-sledopyt-h-will-1.png`
- Промпт:

```
Anime fantasy skill card art, race WEREWOLF, hero Серый следопыт, gray wolf tracker werewolf in a torn cloak, hunter stance, moonlit forest, skill Вой следопыта, action: hero howl weakening a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 3. Метка стаи

- Механика: Ослабление
- Файл: `werewolf-seryy-sledopyt-h-will-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\werewolf-seryy-sledopyt-h-will-3.png`
- Промпт:

```
Anime fantasy skill card art, race WEREWOLF, hero Серый следопыт, gray wolf tracker werewolf in a torn cloak, hunter stance, moonlit forest, skill Метка стаи, action: pack mark weakening a chosen enemy harder, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Спрайты боя

##### стойка

- Файл: `werewolf-seryy-sledopyt-idle.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\werewolf-seryy-sledopyt-idle.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race WEREWOLF, hero Серый следопыт, gray wolf tracker werewolf in a torn cloak, hunter stance, moonlit forest, standing ready, full body, calm battle stance, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### удар

- Файл: `werewolf-seryy-sledopyt-attack.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\werewolf-seryy-sledopyt-attack.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race WEREWOLF, hero Серый следопыт, gray wolf tracker werewolf in a torn cloak, hunter stance, moonlit forest, mid-attack, lunging forward, striking pose, motion, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### лечение или проклятие

- Файл: `werewolf-seryy-sledopyt-cast.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\werewolf-seryy-sledopyt-cast.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race WEREWOLF, hero Серый следопыт, gray wolf tracker werewolf in a torn cloak, hunter stance, moonlit forest, casting pose, one hand raised, magic leaving the palm, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

### 5. Жрица полнолуния

- Код: `zhritsa-polnoluniya`
- Раса: Оборотни (`werewolf`)
- Портрет для сверки лица: `C:\MVP\rpg-site\card-images\werewolf-zhritsa-polnoluniya.png`

#### Навык 1. Лунный толчок

- Механика: Удар
- Файл: `werewolf-zhritsa-polnoluniya-s1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\werewolf-zhritsa-polnoluniya-s1.png`
- Промпт:

```
Anime fantasy skill card art, race WEREWOLF, hero Жрица полнолуния, moon priestess werewolf with silver fur and ritual staff, full moon halo, skill Лунный толчок, action: moonlit shove-strike on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 2. Обряд стаи

- Механика: Лечение
- Файл: `werewolf-zhritsa-polnoluniya-s2.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\werewolf-zhritsa-polnoluniya-s2.png`
- Промпт:

```
Anime fantasy skill card art, race WEREWOLF, hero Жрица полнолуния, moon priestess werewolf with silver fur and ritual staff, full moon halo, skill Обряд стаи, action: pack rite healing a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 3. Песнь охоты

- Механика: Ослабление
- Файл: `werewolf-zhritsa-polnoluniya-s3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\werewolf-zhritsa-polnoluniya-s3.png`
- Промпт:

```
Anime fantasy skill card art, race WEREWOLF, hero Жрица полнолуния, moon priestess werewolf with silver fur and ritual staff, full moon halo, skill Песнь охоты, action: hunt song weakening a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 4. Коготь жрицы

- Механика: Удар
- Файл: `werewolf-zhritsa-polnoluniya-s4.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\werewolf-zhritsa-polnoluniya-s4.png`
- Промпт:

```
Anime fantasy skill card art, race WEREWOLF, hero Жрица полнолуния, moon priestess werewolf with silver fur and ritual staff, full moon halo, skill Коготь жрицы, action: priestess claw slash on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 5. Полнолунный мор

- Механика: Тлен
- Файл: `werewolf-zhritsa-polnoluniya-s5.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\werewolf-zhritsa-polnoluniya-s5.png`
- Промпт:

```
Anime fantasy skill card art, race WEREWOLF, hero Жрица полнолуния, moon priestess werewolf with silver fur and ritual staff, full moon halo, skill Полнолунный мор, action: full-moon blight lingering on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навыки героя

Эти карты нужны только когда персонаж главный герой.

##### Клинок, ступень 1. Коготь жрицы

- Механика: Удар
- Файл: `werewolf-zhritsa-polnoluniya-h-blade-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\werewolf-zhritsa-polnoluniya-h-blade-1.png`
- Промпт:

```
Anime fantasy skill card art, race WEREWOLF, hero Жрица полнолуния, moon priestess werewolf with silver fur and ritual staff, full moon halo, skill Коготь жрицы, action: hero priestess claw on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Клинок, ступень 3. Удар полнолуния

- Механика: Удар
- Файл: `werewolf-zhritsa-polnoluniya-h-blade-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\werewolf-zhritsa-polnoluniya-h-blade-3.png`
- Промпт:

```
Anime fantasy skill card art, race WEREWOLF, hero Жрица полнолуния, moon priestess werewolf with silver fur and ritual staff, full moon halo, skill Удар полнолуния, action: full moon smash on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 1. Обряд героя

- Механика: Лечение
- Файл: `werewolf-zhritsa-polnoluniya-h-ward-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\werewolf-zhritsa-polnoluniya-h-ward-1.png`
- Промпт:

```
Anime fantasy skill card art, race WEREWOLF, hero Жрица полнолуния, moon priestess werewolf with silver fur and ritual staff, full moon halo, skill Обряд героя, action: hero pack rite healing a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 3. Полный обряд

- Механика: Лечение
- Файл: `werewolf-zhritsa-polnoluniya-h-ward-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\werewolf-zhritsa-polnoluniya-h-ward-3.png`
- Промпт:

```
Anime fantasy skill card art, race WEREWOLF, hero Жрица полнолуния, moon priestess werewolf with silver fur and ritual staff, full moon halo, skill Полный обряд, action: full moon rite restoring a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 1. Песнь героя

- Механика: Ослабление
- Файл: `werewolf-zhritsa-polnoluniya-h-will-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\werewolf-zhritsa-polnoluniya-h-will-1.png`
- Промпт:

```
Anime fantasy skill card art, race WEREWOLF, hero Жрица полнолуния, moon priestess werewolf with silver fur and ritual staff, full moon halo, skill Песнь героя, action: hero hunt song weakening a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 3. Полнолунный мор героя

- Механика: Тлен
- Файл: `werewolf-zhritsa-polnoluniya-h-will-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\werewolf-zhritsa-polnoluniya-h-will-3.png`
- Промпт:

```
Anime fantasy skill card art, race WEREWOLF, hero Жрица полнолуния, moon priestess werewolf with silver fur and ritual staff, full moon halo, skill Полнолунный мор героя, action: hero full-moon blight on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Спрайты боя

##### стойка

- Файл: `werewolf-zhritsa-polnoluniya-idle.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\werewolf-zhritsa-polnoluniya-idle.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race WEREWOLF, hero Жрица полнолуния, moon priestess werewolf with silver fur and ritual staff, full moon halo, standing ready, full body, calm battle stance, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### удар

- Файл: `werewolf-zhritsa-polnoluniya-attack.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\werewolf-zhritsa-polnoluniya-attack.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race WEREWOLF, hero Жрица полнолуния, moon priestess werewolf with silver fur and ritual staff, full moon halo, mid-attack, lunging forward, striking pose, motion, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### лечение или проклятие

- Файл: `werewolf-zhritsa-polnoluniya-cast.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\werewolf-zhritsa-polnoluniya-cast.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race WEREWOLF, hero Жрица полнолуния, moon priestess werewolf with silver fur and ritual staff, full moon halo, casting pose, one hand raised, magic leaving the palm, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

### 6. Великий каган

- Код: `velikiy-kagan`
- Раса: Орки (`orc`)
- Портрет для сверки лица: `C:\MVP\rpg-site\card-images\orc-velikiy-kagan.png`

#### Навык 1. Удар кагана

- Механика: Удар
- Файл: `orc-velikiy-kagan-s1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\orc-velikiy-kagan-s1.png`
- Промпт:

```
Anime fantasy skill card art, race ORC, hero Великий каган, orc khagan in iron and bone armor, war banner, brutal stance, skill Удар кагана, action: khagan heavy blow on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 2. Клич орды

- Механика: Лечение
- Файл: `orc-velikiy-kagan-s2.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\orc-velikiy-kagan-s2.png`
- Промпт:

```
Anime fantasy skill card art, race ORC, hero Великий каган, orc khagan in iron and bone armor, war banner, brutal stance, skill Клич орды, action: horde shout rallying and healing a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 3. Ярмо орды

- Механика: Ослабление
- Файл: `orc-velikiy-kagan-s3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\orc-velikiy-kagan-s3.png`
- Промпт:

```
Anime fantasy skill card art, race ORC, hero Великий каган, orc khagan in iron and bone armor, war banner, brutal stance, skill Ярмо орды, action: horde yoke pinning a chosen enemy's strike, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 4. Сокрушение врат

- Механика: Удар
- Файл: `orc-velikiy-kagan-s4.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\orc-velikiy-kagan-s4.png`
- Промпт:

```
Anime fantasy skill card art, race ORC, hero Великий каган, orc khagan in iron and bone armor, war banner, brutal stance, skill Сокрушение врат, action: gate-crushing smash on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 5. Казнь кагана

- Механика: Удар
- Файл: `orc-velikiy-kagan-s5.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\orc-velikiy-kagan-s5.png`
- Промпт:

```
Anime fantasy skill card art, race ORC, hero Великий каган, orc khagan in iron and bone armor, war banner, brutal stance, skill Казнь кагана, action: khagan execution strike on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навыки героя

Эти карты нужны только когда персонаж главный герой.

##### Клинок, ступень 1. Удар кагана

- Механика: Удар
- Файл: `orc-velikiy-kagan-h-blade-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\orc-velikiy-kagan-h-blade-1.png`
- Промпт:

```
Anime fantasy skill card art, race ORC, hero Великий каган, orc khagan in iron and bone armor, war banner, brutal stance, skill Удар кагана, action: hero khagan blow on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Клинок, ступень 3. Казнь героя

- Механика: Удар
- Файл: `orc-velikiy-kagan-h-blade-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\orc-velikiy-kagan-h-blade-3.png`
- Промпт:

```
Anime fantasy skill card art, race ORC, hero Великий каган, orc khagan in iron and bone armor, war banner, brutal stance, skill Казнь героя, action: hero execution strike of the khagan, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 1. Клич героя

- Механика: Лечение
- Файл: `orc-velikiy-kagan-h-ward-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\orc-velikiy-kagan-h-ward-1.png`
- Промпт:

```
Anime fantasy skill card art, race ORC, hero Великий каган, orc khagan in iron and bone armor, war banner, brutal stance, skill Клич героя, action: hero horde shout healing a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 3. Знамя кагана

- Механика: Лечение
- Файл: `orc-velikiy-kagan-h-ward-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\orc-velikiy-kagan-h-ward-3.png`
- Промпт:

```
Anime fantasy skill card art, race ORC, hero Великий каган, orc khagan in iron and bone armor, war banner, brutal stance, skill Знамя кагана, action: khagan banner restoring a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 1. Ярмо героя

- Механика: Ослабление
- Файл: `orc-velikiy-kagan-h-will-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\orc-velikiy-kagan-h-will-1.png`
- Промпт:

```
Anime fantasy skill card art, race ORC, hero Великий каган, orc khagan in iron and bone armor, war banner, brutal stance, skill Ярмо героя, action: hero yoke weakening a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 3. Ярмо кагана

- Механика: Ослабление
- Файл: `orc-velikiy-kagan-h-will-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\orc-velikiy-kagan-h-will-3.png`
- Промпт:

```
Anime fantasy skill card art, race ORC, hero Великий каган, orc khagan in iron and bone armor, war banner, brutal stance, skill Ярмо кагана, action: khagan yoke crushing a chosen enemy's blow, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Спрайты боя

##### стойка

- Файл: `orc-velikiy-kagan-idle.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\orc-velikiy-kagan-idle.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race ORC, hero Великий каган, orc khagan in iron and bone armor, war banner, brutal stance, standing ready, full body, calm battle stance, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### удар

- Файл: `orc-velikiy-kagan-attack.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\orc-velikiy-kagan-attack.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race ORC, hero Великий каган, orc khagan in iron and bone armor, war banner, brutal stance, mid-attack, lunging forward, striking pose, motion, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### лечение или проклятие

- Файл: `orc-velikiy-kagan-cast.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\orc-velikiy-kagan-cast.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race ORC, hero Великий каган, orc khagan in iron and bone armor, war banner, brutal stance, casting pose, one hand raised, magic leaving the palm, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

### 7. Капитан строя

- Код: `kapitan-stroya`
- Раса: Люди (`human`)
- Портрет для сверки лица: `C:\MVP\rpg-site\card-images\human-kapitan-stroya.png`

#### Навык 1. Удар строя

- Механика: Удар
- Файл: `human-kapitan-stroya-s1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\human-kapitan-stroya-s1.png`
- Промпт:

```
Anime fantasy skill card art, race HUMAN, hero Капитан строя, castle captain with banner and steel armor, disciplined stance, skill Удар строя, action: formation sword strike on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 2. Перевязка

- Механика: Лечение
- Файл: `human-kapitan-stroya-s2.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\human-kapitan-stroya-s2.png`
- Промпт:

```
Anime fantasy skill card art, race HUMAN, hero Капитан строя, castle captain with banner and steel armor, disciplined stance, skill Перевязка, action: field bandage on a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 3. Приказ стоять

- Механика: Ослабление
- Файл: `human-kapitan-stroya-s3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\human-kapitan-stroya-s3.png`
- Промпт:

```
Anime fantasy skill card art, race HUMAN, hero Капитан строя, castle captain with banner and steel armor, disciplined stance, skill Приказ стоять, action: captain order shaking a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 4. Прорыв линии

- Механика: Удар
- Файл: `human-kapitan-stroya-s4.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\human-kapitan-stroya-s4.png`
- Промпт:

```
Anime fantasy skill card art, race HUMAN, hero Капитан строя, castle captain with banner and steel armor, disciplined stance, skill Прорыв линии, action: line-breaking charge at a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 5. Знамя капитана

- Механика: Удар
- Файл: `human-kapitan-stroya-s5.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\human-kapitan-stroya-s5.png`
- Промпт:

```
Anime fantasy skill card art, race HUMAN, hero Капитан строя, castle captain with banner and steel armor, disciplined stance, skill Знамя капитана, action: banner strike on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навыки героя

Эти карты нужны только когда персонаж главный герой.

##### Клинок, ступень 1. Удар капитана

- Механика: Удар
- Файл: `human-kapitan-stroya-h-blade-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\human-kapitan-stroya-h-blade-1.png`
- Промпт:

```
Anime fantasy skill card art, race HUMAN, hero Капитан строя, castle captain with banner and steel armor, disciplined stance, skill Удар капитана, action: hero captain strike on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Клинок, ступень 3. Прорыв героя

- Механика: Удар
- Файл: `human-kapitan-stroya-h-blade-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\human-kapitan-stroya-h-blade-3.png`
- Промпт:

```
Anime fantasy skill card art, race HUMAN, hero Капитан строя, castle captain with banner and steel armor, disciplined stance, skill Прорыв героя, action: hero breakthrough charge, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 1. Перевязка героя

- Механика: Лечение
- Файл: `human-kapitan-stroya-h-ward-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\human-kapitan-stroya-h-ward-1.png`
- Промпт:

```
Anime fantasy skill card art, race HUMAN, hero Капитан строя, castle captain with banner and steel armor, disciplined stance, skill Перевязка героя, action: hero bandage healing a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 3. Полевая перевязка

- Механика: Лечение
- Файл: `human-kapitan-stroya-h-ward-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\human-kapitan-stroya-h-ward-3.png`
- Промпт:

```
Anime fantasy skill card art, race HUMAN, hero Капитан строя, castle captain with banner and steel armor, disciplined stance, skill Полевая перевязка, action: full field dressing of a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 1. Приказ героя

- Механика: Ослабление
- Файл: `human-kapitan-stroya-h-will-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\human-kapitan-stroya-h-will-1.png`
- Промпт:

```
Anime fantasy skill card art, race HUMAN, hero Капитан строя, castle captain with banner and steel armor, disciplined stance, skill Приказ героя, action: hero order weakening a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 3. Знамя приказа

- Механика: Ослабление
- Файл: `human-kapitan-stroya-h-will-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\human-kapitan-stroya-h-will-3.png`
- Промпт:

```
Anime fantasy skill card art, race HUMAN, hero Капитан строя, castle captain with banner and steel armor, disciplined stance, skill Знамя приказа, action: order banner weakening a chosen enemy harder, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Спрайты боя

##### стойка

- Файл: `human-kapitan-stroya-idle.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\human-kapitan-stroya-idle.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race HUMAN, hero Капитан строя, castle captain with banner and steel armor, disciplined stance, standing ready, full body, calm battle stance, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### удар

- Файл: `human-kapitan-stroya-attack.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\human-kapitan-stroya-attack.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race HUMAN, hero Капитан строя, castle captain with banner and steel armor, disciplined stance, mid-attack, lunging forward, striking pose, motion, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### лечение или проклятие

- Файл: `human-kapitan-stroya-cast.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\human-kapitan-stroya-cast.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race HUMAN, hero Капитан строя, castle captain with banner and steel armor, disciplined stance, casting pose, one hand raised, magic leaving the palm, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

### 8. Сестра лазарета

- Код: `sestra-lazareta`
- Раса: Люди (`human`)
- Портрет для сверки лица: `C:\MVP\rpg-site\card-images\human-sestra-lazareta.png`

#### Навык 1. Посох сестры

- Механика: Удар
- Файл: `human-sestra-lazareta-s1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\human-sestra-lazareta-s1.png`
- Промпт:

```
Anime fantasy skill card art, race HUMAN, hero Сестра лазарета, field medic sister with satchel and lantern, gentle but resolute, skill Посох сестры, action: staff jab on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 2. Малая перевязка

- Механика: Лечение
- Файл: `human-sestra-lazareta-s2.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\human-sestra-lazareta-s2.png`
- Промпт:

```
Anime fantasy skill card art, race HUMAN, hero Сестра лазарета, field medic sister with satchel and lantern, gentle but resolute, skill Малая перевязка, action: small bandage healing a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 3. Успокоительный отвар

- Механика: Ослабление
- Файл: `human-sestra-lazareta-s3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\human-sestra-lazareta-s3.png`
- Промпт:

```
Anime fantasy skill card art, race HUMAN, hero Сестра лазарета, field medic sister with satchel and lantern, gentle but resolute, skill Успокоительный отвар, action: calming draught weakening a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 4. Укол ланцета

- Механика: Удар
- Файл: `human-sestra-lazareta-s4.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\human-sestra-lazareta-s4.png`
- Промпт:

```
Anime fantasy skill card art, race HUMAN, hero Сестра лазарета, field medic sister with satchel and lantern, gentle but resolute, skill Укол ланцета, action: lancet stab on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 5. Полевой обряд

- Механика: Лечение
- Файл: `human-sestra-lazareta-s5.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\human-sestra-lazareta-s5.png`
- Промпт:

```
Anime fantasy skill card art, race HUMAN, hero Сестра лазарета, field medic sister with satchel and lantern, gentle but resolute, skill Полевой обряд, action: field rite restoring a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навыки героя

Эти карты нужны только когда персонаж главный герой.

##### Клинок, ступень 1. Посох героя

- Механика: Удар
- Файл: `human-sestra-lazareta-h-blade-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\human-sestra-lazareta-h-blade-1.png`
- Промпт:

```
Anime fantasy skill card art, race HUMAN, hero Сестра лазарета, field medic sister with satchel and lantern, gentle but resolute, skill Посох героя, action: hero staff jab on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Клинок, ступень 3. Укол героя

- Механика: Удар
- Файл: `human-sestra-lazareta-h-blade-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\human-sestra-lazareta-h-blade-3.png`
- Промпт:

```
Anime fantasy skill card art, race HUMAN, hero Сестра лазарета, field medic sister with satchel and lantern, gentle but resolute, skill Укол героя, action: hero lancet stab, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 1. Малая перевязка героя

- Механика: Лечение
- Файл: `human-sestra-lazareta-h-ward-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\human-sestra-lazareta-h-ward-1.png`
- Промпт:

```
Anime fantasy skill card art, race HUMAN, hero Сестра лазарета, field medic sister with satchel and lantern, gentle but resolute, skill Малая перевязка героя, action: hero small bandage on a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 3. Полевой обряд героя

- Механика: Лечение
- Файл: `human-sestra-lazareta-h-ward-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\human-sestra-lazareta-h-ward-3.png`
- Промпт:

```
Anime fantasy skill card art, race HUMAN, hero Сестра лазарета, field medic sister with satchel and lantern, gentle but resolute, skill Полевой обряд героя, action: hero field rite restoring a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 1. Отвар героя

- Механика: Ослабление
- Файл: `human-sestra-lazareta-h-will-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\human-sestra-lazareta-h-will-1.png`
- Промпт:

```
Anime fantasy skill card art, race HUMAN, hero Сестра лазарета, field medic sister with satchel and lantern, gentle but resolute, skill Отвар героя, action: hero draught weakening a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 3. Крепкий отвар

- Механика: Ослабление
- Файл: `human-sestra-lazareta-h-will-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\human-sestra-lazareta-h-will-3.png`
- Промпт:

```
Anime fantasy skill card art, race HUMAN, hero Сестра лазарета, field medic sister with satchel and lantern, gentle but resolute, skill Крепкий отвар, action: strong draught weakening a chosen enemy harder, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Спрайты боя

##### стойка

- Файл: `human-sestra-lazareta-idle.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\human-sestra-lazareta-idle.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race HUMAN, hero Сестра лазарета, field medic sister with satchel and lantern, gentle but resolute, standing ready, full body, calm battle stance, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### удар

- Файл: `human-sestra-lazareta-attack.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\human-sestra-lazareta-attack.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race HUMAN, hero Сестра лазарета, field medic sister with satchel and lantern, gentle but resolute, mid-attack, lunging forward, striking pose, motion, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### лечение или проклятие

- Файл: `human-sestra-lazareta-cast.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\human-sestra-lazareta-cast.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race HUMAN, hero Сестра лазарета, field medic sister with satchel and lantern, gentle but resolute, casting pose, one hand raised, magic leaving the palm, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

### 9. Тихая стрела

- Код: `tihaya-strela`
- Раса: Эльфы (`elf`)
- Портрет для сверки лица: `C:\MVP\rpg-site\card-images\elf-tihaya-strela.png`

#### Навык 1. Тихий выстрел

- Механика: Удар
- Файл: `elf-tihaya-strela-s1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\elf-tihaya-strela-s1.png`
- Промпт:

```
Anime fantasy skill card art, race ELF, hero Тихая стрела, silent elf archer among leaves, quiet stance, bow ready, skill Тихий выстрел, action: silent arrow shot at a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 2. Второй выстрел

- Механика: Удар
- Файл: `elf-tihaya-strela-s2.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\elf-tihaya-strela-s2.png`
- Промпт:

```
Anime fantasy skill card art, race ELF, hero Тихая стрела, silent elf archer among leaves, quiet stance, bow ready, skill Второй выстрел, action: second precise arrow at a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 3. Опутывание

- Механика: Ослабление
- Файл: `elf-tihaya-strela-s3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\elf-tihaya-strela-s3.png`
- Промпт:

```
Anime fantasy skill card art, race ELF, hero Тихая стрела, silent elf archer among leaves, quiet stance, bow ready, skill Опутывание, action: vines entangling a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 4. Стрела кроны

- Механика: Удар
- Файл: `elf-tihaya-strela-s4.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\elf-tihaya-strela-s4.png`
- Промпт:

```
Anime fantasy skill card art, race ELF, hero Тихая стрела, silent elf archer among leaves, quiet stance, bow ready, skill Стрела кроны, action: canopy arrow strike on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 5. Яд листвы

- Механика: Тлен
- Файл: `elf-tihaya-strela-s5.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\elf-tihaya-strela-s5.png`
- Промпт:

```
Anime fantasy skill card art, race ELF, hero Тихая стрела, silent elf archer among leaves, quiet stance, bow ready, skill Яд листвы, action: leaf poison lingering on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навыки героя

Эти карты нужны только когда персонаж главный герой.

##### Клинок, ступень 1. Тихий выстрел героя

- Механика: Удар
- Файл: `elf-tihaya-strela-h-blade-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\elf-tihaya-strela-h-blade-1.png`
- Промпт:

```
Anime fantasy skill card art, race ELF, hero Тихая стрела, silent elf archer among leaves, quiet stance, bow ready, skill Тихий выстрел героя, action: hero silent shot at a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Клинок, ступень 3. Стрела кроны героя

- Механика: Удар
- Файл: `elf-tihaya-strela-h-blade-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\elf-tihaya-strela-h-blade-3.png`
- Промпт:

```
Anime fantasy skill card art, race ELF, hero Тихая стрела, silent elf archer among leaves, quiet stance, bow ready, skill Стрела кроны героя, action: hero canopy arrow, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 1. Укрытие листвы

- Механика: Лечение
- Файл: `elf-tihaya-strela-h-ward-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\elf-tihaya-strela-h-ward-1.png`
- Промпт:

```
Anime fantasy skill card art, race ELF, hero Тихая стрела, silent elf archer among leaves, quiet stance, bow ready, skill Укрытие листвы, action: leaf cover healing a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 3. Покров листвы

- Механика: Лечение
- Файл: `elf-tihaya-strela-h-ward-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\elf-tihaya-strela-h-ward-3.png`
- Промпт:

```
Anime fantasy skill card art, race ELF, hero Тихая стрела, silent elf archer among leaves, quiet stance, bow ready, skill Покров листвы, action: thicker leaf shroud restoring a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 1. Опутывание героя

- Механика: Ослабление
- Файл: `elf-tihaya-strela-h-will-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\elf-tihaya-strela-h-will-1.png`
- Промпт:

```
Anime fantasy skill card art, race ELF, hero Тихая стрела, silent elf archer among leaves, quiet stance, bow ready, skill Опутывание героя, action: hero vines weakening a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 3. Яд листвы героя

- Механика: Тлен
- Файл: `elf-tihaya-strela-h-will-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\elf-tihaya-strela-h-will-3.png`
- Промпт:

```
Anime fantasy skill card art, race ELF, hero Тихая стрела, silent elf archer among leaves, quiet stance, bow ready, skill Яд листвы героя, action: hero leaf poison on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Спрайты боя

##### стойка

- Файл: `elf-tihaya-strela-idle.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\elf-tihaya-strela-idle.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race ELF, hero Тихая стрела, silent elf archer among leaves, quiet stance, bow ready, standing ready, full body, calm battle stance, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### удар

- Файл: `elf-tihaya-strela-attack.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\elf-tihaya-strela-attack.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race ELF, hero Тихая стрела, silent elf archer among leaves, quiet stance, bow ready, mid-attack, lunging forward, striking pose, motion, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### лечение или проклятие

- Файл: `elf-tihaya-strela-cast.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\elf-tihaya-strela-cast.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race ELF, hero Тихая стрела, silent elf archer among leaves, quiet stance, bow ready, casting pose, one hand raised, magic leaving the palm, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

### 10. Ткач туманов

- Код: `tkach-tumanov`
- Раса: Эльфы (`elf`)
- Портрет для сверки лица: `C:\MVP\rpg-site\card-images\elf-tkach-tumanov.png`

#### Навык 1. Игла тумана

- Механика: Удар
- Файл: `elf-tkach-tumanov-s1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\elf-tkach-tumanov-s1.png`
- Промпт:

```
Anime fantasy skill card art, race ELF, hero Ткач туманов, elf mist weaver with pale veils, fog threads, quiet grove, skill Игла тумана, action: mist needle piercing a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 2. Роса кроны

- Механика: Лечение
- Файл: `elf-tkach-tumanov-s2.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\elf-tkach-tumanov-s2.png`
- Промпт:

```
Anime fantasy skill card art, race ELF, hero Ткач туманов, elf mist weaver with pale veils, fog threads, quiet grove, skill Роса кроны, action: canopy dew healing a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 3. Пелена

- Механика: Ослабление
- Файл: `elf-tkach-tumanov-s3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\elf-tkach-tumanov-s3.png`
- Промпт:

```
Anime fantasy skill card art, race ELF, hero Ткач туманов, elf mist weaver with pale veils, fog threads, quiet grove, skill Пелена, action: mist veil weakening a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 4. Узел тумана

- Механика: Удар
- Файл: `elf-tkach-tumanov-s4.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\elf-tkach-tumanov-s4.png`
- Промпт:

```
Anime fantasy skill card art, race ELF, hero Ткач туманов, elf mist weaver with pale veils, fog threads, quiet grove, skill Узел тумана, action: fog knot strike on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 5. Сон рощи

- Механика: Тлен
- Файл: `elf-tkach-tumanov-s5.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\elf-tkach-tumanov-s5.png`
- Промпт:

```
Anime fantasy skill card art, race ELF, hero Ткач туманов, elf mist weaver with pale veils, fog threads, quiet grove, skill Сон рощи, action: grove sleep blight lingering on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навыки героя

Эти карты нужны только когда персонаж главный герой.

##### Клинок, ступень 1. Игла героя

- Механика: Удар
- Файл: `elf-tkach-tumanov-h-blade-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\elf-tkach-tumanov-h-blade-1.png`
- Промпт:

```
Anime fantasy skill card art, race ELF, hero Ткач туманов, elf mist weaver with pale veils, fog threads, quiet grove, skill Игла героя, action: hero mist needle on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Клинок, ступень 3. Узел героя

- Механика: Удар
- Файл: `elf-tkach-tumanov-h-blade-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\elf-tkach-tumanov-h-blade-3.png`
- Промпт:

```
Anime fantasy skill card art, race ELF, hero Ткач туманов, elf mist weaver with pale veils, fog threads, quiet grove, skill Узел героя, action: hero fog knot strike, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 1. Роса героя

- Механика: Лечение
- Файл: `elf-tkach-tumanov-h-ward-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\elf-tkach-tumanov-h-ward-1.png`
- Промпт:

```
Anime fantasy skill card art, race ELF, hero Ткач туманов, elf mist weaver with pale veils, fog threads, quiet grove, skill Роса героя, action: hero dew healing a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 3. Роса рощи

- Механика: Лечение
- Файл: `elf-tkach-tumanov-h-ward-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\elf-tkach-tumanov-h-ward-3.png`
- Промпт:

```
Anime fantasy skill card art, race ELF, hero Ткач туманов, elf mist weaver with pale veils, fog threads, quiet grove, skill Роса рощи, action: grove dew restoring a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 1. Пелена героя

- Механика: Ослабление
- Файл: `elf-tkach-tumanov-h-will-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\elf-tkach-tumanov-h-will-1.png`
- Промпт:

```
Anime fantasy skill card art, race ELF, hero Ткач туманов, elf mist weaver with pale veils, fog threads, quiet grove, skill Пелена героя, action: hero mist veil weakening a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 3. Сон рощи героя

- Механика: Тлен
- Файл: `elf-tkach-tumanov-h-will-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\elf-tkach-tumanov-h-will-3.png`
- Промпт:

```
Anime fantasy skill card art, race ELF, hero Ткач туманов, elf mist weaver with pale veils, fog threads, quiet grove, skill Сон рощи героя, action: hero grove sleep blight on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Спрайты боя

##### стойка

- Файл: `elf-tkach-tumanov-idle.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\elf-tkach-tumanov-idle.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race ELF, hero Ткач туманов, elf mist weaver with pale veils, fog threads, quiet grove, standing ready, full body, calm battle stance, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### удар

- Файл: `elf-tkach-tumanov-attack.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\elf-tkach-tumanov-attack.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race ELF, hero Ткач туманов, elf mist weaver with pale veils, fog threads, quiet grove, mid-attack, lunging forward, striking pose, motion, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### лечение или проклятие

- Файл: `elf-tkach-tumanov-cast.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\elf-tkach-tumanov-cast.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race ELF, hero Ткач туманов, elf mist weaver with pale veils, fog threads, quiet grove, casting pose, one hand raised, magic leaving the palm, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

### 11. Костяной ратник

- Код: `kostyanoy-ratnik`
- Раса: Нежить (`undead`)
- Портрет для сверки лица: `C:\MVP\rpg-site\card-images\undead-kostyanoy-ratnik.png`

#### Навык 1. Удар кости

- Механика: Удар
- Файл: `undead-kostyanoy-ratnik-s1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\undead-kostyanoy-ratnik-s1.png`
- Промпт:

```
Anime fantasy skill card art, race UNDEAD, hero Костяной ратник, skeletal soldier with rusted shield, bone armor, grave dust, skill Удар кости, action: bone club strike on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 2. Сбор праха

- Механика: Лечение
- Файл: `undead-kostyanoy-ratnik-s2.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\undead-kostyanoy-ratnik-s2.png`
- Промпт:

```
Anime fantasy skill card art, race UNDEAD, hero Костяной ратник, skeletal soldier with rusted shield, bone armor, grave dust, skill Сбор праха, action: gathering grave dust to mend a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 3. Скрежет

- Механика: Ослабление
- Файл: `undead-kostyanoy-ratnik-s3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\undead-kostyanoy-ratnik-s3.png`
- Промпт:

```
Anime fantasy skill card art, race UNDEAD, hero Костяной ратник, skeletal soldier with rusted shield, bone armor, grave dust, skill Скрежет, action: bone screech weakening a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 4. Щитовой толчок

- Механика: Удар
- Файл: `undead-kostyanoy-ratnik-s4.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\undead-kostyanoy-ratnik-s4.png`
- Промпт:

```
Anime fantasy skill card art, race UNDEAD, hero Костяной ратник, skeletal soldier with rusted shield, bone armor, grave dust, skill Щитовой толчок, action: shield bash on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 5. Костяной таран

- Механика: Удар
- Файл: `undead-kostyanoy-ratnik-s5.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\undead-kostyanoy-ratnik-s5.png`
- Промпт:

```
Anime fantasy skill card art, race UNDEAD, hero Костяной ратник, skeletal soldier with rusted shield, bone armor, grave dust, skill Костяной таран, action: bone ram charge at a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навыки героя

Эти карты нужны только когда персонаж главный герой.

##### Клинок, ступень 1. Удар кости героя

- Механика: Удар
- Файл: `undead-kostyanoy-ratnik-h-blade-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\undead-kostyanoy-ratnik-h-blade-1.png`
- Промпт:

```
Anime fantasy skill card art, race UNDEAD, hero Костяной ратник, skeletal soldier with rusted shield, bone armor, grave dust, skill Удар кости героя, action: hero bone strike on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Клинок, ступень 3. Таран героя

- Механика: Удар
- Файл: `undead-kostyanoy-ratnik-h-blade-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\undead-kostyanoy-ratnik-h-blade-3.png`
- Промпт:

```
Anime fantasy skill card art, race UNDEAD, hero Костяной ратник, skeletal soldier with rusted shield, bone armor, grave dust, skill Таран героя, action: hero bone ram, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 1. Сбор праха героя

- Механика: Лечение
- Файл: `undead-kostyanoy-ratnik-h-ward-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\undead-kostyanoy-ratnik-h-ward-1.png`
- Промпт:

```
Anime fantasy skill card art, race UNDEAD, hero Костяной ратник, skeletal soldier with rusted shield, bone armor, grave dust, skill Сбор праха героя, action: hero grave dust healing a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 3. Щит ратника

- Механика: Лечение
- Файл: `undead-kostyanoy-ratnik-h-ward-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\undead-kostyanoy-ratnik-h-ward-3.png`
- Промпт:

```
Anime fantasy skill card art, race UNDEAD, hero Костяной ратник, skeletal soldier with rusted shield, bone armor, grave dust, skill Щит ратника, action: soldier shield restoring a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 1. Скрежет героя

- Механика: Ослабление
- Файл: `undead-kostyanoy-ratnik-h-will-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\undead-kostyanoy-ratnik-h-will-1.png`
- Промпт:

```
Anime fantasy skill card art, race UNDEAD, hero Костяной ратник, skeletal soldier with rusted shield, bone armor, grave dust, skill Скрежет героя, action: hero bone screech weakening a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 3. Скрежет строя

- Механика: Ослабление
- Файл: `undead-kostyanoy-ratnik-h-will-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\undead-kostyanoy-ratnik-h-will-3.png`
- Промпт:

```
Anime fantasy skill card art, race UNDEAD, hero Костяной ратник, skeletal soldier with rusted shield, bone armor, grave dust, skill Скрежет строя, action: formation screech weakening a chosen enemy harder, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Спрайты боя

##### стойка

- Файл: `undead-kostyanoy-ratnik-idle.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\undead-kostyanoy-ratnik-idle.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race UNDEAD, hero Костяной ратник, skeletal soldier with rusted shield, bone armor, grave dust, standing ready, full body, calm battle stance, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### удар

- Файл: `undead-kostyanoy-ratnik-attack.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\undead-kostyanoy-ratnik-attack.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race UNDEAD, hero Костяной ратник, skeletal soldier with rusted shield, bone armor, grave dust, mid-attack, lunging forward, striking pose, motion, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### лечение или проклятие

- Файл: `undead-kostyanoy-ratnik-cast.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\undead-kostyanoy-ratnik-cast.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race UNDEAD, hero Костяной ратник, skeletal soldier with rusted shield, bone armor, grave dust, casting pose, one hand raised, magic leaving the palm, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

### 12. Некромант праха

- Код: `nekromant-prakha`
- Раса: Нежить (`undead`)
- Портрет для сверки лица: `C:\MVP\rpg-site\card-images\undead-nekromant-prakha.png`

#### Навык 1. Костяной шип

- Механика: Удар
- Файл: `undead-nekromant-prakha-s1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\undead-nekromant-prakha-s1.png`
- Промпт:

```
Anime fantasy skill card art, race UNDEAD, hero Некромант праха, ash necromancer with bone staff, gray robes, grave mist, skill Костяной шип, action: bone spike shot at a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 2. Подъём слуги

- Механика: Лечение
- Файл: `undead-nekromant-prakha-s2.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\undead-nekromant-prakha-s2.png`
- Промпт:

```
Anime fantasy skill card art, race UNDEAD, hero Некромант праха, ash necromancer with bone staff, gray robes, grave mist, skill Подъём слуги, action: raising a servant's strength in a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 3. Саван

- Механика: Ослабление
- Файл: `undead-nekromant-prakha-s3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\undead-nekromant-prakha-s3.png`
- Промпт:

```
Anime fantasy skill card art, race UNDEAD, hero Некромант праха, ash necromancer with bone staff, gray robes, grave mist, skill Саван, action: burial shroud weakening a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 4. Жатва

- Механика: Удар
- Файл: `undead-nekromant-prakha-s4.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\undead-nekromant-prakha-s4.png`
- Промпт:

```
Anime fantasy skill card art, race UNDEAD, hero Некромант праха, ash necromancer with bone staff, gray robes, grave mist, skill Жатва, action: harvest scythe on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 5. Прах могил

- Механика: Тлен
- Файл: `undead-nekromant-prakha-s5.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\undead-nekromant-prakha-s5.png`
- Промпт:

```
Anime fantasy skill card art, race UNDEAD, hero Некромант праха, ash necromancer with bone staff, gray robes, grave mist, skill Прах могил, action: grave ash lingering on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навыки героя

Эти карты нужны только когда персонаж главный герой.

##### Клинок, ступень 1. Шип героя

- Механика: Удар
- Файл: `undead-nekromant-prakha-h-blade-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\undead-nekromant-prakha-h-blade-1.png`
- Промпт:

```
Anime fantasy skill card art, race UNDEAD, hero Некромант праха, ash necromancer with bone staff, gray robes, grave mist, skill Шип героя, action: hero bone spike at a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Клинок, ступень 3. Костяная жатва

- Механика: Удар
- Файл: `undead-nekromant-prakha-h-blade-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\undead-nekromant-prakha-h-blade-3.png`
- Промпт:

```
Anime fantasy skill card art, race UNDEAD, hero Некромант праха, ash necromancer with bone staff, gray robes, grave mist, skill Костяная жатва, action: hero bone harvest strike, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 1. Подъём героя

- Механика: Лечение
- Файл: `undead-nekromant-prakha-h-ward-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\undead-nekromant-prakha-h-ward-1.png`
- Промпт:

```
Anime fantasy skill card art, race UNDEAD, hero Некромант праха, ash necromancer with bone staff, gray robes, grave mist, skill Подъём героя, action: hero raising a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 3. Подъём стража

- Механика: Лечение
- Файл: `undead-nekromant-prakha-h-ward-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\undead-nekromant-prakha-h-ward-3.png`
- Промпт:

```
Anime fantasy skill card art, race UNDEAD, hero Некромант праха, ash necromancer with bone staff, gray robes, grave mist, skill Подъём стража, action: raising a guardian to restore a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 1. Саван героя

- Механика: Ослабление
- Файл: `undead-nekromant-prakha-h-will-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\undead-nekromant-prakha-h-will-1.png`
- Промпт:

```
Anime fantasy skill card art, race UNDEAD, hero Некромант праха, ash necromancer with bone staff, gray robes, grave mist, skill Саван героя, action: hero shroud weakening a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 3. Прах могил героя

- Механика: Тлен
- Файл: `undead-nekromant-prakha-h-will-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\undead-nekromant-prakha-h-will-3.png`
- Промпт:

```
Anime fantasy skill card art, race UNDEAD, hero Некромант праха, ash necromancer with bone staff, gray robes, grave mist, skill Прах могил героя, action: hero grave ash on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Спрайты боя

##### стойка

- Файл: `undead-nekromant-prakha-idle.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\undead-nekromant-prakha-idle.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race UNDEAD, hero Некромант праха, ash necromancer with bone staff, gray robes, grave mist, standing ready, full body, calm battle stance, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### удар

- Файл: `undead-nekromant-prakha-attack.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\undead-nekromant-prakha-attack.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race UNDEAD, hero Некромант праха, ash necromancer with bone staff, gray robes, grave mist, mid-attack, lunging forward, striking pose, motion, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### лечение или проклятие

- Файл: `undead-nekromant-prakha-cast.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\undead-nekromant-prakha-cast.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race UNDEAD, hero Некромант праха, ash necromancer with bone staff, gray robes, grave mist, casting pose, one hand raised, magic leaving the palm, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

### 13. Вестник рассвета

- Код: `vestnik-rassveta`
- Раса: Ангелы (`angel`)
- Портрет для сверки лица: `C:\MVP\rpg-site\card-images\angel-vestnik-rassveta.png`

#### Навык 1. Луч рассвета

- Механика: Удар
- Файл: `angel-vestnik-rassveta-s1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\angel-vestnik-rassveta-s1.png`
- Промпт:

```
Anime fantasy skill card art, race ANGEL, hero Вестник рассвета, dawn messenger angel with pale wings and spear of light, skill Луч рассвета, action: dawn ray striking a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 2. Копьё света

- Механика: Удар
- Файл: `angel-vestnik-rassveta-s2.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\angel-vestnik-rassveta-s2.png`
- Промпт:

```
Anime fantasy skill card art, race ANGEL, hero Вестник рассвета, dawn messenger angel with pale wings and spear of light, skill Копьё света, action: spear of light thrust at a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 3. Ослепление

- Механика: Ослабление
- Файл: `angel-vestnik-rassveta-s3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\angel-vestnik-rassveta-s3.png`
- Промпт:

```
Anime fantasy skill card art, race ANGEL, hero Вестник рассвета, dawn messenger angel with pale wings and spear of light, skill Ослепление, action: blinding dawn flash weakening a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 4. Удар зари

- Механика: Удар
- Файл: `angel-vestnik-rassveta-s4.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\angel-vestnik-rassveta-s4.png`
- Промпт:

```
Anime fantasy skill card art, race ANGEL, hero Вестник рассвета, dawn messenger angel with pale wings and spear of light, skill Удар зари, action: sunrise smash on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 5. Печать света

- Механика: Тлен
- Файл: `angel-vestnik-rassveta-s5.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\angel-vestnik-rassveta-s5.png`
- Промпт:

```
Anime fantasy skill card art, race ANGEL, hero Вестник рассвета, dawn messenger angel with pale wings and spear of light, skill Печать света, action: light seal lingering on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навыки героя

Эти карты нужны только когда персонаж главный герой.

##### Клинок, ступень 1. Луч героя

- Механика: Удар
- Файл: `angel-vestnik-rassveta-h-blade-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\angel-vestnik-rassveta-h-blade-1.png`
- Промпт:

```
Anime fantasy skill card art, race ANGEL, hero Вестник рассвета, dawn messenger angel with pale wings and spear of light, skill Луч героя, action: hero dawn ray at a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Клинок, ступень 3. Удар зари героя

- Механика: Удар
- Файл: `angel-vestnik-rassveta-h-blade-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\angel-vestnik-rassveta-h-blade-3.png`
- Промпт:

```
Anime fantasy skill card art, race ANGEL, hero Вестник рассвета, dawn messenger angel with pale wings and spear of light, skill Удар зари героя, action: hero sunrise smash, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 1. Благословение героя

- Механика: Лечение
- Файл: `angel-vestnik-rassveta-h-ward-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\angel-vestnik-rassveta-h-ward-1.png`
- Промпт:

```
Anime fantasy skill card art, race ANGEL, hero Вестник рассвета, dawn messenger angel with pale wings and spear of light, skill Благословение героя, action: hero blessing healing a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 3. Свет рассвета

- Механика: Лечение
- Файл: `angel-vestnik-rassveta-h-ward-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\angel-vestnik-rassveta-h-ward-3.png`
- Промпт:

```
Anime fantasy skill card art, race ANGEL, hero Вестник рассвета, dawn messenger angel with pale wings and spear of light, skill Свет рассвета, action: dawn light restoring a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 1. Ослепление героя

- Механика: Ослабление
- Файл: `angel-vestnik-rassveta-h-will-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\angel-vestnik-rassveta-h-will-1.png`
- Промпт:

```
Anime fantasy skill card art, race ANGEL, hero Вестник рассвета, dawn messenger angel with pale wings and spear of light, skill Ослепление героя, action: hero blinding flash weakening a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 3. Печать света героя

- Механика: Тлен
- Файл: `angel-vestnik-rassveta-h-will-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\angel-vestnik-rassveta-h-will-3.png`
- Промпт:

```
Anime fantasy skill card art, race ANGEL, hero Вестник рассвета, dawn messenger angel with pale wings and spear of light, skill Печать света героя, action: hero light seal on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Спрайты боя

##### стойка

- Файл: `angel-vestnik-rassveta-idle.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\angel-vestnik-rassveta-idle.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race ANGEL, hero Вестник рассвета, dawn messenger angel with pale wings and spear of light, standing ready, full body, calm battle stance, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### удар

- Файл: `angel-vestnik-rassveta-attack.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\angel-vestnik-rassveta-attack.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race ANGEL, hero Вестник рассвета, dawn messenger angel with pale wings and spear of light, mid-attack, lunging forward, striking pose, motion, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### лечение или проклятие

- Файл: `angel-vestnik-rassveta-cast.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\angel-vestnik-rassveta-cast.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race ANGEL, hero Вестник рассвета, dawn messenger angel with pale wings and spear of light, casting pose, one hand raised, magic leaving the palm, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

### 14. Хранительница имён

- Код: `khranitelnitsa-imen`
- Раса: Ангелы (`angel`)
- Портрет для сверки лица: `C:\MVP\rpg-site\card-images\angel-khranitelnitsa-imen.png`

#### Навык 1. Касание храма

- Механика: Удар
- Файл: `angel-khranitelnitsa-imen-s1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\angel-khranitelnitsa-imen-s1.png`
- Промпт:

```
Anime fantasy skill card art, race ANGEL, hero Хранительница имён, temple keeper angel with glowing name-scrolls, calm wings, skill Касание храма, action: temple touch strike on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 2. Имя защиты

- Механика: Лечение
- Файл: `angel-khranitelnitsa-imen-s2.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\angel-khranitelnitsa-imen-s2.png`
- Промпт:

```
Anime fantasy skill card art, race ANGEL, hero Хранительница имён, temple keeper angel with glowing name-scrolls, calm wings, skill Имя защиты, action: protective name glowing over a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 3. Запрет удара

- Механика: Ослабление
- Файл: `angel-khranitelnitsa-imen-s3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\angel-khranitelnitsa-imen-s3.png`
- Промпт:

```
Anime fantasy skill card art, race ANGEL, hero Хранительница имён, temple keeper angel with glowing name-scrolls, calm wings, skill Запрет удара, action: forbidden strike seal weakening a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 4. Кара имени

- Механика: Удар
- Файл: `angel-khranitelnitsa-imen-s4.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\angel-khranitelnitsa-imen-s4.png`
- Промпт:

```
Anime fantasy skill card art, race ANGEL, hero Хранительница имён, temple keeper angel with glowing name-scrolls, calm wings, skill Кара имени, action: name punishment blow on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 5. Круг хранительницы

- Механика: Лечение
- Файл: `angel-khranitelnitsa-imen-s5.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\angel-khranitelnitsa-imen-s5.png`
- Промпт:

```
Anime fantasy skill card art, race ANGEL, hero Хранительница имён, temple keeper angel with glowing name-scrolls, calm wings, skill Круг хранительницы, action: keeper circle restoring a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навыки героя

Эти карты нужны только когда персонаж главный герой.

##### Клинок, ступень 1. Касание героя

- Механика: Удар
- Файл: `angel-khranitelnitsa-imen-h-blade-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\angel-khranitelnitsa-imen-h-blade-1.png`
- Промпт:

```
Anime fantasy skill card art, race ANGEL, hero Хранительница имён, temple keeper angel with glowing name-scrolls, calm wings, skill Касание героя, action: hero temple touch on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Клинок, ступень 3. Кара героя

- Механика: Удар
- Файл: `angel-khranitelnitsa-imen-h-blade-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\angel-khranitelnitsa-imen-h-blade-3.png`
- Промпт:

```
Anime fantasy skill card art, race ANGEL, hero Хранительница имён, temple keeper angel with glowing name-scrolls, calm wings, skill Кара героя, action: hero name punishment, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 1. Имя защиты героя

- Механика: Лечение
- Файл: `angel-khranitelnitsa-imen-h-ward-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\angel-khranitelnitsa-imen-h-ward-1.png`
- Промпт:

```
Anime fantasy skill card art, race ANGEL, hero Хранительница имён, temple keeper angel with glowing name-scrolls, calm wings, skill Имя защиты героя, action: hero protective name on a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 3. Круг хранительницы героя

- Механика: Лечение
- Файл: `angel-khranitelnitsa-imen-h-ward-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\angel-khranitelnitsa-imen-h-ward-3.png`
- Промпт:

```
Anime fantasy skill card art, race ANGEL, hero Хранительница имён, temple keeper angel with glowing name-scrolls, calm wings, skill Круг хранительницы героя, action: hero keeper circle restoring a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 1. Запрет героя

- Механика: Ослабление
- Файл: `angel-khranitelnitsa-imen-h-will-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\angel-khranitelnitsa-imen-h-will-1.png`
- Промпт:

```
Anime fantasy skill card art, race ANGEL, hero Хранительница имён, temple keeper angel with glowing name-scrolls, calm wings, skill Запрет героя, action: hero forbid seal weakening a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 3. Запрет удара героя

- Механика: Ослабление
- Файл: `angel-khranitelnitsa-imen-h-will-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\angel-khranitelnitsa-imen-h-will-3.png`
- Промпт:

```
Anime fantasy skill card art, race ANGEL, hero Хранительница имён, temple keeper angel with glowing name-scrolls, calm wings, skill Запрет удара героя, action: stronger forbid seal on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Спрайты боя

##### стойка

- Файл: `angel-khranitelnitsa-imen-idle.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\angel-khranitelnitsa-imen-idle.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race ANGEL, hero Хранительница имён, temple keeper angel with glowing name-scrolls, calm wings, standing ready, full body, calm battle stance, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### удар

- Файл: `angel-khranitelnitsa-imen-attack.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\angel-khranitelnitsa-imen-attack.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race ANGEL, hero Хранительница имён, temple keeper angel with glowing name-scrolls, calm wings, mid-attack, lunging forward, striking pose, motion, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### лечение или проклятие

- Файл: `angel-khranitelnitsa-imen-cast.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\angel-khranitelnitsa-imen-cast.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race ANGEL, hero Хранительница имён, temple keeper angel with glowing name-scrolls, calm wings, casting pose, one hand raised, magic leaving the palm, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

### 15. Пепельный виверн

- Код: `pepelnyy-vivern`
- Раса: Дракониды (`dragon`)
- Портрет для сверки лица: `C:\MVP\rpg-site\card-images\dragon-pepelnyy-vivern.png`

#### Навык 1. Пепельный коготь

- Механика: Удар
- Файл: `dragon-pepelnyy-vivern-s1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\dragon-pepelnyy-vivern-s1.png`
- Промпт:

```
Anime fantasy skill card art, race DRAGON, hero Пепельный виверн, ash wyvern rider with scorched wings, ember scales, dive pose, skill Пепельный коготь, action: ash claw rake on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 2. Короткое пламя

- Механика: Удар
- Файл: `dragon-pepelnyy-vivern-s2.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\dragon-pepelnyy-vivern-s2.png`
- Промпт:

```
Anime fantasy skill card art, race DRAGON, hero Пепельный виверн, ash wyvern rider with scorched wings, ember scales, dive pose, skill Короткое пламя, action: short flame burst at a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 3. Жар чешуи

- Механика: Ослабление
- Файл: `dragon-pepelnyy-vivern-s3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\dragon-pepelnyy-vivern-s3.png`
- Промпт:

```
Anime fantasy skill card art, race DRAGON, hero Пепельный виверн, ash wyvern rider with scorched wings, ember scales, dive pose, skill Жар чешуи, action: scale heat weakening a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 4. Пикирование

- Механика: Удар
- Файл: `dragon-pepelnyy-vivern-s4.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\dragon-pepelnyy-vivern-s4.png`
- Промпт:

```
Anime fantasy skill card art, race DRAGON, hero Пепельный виверн, ash wyvern rider with scorched wings, ember scales, dive pose, skill Пикирование, action: wyvern dive strike on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 5. Хвост виверна

- Механика: Удар
- Файл: `dragon-pepelnyy-vivern-s5.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\dragon-pepelnyy-vivern-s5.png`
- Промпт:

```
Anime fantasy skill card art, race DRAGON, hero Пепельный виверн, ash wyvern rider with scorched wings, ember scales, dive pose, skill Хвост виверна, action: wyvern tail smash on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навыки героя

Эти карты нужны только когда персонаж главный герой.

##### Клинок, ступень 1. Коготь героя

- Механика: Удар
- Файл: `dragon-pepelnyy-vivern-h-blade-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\dragon-pepelnyy-vivern-h-blade-1.png`
- Промпт:

```
Anime fantasy skill card art, race DRAGON, hero Пепельный виверн, ash wyvern rider with scorched wings, ember scales, dive pose, skill Коготь героя, action: hero ash claw on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Клинок, ступень 3. Пикирование героя

- Механика: Удар
- Файл: `dragon-pepelnyy-vivern-h-blade-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\dragon-pepelnyy-vivern-h-blade-3.png`
- Промпт:

```
Anime fantasy skill card art, race DRAGON, hero Пепельный виверн, ash wyvern rider with scorched wings, ember scales, dive pose, skill Пикирование героя, action: hero wyvern dive, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 1. Чешуя героя

- Механика: Лечение
- Файл: `dragon-pepelnyy-vivern-h-ward-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\dragon-pepelnyy-vivern-h-ward-1.png`
- Промпт:

```
Anime fantasy skill card art, race DRAGON, hero Пепельный виверн, ash wyvern rider with scorched wings, ember scales, dive pose, skill Чешуя героя, action: hero scale mend of a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 3. Панцирь виверна

- Механика: Лечение
- Файл: `dragon-pepelnyy-vivern-h-ward-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\dragon-pepelnyy-vivern-h-ward-3.png`
- Промпт:

```
Anime fantasy skill card art, race DRAGON, hero Пепельный виверн, ash wyvern rider with scorched wings, ember scales, dive pose, skill Панцирь виверна, action: wyvern carapace restoring a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 1. Жар виверна

- Механика: Ослабление
- Файл: `dragon-pepelnyy-vivern-h-will-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\dragon-pepelnyy-vivern-h-will-1.png`
- Промпт:

```
Anime fantasy skill card art, race DRAGON, hero Пепельный виверн, ash wyvern rider with scorched wings, ember scales, dive pose, skill Жар виверна, action: hero wyvern heat weakening a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 3. Пепельное пламя

- Механика: Тлен
- Файл: `dragon-pepelnyy-vivern-h-will-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\dragon-pepelnyy-vivern-h-will-3.png`
- Промпт:

```
Anime fantasy skill card art, race DRAGON, hero Пепельный виверн, ash wyvern rider with scorched wings, ember scales, dive pose, skill Пепельное пламя, action: ash flame lingering on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Спрайты боя

##### стойка

- Файл: `dragon-pepelnyy-vivern-idle.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\dragon-pepelnyy-vivern-idle.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race DRAGON, hero Пепельный виверн, ash wyvern rider with scorched wings, ember scales, dive pose, standing ready, full body, calm battle stance, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### удар

- Файл: `dragon-pepelnyy-vivern-attack.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\dragon-pepelnyy-vivern-attack.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race DRAGON, hero Пепельный виверн, ash wyvern rider with scorched wings, ember scales, dive pose, mid-attack, lunging forward, striking pose, motion, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### лечение или проклятие

- Файл: `dragon-pepelnyy-vivern-cast.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\dragon-pepelnyy-vivern-cast.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race DRAGON, hero Пепельный виверн, ash wyvern rider with scorched wings, ember scales, dive pose, casting pose, one hand raised, magic leaving the palm, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

### 16. Искра морока

- Код: `iskra-moroka`
- Раса: Феи (`fairy`)
- Портрет для сверки лица: `C:\MVP\rpg-site\card-images\fairy-iskra-moroka.png`

#### Навык 1. Укол искры

- Механика: Удар
- Файл: `fairy-iskra-moroka-s1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\fairy-iskra-moroka-s1.png`
- Промпт:

```
Anime fantasy skill card art, race FAIRY, hero Искра морока, small fairy of illusion sparks, translucent wings, trickster light, skill Укол искры, action: spark sting on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 2. Пыльца

- Механика: Лечение
- Файл: `fairy-iskra-moroka-s2.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\fairy-iskra-moroka-s2.png`
- Промпт:

```
Anime fantasy skill card art, race FAIRY, hero Искра морока, small fairy of illusion sparks, translucent wings, trickster light, skill Пыльца, action: healing pollen over a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 3. Морок

- Механика: Ослабление
- Файл: `fairy-iskra-moroka-s3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\fairy-iskra-moroka-s3.png`
- Промпт:

```
Anime fantasy skill card art, race FAIRY, hero Искра морока, small fairy of illusion sparks, translucent wings, trickster light, skill Морок, action: illusion haze weakening a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 4. Вспышка

- Механика: Удар
- Файл: `fairy-iskra-moroka-s4.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\fairy-iskra-moroka-s4.png`
- Промпт:

```
Anime fantasy skill card art, race FAIRY, hero Искра морока, small fairy of illusion sparks, translucent wings, trickster light, skill Вспышка, action: bright spark flash at a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 5. Сон-трава

- Механика: Тлен
- Файл: `fairy-iskra-moroka-s5.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\fairy-iskra-moroka-s5.png`
- Промпт:

```
Anime fantasy skill card art, race FAIRY, hero Искра морока, small fairy of illusion sparks, translucent wings, trickster light, skill Сон-трава, action: sleep-grass blight lingering on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навыки героя

Эти карты нужны только когда персонаж главный герой.

##### Клинок, ступень 1. Укол искры героя

- Механика: Удар
- Файл: `fairy-iskra-moroka-h-blade-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\fairy-iskra-moroka-h-blade-1.png`
- Промпт:

```
Anime fantasy skill card art, race FAIRY, hero Искра морока, small fairy of illusion sparks, translucent wings, trickster light, skill Укол искры героя, action: hero spark sting on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Клинок, ступень 3. Вспышка морока

- Механика: Удар
- Файл: `fairy-iskra-moroka-h-blade-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\fairy-iskra-moroka-h-blade-3.png`
- Промпт:

```
Anime fantasy skill card art, race FAIRY, hero Искра морока, small fairy of illusion sparks, translucent wings, trickster light, skill Вспышка морока, action: hero illusion flash, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 1. Пыльца героя

- Механика: Лечение
- Файл: `fairy-iskra-moroka-h-ward-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\fairy-iskra-moroka-h-ward-1.png`
- Промпт:

```
Anime fantasy skill card art, race FAIRY, hero Искра морока, small fairy of illusion sparks, translucent wings, trickster light, skill Пыльца героя, action: hero pollen healing a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 3. Облако пыльцы

- Механика: Лечение
- Файл: `fairy-iskra-moroka-h-ward-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\fairy-iskra-moroka-h-ward-3.png`
- Промпт:

```
Anime fantasy skill card art, race FAIRY, hero Искра морока, small fairy of illusion sparks, translucent wings, trickster light, skill Облако пыльцы, action: pollen cloud restoring a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 1. Морок героя

- Механика: Ослабление
- Файл: `fairy-iskra-moroka-h-will-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\fairy-iskra-moroka-h-will-1.png`
- Промпт:

```
Anime fantasy skill card art, race FAIRY, hero Искра морока, small fairy of illusion sparks, translucent wings, trickster light, skill Морок героя, action: hero illusion weakening a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 3. Сон-трава героя

- Механика: Тлен
- Файл: `fairy-iskra-moroka-h-will-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\fairy-iskra-moroka-h-will-3.png`
- Промпт:

```
Anime fantasy skill card art, race FAIRY, hero Искра морока, small fairy of illusion sparks, translucent wings, trickster light, skill Сон-трава героя, action: hero sleep-grass blight on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Спрайты боя

##### стойка

- Файл: `fairy-iskra-moroka-idle.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\fairy-iskra-moroka-idle.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race FAIRY, hero Искра морока, small fairy of illusion sparks, translucent wings, trickster light, standing ready, full body, calm battle stance, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### удар

- Файл: `fairy-iskra-moroka-attack.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\fairy-iskra-moroka-attack.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race FAIRY, hero Искра морока, small fairy of illusion sparks, translucent wings, trickster light, mid-attack, lunging forward, striking pose, motion, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### лечение или проклятие

- Файл: `fairy-iskra-moroka-cast.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\fairy-iskra-moroka-cast.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race FAIRY, hero Искра морока, small fairy of illusion sparks, translucent wings, trickster light, casting pose, one hand raised, magic leaving the palm, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

### 17. Королева росы

- Код: `koroleva-rosy`
- Раса: Феи (`fairy`)
- Портрет для сверки лица: `C:\MVP\rpg-site\card-images\fairy-koroleva-rosy.png`

#### Навык 1. Капля росы

- Механика: Удар
- Файл: `fairy-koroleva-rosy-s1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\fairy-koroleva-rosy-s1.png`
- Промпт:

```
Anime fantasy skill card art, race FAIRY, hero Королева росы, dew queen fairy with petal crown, rose garden light, skill Капля росы, action: dew drop strike on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 2. Сад королевы

- Механика: Лечение
- Файл: `fairy-koroleva-rosy-s2.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\fairy-koroleva-rosy-s2.png`
- Промпт:

```
Anime fantasy skill card art, race FAIRY, hero Королева росы, dew queen fairy with petal crown, rose garden light, skill Сад королевы, action: queen garden healing a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 3. Венец сна

- Механика: Ослабление
- Файл: `fairy-koroleva-rosy-s3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\fairy-koroleva-rosy-s3.png`
- Промпт:

```
Anime fantasy skill card art, race FAIRY, hero Королева росы, dew queen fairy with petal crown, rose garden light, skill Венец сна, action: sleep crown weakening a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 4. Шип розы

- Механика: Удар
- Файл: `fairy-koroleva-rosy-s4.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\fairy-koroleva-rosy-s4.png`
- Промпт:

```
Anime fantasy skill card art, race FAIRY, hero Королева росы, dew queen fairy with petal crown, rose garden light, skill Шип розы, action: rose thorn stab on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 5. Росяной мор

- Механика: Тлен
- Файл: `fairy-koroleva-rosy-s5.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\fairy-koroleva-rosy-s5.png`
- Промпт:

```
Anime fantasy skill card art, race FAIRY, hero Королева росы, dew queen fairy with petal crown, rose garden light, skill Росяной мор, action: dew blight lingering on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навыки героя

Эти карты нужны только когда персонаж главный герой.

##### Клинок, ступень 1. Капля героя

- Механика: Удар
- Файл: `fairy-koroleva-rosy-h-blade-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\fairy-koroleva-rosy-h-blade-1.png`
- Промпт:

```
Anime fantasy skill card art, race FAIRY, hero Королева росы, dew queen fairy with petal crown, rose garden light, skill Капля героя, action: hero dew drop on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Клинок, ступень 3. Шип героя

- Механика: Удар
- Файл: `fairy-koroleva-rosy-h-blade-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\fairy-koroleva-rosy-h-blade-3.png`
- Промпт:

```
Anime fantasy skill card art, race FAIRY, hero Королева росы, dew queen fairy with petal crown, rose garden light, skill Шип героя, action: hero rose thorn, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 1. Сад героя

- Механика: Лечение
- Файл: `fairy-koroleva-rosy-h-ward-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\fairy-koroleva-rosy-h-ward-1.png`
- Промпт:

```
Anime fantasy skill card art, race FAIRY, hero Королева росы, dew queen fairy with petal crown, rose garden light, skill Сад героя, action: hero garden healing a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 3. Сад королевы героя

- Механика: Лечение
- Файл: `fairy-koroleva-rosy-h-ward-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\fairy-koroleva-rosy-h-ward-3.png`
- Промпт:

```
Anime fantasy skill card art, race FAIRY, hero Королева росы, dew queen fairy with petal crown, rose garden light, skill Сад королевы героя, action: hero queen garden restoring a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 1. Венец героя

- Механика: Ослабление
- Файл: `fairy-koroleva-rosy-h-will-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\fairy-koroleva-rosy-h-will-1.png`
- Промпт:

```
Anime fantasy skill card art, race FAIRY, hero Королева росы, dew queen fairy with petal crown, rose garden light, skill Венец героя, action: hero sleep crown weakening a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 3. Росяной мор героя

- Механика: Тлен
- Файл: `fairy-koroleva-rosy-h-will-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\fairy-koroleva-rosy-h-will-3.png`
- Промпт:

```
Anime fantasy skill card art, race FAIRY, hero Королева росы, dew queen fairy with petal crown, rose garden light, skill Росяной мор героя, action: hero dew blight on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Спрайты боя

##### стойка

- Файл: `fairy-koroleva-rosy-idle.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\fairy-koroleva-rosy-idle.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race FAIRY, hero Королева росы, dew queen fairy with petal crown, rose garden light, standing ready, full body, calm battle stance, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### удар

- Файл: `fairy-koroleva-rosy-attack.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\fairy-koroleva-rosy-attack.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race FAIRY, hero Королева росы, dew queen fairy with petal crown, rose garden light, mid-attack, lunging forward, striking pose, motion, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### лечение или проклятие

- Файл: `fairy-koroleva-rosy-cast.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\fairy-koroleva-rosy-cast.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race FAIRY, hero Королева росы, dew queen fairy with petal crown, rose garden light, casting pose, one hand raised, magic leaving the palm, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

### 18. Лиса семи хвостов

- Код: `lisa-semi-khvostov`
- Раса: Кицунэ (`kitsune`)
- Портрет для сверки лица: `C:\MVP\rpg-site\card-images\kitsune-lisa-semi-khvostov.png`

#### Навык 1. Хвост-клинок

- Механика: Удар
- Файл: `kitsune-lisa-semi-khvostov-s1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\kitsune-lisa-semi-khvostov-s1.png`
- Промпт:

```
Anime fantasy skill card art, race KITSUNE, hero Лиса семи хвостов, seven-tailed fox spirit in silk, fox ears, elegant tails, skill Хвост-клинок, action: tail-blade slash on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 2. Лисий обман

- Механика: Лечение
- Файл: `kitsune-lisa-semi-khvostov-s2.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\kitsune-lisa-semi-khvostov-s2.png`
- Промпт:

```
Anime fantasy skill card art, race KITSUNE, hero Лиса семи хвостов, seven-tailed fox spirit in silk, fox ears, elegant tails, skill Лисий обман, action: fox illusion mending a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 3. Смена личины

- Механика: Удар
- Файл: `kitsune-lisa-semi-khvostov-s3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\kitsune-lisa-semi-khvostov-s3.png`
- Промпт:

```
Anime fantasy skill card art, race KITSUNE, hero Лиса семи хвостов, seven-tailed fox spirit in silk, fox ears, elegant tails, skill Смена личины, action: mask-change strike on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 4. Седьмой хвост

- Механика: Удар
- Файл: `kitsune-lisa-semi-khvostov-s4.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\kitsune-lisa-semi-khvostov-s4.png`
- Промпт:

```
Anime fantasy skill card art, race KITSUNE, hero Лиса семи хвостов, seven-tailed fox spirit in silk, fox ears, elegant tails, skill Седьмой хвост, action: seventh tail smash on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 5. Наваждение

- Механика: Ослабление
- Файл: `kitsune-lisa-semi-khvostov-s5.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\kitsune-lisa-semi-khvostov-s5.png`
- Промпт:

```
Anime fantasy skill card art, race KITSUNE, hero Лиса семи хвостов, seven-tailed fox spirit in silk, fox ears, elegant tails, skill Наваждение, action: fox glamour weakening a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навыки героя

Эти карты нужны только когда персонаж главный герой.

##### Клинок, ступень 1. Хвост героя

- Механика: Удар
- Файл: `kitsune-lisa-semi-khvostov-h-blade-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\kitsune-lisa-semi-khvostov-h-blade-1.png`
- Промпт:

```
Anime fantasy skill card art, race KITSUNE, hero Лиса семи хвостов, seven-tailed fox spirit in silk, fox ears, elegant tails, skill Хвост героя, action: hero tail-blade on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Клинок, ступень 3. Седьмой хвост героя

- Механика: Удар
- Файл: `kitsune-lisa-semi-khvostov-h-blade-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\kitsune-lisa-semi-khvostov-h-blade-3.png`
- Промпт:

```
Anime fantasy skill card art, race KITSUNE, hero Лиса семи хвостов, seven-tailed fox spirit in silk, fox ears, elegant tails, skill Седьмой хвост героя, action: hero seventh tail smash, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 1. Лисий обман героя

- Механика: Лечение
- Файл: `kitsune-lisa-semi-khvostov-h-ward-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\kitsune-lisa-semi-khvostov-h-ward-1.png`
- Промпт:

```
Anime fantasy skill card art, race KITSUNE, hero Лиса семи хвостов, seven-tailed fox spirit in silk, fox ears, elegant tails, skill Лисий обман героя, action: hero fox illusion healing a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 3. Хвосты защиты

- Механика: Лечение
- Файл: `kitsune-lisa-semi-khvostov-h-ward-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\kitsune-lisa-semi-khvostov-h-ward-3.png`
- Промпт:

```
Anime fantasy skill card art, race KITSUNE, hero Лиса семи хвостов, seven-tailed fox spirit in silk, fox ears, elegant tails, skill Хвосты защиты, action: protecting tails restoring a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 1. Наваждение героя

- Механика: Ослабление
- Файл: `kitsune-lisa-semi-khvostov-h-will-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\kitsune-lisa-semi-khvostov-h-will-1.png`
- Промпт:

```
Anime fantasy skill card art, race KITSUNE, hero Лиса семи хвостов, seven-tailed fox spirit in silk, fox ears, elegant tails, skill Наваждение героя, action: hero glamour weakening a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 3. Полное наваждение

- Механика: Ослабление
- Файл: `kitsune-lisa-semi-khvostov-h-will-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\kitsune-lisa-semi-khvostov-h-will-3.png`
- Промпт:

```
Anime fantasy skill card art, race KITSUNE, hero Лиса семи хвостов, seven-tailed fox spirit in silk, fox ears, elegant tails, skill Полное наваждение, action: full glamour weakening a chosen enemy harder, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Спрайты боя

##### стойка

- Файл: `kitsune-lisa-semi-khvostov-idle.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\kitsune-lisa-semi-khvostov-idle.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race KITSUNE, hero Лиса семи хвостов, seven-tailed fox spirit in silk, fox ears, elegant tails, standing ready, full body, calm battle stance, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### удар

- Файл: `kitsune-lisa-semi-khvostov-attack.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\kitsune-lisa-semi-khvostov-attack.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race KITSUNE, hero Лиса семи хвостов, seven-tailed fox spirit in silk, fox ears, elegant tails, mid-attack, lunging forward, striking pose, motion, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### лечение или проклятие

- Файл: `kitsune-lisa-semi-khvostov-cast.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\kitsune-lisa-semi-khvostov-cast.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race KITSUNE, hero Лиса семи хвостов, seven-tailed fox spirit in silk, fox ears, elegant tails, casting pose, one hand raised, magic leaving the palm, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

### 19. Тень фонаря

- Код: `ten-fonarya`
- Раса: Кицунэ (`kitsune`)
- Портрет для сверки лица: `C:\MVP\rpg-site\card-images\kitsune-ten-fonarya.png`

#### Навык 1. Удар из тени

- Механика: Удар
- Файл: `kitsune-ten-fonarya-s1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\kitsune-ten-fonarya-s1.png`
- Промпт:

```
Anime fantasy skill card art, race KITSUNE, hero Тень фонаря, fox shadow kitsune beside a paper lantern, night alley light, skill Удар из тени, action: strike from lantern shadow at a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 2. Двойник

- Механика: Удар
- Файл: `kitsune-ten-fonarya-s2.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\kitsune-ten-fonarya-s2.png`
- Промпт:

```
Anime fantasy skill card art, race KITSUNE, hero Тень фонаря, fox shadow kitsune beside a paper lantern, night alley light, skill Двойник, action: shadow double hitting a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 3. Гаснущий свет

- Механика: Ослабление
- Файл: `kitsune-ten-fonarya-s3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\kitsune-ten-fonarya-s3.png`
- Промпт:

```
Anime fantasy skill card art, race KITSUNE, hero Тень фонаря, fox shadow kitsune beside a paper lantern, night alley light, skill Гаснущий свет, action: dying lantern light weakening a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 4. Прыжок фонаря

- Механика: Удар
- Файл: `kitsune-ten-fonarya-s4.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\kitsune-ten-fonarya-s4.png`
- Промпт:

```
Anime fantasy skill card art, race KITSUNE, hero Тень фонаря, fox shadow kitsune beside a paper lantern, night alley light, skill Прыжок фонаря, action: lantern leap strike on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 5. Тлеющий фитиль

- Механика: Тлен
- Файл: `kitsune-ten-fonarya-s5.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\kitsune-ten-fonarya-s5.png`
- Промпт:

```
Anime fantasy skill card art, race KITSUNE, hero Тень фонаря, fox shadow kitsune beside a paper lantern, night alley light, skill Тлеющий фитиль, action: smoldering wick lingering on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навыки героя

Эти карты нужны только когда персонаж главный герой.

##### Клинок, ступень 1. Удар тени героя

- Механика: Удар
- Файл: `kitsune-ten-fonarya-h-blade-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\kitsune-ten-fonarya-h-blade-1.png`
- Промпт:

```
Anime fantasy skill card art, race KITSUNE, hero Тень фонаря, fox shadow kitsune beside a paper lantern, night alley light, skill Удар тени героя, action: hero shadow strike on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Клинок, ступень 3. Прыжок героя

- Механика: Удар
- Файл: `kitsune-ten-fonarya-h-blade-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\kitsune-ten-fonarya-h-blade-3.png`
- Промпт:

```
Anime fantasy skill card art, race KITSUNE, hero Тень фонаря, fox shadow kitsune beside a paper lantern, night alley light, skill Прыжок героя, action: hero lantern leap, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 1. Двойник героя

- Механика: Лечение
- Файл: `kitsune-ten-fonarya-h-ward-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\kitsune-ten-fonarya-h-ward-1.png`
- Промпт:

```
Anime fantasy skill card art, race KITSUNE, hero Тень фонаря, fox shadow kitsune beside a paper lantern, night alley light, skill Двойник героя, action: hero shadow double healing a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 3. Двойник фонаря

- Механика: Лечение
- Файл: `kitsune-ten-fonarya-h-ward-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\kitsune-ten-fonarya-h-ward-3.png`
- Промпт:

```
Anime fantasy skill card art, race KITSUNE, hero Тень фонаря, fox shadow kitsune beside a paper lantern, night alley light, skill Двойник фонаря, action: lantern double restoring a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 1. Гаснущий фитиль

- Механика: Ослабление
- Файл: `kitsune-ten-fonarya-h-will-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\kitsune-ten-fonarya-h-will-1.png`
- Промпт:

```
Anime fantasy skill card art, race KITSUNE, hero Тень фонаря, fox shadow kitsune beside a paper lantern, night alley light, skill Гаснущий фитиль, action: dying wick weakening a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 3. Тлеющий фитиль героя

- Механика: Тлен
- Файл: `kitsune-ten-fonarya-h-will-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\kitsune-ten-fonarya-h-will-3.png`
- Промпт:

```
Anime fantasy skill card art, race KITSUNE, hero Тень фонаря, fox shadow kitsune beside a paper lantern, night alley light, skill Тлеющий фитиль героя, action: hero smoldering wick on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Спрайты боя

##### стойка

- Файл: `kitsune-ten-fonarya-idle.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\kitsune-ten-fonarya-idle.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race KITSUNE, hero Тень фонаря, fox shadow kitsune beside a paper lantern, night alley light, standing ready, full body, calm battle stance, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### удар

- Файл: `kitsune-ten-fonarya-attack.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\kitsune-ten-fonarya-attack.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race KITSUNE, hero Тень фонаря, fox shadow kitsune beside a paper lantern, night alley light, mid-attack, lunging forward, striking pose, motion, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### лечение или проклятие

- Файл: `kitsune-ten-fonarya-cast.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\kitsune-ten-fonarya-cast.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race KITSUNE, hero Тень фонаря, fox shadow kitsune beside a paper lantern, night alley light, casting pose, one hand raised, magic leaving the palm, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

### 20. Базальтовый страж

- Код: `bazaltovyy-strazh`
- Раса: Големы (`golem`)
- Портрет для сверки лица: `C:\MVP\rpg-site\card-images\golem-bazaltovyy-strazh.png`

#### Навык 1. Каменный удар

- Механика: Удар
- Файл: `golem-bazaltovyy-strazh-s1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\golem-bazaltovyy-strazh-s1.png`
- Промпт:

```
Anime fantasy skill card art, race GOLEM, hero Базальтовый страж, basalt gate guardian golem with cracked stone armor, heavy stance, skill Каменный удар, action: stone punch on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 2. Скол брони

- Механика: Лечение
- Файл: `golem-bazaltovyy-strazh-s2.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\golem-bazaltovyy-strazh-s2.png`
- Промпт:

```
Anime fantasy skill card art, race GOLEM, hero Базальтовый страж, basalt gate guardian golem with cracked stone armor, heavy stance, skill Скол брони, action: broken armor shards mending a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 3. Обвал

- Механика: Удар
- Файл: `golem-bazaltovyy-strazh-s3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\golem-bazaltovyy-strazh-s3.png`
- Промпт:

```
Anime fantasy skill card art, race GOLEM, hero Базальтовый страж, basalt gate guardian golem with cracked stone armor, heavy stance, skill Обвал, action: rockfall smash on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 4. Удар плиты

- Механика: Удар
- Файл: `golem-bazaltovyy-strazh-s4.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\golem-bazaltovyy-strazh-s4.png`
- Промпт:

```
Anime fantasy skill card art, race GOLEM, hero Базальтовый страж, basalt gate guardian golem with cracked stone armor, heavy stance, skill Удар плиты, action: slab strike on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навык 5. Трещина

- Механика: Удар
- Файл: `golem-bazaltovyy-strazh-s5.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\golem-bazaltovyy-strazh-s5.png`
- Промпт:

```
Anime fantasy skill card art, race GOLEM, hero Базальтовый страж, basalt gate guardian golem with cracked stone armor, heavy stance, skill Трещина, action: cracking fissure hit on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Навыки героя

Эти карты нужны только когда персонаж главный герой.

##### Клинок, ступень 1. Каменный удар героя

- Механика: Удар
- Файл: `golem-bazaltovyy-strazh-h-blade-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\golem-bazaltovyy-strazh-h-blade-1.png`
- Промпт:

```
Anime fantasy skill card art, race GOLEM, hero Базальтовый страж, basalt gate guardian golem with cracked stone armor, heavy stance, skill Каменный удар героя, action: hero stone punch on a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Клинок, ступень 3. Удар плиты героя

- Механика: Удар
- Файл: `golem-bazaltovyy-strazh-h-blade-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\golem-bazaltovyy-strazh-h-blade-3.png`
- Промпт:

```
Anime fantasy skill card art, race GOLEM, hero Базальтовый страж, basalt gate guardian golem with cracked stone armor, heavy stance, skill Удар плиты героя, action: hero slab strike, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 1. Скол героя

- Механика: Лечение
- Файл: `golem-bazaltovyy-strazh-h-ward-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\golem-bazaltovyy-strazh-h-ward-1.png`
- Промпт:

```
Anime fantasy skill card art, race GOLEM, hero Базальтовый страж, basalt gate guardian golem with cracked stone armor, heavy stance, skill Скол героя, action: hero stone mend of a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Оберег, ступень 3. Врата стража

- Механика: Лечение
- Файл: `golem-bazaltovyy-strazh-h-ward-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\golem-bazaltovyy-strazh-h-ward-3.png`
- Промпт:

```
Anime fantasy skill card art, race GOLEM, hero Базальтовый страж, basalt gate guardian golem with cracked stone armor, heavy stance, skill Врата стража, action: guardian gates restoring a chosen ally, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 1. Обвал героя

- Механика: Ослабление
- Файл: `golem-bazaltovyy-strazh-h-will-1.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\golem-bazaltovyy-strazh-h-will-1.png`
- Промпт:

```
Anime fantasy skill card art, race GOLEM, hero Базальтовый страж, basalt gate guardian golem with cracked stone armor, heavy stance, skill Обвал героя, action: hero rockfall weakening a chosen enemy, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

##### Воля, ступень 3. Трещина героя

- Механика: Ослабление
- Файл: `golem-bazaltovyy-strazh-h-will-3.png`
- Куда положить: `C:\MVP\rpg-site\card-images\skills\golem-bazaltovyy-strazh-h-will-3.png`
- Промпт:

```
Anime fantasy skill card art, race GOLEM, hero Базальтовый страж, basalt gate guardian golem with cracked stone armor, heavy stance, skill Трещина героя, action: hero fissure weakening a chosen enemy harder, the character performing the skill, cinematic lighting, detailed costume, no text, no letters, no watermark, vertical 5:7 playing-card composition, designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, large clear silhouette, one obvious action, high contrast, simple background, no tiny details, no distant tiny figures, sharp edges, not blurry, not smeared, not a poster, not a huge cinematic wide shot
```

#### Спрайты боя

##### стойка

- Файл: `golem-bazaltovyy-strazh-idle.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\golem-bazaltovyy-strazh-idle.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race GOLEM, hero Базальтовый страж, basalt gate guardian golem with cracked stone armor, heavy stance, standing ready, full body, calm battle stance, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### удар

- Файл: `golem-bazaltovyy-strazh-attack.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\golem-bazaltovyy-strazh-attack.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race GOLEM, hero Базальтовый страж, basalt gate guardian golem with cracked stone armor, heavy stance, mid-attack, lunging forward, striking pose, motion, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

##### лечение или проклятие

- Файл: `golem-bazaltovyy-strazh-cast.png`
- Куда положить: `C:\MVP\rpg-site\card-images\battle\golem-bazaltovyy-strazh-cast.png`
- Промпт:

```
Anime fantasy full-body battle sprite, race GOLEM, hero Базальтовый страж, basalt gate guardian golem with cracked stone armor, heavy stance, casting pose, one hand raised, magic leaving the palm, isolated character, transparent background, no card frame, no scenery, no text, no watermark, full body visible, feet included, designed to stay sharp and clearly readable when shown at real playing-card height, large clear silhouette, high contrast, sharp edges, not blurry, not smeared, not a poster
```

---

## Как сделать бой динамичнее

Сейчас ход выглядит так: выбрали карту, нажали текстовый навык, кликнули цель, цифры стойкости изменились. Для живого боя этого мало.

Ниже порядок, в котором эффект будет заметен сильнее всего.

### 1. Картинки вместо текстовых кнопок

Навыки выбранного героя становятся рядом маленьких карт. Заклинания в руке становятся картами того же формата, что и герои, только меньше. Наведение открывает виджет с точным действием.

Для этого нужны файлы из этого документа и правка окна боя. Новых правил боя это не требует.

### 2. Короткий отклик на уже существующие события

Даже без выхода персонажа с карты бой станет живее, если каждое событие видно:

- удар: карта цели коротко вспыхивает красным и чуть сдвигается;
- крит: вспышка сильнее, крупная цифра урона;
- промах: цель уклоняется в сторону, надпись «мимо»;
- лечение: зелёная волна по союзнику и плюс к стойкости;
- ослабление и тлен: метка на карте цели, которая держится нужное число ходов;
- смерть: карта переворачивается, как уже сделано;
- мана: короткий блик на карте, которая потратила или получила манну.

Для этого достаточно анимации в окне боя. Новые картинки персонажей не обязательны.

### 3. Персонаж сходит с карты и проводит навык

Это главный приём, о котором шла речь. На время удара портрет на карте гаснет, из карты выходит полный спрайт, бежит или прыгает к цели, бьёт, лечит или вешает проклятие и возвращается обратно.

Что для этого нужно:

1. **Спрайты.** На каждого из 20 героев три PNG с прозрачным фоном: стойка, удар, жест лечения или проклятия. Имена файлов указаны выше. Портрет карты для этого не подходит: он обрезан под карту и без прозрачности.
2. **Слой поверх стола.** Отдельный слой в окне боя, чтобы спрайт мог пройти над картами и не обрезаться рамкой.
3. **Точки пути.** Координаты карты атакующего и карты цели. Спрайт стартует с первой точки и доходит до второй.
4. **Сценарий навыка.** Удар: выход, рывок, удар, вспышка на цели, возврат. Лечение: выход к союзнику, жест, зелёный свет, возврат. Ослабление и тлен: выход, жест, метка на цели, возврат. Промах: рывок мимо цели и возврат.
5. **Пауза хода.** Пока идёт анимация, следующий клик не принимается. Иначе ход соперника наложится на удар.
6. **Запасной путь.** Если спрайта нет, бой оставляет текущую короткую вспышку и не ломается.
7. **Экран без прокрутки.** Спрайт и цифра урона должны помещаться в текущее окно боя.
8. **Одинаковый вид с портретом.** Лицо, костюм и раса спрайта совпадают с целым портретом героя.

По желанию позже можно добавить отдельные кадры: замах, удар, возврат. Для первого живого боя хватит трёх поз и движения между картами.

### 4. Что ещё усилит ощущение боя

- Карта выбранного героя чуть приподнимается, остальные чуть гаснут.
- Стрелка или след от атакующего к цели на время выбора.
- Лёгкое дыхание портрета на живых картах.
- Отдельный короткий эффект на тип навыка: вспышка удара, зелёный свет лечения, тёмная метка проклятия.
- Ход тренировочного противника тоже проигрывает ту же анимацию, чтобы бой не был односторонним.

Правила урона, манны, рейтинга и колоды для этого менять не нужно.

## Что сделать после генерации файлов

1. Положить PNG строго по путям из этого файла.
2. Проверить, что в именах нет пробелов и лишних суффиксов вроде `(1)`.
3. Написать, что картинки готовы. После этого в бою можно включить карты навыков, карты заклинаний, виджет описания и анимацию выхода с карты.

