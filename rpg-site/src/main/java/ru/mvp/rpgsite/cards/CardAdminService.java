package ru.mvp.rpgsite.cards;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.mvp.rpgsite.common.BusinessException;

@Service
public class CardAdminService {

    private final CardCatalogRepository catalog;
    private final CardSkillRepository skills;
    private final CardRaceRepository races;
    private final SpellCatalogRepository spells;
    private final CardImageStorage images;

    public CardAdminService(
            CardCatalogRepository catalog,
            CardSkillRepository skills,
            CardRaceRepository races,
            SpellCatalogRepository spells,
            CardImageStorage images
    ) {
        this.catalog = catalog;
        this.skills = skills;
        this.races = races;
        this.spells = spells;
        this.images = images;
    }

    @Transactional(readOnly = true)
    public List<CardCatalog> allCards() {
        return catalog.findAllByOrderByRaceCodeAscNameAsc();
    }

    @Transactional(readOnly = true)
    public List<AdminCardRow> table() {
        List<AdminCardRow> rows = new ArrayList<>();
        for (CardCatalog card : allCards()) {
            List<AdminSkillRow> skillRows = new ArrayList<>();
            for (CardSkill skill : skills.findByCatalogIdOrderBySlotAsc(card.getId())) {
                String kind = skill.getEffectKind() == null || skill.getEffectKind().isBlank()
                        ? CardRules.effectKind(skill.getSkillType(), skill.getSlot())
                        : skill.getEffectKind();
                skillRows.add(new AdminSkillRow(
                        skill.getSlot(),
                        skill.getName(),
                        skill.getSkillType(),
                        kind,
                        CardRules.effectLabel(kind),
                        CardRules.codedEffectNote(kind),
                        skill.getPower(),
                        skill.getDurationTurns(),
                        CardRules.skillManaCost(skill.getSkillType(), skill.getSlot(), skill.getPower(), skill.getManaCost()),
                        skill.getDescription()
                ));
            }
            String imageUrl = images.displayUrl(card.getImageFile());
            rows.add(new AdminCardRow(
                    card.getId(),
                    card.getCode(),
                    card.getRaceCode(),
                    CardRules.raceName(card.getRaceCode()),
                    card.getClassCode(),
                    CardRules.classLabel(card.getClassCode()),
                    CardRules.classBonusText(card.getClassCode()),
                    card.getName(),
                    card.getDescription(),
                    card.getRarity(),
                    CardRules.rarityLabel(card.getRarity()),
                    card.getStrength(),
                    card.getIntellect(),
                    card.getDamage(),
                    card.getDurability(),
                    CardRules.accuracy(
                            card.getIntellect() + CardRules.cardClass(card.getClassCode()).intellect(),
                            CardRules.cardClass(card.getClassCode()).accuracy(),
                            CardRules.cardClass(card.getClassCode()).speed()
                    ),
                    CardRules.missChance(
                            card.getIntellect() + CardRules.cardClass(card.getClassCode()).intellect(),
                            CardRules.cardClass(card.getClassCode()).accuracy(),
                            CardRules.cardClass(card.getClassCode()).speed()
                    ),
                    card.isDropEnabled(),
                    card.isActive(),
                    card.getImageFile(),
                    imageUrl,
                    card.getImagePrompt(),
                    skillRows
            ));
        }
        return rows;
    }

    @Transactional(readOnly = true)
    public List<AdminSpellRow> spellTable() {
        List<AdminSpellRow> rows = new ArrayList<>();
        for (SpellCatalog spell : spells.findAllByOrderByManaCostAscNameAsc()) {
            String imageUrl = images.displayUrl(spell.getImageFile());
            rows.add(new AdminSpellRow(
                    spell.getId(),
                    spell.getCode(),
                    spell.getName(),
                    spell.getDescription(),
                    spell.getSpellType(),
                    CardRules.effectLabel(spell.getSpellType()),
                    CardRules.codedEffectNote(spell.getSpellType()),
                    spell.getPower(),
                    spell.getDurationTurns(),
                    "HEAL".equals(spell.getSpellType()) ? CardRules.healManaCost(spell.getPower()) : spell.getManaCost(),
                    spell.getRarity(),
                    CardRules.rarityLabel(spell.getRarity()),
                    spell.isDropEnabled(),
                    spell.isActive(),
                    spell.getImageFile(),
                    imageUrl
            ));
        }
        return rows;
    }

    @Transactional(readOnly = true)
    public List<CardRace> races() {
        return races.findAllByOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public CardForm form(Long id) {
        if (id == null) {
            CardForm form = new CardForm();
            form.rarity = "RARE";
            form.classCode = "WARRIOR";
            form.dropEnabled = false;
            form.active = true;
            form.skills = defaultSkills("RARE");
            return form;
        }
        CardCatalog card = catalog.findById(id)
                .orElseThrow(() -> new BusinessException("Карта не найдена."));
        CardForm form = new CardForm();
        form.id = card.getId();
        form.code = card.getCode();
        form.raceCode = card.getRaceCode();
        form.classCode = card.getClassCode();
        form.name = card.getName();
        form.description = card.getDescription();
        form.rarity = card.getRarity();
        form.strength = card.getStrength();
        form.intellect = card.getIntellect();
        form.damage = card.getDamage();
        form.durability = card.getDurability();
        form.dropEnabled = card.isDropEnabled();
        form.active = card.isActive();
        form.imageFile = card.getImageFile();
        form.imagePrompt = card.getImagePrompt();
        form.skills = new ArrayList<>();
        for (CardSkill skill : skills.findByCatalogIdOrderBySlotAsc(card.getId())) {
            form.skills.add(new SkillForm(skill.getSlot(), skill.getName(), skill.getSkillType(),
                    skill.getEffectKind(), skill.getPower(), skill.getDurationTurns(),
                    CardRules.skillManaCost(skill.getSkillType(), skill.getSlot(), skill.getPower(), skill.getManaCost()),
                    skill.getDescription()));
        }
        while (form.skills.size() < 5) {
            int slot = form.skills.size() + 1;
            form.skills.add(new SkillForm(slot, "", "ATTACK", "ATTACK", 2, 0, CardRules.manaCost(slot, "ATTACK"), ""));
        }
        return form;
    }

    @Transactional
    public CardCatalog save(CardForm form, MultipartFile image) {
        validate(form);
        CardCatalog card = form.id == null ? new CardCatalog() : catalog.findById(form.id)
                .orElseThrow(() -> new BusinessException("Карта не найдена."));
        String code = form.code.trim().toLowerCase(Locale.ROOT);
        catalog.findByCode(code).ifPresent(existing -> {
            if (form.id == null || !existing.getId().equals(form.id)) {
                throw new BusinessException("Карта с таким кодом уже есть.");
            }
        });
        card.setCode(code);
        card.setRaceCode(form.raceCode);
        card.setClassCode(CardRules.knownClass(form.classCode) ? form.classCode : "WARRIOR");
        card.setName(form.name.trim());
        card.setDescription(form.description.trim());
        card.setRarity(form.rarity);
        card.setStrength(form.strength);
        card.setIntellect(form.intellect);
        card.setDamage(form.damage);
        card.setDurability(form.durability);
        card.setDropEnabled(form.dropEnabled);
        card.setActive(form.active);
        card.setImagePrompt(form.imagePrompt.trim());
        String filename = images.expectedName(form.raceCode, code);
        if (image != null && !image.isEmpty()) {
            images.save(filename, image);
            card.setImageFile(filename);
        } else if (images.exists(filename)) {
            card.setImageFile(filename);
        }
        CardCatalog saved = catalog.save(card);
        List<CardSkill> existing = skills.findByCatalogIdOrderBySlotAsc(saved.getId());
        skills.deleteByCatalogId(saved.getId());
        skills.flush();
        for (int i = 0; i < 5; i++) {
            int slot = i + 1;
            SkillForm skillForm = form.skills.get(i);
            CardSkill previous = existing.stream().filter(skill -> skill.getSlot() == slot).findFirst().orElse(null);
            String kind;
            String type;
            if (previous == null) {
                kind = knownEffect(skillForm.effectKind)
                        ? skillForm.effectKind
                        : CardRules.effectKind(skillForm.skillType, slot);
                type = CardRules.skillTypeOf(kind);
            } else {
                type = previous.getSkillType();
                kind = previous.getEffectKind() == null ? CardRules.effectKind(type, slot) : previous.getEffectKind();
            }
            CardSkill skill = new CardSkill();
            skill.setCatalogId(saved.getId());
            skill.setSlot(slot);
            skill.setName(skillForm.name.trim());
            skill.setSkillType(type);
            skill.setEffectKind(kind);
            skill.setPower(skillForm.power);
            skill.setDurationTurns(Math.max(0, skillForm.durationTurns));
            skill.setManaCost(Math.max(1, skillForm.manaCost));
            skill.setDescription(skillForm.description.trim());
            skills.save(skill);
        }
        return saved;
    }

    @Transactional
    public void saveRow(CardRowForm form, MultipartFile image) {
        if (form.id == null) {
            throw new BusinessException("Карта не найдена.");
        }
        CardForm cardForm = form(form.id);
        cardForm.raceCode = form.raceCode;
        cardForm.classCode = form.classCode;
        cardForm.name = form.name;
        cardForm.description = form.description;
        cardForm.rarity = form.rarity;
        cardForm.strength = form.strength;
        cardForm.intellect = form.intellect;
        cardForm.damage = form.damage;
        cardForm.durability = form.durability;
        cardForm.dropEnabled = form.dropEnabled;
        cardForm.active = form.active;
        cardForm.imagePrompt = form.imagePrompt == null || form.imagePrompt.isBlank()
                ? cardForm.imagePrompt
                : form.imagePrompt;
        if (form.skills != null && form.skills.size() >= 5) {
            for (int i = 0; i < 5; i++) {
                SkillForm incoming = form.skills.get(i);
                SkillForm current = cardForm.skills.get(i);
                current.name = incoming.name;
                current.power = incoming.power;
                current.durationTurns = incoming.durationTurns;
                current.manaCost = incoming.manaCost;
                current.description = incoming.description;
            }
        }
        save(cardForm, image);
    }

    @Transactional
    public void saveSpell(SpellRowForm form, MultipartFile image) {
        SpellCatalog spell = spells.findById(form.id)
                .orElseThrow(() -> new BusinessException("Заклинание не найдено."));
        if (form.name == null || form.name.isBlank()) {
            throw new BusinessException("Укажите имя заклинания.");
        }
        if (form.description == null || form.description.isBlank()) {
            throw new BusinessException("Укажите описание заклинания.");
        }
        if (!CardRules.knownRarity(form.rarity)) {
            throw new BusinessException("Выберите редкость из 12 рангов.");
        }
        if (form.power < 1 || form.manaCost < 1) {
            throw new BusinessException("Сила и мана заклинания должны быть больше нуля.");
        }
        spell.setName(form.name.trim());
        spell.setDescription(form.description.trim());
        spell.setPower(form.power);
        spell.setDurationTurns(Math.max(0, form.durationTurns));
        spell.setManaCost(form.manaCost);
        spell.setRarity(form.rarity);
        spell.setDropEnabled(form.dropEnabled);
        spell.setActive(form.active);
        String filename = images.expectedSpellName(spell.getCode());
        if (image != null && !image.isEmpty()) {
            images.save(filename, image);
            spell.setImageFile(filename);
        } else if (images.exists(filename)) {
            spell.setImageFile(filename);
        }
        spells.save(spell);
    }

    @Transactional
    public int syncImages() {
        int attached = 0;
        for (CardCatalog card : catalog.findAll()) {
            String filename = images.expectedName(card.getRaceCode(), card.getCode());
            if (images.exists(filename)) {
                card.setImageFile(filename);
                catalog.save(card);
                attached++;
            }
        }
        for (SpellCatalog spell : spells.findAll()) {
            String filename = images.expectedSpellName(spell.getCode());
            if (images.exists(filename)) {
                spell.setImageFile(filename);
                spells.save(spell);
                attached++;
            }
        }
        return attached;
    }

    private boolean knownEffect(String kind) {
        return "ATTACK".equals(kind) || "HEAL".equals(kind) || "WEAKEN".equals(kind) || "DOT".equals(kind);
    }

    private void validate(CardForm form) {
        if (form.code == null || !form.code.matches("[a-z0-9-]{3,64}")) {
            throw new BusinessException("Код карты: латиница, цифры и дефис, от 3 символов.");
        }
        races.findById(form.raceCode).orElseThrow(() -> new BusinessException("Раса не найдена."));
        if (!CardRules.knownClass(form.classCode)) {
            throw new BusinessException("Выберите класс карты.");
        }
        if (form.name == null || form.name.isBlank()) {
            throw new BusinessException("Укажите имя героя.");
        }
        if (form.description == null || form.description.isBlank()) {
            throw new BusinessException("Укажите описание героя.");
        }
        if (!CardRules.knownRarity(form.rarity)) {
            throw new BusinessException("Выберите редкость из 12 рангов.");
        }
        if (form.imagePrompt == null || form.imagePrompt.isBlank()) {
            throw new BusinessException("Укажите промпт для генерации изображения.");
        }
        if (form.skills == null || form.skills.size() < 5) {
            throw new BusinessException("Заполните 5 навыков.");
        }
        for (SkillForm skill : form.skills) {
            if (skill.name == null || skill.name.isBlank() || skill.description == null || skill.description.isBlank()) {
                throw new BusinessException("У каждого навыка должны быть имя и описание.");
            }
            if (skill.power < 1) {
                throw new BusinessException("Сила навыка должна быть больше нуля.");
            }
        }
    }

    private List<SkillForm> defaultSkills(String rarity) {
        int curse = CardRules.curseDuration(rarity);
        int[] stats = CardRules.raceStats("HUMAN");
        return List.of(
                new SkillForm(1, "Удар", "ATTACK", "ATTACK", CardRules.skillBasePower(rarity, "ATTACK"), 0,
                        CardRules.manaCost(1, "ATTACK"),
                        CardRules.skillEffect("ATTACK", 1, CardRules.skillBasePower(rarity, "ATTACK"), 0, stats[0], stats[1], stats[2])),
                new SkillForm(2, "Исцеление", "HEAL", "HEAL", CardRules.skillBasePower(rarity, "HEAL"), 0,
                        CardRules.manaCost(2, "HEAL"),
                        CardRules.skillEffect("HEAL", 2, CardRules.skillBasePower(rarity, "HEAL"), 0, stats[0], stats[1], stats[2])),
                new SkillForm(3, "Ослабление", "CURSE", "WEAKEN", CardRules.skillBasePower(rarity, "CURSE"), curse,
                        CardRules.manaCost(3, "CURSE"),
                        CardRules.skillEffect("CURSE", 3, CardRules.skillBasePower(rarity, "CURSE"), curse, stats[0], stats[1], stats[2])),
                new SkillForm(4, "Расовый приём", "ATTACK", "ATTACK", CardRules.skillBasePower(rarity, "ATTACK") + 1, 0,
                        CardRules.manaCost(4, "ATTACK"),
                        CardRules.skillEffect("ATTACK", 4, CardRules.skillBasePower(rarity, "ATTACK") + 1, 0, stats[0], stats[1], stats[2])),
                new SkillForm(5, "Печать мира", "CURSE", "DOT", CardRules.skillBasePower(rarity, "CURSE") + 1, curse,
                        CardRules.manaCost(5, "CURSE"),
                        CardRules.skillEffect("CURSE", 5, CardRules.skillBasePower(rarity, "CURSE") + 1, curse, stats[0], stats[1], stats[2]))
        );
    }

    public record AdminCardRow(
            Long id,
            String code,
            String raceCode,
            String raceName,
            String classCode,
            String className,
            String classBonus,
            String name,
            String description,
            String rarity,
            String rarityLabel,
            int strength,
            int intellect,
            int damage,
            int durability,
            int accuracy,
            int missChance,
            boolean dropEnabled,
            boolean active,
            String imageFile,
            String imageUrl,
            String imagePrompt,
            List<AdminSkillRow> skills
    ) {
    }

    public record AdminSkillRow(
            int slot,
            String name,
            String skillType,
            String effectKind,
            String effectLabel,
            String effectNote,
            int power,
            int durationTurns,
            int manaCost,
            String description
    ) {
    }

    public record AdminSpellRow(
            Long id,
            String code,
            String name,
            String description,
            String spellType,
            String effectLabel,
            String effectNote,
            int power,
            int durationTurns,
            int manaCost,
            String rarity,
            String rarityLabel,
            boolean dropEnabled,
            boolean active,
            String imageFile,
            String imageUrl
    ) {
    }

    public static class CardForm {
        public Long id;
        public String code = "";
        public String raceCode = "HUMAN";
        public String classCode = "WARRIOR";
        public String name = "";
        public String description = "";
        public String rarity = "RARE";
        public int strength = 6;
        public int intellect = 6;
        public int damage = 6;
        public int durability = 16;
        public boolean dropEnabled;
        public boolean active;
        public String imageFile;
        public String imagePrompt = "";
        public List<SkillForm> skills = new ArrayList<>();

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getCode() { return code; }
        public void setCode(String code) { this.code = code; }
        public String getRaceCode() { return raceCode; }
        public void setRaceCode(String raceCode) { this.raceCode = raceCode; }
        public String getClassCode() { return classCode; }
        public void setClassCode(String classCode) { this.classCode = classCode; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getRarity() { return rarity; }
        public void setRarity(String rarity) { this.rarity = rarity; }
        public int getStrength() { return strength; }
        public void setStrength(int strength) { this.strength = strength; }
        public int getIntellect() { return intellect; }
        public void setIntellect(int intellect) { this.intellect = intellect; }
        public int getDamage() { return damage; }
        public void setDamage(int damage) { this.damage = damage; }
        public int getDurability() { return durability; }
        public void setDurability(int durability) { this.durability = durability; }
        public boolean isDropEnabled() { return dropEnabled; }
        public void setDropEnabled(boolean dropEnabled) { this.dropEnabled = dropEnabled; }
        public boolean isActive() { return active; }
        public void setActive(boolean active) { this.active = active; }
        public String getImageFile() { return imageFile; }
        public void setImageFile(String imageFile) { this.imageFile = imageFile; }
        public String getImagePrompt() { return imagePrompt; }
        public void setImagePrompt(String imagePrompt) { this.imagePrompt = imagePrompt; }
        public List<SkillForm> getSkills() { return skills; }
        public void setSkills(List<SkillForm> skills) { this.skills = skills; }
    }

    public static class CardRowForm {
        public Long id;
        public String raceCode;
        public String classCode;
        public String name;
        public String description;
        public String rarity;
        public int strength;
        public int intellect;
        public int damage;
        public int durability;
        public boolean dropEnabled;
        public boolean active;
        public String imagePrompt;
        public List<SkillForm> skills = new ArrayList<>();

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getRaceCode() { return raceCode; }
        public void setRaceCode(String raceCode) { this.raceCode = raceCode; }
        public String getClassCode() { return classCode; }
        public void setClassCode(String classCode) { this.classCode = classCode; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getRarity() { return rarity; }
        public void setRarity(String rarity) { this.rarity = rarity; }
        public int getStrength() { return strength; }
        public void setStrength(int strength) { this.strength = strength; }
        public int getIntellect() { return intellect; }
        public void setIntellect(int intellect) { this.intellect = intellect; }
        public int getDamage() { return damage; }
        public void setDamage(int damage) { this.damage = damage; }
        public int getDurability() { return durability; }
        public void setDurability(int durability) { this.durability = durability; }
        public boolean isDropEnabled() { return dropEnabled; }
        public void setDropEnabled(boolean dropEnabled) { this.dropEnabled = dropEnabled; }
        public boolean isActive() { return active; }
        public void setActive(boolean active) { this.active = active; }
        public String getImagePrompt() { return imagePrompt; }
        public void setImagePrompt(String imagePrompt) { this.imagePrompt = imagePrompt; }
        public List<SkillForm> getSkills() { return skills; }
        public void setSkills(List<SkillForm> skills) { this.skills = skills; }
    }

    public static class SpellRowForm {
        public Long id;
        public String name;
        public String description;
        public int power;
        public int durationTurns;
        public int manaCost;
        public String rarity;
        public boolean dropEnabled;
        public boolean active;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public int getPower() { return power; }
        public void setPower(int power) { this.power = power; }
        public int getDurationTurns() { return durationTurns; }
        public void setDurationTurns(int durationTurns) { this.durationTurns = durationTurns; }
        public int getManaCost() { return manaCost; }
        public void setManaCost(int manaCost) { this.manaCost = manaCost; }
        public String getRarity() { return rarity; }
        public void setRarity(String rarity) { this.rarity = rarity; }
        public boolean isDropEnabled() { return dropEnabled; }
        public void setDropEnabled(boolean dropEnabled) { this.dropEnabled = dropEnabled; }
        public boolean isActive() { return active; }
        public void setActive(boolean active) { this.active = active; }
    }

    public static class SkillForm {
        public int slot;
        public String name = "";
        public String skillType = "ATTACK";
        public String effectKind = "ATTACK";
        public int power = 2;
        public int durationTurns;
        public int manaCost = 2;
        public String description = "";

        public SkillForm() {
        }

        public SkillForm(int slot, String name, String skillType, String effectKind, int power, int durationTurns, int manaCost, String description) {
            this.slot = slot;
            this.name = name;
            this.skillType = skillType;
            this.effectKind = effectKind;
            this.power = power;
            this.durationTurns = durationTurns;
            this.manaCost = manaCost;
            this.description = description;
        }

        public int getSlot() { return slot; }
        public void setSlot(int slot) { this.slot = slot; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getSkillType() { return skillType; }
        public void setSkillType(String skillType) { this.skillType = skillType; }
        public String getEffectKind() { return effectKind; }
        public void setEffectKind(String effectKind) { this.effectKind = effectKind; }
        public int getPower() { return power; }
        public void setPower(int power) { this.power = power; }
        public int getDurationTurns() { return durationTurns; }
        public void setDurationTurns(int durationTurns) { this.durationTurns = durationTurns; }
        public int getManaCost() { return manaCost; }
        public void setManaCost(int manaCost) { this.manaCost = manaCost; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }
}
