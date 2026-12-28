package ru.mvp.rpgsite.cards;

public final class HeroTree {

    public static final int MAX_RANK = 3;
    public static final int BLADE_SLOT = 11;
    public static final int WARD_SLOT = 12;
    public static final int WILL_SLOT = 13;

    private HeroTree() {
    }

    public static int upgradeCost(int currentRank) {
        return currentRank + 1;
    }

    public static int rankOf(PlayerHero hero, String branch) {
        return switch (branch) {
            case "WARD" -> hero.getWardRank();
            case "WILL" -> hero.getWillRank();
            default -> hero.getBladeRank();
        };
    }

    public static void setRank(PlayerHero hero, String branch, int rank) {
        switch (branch) {
            case "WARD" -> hero.setWardRank(rank);
            case "WILL" -> hero.setWillRank(rank);
            default -> hero.setBladeRank(rank);
        }
    }

    public static String branchName(String branch) {
        return switch (branch) {
            case "WARD" -> "Оберег";
            case "WILL" -> "Воля";
            default -> "Клинок";
        };
    }

    public static String nodeText(String branch, int rank) {
        if (rank <= 0) {
            return "Ещё не открыто.";
        }
        return switch (branch) {
            case "WARD" -> switch (rank) {
                case 1 -> "Открывает лечение героя: восстанавливает 4 стойкости. Стоимость: 2 манны.";
                case 2 -> "Герой получает на 2 меньше урона от ударов.";
                default -> "Лечение героя восстанавливает 7 стойкости. Стоимость: 2 манны.";
            };
            case "WILL" -> switch (rank) {
                case 1 -> "Открывает проклятие героя: удар цели слабее на 3 на 2 хода. Стоимость: 3 манны.";
                case 2 -> "Герой получает на 1 манну больше каждый свой ход.";
                default -> "Проклятие героя ослабляет удар на 5 на 3 хода. Стоимость: 3 манны.";
            };
            default -> switch (rank) {
                case 1 -> "Открывает удар героя: урон сильнее обычного. Стоимость: 2 манны.";
                case 2 -> "Все удары героя сильнее на 2.";
                default -> "Удар героя становится казнью и бьёт ещё сильнее. Стоимость: 3 манны.";
            };
        };
    }
}
