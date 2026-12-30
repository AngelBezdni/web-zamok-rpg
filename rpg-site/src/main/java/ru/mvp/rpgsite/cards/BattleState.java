package ru.mvp.rpgsite.cards;

import java.util.ArrayList;
import java.util.List;

public class BattleState {

    public Side p1 = new Side();
    public Side p2 = new Side();
    public List<String> log = new ArrayList<>();
    public List<BattleEvent> events = new ArrayList<>();
    public int eventSeq = 0;
    public int round = 1;
    public String phase = "DECLARE";
    public Long attackerUserId;
    public PendingAction pending;
    public Clash lastClash;
    public boolean formationUsed;
    public Long surrenderedUserId;

    public Side sideOf(Long userId) {
        if (p1.userId != null && p1.userId.equals(userId)) {
            return p1;
        }
        return p2;
    }

    public Side opponentOf(Long userId) {
        return sideOf(userId) == p1 ? p2 : p1;
    }

    public static class Side {
        public Long userId;
        public String username;
        public Long heroCardId;
        public int mana;
        public int maxMana = 10;
        public List<Fighter> board = new ArrayList<>();
        public List<Fighter> reserve = new ArrayList<>();
        public List<Fighter> fallen = new ArrayList<>();
        public List<String> comboNotes = new ArrayList<>();
        public List<SpellCard> spellDeck = new ArrayList<>();
        public List<SpellCard> spellHand = new ArrayList<>();
        public int spellDeckCount;
        public int spellHandCount;
        public boolean rowsReady;

        public boolean empty() {
            return living(board).isEmpty() && living(reserve).isEmpty();
        }

        public Fighter hero() {
            for (Fighter fighter : all()) {
                if (fighter.playerCardId.equals(heroCardId)) {
                    return fighter;
                }
            }
            return board.isEmpty() ? null : board.get(0);
        }

        public List<Fighter> all() {
            List<Fighter> all = new ArrayList<>();
            all.addAll(board);
            all.addAll(reserve);
            all.addAll(fallen);
            return all;
        }

        public Fighter boardCard(int slot) {
            if (slot < 0 || slot >= board.size()) {
                return null;
            }
            return board.get(slot);
        }
    }

    public static class Fighter {
        public Long playerCardId;
        public Long catalogId;
        public String name;
        public String raceCode;
        public String raceName;
        public String classCode;
        public String className;
        public String rarity;
        public String description;
        public int stars;
        public int strength;
        public int intellect;
        public int damage;
        public int hp;
        public int maxHp;
        public int accuracy;
        public int missChance;
        public int speed;
        public int endurance;
        public int maxEndurance;
        public int attackMin;
        public int attackMax;
        public int mana;
        public int maxMana = 10;
        public boolean hero;
        public String heroCode;
        public String row = "BACK";
        public Long guardingCardId;
        public Long guardedByCardId;
        public int bladeRank;
        public int wardRank;
        public int willRank;
        public String imageUrl;
        public String woundedImageUrl;
        public String deadImageUrl;
        public String idleSpriteUrl;
        public String attackSpriteUrl;
        public String castSpriteUrl;
        public String assetKey;
        public String woundedAssetKey;
        public String deadAssetKey;
        public String idleSpriteKey;
        public String attackSpriteKey;
        public String castSpriteKey;
        public List<String> preyRaces = new ArrayList<>();
        public List<String> toughRaces = new ArrayList<>();
        public List<SkillView> skills = new ArrayList<>();
        public List<Curse> curses = new ArrayList<>();
    }

    public static class SpellCard {
        public Long playerSpellId;
        public Long spellId;
        public String code;
        public String imageUrl;
        public String assetKey;
        public String name;
        public String spellType;
        public int power;
        public int durationTurns;
        public int manaCost;
        public String description;
        public String rarity;
        public String rarityLabel;
        public boolean direct;
    }

    public static class SkillView {
        public int slot;
        public String name;
        public String skillType;
        public String effectKind;
        public int power;
        public int durationTurns;
        public String description;
        public String effect;
        public int manaCost;
        public String imageUrl;
        public String assetKey;
    }

    public static class BattleEvent {
        public int seq;
        public String kind;
        public Long actorUserId;
        public Long actorCardId;
        public int actorSlot;
        public Long targetUserId;
        public Long targetCardId;
        public int targetSlot;
        public int skillSlot;
        public String spellCode;
        public String skillType;
        public int amount;
        public boolean crit;
        public boolean miss;
        public boolean died;
        public String pose;
    }

    public static class PendingAction {
        public Long actorUserId;
        public int actorSlot;
        public String action;
        public int skillSlot;
        public Integer spellHandIndex;
        public String targetSide;
        public int targetSlot;
        public boolean hostile;
        public boolean hidden;
        public int defendBonus;
    }

    public static class Clash {
        public Long attackUserId;
        public Long defendUserId;
        public boolean attackRolled;
        public boolean defendRolled;
        public int attackDie1;
        public int attackDie2;
        public int attackBonus;
        public int attackTotal;
        public int defendDie1;
        public int defendDie2;
        public int defendTotal;
        public boolean hit;
        public boolean contested;
        public String summary;
    }

    public static class Curse {
        public String name;
        public String kind;
        public int power;
        public int turnsLeft;
    }

    public static List<Fighter> living(List<Fighter> cards) {
        return cards.stream().filter(card -> card.hp > 0).toList();
    }
}
