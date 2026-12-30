package ru.mvp.rpgsite.cards;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class HeroTree {

    public static final int MAX_RANK = 3;
    public static final int BLADE_SLOT = 11;
    public static final int WARD_SLOT = 12;
    public static final int WILL_SLOT = 13;
    public static final List<String> BRANCHES = List.of("BLADE", "WARD", "WILL");

    private static final Map<String, Tree> TREES = trees();

    private HeroTree() {
    }

    public record SkillSpec(String name, String skillType, String effectKind, int power, int duration, int manaCost) {
    }

    public record Passive(String text, int hitBonus, int guard, int manaBonus, int critBonus) {
    }

    public record Node(int rank, String title, String text, SkillSpec skill, Passive passive) {
    }

    public record Branch(String code, String name, Node rank1, Node rank2, Node rank3) {
        public Node node(int rank) {
            return switch (rank) {
                case 2 -> rank2;
                case 3 -> rank3;
                default -> rank1;
            };
        }

        public List<Node> nodes() {
            return List.of(rank1, rank2, rank3);
        }
    }

    public record Tree(String code, String heroName, Branch blade, Branch ward, Branch will) {
        public Branch branch(String code) {
            return switch (code) {
                case "WARD" -> ward;
                case "WILL" -> will;
                default -> blade;
            };
        }

        public List<Branch> branches() {
            return List.of(blade, ward, will);
        }
    }

    public static int upgradeCost(int currentRank) {
        return currentRank + 1;
    }

    public static int rankOf(PlayerCard card, String branch) {
        return switch (branch) {
            case "WARD" -> card.getHeroWardRank();
            case "WILL" -> card.getHeroWillRank();
            default -> card.getHeroBladeRank();
        };
    }

    public static void setRank(PlayerCard card, String branch, int rank) {
        switch (branch) {
            case "WARD" -> card.setHeroWardRank(rank);
            case "WILL" -> card.setHeroWillRank(rank);
            default -> card.setHeroBladeRank(rank);
        }
    }

    public static Tree tree(String code) {
        Tree tree = TREES.get(code);
        return tree == null ? fallback(code) : tree;
    }

    public static String branchName(String heroCode, String branch) {
        return tree(heroCode).branch(branch).name();
    }

    public static String nodeText(String heroCode, String branch, int rank) {
        if (rank <= 0) {
            return "Ещё не открыто.";
        }
        return tree(heroCode).branch(branch).node(rank).text();
    }

    public static SkillSpec activeSkill(String heroCode, String branch, int rank) {
        if (rank < 1) {
            return null;
        }
        Branch treeBranch = tree(heroCode).branch(branch);
        return rank >= 3 ? treeBranch.rank3().skill() : treeBranch.rank1().skill();
    }

    public static int slotOf(String branch) {
        return switch (branch) {
            case "WARD" -> WARD_SLOT;
            case "WILL" -> WILL_SLOT;
            default -> BLADE_SLOT;
        };
    }

    public static int hitBonus(String heroCode, int bladeRank) {
        return bladeRank >= 2 ? tree(heroCode).blade().rank2().passive().hitBonus() : 0;
    }

    public static int critBonus(String heroCode, int bladeRank) {
        return bladeRank >= 2 ? tree(heroCode).blade().rank2().passive().critBonus() : 0;
    }

    public static int guard(String heroCode, int wardRank) {
        return wardRank >= 2 ? tree(heroCode).ward().rank2().passive().guard() : 0;
    }

    public static int manaBonus(String heroCode, int willRank) {
        return willRank >= 2 ? tree(heroCode).will().rank2().passive().manaBonus() : 0;
    }

    public static String passiveText(String heroCode, String branch, int rank) {
        if (rank < 2) {
            return null;
        }
        Passive passive = tree(heroCode).branch(branch).rank2().passive();
        return passive == null ? null : passive.text();
    }

    private static Map<String, Tree> trees() {
        Map<String, Tree> trees = new LinkedHashMap<>();
        put(trees, hero("alaya-grafinya", "Алая графиня",
                "Кровь двора",
                atk("Укус короны", 4, 2),
                hit("Все удары графини сильнее на 2.", 2, 0),
                atk("Пир короны", 7, 3),
                "Алая вуаль",
                heal("Вуаль крови", 5, 2),
                ward("Графиня получает на 2 меньше урона от ударов.", 2),
                heal("Вуаль ночи", 8, 2),
                "Печать бала",
                weaken("Метка двора", 3, 2, 3),
                mana("Графиня получает на 1 манну больше каждый свой ход.", 1),
                weaken("Печать пира", 5, 3, 3)));
        put(trees, hero("nochnoy-tsiryulnik", "Ночной цирюльник",
                "Ланцет",
                atk("Надрез героя", 3, 2),
                hit("Удары цирюльника сильнее на 1 и чаще дают крит.", 1, 5),
                atk("Глубокий надрез", 5, 3),
                "Переливание",
                heal("Переливание героя", 6, 2),
                ward("Цирюльник получает на 2 меньше урона от ударов.", 2),
                heal("Полное переливание", 9, 3),
                "Жилы",
                dot("Чума жил героя", 2, 3, 3),
                mana("Цирюльник получает на 1 манну больше каждый свой ход.", 1),
                dot("Моровая жила", 3, 4, 3)));
        put(trees, hero("knyaz-ugley", "Князь углей",
                "Угли",
                atk("Удар князя", 5, 2),
                hit("Все удары князя сильнее на 3.", 3, 0),
                atk("Клеймо князя", 8, 3),
                "Пепел",
                heal("Пепельный щит", 4, 2),
                ward("Князь получает на 2 меньше урона от ударов.", 2),
                heal("Пепельный панцирь", 7, 2),
                "Преисподняя",
                weaken("Жар героя", 3, 3, 3),
                mana("Князь получает на 1 манну больше каждый свой ход.", 1),
                dot("Пепельный тлен героя", 4, 3, 4)));
        put(trees, hero("seryy-sledopyt", "Серый следопыт",
                "Охота",
                atk("Рывок следопыта", 4, 2),
                hit("Все удары следопыта сильнее на 2.", 2, 0),
                atk("Клык следопыта", 6, 3),
                "Шкура",
                heal("Зализывание ран", 4, 2),
                ward("Следопыт получает на 2 меньше урона от ударов.", 2),
                heal("Шкура вожака", 7, 2),
                "След",
                weaken("Вой следопыта", 3, 2, 3),
                mana("Следопыт получает на 1 манну больше каждый свой ход.", 1),
                weaken("Метка стаи", 5, 3, 3)));
        put(trees, hero("zhritsa-polnoluniya", "Жрица полнолуния",
                "Коготь луны",
                atk("Коготь жрицы", 3, 2),
                hit("Удары жрицы сильнее на 1 и чаще дают крит.", 1, 5),
                atk("Удар полнолуния", 5, 3),
                "Обряд стаи",
                heal("Обряд героя", 5, 2),
                ward("Жрица получает на 1 меньше урона от ударов.", 1),
                heal("Полный обряд", 8, 2),
                "Вой луны",
                weaken("Песнь героя", 3, 3, 3),
                mana("Жрица получает на 1 манну больше каждый свой ход.", 1),
                dot("Полнолунный мор героя", 3, 3, 4)));
        put(trees, hero("velikiy-kagan", "Великий каган",
                "Орда",
                atk("Удар кагана", 5, 2),
                hit("Все удары кагана сильнее на 3.", 3, 0),
                atk("Казнь героя", 8, 3),
                "Знамя орды",
                heal("Клич героя", 4, 2),
                ward("Каган получает на 2 меньше урона от ударов.", 2),
                heal("Знамя кагана", 7, 2),
                "Ярмо",
                weaken("Ярмо героя", 4, 3, 3),
                mana("Каган получает на 1 манну больше каждый свой ход.", 1),
                weaken("Ярмо кагана", 6, 4, 3)));
        put(trees, hero("kapitan-stroya", "Капитан строя",
                "Строй",
                atk("Удар капитана", 4, 2),
                hit("Все удары капитана сильнее на 2.", 2, 0),
                atk("Прорыв героя", 6, 3),
                "Перевязка строя",
                heal("Перевязка героя", 5, 2),
                ward("Капитан получает на 2 меньше урона от ударов.", 2),
                heal("Полевая перевязка", 8, 2),
                "Приказ",
                weaken("Приказ героя", 2, 2, 3),
                mana("Капитан получает на 1 манну больше каждый свой ход.", 1),
                weaken("Знамя приказа", 4, 3, 3)));
        put(trees, hero("sestra-lazareta", "Сестра лазарета",
                "Ланцет сестры",
                atk("Посох героя", 2, 2),
                hit("Удары сестры сильнее на 1.", 1, 0),
                atk("Укол героя", 4, 2),
                "Лазарет",
                heal("Малая перевязка героя", 6, 2),
                ward("Сестра получает на 2 меньше урона от ударов.", 2),
                heal("Полевой обряд героя", 9, 3),
                "Отвар",
                weaken("Отвар героя", 2, 2, 3),
                mana("Сестра получает на 1 манну больше каждый свой ход.", 1),
                weaken("Крепкий отвар", 4, 3, 3)));
        put(trees, hero("tihaya-strela", "Тихая стрела",
                "Выстрел",
                atk("Тихий выстрел героя", 4, 2),
                hit("Все удары лучницы сильнее на 2.", 2, 5),
                atk("Стрела кроны героя", 7, 3),
                "Листва",
                heal("Укрытие листвы", 4, 2),
                ward("Лучница получает на 1 меньше урона от ударов.", 1),
                heal("Покров листвы", 6, 2),
                "Яд листвы",
                weaken("Опутывание героя", 3, 2, 3),
                mana("Лучница получает на 1 манну больше каждый свой ход.", 1),
                dot("Яд листвы героя", 3, 3, 3)));
        put(trees, hero("tkach-tumanov", "Ткач туманов",
                "Игла тумана",
                atk("Игла героя", 3, 2),
                hit("Удары ткача сильнее на 1.", 1, 0),
                atk("Узел героя", 5, 3),
                "Роса кроны",
                heal("Роса героя", 6, 2),
                ward("Ткач получает на 2 меньше урона от ударов.", 2),
                heal("Роса рощи", 8, 2),
                "Пелена",
                weaken("Пелена героя", 4, 3, 3),
                mana("Ткач получает на 1 манну больше каждый свой ход.", 1),
                dot("Сон рощи героя", 3, 4, 4)));
        put(trees, hero("kostyanoy-ratnik", "Костяной ратник",
                "Кость",
                atk("Удар кости героя", 3, 2),
                hit("Все удары ратника сильнее на 1.", 1, 0),
                atk("Таран героя", 5, 3),
                "Костяной щит",
                heal("Сбор праха героя", 4, 2),
                ward("Ратник получает на 3 меньше урона от ударов.", 3),
                heal("Щит ратника", 7, 2),
                "Скрежет",
                weaken("Скрежет героя", 2, 3, 3),
                mana("Ратник получает на 1 манну больше каждый свой ход.", 1),
                weaken("Скрежет строя", 4, 4, 3)));
        put(trees, hero("nekromant-prakha", "Некромант праха",
                "Костяной шип",
                atk("Шип героя", 3, 2),
                hit("Все удары некроманта сильнее на 2.", 2, 0),
                atk("Костяная жатва", 6, 3),
                "Подъём слуги",
                heal("Подъём героя", 6, 2),
                ward("Некромант получает на 2 меньше урона от ударов.", 2),
                heal("Подъём стража", 8, 3),
                "Прах",
                weaken("Саван героя", 3, 3, 3),
                mana("Некромант получает на 1 манну больше каждый свой ход.", 1),
                dot("Прах могил героя", 4, 4, 4)));
        put(trees, hero("vestnik-rassveta", "Вестник рассвета",
                "Луч",
                atk("Луч героя", 4, 2),
                hit("Все удары вестника сильнее на 2.", 2, 0),
                atk("Удар зари героя", 6, 3),
                "Свет зари",
                heal("Благословение героя", 5, 2),
                ward("Вестник получает на 2 меньше урона от ударов.", 2),
                heal("Свет рассвета", 7, 2),
                "Ослепление",
                weaken("Ослепление героя", 3, 2, 3),
                mana("Вестник получает на 1 манну больше каждый свой ход.", 1),
                dot("Печать света героя", 3, 3, 4)));
        put(trees, hero("khranitelnitsa-imen", "Хранительница имён",
                "Кара имени",
                atk("Касание героя", 2, 2),
                hit("Удары хранительницы сильнее на 1.", 1, 0),
                atk("Кара героя", 4, 3),
                "Имя защиты",
                heal("Имя защиты героя", 7, 2),
                ward("Хранительница получает на 2 меньше урона от ударов.", 2),
                heal("Круг хранительницы героя", 10, 3),
                "Запрет",
                weaken("Запрет героя", 4, 3, 3),
                mana("Хранительница получает на 1 манну больше каждый свой ход.", 1),
                weaken("Запрет удара героя", 6, 4, 3)));
        put(trees, hero("pepelnyy-vivern", "Пепельный виверн",
                "Коготь виверна",
                atk("Коготь героя", 5, 2),
                hit("Все удары виверна сильнее на 3.", 3, 0),
                atk("Пикирование героя", 8, 3),
                "Чешуя",
                heal("Чешуя героя", 4, 2),
                ward("Виверн получает на 2 меньше урона от ударов.", 2),
                heal("Панцирь виверна", 7, 2),
                "Пламя",
                weaken("Жар виверна", 3, 3, 3),
                mana("Виверн получает на 1 манну больше каждый свой ход.", 1),
                dot("Пепельное пламя", 4, 3, 4)));
        put(trees, hero("iskra-moroka", "Искра морока",
                "Искра",
                atk("Укол искры героя", 3, 2),
                hit("Удары искры сильнее на 1 и чаще дают крит.", 1, 8),
                atk("Вспышка морока", 5, 3),
                "Пыльца",
                heal("Пыльца героя", 4, 2),
                ward("Искра получает на 1 меньше урона от ударов.", 1),
                heal("Облако пыльцы", 6, 2),
                "Морок",
                weaken("Морок героя", 3, 3, 3),
                mana("Искра получает на 1 манну больше каждый свой ход.", 1),
                dot("Сон-трава героя", 2, 3, 3)));
        put(trees, hero("koroleva-rosy", "Королева росы",
                "Шип розы",
                atk("Капля героя", 2, 2),
                hit("Удары королевы сильнее на 1.", 1, 0),
                atk("Шип героя", 4, 3),
                "Сад росы",
                heal("Сад героя", 6, 2),
                ward("Королева получает на 2 меньше урона от ударов.", 2),
                heal("Сад королевы героя", 9, 2),
                "Сон росы",
                weaken("Венец героя", 3, 3, 3),
                mana("Королева получает на 1 манну больше каждый свой ход.", 1),
                dot("Росяной мор героя", 3, 3, 4)));
        put(trees, hero("lisa-semi-khvostov", "Лиса семи хвостов",
                "Хвост-клинок",
                atk("Хвост героя", 4, 2),
                hit("Все удары лисы сильнее на 2.", 2, 5),
                atk("Седьмой хвост героя", 6, 3),
                "Личина",
                heal("Лисий обман героя", 5, 2),
                ward("Лиса получает на 2 меньше урона от ударов.", 2),
                heal("Хвосты защиты", 7, 2),
                "Наваждение",
                weaken("Наваждение героя", 4, 3, 3),
                mana("Лиса получает на 1 манну больше каждый свой ход.", 1),
                weaken("Полное наваждение", 6, 4, 3)));
        put(trees, hero("ten-fonarya", "Тень фонаря",
                "Тень",
                atk("Удар тени героя", 4, 2),
                hit("Удары тени сильнее на 2 и чаще дают крит.", 2, 5),
                atk("Прыжок героя", 7, 3),
                "Двойник",
                heal("Двойник героя", 4, 2),
                ward("Тень получает на 2 меньше урона от ударов.", 2),
                heal("Двойник фонаря", 7, 2),
                "Фитиль",
                weaken("Гаснущий фитиль", 3, 2, 3),
                mana("Тень получает на 1 манну больше каждый свой ход.", 1),
                dot("Тлеющий фитиль героя", 3, 3, 4)));
        put(trees, hero("bazaltovyy-strazh", "Базальтовый страж",
                "Камень",
                atk("Каменный удар героя", 3, 2),
                hit("Все удары стража сильнее на 2.", 2, 0),
                atk("Удар плиты героя", 6, 3),
                "Базальт",
                heal("Скол героя", 5, 2),
                ward("Страж получает на 3 меньше урона от ударов.", 3),
                heal("Врата стража", 8, 3),
                "Обвал",
                weaken("Обвал героя", 3, 3, 3),
                mana("Страж получает на 1 манну больше каждый свой ход.", 1),
                weaken("Трещина героя", 5, 4, 3)));
        return Map.copyOf(trees);
    }

    private static void put(Map<String, Tree> trees, Tree tree) {
        trees.put(tree.code(), tree);
    }

    private static Tree hero(
            String code,
            String name,
            String bladeName,
            SkillSpec blade1,
            Passive blade2,
            SkillSpec blade3,
            String wardName,
            SkillSpec ward1,
            Passive ward2,
            SkillSpec ward3,
            String willName,
            SkillSpec will1,
            Passive will2,
            SkillSpec will3
    ) {
        return new Tree(
                code,
                name,
                branch("BLADE", bladeName, blade1, blade2, blade3),
                branch("WARD", wardName, ward1, ward2, ward3),
                branch("WILL", willName, will1, will2, will3)
        );
    }

    private static Branch branch(String code, String name, SkillSpec first, Passive passive, SkillSpec third) {
        return new Branch(
                code,
                name,
                new Node(1, first.name(), skillText(first), first, null),
                new Node(2, "Ступень 2", passive.text(), first, passive),
                new Node(3, third.name(), skillText(third), third, passive)
        );
    }

    private static String skillText(SkillSpec skill) {
        return switch (skill.effectKind()) {
            case "HEAL" -> "Открывает «" + skill.name() + "»: лечит выбранного союзника на " + skill.power()
                    + " стойкости. Стоимость: " + skill.manaCost() + " манны.";
            case "DOT" -> "Открывает «" + skill.name() + "»: накладывает тлен на выбранного врага, цель теряет "
                    + skill.power() + " стойкости в начале хода, " + skill.duration() + " хода. Стоимость: "
                    + skill.manaCost() + " манны.";
            case "WEAKEN" -> "Открывает «" + skill.name() + "»: ослабляет выбранного врага, его удар слабее на "
                    + skill.power() + " на " + skill.duration() + " хода. Стоимость: " + skill.manaCost() + " манны.";
            default -> "Открывает «" + skill.name() + "»: бьёт выбранного врага сильнее обычного удара. Стоимость: "
                    + skill.manaCost() + " манны.";
        };
    }

    private static SkillSpec atk(String name, int power, int cost) {
        return new SkillSpec(name, "ATTACK", "ATTACK", power, 0, cost);
    }

    private static SkillSpec heal(String name, int power, int cost) {
        return new SkillSpec(name, "HEAL", "HEAL", power, 0, CardRules.healManaCost(power));
    }

    private static SkillSpec weaken(String name, int power, int turns, int cost) {
        return new SkillSpec(name, "CURSE", "WEAKEN", power, turns, cost);
    }

    private static SkillSpec dot(String name, int power, int turns, int cost) {
        return new SkillSpec(name, "CURSE", "DOT", power, turns, cost);
    }

    private static Passive hit(String text, int bonus, int crit) {
        return new Passive(text, bonus, 0, 0, crit);
    }

    private static Passive ward(String text, int guard) {
        return new Passive(text, 0, guard, 0, 0);
    }

    private static Passive mana(String text, int bonus) {
        return new Passive(text, 0, 0, bonus, 0);
    }

    private static Tree fallback(String code) {
        String key = code == null || code.isBlank() ? "geroy" : code;
        return hero(key, "Герой",
                "Клинок",
                atk("Удар героя", 4, 2),
                hit("Все удары героя сильнее на 2.", 2, 0),
                atk("Казнь героя", 6, 3),
                "Оберег",
                heal("Оберег героя", 4, 2),
                ward("Герой получает на 2 меньше урона от ударов.", 2),
                heal("Крепкий оберег", 7, 2),
                "Воля",
                weaken("Воля героя", 3, 2, 3),
                mana("Герой получает на 1 манну больше каждый свой ход.", 1),
                weaken("Твёрдая воля", 5, 3, 3));
    }
}
