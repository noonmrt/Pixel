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

package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.AncientShrine;

public class AncientShrineSprite extends StatueSprite {

	public AncientShrineSprite() {
		super();
		setUnlit();
	}

	@Override
	public void link(Char ch) {
		super.link(ch);
		if (ch instanceof AncientShrine && ((AncientShrine) ch).lit) {
			setLit();
		} else {
			setUnlit();
		}
	}

	public void setUnlit() {
		hardlight(0.50f, 0.54f, 0.65f);
	}

	public void setLit() {
		hardlight(1.15f, 1.00f, 0.55f);
	}
}
