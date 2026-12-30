package ru.mvp.rpgsite.cards;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class CardRulesTest {

    @Test
    void legendarySkillsAreStrongerThanRare() {
        assertTrue(CardRules.skillBasePower("LEGENDARY", "ATTACK") > CardRules.skillBasePower("RARE", "ATTACK"));
        assertTrue(CardRules.curseDuration("LEGENDARY") > CardRules.curseDuration("RARE"));
        assertEquals("healthy", CardRules.portraitState(10, 16));
        assertEquals("wounded", CardRules.portraitState(8, 16));
        assertEquals("dead", CardRules.portraitState(0, 16));
        assertEquals(12, CardRules.rarities().size());
        assertEquals("Уникальная", CardRules.rarityLabel("UNIQUE"));
        assertEquals("Абсолютная", CardRules.rarityLabel("ABSOLUTE"));
        assertTrue(CardRules.skillBasePower("ABSOLUTE", "ATTACK") > CardRules.skillBasePower("LEGENDARY", "ATTACK"));
        assertEquals(96, CardCatalogData.heroes().size());
        assertEquals(120, CardRules.TURN_SECONDS);
        assertEquals(5, CardRules.DECK_SIZE);
        assertEquals(2, CardRules.manaCost(1, "ATTACK"));
        assertEquals(5, CardRules.manaCost(5, "CURSE"));
        assertEquals(2, CardRules.manaCost(11, "ATTACK"));
        assertEquals(3, CardRules.manaCost(13, "CURSE"));
        assertEquals(3, CardRules.manaCost(2, "HEAL"));
        assertEquals(3, CardRules.healManaCost(4));
        assertEquals(4, CardRules.healManaCost(7));
        assertEquals(5, CardRules.healManaCost(8));
        assertEquals(3, CardRules.defendManaCost("BUFF"));
        assertEquals(5, CardRules.defendManaCost("PROTECT"));
        assertEquals(10, CardRules.gainMana(9, 3));
        assertEquals(1, HeroTree.upgradeCost(0));
        assertEquals(3, HeroTree.upgradeCost(2));
        assertTrue(HeroTree.nodeText("seryy-sledopyt", "BLADE", 1).contains("Рывок следопыта"));
        assertTrue(HeroTree.nodeText("ten-fonarya", "BLADE", 1).contains("Удар тени героя"));
        assertEquals("Охота", HeroTree.branchName("seryy-sledopyt", "BLADE"));
        assertEquals("Тень", HeroTree.branchName("ten-fonarya", "BLADE"));
        assertEquals(3, HeroTree.guard("bazaltovyy-strazh", 2));
        assertEquals(0, HeroTree.guard("seryy-sledopyt", 1));
        assertEquals(82, CardRules.accuracy(7));
        assertEquals(18, CardRules.missChance(7));
        assertEquals(7, CardRules.classes().size());
        assertEquals("Танк", CardRules.classLabel("TANK"));
        assertEquals(93, CardRules.accuracy(8, 6, 3));
        CardRules.Absorb armored = CardRules.absorb(10, 4);
        assertEquals(4, armored.armorLost());
        assertEquals(6, armored.hpLost());
        assertEquals(0, armored.armorLeft());
        CardRules.Absorb held = CardRules.absorb(3, 4);
        assertEquals(3, held.armorLost());
        assertEquals(0, held.hpLost());
        assertEquals(1, held.armorLeft());
        assertEquals(6, CardRules.endureHit(10, 4));
        assertTrue(CardRules.mindEffect("WEAKEN"));
        assertTrue(CardRules.mindEffect("DOT"));
        assertTrue(CardRules.holdsMind(1));
        assertTrue(!CardRules.holdsMind(0));
        assertEquals(3, CardRules.turnManaGain(3));
        assertEquals(2, CardRules.turnManaGain(2));
        int[] range = CardRules.damageRange(6, 7, 8, 2, 0, 1.0);
        assertEquals(13, range[0]);
        assertEquals(15, range[1]);
        assertTrue(CardRules.skillEffect("CURSE", 3, 2, 2, 6, 7, 8).contains("Ослабление −2"));
        assertTrue(CardRules.skillEffect("CURSE", 3, 2, 2, 6, 7, 8).contains("без брони"));
        assertTrue(CardRules.skillEffect("CURSE", 3, 2, 2, 6, 7, 8).contains("2 хода"));
        assertEquals("1 хода", CardRules.turnsDuring(1));
        assertEquals("3 ходов", CardRules.turnsDuring(3));
        assertTrue(CardRules.skillEffect("HEAL", 2, 4, 0, 6, 7, 8).contains("Лечение +4"));
        assertTrue(CardRules.skillEffect("ATTACK", 1, 3, 0, 6, 8, 8).contains("Урон "));
        String kitsune = CardRules.skillEffect(
                "ATTACK", "ATTACK", 3, 0, 6, 8, 8, 2,
                java.util.List.of("DEMON", "ANGEL", "DRAGON"),
                java.util.List.of("FAIRY", "GOLEM")
        );
        assertTrue(kitsune.contains("Урон "));
        assertTrue(!kitsune.contains("уязвимой"));
        assertEquals(1000, CardRules.xpToNext(1));
        assertEquals(3000, CardRules.xpToNext(2));
        assertEquals(9000, CardRules.xpToNext(3));
        assertEquals(27000, CardRules.xpToNext(4));
        assertEquals(-1, CardRules.xpToNext(5));
        assertEquals(100, CardRules.WIN_XP);
        assertEquals(500, CardRules.DUPLICATE_XP);
    }
}
