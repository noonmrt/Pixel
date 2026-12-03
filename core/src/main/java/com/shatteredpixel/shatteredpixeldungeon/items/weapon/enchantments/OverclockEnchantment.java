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
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;

public abstract class OverclockEnchantment extends Weapon.Enchantment {

	protected static final ItemSprite.Glowing OVERCLOCK_GLOW = new ItemSprite.Glowing( 0xB85CFF );

	private static final Class<?>[] OVERCLOCK_POOL = new Class<?>[]{
			OverclockBloodburn.class,
			OverclockShatter.class,
			OverclockGravity.class,
			OverclockSiphon.class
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

	public float attackDelayMultiplier() {
		return 1f;
	}

	public void procWand( Wand wand, Char attacker, Char defender ) {
	}

	public static Weapon.Enchantment[] rollChoices( int count, Class<? extends Weapon.Enchantment> current ) {
		ArrayList<Class<?>> pool = new ArrayList<>( Arrays.asList( OVERCLOCK_POOL ) );
		if (current != null) {
			pool.remove( current );
		}
		Collections.shuffle( pool );
		while (pool.size() < count) {
			pool.add( OVERCLOCK_POOL[Random.Int( OVERCLOCK_POOL.length )] );
		}
		Weapon.Enchantment[] choices = new Weapon.Enchantment[count];
		for (int i = 0; i < count; i++) {
			choices[i] = (Weapon.Enchantment) Reflection.newInstance( pool.get( i ) );
		}
		return choices;
	}
}
