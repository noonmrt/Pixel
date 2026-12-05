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

import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Eye;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.NPC;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.levels.painters.Painter;
import com.shatteredpixel.shatteredpixeldungeon.levels.rooms.standard.EmptyRoom;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.SentrySprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Point;
import com.watabou.utils.Random;

/**
 * A trapped ancient mausoleum corridor guarded by a stone mechanism.
 * Guarantees a Potion of Haste spawns on the floor so players can sprint through.
 */
public class MausoleumRoom extends SpecialRoom {

	@Override
	public int minWidth() { return 7; }

	@Override
	public int minHeight() { return 7; }

	@Override
	public void paint(Level level) {
		Painter.fill(level, this, Terrain.WALL);
		Painter.fill(level, this, 1, Terrain.EMPTY_SP);

		Door entrance = entrance();
		Point center;
		do {
			center = center();
		} while (center.x == entrance.x || center.y == entrance.y);

		Point wardPos = new Point();
		Point chestPos = new Point();

		if (entrance.x == left) {
			wardPos.set(right - 1, center.y);
			Painter.fill(level, left + 1, top + 1, 1, height() - 2, Terrain.EMPTY);
			if (entrance.y > center.y) {
				chestPos.set(right - 1, top + 1);
			} else {
				chestPos.set(right - 1, bottom - 1);
			}
			for (int x = right - 2; x > left + 1; x--) {
				Painter.set(level, x, center.y, Terrain.STATUE_SP);
			}
		} else if (entrance.x == right) {
			wardPos.set(left + 1, center.y);
			Painter.fill(level, right - 1, top + 1, 1, height() - 2, Terrain.EMPTY);
			if (entrance.y > center.y) {
				chestPos.set(left + 1, top + 1);
			} else {
				chestPos.set(left + 1, bottom - 1);
			}
			for (int x = left + 2; x < right - 1; x++) {
				Painter.set(level, x, center.y, Terrain.STATUE_SP);
			}
		} else if (entrance.y == top) {
			wardPos.set(center.x, bottom - 1);
			Painter.fill(level, left + 1, top + 1, width() - 2, 1, Terrain.EMPTY);
			if (entrance.x > center.x) {
				chestPos.set(left + 1, bottom - 1);
			} else {
				chestPos.set(right - 1, bottom - 1);
			}
			for (int y = bottom - 2; y > top + 1; y--) {
				Painter.set(level, center.x, y, Terrain.STATUE_SP);
			}
		} else if (entrance.y == bottom) {
			wardPos.set(center.x, top + 1);
			Painter.fill(level, left + 1, bottom - 1, width() - 2, 1, Terrain.EMPTY);
			if (entrance.x > center.x) {
				chestPos.set(left + 1, top + 1);
			} else {
				chestPos.set(right - 1, top + 1);
			}
			for (int y = top + 2; y < bottom - 1; y++) {
				Painter.set(level, center.x, y, Terrain.STATUE_SP);
			}
		}

		// Ensure chest tile is safe to stand on once reached
		Painter.set(level, chestPos, Terrain.EMPTY);
		level.drop(prize(), level.pointToCell(chestPos)).type = Heap.Type.CHEST;

		MausoleumWard ward = new MausoleumWard();
		ward.pos = level.pointToCell(wardPos);
		ward.room = new EmptyRoom();
		ward.room.set(this);
		level.mobs.add(ward);

		entrance.set(Door.Type.REGULAR);
		level.addItemToSpawn(new PotionOfHaste());
	}

	private static Item prize() {
		Item i;
		switch (Random.Int(3)) {
			case 0:
				i = Generator.randomWeapon();
				if (i instanceof Weapon && ((Weapon) i).level() < 1) {
					i.upgrade();
				}
				break;
			case 1:
				i = Generator.randomArmor();
				if (i instanceof Armor && ((Armor) i).level() < 1) {
					i.upgrade();
				}
				break;
			default:
				i = Generator.random(Generator.Category.RING);
				break;
		}
		i.cursed = false;
		i.identify();
		return i;
	}

	public static class MausoleumWard extends NPC {

		{
			spriteClass = SentrySprite.Red.class;
			properties.add(Property.IMMOVABLE);
		}

		private float chargeDelay = 0.85f;
		private EmptyRoom room;

		@Override
		protected boolean act() {
			if (fieldOfView == null || fieldOfView.length != Dungeon.level.length()) {
				fieldOfView = new boolean[Dungeon.level.length()];
			}
			Dungeon.level.updateFieldOfView(this, fieldOfView);

			if (properties().contains(Property.IMMOVABLE)) {
				throwItems();
			}

			if (Dungeon.hero != null && room != null) {
				if (fieldOfView[Dungeon.hero.pos]
						&& Dungeon.level.map[Dungeon.hero.pos] == Terrain.EMPTY_SP
						&& room.inside(Dungeon.level.cellToPoint(Dungeon.hero.pos))
						&& !Dungeon.hero.belongings.lostInventory()) {

					if (chargeDelay > 0.001f) {
						if (chargeDelay >= 0.84f) {
							((SentrySprite) sprite).charge();
						}
						chargeDelay -= Dungeon.hero.cooldown();
						if (Dungeon.hero.cooldown() >= 0.34f) {
							Dungeon.hero.interrupt();
						}
					}

					if (chargeDelay <= 0.001f) {
						chargeDelay = 0.9f;
						sprite.zap(Dungeon.hero.pos);
						((SentrySprite) sprite).charge();
					}

					spend(Dungeon.hero.cooldown());
					return true;
				} else {
					chargeDelay = 0.85f;
					sprite.idle();
				}
				spend(Dungeon.hero.cooldown());
			} else {
				spend(1f);
			}
			return true;
		}

		public void onZapComplete() {
			if (hit(this, Dungeon.hero, true)) {
				Dungeon.hero.damage(Random.NormalIntRange(2 + Dungeon.depth / 2, 5 + Dungeon.depth), new Eye.DeathGaze());
				if (!Dungeon.hero.isAlive()) {
					Badges.validateDeathFromEnemyMagic();
					Dungeon.fail(this);
					GLog.n(Messages.capitalize(Messages.get(Char.class, "kill", name())));
				}
			} else {
				Dungeon.hero.sprite.showStatus(CharSprite.NEUTRAL, Dungeon.hero.defenseVerb());
			}
		}

		@Override
		public CharSprite sprite() {
			SentrySprite s = (SentrySprite) super.sprite();
			if (chargeDelay < 0.84f) {
				s.charge();
			}
			return s;
		}

		@Override
		public int attackSkill(Char target) {
			return 22 + Dungeon.depth * 2;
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

		private static final String CHARGE = "charge_delay";
		private static final String ROOM = "room";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(CHARGE, chargeDelay);
			bundle.put(ROOM, room);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			chargeDelay = bundle.getFloat(CHARGE);
			room = (EmptyRoom) bundle.get(ROOM);
		}
	}
}
