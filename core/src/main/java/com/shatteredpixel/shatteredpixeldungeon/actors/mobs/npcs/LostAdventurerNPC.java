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

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.AdventurerSatchel;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.BruteSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CampHeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.GuardSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

/**
 * An injured fellow adventurer who asks the hero to defeat an elite raider
 * on the same floor to recover their stolen satchel.
 */
public class LostAdventurerNPC extends NPC {

	{
		spriteClass = CampHeroSprite.class;
	}

	private boolean given = false;
	private boolean rewarded = false;

	@Override
	public CharSprite sprite() {
		HeroClass display = HeroClass.WARRIOR;
		if (Dungeon.hero != null && Dungeon.hero.heroClass == HeroClass.WARRIOR) {
			display = HeroClass.DUELIST;
		}
		return new CampHeroSprite(display);
	}

	@Override
	protected boolean act() {
		spend(TICK);
		return true;
	}

	@Override
	public int defenseSkill(Char enemy) {
		return INFINITE_EVASION;
	}

	@Override
	public void damage(int dmg, Object src) {
		// immune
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
	public boolean interact(Char c) {
		if (c != Dungeon.hero) {
			return true;
		}
		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				if (rewarded) {
					GameScene.show(new WndQuest(LostAdventurerNPC.this, Messages.get(LostAdventurerNPC.this, "farewell")));
					return;
				}
				final AdventurerSatchel satchel = Dungeon.hero.belongings.getItem(AdventurerSatchel.class);
				if (satchel != null) {
					GameScene.show(new WndOptions(
							sprite(),
							Messages.titleCase(name()),
							Messages.get(LostAdventurerNPC.this, "reward_prompt"),
							Messages.get(LostAdventurerNPC.this, "opt_weapon"),
							Messages.get(LostAdventurerNPC.this, "opt_armor"),
							Messages.get(LostAdventurerNPC.this, "opt_supplies")
					) {
						@Override
						protected void onSelect(int index) {
							if (index < 0 || index > 2) {
								return;
							}
							satchel.detach(Dungeon.hero.belongings.backpack);
							rewarded = true;
							Sample.INSTANCE.play(Assets.Sounds.ITEM);

							if (index == 0) {
								Weapon w = Generator.randomWeapon();
								if (w != null) {
									w.cursed = false;
									if (w.level() < 1) w.upgrade();
									w.identify();
									giveReward(w);
								}
							} else if (index == 1) {
								Armor a = Generator.randomArmor();
								if (a != null) {
									a.cursed = false;
									if (a.level() < 1) a.upgrade();
									a.identify();
									giveReward(a);
								}
							} else {
								new Gold(Random.IntRange(80, 140)).doPickUp(Dungeon.hero, Dungeon.hero.pos);
								giveReward(Generator.random(Generator.Category.POTION));
								giveReward(Generator.random(Generator.Category.SCROLL));
							}
							GLog.p(Messages.get(LostAdventurerNPC.this, "thanks"));
						}
					});
				} else {
					String msg = Messages.get(LostAdventurerNPC.this, given ? "reminder" : "intro");
					given = true;
					GameScene.show(new WndQuest(LostAdventurerNPC.this, msg));
				}
			}
		});
		return true;
	}

	private void giveReward(Item item) {
		if (item == null) return;
		if (!item.collect(Dungeon.hero.belongings.backpack)) {
			Dungeon.level.drop(item, Dungeon.hero.pos).sprite.drop();
		}
	}

	/**
	 * Spawns at most once per run on Prison (7..9) or Caves (12..14) with 25% chance per eligible floor.
	 */
	public static void maybeSpawn(RegularLevel level, int npcCell, int mobCell) {
		if (Dungeon.isChallenged(com.shatteredpixel.shatteredpixeldungeon.Challenges.LONE_DELVER)) {
			return;
		}
		if (level == null || npcCell == -1 || mobCell == -1 || npcCell == mobCell) {
			return;
		}
		if (Dungeon.branch != 0 || Dungeon.bossLevel()) {
			return;
		}
		boolean eligibleFloor = (Dungeon.depth >= 7 && Dungeon.depth <= 9)
				|| (Dungeon.depth >= 12 && Dungeon.depth <= 14);
		if (!eligibleFloor) {
			return;
		}
		if (Dungeon.LimitedDrops.LOST_ADVENTURER_SPAWNED.count > 0) {
			return;
		}
		if (Random.Float() >= 0.25f) {
			return;
		}

		clearGrass(level, npcCell);
		clearGrass(level, mobCell);

		LostAdventurerNPC npc = new LostAdventurerNPC();
		npc.pos = npcCell;
		level.mobs.add(npc);

		BountyRaider raider = new BountyRaider();
		raider.pos = mobCell;
		level.mobs.add(raider);

		Dungeon.LimitedDrops.LOST_ADVENTURER_SPAWNED.count = 1;
	}

	private static void clearGrass(RegularLevel level, int cell) {
		if (level.map[cell] == Terrain.HIGH_GRASS || level.map[cell] == Terrain.FURROWED_GRASS) {
			level.map[cell] = Terrain.GRASS;
			level.losBlocking[cell] = false;
		}
	}

	private static final String GIVEN = "given";
	private static final String REWARDED = "rewarded";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(GIVEN, given);
		bundle.put(REWARDED, rewarded);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		given = bundle.getBoolean(GIVEN);
		rewarded = bundle.getBoolean(REWARDED);
	}

	public static class BountyRaider extends Mob {

		{
			spriteClass = Dungeon.depth <= 10 ? GuardSprite.class : BruteSprite.class;
			int d = Math.max(1, Dungeon.depth);
			HP = HT = 22 + d * 5;
			defenseSkill = 5 + d;
			EXP = 4 + d / 2;
			maxLvl = d + 6;
		}

		@Override
		public int damageRoll() {
			int d = Math.max(1, Dungeon.depth);
			return Random.NormalIntRange(4 + d, 8 + d * 2);
		}

		@Override
		public int attackSkill(Char target) {
			return 10 + Math.max(1, Dungeon.depth);
		}

		@Override
		public int drRoll() {
			return super.drRoll() + Random.NormalIntRange(0, 2 + Dungeon.depth / 3);
		}

		@Override
		public void die(Object cause) {
			super.die(cause);
			Dungeon.level.drop(new AdventurerSatchel(), pos).sprite.drop();
		}
	}
}
