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
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.CompanionCache;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CampHeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.Locale;

public class CampHeroNPC extends NPC {

	public HeroClass heroClass = HeroClass.WARRIOR;
	private int activityCooldown = 2;

	private static final String HERO_CLASS = "hero_class";

	{
		spriteClass = CampHeroSprite.class;
	}

	@Override
	public CharSprite sprite() {
		return new CampHeroSprite(heroClass);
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
		activityCooldown--;
		if (activityCooldown <= 0) {
			activityCooldown = Random.IntRange(3, 6);
			if (sprite instanceof CampHeroSprite
					&& Dungeon.level != null
					&& Dungeon.level.heroFOV != null
					&& pos >= 0 && pos < Dungeon.level.heroFOV.length
					&& Dungeon.level.heroFOV[pos]) {
				if (heroClass == HeroClass.WARRIOR || heroClass == HeroClass.DUELIST) {
					sprite.turnTo(pos, pos + 2);
				}
				((CampHeroSprite) sprite).playActivity(heroClass);
			}
		}
		spend(TICK);
		return true;
	}

	@Override
	public String name() {
		String key = (heroClass != null ? heroClass : HeroClass.WARRIOR).name().toLowerCase(Locale.ENGLISH);
		return Messages.get(this, key + "_name");
	}

	@Override
	public String description() {
		String key = (heroClass != null ? heroClass : HeroClass.WARRIOR).name().toLowerCase(Locale.ENGLISH);
		return Messages.get(this, key + "_desc");
	}

	@Override
	public boolean interact(Char c) {
		if (c != Dungeon.hero) {
			return true;
		}
		final String key = (heroClass != null ? heroClass : HeroClass.WARRIOR).name().toLowerCase(Locale.ENGLISH);
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				if (Statistics.amuletObtained) {
					String winMsg = Messages.get(CampHeroNPC.this, key + "_win");
					if (CompanionCache.hasFound(heroClass)) {
						winMsg += "\n\n" + Messages.get(CampHeroNPC.this, key + "_cache_win");
					}
					GameScene.show(new WndQuest(CampHeroNPC.this, winMsg));
				} else {
					String introText = Messages.get(CampHeroNPC.this, key + "_intro");
					if (Dungeon.hero != null && Dungeon.hero.heroClass != null && Dungeon.hero.heroClass != heroClass) {
						String playerKey = Dungeon.hero.heroClass.name().toLowerCase(Locale.ENGLISH);
						introText = Messages.get(CampHeroNPC.this, key + "_intro_" + playerKey);
					}
					GameScene.show(new WndOptions(
							sprite(),
							Messages.titleCase(name()),
							introText,
							Messages.get(CampHeroNPC.this, "opt_story"),
							Messages.get(CampHeroNPC.this, "opt_rumor")
					) {
						@Override
						protected void onSelect(int index) {
							if (index == 0) {
								GameScene.show(new WndQuest(CampHeroNPC.this, Messages.get(CampHeroNPC.this, key + "_chat")));
							} else if (index == 1) {
								GameScene.show(new WndQuest(CampHeroNPC.this, Messages.get(CampHeroNPC.this, key + "_rumor")));
							}
						}
					});
				}
			}
		});
		return true;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		if (heroClass != null) {
			bundle.put(HERO_CLASS, heroClass);
		}
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(HERO_CLASS)) {
			heroClass = bundle.getEnum(HERO_CLASS, HeroClass.class);
		}
	}
}
