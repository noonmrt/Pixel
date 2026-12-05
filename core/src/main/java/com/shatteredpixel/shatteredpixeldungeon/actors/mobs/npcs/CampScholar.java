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
import com.shatteredpixel.shatteredpixeldungeon.sprites.CampScholarSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndPerkSelect;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;

public class CampScholar extends NPC {

	{
		spriteClass = CampScholarSprite.class;
	}

	@Override
	public int defenseSkill(Char enemy) {
		return INFINITE_EVASION;
	}

	@Override
	public void damage(int dmg, Object src) {
		// Invulnerable camp NPC
	}

	@Override
	public boolean add(Buff buff) {
		return false;
	}

	@Override
	public boolean reset() {
		return true;
	}

	@Override
	protected boolean act() {
		spend(TICK);
		return true;
	}

	@Override
	public boolean interact(Char c) {
		if (c != Dungeon.hero) {
			return true;
		}
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				if (Statistics.amuletObtained) {
					GameScene.show(new WndQuest(CampScholar.this, Messages.get(CampScholar.this, "chat_win")));
				} else if (!com.shatteredpixel.shatteredpixeldungeon.Dungeon.isChallenged(com.shatteredpixel.shatteredpixeldungeon.Challenges.LONE_DELVER)
						&& Dungeon.LimitedDrops.HERO_PERK_CHOSEN.count == 0) {
					GameScene.show(new WndOptions(
							sprite(),
							Messages.titleCase(name()),
							Messages.get(CampScholar.this, "prompt"),
							Messages.get(CampScholar.this, "opt_perk"),
							Messages.get(CampScholar.this, "opt_amulet"),
							Messages.get(CampScholar.this, "opt_overclock")
					) {
						@Override
						protected void onSelect(int index) {
							if (index == 0) {
								GameScene.show(new WndPerkSelect());
							} else if (index == 1) {
								GameScene.show(new WndQuest(CampScholar.this, Messages.get(CampScholar.this, "chat")));
							} else if (index == 2) {
								GameScene.show(new WndQuest(CampScholar.this, Messages.get(CampScholar.this, "chat_overclock")));
							}
						}
					});
				} else {
					GameScene.show(new WndOptions(
							sprite(),
							Messages.titleCase(name()),
							Messages.get(CampScholar.this, "prompt"),
							Messages.get(CampScholar.this, "opt_amulet"),
							Messages.get(CampScholar.this, "opt_overclock")
					) {
						@Override
						protected void onSelect(int index) {
							if (index == 0) {
								GameScene.show(new WndQuest(CampScholar.this, Messages.get(CampScholar.this, "chat")));
							} else if (index == 1) {
								GameScene.show(new WndQuest(CampScholar.this, Messages.get(CampScholar.this, "chat_overclock")));
							}
						}
					});
				}
			}
		});
		return true;
	}
}
