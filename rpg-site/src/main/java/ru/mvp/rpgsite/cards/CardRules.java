package ru.mvp.rpgsite.cards;

public final class CardRules {

    public static final int TURN_SECONDS = 120;
    public static final int DECK_SIZE = 5;
    public static final int BOARD_SIZE = 3;
    public static final int START_MANA = 3;
    public static final int TURN_MANA = 2;
    public static final int MAX_MANA = 10;
    public static final int CRIT_CHANCE = 15;
    public static final int CRIT_MANA = 3;

    private CardRules() {
    }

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

    public static String rarityLabel(String rarity) {
        return switch (rarity) {
            case "EPIC" -> "Эпическая";
            case "LEGENDARY" -> "Легендарная";
            default -> "Редкая";
        };
    }

    public static int mergeCost(int stars) {
        return switch (stars) {
            case 1, 2 -> 2;
            case 3 -> 3;
            case 4 -> 4;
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
        return switch (rarity) {
            case "EPIC" -> new int[] {1, 1, 1, 2};
            case "LEGENDARY" -> new int[] {2, 2, 3, 4};
            default -> new int[] {0, 0, 0, 0};
        };
    }

    public static int skillBasePower(String rarity, String type) {
        int bonus = switch (rarity) {
            case "EPIC" -> 1;
            case "LEGENDARY" -> 3;
            default -> 0;
        };
        return switch (type) {
            case "HEAL" -> 3 + bonus;
            case "CURSE" -> 2 + bonus;
            default -> 2 + bonus;
        };
    }

    public static int curseDuration(String rarity) {
        return switch (rarity) {
            case "EPIC" -> 3;
            case "LEGENDARY" -> 4;
            default -> 2;
        };
    }

    public static int accuracy(int intellect) {
        return Math.min(95, Math.max(55, 68 + intellect * 2));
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
        return switch (slot) {
            case 2 -> 2;
            case 3 -> 3;
            case 4 -> 4;
            case 5 -> 5;
            case 11 -> 2;
            case 12 -> 2;
            case 13 -> 3;
            default -> "HEAL".equals(skillType) ? 2 : "CURSE".equals(skillType) ? 3 : 2;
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
        String mana = " Стоимость: " + manaCost + " манны.";
        if ("HEAL".equals(skillType)) {
            return "Лечит " + power + " стойкости выбранному союзнику." + mana;
        }
        if ("CURSE".equals(skillType) && slot == 5) {
            return "Тлен: цель теряет " + power + " стойкости в начале своего хода, держится "
                    + turnsWord(durationTurns) + "." + mana;
        }
        if ("CURSE".equals(skillType)) {
            return "Ослабление: удар цели слабее на " + power + " в течение " + turnsWord(durationTurns) + "." + mana;
        }
        int[] even = damageRange(strength, intellect, damage, power, 0, 1.0);
        int[] prey = damageRange(strength, intellect, damage, power, 0, 1.25);
        int[] tough = damageRange(strength, intellect, damage, power, 0, 0.80);
        return "Урон от " + even[0] + " до " + even[1]
                + ". Против уязвимой расы от " + prey[0] + " до " + prey[1]
                + ", против стойкой от " + tough[0] + " до " + tough[1] + "." + mana;
    }

    public static String curseEffect(String kind, int power, int turnsLeft) {
        if ("DOT".equals(kind)) {
            return "Тлен: −" + power + " стойкости в начале хода · " + turnsWord(turnsLeft) + ".";
        }
        return "Ослабление: удар слабее на " + power + " · " + turnsWord(turnsLeft) + ".";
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
}
