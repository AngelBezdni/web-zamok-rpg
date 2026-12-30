package ru.mvp.rpgsite.cards;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class CardRules {

    public static final int TURN_SECONDS = 120;
    public static final int DECK_SIZE = 5;
    public static final int SPELL_DECK_SIZE = 10;
    public static final int SPELL_HAND_START = 3;
    public static final int SPELL_HAND_MAX = 5;
    public static final int BOARD_SIZE = 3;
    public static final int START_MANA = 3;
    public static final int TURN_MANA = 2;
    public static final int MAX_MANA = 10;
    public static final int CRIT_CHANCE = 15;
    public static final int CRIT_MANA = 3;
    public static final int DEFEND_BUFF_MANA = 3;
    public static final int DEFEND_PROTECT_MANA = 5;

    public record Rarity(String code, String label) {
    }

    public static final List<Rarity> RARITIES = List.of(
            new Rarity("RARE", "Редкая"),
            new Rarity("FINE", "Отличная"),
            new Rarity("SELECT", "Избранная"),
            new Rarity("ELITE", "Элитная"),
            new Rarity("EPIC", "Эпическая"),
            new Rarity("UNIQUE", "Уникальная"),
            new Rarity("MYTHIC", "Мифическая"),
            new Rarity("RELIC", "Реликтовая"),
            new Rarity("LEGENDARY", "Легендарная"),
            new Rarity("ANCIENT", "Древняя"),
            new Rarity("DIVINE", "Божественная"),
            new Rarity("ABSOLUTE", "Абсолютная")
    );

    private static final int[] DROP_WEIGHTS = {292, 180, 130, 100, 80, 60, 45, 35, 28, 22, 16, 12};

    private CardRules() {
    }

    public static List<Rarity> rarities() {
        return RARITIES;
    }

    public static boolean knownRarity(String rarity) {
        return rarityIndex(rarity) >= 0;
    }

    public static int rarityIndex(String rarity) {
        if (rarity == null) {
            return -1;
        }
        for (int i = 0; i < RARITIES.size(); i++) {
            if (RARITIES.get(i).code().equals(rarity)) {
                return i;
            }
        }
        return -1;
    }

    public static String rollRarity(Random random) {
        int roll = random.nextInt(1000);
        int acc = 0;
        for (int i = 0; i < DROP_WEIGHTS.length; i++) {
            acc += DROP_WEIGHTS[i];
            if (roll < acc) {
                return RARITIES.get(i).code();
            }
        }
        return "RARE";
    }

    public static final List<String> RACE_CODES = List.of(
            "VAMPIRE", "DEMON", "WEREWOLF", "ORC", "HUMAN", "ELF",
            "UNDEAD", "ANGEL", "DRAGON", "FAIRY", "KITSUNE", "GOLEM"
    );

    public static String raceName(String race) {
        return switch (race) {
            case "VAMPIRE" -> "Вампиры";
            case "DEMON" -> "Демоны";
            case "WEREWOLF" -> "Оборотни";
            case "ORC" -> "Орки";
            case "HUMAN" -> "Люди";
            case "ELF" -> "Эльфы";
            case "UNDEAD" -> "Нежить";
            case "ANGEL" -> "Ангелы";
            case "DRAGON" -> "Дракониды";
            case "FAIRY" -> "Феи";
            case "KITSUNE" -> "Кицунэ";
            case "GOLEM" -> "Големы";
            default -> race;
        };
    }

    public static String raceAgainst(String race) {
        return switch (race) {
            case "VAMPIRE" -> "вампиров";
            case "DEMON" -> "демонов";
            case "WEREWOLF" -> "оборотней";
            case "ORC" -> "орков";
            case "HUMAN" -> "людей";
            case "ELF" -> "эльфов";
            case "UNDEAD" -> "нежити";
            case "ANGEL" -> "ангелов";
            case "DRAGON" -> "драконидов";
            case "FAIRY" -> "фей";
            case "KITSUNE" -> "кицунэ";
            case "GOLEM" -> "големов";
            default -> raceName(race).toLowerCase();
        };
    }

    public static int raceOrder(String race) {
        int index = RACE_CODES.indexOf(race);
        return index < 0 ? RACE_CODES.size() : index;
    }

    public static String joinRaceAgainst(List<String> races) {
        if (races == null || races.isEmpty()) {
            return "";
        }
        List<String> names = new ArrayList<>();
        for (String race : races) {
            names.add(raceAgainst(race));
        }
        if (names.size() == 1) {
            return names.get(0);
        }
        if (names.size() == 2) {
            return names.get(0) + " и " + names.get(1);
        }
        return String.join(", ", names.subList(0, names.size() - 1)) + " и " + names.get(names.size() - 1);
    }

    public record CardClass(
            String code,
            String label,
            int hp,
            int mana,
            int intellect,
            int strength,
            int damage,
            int speed,
            int endurance,
            int accuracy
    ) {
    }

    public static final List<CardClass> CLASSES = List.of(
            new CardClass("TANK", "Танк", 12, 0, 0, 1, 0, 1, 4, 0),
            new CardClass("HEALER", "Хил", 0, 1, 1, 0, 0, 1, 2, 0),
            new CardClass("ARCHER", "Лучник", 0, 0, 1, 0, 0, 3, 1, 6),
            new CardClass("MAGE", "Маг", 0, 1, 2, 0, 0, 2, 1, 2),
            new CardClass("ASSASSIN", "Убийца", 0, 0, 0, 0, 1, 4, 0, 3),
            new CardClass("SUMMONER", "Призыватель", 4, 1, 1, 0, 0, 1, 2, 0),
            new CardClass("WARRIOR", "Воин", 6, 0, 0, 2, 1, 2, 2, 0)
    );

    public static List<CardClass> classes() {
        return CLASSES;
    }

    public static CardClass cardClass(String code) {
        for (CardClass item : CLASSES) {
            if (item.code().equals(code)) {
                return item;
            }
        }
        return CLASSES.get(CLASSES.size() - 1);
    }

    public static String classLabel(String code) {
        return cardClass(code).label();
    }

    public static boolean knownClass(String code) {
        return CLASSES.stream().anyMatch(item -> item.code().equals(code));
    }

    public static String classBonusText(String code) {
        CardClass item = cardClass(code);
        return "HP +" + item.hp()
                + " · манна +" + item.mana()
                + " · интеллект +" + item.intellect()
                + " · сила +" + item.strength()
                + " · урон +" + item.damage()
                + " · скорость " + item.speed()
                + " · выносливость " + item.endurance()
                + " · меткость +" + item.accuracy();
    }

    public static String rarityLabel(String rarity) {
        int index = rarityIndex(rarity);
        if (index < 0) {
            return rarity == null ? "" : rarity;
        }
        return RARITIES.get(index).label();
    }

    public static final int WIN_XP = 100;
    public static final int DUPLICATE_XP = 500;

    public static int mergeCost(int stars) {
        return switch (stars) {
            case 1, 2 -> 2;
            case 3 -> 3;
            case 4 -> 4;
            default -> -1;
        };
    }

    public static int xpToNext(int stars) {
        return switch (stars) {
            case 1 -> 1000;
            case 2 -> 3000;
            case 3 -> 9000;
            case 4 -> 27000;
            default -> -1;
        };
    }

    public static int openSkills(int stars) {
        return Math.min(5, Math.max(1, stars));
    }

    public static int winsNeeded(int stars) {
        return switch (stars) {
            case 1 -> 3;
            case 2 -> 5;
            case 3 -> 7;
            case 4 -> 9;
            default -> -1;
        };
    }

    public static String copiesWord(int copies) {
        int n = Math.abs(copies) % 100;
        int last = n % 10;
        if (n > 10 && n < 20) {
            return copies + " копий";
        }
        if (last == 1) {
            return copies + " копию";
        }
        if (last >= 2 && last <= 4) {
            return copies + " копии";
        }
        return copies + " копий";
    }

    public static String winsWord(int wins) {
        int n = Math.abs(wins) % 100;
        int last = n % 10;
        if (n > 10 && n < 20) {
            return wins + " побед";
        }
        if (last == 1) {
            return wins + " победу";
        }
        if (last >= 2 && last <= 4) {
            return wins + " победы";
        }
        return wins + " побед";
    }

    public static int skillPower(int basePower, int stars) {
        double value = basePower;
        for (int star = 1; star < stars; star++) {
            value *= 1.25;
        }
        return Math.max(1, (int) Math.round(value));
    }

    public static int cardRating(int strength, int intellect, int damage, int durability, int stars, int wins) {
        return strength * 2 + intellect * 2 + damage * 3 + durability + stars * 15 + wins * 2;
    }

    public static int[] raceStats(String race) {
        return switch (race) {
            case "VAMPIRE" -> new int[] {6, 7, 8, 14};
            case "DEMON" -> new int[] {8, 4, 9, 15};
            case "WEREWOLF" -> new int[] {7, 5, 7, 15};
            case "ORC" -> new int[] {9, 3, 8, 16};
            case "HUMAN" -> new int[] {6, 6, 6, 16};
            case "ELF" -> new int[] {4, 9, 6, 13};
            case "UNDEAD" -> new int[] {5, 5, 5, 20};
            case "ANGEL" -> new int[] {5, 8, 5, 17};
            case "DRAGON" -> new int[] {8, 6, 10, 18};
            case "FAIRY" -> new int[] {3, 8, 6, 11};
            case "KITSUNE" -> new int[] {5, 8, 6, 13};
            case "GOLEM" -> new int[] {7, 3, 5, 22};
            default -> new int[] {6, 6, 6, 16};
        };
    }

    public static int[] rarityBonus(String rarity) {
        return switch (Math.max(0, rarityIndex(rarity))) {
            case 1 -> new int[] {0, 0, 0, 1};
            case 2 -> new int[] {0, 0, 1, 1};
            case 3 -> new int[] {1, 0, 1, 1};
            case 4 -> new int[] {1, 1, 1, 2};
            case 5 -> new int[] {1, 1, 2, 2};
            case 6 -> new int[] {1, 2, 2, 3};
            case 7 -> new int[] {2, 2, 2, 3};
            case 8 -> new int[] {2, 2, 3, 4};
            case 9 -> new int[] {2, 3, 3, 4};
            case 10 -> new int[] {3, 3, 4, 5};
            case 11 -> new int[] {3, 3, 4, 6};
            default -> new int[] {0, 0, 0, 0};
        };
    }

    public static int skillBasePower(String rarity, String type) {
        int bonus = switch (Math.max(0, rarityIndex(rarity))) {
            case 3, 4 -> 1;
            case 5, 6, 7 -> 2;
            case 8, 9 -> 3;
            case 10, 11 -> 4;
            default -> 0;
        };
        return switch (type) {
            case "HEAL" -> 3 + bonus;
            case "CURSE" -> 2 + bonus;
            default -> 2 + bonus;
        };
    }

    public static int curseDuration(String rarity) {
        return switch (Math.max(0, rarityIndex(rarity))) {
            case 3, 4, 5, 6 -> 3;
            case 7, 8, 9 -> 4;
            case 10, 11 -> 5;
            default -> 2;
        };
    }

    public static String portraitState(int hp, int maxHp) {
        if (hp <= 0) {
            return "dead";
        }
        if (maxHp > 0 && hp * 2 <= maxHp) {
            return "wounded";
        }
        return "healthy";
    }

    public static int accuracy(int intellect) {
        return accuracy(intellect, 0, 0);
    }

    public static int accuracy(int intellect, int classBonus, int speed) {
        return Math.min(95, Math.max(55, 68 + intellect * 2 + classBonus + speed));
    }

    public static int missChance(int intellect, int classBonus, int speed) {
        return 100 - accuracy(intellect, classBonus, speed);
    }

    public static int endureHit(int damage, int endurance) {
        return Math.max(1, damage - Math.max(0, endurance) / 2);
    }

    public static int turnManaGain(int speed) {
        return TURN_MANA + (speed >= 3 ? 1 : 0);
    }

    public static int missChance(int intellect) {
        return 100 - accuracy(intellect);
    }

    public static int[] damageRange(
            int strength,
            int intellect,
            int damage,
            int skillPower,
            int weaken,
            double multiplier
    ) {
        double raw = (damage + strength * 0.4 + intellect * 0.3 + skillPower - weaken) * multiplier;
        int mid = Math.max(1, (int) Math.floor(raw));
        return new int[] {Math.max(1, mid - 1), mid + 1};
    }

    public static int manaCost(int slot, String skillType) {
        if ("HEAL".equals(skillType)) {
            return 3;
        }
        return switch (slot) {
            case 2 -> 2;
            case 3 -> 3;
            case 4 -> 4;
            case 5 -> 5;
            case 11 -> 2;
            case 12 -> 2;
            case 13 -> 3;
            default -> "CURSE".equals(skillType) ? 3 : 2;
        };
    }

    public static int healManaCost(int power) {
        if (power >= 8) {
            return 5;
        }
        if (power >= 5) {
            return 4;
        }
        return 3;
    }

    public static int skillManaCost(String skillType, int slot, int power, int storedCost) {
        if ("HEAL".equals(skillType)) {
            return healManaCost(power);
        }
        return storedCost > 0 ? storedCost : manaCost(slot, skillType);
    }

    public static int defendManaCost(String action) {
        if ("BUFF".equals(action)) {
            return DEFEND_BUFF_MANA;
        }
        if ("PROTECT".equals(action)) {
            return DEFEND_PROTECT_MANA;
        }
        return 0;
    }

    public static String effectKind(String skillType, int slot) {
        if ("HEAL".equals(skillType)) {
            return "HEAL";
        }
        if ("CURSE".equals(skillType)) {
            return slot == 5 ? "DOT" : "WEAKEN";
        }
        return "ATTACK";
    }

    public static String skillTypeOf(String effectKind) {
        if ("HEAL".equals(effectKind)) {
            return "HEAL";
        }
        if ("WEAKEN".equals(effectKind) || "DOT".equals(effectKind)) {
            return "CURSE";
        }
        return "ATTACK";
    }

    public static String effectLabel(String effectKind) {
        return switch (effectKind == null ? "" : effectKind) {
            case "HEAL" -> "Лечение";
            case "WEAKEN" -> "Ослабление";
            case "DOT" -> "Тлен";
            case "DAMAGE" -> "Урон заклинания";
            case "STUN" -> "Стан";
            default -> "Удар";
        };
    }

    public static String codedEffectNote(String effectKind) {
        return switch (effectKind == null ? "" : effectKind) {
            case "HEAL" -> "Лечит выбранную живую карту. Цель и формула заданы в коде.";
            case "WEAKEN" -> "Ослабляет удар цели. Механика задана в коде.";
            case "DOT" -> "Тлен снимает стойкость в начале хода цели. Механика задана в коде.";
            case "DAMAGE" -> "Заклинание бьёт выбранную карту соперника. Механика задана в коде.";
            case "STUN" -> "Стан требует отдельной правки кода.";
            default -> "Удар с меткостью, критом и расовым множителем. Формула задана в коде.";
        };
    }

    public static int gainMana(int current, int amount) {
        return Math.min(MAX_MANA, Math.max(0, current) + Math.max(0, amount));
    }

    public static String skillEffect(
            String skillType,
            int slot,
            int power,
            int durationTurns,
            int strength,
            int intellect,
            int damage
    ) {
        return skillEffect(skillType, slot, power, durationTurns, strength, intellect, damage, manaCost(slot, skillType));
    }

    public static String skillEffect(
            String skillType,
            int slot,
            int power,
            int durationTurns,
            int strength,
            int intellect,
            int damage,
            int manaCost
    ) {
        return skillEffect(skillType, effectKind(skillType, slot), power, durationTurns, strength, intellect, damage, manaCost);
    }

    public static String skillEffect(
            String skillType,
            String effectKind,
            int power,
            int durationTurns,
            int strength,
            int intellect,
            int damage,
            int manaCost
    ) {
        return skillEffect(skillType, effectKind, power, durationTurns, strength, intellect, damage, manaCost, null, null);
    }

    public static String skillEffect(
            String skillType,
            String effectKind,
            int power,
            int durationTurns,
            int strength,
            int intellect,
            int damage,
            int manaCost,
            List<String> preyRaces,
            List<String> toughRaces
    ) {
        String kind = effectKind == null || effectKind.isBlank() ? effectKind(skillType, 0) : effectKind;
        String mana = " Стоимость: " + manaCost + " манны.";
        if ("HEAL".equals(kind) || "HEAL".equals(skillType)) {
            return "Лечит выбранного союзника: восстанавливает " + power + " стойкости." + mana;
        }
        if ("DOT".equals(kind)) {
            return "Накладывает тлен на выбранного врага: цель теряет " + power
                    + " стойкости в начале своего хода, действует " + turnsWord(durationTurns) + "." + mana;
        }
        if ("WEAKEN".equals(kind) || "CURSE".equals(skillType)) {
            return "Ослабляет выбранного врага: его удар слабее на " + power
                    + " в течение " + turnsDuring(durationTurns) + "." + mana;
        }
        int[] even = damageRange(strength, intellect, damage, power, 0, 1.0);
        int[] prey = damageRange(strength, intellect, damage, power, 0, 1.25);
        int[] tough = damageRange(strength, intellect, damage, power, 0, 0.80);
        StringBuilder text = new StringBuilder();
        text.append("Бьёт выбранного врага. При попадании наносит урон от ")
                .append(even[0]).append(" до ").append(even[1]).append(".");
        if (preyRaces == null && toughRaces == null) {
            text.append(" Против уязвимой расы от ").append(prey[0]).append(" до ").append(prey[1])
                    .append(", против стойкой от ").append(tough[0]).append(" до ").append(tough[1]).append(".");
        } else {
            String preyNames = joinRaceAgainst(preyRaces);
            String toughNames = joinRaceAgainst(toughRaces);
            if (!preyNames.isBlank()) {
                text.append(" Против ").append(preyNames).append(" от ").append(prey[0]).append(" до ").append(prey[1]).append(".");
            }
            if (!toughNames.isBlank()) {
                text.append(" Против ").append(toughNames).append(" от ").append(tough[0]).append(" до ").append(tough[1]).append(".");
            }
        }
        text.append(mana);
        return text.toString();
    }

    public static String skillBrief(
            String skillType,
            int slot,
            int power,
            int durationTurns,
            int strength,
            int intellect,
            int damage
    ) {
        return skillBrief(skillType, effectKind(skillType, slot), power, durationTurns, strength, intellect, damage, manaCost(slot, skillType));
    }

    public static String skillBrief(
            String skillType,
            String effectKind,
            int power,
            int durationTurns,
            int strength,
            int intellect,
            int damage,
            int manaCost
    ) {
        String kind = effectKind == null || effectKind.isBlank() ? effectKind(skillType, 0) : effectKind;
        if ("HEAL".equals(kind) || "HEAL".equals(skillType)) {
            return "Лечит союзника на " + power + " · " + manaCost + " манны";
        }
        if ("DOT".equals(kind)) {
            return "Тлен на врага −" + power + " · " + turnsWord(durationTurns) + " · " + manaCost + " манны";
        }
        if ("WEAKEN".equals(kind) || "CURSE".equals(skillType)) {
            return "Ослабляет врага на " + power + " · " + turnsWord(durationTurns) + " · " + manaCost + " манны";
        }
        int[] even = damageRange(strength, intellect, damage, power, 0, 1.0);
        return "Бьёт врага · урон " + even[0] + "–" + even[1] + " · " + manaCost + " манны";
    }

    public static String curseEffect(String kind, int power, int turnsLeft) {
        if ("DOT".equals(kind)) {
            return "Тлен: −" + power + " стойкости в начале хода · " + turnsWord(turnsLeft) + ".";
        }
        return "Ослабление: удар слабее на " + power + " · " + turnsWord(turnsLeft) + ".";
    }

    public static String turnsDuring(int turns) {
        int n = Math.abs(turns) % 100;
        int last = n % 10;
        if (n > 10 && n < 20) {
            return turns + " ходов";
        }
        if (last == 1) {
            return turns + " хода";
        }
        return turns + " ходов";
    }

    public static String turnsWord(int turns) {
        int n = Math.abs(turns) % 100;
        int last = n % 10;
        if (n > 10 && n < 20) {
            return turns + " ходов";
        }
        if (last == 1) {
            return turns + " ход";
        }
        if (last >= 2 && last <= 4) {
            return turns + " хода";
        }
        return turns + " ходов";
    }

    public static int rollDie(java.util.Random random) {
        return random.nextInt(6) + 1;
    }

    public static boolean canProtect(String classCode) {
        return "TANK".equals(classCode) || "WARRIOR".equals(classCode) || "MAGE".equals(classCode);
    }

    public static boolean canProtect(BattleState.Fighter fighter) {
        if (fighter == null || fighter.hp <= 0) {
            return false;
        }
        if (fighter.hero && fighter.wardRank >= 1) {
            return true;
        }
        return canProtect(fighter.classCode);
    }

    public static boolean canBuff(BattleState.Fighter fighter) {
        if (fighter == null || fighter.hp <= 0) {
            return false;
        }
        if (fighter.hero) {
            return fighter.wardRank >= 1;
        }
        return true;
    }

    public static boolean frontClass(String classCode) {
        return "TANK".equals(classCode) || "WARRIOR".equals(classCode);
    }

    public static boolean reachesBackline(String classCode) {
        return "ARCHER".equals(classCode) || "MAGE".equals(classCode);
    }

    public static boolean directSpell(String spellType) {
        return "DAMAGE".equals(spellType);
    }
}
