package ru.mvp.rpgsite.cards;

import java.util.List;

public final class CardCatalogData {

    private CardCatalogData() {
    }

    public record HeroSeed(
            String race,
            String code,
            String name,
            String rarity,
            String description
    ) {
        public String imageFile() {
            return race.toLowerCase() + "-" + code + ".png";
        }

        public String imagePrompt() {
            return "Anime fantasy character card portrait, race " + race
                    + ", hero " + name + ", " + description
                    + ", dramatic lighting, detailed costume, no text, no watermark, vertical composition";
        }
    }

    public static List<HeroSeed> heroes() {
        return List.of(
                hero("VAMPIRE", "alaya-grafinya", "Алая графиня", "RARE", "Графиня ночного двора, охотится на живых и держит бал даже в осаде."),
                hero("VAMPIRE", "nochnoy-baron", "Ночной барон", "RARE", "Барон старого замка, бьёт из тени и не терпит солнечного строя."),
                hero("VAMPIRE", "krovavyy-pazh", "Кровавый паж", "RARE", "Юный слуга двора, быстрый и жестокий в первой крови."),
                hero("VAMPIRE", "lunnaya-nevesta", "Лунная невеста", "RARE", "Невеста лунного обряда, лечит своих кровью павших врагов."),
                hero("VAMPIRE", "graf-teney", "Граф Теней", "EPIC", "Граф без отражения, уводит удар в чужую тень."),
                hero("VAMPIRE", "knyaginya-bala", "Княгиня Бала", "EPIC", "Хозяйка багрового бала, связывает врагов клятвой крови."),
                hero("VAMPIRE", "smotritel-sklepa", "Смотритель Склепа", "EPIC", "Хранитель фамильных склепов, поднимает павших слуг на один ход."),
                hero("VAMPIRE", "vladyka-nochi", "Владыка Ночи", "LEGENDARY", "Древний владыка ночи, чьё проклятие держит двор несколько ходов."),
                hero("DEMON", "pepelnyy-bes", "Пепельный бес", "RARE", "Мелкий бес пепла, жжёт строй короткими вспышками."),
                hero("DEMON", "rogatyy-strazh", "Рогатый страж", "RARE", "Страж врат, принимает удар на рога и отвечает силой."),
                hero("DEMON", "adskaya-gonchaya", "Адская гончая", "RARE", "Гончая преисподней, рвёт цель, которая уже ранена."),
                hero("DEMON", "adskiy-pisar", "Адский писарь", "RARE", "Писарь договоров, метит душу врага долгом боли."),
                hero("DEMON", "knyaz-ugley", "Князь углей", "EPIC", "Князь тлеющих углей, оставляет жар на несколько ходов."),
                hero("DEMON", "vedma-pekla", "Ведьма пекла", "EPIC", "Ведьма нижнего огня, лечит своих через чужой страх."),
                hero("DEMON", "palach-preispodney", "Палач преисподней", "EPIC", "Палач без лица, добивает карту с наименьшей стойкостью."),
                hero("DEMON", "vladyka-bezdny", "Владыка Бездны", "LEGENDARY", "Владыка бездны, чьё имя само становится проклятием на поле."),
                hero("WEREWOLF", "seryy-sledopyt", "Серый следопыт", "RARE", "Следопыт стаи, чует слабое место и бьёт первым."),
                hero("WEREWOLF", "ryzhaya-gonchaya", "Рыжая гончая", "RARE", "Гончая рыжей стаи, держит цель до конца хода."),
                hero("WEREWOLF", "lunnyy-dozornyy", "Лунный дозорный", "RARE", "Дозорный полной луны, защищает вожака своим телом."),
                hero("WEREWOLF", "rvanyy-kogot", "Рваный Коготь", "RARE", "Воин со рваным когтем, отвечает на каждый пропущенный удар."),
                hero("WEREWOLF", "vozhd-voya", "Вождь Воя", "EPIC", "Вождь ночного воя, поднимает урон всей стаи."),
                hero("WEREWOLF", "zhritsa-polnoluniya", "Жрица Полнолуния", "EPIC", "Жрица луны, лечит стаю и сбивает чужой ритм."),
                hero("WEREWOLF", "razorvannyy-strazh", "Разорванный страж", "EPIC", "Страж границы леса, переживает падение один раз."),
                hero("WEREWOLF", "pervyy-zver", "Первый Зверь", "LEGENDARY", "Первый зверь рода, чья ярость не спадает несколько ходов."),
                hero("ORC", "zheleznnyy-rubaka", "Железный рубака", "RARE", "Рубака передней линии, берёт грубой силой."),
                hero("ORC", "barabanshchik-ordy", "Барабанщик Орды", "RARE", "Барабанщик, поднимает своих боем в барабан."),
                hero("ORC", "kamennaya-chelust", "Каменная Челюсть", "RARE", "Воительница с каменной челюстью, держит строй."),
                hero("ORC", "pepelnyy-kopeschi", "Пепельный копейщик", "RARE", "Копейщик пепельных степей, колет через щит."),
                hero("ORC", "voevoda-kleima", "Воевода Клейма", "EPIC", "Воевода клеймёных, усиливает удар соседней карты."),
                hero("ORC", "shamanka-kosti", "Шаманка Кости", "EPIC", "Шаманка кости, лечит орду и пугает слабых духом."),
                hero("ORC", "krushitel-vorot", "Крушитель ворот", "EPIC", "Крушитель ворот, пробивает даже голема."),
                hero("ORC", "velikiy-kagan", "Великий Каган", "LEGENDARY", "Каган орды, чьё слово делает каждый удар тяжелее."),
                hero("HUMAN", "kapitan-stroya", "Капитан строя", "RARE", "Капитан городской стражи, держит ровный ряд."),
                hero("HUMAN", "klinok-traktira", "Клинок трактира", "RARE", "Наёмник трактиров, бьёт точно и без лишнего шума."),
                hero("HUMAN", "sestra-lazareta", "Сестра лазарета", "RARE", "Сестра лазарета, поднимает раненых на ноги."),
                hero("HUMAN", "luchnik-steny", "Лучник стены", "RARE", "Лучник стены, снимает цель с дальней дистанции."),
                hero("HUMAN", "marshal-zamka", "Маршал замка", "EPIC", "Маршал замка, усиливает соседних людей в строю."),
                hero("HUMAN", "inzhener-osady", "Инженер осады", "EPIC", "Инженер осады, ломает броню и строй врага."),
                hero("HUMAN", "znamenosets-korony", "Знаменосец короны", "EPIC", "Знаменосец, держит мораль и лечит ближайших союзников."),
                hero("HUMAN", "korol-bez-trona", "Король без трона", "LEGENDARY", "Изгнанный король, чья воля держит поле несколько ходов."),
                hero("ELF", "tihaya-strela", "Тихая стрела", "RARE", "Эльфийская лучница, бьёт раньше, чем её заметят."),
                hero("ELF", "listovoy-klinok", "Листовой клинок", "RARE", "Клинок рощи, режет точно по слабому месту."),
                hero("ELF", "pevets-rosy", "Певец росы", "RARE", "Певец росы, лечит союзников тихой песней."),
                hero("ELF", "dozornaya-kron", "Дозорная крон", "RARE", "Дозорная крон, видит скрытую цель."),
                hero("ELF", "knyaz-listvy", "Князь листвы", "EPIC", "Князь листвы, связывает врага корнями на несколько ходов."),
                hero("ELF", "zhritsa-istochnika", "Жрица источника", "EPIC", "Жрица источника, сильно лечит выбранного союзника."),
                hero("ELF", "tkach-tumanov", "Ткач туманов", "EPIC", "Ткач туманов, сбивает удар врага иллюзией."),
                hero("ELF", "vladyka-vechnoy-roschi", "Владыка Вечной Рощи", "LEGENDARY", "Владыка вечной рощи, чьё проклятие вянет чужую силу."),
                hero("UNDEAD", "kostyanoy-ratnik", "Костяной ратник", "RARE", "Ратник могил, держит удар лучше живых."),
                hero("UNDEAD", "mogilnyy-zvonar", "Могильный звонарь", "RARE", "Звонарь, поднимает тревогу и пугает строй."),
                hero("UNDEAD", "blednaya-plakalshchitsa", "Бледная плакальщица", "RARE", "Плакальщица, лечит нежить холодом могилы."),
                hero("UNDEAD", "tsepnyy-strazh", "Цепной страж", "RARE", "Страж на цепях, не отпускает выбранную цель."),
                hero("UNDEAD", "rytsar-sklepa", "Рыцарь склепа", "EPIC", "Рыцарь склепа, возвращается на стол один раз."),
                hero("UNDEAD", "nekromant-prakh", "Некромант Праха", "EPIC", "Некромант праха, вешает тлен на несколько ходов."),
                hero("UNDEAD", "koroleva-savana", "Королева савана", "EPIC", "Королева савана, лечит павших слуг."),
                hero("UNDEAD", "bessmertnyy-vladyka", "Бессмертный Владыка", "LEGENDARY", "Бессмертный владыка, чьё проклятие не спадает быстро."),
                hero("ANGEL", "vestnik-rassveta", "Вестник рассвета", "RARE", "Вестник рассвета, режет тьму коротким светом."),
                hero("ANGEL", "schitonosets-hrama", "Щитоносец храма", "RARE", "Щитоносец храма, закрывает союзника крылом."),
                hero("ANGEL", "pevchaya-sveta", "Певчая света", "RARE", "Певчая света, лечит раненых чистым гимном."),
                hero("ANGEL", "kope-zari", "Копьё зари", "RARE", "Копейщица зари, бьёт нежить и демонов сильнее."),
                hero("ANGEL", "arkhangel-kara", "Архангел Кары", "EPIC", "Архангел кары, судит цель и снижает её удар."),
                hero("ANGEL", "khranitelnitsa-imen", "Хранительница имён", "EPIC", "Хранительница имён, снимает проклятие и лечит."),
                hero("ANGEL", "sudya-vrat", "Судья врат", "EPIC", "Судья врат, держит поле светом несколько ходов."),
                hero("ANGEL", "pervorozhdennyy-svet", "Первородный Свет", "LEGENDARY", "Первородный свет, чьё благословение и кара сильнее любых."),
                hero("DRAGON", "mednyy-sledopyt", "Медный следопыт", "RARE", "Медный драконид, ищет слабое место в броне."),
                hero("DRAGON", "ognennyy-oruzhenosets", "Огненный оруженосец", "RARE", "Оруженосец пламени, бьёт жаром по строю."),
                hero("DRAGON", "cheshuychataya-zhritsa", "Чешуйчатая жрица", "RARE", "Жрица чешуи, лечит своих драконьей кровью."),
                hero("DRAGON", "krylatyy-dozor", "Крылатый дозор", "RARE", "Дозорный неба, бьёт цель сверху."),
                hero("DRAGON", "knyaz-plameni", "Князь пламени", "EPIC", "Князь пламени, оставляет ожог на несколько ходов."),
                hero("DRAGON", "povelitelnitsa-bur", "Повелительница бурь", "EPIC", "Повелительница бурь, сбивает вражеский удар."),
                hero("DRAGON", "strazh-kladki", "Страж кладки", "EPIC", "Страж кладки, принимает удар на чешую."),
                hero("DRAGON", "drevniy-zmey", "Древний Змей", "LEGENDARY", "Древний змей, чей огонь и проклятие сильнее обычного жара."),
                hero("FAIRY", "iskra-polyany", "Искра поляны", "RARE", "Фея искры, путает цель коротким светом."),
                hero("FAIRY", "pyltsovyy-klinok", "Пыльцовый клинок", "RARE", "Клинок пыльцы, режет и усыпляет бдительность."),
                hero("FAIRY", "lekarka-rosy", "Лекарка росы", "RARE", "Лекарка росы, лечит союзника лёгким касанием."),
                hero("FAIRY", "shepot-krylev", "Шёпот крыльев", "RARE", "Фея шёпота, уводит удар в сторону."),
                hero("FAIRY", "koroleva-piltsy", "Королева пыльцы", "EPIC", "Королева пыльцы, вешает сон на несколько ходов."),
                hero("FAIRY", "tkachikha-snov", "Ткачиха снов", "EPIC", "Ткачиха снов, сильно ослабляет выбранного врага."),
                hero("FAIRY", "khranitel-kolodtsa", "Хранитель колодца", "EPIC", "Хранитель колодца, лечит и прячет союзника."),
                hero("FAIRY", "vladyka-vechnyh-snov", "Владыка Вечных Снов", "LEGENDARY", "Владыка вечных снов, чьё проклятие держит разум несколько ходов."),
                hero("KITSUNE", "ryzhiy-lis", "Рыжий лис", "RARE", "Рыжий лис, бьёт с обманного шага."),
                hero("KITSUNE", "belaya-lisa", "Белая лиса", "RARE", "Белая лиса, лечит союзника иллюзией тепла."),
                hero("KITSUNE", "ogon-hvosta", "Огонь хвоста", "RARE", "Кицунэ с огненным хвостом, жжёт выбранную цель."),
                hero("KITSUNE", "ten-tropinki", "Тень тропинки", "RARE", "Тень тропинки, меняет цель чужого удара."),
                hero("KITSUNE", "deva-devyati-hvostov", "Дева Девяти Хвостов", "EPIC", "Дева девяти хвостов, путает поле лисьим огнём."),
                hero("KITSUNE", "zhrec-lisiego-plameni", "Жрец лисьего пламени", "EPIC", "Жрец лисьего пламени, вешает морок на несколько ходов."),
                hero("KITSUNE", "khranitelnitsa-masok", "Хранительница масок", "EPIC", "Хранительница масок, закрывает союзника чужим лицом."),
                hero("KITSUNE", "nebesnaya-lisitsa", "Небесная Лисица", "LEGENDARY", "Небесная лисица, чьи иллюзии и проклятия сильнее обычных."),
                hero("GOLEM", "glinyanyy-rabochiy", "Глиняный рабочий", "RARE", "Глиняный рабочий, держит удар и медленно отвечает."),
                hero("GOLEM", "kamennyy-strazh", "Каменный страж", "RARE", "Каменный страж ворот, стоит, пока его не разобьют."),
                hero("GOLEM", "zheleznyy-kuznets", "Железный кузнец", "RARE", "Железный кузнец, чинит союзника как броню."),
                hero("GOLEM", "runnyy-chasovoy", "Рунный часовой", "RARE", "Часовой с рунами, метит врага тяжёлой печатью."),
                hero("GOLEM", "obsidianovyy-rytsar", "Обсидиановый рыцарь", "EPIC", "Обсидиановый рыцарь, принимает удар на корпус."),
                hero("GOLEM", "zhritsa-kristallov", "Жрица кристаллов", "EPIC", "Жрица кристаллов, лечит големов светом рун."),
                hero("GOLEM", "krushitel-osady", "Крушитель осады", "EPIC", "Осадный голем, бьёт медленно, но очень тяжело."),
                hero("GOLEM", "pervyy-koloss", "Первый Колосс", "LEGENDARY", "Первый колосс, чья печать и броня держат поле несколько ходов.")
        );
    }

    private static HeroSeed hero(String race, String code, String name, String rarity, String description) {
        return new HeroSeed(race, code, name, rarity, description);
    }
}
