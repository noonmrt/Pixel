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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class RoyalGuardRapier extends MeleeWeapon {

	private static final ItemSprite.Glowing MITHRIL_GLOW = new ItemSprite.Glowing( 0x66CCFF, 0.6f );

	{
		image = ItemSpriteSheet.RAPIER;
		hitSound = Assets.Sounds.HIT_SLASH;
		hitSoundPitch = 1.25f;

		tier = 4;
		ACC = 1.15f;
		DLY = 0.9f;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return super.glowing() != null ? super.glowing() : MITHRIL_GLOW;
	}

	@Override
	public int max(int lvl) {
		return 4*(tier+1) +     //20 base, balanced for fast + accurate T4
				lvl*(tier+1);   //+5 per level
	}

	@Override
	public int defenseFactor( Char owner ) {
		return 2; //Royal Guard parry
	}

	@Override
	public String targetingPrompt() {
		return Messages.get(Rapier.class, "prompt");
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		int dmgBoost = augment.damageFactor(12 + Math.round(2.5f * buffedLvl()));
		Rapier.lungeAbility(hero, target, 1.35f, dmgBoost, this);
	}

	@Override
	public String abilityInfo() {
		int dmgBoost = levelKnown ? 12 + Math.round(2.5f * buffedLvl()) : 12;
		if (levelKnown) {
			return Messages.get(this, "ability_desc",
					augment.damageFactor(Math.round(min() * 1.35f) + dmgBoost),
					augment.damageFactor(Math.round(max() * 1.35f) + dmgBoost));
		} else {
			return Messages.get(this, "typical_ability_desc",
					Math.round(min(0) * 1.35f) + dmgBoost,
					Math.round(max(0) * 1.35f) + dmgBoost);
		}
	}

	@Override
	public String upgradeAbilityStat(int level) {
		int dmgBoost = 12 + Math.round(2.5f * level);
		return augment.damageFactor(Math.round(min(level) * 1.35f) + dmgBoost)
				+ "-" + augment.damageFactor(Math.round(max(level) * 1.35f) + dmgBoost);
	}
}
