package com.elementalmastery.capability;

import com.elementalmastery.element.ElementType;
import com.elementalmastery.spell.Spell;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;

public class ElementalData implements IElementalData {
    private ElementType element = ElementType.NONE;
    private int kills = 0;
    private int level = 1;
    private int skillPoints = 0;
    private int statPoints = 0;
    private final int[] stats = new int[StatType.values().length];
    private float mana = 100.0F;
    private final EnumSet<Spell> unlocked = EnumSet.noneOf(Spell.class);
    private final Spell[] slots = new Spell[SLOT_COUNT];
    private int selectedSlot = 0;
    private final EnumMap<Spell, Integer> cooldowns = new EnumMap<>(Spell.class);

    @Override
    public ElementType getElement() {
        return element;
    }

    @Override
    public void initialize(ElementType newElement) {
        element = newElement;
        kills = 0;
        level = 1;
        skillPoints = newElement == ElementType.NONE ? 0 : 1;
        statPoints = newElement == ElementType.NONE ? 0 : 3;
        Arrays.fill(stats, 0);
        mana = getMaxMana();
        unlocked.clear();
        Arrays.fill(slots, null);
        selectedSlot = 0;
        cooldowns.clear();
    }

    @Override
    public int getKills() {
        return kills;
    }

    @Override
    public void setKills(int value) {
        kills = Math.max(0, value);
    }

    @Override
    public int getLevel() {
        return level;
    }

    @Override
    public void setLevel(int value) {
        level = Math.max(1, value);
    }

    @Override
    public int getSkillPoints() {
        return skillPoints;
    }

    @Override
    public void setSkillPoints(int points) {
        skillPoints = Math.max(0, points);
    }

    @Override
    public int getStatPoints() {
        return statPoints;
    }

    @Override
    public void setStatPoints(int points) {
        statPoints = Math.max(0, points);
    }

    @Override
    public int getStat(StatType stat) {
        return stats[stat.ordinal()];
    }

    @Override
    public boolean allocate(StatType stat) {
        if (element == ElementType.NONE || statPoints <= 0 || stats[stat.ordinal()] >= StatType.MAX_POINTS) {
            return false;
        }
        stats[stat.ordinal()]++;
        statPoints--;
        return true;
    }

    @Override
    public float getMana() {
        return mana;
    }

    @Override
    public void setMana(float value) {
        mana = Mth.clamp(value, 0.0F, getMaxMana());
    }

    @Override
    public int getMaxMana() {
        return 100 + getStat(StatType.MANA) * 10;
    }

    @Override
    public float getManaRegen() {
        return 4.0F + level * 0.25F + getStat(StatType.MANA) * 0.4F;
    }

    @Override
    public float getPowerMultiplier() {
        return 1.0F + getStat(StatType.MAGIC_POWER) * 0.05F;
    }

    @Override
    public boolean isUnlocked(Spell spell) {
        return unlocked.contains(spell);
    }

    @Override
    public boolean canUnlock(Spell spell) {
        return spell != null
                && spell.element() == element
                && !unlocked.contains(spell)
                && skillPoints > 0
                && kills >= spell.requiredKills()
                && (spell.previous() == null || unlocked.contains(spell.previous()));
    }

    @Override
    public boolean unlock(Spell spell) {
        if (!canUnlock(spell)) {
            return false;
        }
        unlocked.add(spell);
        skillPoints--;
        for (int i = 0; i < SLOT_COUNT; i++) {
            if (slots[i] == null) {
                slots[i] = spell;
                break;
            }
        }
        return true;
    }

    @Override
    public Spell getSlot(int slot) {
        return slot >= 0 && slot < SLOT_COUNT ? slots[slot] : null;
    }

    @Override
    public boolean equip(int slot, Spell spell) {
        if (slot < 0 || slot >= SLOT_COUNT) {
            return false;
        }
        if (spell != null) {
            if (!unlocked.contains(spell)) {
                return false;
            }
            for (int i = 0; i < SLOT_COUNT; i++) {
                if (slots[i] == spell) {
                    slots[i] = null;
                }
            }
        }
        slots[slot] = spell;
        return true;
    }

    @Override
    public int getSelectedSlot() {
        return selectedSlot;
    }

    @Override
    public void setSelectedSlot(int slot) {
        selectedSlot = Mth.clamp(slot, 0, SLOT_COUNT - 1);
    }

    @Override
    public int getCooldown(Spell spell) {
        return cooldowns.getOrDefault(spell, 0);
    }

    @Override
    public void setCooldown(Spell spell, int ticks) {
        if (ticks > 0) {
            cooldowns.put(spell, ticks);
        } else {
            cooldowns.remove(spell);
        }
    }

    @Override
    public void tickCooldowns() {
        var iterator = cooldowns.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Spell, Integer> entry = iterator.next();
            if (entry.getValue() <= 1) {
                iterator.remove();
            } else {
                entry.setValue(entry.getValue() - 1);
            }
        }
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putString("Element", element.name());
        tag.putInt("Kills", kills);
        tag.putInt("Level", level);
        tag.putInt("SkillPoints", skillPoints);
        tag.putInt("StatPoints", statPoints);
        for (StatType stat : StatType.values()) {
            tag.putInt("Stat_" + stat.name(), stats[stat.ordinal()]);
        }
        tag.putFloat("Mana", mana);

        ListTag unlockedTag = new ListTag();
        for (Spell spell : unlocked) {
            unlockedTag.add(StringTag.valueOf(spell.id()));
        }
        tag.put("Unlocked", unlockedTag);

        for (int i = 0; i < SLOT_COUNT; i++) {
            tag.putString("Slot" + i, slots[i] == null ? "" : slots[i].id());
        }
        tag.putInt("SelectedSlot", selectedSlot);

        CompoundTag cooldownTag = new CompoundTag();
        cooldowns.forEach((spell, ticks) -> cooldownTag.putInt(spell.id(), ticks));
        tag.put("Cooldowns", cooldownTag);
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        element = ElementType.byName(tag.getString("Element"));
        kills = tag.getInt("Kills");
        level = Math.max(1, tag.getInt("Level"));
        skillPoints = tag.getInt("SkillPoints");
        statPoints = tag.getInt("StatPoints");
        for (StatType stat : StatType.values()) {
            stats[stat.ordinal()] = tag.getInt("Stat_" + stat.name());
        }
        mana = tag.getFloat("Mana");

        unlocked.clear();
        ListTag unlockedTag = tag.getList("Unlocked", Tag.TAG_STRING);
        for (int i = 0; i < unlockedTag.size(); i++) {
            Spell spell = Spell.byId(unlockedTag.getString(i));
            if (spell != null) {
                unlocked.add(spell);
            }
        }

        for (int i = 0; i < SLOT_COUNT; i++) {
            slots[i] = Spell.byId(tag.getString("Slot" + i));
        }
        setSelectedSlot(tag.getInt("SelectedSlot"));

        cooldowns.clear();
        CompoundTag cooldownTag = tag.getCompound("Cooldowns");
        for (String key : cooldownTag.getAllKeys()) {
            Spell spell = Spell.byId(key);
            if (spell != null) {
                cooldowns.put(spell, cooldownTag.getInt(key));
            }
        }
    }
}
