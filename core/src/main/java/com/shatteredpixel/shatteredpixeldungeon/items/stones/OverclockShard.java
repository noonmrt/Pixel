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

package com.shatteredpixel.shatteredpixeldungeon.items.stones;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.Enchanting;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs.OverclockGlyph;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments.OverclockEnchantment;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.journal.Catalog;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;

public class OverclockShard extends InventoryStone {

	private static final ItemSprite.Glowing GLOW = new ItemSprite.Glowing( 0xC066FF );

	{
		preferredBag = Belongings.Backpack.class;
		image = ItemSpriteSheet.OVERCLOCK_SHARD;

		unique = true;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return GLOW;
	}

	@Override
	protected boolean usableOnItem(Item item) {
		return item instanceof MeleeWeapon || item instanceof SpiritBow || item instanceof Wand || item instanceof Armor;
	}

	@Override
	protected void onItemSelected(Item item) {
		if (item instanceof Armor) {
			Armor armor = (Armor) item;
			Class<? extends Armor.Glyph> current = armor.overclock != null ? armor.overclock.getClass() : null;
			OverclockGlyph[] choices = OverclockGlyph.rollChoices(3, current);

			String[] labels = new String[choices.length];
			StringBuilder body = new StringBuilder(Messages.get(this, "choose_desc")).append("\n");
			for (int i = 0; i < choices.length; i++) {
				labels[i] = choices[i].name();
				body.append("\n_").append(choices[i].name()).append("_: ").append(choices[i].desc());
			}

			GameScene.show(new WndOptions(
					new ItemSprite(this),
					Messages.titleCase(name()),
					body.toString(),
					labels
			) {
				@Override
				protected void onSelect(int index) {
					if (index < 0 || index >= choices.length) {
						return;
					}
					if (!anonymous) {
						curItem.detach(curUser.belongings.backpack);
						Catalog.countUse(OverclockShard.class);
						Talent.onRunestoneUsed(curUser, curUser.pos, OverclockShard.class);
					}
					OverclockGlyph chosen = choices[index];
					armor.cursed = false;
					armor.overclock = chosen;
					armor.updateQuickslot();

					curUser.sprite.emitter().start(Speck.factory(Speck.STAR), 0.1f, 6);
					Enchanting.show(curUser, armor);
					Sample.INSTANCE.play(Assets.Sounds.READ);
					GLog.p(Messages.get(OverclockShard.class, "applied", chosen.name()));

					useAnimation();
				}
			});
			return;
		}
		if (!(item instanceof Weapon) && !(item instanceof Wand)) {
			return;
		}
		Class<? extends Weapon.Enchantment> current = null;
		if (item instanceof Weapon && ((Weapon) item).overclock != null) {
			current = ((Weapon) item).overclock.getClass();
		} else if (item instanceof Wand && ((Wand) item).overclock != null) {
			current = ((Wand) item).overclock.getClass();
		}
		Weapon.Enchantment[] choices = OverclockEnchantment.rollChoices(3, current);

		String[] labels = new String[choices.length];
		StringBuilder body = new StringBuilder(Messages.get(this, "choose_desc")).append("\n");
		for (int i = 0; i < choices.length; i++) {
			labels[i] = choices[i].name();
			body.append("\n_").append(choices[i].name()).append("_: ").append(choices[i].desc());
		}

		GameScene.show(new WndOptions(
				new ItemSprite(this),
				Messages.titleCase(name()),
				body.toString(),
				labels
		) {
			@Override
			protected void onSelect(int index) {
				if (index < 0 || index >= choices.length) {
					return;
				}
				if (!anonymous) {
					curItem.detach(curUser.belongings.backpack);
					Catalog.countUse(OverclockShard.class);
					Talent.onRunestoneUsed(curUser, curUser.pos, OverclockShard.class);
				}

				OverclockEnchantment chosen = (OverclockEnchantment) choices[index];
				if (item instanceof Weapon) {
					Weapon weapon = (Weapon) item;
					weapon.cursed = false;
					weapon.overclock = chosen;
					weapon.updateQuickslot();
				} else {
					Wand wand = (Wand) item;
					wand.cursed = false;
					wand.overclock = chosen;
					wand.updateQuickslot();
				}

				curUser.sprite.emitter().start(Speck.factory(Speck.STAR), 0.1f, 6);
				Enchanting.show(curUser, item);
				Sample.INSTANCE.play(Assets.Sounds.READ);
				GLog.p(Messages.get(OverclockShard.class, "applied", chosen.name()));

				useAnimation();
			}
		});
	}

	@Override
	public int value() {
		return 80 * quantity;
	}

	@Override
	public int energyVal() {
		return 10 * quantity;
	}
}
