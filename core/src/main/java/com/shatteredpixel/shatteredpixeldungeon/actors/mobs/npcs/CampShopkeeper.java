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

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;

public class CampShopkeeper extends Shopkeeper {

	@Override
	public void damage(int dmg, Object src) {
		// Invulnerable on the surface camp
	}

	@Override
	public boolean add(Buff buff) {
		return false;
	}

	@Override
	public String chatText() {
		return Messages.get(this, Statistics.amuletObtained ? "chat_win" : "chat");
	}

	@Override
	public boolean interact(Char c) {
		if (c != Dungeon.hero) {
			return true;
		}
		final Char hero = c;
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.show(new WndOptions(
						sprite(),
						Messages.titleCase(name()),
						Messages.get(CampShopkeeper.this, "prompt"),
						Messages.get(CampShopkeeper.this, "opt_talk"),
						Messages.get(CampShopkeeper.this, "opt_trade")
				) {
					@Override
					protected void onSelect(int index) {
						if (index == 0) {
							String chat = Messages.get(CampShopkeeper.this, Statistics.amuletObtained ? "chat_win" : "chat");
							GameScene.show(new WndQuest(CampShopkeeper.this, chat));
						} else if (index == 1) {
							CampShopkeeper.super.interact(hero);
						}
					}
				});
			}
		});
		return true;
	}
}
