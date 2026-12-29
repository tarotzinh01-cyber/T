package com.elementalmastery.capability;

import com.elementalmastery.element.ElementType;
import com.elementalmastery.spell.Spell;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.util.INBTSerializable;

public interface IElementalData extends INBTSerializable<CompoundTag> {
    int SLOT_COUNT = 4;

    ElementType getElement();

    /** Define o elemento e reinicia todo o progresso para os valores base. */
    void initialize(ElementType element);

    int getKills();
    void setKills(int kills);

    int getLevel();
    void setLevel(int level);

    int getSkillPoints();
    void setSkillPoints(int points);

    int getStatPoints();
    void setStatPoints(int points);

    int getStat(StatType stat);
    boolean allocate(StatType stat);

    float getMana();
    void setMana(float mana);
    int getMaxMana();
    float getManaRegen();
    float getPowerMultiplier();

    boolean isUnlocked(Spell spell);
    boolean canUnlock(Spell spell);
    boolean unlock(Spell spell);

    Spell getSlot(int slot);
    boolean equip(int slot, Spell spell);

    int getSelectedSlot();
    void setSelectedSlot(int slot);

    int getCooldown(Spell spell);
    void setCooldown(Spell spell, int ticks);
    void tickCooldowns();
}
