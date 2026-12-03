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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;

public class OverclockPolarity extends OverclockGlyph {

	@Override
	public int proc(Armor armor, Char attacker, Char defender, int damage) {
		if (defender.buff(PolarityCooldown.class) != null) {
			return damage;
		}

		int adjacentEnemies = 0;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (m.isAlive() && m.alignment == Char.Alignment.ENEMY
					&& Dungeon.level.adjacent(m.pos, defender.pos)) {
				adjacentEnemies++;
			}
		}

		if (adjacentEnemies < 2) {
			return damage;
		}

		Buff.prolong(defender, PolarityCooldown.class, 18f);
		Sample.INSTANCE.play(Assets.Sounds.BLAST);
		if (defender.sprite != null) {
			new Flare(6, 36).color(0xB85CFF, true).show(defender.sprite, 1.5f);
			defender.sprite.showStatus(CharSprite.POSITIVE, Messages.get(this, "pulse"));
		}

		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (!m.isAlive() || m.alignment != Char.Alignment.ENEMY) continue;
			int dist = Dungeon.level.distance(m.pos, defender.pos);
			if (dist <= 2 && m.pos != defender.pos) {
				int opposite = m.pos + (m.pos - defender.pos);
				Ballistica trajectory = new Ballistica(m.pos, opposite, Ballistica.MAGIC_BOLT);
				WandOfBlastWave.throwChar(m, trajectory, 2, true, true, this);
			} else if (dist <= 8) {
				m.beckon(defender.pos);
			}
		}

		return damage;
	}

	public static class PolarityCooldown extends FlavourBuff {
		{
			type = buffType.NEUTRAL;
		}

		@Override
		public int icon() {
			return BuffIndicator.TIME;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(0.75f, 0.45f, 1.0f);
		}

		@Override
		public String name() {
			return Messages.get(this, "name");
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", dispTurns());
		}
	}
}
