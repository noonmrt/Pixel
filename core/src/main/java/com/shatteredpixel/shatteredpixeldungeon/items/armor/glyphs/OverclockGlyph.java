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

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

public abstract class OverclockGlyph extends Armor.Glyph {

	protected static final ItemSprite.Glowing OVERCLOCK_GLOW = new ItemSprite.Glowing( 0xB85CFF );

	private static final Class<?>[] OVERCLOCK_POOL = new Class<?>[]{
			OverclockPrism.class,
			OverclockConduit.class,
			OverclockPolarity.class,
			OverclockChrono.class
	};

	@Override
	public ItemSprite.Glowing glowing() {
		return OVERCLOCK_GLOW;
	}

	@Override
	public boolean curse() {
		return false;
	}

	public float incomingDamageMultiplier() {
		return 1f;
	}

	public float evasionMultiplier() {
		return 1f;
	}

	public float speedMultiplier() {
		return 1f;
	}

	public int drMaxBonus(int lvl) {
		return 0;
	}

	public int onHeroDamage(Armor armor, Hero hero, int dmg, Object src) {
		return dmg;
	}

	public static OverclockGlyph[] rollChoices(int count, Class<? extends Armor.Glyph> exclude) {
		ArrayList<Class<?>> pool = new ArrayList<>(Arrays.asList(OVERCLOCK_POOL));
		if (exclude != null) {
			pool.remove(exclude);
		}
		Collections.shuffle(pool);
		int actual = Math.min(count, pool.size());
		OverclockGlyph[] out = new OverclockGlyph[actual];
		for (int i = 0; i < actual; i++) {
			out[i] = (OverclockGlyph) Reflection.newInstance(pool.get(i));
		}
		return out;
	}
}
