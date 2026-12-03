/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Adrenaline;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;

public class OverclockBloodburn extends OverclockEnchantment {

	private static final ItemSprite.Glowing GLOW = new ItemSprite.Glowing( 0xFF5A36 );

	@Override
	public int proc(Weapon weapon, Char attacker, Char defender, int damage) {
		int level = Math.max(0, weapon.buffedLvl());
		float bonusRatio = 0.35f + 0.03f * level;
		int bonusDmg = Math.max(1, Math.round(damage * bonusRatio));

		// Trade-off: drain 4% of current HP (at least 1, never lethal)
		if (attacker != null && attacker.isAlive() && attacker.HP > 1) {
			int selfCost = Math.max(1, Math.round(attacker.HP * 0.04f));
			selfCost = Math.min(selfCost, attacker.HP - 1);
			if (selfCost > 0) {
				attacker.HP -= selfCost;
				if (attacker.sprite != null) {
					attacker.sprite.showStatus(CharSprite.NEGATIVE, "-" + selfCost);
				}
			}
		}

		int total = damage + bonusDmg;
		if (defender != null && total >= defender.HP && attacker != null && attacker.isAlive()) {
			Buff.prolong(attacker, Adrenaline.class, 2f);
		}
		if (defender != null && defender.sprite != null) {
			defender.sprite.emitter().burst(Speck.factory(Speck.WOOL), 4);
		}
		return total;
	}

	@Override
	public void procWand(Wand wand, Char attacker, Char defender) {
		if (attacker != null && attacker.isAlive() && attacker.HP > 1) {
			int selfCost = Math.max(1, Math.round(attacker.HP * 0.04f));
			selfCost = Math.min(selfCost, attacker.HP - 1);
			if (selfCost > 0) {
				attacker.HP -= selfCost;
				if (attacker.sprite != null) {
					attacker.sprite.showStatus(CharSprite.NEGATIVE, "-" + selfCost);
				}
			}
		}
		if (defender != null && defender != attacker && defender.isAlive()) {
			int bonus = 4 + 2 * Math.max(0, wand.buffedLvl());
			defender.damage(bonus, this);
			if (defender.sprite != null) {
				defender.sprite.emitter().burst(Speck.factory(Speck.WOOL), 4);
			}
			if (!defender.isAlive() && attacker != null && attacker.isAlive()) {
				Buff.prolong(attacker, Adrenaline.class, 2f);
			}
		}
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return GLOW;
	}
}
