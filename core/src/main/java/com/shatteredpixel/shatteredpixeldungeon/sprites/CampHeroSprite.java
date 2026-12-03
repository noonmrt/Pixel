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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampHeroNPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.ShaftParticle;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Random;

public class CampHeroSprite extends MobSprite {

	private static final int FRAME_WIDTH = 12;
	private static final int FRAME_HEIGHT = 15;

	private Animation operate;
	private Animation read;
	private boolean stealthDimmed = false;

	public CampHeroSprite() {
		super();
		setupClass(HeroClass.WARRIOR);
	}

	public CampHeroSprite(HeroClass cls) {
		super();
		setupClass(cls != null ? cls : HeroClass.WARRIOR);
	}

	public void setupClass(HeroClass cls) {
		texture(cls.spritesheet());

		TextureFilm film = new TextureFilm(HeroSprite.tiers(), 1, FRAME_WIDTH, FRAME_HEIGHT);

		idle = new Animation(1, true);
		idle.frames(film, 0, 0, 0, 1, 0, 0, 1, 1);

		run = new Animation(20, true);
		run.frames(film, 2, 3, 4, 5, 6, 7);

		die = new Animation(20, false);
		die.frames(film, 8, 9, 10, 11, 12, 11);

		attack = new Animation(15, false);
		attack.frames(film, 13, 14, 15, 0);

		operate = new Animation(8, false);
		operate.frames(film, 16, 17, 16, 17);

		read = new Animation(12, false);
		read.frames(film, 19, 20, 20, 20, 20, 20, 19);

		play(idle);
	}

	public void playActivity(HeroClass cls) {
		if (cls == null) {
			return;
		}
		switch (cls) {
			case WARRIOR:
				if (Random.Int(2) == 0) {
					play(attack);
				} else {
					play(operate);
					emitter().burst(Speck.factory(Speck.STAR), 2);
				}
				break;
			case MAGE:
				play(read);
				emitter().burst(Speck.factory(Speck.LIGHT), 2);
				break;
			case ROGUE:
				stealthDimmed = !stealthDimmed;
				alpha(stealthDimmed ? 0.45f : 1f);
				break;
			case HUNTRESS:
			case DUELIST:
				play(attack);
				break;
			case CLERIC:
				play(read);
				emitter().burst(ShaftParticle.FACTORY, 2);
				break;
		}
	}

	@Override
	public void onComplete(Animation anim) {
		super.onComplete(anim);
		if (anim == operate || anim == read || anim == attack) {
			play(idle);
		}
	}

	@Override
	public void link(Char ch) {
		super.link(ch);
		if (ch instanceof CampHeroNPC && ((CampHeroNPC) ch).heroClass != null) {
			setupClass(((CampHeroNPC) ch).heroClass);
		}
	}
}
