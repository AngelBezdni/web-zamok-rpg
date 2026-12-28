package ru.mvp.rpgsite.cards;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class CardCatalogBootstrap implements ApplicationRunner {

    private final CardCatalogRepository catalog;
    private final CardSkillRepository skills;
    private final CardImageStorage images;

    public CardCatalogBootstrap(CardCatalogRepository catalog, CardSkillRepository skills, CardImageStorage images) {
        this.catalog = catalog;
        this.skills = skills;
        this.images = images;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (catalog.count() > 0) {
            refreshSkillTexts();
            return;
        }
        for (CardCatalogData.HeroSeed seed : CardCatalogData.heroes()) {
            int[] base = CardRules.raceStats(seed.race());
            int[] bonus = CardRules.rarityBonus(seed.rarity());
            CardCatalog card = new CardCatalog();
            card.setCode(seed.code());
            card.setRaceCode(seed.race());
            card.setClassCode("WARRIOR");
            card.setName(seed.name());
            card.setDescription(seed.description());
            card.setRarity(seed.rarity());
            card.setStrength(base[0] + bonus[0]);
            card.setIntellect(base[1] + bonus[1]);
            card.setDamage(base[2] + bonus[2]);
            card.setDurability(base[3] + bonus[3]);
            card.setDropEnabled(false);
            card.setImagePrompt(seed.imagePrompt());
            card.setActive(true);
            String filename = images.expectedName(seed.race(), seed.code());
            if (images.exists(filename)) {
                card.setImageFile(filename);
            }
            CardCatalog saved = catalog.save(card);
            saveSkills(saved);
        }
    }

    private void saveSkills(CardCatalog card) {
        String rarity = card.getRarity();
        int curseTurns = CardRules.curseDuration(rarity);
        skill(card, 1, "Удар", "ATTACK", CardRules.skillBasePower(rarity, "ATTACK"), 0,
                skillText(card, "ATTACK", 1, CardRules.skillBasePower(rarity, "ATTACK"), 0));
        skill(card, 2, "Исцеление", "HEAL", CardRules.skillBasePower(rarity, "HEAL"), 0,
                skillText(card, "HEAL", 2, CardRules.skillBasePower(rarity, "HEAL"), 0));
        skill(card, 3, "Ослабление", "CURSE", CardRules.skillBasePower(rarity, "CURSE"), curseTurns,
                skillText(card, "CURSE", 3, CardRules.skillBasePower(rarity, "CURSE"), curseTurns));
        skill(card, 4, "Расовый приём", "ATTACK", CardRules.skillBasePower(rarity, "ATTACK") + 1, 0,
                skillText(card, "ATTACK", 4, CardRules.skillBasePower(rarity, "ATTACK") + 1, 0));
        skill(card, 5, "Печать мира", "CURSE", CardRules.skillBasePower(rarity, "CURSE") + 1, curseTurns,
                skillText(card, "CURSE", 5, CardRules.skillBasePower(rarity, "CURSE") + 1, curseTurns));
    }

    private void refreshSkillTexts() {
        for (CardCatalog card : catalog.findAll()) {
            for (CardSkill skill : skills.findByCatalogIdOrderBySlotAsc(card.getId())) {
                String exact = exactAction(skill);
                if (exact.equals(skill.getDescription())) {
                    continue;
                }
                skill.setDescription(exact);
                skills.save(skill);
            }
        }
    }

    private String exactAction(CardSkill skill) {
        String kind = skill.getEffectKind() == null || skill.getEffectKind().isBlank()
                ? CardRules.effectKind(skill.getSkillType(), skill.getSlot())
                : skill.getEffectKind();
        int mana = skill.getManaCost() > 0
                ? skill.getManaCost()
                : CardRules.manaCost(skill.getSlot(), skill.getSkillType());
        String manaText = " Стоимость: " + mana + " манны.";
        if ("HEAL".equals(kind) || "HEAL".equals(skill.getSkillType())) {
            return "Лечит выбранного союзника: восстанавливает " + skill.getPower() + " стойкости." + manaText;
        }
        if ("DOT".equals(kind)) {
            return "Накладывает тлен на выбранного врага: цель теряет " + skill.getPower()
                    + " стойкости в начале своего хода, действует " + CardRules.turnsWord(skill.getDurationTurns())
                    + "." + manaText;
        }
        if ("WEAKEN".equals(kind) || "CURSE".equals(skill.getSkillType())) {
            return "Ослабляет выбранного врага: его удар слабее на " + skill.getPower()
                    + " в течение " + CardRules.turnsDuring(skill.getDurationTurns()) + "." + manaText;
        }
        String current = skill.getDescription() == null ? "" : skill.getDescription().trim();
        if (current.startsWith("Бьёт выбранного врага. При попадании наносит урон от ")) {
            return current;
        }
        if (current.startsWith("Урон от ")) {
            current = "урон от " + current.substring("Урон от ".length());
        } else if (!current.startsWith("урон от ")) {
            current = CardRules.skillEffect(
                    skill.getSkillType(),
                    kind,
                    skill.getPower(),
                    skill.getDurationTurns(),
                    0,
                    0,
                    0,
                    mana
            );
            if (current.startsWith("Бьёт выбранного врага. При попадании наносит ")) {
                current = current.substring("Бьёт выбранного врага. При попадании наносит ".length());
            }
        }
        if (!current.contains("Стоимость:")) {
            current = current + manaText;
        }
        return "Бьёт выбранного врага. При попадании наносит " + current;
    }

    private String skillText(CardCatalog card, String type, int slot, int power, int duration) {
        return CardRules.skillEffect(type, slot, power, duration, card.getStrength(), card.getIntellect(), card.getDamage());
    }

    private void skill(CardCatalog card, int slot, String name, String type, int power, int duration, String description) {
        CardSkill skill = new CardSkill();
        skill.setCatalogId(card.getId());
        skill.setSlot(slot);
        skill.setName(card.getName() + ": " + name);
        skill.setSkillType(type);
        skill.setPower(power);
        skill.setDurationTurns(duration);
        skill.setManaCost(CardRules.manaCost(slot, type));
        skill.setEffectKind(CardRules.effectKind(type, slot));
        skill.setDescription(description);
        skills.save(skill);
    }
}
