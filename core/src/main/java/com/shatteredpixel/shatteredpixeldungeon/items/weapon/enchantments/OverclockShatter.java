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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.utils.Random;

public class OverclockShatter extends OverclockEnchantment {

	private static final ItemSprite.Glowing GLOW = new ItemSprite.Glowing( 0xC870FF );

	@Override
	public int proc(Weapon weapon, Char attacker, Char defender, int damage) {
		int level = Math.max(0, weapon.buffedLvl());
		int bonusDmg = Math.max(2, Math.round(damage * (0.45f + 0.03f * level)));

		float crippleChance = 0.30f * procChanceMultiplier(attacker);
		if (defender != null && defender.isAlive() && Random.Float() < crippleChance) {
			Buff.prolong(defender, Cripple.class, 3f);
		}
		if (defender != null && defender.sprite != null) {
			defender.sprite.emitter().burst(Speck.factory(Speck.STAR), 5);
		}
		return damage + bonusDmg;
	}

	@Override
	public float incomingDamageMultiplier() {
		// Glass-cannon trade-off: +25% incoming damage while wielded
		return 1.25f;
	}

	@Override
	public void procWand(Wand wand, Char attacker, Char defender) {
		if (attacker != null && attacker.isAlive()) {
			Buff.prolong(attacker, ShatterFragileBuff.class, 2f);
		}
		if (defender != null && defender != attacker && defender.isAlive()) {
			int bonus = 5 + 2 * Math.max(0, wand.buffedLvl());
			defender.damage(bonus, this);
			if (Random.Float() < 0.35f) {
				Buff.prolong(defender, Cripple.class, 3f);
			}
			if (defender.sprite != null) {
				defender.sprite.emitter().burst(Speck.factory(Speck.STAR), 5);
			}
		}
	}

	public static class ShatterFragileBuff extends FlavourBuff {
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return GLOW;
	}
}
