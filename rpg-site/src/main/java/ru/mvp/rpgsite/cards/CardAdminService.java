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
    private final CardImageStorage images;

    public CardAdminService(
            CardCatalogRepository catalog,
            CardSkillRepository skills,
            CardRaceRepository races,
            CardImageStorage images
    ) {
        this.catalog = catalog;
        this.skills = skills;
        this.races = races;
        this.images = images;
    }

    @Transactional(readOnly = true)
    public List<CardCatalog> allCards() {
        return catalog.findAllByOrderByRaceCodeAscNameAsc();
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
            form.dropEnabled = true;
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
                    skill.getPower(), skill.getDurationTurns(), skill.getDescription()));
        }
        while (form.skills.size() < 5) {
            int slot = form.skills.size() + 1;
            form.skills.add(new SkillForm(slot, "", "ATTACK", 2, 0, ""));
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
        skills.deleteByCatalogId(saved.getId());
        skills.flush();
        for (int i = 0; i < 5; i++) {
            SkillForm skillForm = form.skills.get(i);
            CardSkill skill = new CardSkill();
            skill.setCatalogId(saved.getId());
            skill.setSlot(i + 1);
            skill.setName(skillForm.name.trim());
            skill.setSkillType(skillForm.skillType);
            skill.setPower(skillForm.power);
            skill.setDurationTurns(skillForm.durationTurns);
            skill.setDescription(skillForm.description.trim());
            skills.save(skill);
        }
        return saved;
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
        return attached;
    }

    private void validate(CardForm form) {
        if (form.code == null || !form.code.matches("[a-z0-9-]{3,64}")) {
            throw new BusinessException("Код карты: латиница, цифры и дефис, от 3 символов.");
        }
        races.findById(form.raceCode).orElseThrow(() -> new BusinessException("Раса не найдена."));
        if (form.name == null || form.name.isBlank()) {
            throw new BusinessException("Укажите имя героя.");
        }
        if (form.description == null || form.description.isBlank()) {
            throw new BusinessException("Укажите описание героя.");
        }
        if (!List.of("RARE", "EPIC", "LEGENDARY").contains(form.rarity)) {
            throw new BusinessException("Редкость: редкая, эпическая или легендарная.");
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
            if (!List.of("ATTACK", "HEAL", "CURSE").contains(skill.skillType)) {
                throw new BusinessException("Тип навыка: удар, лечение или проклятие.");
            }
        }
    }

    private List<SkillForm> defaultSkills(String rarity) {
        int curse = CardRules.curseDuration(rarity);
        int[] stats = CardRules.raceStats("HUMAN");
        return List.of(
                new SkillForm(1, "Удар", "ATTACK", CardRules.skillBasePower(rarity, "ATTACK"), 0,
                        CardRules.skillEffect("ATTACK", 1, CardRules.skillBasePower(rarity, "ATTACK"), 0, stats[0], stats[1], stats[2])),
                new SkillForm(2, "Исцеление", "HEAL", CardRules.skillBasePower(rarity, "HEAL"), 0,
                        CardRules.skillEffect("HEAL", 2, CardRules.skillBasePower(rarity, "HEAL"), 0, stats[0], stats[1], stats[2])),
                new SkillForm(3, "Ослабление", "CURSE", CardRules.skillBasePower(rarity, "CURSE"), curse,
                        CardRules.skillEffect("CURSE", 3, CardRules.skillBasePower(rarity, "CURSE"), curse, stats[0], stats[1], stats[2])),
                new SkillForm(4, "Расовый приём", "ATTACK", CardRules.skillBasePower(rarity, "ATTACK") + 1, 0,
                        CardRules.skillEffect("ATTACK", 4, CardRules.skillBasePower(rarity, "ATTACK") + 1, 0, stats[0], stats[1], stats[2])),
                new SkillForm(5, "Печать мира", "CURSE", CardRules.skillBasePower(rarity, "CURSE") + 1, curse,
                        CardRules.skillEffect("CURSE", 5, CardRules.skillBasePower(rarity, "CURSE") + 1, curse, stats[0], stats[1], stats[2]))
        );
    }

    public static class CardForm {
        public Long id;
        public String code = "";
        public String raceCode = "HUMAN";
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

    public static class SkillForm {
        public int slot;
        public String name = "";
        public String skillType = "ATTACK";
        public int power = 2;
        public int durationTurns;
        public String description = "";

        public SkillForm() {
        }

        public SkillForm(int slot, String name, String skillType, int power, int durationTurns, String description) {
            this.slot = slot;
            this.name = name;
            this.skillType = skillType;
            this.power = power;
            this.durationTurns = durationTurns;
            this.description = description;
        }

        public int getSlot() { return slot; }
        public void setSlot(int slot) { this.slot = slot; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getSkillType() { return skillType; }
        public void setSkillType(String skillType) { this.skillType = skillType; }
        public int getPower() { return power; }
        public void setPower(int power) { this.power = power; }
        public int getDurationTurns() { return durationTurns; }
        public void setDurationTurns(int durationTurns) { this.durationTurns = durationTurns; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
    }
}
