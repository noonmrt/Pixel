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

package com.shatteredpixel.shatteredpixeldungeon.levels;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.TrainingDummy;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfStrength;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfUpgrade;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.OverclockShard;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.CrystalBlade;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.LeylineHalberd;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.watabou.noosa.audio.Music;

public class AtticLevel extends Level {

	private static final int WIDTH = 15;
	private static final int HEIGHT = 13;

	{
		color1 = 0x5c4430;
		color2 = 0x3b2a1c;
	}

	@Override
	public String tilesTex() {
		return Assets.Environment.TILES_SEWERS;
	}

	@Override
	public String waterTex() {
		return Assets.Environment.WATER_SEWERS;
	}

	@Override
	public void playLevelMusic() {
		Music.INSTANCE.play(Assets.Music.THEME_1, true);
	}

	private int cell(int x, int y) {
		return y * WIDTH + x;
	}

	@Override
	protected boolean build() {
		setSize(WIDTH, HEIGHT);

		for (int y = 0; y < HEIGHT; y++) {
			for (int x = 0; x < WIDTH; x++) {
				if (x == 0 || x == WIDTH - 1 || y == 0 || y == HEIGHT - 1) {
					map[cell(x, y)] = Terrain.WALL;
				} else {
					map[cell(x, y)] = Terrain.EMPTY_SP;
				}
			}
		}

		// Cozy attic bookshelves & corner pillars
		for (int x = 2; x <= 12; x++) {
			if (x != 4 && x != 7 && x != 10) {
				map[cell(x, 1)] = Terrain.BOOKSHELF;
			}
		}
		map[cell(2, 2)] = Terrain.STATUE_SP;
		map[cell(12, 2)] = Terrain.STATUE_SP;
		map[cell(2, 10)] = Terrain.REGION_DECO_ALT;
		map[cell(12, 10)] = Terrain.REGION_DECO_ALT;

		// 3 Showcase Pedestals for mod weapons & overclock shard
		map[cell(4, 4)] = Terrain.PEDESTAL;
		map[cell(7, 4)] = Terrain.PEDESTAL;
		map[cell(10, 4)] = Terrain.PEDESTAL;

		// Supply pedestals for quick testing
		map[cell(4, 8)] = Terrain.PEDESTAL;
		map[cell(10, 8)] = Terrain.PEDESTAL;

		// Stairs back down to the surface camp
		int downStairs = cell(7, 10);
		map[downStairs] = Terrain.EXIT;
		transitions.add(new LevelTransition(
				this,
				downStairs,
				LevelTransition.Type.BRANCH_EXIT,
				0,
				0,
				LevelTransition.Type.BRANCH_ENTRANCE));

		return true;
	}

	@Override
	protected void createMobs() {
		TrainingDummy dummy = new TrainingDummy();
		dummy.pos = cell(7, 7);
		mobs.add(dummy);
	}

	@Override
	public Actor addRespawner() {
		return null;
	}

	@Override
	protected void createItems() {
		drop(new CrystalBlade().identify(), cell(4, 4));
		drop(new OverclockShard().quantity(2), cell(7, 4));
		drop(new LeylineHalberd().identify(), cell(10, 4));

		drop(new PotionOfStrength().quantity(2).identify(), cell(4, 8));
		drop(new ScrollOfUpgrade().quantity(2).identify(), cell(10, 8));
	}

	@Override
	public int randomRespawnCell(Char ch) {
		return cell(7, 9);
	}

	@Override
	public String tileName(int tile) {
		switch (tile) {
			case Terrain.PEDESTAL:
				return Messages.get(AtticLevel.class, "pedestal_name");
			case Terrain.EXIT:
				return Messages.get(AtticLevel.class, "exit_name");
			default:
				return super.tileName(tile);
		}
	}

	@Override
	public String tileDesc(int tile) {
		switch (tile) {
			case Terrain.PEDESTAL:
				return Messages.get(AtticLevel.class, "pedestal_desc");
			case Terrain.EXIT:
				return Messages.get(AtticLevel.class, "exit_desc");
			default:
				return super.tileDesc(tile);
		}
	}
}
