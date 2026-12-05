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

package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.SparkParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.Potion;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.utils.Bundle;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;

/**
 * Permanent run-long roguelike perk chosen at the surface camp (3-choose-1).
 */
public class HeroPerk extends Buff {

	public enum Perk {
		AMBUSH_RECOVERY,
		EXECUTIONER,
		IRON_SHOCK,
		DODGE_COUNTER,
		PLAGUE_SPREAD,
		LAST_STAND,
		ALCHEMIC_BLADE,
		FIELD_EXTRACTION,
		HEARTY_VIGOR
	}

	{
		type = buffType.POSITIVE;
		revivePersists = true;
	}

	public Perk perk = Perk.AMBUSH_RECOVERY;
	public int alchemicTurns = 0;
	public int vigorTurns = 0;
	public int killCounter = 0;
	private int tickCounter = 0;

	public static boolean has(Perk p) {
		if (Dungeon.hero == null) return false;
		HeroPerk hp = Dungeon.hero.buff(HeroPerk.class);
		return hp != null && hp.perk == p;
	}

	public static HeroPerk get() {
		return Dungeon.hero != null ? Dungeon.hero.buff(HeroPerk.class) : null;
	}

	public static ArrayList<Perk> getOfferedPerks() {
		ArrayList<Perk> result = new ArrayList<>();
		int mask = Dungeon.LimitedDrops.HERO_PERK_OFFERED.count;
		if (mask == 0) {
			ArrayList<Perk> pool = new ArrayList<>();
			Collections.addAll(pool, Perk.values());
			Random.shuffle(pool);
			for (int i = 0; i < 3 && i < pool.size(); i++) {
				Perk p = pool.get(i);
				mask |= (1 << p.ordinal());
				result.add(p);
			}
			Dungeon.LimitedDrops.HERO_PERK_OFFERED.count = mask;
		} else {
			for (Perk p : Perk.values()) {
				if ((mask & (1 << p.ordinal())) != 0) {
					result.add(p);
				}
			}
		}
		return result;
	}

	public static String perkName(Perk p) {
		return Messages.get(HeroPerk.class, p.name().toLowerCase(Locale.ENGLISH) + "_name");
	}

	public static String perkDesc(Perk p) {
		return Messages.get(HeroPerk.class, p.name().toLowerCase(Locale.ENGLISH) + "_desc");
	}

	@Override
	public int icon() {
		return BuffIndicator.UPGRADE;
	}

	@Override
	public void tintIcon(Image icon) {
		icon.hardlight(0xFFD54F);
	}

	@Override
	public String iconTextDisplay() {
		if (perk == Perk.ALCHEMIC_BLADE && alchemicTurns > 0) {
			return Integer.toString(alchemicTurns);
		} else if (perk == Perk.HEARTY_VIGOR && vigorTurns > 0) {
			return Integer.toString(vigorTurns);
		} else if (perk == Perk.FIELD_EXTRACTION) {
			return killCounter + "/12";
		}
		return "";
	}

	@Override
	public String name() {
		return perkName(perk);
	}

	@Override
	public String desc() {
		String base = perkDesc(perk);
		if (perk == Perk.ALCHEMIC_BLADE && alchemicTurns > 0) {
			base += "\n\n" + Messages.get(this, "alchemic_active", alchemicTurns);
		} else if (perk == Perk.HEARTY_VIGOR && vigorTurns > 0) {
			base += "\n\n" + Messages.get(this, "vigor_active", vigorTurns);
		} else if (perk == Perk.FIELD_EXTRACTION) {
			base += "\n\n" + Messages.get(this, "extract_progress", killCounter, 12);
		}
		return base;
	}

	@Override
	public boolean act() {
		tickCounter++;
		if (alchemicTurns > 0) {
			alchemicTurns--;
		}
		if (vigorTurns > 0) {
			vigorTurns--;
			if (tickCounter % 4 == 0 && target.HP < target.HT) {
				target.HP = Math.min(target.HT, target.HP + 1);
				if (target.sprite != null) {
					target.sprite.showStatus(CharSprite.POSITIVE, "+1");
				}
			}
		}
		spend(TICK);
		return true;
	}

	public void onPotionDrunk() {
		if (perk == Perk.ALCHEMIC_BLADE) {
			alchemicTurns = 15;
			GLog.p(Messages.get(this, "alchemic_proc"));
		}
	}

	public void onFoodEaten() {
		if (perk == Perk.HEARTY_VIGOR) {
			vigorTurns = 20;
			GLog.p(Messages.get(this, "vigor_proc"));
		}
	}

	public int onAttackProc(Char enemy, int damage) {
		if (perk == Perk.ALCHEMIC_BLADE && alchemicTurns > 0 && enemy != null && enemy.isAlive()) {
			switch (Random.Int(4)) {
				case 0:
					Buff.affect(enemy, Burning.class).reignite(enemy, 3f);
					break;
				case 1:
					Buff.prolong(enemy, Chill.class, 3f);
					break;
				case 2:
					Buff.affect(enemy, Poison.class).set(2 + Dungeon.depth / 3f);
					break;
				default:
					int shock = 2 + Dungeon.depth / 3;
					damage += shock;
					if (enemy.sprite != null) {
						CellEmitter.center(enemy.pos).burst(SparkParticle.FACTORY, 4);
					}
					break;
			}
		}
		return damage;
	}

	public void onEnemyKilled(Char mob) {
		if (perk == Perk.FIELD_EXTRACTION) {
			killCounter++;
			if (killCounter >= 12) {
				killCounter = 0;
				Dungeon.energy += 2;
				GLog.p(Messages.get(this, "extract_energy"));
				identifyOneConsumable();
			}
		} else if (perk == Perk.PLAGUE_SPREAD && mob != null) {
			Poison p = mob.buff(Poison.class);
			Burning burn = mob.buff(Burning.class);
			Bleeding bleed = mob.buff(Bleeding.class);
			if (p != null || burn != null || bleed != null) {
				for (int n : PathFinder.NEIGHBOURS8) {
					Char adj = Actor.findChar(mob.pos + n);
					if (adj != null && adj.alignment == Char.Alignment.ENEMY && adj.isAlive()) {
						if (p != null) Buff.affect(adj, Poison.class).set(Math.max(2f, p.visualcooldown() * 0.6f));
						if (burn != null) Buff.affect(adj, Burning.class).reignite(adj, 3f);
						if (bleed != null) Buff.affect(adj, Bleeding.class).set(Math.max(2f, bleed.level() * 0.6f));
					}
				}
			}
		}
	}

	private void identifyOneConsumable() {
		if (!(target instanceof Hero)) return;
		ArrayList<Item> candidates = new ArrayList<>();
		for (Item item : ((Hero) target).belongings.backpack) {
			if ((item instanceof Potion || item instanceof Scroll) && !item.isIdentified()) {
				candidates.add(item);
			}
		}
		if (!candidates.isEmpty()) {
			Item chosen = Random.element(candidates);
			chosen.identify();
			GLog.p(Messages.get(this, "extract_id", chosen.name()));
		}
	}

	private static final String PERK_KEY = "perk";
	private static final String ALCH_TURNS = "alchemic_turns";
	private static final String VIGOR_TURNS = "vigor_turns";
	private static final String KILL_CNT = "kill_counter";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(PERK_KEY, perk);
		bundle.put(ALCH_TURNS, alchemicTurns);
		bundle.put(VIGOR_TURNS, vigorTurns);
		bundle.put(KILL_CNT, killCounter);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(PERK_KEY)) {
			perk = bundle.getEnum(PERK_KEY, Perk.class);
		}
		alchemicTurns = bundle.getInt(ALCH_TURNS);
		vigorTurns = bundle.getInt(VIGOR_TURNS);
		killCounter = bundle.getInt(KILL_CNT);
	}
}
