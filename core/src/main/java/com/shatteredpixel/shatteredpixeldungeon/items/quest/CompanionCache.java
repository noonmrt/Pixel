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
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bless;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Gold;
import com.shatteredpixel.shatteredpixeldungeon.items.Heap;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.food.SmallRation;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfHaste;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.PotionOfPurity;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.Scroll;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfRecharging;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfAugmentation;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfBlink;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfClairvoyance;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.ThrowingKnife;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.Dart;
import com.shatteredpixel.shatteredpixeldungeon.levels.RegularLevel;
import com.shatteredpixel.shatteredpixeldungeon.levels.Terrain;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.Locale;

/**
 * A hidden supply cache & note left behind by one of the other surface camp heroes.
 */
public class CompanionCache extends Item {

	private static final ItemSprite.Glowing GLOW = new ItemSprite.Glowing(0xFFBB44, 0.75f);

	private static final String COMPANION = "companion";
	private static final String REGION = "region";

	public HeroClass companion = HeroClass.WARRIOR;
	public int region = 1;

	{
		image = ItemSpriteSheet.COMPANION_CACHE;
		unique = true;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return GLOW;
	}

	@Override
	public boolean isUpgradable() {
		return false;
	}

	@Override
	public boolean isIdentified() {
		return true;
	}

	@Override
	public String name() {
		String key = (companion != null ? companion : HeroClass.WARRIOR).name().toLowerCase(Locale.ENGLISH);
		return Messages.get(this, key + "_name");
	}

	@Override
	public String desc() {
		String key = (companion != null ? companion : HeroClass.WARRIOR).name().toLowerCase(Locale.ENGLISH);
		return Messages.get(this, key + "_desc");
	}

	@Override
	public boolean doPickUp(Hero hero, int pos) {
		HeroClass cls = companion != null ? companion : HeroClass.WARRIOR;
		Dungeon.LimitedDrops.COMPANION_CACHE_FOUND_HEROES.count |= (1 << cls.ordinal());

		Sample.INSTANCE.play(Assets.Sounds.ITEM);
		CellEmitter.get(pos).burst(Speck.factory(Speck.STAR), 8);

		grantSupplies(hero, pos, cls);

		final String title = Messages.titleCase(name());
		final String key = cls.name().toLowerCase(Locale.ENGLISH);
		String letter = Messages.get(this, key + "_letter");
		if (region >= 3) {
			letter += "\n\n" + Messages.get(this, "deep_postscript");
		}
		final String finalBody = letter;
		final ItemSprite icon = new ItemSprite(this);

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				GameScene.show(new WndTitledMessage(icon, title, finalBody));
			}
		});

		GLog.p(Messages.get(this, "found", name()));
		hero.spendAndNext(pickupDelay());
		return true;
	}

	private void grantSupplies(Hero hero, int pos, HeroClass cls) {
		switch (cls) {
			case WARRIOR:
				giveItem(hero, pos, new SmallRation());
				giveItem(hero, pos, new ThrowingKnife().quantity(2));
				giveItem(hero, pos, new StoneOfBlink());
				break;
			case MAGE: {
				Scroll s;
				switch (Random.Int(3)) {
					case 0:
						s = new ScrollOfIdentify();
						break;
					case 1:
						s = new ScrollOfRecharging();
						break;
					default:
						s = new ScrollOfTeleportation();
						break;
				}
				s.identify();
				giveItem(hero, pos, s);
				Dungeon.energy += 4;
				GLog.p(Messages.get(this, "energy_gain", 4));
				break;
			}
			case ROGUE:
				giveItem(hero, pos, new StoneOfClairvoyance());
				new Gold(Random.IntRange(35, 65)).doPickUp(hero, pos);
				break;
			case HUNTRESS:
				giveItem(hero, pos, Generator.random(Generator.Category.SEED));
				giveItem(hero, pos, Generator.random(Generator.Category.SEED));
				giveItem(hero, pos, new Dart().quantity(2));
				break;
			case DUELIST:
				giveItem(hero, pos, new StoneOfAugmentation());
				PotionOfHaste haste = new PotionOfHaste();
				haste.identify();
				giveItem(hero, pos, haste);
				break;
			case CLERIC:
				PotionOfPurity purity = new PotionOfPurity();
				purity.identify();
				giveItem(hero, pos, purity);
				Buff.affect(hero, Bless.class, 30f);
				GLog.p(Messages.get(this, "blessed"));
				break;
		}
	}

	private void giveItem(Hero hero, int pos, Item item) {
		if (item == null) {
			return;
		}
		if (!item.collect(hero.belongings.backpack)) {
			Dungeon.level.drop(item, pos).sprite.drop();
		}
	}

	public static boolean hasFound(HeroClass cls) {
		if (cls == null) {
			return false;
		}
		return (Dungeon.LimitedDrops.COMPANION_CACHE_FOUND_HEROES.count & (1 << cls.ordinal())) != 0;
	}

	/**
	 * Attempts to spawn a hidden companion cache in normal non-boss dungeon floors (depths 2..19).
	 * At most 1 per region and 2 per run.
	 */
	public static void maybeSpawn(RegularLevel level, int cell) {
		if (Dungeon.isChallenged(com.shatteredpixel.shatteredpixeldungeon.Challenges.LONE_DELVER)) {
			return;
		}
		if (level == null || cell == -1 || Dungeon.branch != 0 || Dungeon.bossLevel()) {
			return;
		}
		if (Dungeon.depth < 2 || Dungeon.depth > 19) {
			return;
		}
		if (Dungeon.LimitedDrops.COMPANION_CACHE_COUNT.count >= 2) {
			return;
		}

		int region = 1 + (Dungeon.depth - 1) / 5; // 1: Sewers, 2: Prison, 3: Caves, 4: City
		if ((Dungeon.LimitedDrops.COMPANION_CACHE_REGIONS.count & (1 << region)) != 0) {
			return;
		}

		if (Random.Float() >= 0.30f) {
			return;
		}

		ArrayList<HeroClass> candidates = new ArrayList<>();
		HeroClass playerClass = Dungeon.hero != null ? Dungeon.hero.heroClass : null;
		for (HeroClass cls : HeroClass.values()) {
			if (cls == playerClass) {
				continue;
			}
			if ((Dungeon.LimitedDrops.COMPANION_CACHE_SPAWNED_HEROES.count & (1 << cls.ordinal())) != 0) {
				continue;
			}
			candidates.add(cls);
		}
		if (candidates.isEmpty()) {
			return;
		}

		if (level.map[cell] == Terrain.HIGH_GRASS || level.map[cell] == Terrain.FURROWED_GRASS) {
			level.map[cell] = Terrain.GRASS;
			level.losBlocking[cell] = false;
		}

		HeroClass chosen = Random.element(candidates);
		CompanionCache cache = new CompanionCache();
		cache.companion = chosen;
		cache.region = region;

		level.drop(cache, cell).type = Heap.Type.HEAP;

		Dungeon.LimitedDrops.COMPANION_CACHE_COUNT.count++;
		Dungeon.LimitedDrops.COMPANION_CACHE_REGIONS.count |= (1 << region);
		Dungeon.LimitedDrops.COMPANION_CACHE_SPAWNED_HEROES.count |= (1 << chosen.ordinal());
	}

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		if (companion != null) {
			bundle.put(COMPANION, companion);
		}
		bundle.put(REGION, region);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(COMPANION)) {
			companion = bundle.getEnum(COMPANION, HeroClass.class);
		}
		if (bundle.contains(REGION)) {
			region = bundle.getInt(REGION);
		}
	}
}
