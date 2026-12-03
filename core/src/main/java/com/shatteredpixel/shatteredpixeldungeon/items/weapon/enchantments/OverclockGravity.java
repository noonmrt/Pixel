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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.utils.Random;

public class OverclockGravity extends OverclockEnchantment {

	private static final ItemSprite.Glowing GLOW = new ItemSprite.Glowing( 0xFF9E30 );

	@Override
	public int proc(Weapon weapon, Char attacker, Char defender, int damage) {
		int level = Math.max(0, weapon.buffedLvl());
		int bonusDmg = Math.max(2, Math.round(damage * (0.50f + 0.03f * level)));

		float knockChance = 0.60f * procChanceMultiplier(attacker);
		if (attacker != null && defender != null && defender.isAlive()
				&& !defender.properties().contains(Char.Property.IMMOVABLE)
				&& Random.Float() < knockChance) {
			Ballistica trajectory = new Ballistica(attacker.pos, defender.pos, Ballistica.MAGIC_BOLT);
			if (trajectory.path.size() > trajectory.dist + 1) {
				int nextPos = trajectory.path.get(trajectory.dist + 1);
				WandOfBlastWave.throwChar(defender, new Ballistica(defender.pos, nextPos, Ballistica.PROJECTILE), 1, false, true, this);
				if (defender.pos == trajectory.collisionPos && defender.isAlive()) {
					Buff.prolong(defender, Paralysis.class, 2f);
				}
			}
		}
		return damage + bonusDmg;
	}

	@Override
	public float attackDelayMultiplier() {
		// Heavy trade-off: 35% slower swings
		return 1.35f;
	}

	@Override
	public void procWand(Wand wand, Char attacker, Char defender) {
		if (defender != null && defender != attacker && defender.isAlive()) {
			int bonus = 6 + 2 * Math.max(0, wand.buffedLvl());
			defender.damage(bonus, this);
			if (attacker != null && !defender.properties().contains(Char.Property.IMMOVABLE) && Random.Float() < 0.65f) {
				Ballistica trajectory = new Ballistica(attacker.pos, defender.pos, Ballistica.MAGIC_BOLT);
				if (trajectory.path.size() > trajectory.dist + 1) {
					int nextPos = trajectory.path.get(trajectory.dist + 1);
					WandOfBlastWave.throwChar(defender, new Ballistica(defender.pos, nextPos, Ballistica.PROJECTILE), 1, false, true, this);
					if (defender.pos == trajectory.collisionPos && defender.isAlive()) {
						Buff.prolong(defender, Paralysis.class, 2f);
					}
				}
			}
		}
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return GLOW;
	}
}
