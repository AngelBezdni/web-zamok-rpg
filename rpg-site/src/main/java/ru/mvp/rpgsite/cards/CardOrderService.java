package ru.mvp.rpgsite.cards;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mvp.rpgsite.common.BusinessException;
import ru.mvp.rpgsite.user.UserAccount;
import ru.mvp.rpgsite.user.UserAccountRepository;

@Service
public class CardOrderService {

    private static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
            .withZone(ZoneId.of("Europe/Moscow"));

    private final CardOrderRequestRepository requests;
    private final CardOrderSkillRepository orderSkills;
    private final UserAccountRepository users;
    private final CardRaceRepository races;
    private final CardAdminService cards;
    private final SpellCatalogRepository spells;
    private final CardSkillRepository skills;

    public CardOrderService(
            CardOrderRequestRepository requests,
            CardOrderSkillRepository orderSkills,
            UserAccountRepository users,
            CardRaceRepository races,
            CardAdminService cards,
            SpellCatalogRepository spells,
            CardSkillRepository skills
    ) {
        this.requests = requests;
        this.orderSkills = orderSkills;
        this.users = users;
        this.races = races;
        this.cards = cards;
        this.spells = spells;
        this.skills = skills;
    }

    @Transactional
    public CardOrderRequest submitCharacter(UserAccount user, CharacterForm form) {
        validateCharacter(form);
        CardOrderRequest request = base(user, "CHARACTER", form.name, form.code, form.rarity, form.cardLevel,
                form.description, form.actionText, form.requirements, form.damage);
        request.setRaceCode(form.raceCode);
        request.setClassCode(form.classCode);
        request.setStrength(form.strength);
        request.setIntellect(form.intellect);
        request.setDurability(form.durability);
        request.setAppearance(form.appearance.trim());
        request.setImagePrompt(characterPrompt(form));
        CardOrderRequest saved = requests.save(request);
        for (int i = 0; i < 5; i++) {
            SkillForm skill = form.skills.get(i);
            CardOrderSkill row = new CardOrderSkill();
            row.setRequestId(saved.getId());
            row.setSlot(i + 1);
            row.setName(skill.name.trim());
            row.setEffectKind(skill.effectKind);
            row.setActionText(skill.actionText.trim());
            row.setRequirements(skill.requirements.trim());
            row.setPower(skill.power);
            row.setDurationTurns(Math.max(0, skill.durationTurns));
            row.setManaCost(Math.max(1, skill.manaCost));
            orderSkills.save(row);
        }
        return saved;
    }

    @Transactional
    public CardOrderRequest submitSpell(UserAccount user, SpellForm form) {
        validateSpell(form);
        CardOrderRequest request = base(user, "SPELL", form.name, form.code, form.rarity, form.cardLevel,
                form.description, form.actionText, form.requirements, form.damage);
        request.setSpellType(form.spellType);
        request.setPower(form.damage);
        request.setDurationTurns(Math.max(0, form.durationTurns));
        request.setManaCost(Math.max(1, form.manaCost));
        request.setAppearance(form.appearance.trim());
        request.setImagePrompt(spellPrompt(form));
        return requests.save(request);
    }

    @Transactional(readOnly = true)
    public List<OrderRow> mine(Long userId) {
        return requests.findByUserIdOrderByCreatedAtDesc(userId).stream().map(this::row).toList();
    }

    @Transactional(readOnly = true)
    public List<OrderRow> all() {
        return requests.findAllByOrderByCreatedAtDesc().stream().map(this::row).toList();
    }

    @Transactional(readOnly = true)
    public OrderDetail detail(Long id) {
        CardOrderRequest request = requests.findById(id)
                .orElseThrow(() -> new BusinessException("Заявка не найдена."));
        UserAccount user = users.findById(request.getUserId()).orElse(null);
        List<SkillView> skillViews = orderSkills.findByRequestIdOrderBySlotAsc(id).stream()
                .map(skill -> new SkillView(
                        skill.getSlot(),
                        skill.getName(),
                        skill.getEffectKind(),
                        CardRules.effectLabel(skill.getEffectKind()),
                        skill.getActionText(),
                        skill.getRequirements(),
                        skill.getPower(),
                        skill.getDurationTurns(),
                        skill.getManaCost()
                ))
                .toList();
        return new OrderDetail(row(request), request, user == null ? "?" : user.getUsername(), skillViews, prompts(request, skillViews));
    }

    @Transactional
    public void updateStatus(Long id, String status, String adminNote) {
        CardOrderRequest request = requests.findById(id)
                .orElseThrow(() -> new BusinessException("Заявка не найдена."));
        if (!List.of("NEW", "IN_PROGRESS", "DONE", "REJECTED").contains(status)) {
            throw new BusinessException("Неизвестный статус заявки.");
        }
        request.setStatus(status);
        request.setAdminNote(adminNote == null ? "" : adminNote.trim());
        requests.save(request);
    }

    @Transactional
    public String implement(Long id, ImplementForm form) {
        CardOrderRequest request = requests.findById(id)
                .orElseThrow(() -> new BusinessException("Заявка не найдена."));
        if ("DONE".equals(request.getStatus()) && (request.getCatalogId() != null || request.getSpellId() != null)) {
            throw new BusinessException("Эта заявка уже внедрена в игру.");
        }
        if ("CHARACTER".equals(request.getKind())) {
            CardCatalog saved = implementCharacter(request, form);
            request.setCatalogId(saved.getId());
            request.setCode(saved.getCode());
            request.setStatus("DONE");
            requests.save(request);
            return "/admin/cards/" + saved.getId();
        }
        SpellCatalog saved = implementSpell(request, form);
        request.setSpellId(saved.getId());
        request.setCode(saved.getCode());
        request.setStatus("DONE");
        requests.save(request);
        return "/admin/cards#spell-" + saved.getId();
    }

    public CharacterForm emptyCharacter() {
        CharacterForm form = new CharacterForm();
        form.rarity = "RARE";
        form.classCode = "WARRIOR";
        form.raceCode = "HUMAN";
        form.cardLevel = 1;
        form.strength = 6;
        form.intellect = 6;
        form.damage = 6;
        form.durability = 45;
        form.skills = new ArrayList<>();
        for (int slot = 1; slot <= 5; slot++) {
            SkillForm skill = new SkillForm();
            skill.slot = slot;
            skill.effectKind = slot == 2 ? "HEAL" : slot == 3 ? "WEAKEN" : slot == 5 ? "DOT" : "ATTACK";
            skill.power = 2;
            skill.manaCost = slot + 1;
            skill.durationTurns = slot >= 3 && !"ATTACK".equals(skill.effectKind) && !"HEAL".equals(skill.effectKind) ? 2 : 0;
            form.skills.add(skill);
        }
        return form;
    }

    public SpellForm emptySpell() {
        SpellForm form = new SpellForm();
        form.rarity = "RARE";
        form.cardLevel = 1;
        form.spellType = "DAMAGE";
        form.damage = 4;
        form.manaCost = 2;
        form.durationTurns = 0;
        return form;
    }

    private CardCatalog implementCharacter(CardOrderRequest request, ImplementForm form) {
        String code = requiredCode(form.code != null && !form.code.isBlank() ? form.code : request.getCode());
        CardAdminService.CardForm card = new CardAdminService.CardForm();
        card.code = code;
        card.raceCode = request.getRaceCode();
        card.classCode = request.getClassCode();
        card.name = request.getName();
        card.description = request.getDescription();
        card.rarity = request.getRarity();
        card.strength = value(form.strength, request.getStrength(), 1);
        card.intellect = value(form.intellect, request.getIntellect(), 1);
        card.damage = value(form.damage, request.getDamage(), 1);
        card.durability = value(form.durability, request.getDurability(), 1);
        card.imagePrompt = request.getImagePrompt();
        card.active = form.active;
        card.dropEnabled = form.dropEnabled;
        card.skills = new ArrayList<>();
        for (CardOrderSkill skill : orderSkills.findByRequestIdOrderBySlotAsc(request.getId())) {
            card.skills.add(new CardAdminService.SkillForm(
                    skill.getSlot(),
                    skill.getName(),
                    CardRules.skillTypeOf(skill.getEffectKind()),
                    skill.getEffectKind(),
                    skill.getPower(),
                    skill.getDurationTurns(),
                    skill.getManaCost(),
                    skill.getActionText()
            ));
        }
        CardCatalog saved = cards.save(card, null);
        for (CardSkill skill : skills.findByCatalogIdOrderBySlotAsc(saved.getId())) {
            CardOrderSkill source = orderSkills.findByRequestIdOrderBySlotAsc(request.getId()).stream()
                    .filter(item -> item.getSlot() == skill.getSlot())
                    .findFirst()
                    .orElse(null);
            if (source != null) {
                skill.setEffectKind(source.getEffectKind());
                skill.setSkillType(CardRules.skillTypeOf(source.getEffectKind()));
                skills.save(skill);
            }
        }
        return saved;
    }

    private SpellCatalog implementSpell(CardOrderRequest request, ImplementForm form) {
        String code = requiredCode(form.code != null && !form.code.isBlank() ? form.code : request.getCode());
        spells.findByCode(code).ifPresent(existing -> {
            throw new BusinessException("Заклинание с таким кодом уже есть.");
        });
        SpellCatalog spell = new SpellCatalog();
        spell.setCode(code);
        spell.setName(request.getName());
        spell.setDescription(request.getActionText());
        spell.setSpellType(request.getSpellType());
        spell.setPower(value(form.damage, request.getPower() == null ? request.getDamage() : request.getPower(), 1));
        spell.setDurationTurns(Math.max(0, request.getDurationTurns() == null ? 0 : request.getDurationTurns()));
        spell.setManaCost(Math.max(1, request.getManaCost() == null ? 2 : request.getManaCost()));
        spell.setRarity(request.getRarity());
        spell.setActive(form.active);
        spell.setDropEnabled(form.dropEnabled);
        return spells.save(spell);
    }

    private CardOrderRequest base(
            UserAccount user,
            String kind,
            String name,
            String code,
            String rarity,
            int cardLevel,
            String description,
            String actionText,
            String requirements,
            int damage
    ) {
        CardOrderRequest request = new CardOrderRequest();
        request.setUserId(user.getId());
        request.setKind(kind);
        request.setStatus("NEW");
        request.setName(name.trim());
        request.setCode(blankToNull(code));
        request.setRarity(rarity);
        request.setCardLevel(cardLevel);
        request.setDescription(description.trim());
        request.setActionText(actionText.trim());
        request.setRequirements(requirements.trim());
        request.setDamage(damage);
        return request;
    }

    private void validateCharacter(CharacterForm form) {
        requireText(form.name, "Укажите имя персонажа.");
        requireText(form.description, "Укажите описание персонажа.");
        requireText(form.actionText, "Опишите, какое действие производит персонаж.");
        requireText(form.requirements, "Укажите требования персонажа.");
        requireText(form.appearance, "Опишите внешность для генерации карты.");
        races.findById(form.raceCode).orElseThrow(() -> new BusinessException("Выберите расу."));
        if (!CardRules.knownClass(form.classCode)) {
            throw new BusinessException("Выберите класс.");
        }
        if (!CardRules.knownRarity(form.rarity)) {
            throw new BusinessException("Выберите ранг.");
        }
        if (form.cardLevel < 1 || form.cardLevel > 5) {
            throw new BusinessException("Уровень карты от 1 до 5.");
        }
        if (form.damage < 1 || form.strength < 1 || form.intellect < 1 || form.durability < 1) {
            throw new BusinessException("Сила, интеллект, урон и стойкость должны быть больше нуля.");
        }
        if (form.code != null && !form.code.isBlank() && !form.code.trim().matches("[a-z0-9-]{3,64}")) {
            throw new BusinessException("Код карты: латиница, цифры и дефис.");
        }
        if (form.skills == null || form.skills.size() < 5) {
            throw new BusinessException("Заполните 5 навыков.");
        }
        for (SkillForm skill : form.skills) {
            requireText(skill.name, "У каждого навыка должно быть имя.");
            requireText(skill.actionText, "У каждого навыка опишите, какое действие он производит.");
            requireText(skill.requirements, "У каждого навыка укажите требования.");
            if (!knownEffect(skill.effectKind)) {
                throw new BusinessException("Выберите действие навыка.");
            }
            if (skill.power < 1 || skill.manaCost < 1) {
                throw new BusinessException("Урон или сила навыка и мана должны быть больше нуля.");
            }
        }
    }

    private void validateSpell(SpellForm form) {
        requireText(form.name, "Укажите имя заклинания.");
        requireText(form.description, "Укажите описание заклинания.");
        requireText(form.actionText, "Опишите, какое действие производит заклинание.");
        requireText(form.requirements, "Укажите требования заклинания.");
        requireText(form.appearance, "Опишите картинку для генерации.");
        if (!CardRules.knownRarity(form.rarity)) {
            throw new BusinessException("Выберите ранг.");
        }
        if (form.cardLevel < 1 || form.cardLevel > 5) {
            throw new BusinessException("Уровень от 1 до 5.");
        }
        if (!List.of("DAMAGE", "HEAL", "WEAKEN", "DOT").contains(form.spellType)) {
            throw new BusinessException("Выберите тип: урон, лечение, ослабление или проклятие.");
        }
        if (form.damage < 1 || form.manaCost < 1) {
            throw new BusinessException("Урон или сила и мана должны быть больше нуля.");
        }
        if (form.code != null && !form.code.isBlank() && !form.code.trim().matches("[a-z0-9-]{3,64}")) {
            throw new BusinessException("Код заклинания: латиница, цифры и дефис.");
        }
    }

    private String characterPrompt(CharacterForm form) {
        return "Anime fantasy character card portrait, race " + form.raceCode
                + ", hero " + form.name.trim()
                + ", " + form.appearance.trim()
                + ", standing ready for battle, playing-card composition 5:7, "
                + "designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, "
                + "large clear silhouette, high contrast, simple background, sharp edges, not blurry, not smeared, "
                + "no text, no letters, no watermark, vertical composition";
    }

    private String spellPrompt(SpellForm form) {
        return "Anime fantasy spell card art, spell " + form.name.trim()
                + ", " + form.appearance.trim()
                + ", action: " + form.actionText.trim()
                + ", playing-card composition 5:7, "
                + "designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, "
                + "large clear silhouette, one obvious action, high contrast, simple background, "
                + "sharp edges, not blurry, not smeared, no text, no letters, no watermark, vertical composition";
    }

    private List<PromptLine> prompts(CardOrderRequest request, List<SkillView> skillViews) {
        List<PromptLine> lines = new ArrayList<>();
        if ("SPELL".equals(request.getKind())) {
            String code = request.getCode() == null || request.getCode().isBlank() ? "код-заклинания" : request.getCode();
            lines.add(new PromptLine(
                    "Карта заклинания",
                    "spell-" + code + ".png",
                    "C:\\MVP\\rpg-site\\card-images\\spell-" + code + ".png",
                    request.getImagePrompt()
            ));
            return lines;
        }
        String race = request.getRaceCode() == null ? "race" : request.getRaceCode().toLowerCase(Locale.ROOT);
        String code = request.getCode() == null || request.getCode().isBlank() ? "kod-personazha" : request.getCode();
        String file = race + "-" + code + ".png";
        lines.add(new PromptLine("Портрет целый", file, "C:\\MVP\\rpg-site\\card-images\\" + file, request.getImagePrompt()));
        lines.add(new PromptLine(
                "Портрет раненый",
                file,
                "C:\\MVP\\rpg-site\\card-images\\wounded\\" + file,
                request.getImagePrompt() + ", alive but badly wounded, torn clothes, cuts and blood, exhausted and battle-damaged, still standing"
        ));
        lines.add(new PromptLine(
                "Портрет мёртвый",
                file,
                "C:\\MVP\\rpg-site\\card-images\\dead\\" + file,
                request.getImagePrompt() + ", dead, collapsed, lifeless, eyes closed, pale, torn clothes, not standing"
        ));
        for (SkillView skill : skillViews) {
            String skillFile = race + "-" + code + "-s" + skill.slot() + ".png";
            lines.add(new PromptLine(
                    "Навык " + skill.slot() + ". " + skill.name(),
                    skillFile,
                    "C:\\MVP\\rpg-site\\card-images\\skills\\" + skillFile,
                    "Anime fantasy skill card art, race " + request.getRaceCode()
                            + ", hero " + request.getName()
                            + ", skill " + skill.name()
                            + ", action: " + skill.actionText()
                            + ", the character performing the skill, playing-card composition 5:7, "
                            + "designed to stay sharp and clearly readable at real playing-card size about 63x88 mm, "
                            + "large clear silhouette, one obvious action, high contrast, simple background, "
                            + "sharp edges, not blurry, not smeared, no text, no letters, no watermark"
            ));
        }
        return lines;
    }

    private OrderRow row(CardOrderRequest request) {
        UserAccount user = users.findById(request.getUserId()).orElse(null);
        return new OrderRow(
                request.getId(),
                user == null ? "?" : user.getUsername(),
                request.getKind(),
                "CHARACTER".equals(request.getKind()) ? "Персонаж" : "Заклинание",
                request.getStatus(),
                statusLabel(request.getStatus()),
                request.getName(),
                CardRules.rarityLabel(request.getRarity()),
                request.getCardLevel(),
                request.getDamage(),
                WHEN.format(request.getCreatedAt())
        );
    }

    private String statusLabel(String status) {
        return switch (status) {
            case "IN_PROGRESS" -> "В работе";
            case "DONE" -> "Внедрена";
            case "REJECTED" -> "Отклонена";
            default -> "Новая";
        };
    }

    private String requiredCode(String code) {
        if (code == null || !code.trim().toLowerCase(Locale.ROOT).matches("[a-z0-9-]{3,64}")) {
            throw new BusinessException("Перед внедрением укажите код: латиница, цифры и дефис.");
        }
        return code.trim().toLowerCase(Locale.ROOT);
    }

    private int value(Integer formValue, Integer stored, int fallback) {
        if (formValue != null && formValue > 0) {
            return formValue;
        }
        if (stored != null && stored > 0) {
            return stored;
        }
        return fallback;
    }

    private boolean knownEffect(String kind) {
        return List.of("ATTACK", "HEAL", "WEAKEN", "DOT").contains(kind);
    }

    private void requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new BusinessException(message);
        }
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim().toLowerCase(Locale.ROOT);
    }

    public record OrderRow(
            Long id,
            String username,
            String kind,
            String kindLabel,
            String status,
            String statusLabel,
            String name,
            String rarityLabel,
            int cardLevel,
            int damage,
            String createdAt
    ) {
    }

    public record SkillView(
            int slot,
            String name,
            String effectKind,
            String effectLabel,
            String actionText,
            String requirements,
            int power,
            int durationTurns,
            int manaCost
    ) {
    }

    public record PromptLine(String title, String file, String path, String prompt) {
    }

    public record OrderDetail(
            OrderRow row,
            CardOrderRequest request,
            String username,
            List<SkillView> skills,
            List<PromptLine> prompts
    ) {
    }

    public static class CharacterForm {
        public String name = "";
        public String code = "";
        public String raceCode = "HUMAN";
        public String classCode = "WARRIOR";
        public String rarity = "RARE";
        public int cardLevel = 1;
        public String description = "";
        public String actionText = "";
        public String requirements = "";
        public String appearance = "";
        public int strength = 6;
        public int intellect = 6;
        public int damage = 6;
        public int durability = 45;
        public List<SkillForm> skills = new ArrayList<>();

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getCode() { return code; }
        public void setCode(String code) { this.code = code; }
        public String getRaceCode() { return raceCode; }
        public void setRaceCode(String raceCode) { this.raceCode = raceCode; }
        public String getClassCode() { return classCode; }
        public void setClassCode(String classCode) { this.classCode = classCode; }
        public String getRarity() { return rarity; }
        public void setRarity(String rarity) { this.rarity = rarity; }
        public int getCardLevel() { return cardLevel; }
        public void setCardLevel(int cardLevel) { this.cardLevel = cardLevel; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getActionText() { return actionText; }
        public void setActionText(String actionText) { this.actionText = actionText; }
        public String getRequirements() { return requirements; }
        public void setRequirements(String requirements) { this.requirements = requirements; }
        public String getAppearance() { return appearance; }
        public void setAppearance(String appearance) { this.appearance = appearance; }
        public int getStrength() { return strength; }
        public void setStrength(int strength) { this.strength = strength; }
        public int getIntellect() { return intellect; }
        public void setIntellect(int intellect) { this.intellect = intellect; }
        public int getDamage() { return damage; }
        public void setDamage(int damage) { this.damage = damage; }
        public int getDurability() { return durability; }
        public void setDurability(int durability) { this.durability = durability; }
        public List<SkillForm> getSkills() { return skills; }
        public void setSkills(List<SkillForm> skills) { this.skills = skills; }
    }

    public static class SkillForm {
        public int slot;
        public String name = "";
        public String effectKind = "ATTACK";
        public String actionText = "";
        public String requirements = "";
        public int power = 2;
        public int durationTurns;
        public int manaCost = 2;

        public int getSlot() { return slot; }
        public void setSlot(int slot) { this.slot = slot; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEffectKind() { return effectKind; }
        public void setEffectKind(String effectKind) { this.effectKind = effectKind; }
        public String getActionText() { return actionText; }
        public void setActionText(String actionText) { this.actionText = actionText; }
        public String getRequirements() { return requirements; }
        public void setRequirements(String requirements) { this.requirements = requirements; }
        public int getPower() { return power; }
        public void setPower(int power) { this.power = power; }
        public int getDurationTurns() { return durationTurns; }
        public void setDurationTurns(int durationTurns) { this.durationTurns = durationTurns; }
        public int getManaCost() { return manaCost; }
        public void setManaCost(int manaCost) { this.manaCost = manaCost; }
    }

    public static class SpellForm {
        public String name = "";
        public String code = "";
        public String rarity = "RARE";
        public int cardLevel = 1;
        public String spellType = "DAMAGE";
        public String description = "";
        public String actionText = "";
        public String requirements = "";
        public String appearance = "";
        public int damage = 4;
        public int durationTurns;
        public int manaCost = 2;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getCode() { return code; }
        public void setCode(String code) { this.code = code; }
        public String getRarity() { return rarity; }
        public void setRarity(String rarity) { this.rarity = rarity; }
        public int getCardLevel() { return cardLevel; }
        public void setCardLevel(int cardLevel) { this.cardLevel = cardLevel; }
        public String getSpellType() { return spellType; }
        public void setSpellType(String spellType) { this.spellType = spellType; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getActionText() { return actionText; }
        public void setActionText(String actionText) { this.actionText = actionText; }
        public String getRequirements() { return requirements; }
        public void setRequirements(String requirements) { this.requirements = requirements; }
        public String getAppearance() { return appearance; }
        public void setAppearance(String appearance) { this.appearance = appearance; }
        public int getDamage() { return damage; }
        public void setDamage(int damage) { this.damage = damage; }
        public int getDurationTurns() { return durationTurns; }
        public void setDurationTurns(int durationTurns) { this.durationTurns = durationTurns; }
        public int getManaCost() { return manaCost; }
        public void setManaCost(int manaCost) { this.manaCost = manaCost; }
    }

    public static class ImplementForm {
        public String code = "";
        public Integer strength;
        public Integer intellect;
        public Integer damage;
        public Integer durability;
        public boolean active = true;
        public boolean dropEnabled;

        public String getCode() { return code; }
        public void setCode(String code) { this.code = code; }
        public Integer getStrength() { return strength; }
        public void setStrength(Integer strength) { this.strength = strength; }
        public Integer getIntellect() { return intellect; }
        public void setIntellect(Integer intellect) { this.intellect = intellect; }
        public Integer getDamage() { return damage; }
        public void setDamage(Integer damage) { this.damage = damage; }
        public Integer getDurability() { return durability; }
        public void setDurability(Integer durability) { this.durability = durability; }
        public boolean isActive() { return active; }
        public void setActive(boolean active) { this.active = active; }
        public boolean isDropEnabled() { return dropEnabled; }
        public void setDropEnabled(boolean dropEnabled) { this.dropEnabled = dropEnabled; }
    }
}
