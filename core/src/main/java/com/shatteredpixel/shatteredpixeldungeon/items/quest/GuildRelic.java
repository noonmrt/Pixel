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

package com.shatteredpixel.shatteredpixeldungeon.items.quest;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.CloakOfShadows;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public class GuildRelic extends Item {

	private static final String AC_USE = "USE";
	private static final ItemSprite.Glowing GLOW = new ItemSprite.Glowing( 0x8844DD );

	{
		image = ItemSpriteSheet.CLOAK_SCRAP;
		unique = true;
		defaultAction = AC_USE;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return GLOW;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public ArrayList<String> actions(Hero hero) {
		ArrayList<String> actions = super.actions(hero);
		actions.add(AC_USE);
		return actions;
	}

	@Override
	public void execute(Hero hero, String action) {
		super.execute(hero, action);
		if (action.equals(AC_USE)) {
			CloakOfShadows cloak = findCloak(hero);
			if (cloak != null && !cloak.guildMark) {
				cloak.applyGuildMark();
				detach(hero.belongings.backpack);
				Sample.INSTANCE.play(Assets.Sounds.MELD);
				if (hero.sprite != null) {
					hero.sprite.emitter().burst(Speck.factory(Speck.STAR), 8);
				}
				GameScene.show(new WndTitledMessage(
						new ItemSprite(cloak),
						Messages.titleCase(name()),
						Messages.get(this, "lore")
				));
				GLog.p(Messages.get(this, "activated"));
			} else {
				GLog.w(Messages.get(this, "no_cloak"));
			}
		}
	}

	private CloakOfShadows findCloak(Hero hero) {
		if (hero.belongings.artifact instanceof CloakOfShadows) {
			return (CloakOfShadows) hero.belongings.artifact;
		}
		if (hero.belongings.misc instanceof CloakOfShadows) {
			return (CloakOfShadows) hero.belongings.misc;
		}
		for (Item item : hero.belongings.backpack) {
			if (item instanceof CloakOfShadows) {
				return (CloakOfShadows) item;
			}
		}
		return null;
	}

	@Override
	public int value() {
		return 50;
	}
}
