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

package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Crab;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.watabou.noosa.Image;
import com.watabou.utils.Random;

/**
 * Rare non-challenge enemy affixes (~6% chance on normal floors).
 * Designed to avoid any mechanical overlap with Hostile Champions (ChampionEnemy).
 */
public abstract class RareAffix extends Buff {

	{
		type = buffType.POSITIVE;
		revivePersists = true;
	}

	protected int color;
	protected int iconId = BuffIndicator.MARK;

	@Override
	public int icon() {
		return iconId;
	}

	@Override
	public void tintIcon(Image icon) {
		icon.hardlight(color);
	}

	@Override
	public void fx(boolean on) {
		if (target == null || target.sprite == null) return;
		if (on) target.sprite.aura(color, 3);
		else target.sprite.clearAura();
	}

	public int bonusDR() {
		return 0;
	}

	public float meleeDamageFactor() {
		return 1f;
	}

	public float speedFactor() {
		return 1f;
	}

	public void onDeathDrop(int pos) {
		// optional bonus drop
	}

	public static void rollForAffix(Mob m) {
		if (m == null || Dungeon.branch != 0 || Dungeon.bossLevel() || Dungeon.depth < 2) {
			return;
		}
		boolean surge = Dungeon.isChallenged(com.shatteredpixel.shatteredpixeldungeon.Challenges.AFFIX_SURGE);
		if (!surge && m.buff(ChampionEnemy.class) != null) {
			return;
		}
		if (m.properties().contains(Char.Property.BOSS) || m.properties().contains(Char.Property.MINIBOSS)) {
			return;
		}
		if (m instanceof Crab && Dungeon.scalingDepth() <= 2) {
			return;
		}
		float chance = surge ? 0.25f : 0.06f;
		if (Random.Float() >= chance) {
			return;
		}

		Class<? extends RareAffix> cls;
		switch (Random.Int(4)) {
			case 0: default: cls = Armored.class; break;
			case 1:          cls = Frenzied.class; break;
			case 2:          cls = Swift.class; break;
			case 3:          cls = Greedy.class; break;
		}
		Buff.affect(m, cls);
	}

	/** Heavy physical plating: higher DR, slightly slower movement, drops extra gold. */
	public static class Armored extends RareAffix {
		{
			color = 0xA8B8CC;
			iconId = BuffIndicator.ARMOR;
		}

		@Override
		public int bonusDR() {
			return 2 + Math.max(0, Dungeon.depth / 2);
		}

		@Override
		public float speedFactor() {
			return 0.85f;
		}

		@Override
		public void onDeathDrop(int pos) {
			Dungeon.level.drop(new Gold(Random.IntRange(8 + Dungeon.depth, 16 + Dungeon.depth * 2)), pos).sprite.drop();
		}
	}

	/** Deals +35% melee damage when below 50% HP; small chance to drop a potion or stone. */
	public static class Frenzied extends RareAffix {
		{
			color = 0xE03060;
			iconId = BuffIndicator.FURY;
		}

		@Override
		public float meleeDamageFactor() {
			if (target != null && target.HT > 0 && target.HP <= target.HT / 2) {
				return 1.35f;
			}
			return 1f;
		}

		@Override
		public void onDeathDrop(int pos) {
			if (Random.Int(4) == 0) {
				Item drop = Generator.random(Random.Int(2) == 0 ? Generator.Category.STONE : Generator.Category.POTION);
				if (drop != null) Dungeon.level.drop(drop, pos).sprite.drop();
			}
		}
	}

	/** Moves 35% faster without boosting accuracy/evasion; drops light supplies on death. */
	public static class Swift extends RareAffix {
		{
			color = 0x33E6CC;
			iconId = BuffIndicator.TIME;
		}

		@Override
		public float speedFactor() {
			return 1.35f;
		}

		@Override
		public void onDeathDrop(int pos) {
			if (Random.Int(3) == 0) {
				Item drop = Generator.random(Generator.Category.MISSILE);
				if (drop != null) Dungeon.level.drop(drop, pos).sprite.drop();
			} else {
				Dungeon.level.drop(new Gold(Random.IntRange(6 + Dungeon.depth, 12 + Dungeon.depth)), pos).sprite.drop();
			}
		}
	}

	/** No combat boost, but always drops generous gold and often a seed or stone. */
	public static class Greedy extends RareAffix {
		{
			color = 0xFFD033;
			iconId = BuffIndicator.MARK;
		}

		@Override
		public void onDeathDrop(int pos) {
			int amt = Random.IntRange(15 + Dungeon.depth * 3, 30 + Dungeon.depth * 5);
			Dungeon.level.drop(new Gold(amt), pos).sprite.drop();
			if (Random.Float() < 0.35f) {
				Item extra = Generator.random(Random.Int(2) == 0 ? Generator.Category.SEED : Generator.Category.STONE);
				if (extra != null) Dungeon.level.drop(extra, pos).sprite.drop();
			}
		}
	}
}
