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
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfBlastWave;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;

public class LeylineHalberd extends MeleeWeapon {

	private static final ItemSprite.Glowing GLOW = new ItemSprite.Glowing( 0xB86BFF );

	{
		image = ItemSpriteSheet.LEYLINE_HALBERD;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 0.8f;

		tier = 5;
		DLY = 1.25f;
		RCH = 2;
	}

	@Override
	public int max(int lvl) {
		return Math.round(5.6f * (tier + 1)) + lvl * (tier + 2);
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return enchantment != null ? enchantment.glowing() : GLOW;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (defender != null) {
			// Leyline pierce: bonus armor-piercing shock
			int pierce = 2 + buffedLvl();
			damage += pierce;
			if (defender.sprite != null) {
				defender.sprite.emitter().burst(Speck.factory(Speck.STAR), 3);
			}
		}
		return super.proc(attacker, defender, damage);
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		if (target == null) {
			return;
		}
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

		float dmgMulti = 1.35f + 0.10f * buffedLvl();
		hero.sprite.attack(enemy.pos, new Callback() {
			@Override
			public void call() {
				beforeAbilityUsed(hero, enemy);
				AttackIndicator.target(enemy);
				if (hero.attack(enemy, dmgMulti, 0, Char.INFINITE_ACCURACY)) {
					Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
					if (enemy.isAlive() && !enemy.properties().contains(Char.Property.IMMOVABLE)) {
						Ballistica traj = new Ballistica(hero.pos, enemy.pos, Ballistica.MAGIC_BOLT);
						if (traj.path.size() > traj.dist + 1) {
							int nextPos = traj.path.get(traj.dist + 1);
							WandOfBlastWave.throwChar(enemy, new Ballistica(enemy.pos, nextPos, Ballistica.PROJECTILE), 1, false, true, LeylineHalberd.this);
						}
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
			return Messages.get(this, "ability_desc", 135 + 10 * buffedLvl());
		} else {
			return Messages.get(this, "typical_ability_desc", 135);
		}
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return "+" + (135 + 10 * level) + "%";
	}
}
