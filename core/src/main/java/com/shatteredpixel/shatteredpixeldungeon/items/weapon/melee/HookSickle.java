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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Pushing;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

/**
 * Tier-2 reach weapon that can hook distant enemies closer and cripple them.
 */
public class HookSickle extends MeleeWeapon {

	{
		image = ItemSpriteSheet.HOOK_SICKLE;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1.1f;

		tier = 2;
		RCH = 2;
	}

	@Override
	public int max(int lvl) {
		return 4 * (tier + 1) + lvl * (tier + 1);
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (attacker != null && defender != null
				&& Dungeon.level.distance(attacker.pos, defender.pos) > 1
				&& !defender.properties().contains(Char.Property.IMMOVABLE)
				&& Random.Int(2) == 0) {
			pullCloser(attacker, defender);
			Buff.prolong(defender, Cripple.class, 2f);
		}
		return super.proc(attacker, defender, damage);
	}

	private void pullCloser(Char attacker, Char defender) {
		int bestCell = -1;
		int bestDist = Dungeon.level.distance(attacker.pos, defender.pos);
		for (int n : PathFinder.NEIGHBOURS8) {
			int cell = defender.pos + n;
			if (Dungeon.level.passable[cell] && Actor.findChar(cell) == null) {
				int d = Dungeon.level.distance(attacker.pos, cell);
				if (d < bestDist) {
					bestDist = d;
					bestCell = cell;
				}
			}
		}
		if (bestCell != -1) {
			int oldPos = defender.pos;
			defender.pos = bestCell;
			if (defender.sprite != null) {
				Actor.add(new Pushing(defender, oldPos, bestCell));
			}
			Dungeon.level.occupyCell(defender);
		}
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		if (target == null) return;
		Char enemy = Actor.findChar(target);
		if (enemy == null || enemy == hero || hero.isCharmedBy(enemy) || !Dungeon.level.heroFOV[target]) {
			GLog.w(Messages.get(this, "ability_no_target"));
			return;
		}
		hero.belongings.abilityWeapon = this;
		if (!hero.canAttack(enemy)) {
			GLog.w(Messages.get(this, "ability_target_range"));
			hero.belongings.abilityWeapon = null;
			return;
		}
		hero.belongings.abilityWeapon = null;

		float dmgMulti = 1.30f + 0.10f * buffedLvl();
		hero.sprite.attack(enemy.pos, new Callback() {
			@Override
			public void call() {
				beforeAbilityUsed(hero, enemy);
				AttackIndicator.target(enemy);
				if (hero.attack(enemy, dmgMulti, 0, Char.INFINITE_ACCURACY)) {
					Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
					if (enemy.isAlive() && !enemy.properties().contains(Char.Property.IMMOVABLE)) {
						pullCloser(hero, enemy);
						Buff.prolong(enemy, Cripple.class, 3f);
					}
					if (!enemy.isAlive()) {
						onAbilityKill(hero, enemy);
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
			return Messages.get(this, "ability_desc", 130 + 10 * buffedLvl());
		} else {
			return Messages.get(this, "typical_ability_desc", 130);
		}
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return "+" + (130 + 10 * level) + "%";
	}
}
