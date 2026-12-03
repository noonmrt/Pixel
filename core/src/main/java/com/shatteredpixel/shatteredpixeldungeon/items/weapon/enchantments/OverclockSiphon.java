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

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

public class OverclockSiphon extends OverclockEnchantment {

	private static final ItemSprite.Glowing GLOW = new ItemSprite.Glowing( 0x9070FF );

	@Override
	public int proc(Weapon weapon, Char attacker, Char defender, int damage) {
		int level = Math.max(0, weapon.buffedLvl());
		int heal = 1 + level / 2;

		if (attacker != null && attacker.isAlive() && attacker.HP < attacker.HT) {
			int gained = Math.min(heal, attacker.HT - attacker.HP);
			if (gained > 0) {
				attacker.HP += gained;
				if (attacker.sprite != null) {
					attacker.sprite.showStatus(CharSprite.POSITIVE, "+" + gained);
					attacker.sprite.emitter().burst(Speck.factory(Speck.HEALING), 2);
				}
			}
		}

		// Trade-off: drains extra hunger on proc (paused on surface)
		if (attacker != null && Dungeon.depth > 0) {
			Hunger hunger = attacker.buff(Hunger.class);
			if (hunger != null) {
				hunger.affectHunger(-6f);
			}
		}

		float splashChance = 0.35f * procChanceMultiplier(attacker);
		if (defender != null && Random.Float() < splashChance) {
			int splashDmg = Math.max(1, Math.round(damage * 0.30f));
			for (int n : PathFinder.NEIGHBOURS8) {
				Char other = Actor.findChar(defender.pos + n);
				if (other != null && other != attacker && other.alignment == Char.Alignment.ENEMY && other.isAlive()) {
					other.damage(splashDmg, this);
					if (other.sprite != null) {
						other.sprite.emitter().burst(Speck.factory(Speck.STAR), 3);
					}
				}
			}
		}

		return damage;
	}

	@Override
	public void procWand(Wand wand, Char attacker, Char defender) {
		if (defender == null || defender == attacker) {
			return;
		}
		int level = Math.max(0, wand.buffedLvl());
		int heal = 1 + level / 2;
		if (attacker != null && attacker.isAlive() && attacker.HP < attacker.HT) {
			int gained = Math.min(heal, attacker.HT - attacker.HP);
			if (gained > 0) {
				attacker.HP += gained;
				if (attacker.sprite != null) {
					attacker.sprite.showStatus(CharSprite.POSITIVE, "+" + gained);
					attacker.sprite.emitter().burst(Speck.factory(Speck.HEALING), 2);
				}
			}
		}
		if (attacker != null && Dungeon.depth > 0) {
			Hunger hunger = attacker.buff(Hunger.class);
			if (hunger != null) {
				hunger.affectHunger(-6f);
			}
		}
		if (Random.Float() < 0.35f) {
			int splashDmg = 4 + level * 2;
			for (int n : PathFinder.NEIGHBOURS8) {
				Char other = Actor.findChar(defender.pos + n);
				if (other != null && other != attacker && other.alignment == Char.Alignment.ENEMY && other.isAlive()) {
					other.damage(splashDmg, this);
					if (other.sprite != null) {
						other.sprite.emitter().burst(Speck.factory(Speck.STAR), 3);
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
