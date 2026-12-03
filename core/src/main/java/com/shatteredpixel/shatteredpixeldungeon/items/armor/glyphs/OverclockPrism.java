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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayList;

public class OverclockPrism extends OverclockGlyph {

	@Override
	public int proc(Armor armor, Char attacker, Char defender, int damage) {
		// Heavy melee blows can briefly shatter the prism for 6 turns
		if (attacker != null && Dungeon.level.adjacent(attacker.pos, defender.pos)
				&& damage >= Math.max(6, defender.HT / 6) && Random.Float() < 0.35f) {
			Buff.prolong(defender, PrismCooldown.class, 6f);
		}
		return damage;
	}

	@Override
	public int onHeroDamage(Armor armor, Hero hero, int dmg, Object src) {
		if (dmg <= 0 || src == this || hero.buff(PrismCooldown.class) != null) {
			return dmg;
		}
		if (!isRangedOrMagic(hero, src)) {
			return dmg;
		}

		ArrayList<Mob> others = new ArrayList<>();
		Mob fallbackCaster = null;
		for (Mob m : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (m.isAlive() && Dungeon.level.heroFOV[m.pos] && m.alignment == Char.Alignment.ENEMY) {
				if (m == src || (src != null && src.getClass().getEnclosingClass() == m.getClass())) {
					fallbackCaster = m;
				} else {
					others.add(m);
				}
			}
		}

		Mob target = !others.isEmpty() ? Random.element(others) : fallbackCaster;
		if (target != null && target.isAlive()) {
			int reflected = Math.max(2, Math.round(dmg * 0.6f));
			int reduced = Math.max(1, Math.round(dmg * 0.7f));
			Buff.prolong(hero, PrismCooldown.class, 3f);

			Sample.INSTANCE.play(Assets.Sounds.ZAP);
			if (hero.sprite != null) {
				new Flare(5, 24).color(0x88EEFF, true).show(hero.sprite, 1.2f);
				hero.sprite.showStatus(CharSprite.POSITIVE, Messages.get(this, "refract"));
			}
			final Mob finalTarget = target;
			if (hero.sprite != null && target.sprite != null && hero.sprite.parent != null) {
				MagicMissile.boltFromChar(hero.sprite.parent, MagicMissile.LIGHT_MISSILE,
						hero.sprite, target.pos, new Callback() {
							@Override
							public void call() {
								if (finalTarget.isAlive()) {
									finalTarget.damage(reflected, OverclockPrism.this);
									if (finalTarget.isAlive()) {
										Buff.prolong(finalTarget, Blindness.class, 2f);
									}
								}
							}
						});
			} else {
				target.damage(reflected, this);
				if (target.isAlive()) {
					Buff.prolong(target, Blindness.class, 2f);
				}
			}
			return reduced;
		}
		return dmg;
	}

	private boolean isRangedOrMagic(Hero hero, Object src) {
		if (src == null) return false;
		if (src instanceof Char) {
			return !Dungeon.level.adjacent(((Char) src).pos, hero.pos);
		}
		Class<?> enclosing = src.getClass().getEnclosingClass();
		return enclosing != null && Mob.class.isAssignableFrom(enclosing);
	}

	public static class PrismCooldown extends FlavourBuff {
		{
			type = buffType.NEUTRAL;
		}

		@Override
		public int icon() {
			return BuffIndicator.TIME;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(0.55f, 0.85f, 1.0f);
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
