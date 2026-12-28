# Промпты портретов: целый, раненый, мёртвый

Для каждого из 20 персонажей нужны **три отдельных файла**. Лицо, костюм и раса во всех трёх совпадают. Меняется только состояние.

| Состояние | Когда игра показывает | Куда класть файл |
| --- | --- | --- |
| Целый | стойкость выше половины | `C:\MVP\rpg-site\card-images` |
| Раненый | стойкость от 1 до половины включительно | `C:\MVP\rpg-site\card-images\wounded` |
| Мёртвый | стойкость 0 | `C:\MVP\rpg-site\card-images\dead` |

Имя файла во всех трёх папках одинаковое: `раса-код.png`.

Если файла раненого нет, бой оставляет целый портрет. Если файла мёртвого нет, карта переворачивается рубашкой с надписью «Пала».

Коллекция и колода всегда показывают целый портрет. Три состояния видны на столе боя и на портрете героя в окне боя.

| № | Герой | Файл | Целый | Раненый | Мёртвый |
| --- | --- | --- | --- | --- | --- |
| 1 | Алая графиня | `vampire-alaya-grafinya.png` | `C:\MVP\rpg-site\card-images\vampire-alaya-grafinya.png` | `C:\MVP\rpg-site\card-images\wounded\vampire-alaya-grafinya.png` | `C:\MVP\rpg-site\card-images\dead\vampire-alaya-grafinya.png` |
| 2 | Ночной цирюльник | `vampire-nochnoy-tsiryulnik.png` | `C:\MVP\rpg-site\card-images\vampire-nochnoy-tsiryulnik.png` | `C:\MVP\rpg-site\card-images\wounded\vampire-nochnoy-tsiryulnik.png` | `C:\MVP\rpg-site\card-images\dead\vampire-nochnoy-tsiryulnik.png` |
| 3 | Князь углей | `demon-knyaz-ugley.png` | `C:\MVP\rpg-site\card-images\demon-knyaz-ugley.png` | `C:\MVP\rpg-site\card-images\wounded\demon-knyaz-ugley.png` | `C:\MVP\rpg-site\card-images\dead\demon-knyaz-ugley.png` |
| 4 | Серый следопыт | `werewolf-seryy-sledopyt.png` | `C:\MVP\rpg-site\card-images\werewolf-seryy-sledopyt.png` | `C:\MVP\rpg-site\card-images\wounded\werewolf-seryy-sledopyt.png` | `C:\MVP\rpg-site\card-images\dead\werewolf-seryy-sledopyt.png` |
| 5 | Жрица полнолуния | `werewolf-zhritsa-polnoluniya.png` | `C:\MVP\rpg-site\card-images\werewolf-zhritsa-polnoluniya.png` | `C:\MVP\rpg-site\card-images\wounded\werewolf-zhritsa-polnoluniya.png` | `C:\MVP\rpg-site\card-images\dead\werewolf-zhritsa-polnoluniya.png` |
| 6 | Великий каган | `orc-velikiy-kagan.png` | `C:\MVP\rpg-site\card-images\orc-velikiy-kagan.png` | `C:\MVP\rpg-site\card-images\wounded\orc-velikiy-kagan.png` | `C:\MVP\rpg-site\card-images\dead\orc-velikiy-kagan.png` |
| 7 | Капитан строя | `human-kapitan-stroya.png` | `C:\MVP\rpg-site\card-images\human-kapitan-stroya.png` | `C:\MVP\rpg-site\card-images\wounded\human-kapitan-stroya.png` | `C:\MVP\rpg-site\card-images\dead\human-kapitan-stroya.png` |
| 8 | Сестра лазарета | `human-sestra-lazareta.png` | `C:\MVP\rpg-site\card-images\human-sestra-lazareta.png` | `C:\MVP\rpg-site\card-images\wounded\human-sestra-lazareta.png` | `C:\MVP\rpg-site\card-images\dead\human-sestra-lazareta.png` |
| 9 | Тихая стрела | `elf-tihaya-strela.png` | `C:\MVP\rpg-site\card-images\elf-tihaya-strela.png` | `C:\MVP\rpg-site\card-images\wounded\elf-tihaya-strela.png` | `C:\MVP\rpg-site\card-images\dead\elf-tihaya-strela.png` |
| 10 | Ткач туманов | `elf-tkach-tumanov.png` | `C:\MVP\rpg-site\card-images\elf-tkach-tumanov.png` | `C:\MVP\rpg-site\card-images\wounded\elf-tkach-tumanov.png` | `C:\MVP\rpg-site\card-images\dead\elf-tkach-tumanov.png` |
| 11 | Костяной ратник | `undead-kostyanoy-ratnik.png` | `C:\MVP\rpg-site\card-images\undead-kostyanoy-ratnik.png` | `C:\MVP\rpg-site\card-images\wounded\undead-kostyanoy-ratnik.png` | `C:\MVP\rpg-site\card-images\dead\undead-kostyanoy-ratnik.png` |
| 12 | Некромант праха | `undead-nekromant-prakha.png` | `C:\MVP\rpg-site\card-images\undead-nekromant-prakha.png` | `C:\MVP\rpg-site\card-images\wounded\undead-nekromant-prakha.png` | `C:\MVP\rpg-site\card-images\dead\undead-nekromant-prakha.png` |
| 13 | Вестник рассвета | `angel-vestnik-rassveta.png` | `C:\MVP\rpg-site\card-images\angel-vestnik-rassveta.png` | `C:\MVP\rpg-site\card-images\wounded\angel-vestnik-rassveta.png` | `C:\MVP\rpg-site\card-images\dead\angel-vestnik-rassveta.png` |
| 14 | Хранительница имён | `angel-khranitelnitsa-imen.png` | `C:\MVP\rpg-site\card-images\angel-khranitelnitsa-imen.png` | `C:\MVP\rpg-site\card-images\wounded\angel-khranitelnitsa-imen.png` | `C:\MVP\rpg-site\card-images\dead\angel-khranitelnitsa-imen.png` |
| 15 | Пепельный виверн | `dragon-pepelnyy-vivern.png` | `C:\MVP\rpg-site\card-images\dragon-pepelnyy-vivern.png` | `C:\MVP\rpg-site\card-images\wounded\dragon-pepelnyy-vivern.png` | `C:\MVP\rpg-site\card-images\dead\dragon-pepelnyy-vivern.png` |
| 16 | Искра морока | `fairy-iskra-moroka.png` | `C:\MVP\rpg-site\card-images\fairy-iskra-moroka.png` | `C:\MVP\rpg-site\card-images\wounded\fairy-iskra-moroka.png` | `C:\MVP\rpg-site\card-images\dead\fairy-iskra-moroka.png` |
| 17 | Королева росы | `fairy-koroleva-rosy.png` | `C:\MVP\rpg-site\card-images\fairy-koroleva-rosy.png` | `C:\MVP\rpg-site\card-images\wounded\fairy-koroleva-rosy.png` | `C:\MVP\rpg-site\card-images\dead\fairy-koroleva-rosy.png` |
| 18 | Лиса семи хвостов | `kitsune-lisa-semi-khvostov.png` | `C:\MVP\rpg-site\card-images\kitsune-lisa-semi-khvostov.png` | `C:\MVP\rpg-site\card-images\wounded\kitsune-lisa-semi-khvostov.png` | `C:\MVP\rpg-site\card-images\dead\kitsune-lisa-semi-khvostov.png` |
| 19 | Тень фонаря | `kitsune-ten-fonarya.png` | `C:\MVP\rpg-site\card-images\kitsune-ten-fonarya.png` | `C:\MVP\rpg-site\card-images\wounded\kitsune-ten-fonarya.png` | `C:\MVP\rpg-site\card-images\dead\kitsune-ten-fonarya.png` |
| 20 | Базальтовый страж | `golem-bazaltovyy-strazh.png` | `C:\MVP\rpg-site\card-images\golem-bazaltovyy-strazh.png` | `C:\MVP\rpg-site\card-images\wounded\golem-bazaltovyy-strazh.png` | `C:\MVP\rpg-site\card-images\dead\golem-bazaltovyy-strazh.png` |

## 1. Алая графиня

- Раса: VAMPIRE
- Файл: `vampire-alaya-grafinya.png`

### Целый

- Куда положить: `C:\MVP\rpg-site\card-images\vampire-alaya-grafinya.png`
- Промпт:

```
Anime fantasy character card portrait, race VAMPIRE, hero Алая графиня, crimson countess in a night court, duel pose, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, healthy, intact clothes, uninjured, standing ready for battle
```

### Раненый

- Куда положить: `C:\MVP\rpg-site\card-images\wounded\vampire-alaya-grafinya.png`
- Промпт:

```
Anime fantasy character card portrait, race VAMPIRE, hero Алая графиня, crimson countess in a night court, duel pose, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, alive but badly wounded, torn clothes, cuts and blood, exhausted and battle-damaged, still standing
```

### Мёртвый

- Куда положить: `C:\MVP\rpg-site\card-images\dead\vampire-alaya-grafinya.png`
- Промпт:

```
Anime fantasy character card portrait, race VAMPIRE, hero Алая графиня, crimson countess in a night court, duel pose, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, dead, collapsed, lifeless, eyes closed, pale, torn clothes, not standing
```

## 2. Ночной цирюльник

- Раса: VAMPIRE
- Файл: `vampire-nochnoy-tsiryulnik.png`

### Целый

- Куда положить: `C:\MVP\rpg-site\card-images\vampire-nochnoy-tsiryulnik.png`
- Промпт:

```
Anime fantasy character card portrait, race VAMPIRE, hero Ночной цирюльник, pale night barber with silver razors, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, healthy, intact clothes, uninjured, standing ready for battle
```

### Раненый

- Куда положить: `C:\MVP\rpg-site\card-images\wounded\vampire-nochnoy-tsiryulnik.png`
- Промпт:

```
Anime fantasy character card portrait, race VAMPIRE, hero Ночной цирюльник, pale night barber with silver razors, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, alive but badly wounded, torn clothes, cuts and blood, exhausted and battle-damaged, still standing
```

### Мёртвый

- Куда положить: `C:\MVP\rpg-site\card-images\dead\vampire-nochnoy-tsiryulnik.png`
- Промпт:

```
Anime fantasy character card portrait, race VAMPIRE, hero Ночной цирюльник, pale night barber with silver razors, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, dead, collapsed, lifeless, eyes closed, pale, torn clothes, not standing
```

## 3. Князь углей

- Раса: DEMON
- Файл: `demon-knyaz-ugley.png`

### Целый

- Куда положить: `C:\MVP\rpg-site\card-images\demon-knyaz-ugley.png`
- Промпт:

```
Anime fantasy character card portrait, race DEMON, hero Князь углей, demon prince of coals and ash crown, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, healthy, intact clothes, uninjured, standing ready for battle
```

### Раненый

- Куда положить: `C:\MVP\rpg-site\card-images\wounded\demon-knyaz-ugley.png`
- Промпт:

```
Anime fantasy character card portrait, race DEMON, hero Князь углей, demon prince of coals and ash crown, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, alive but badly wounded, torn clothes, cuts and blood, exhausted and battle-damaged, still standing
```

### Мёртвый

- Куда положить: `C:\MVP\rpg-site\card-images\dead\demon-knyaz-ugley.png`
- Промпт:

```
Anime fantasy character card portrait, race DEMON, hero Князь углей, demon prince of coals and ash crown, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, dead, collapsed, lifeless, eyes closed, pale, torn clothes, not standing
```

## 4. Серый следопыт

- Раса: WEREWOLF
- Файл: `werewolf-seryy-sledopyt.png`

### Целый

- Куда положить: `C:\MVP\rpg-site\card-images\werewolf-seryy-sledopyt.png`
- Промпт:

```
Anime fantasy character card portrait, race WEREWOLF, hero Серый следопыт, gray wolf tracker in torn cloak, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, healthy, intact clothes, uninjured, standing ready for battle
```

### Раненый

- Куда положить: `C:\MVP\rpg-site\card-images\wounded\werewolf-seryy-sledopyt.png`
- Промпт:

```
Anime fantasy character card portrait, race WEREWOLF, hero Серый следопыт, gray wolf tracker in torn cloak, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, alive but badly wounded, torn clothes, cuts and blood, exhausted and battle-damaged, still standing
```

### Мёртвый

- Куда положить: `C:\MVP\rpg-site\card-images\dead\werewolf-seryy-sledopyt.png`
- Промпт:

```
Anime fantasy character card portrait, race WEREWOLF, hero Серый следопыт, gray wolf tracker in torn cloak, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, dead, collapsed, lifeless, eyes closed, pale, torn clothes, not standing
```

## 5. Жрица полнолуния

- Раса: WEREWOLF
- Файл: `werewolf-zhritsa-polnoluniya.png`

### Целый

- Куда положить: `C:\MVP\rpg-site\card-images\werewolf-zhritsa-polnoluniya.png`
- Промпт:

```
Anime fantasy character card portrait, race WEREWOLF, hero Жрица полнолуния, moon priestess with silver fur and ritual staff, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, healthy, intact clothes, uninjured, standing ready for battle
```

### Раненый

- Куда положить: `C:\MVP\rpg-site\card-images\wounded\werewolf-zhritsa-polnoluniya.png`
- Промпт:

```
Anime fantasy character card portrait, race WEREWOLF, hero Жрица полнолуния, moon priestess with silver fur and ritual staff, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, alive but badly wounded, torn clothes, cuts and blood, exhausted and battle-damaged, still standing
```

### Мёртвый

- Куда положить: `C:\MVP\rpg-site\card-images\dead\werewolf-zhritsa-polnoluniya.png`
- Промпт:

```
Anime fantasy character card portrait, race WEREWOLF, hero Жрица полнолуния, moon priestess with silver fur and ritual staff, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, dead, collapsed, lifeless, eyes closed, pale, torn clothes, not standing
```

## 6. Великий каган

- Раса: ORC
- Файл: `orc-velikiy-kagan.png`

### Целый

- Куда положить: `C:\MVP\rpg-site\card-images\orc-velikiy-kagan.png`
- Промпт:

```
Anime fantasy character card portrait, race ORC, hero Великий каган, orc khagan in iron and bone armor, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, healthy, intact clothes, uninjured, standing ready for battle
```

### Раненый

- Куда положить: `C:\MVP\rpg-site\card-images\wounded\orc-velikiy-kagan.png`
- Промпт:

```
Anime fantasy character card portrait, race ORC, hero Великий каган, orc khagan in iron and bone armor, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, alive but badly wounded, torn clothes, cuts and blood, exhausted and battle-damaged, still standing
```

### Мёртвый

- Куда положить: `C:\MVP\rpg-site\card-images\dead\orc-velikiy-kagan.png`
- Промпт:

```
Anime fantasy character card portrait, race ORC, hero Великий каган, orc khagan in iron and bone armor, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, dead, collapsed, lifeless, eyes closed, pale, torn clothes, not standing
```

## 7. Капитан строя

- Раса: HUMAN
- Файл: `human-kapitan-stroya.png`

### Целый

- Куда положить: `C:\MVP\rpg-site\card-images\human-kapitan-stroya.png`
- Промпт:

```
Anime fantasy character card portrait, race HUMAN, hero Капитан строя, castle captain with banner and steel, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, healthy, intact clothes, uninjured, standing ready for battle
```

### Раненый

- Куда положить: `C:\MVP\rpg-site\card-images\wounded\human-kapitan-stroya.png`
- Промпт:

```
Anime fantasy character card portrait, race HUMAN, hero Капитан строя, castle captain with banner and steel, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, alive but badly wounded, torn clothes, cuts and blood, exhausted and battle-damaged, still standing
```

### Мёртвый

- Куда положить: `C:\MVP\rpg-site\card-images\dead\human-kapitan-stroya.png`
- Промпт:

```
Anime fantasy character card portrait, race HUMAN, hero Капитан строя, castle captain with banner and steel, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, dead, collapsed, lifeless, eyes closed, pale, torn clothes, not standing
```

## 8. Сестра лазарета

- Раса: HUMAN
- Файл: `human-sestra-lazareta.png`

### Целый

- Куда положить: `C:\MVP\rpg-site\card-images\human-sestra-lazareta.png`
- Промпт:

```
Anime fantasy character card portrait, race HUMAN, hero Сестра лазарета, field medic sister with satchel and lantern, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, healthy, intact clothes, uninjured, standing ready for battle
```

### Раненый

- Куда положить: `C:\MVP\rpg-site\card-images\wounded\human-sestra-lazareta.png`
- Промпт:

```
Anime fantasy character card portrait, race HUMAN, hero Сестра лазарета, field medic sister with satchel and lantern, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, alive but badly wounded, torn clothes, cuts and blood, exhausted and battle-damaged, still standing
```

### Мёртвый

- Куда положить: `C:\MVP\rpg-site\card-images\dead\human-sestra-lazareta.png`
- Промпт:

```
Anime fantasy character card portrait, race HUMAN, hero Сестра лазарета, field medic sister with satchel and lantern, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, dead, collapsed, lifeless, eyes closed, pale, torn clothes, not standing
```

## 9. Тихая стрела

- Раса: ELF
- Файл: `elf-tihaya-strela.png`

### Целый

- Куда положить: `C:\MVP\rpg-site\card-images\elf-tihaya-strela.png`
- Промпт:

```
Anime fantasy character card portrait, race ELF, hero Тихая стрела, silent elf archer among leaves, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, healthy, intact clothes, uninjured, standing ready for battle
```

### Раненый

- Куда положить: `C:\MVP\rpg-site\card-images\wounded\elf-tihaya-strela.png`
- Промпт:

```
Anime fantasy character card portrait, race ELF, hero Тихая стрела, silent elf archer among leaves, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, alive but badly wounded, torn clothes, cuts and blood, exhausted and battle-damaged, still standing
```

### Мёртвый

- Куда положить: `C:\MVP\rpg-site\card-images\dead\elf-tihaya-strela.png`
- Промпт:

```
Anime fantasy character card portrait, race ELF, hero Тихая стрела, silent elf archer among leaves, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, dead, collapsed, lifeless, eyes closed, pale, torn clothes, not standing
```

## 10. Ткач туманов

- Раса: ELF
- Файл: `elf-tkach-tumanov.png`

### Целый

- Куда положить: `C:\MVP\rpg-site\card-images\elf-tkach-tumanov.png`
- Промпт:

```
Anime fantasy character card portrait, race ELF, hero Ткач туманов, elf mist weaver with pale veils, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, healthy, intact clothes, uninjured, standing ready for battle
```

### Раненый

- Куда положить: `C:\MVP\rpg-site\card-images\wounded\elf-tkach-tumanov.png`
- Промпт:

```
Anime fantasy character card portrait, race ELF, hero Ткач туманов, elf mist weaver with pale veils, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, alive but badly wounded, torn clothes, cuts and blood, exhausted and battle-damaged, still standing
```

### Мёртвый

- Куда положить: `C:\MVP\rpg-site\card-images\dead\elf-tkach-tumanov.png`
- Промпт:

```
Anime fantasy character card portrait, race ELF, hero Ткач туманов, elf mist weaver with pale veils, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, dead, collapsed, lifeless, eyes closed, pale, torn clothes, not standing
```

## 11. Костяной ратник

- Раса: UNDEAD
- Файл: `undead-kostyanoy-ratnik.png`

### Целый

- Куда положить: `C:\MVP\rpg-site\card-images\undead-kostyanoy-ratnik.png`
- Промпт:

```
Anime fantasy character card portrait, race UNDEAD, hero Костяной ратник, skeletal soldier with rusted shield, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, healthy, intact clothes, uninjured, standing ready for battle
```

### Раненый

- Куда положить: `C:\MVP\rpg-site\card-images\wounded\undead-kostyanoy-ratnik.png`
- Промпт:

```
Anime fantasy character card portrait, race UNDEAD, hero Костяной ратник, skeletal soldier with rusted shield, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, alive but badly wounded, torn clothes, cuts and blood, exhausted and battle-damaged, still standing
```

### Мёртвый

- Куда положить: `C:\MVP\rpg-site\card-images\dead\undead-kostyanoy-ratnik.png`
- Промпт:

```
Anime fantasy character card portrait, race UNDEAD, hero Костяной ратник, skeletal soldier with rusted shield, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, dead, collapsed, lifeless, eyes closed, pale, torn clothes, not standing
```

## 12. Некромант праха

- Раса: UNDEAD
- Файл: `undead-nekromant-prakha.png`

### Целый

- Куда положить: `C:\MVP\rpg-site\card-images\undead-nekromant-prakha.png`
- Промпт:

```
Anime fantasy character card portrait, race UNDEAD, hero Некромант праха, ash necromancer with bone staff, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, healthy, intact clothes, uninjured, standing ready for battle
```

### Раненый

- Куда положить: `C:\MVP\rpg-site\card-images\wounded\undead-nekromant-prakha.png`
- Промпт:

```
Anime fantasy character card portrait, race UNDEAD, hero Некромант праха, ash necromancer with bone staff, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, alive but badly wounded, torn clothes, cuts and blood, exhausted and battle-damaged, still standing
```

### Мёртвый

- Куда положить: `C:\MVP\rpg-site\card-images\dead\undead-nekromant-prakha.png`
- Промпт:

```
Anime fantasy character card portrait, race UNDEAD, hero Некромант праха, ash necromancer with bone staff, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, dead, collapsed, lifeless, eyes closed, pale, torn clothes, not standing
```

## 13. Вестник рассвета

- Раса: ANGEL
- Файл: `angel-vestnik-rassveta.png`

### Целый

- Куда положить: `C:\MVP\rpg-site\card-images\angel-vestnik-rassveta.png`
- Промпт:

```
Anime fantasy character card portrait, race ANGEL, hero Вестник рассвета, dawn messenger with pale wings and spear of light, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, healthy, intact clothes, uninjured, standing ready for battle
```

### Раненый

- Куда положить: `C:\MVP\rpg-site\card-images\wounded\angel-vestnik-rassveta.png`
- Промпт:

```
Anime fantasy character card portrait, race ANGEL, hero Вестник рассвета, dawn messenger with pale wings and spear of light, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, alive but badly wounded, torn clothes, cuts and blood, exhausted and battle-damaged, still standing
```

### Мёртвый

- Куда положить: `C:\MVP\rpg-site\card-images\dead\angel-vestnik-rassveta.png`
- Промпт:

```
Anime fantasy character card portrait, race ANGEL, hero Вестник рассвета, dawn messenger with pale wings and spear of light, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, dead, collapsed, lifeless, eyes closed, pale, torn clothes, not standing
```

## 14. Хранительница имён

- Раса: ANGEL
- Файл: `angel-khranitelnitsa-imen.png`

### Целый

- Куда положить: `C:\MVP\rpg-site\card-images\angel-khranitelnitsa-imen.png`
- Промпт:

```
Anime fantasy character card portrait, race ANGEL, hero Хранительница имён, temple keeper with glowing name-scrolls, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, healthy, intact clothes, uninjured, standing ready for battle
```

### Раненый

- Куда положить: `C:\MVP\rpg-site\card-images\wounded\angel-khranitelnitsa-imen.png`
- Промпт:

```
Anime fantasy character card portrait, race ANGEL, hero Хранительница имён, temple keeper with glowing name-scrolls, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, alive but badly wounded, torn clothes, cuts and blood, exhausted and battle-damaged, still standing
```

### Мёртвый

- Куда положить: `C:\MVP\rpg-site\card-images\dead\angel-khranitelnitsa-imen.png`
- Промпт:

```
Anime fantasy character card portrait, race ANGEL, hero Хранительница имён, temple keeper with glowing name-scrolls, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, dead, collapsed, lifeless, eyes closed, pale, torn clothes, not standing
```

## 15. Пепельный виверн

- Раса: DRAGON
- Файл: `dragon-pepelnyy-vivern.png`

### Целый

- Куда положить: `C:\MVP\rpg-site\card-images\dragon-pepelnyy-vivern.png`
- Промпт:

```
Anime fantasy character card portrait, race DRAGON, hero Пепельный виверн, ash wyvern rider with scorched wings, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, healthy, intact clothes, uninjured, standing ready for battle
```

### Раненый

- Куда положить: `C:\MVP\rpg-site\card-images\wounded\dragon-pepelnyy-vivern.png`
- Промпт:

```
Anime fantasy character card portrait, race DRAGON, hero Пепельный виверн, ash wyvern rider with scorched wings, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, alive but badly wounded, torn clothes, cuts and blood, exhausted and battle-damaged, still standing
```

### Мёртвый

- Куда положить: `C:\MVP\rpg-site\card-images\dead\dragon-pepelnyy-vivern.png`
- Промпт:

```
Anime fantasy character card portrait, race DRAGON, hero Пепельный виверн, ash wyvern rider with scorched wings, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, dead, collapsed, lifeless, eyes closed, pale, torn clothes, not standing
```

## 16. Искра морока

- Раса: FAIRY
- Файл: `fairy-iskra-moroka.png`

### Целый

- Куда положить: `C:\MVP\rpg-site\card-images\fairy-iskra-moroka.png`
- Промпт:

```
Anime fantasy character card portrait, race FAIRY, hero Искра морока, small fairy of illusion sparks, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, healthy, intact clothes, uninjured, standing ready for battle
```

### Раненый

- Куда положить: `C:\MVP\rpg-site\card-images\wounded\fairy-iskra-moroka.png`
- Промпт:

```
Anime fantasy character card portrait, race FAIRY, hero Искра морока, small fairy of illusion sparks, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, alive but badly wounded, torn clothes, cuts and blood, exhausted and battle-damaged, still standing
```

### Мёртвый

- Куда положить: `C:\MVP\rpg-site\card-images\dead\fairy-iskra-moroka.png`
- Промпт:

```
Anime fantasy character card portrait, race FAIRY, hero Искра морока, small fairy of illusion sparks, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, dead, collapsed, lifeless, eyes closed, pale, torn clothes, not standing
```

## 17. Королева росы

- Раса: FAIRY
- Файл: `fairy-koroleva-rosy.png`

### Целый

- Куда положить: `C:\MVP\rpg-site\card-images\fairy-koroleva-rosy.png`
- Промпт:

```
Anime fantasy character card portrait, race FAIRY, hero Королева росы, dew queen with petal crown, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, healthy, intact clothes, uninjured, standing ready for battle
```

### Раненый

- Куда положить: `C:\MVP\rpg-site\card-images\wounded\fairy-koroleva-rosy.png`
- Промпт:

```
Anime fantasy character card portrait, race FAIRY, hero Королева росы, dew queen with petal crown, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, alive but badly wounded, torn clothes, cuts and blood, exhausted and battle-damaged, still standing
```

### Мёртвый

- Куда положить: `C:\MVP\rpg-site\card-images\dead\fairy-koroleva-rosy.png`
- Промпт:

```
Anime fantasy character card portrait, race FAIRY, hero Королева росы, dew queen with petal crown, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, dead, collapsed, lifeless, eyes closed, pale, torn clothes, not standing
```

## 18. Лиса семи хвостов

- Раса: KITSUNE
- Файл: `kitsune-lisa-semi-khvostov.png`

### Целый

- Куда положить: `C:\MVP\rpg-site\card-images\kitsune-lisa-semi-khvostov.png`
- Промпт:

```
Anime fantasy character card portrait, race KITSUNE, hero Лиса семи хвостов, seven-tailed fox spirit in silk, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, healthy, intact clothes, uninjured, standing ready for battle
```

### Раненый

- Куда положить: `C:\MVP\rpg-site\card-images\wounded\kitsune-lisa-semi-khvostov.png`
- Промпт:

```
Anime fantasy character card portrait, race KITSUNE, hero Лиса семи хвостов, seven-tailed fox spirit in silk, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, alive but badly wounded, torn clothes, cuts and blood, exhausted and battle-damaged, still standing
```

### Мёртвый

- Куда положить: `C:\MVP\rpg-site\card-images\dead\kitsune-lisa-semi-khvostov.png`
- Промпт:

```
Anime fantasy character card portrait, race KITSUNE, hero Лиса семи хвостов, seven-tailed fox spirit in silk, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, dead, collapsed, lifeless, eyes closed, pale, torn clothes, not standing
```

## 19. Тень фонаря

- Раса: KITSUNE
- Файл: `kitsune-ten-fonarya.png`

### Целый

- Куда положить: `C:\MVP\rpg-site\card-images\kitsune-ten-fonarya.png`
- Промпт:

```
Anime fantasy character card portrait, race KITSUNE, hero Тень фонаря, fox shadow beside a paper lantern, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, healthy, intact clothes, uninjured, standing ready for battle
```

### Раненый

- Куда положить: `C:\MVP\rpg-site\card-images\wounded\kitsune-ten-fonarya.png`
- Промпт:

```
Anime fantasy character card portrait, race KITSUNE, hero Тень фонаря, fox shadow beside a paper lantern, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, alive but badly wounded, torn clothes, cuts and blood, exhausted and battle-damaged, still standing
```

### Мёртвый

- Куда положить: `C:\MVP\rpg-site\card-images\dead\kitsune-ten-fonarya.png`
- Промпт:

```
Anime fantasy character card portrait, race KITSUNE, hero Тень фонаря, fox shadow beside a paper lantern, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, dead, collapsed, lifeless, eyes closed, pale, torn clothes, not standing
```

## 20. Базальтовый страж

- Раса: GOLEM
- Файл: `golem-bazaltovyy-strazh.png`

### Целый

- Куда положить: `C:\MVP\rpg-site\card-images\golem-bazaltovyy-strazh.png`
- Промпт:

```
Anime fantasy character card portrait, race GOLEM, hero Базальтовый страж, basalt gate guardian with cracked stone armor, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, healthy, intact clothes, uninjured, standing ready for battle
```

### Раненый

- Куда положить: `C:\MVP\rpg-site\card-images\wounded\golem-bazaltovyy-strazh.png`
- Промпт:

```
Anime fantasy character card portrait, race GOLEM, hero Базальтовый страж, basalt gate guardian with cracked stone armor, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, alive but badly wounded, torn clothes, cuts and blood, exhausted and battle-damaged, still standing
```

### Мёртвый

- Куда положить: `C:\MVP\rpg-site\card-images\dead\golem-bazaltovyy-strazh.png`
- Промпт:

```
Anime fantasy character card portrait, race GOLEM, hero Базальтовый страж, basalt gate guardian with cracked stone armor, same face, same costume identity, dramatic lighting, detailed costume, no text, no watermark, vertical composition, dead, collapsed, lifeless, eyes closed, pale, torn clothes, not standing
```
