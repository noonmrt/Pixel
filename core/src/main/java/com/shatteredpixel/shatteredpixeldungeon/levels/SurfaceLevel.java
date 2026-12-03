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
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampChronicle;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampHeroNPC;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampNoticeBoard;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampScholar;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.CampShopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.TrainingDummy;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.FlameParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Torch;
import com.shatteredpixel.shatteredpixeldungeon.items.food.Food;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfIntuition;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.Dart;
import com.shatteredpixel.shatteredpixeldungeon.levels.features.LevelTransition;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.ShadowCaster;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.noosa.Group;
import com.watabou.noosa.audio.Music;
import com.watabou.noosa.particles.Emitter;
import com.watabou.utils.Bundle;

public class SurfaceLevel extends Level {

	private static final int WIDTH = 27;
	private static final int HEIGHT = 25;

	private int spawnCell;
	private int campfireCell;
	private int crystalPedestalCell;

	private static final String SPAWN_CELL = "spawn_cell";
	private static final String CAMPFIRE_CELL = "campfire_cell";
	private static final String CRYSTAL_PEDESTAL_CELL = "crystal_pedestal_cell";

	{
		color1 = 0x5c8a3d;
		color2 = 0x8bc34a;
		viewDistance = ShadowCaster.MAX_DISTANCE;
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

	private void fillRect(int x1, int y1, int x2, int y2, int terrain) {
		for (int y = y1; y <= y2; y++) {
			for (int x = x1; x <= x2; x++) {
				map[cell(x, y)] = terrain;
			}
		}
	}

	private void buildCabin(int x1, int y1, int x2, int y2, int doorX, int doorY) {
		fillRect(x1, y1, x2, y2, Terrain.WALL);
		fillRect(x1 + 1, y1 + 1, x2 - 1, y2 - 1, Terrain.EMPTY_SP);
		map[cell(doorX, doorY)] = Terrain.DOOR;
	}

	@Override
	protected boolean build() {
		setSize(WIDTH, HEIGHT);

		// Outer border walls and grassy meadow interior
		fillRect(0, 0, WIDTH - 1, HEIGHT - 1, Terrain.GRASS);
		for (int x = 0; x < WIDTH; x++) {
			map[cell(x, 0)] = Terrain.WALL;
			map[cell(x, HEIGHT - 1)] = Terrain.WALL;
		}
		for (int y = 0; y < HEIGHT; y++) {
			map[cell(0, y)] = Terrain.WALL;
			map[cell(WIDTH - 1, y)] = Terrain.WALL;
		}

		// Decorative grass clusters near borders
		fillRect(1, 1, 1, 4, Terrain.HIGH_GRASS);
		fillRect(25, 1, 25, 4, Terrain.HIGH_GRASS);
		fillRect(1, 22, 3, 23, Terrain.HIGH_GRASS);
		fillRect(22, 21, 25, 23, Terrain.HIGH_GRASS);
		fillRect(15, 20, 18, 22, Terrain.FURROWED_GRASS);

		// 1. Northwest Wooden Cabin Shop (x=2..8, y=2..8)
		buildCabin(2, 2, 8, 8, 5, 8);
		map[cell(3, 3)] = Terrain.BOOKSHELF;
		map[cell(4, 3)] = Terrain.BOOKSHELF;
		map[cell(6, 3)] = Terrain.BOOKSHELF;
		map[cell(7, 3)] = Terrain.BOOKSHELF;

		// 2. Northeast Adventurer's Cabin (x=18..24, y=2..8)
		buildCabin(18, 2, 24, 8, 21, 8);
		map[cell(19, 3)] = Terrain.BOOKSHELF;
		map[cell(20, 3)] = Terrain.BOOKSHELF;
		map[cell(22, 3)] = Terrain.BOOKSHELF;
		map[cell(23, 3)] = Terrain.BOOKSHELF;
		map[cell(21, 4)] = Terrain.PEDESTAL;
		map[cell(19, 7)] = Terrain.REGION_DECO_ALT;
		int atticStair = cell(23, 7);
		map[atticStair] = Terrain.ENTRANCE_SP;
		transitions.add(new LevelTransition(
				this,
				atticStair,
				LevelTransition.Type.BRANCH_ENTRANCE,
				0,
				1,
				LevelTransition.Type.BRANCH_EXIT));

		// 3. North Center Dungeon Entrance Avenue (x=12..14, y=2..10)
		fillRect(12, 2, 14, 10, Terrain.EMPTY_SP);
		int exitCell = cell(13, 3);
		map[exitCell] = Terrain.EXIT;
		transitions.add(new LevelTransition(
				this,
				exitCell,
				LevelTransition.Type.REGULAR_EXIT,
				1,
				0,
				LevelTransition.Type.SURFACE));
		map[cell(11, 4)] = Terrain.STATUE_SP;
		map[cell(15, 4)] = Terrain.STATUE_SP;

		// 4. Central Campfire Plaza (x=10..16, y=10..16)
		fillRect(10, 10, 16, 16, Terrain.EMPTY_SP);
		campfireCell = cell(13, 13);
		map[campfireCell] = Terrain.EMBERS;
		spawnCell = cell(13, 15);

		// Connecting paths from plaza to cabins and training yard
		fillRect(5, 9, 5, 11, Terrain.EMPTY_SP);
		fillRect(6, 11, 9, 11, Terrain.EMPTY_SP);
		fillRect(21, 9, 21, 11, Terrain.EMPTY_SP);
		fillRect(17, 14, 18, 15, Terrain.EMPTY_SP);
		fillRect(8, 18, 10, 18, Terrain.EMPTY_SP);

		// 5. Forest Pond (x=3..6, y=10..12)
		fillRect(3, 10, 6, 12, Terrain.WATER);
		map[cell(2, 10)] = Terrain.HIGH_GRASS;
		map[cell(2, 11)] = Terrain.HIGH_GRASS;
		map[cell(2, 12)] = Terrain.HIGH_GRASS;

		// 6. Southwest Scholar's Tent (x=2..8, y=16..21, open east)
		fillRect(2, 16, 8, 21, Terrain.BARRICADE);
		fillRect(3, 17, 7, 20, Terrain.EMPTY_SP);
		map[cell(8, 18)] = Terrain.EMPTY_SP;
		map[cell(8, 19)] = Terrain.EMPTY_SP;
		map[cell(3, 17)] = Terrain.BOOKSHELF;
		crystalPedestalCell = cell(4, 18);
		map[crystalPedestalCell] = Terrain.PEDESTAL;

		// 7. South Traveler's Tent (x=10..14, y=19..22, open north)
		fillRect(10, 19, 14, 22, Terrain.BARRICADE);
		fillRect(11, 19, 13, 21, Terrain.EMPTY_SP);

		// 8. East Fenced Training Yard (x=19..24, y=12..18)
		fillRect(19, 12, 24, 18, Terrain.BARRICADE);
		fillRect(19, 13, 23, 17, Terrain.EMPTY_DECO);

		return true;
	}

	@Override
	public int entrance() {
		return spawnCell;
	}

	@Override
	public Mob createMob() {
		return null;
	}

	private int spotForHero(HeroClass cls) {
		switch (cls) {
			case WARRIOR:
				return cell(20, 14);
			case DUELIST:
				return cell(20, 16);
			case MAGE:
				return cell(6, 17);
			case ROGUE:
				return cell(18, 9);
			case HUNTRESS:
				return cell(7, 11);
			case CLERIC:
			default:
				return cell(11, 14);
		}
	}

	@Override
	protected void createMobs() {
		CampShopkeeper shopkeeper = new CampShopkeeper();
		shopkeeper.pos = cell(5, 4);
		mobs.add(shopkeeper);

		CampScholar scholar = new CampScholar();
		scholar.pos = cell(5, 18);
		mobs.add(scholar);

		CampNoticeBoard board = new CampNoticeBoard();
		board.pos = cell(10, 13);
		mobs.add(board);

		CampChronicle chronicle = new CampChronicle();
		chronicle.pos = cell(21, 5);
		mobs.add(chronicle);

		TrainingDummy dummy = new TrainingDummy();
		dummy.pos = cell(22, 15);
		mobs.add(dummy);

		HeroClass playerClass = Dungeon.hero != null ? Dungeon.hero.heroClass : null;
		for (HeroClass cls : HeroClass.values()) {
			if (cls == playerClass) {
				continue;
			}
			CampHeroNPC npc = new CampHeroNPC();
			npc.heroClass = cls;
			npc.pos = spotForHero(cls);
			mobs.add(npc);
		}
	}

	@Override
	public Actor addRespawner() {
		return null;
	}

	private void dropForSale(Item item, int pos) {
		Heap heap = drop(item, pos);
		if (heap != null) {
			heap.type = Heap.Type.FOR_SALE;
		}
	}

	@Override
	protected void createItems() {
		dropForSale(new Torch(), cell(3, 5));
		dropForSale(new Food(), cell(4, 5));
		dropForSale(new ScrollOfIdentify(), cell(6, 5));
		dropForSale(new StoneOfIntuition(), cell(7, 5));
		dropForSale(new Dart().quantity(2), cell(5, 6));
	}

	@Override
	public int randomRespawnCell(Char ch) {
		return spawnCell;
	}

	@Override
	public String tileName(int tile) {
		if (tile == Terrain.ENTRANCE_SP) {
			return Messages.get(SurfaceLevel.class, "attic_stair_name");
		}
		return super.tileName(tile);
	}

	@Override
	public String tileDesc(int tile) {
		if (tile == Terrain.ENTRANCE_SP) {
			return Messages.get(SurfaceLevel.class, "attic_stair_desc");
		}
		return super.tileDesc(tile);
	}

	@Override
	public Group addVisuals() {
		super.addVisuals();
		if (campfireCell > 0 && campfireCell < length()) {
			Emitter emitter = new Emitter();
			emitter.pos(DungeonTilemap.tileCenterToWorld(campfireCell));
			emitter.pour(FlameParticle.FACTORY, 0.15f);
			visuals.add(emitter);
		}
		if (crystalPedestalCell > 0 && crystalPedestalCell < length()) {
			Emitter crystalGlow = new Emitter();
			crystalGlow.pos(DungeonTilemap.tileCenterToWorld(crystalPedestalCell));
			crystalGlow.pour(Speck.factory(Speck.LIGHT), 0.6f);
			visuals.add(crystalGlow);
		}
		return visuals;
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(SPAWN_CELL, spawnCell);
		bundle.put(CAMPFIRE_CELL, campfireCell);
		bundle.put(CRYSTAL_PEDESTAL_CELL, crystalPedestalCell);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		spawnCell = bundle.getInt(SPAWN_CELL);
		campfireCell = bundle.getInt(CAMPFIRE_CELL);
		crystalPedestalCell = bundle.getInt(CRYSTAL_PEDESTAL_CELL);
	}
}
