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

package com.shatteredpixel.shatteredpixeldungeon.items.food;

import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Healing;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.plants.Plant;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

import java.util.ArrayList;

/**
 * Hearty ration stew crafted from Food (Ration) + any Plant.Seed + 3 alchemical energy.
 * Restores full hunger plus 20% max HP and brief healing.
 */
public class HeartyStew extends Food {

	{
		image = ItemSpriteSheet.HEARTY_STEW;
		energy = Hunger.HUNGRY;
	}

	@Override
	protected void satisfy(Hero hero) {
		super.satisfy(hero);
		int heal = Math.max(4, Math.round(hero.HT * 0.20f));
		int actual = Math.min(heal, hero.HT - hero.HP);
		hero.HP += actual;
		if (actual > 0 && hero.sprite != null) {
			hero.sprite.showStatus(CharSprite.POSITIVE, "+" + actual);
		}
		Buff.affect(hero, Healing.class).setHeal(8, 0.25f, 1);
	}

	@Override
	public int value() {
		return 20 * quantity;
	}

	public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe {

		@Override
		public boolean testIngredients(ArrayList<Item> ingredients) {
			if (ingredients.size() != 2) return false;
			boolean hasRation = false;
			boolean hasSeed = false;
			for (Item item : ingredients) {
				if (item instanceof Food && !(item instanceof HeartyStew) && !(item instanceof MysteryMeat)) {
					hasRation = true;
				} else if (item instanceof Plant.Seed) {
					hasSeed = true;
				}
			}
			return hasRation && hasSeed;
		}

		@Override
		public int cost(ArrayList<Item> ingredients) {
			return 3;
		}

		@Override
		public Item brew(ArrayList<Item> ingredients) {
			if (!testIngredients(ingredients)) return null;
			for (Item item : ingredients) {
				item.quantity(item.quantity() - 1);
			}
			return sampleOutput(null);
		}

		@Override
		public Item sampleOutput(ArrayList<Item> ingredients) {
			return new HeartyStew();
		}
	}
}
