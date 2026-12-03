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

package com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Burning;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Chill;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hex;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Ooze;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Slow;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vertigo;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class OverclockConduit extends OverclockGlyph {

	@Override
	public int proc(Armor armor, Char attacker, Char defender, int damage) {
		if (attacker == null || !attacker.isAlive() || !Dungeon.level.adjacent(attacker.pos, defender.pos)) {
			return damage;
		}

		ArrayList<Buff> transferable = new ArrayList<>();
		for (Buff b : defender.buffs()) {
			if (b instanceof Bleeding || b instanceof Poison || b instanceof Burning
					|| b instanceof Cripple || b instanceof Blindness || b instanceof Weakness
					|| b instanceof Vulnerable || b instanceof Hex || b instanceof Vertigo
					|| b instanceof Chill || b instanceof Slow || b instanceof Ooze) {
				transferable.add(b);
			}
		}

		if (transferable.isEmpty()) {
			return damage;
		}

		Buff chosen = Random.element(transferable);
		if (Random.Float() < 0.65f * procChanceMultiplier(defender)) {
			transferBuff(chosen, defender, attacker);
			if (defender.sprite != null) {
				defender.sprite.showStatus(CharSprite.POSITIVE, Messages.get(this, "shifted"));
			}
			if (attacker.sprite != null) {
				attacker.sprite.emitter().burst(Speck.factory(Speck.BUBBLE), 5);
			}
		} else if (Random.Float() < 0.35f) {
			// Overclock backfire: extends the affliction slightly if transfer fails
			if (chosen instanceof FlavourBuff) {
				Buff.prolong(defender, ((FlavourBuff) chosen).getClass(), 1f);
			}
		}
		return damage;
	}

	private void transferBuff(Buff b, Char from, Char to) {
		if (b instanceof Bleeding) {
			int amt = Math.max(1, Math.round(((Bleeding) b).level() * 0.5f));
			((Bleeding) b).set(-amt);
			Buff.affect(to, Bleeding.class).set(amt + 1);
		} else if (b instanceof Poison) {
			b.detach();
			Buff.affect(to, Poison.class).set(4f);
		} else if (b instanceof Burning) {
			b.detach();
			Buff.affect(to, Burning.class).reignite(to, 4f);
		} else if (b instanceof Ooze) {
			b.detach();
			Buff.affect(to, Ooze.class).set(Ooze.DURATION);
		} else if (b instanceof FlavourBuff) {
			float dur = Math.max(2f, ((FlavourBuff) b).cooldown() * 0.5f);
			b.detach();
			Buff.prolong(to, ((FlavourBuff) b).getClass(), dur);
		}
	}
}
