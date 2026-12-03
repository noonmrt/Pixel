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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.sprites.TrainingDummySprite;

public class TrainingDummy extends Mob {

	{
		spriteClass = TrainingDummySprite.class;

		alignment = Alignment.ENEMY;
		state = PASSIVE;

		HP = HT = 9999;
		EXP = 0;
		maxLvl = -1;

		properties.add(Property.IMMOVABLE);
	}

	@Override
	public int defenseSkill(Char enemy) {
		return 0;
	}

	@Override
	protected Char chooseEnemy() {
		return null;
	}

	@Override
	protected boolean act() {
		spend(TICK);
		return true;
	}

	@Override
	public void damage(int dmg, Object src) {
		super.damage(dmg, src);
		HP = HT;
	}

	@Override
	public void die(Object cause) {
		// Prevent instant-kill effects (e.g. Grim) from destroying the dummy
		HP = HT;
	}
}
