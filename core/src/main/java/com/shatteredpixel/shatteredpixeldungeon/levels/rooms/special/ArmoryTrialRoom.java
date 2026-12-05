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

package com.shatteredpixel.shatteredpixeldungeon.levels.rooms.special;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CampSteleSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.StatueSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

import java.util.ArrayList;

/**
 * An ancient armory trial room: touching the central stele awakens 2-3 stone guardians.
 * Defeating all guardians awards an identified upgraded weapon and missile supplies.
 */
public class ArmoryTrialRoom extends SpecialRoom {

	@Override
	public int minWidth() { return 6; }

	@Override
	public int minHeight() { return 6; }

	@Override
	public void paint(Level level) {
		Painter.fill(level, this, Terrain.WALL);
		Painter.fill(level, this, 1, Terrain.EMPTY_SP);

		Painter.set(level, left + 1, top + 1, Terrain.STATUE_SP);
		Painter.set(level, right - 1, top + 1, Terrain.STATUE_SP);
		Painter.set(level, left + 1, bottom - 1, Terrain.STATUE_SP);
		Painter.set(level, right - 1, bottom - 1, Terrain.STATUE_SP);

		Point c = center();
		ArmoryTrialStele stele = new ArmoryTrialStele();
		stele.pos = level.pointToCell(c);
		level.mobs.add(stele);

		entrance().set(Door.Type.REGULAR);
	}

	public static class ArmoryTrialStele extends NPC {

		{
			spriteClass = CampSteleSprite.class;
			properties.add(Property.IMMOVABLE);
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
					GameScene.show(new WndOptions(
							sprite(),
							Messages.titleCase(name()),
							Messages.get(ArmoryTrialStele.this, "prompt"),
							Messages.get(ArmoryTrialStele.this, "opt_start"),
							Messages.get(ArmoryTrialStele.this, "opt_cancel")
					) {
						@Override
						protected void onSelect(int index) {
							if (index == 0) {
								beginTrial();
							}
						}
					});
				}
			});
			return true;
		}

		private void beginTrial() {
			ArrayList<Integer> spawnCells = new ArrayList<>();
			for (int offset : PathFinder.NEIGHBOURS8) {
				int cell = pos + offset;
				if (Dungeon.level.passable[cell] && Actor.findChar(cell) == null) {
					spawnCells.add(cell);
				}
			}
			Random.shuffle(spawnCells);

			int count = Dungeon.depth <= 5 ? 2 : 3;
			count = Math.min(count, spawnCells.size());
			if (count <= 0) {
				return;
			}

			Sample.INSTANCE.play(Assets.Sounds.ROCKS);
			CellEmitter.get(pos).burst(Speck.factory(Speck.ROCK), 10);

			destroy();
			if (sprite != null) {
				sprite.killAndErase();
			}

			for (int i = 0; i < count; i++) {
				TrialGuardian g = new TrialGuardian();
				g.pos = spawnCells.get(i);
				g.state = g.HUNTING;
				GameScene.add(g);
				CellEmitter.get(g.pos).burst(Speck.factory(Speck.DUST), 6);
			}

			GLog.w(Messages.get(this, "awakened"));
		}
	}

	public static class TrialGuardian extends Mob {

		{
			spriteClass = StatueSprite.class;
			properties.add(Property.INORGANIC);

			int d = Math.max(1, Dungeon.depth);
			HP = HT = 18 + d * 6;
			defenseSkill = 4 + d;
			EXP = 2 + d / 3;
			maxLvl = d + 6;
		}

		@Override
		public int damageRoll() {
			int d = Math.max(1, Dungeon.depth);
			return Random.NormalIntRange(3 + d, 6 + d * 2);
		}

		@Override
		public int attackSkill(Char target) {
			return 9 + Math.max(1, Dungeon.depth);
		}

		@Override
		public int drRoll() {
			return super.drRoll() + Random.NormalIntRange(0, 2 + Dungeon.depth / 3);
		}

		@Override
		public void die(Object cause) {
			super.die(cause);

			for (Mob m : Dungeon.level.mobs) {
				if (m != this && m instanceof TrialGuardian && m.isAlive()) {
					return;
				}
			}

			Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
			CellEmitter.get(pos).burst(Speck.factory(Speck.STAR), 12);

			Weapon reward = Generator.randomWeapon();
			if (reward != null) {
				reward.cursed = false;
				if (reward.level() < 1) {
					reward.upgrade(Random.Int(2) == 0 ? 2 : 1);
				}
				reward.identify();
				Dungeon.level.drop(reward, pos).sprite.drop();
			}

			Item missile = Generator.random(Generator.Category.MISSILE);
			if (missile != null) {
				Dungeon.level.drop(missile, pos).sprite.drop();
			}

			GLog.p(Messages.get(this, "victory"));
		}
	}
}
