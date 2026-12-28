package ru.mvp.rpgsite.cards;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class CardCombo {

    private CardCombo() {
    }

    public record Bonus(int strength, int intellect, int damage, int durability, int startMana) {
        public static Bonus none() {
            return new Bonus(0, 0, 0, 0, 0);
        }

        public Bonus plus(Bonus other) {
            return new Bonus(
                    strength + other.strength,
                    intellect + other.intellect,
                    damage + other.damage,
                    durability + other.durability,
                    startMana + other.startMana
            );
        }
    }

    public record Result(List<String> lines, List<Bonus> perCard) {
    }

    public static Result evaluate(List<String> raceCodes, List<String> raceNames) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        Map<String, String> names = new LinkedHashMap<>();
        for (int i = 0; i < raceCodes.size(); i++) {
            String code = raceCodes.get(i) == null ? "" : raceCodes.get(i);
            counts.put(code, counts.getOrDefault(code, 0) + 1);
            if (i < raceNames.size() && raceNames.get(i) != null) {
                names.putIfAbsent(code, raceNames.get(i));
            }
        }
        int distinct = counts.size();
        Bonus diversity = diversityBonus(distinct);
        List<String> lines = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            int count = entry.getValue();
            if (count >= 2) {
                String raceName = names.getOrDefault(entry.getKey(), entry.getKey());
                lines.add(raceName + " ×" + count + ": " + describe(raceBonus(count)));
            }
        }
        if (distinct >= 3) {
            lines.add("Смешанный строй, рас " + distinct + ": " + describe(diversity));
        }
        if (lines.isEmpty()) {
            lines.add("Расовых связок нет.");
        }
        List<Bonus> perCard = new ArrayList<>();
        for (String code : raceCodes) {
            String key = code == null ? "" : code;
            perCard.add(raceBonus(counts.getOrDefault(key, 0)).plus(diversity));
        }
        return new Result(lines, perCard);
    }

    public static Result apply(List<BattleState.Fighter> fighters) {
        List<String> codes = new ArrayList<>();
        List<String> names = new ArrayList<>();
        for (BattleState.Fighter fighter : fighters) {
            codes.add(fighter.raceCode);
            names.add(fighter.raceName);
        }
        Result result = evaluate(codes, names);
        for (int i = 0; i < fighters.size(); i++) {
            BattleState.Fighter fighter = fighters.get(i);
            Bonus bonus = result.perCard().get(i);
            fighter.strength += bonus.strength();
            fighter.intellect += bonus.intellect();
            fighter.damage += bonus.damage();
            fighter.hp += bonus.durability();
            fighter.maxHp += bonus.durability();
            fighter.mana = CardRules.gainMana(CardRules.START_MANA, bonus.startMana());
            fighter.maxMana = CardRules.MAX_MANA;
        }
        return result;
    }

    public static Bonus raceBonus(int count) {
        return switch (count) {
            case 2 -> new Bonus(0, 0, 0, 1, 0);
            case 3 -> new Bonus(0, 0, 1, 2, 0);
            case 4 -> new Bonus(1, 0, 2, 3, 0);
            case 5 -> new Bonus(2, 0, 3, 4, 1);
            default -> Bonus.none();
        };
    }

    public static Bonus diversityBonus(int distinct) {
        if (distinct >= 5) {
            return new Bonus(0, 2, 1, 0, 1);
        }
        if (distinct == 4) {
            return new Bonus(0, 1, 0, 0, 1);
        }
        if (distinct == 3) {
            return new Bonus(0, 1, 0, 0, 0);
        }
        return Bonus.none();
    }

    public static String describe(Bonus bonus) {
        List<String> parts = new ArrayList<>();
        if (bonus.strength() != 0) {
            parts.add("+" + bonus.strength() + " силы");
        }
        if (bonus.intellect() != 0) {
            parts.add("+" + bonus.intellect() + " интеллекта");
        }
        if (bonus.damage() != 0) {
            parts.add("+" + bonus.damage() + " урона");
        }
        if (bonus.durability() != 0) {
            parts.add("+" + bonus.durability() + " стойкости");
        }
        if (bonus.startMana() != 0) {
            parts.add("+" + bonus.startMana() + " стартовой манны");
        }
        return parts.isEmpty() ? "без бонуса" : String.join(", ", parts);
    }
}
