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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;

public class CrystalBlade extends MeleeWeapon {

	private static final ItemSprite.Glowing GLOW = new ItemSprite.Glowing( 0x5CE8FF );
	private static final int MAX_CHARGES = 4;

	{
		image = ItemSpriteSheet.CRYSTAL_BLADE;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1.15f;

		tier = 4;
	}

	@Override
	public int max(int lvl) {
		return 4 * tier + Math.round(lvl * (tier + 2));
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return enchantment != null ? enchantment.glowing() : GLOW;
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (attacker != null && defender != null) {
			ResonanceCharge charge = Buff.affect(attacker, ResonanceCharge.class);
			if (charge.charges >= MAX_CHARGES) {
				charge.charges = 0;
				int burst = Math.max(4, Math.round(damage * 0.35f));
				damage += burst;
				if (defender.sprite != null) {
					defender.sprite.emitter().burst(Speck.factory(Speck.STAR), 7);
					defender.sprite.showStatus(CharSprite.POSITIVE, "+" + burst);
				}
				for (int n : PathFinder.NEIGHBOURS8) {
					Char other = Actor.findChar(defender.pos + n);
					if (other != null && other != attacker && other.alignment == Char.Alignment.ENEMY && other.isAlive()) {
						other.damage(burst, this);
						if (other.sprite != null) {
							other.sprite.emitter().burst(Speck.factory(Speck.STAR), 3);
						}
					}
				}
			} else {
				charge.charges++;
				if (attacker.sprite != null) {
					attacker.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 2);
				}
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

		ResonanceCharge charge = hero.buff(ResonanceCharge.class);
		int spent = charge != null ? charge.charges : 0;
		float dmgMulti = 1.20f + 0.08f * buffedLvl() + 0.20f * spent;
		if (charge != null) {
			charge.charges = 0;
		}

		hero.sprite.attack(enemy.pos, new Callback() {
			@Override
			public void call() {
				beforeAbilityUsed(hero, enemy);
				AttackIndicator.target(enemy);
				if (hero.attack(enemy, dmgMulti, 0, Char.INFINITE_ACCURACY)) {
					Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
					if (enemy.sprite != null) {
						enemy.sprite.emitter().burst(Speck.factory(Speck.STAR), 8);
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
			return Messages.get(this, "ability_desc", 120 + 8 * buffedLvl());
		} else {
			return Messages.get(this, "typical_ability_desc", 120);
		}
	}

	@Override
	public String upgradeAbilityStat(int level) {
		return "+" + (120 + 8 * level) + "%";
	}

	public static class ResonanceCharge extends Buff {
		public int charges = 0;

		private static final String CHARGES = "charges";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(CHARGES, charges);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			charges = bundle.getInt(CHARGES);
		}
	}
}
