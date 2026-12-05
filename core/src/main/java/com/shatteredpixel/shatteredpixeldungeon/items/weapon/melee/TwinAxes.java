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

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;

import java.util.ArrayList;

/**
 * Tier-4 twin axes: strikes twice as fast (0.5x delay) with lighter individual hits.
 */
public class TwinAxes extends MeleeWeapon {

	{
		image = ItemSpriteSheet.TWIN_AXES;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1.25f;

		tier = 4;
		DLY = 0.5f;
	}

	@Override
	public int max(int lvl) {
		return 3 * (tier + 1) + lvl * (tier - 1);
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		ArrayList<Char> targets = new ArrayList<>();
		for (int n : PathFinder.NEIGHBOURS8) {
			Char ch = Actor.findChar(hero.pos + n);
			if (ch != null && ch.alignment == Char.Alignment.ENEMY && ch.isAlive() && !hero.isCharmedBy(ch)) {
				targets.add(ch);
			}
		}
		if (targets.isEmpty()) {
			GLog.w(Messages.get(this, "ability_no_target"));
			return;
		}

		float dmgMulti = 1.10f + 0.08f * buffedLvl();
		hero.sprite.attack(targets.get(0).pos, new Callback() {
			@Override
			public void call() {
				beforeAbilityUsed(hero, targets.get(0));
				Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
				for (Char enemy : targets) {
					if (enemy.isAlive()) {
						hero.attack(enemy, dmgMulti, 0, Char.INFINITE_ACCURACY);
						if (!enemy.isAlive()) {
							onAbilityKill(hero, enemy);
						}
					}
				}
				Invisibility.dispel();
				hero.spendAndNext(hero.attackDelay());
				afterAbilityUsed(hero);
			}
		});
	}

	@Override
	public String abilityInfo() {
		if (levelKnown) {
			return Messages.get(this, "ability_desc", 110 + 8 * buffedLvl());
		} else {
			return Messages.get(this, "typical_ability_desc", 110);
		}
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return "+" + (110 + 8 * level) + "%";
	}
}
