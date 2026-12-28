package ru.mvp.rpgsite.cards;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class CardRulesTest {

    @Test
    void legendarySkillsAreStrongerThanRare() {
        assertTrue(CardRules.skillBasePower("LEGENDARY", "ATTACK") > CardRules.skillBasePower("RARE", "ATTACK"));
        assertTrue(CardRules.curseDuration("LEGENDARY") > CardRules.curseDuration("RARE"));
        assertEquals(96, CardCatalogData.heroes().size());
        assertEquals(120, CardRules.TURN_SECONDS);
        assertEquals(5, CardRules.DECK_SIZE);
        assertEquals(2, CardRules.manaCost(1, "ATTACK"));
        assertEquals(5, CardRules.manaCost(5, "CURSE"));
        assertEquals(2, CardRules.manaCost(11, "ATTACK"));
        assertEquals(3, CardRules.manaCost(13, "CURSE"));
        assertEquals(10, CardRules.gainMana(9, 3));
        assertEquals(1, HeroTree.upgradeCost(0));
        assertEquals(3, HeroTree.upgradeCost(2));
        assertTrue(HeroTree.nodeText("BLADE", 1).contains("Клинок") || HeroTree.nodeText("BLADE", 1).contains("удар героя"));
        assertEquals(82, CardRules.accuracy(7));
        assertEquals(18, CardRules.missChance(7));
        int[] range = CardRules.damageRange(6, 7, 8, 2, 0, 1.0);
        assertEquals(13, range[0]);
        assertEquals(15, range[1]);
        assertTrue(CardRules.skillEffect("CURSE", 3, 2, 2, 6, 7, 8).contains("слабее на 2"));
    }
}
