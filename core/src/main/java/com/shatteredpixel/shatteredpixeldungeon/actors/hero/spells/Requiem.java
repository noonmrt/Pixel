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

package com.shatteredpixel.shatteredpixeldungeon.actors.hero.spells;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.AllyBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Blindness;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.LostInventory;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Wraith;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;

public class Requiem extends ClericSpell {

	public static final Requiem INSTANCE = new Requiem();

	@Override
	public int icon() {
		return HeroIcon.RADIANCE;
	}

	@Override
	public float chargeUse(Hero hero) {
		return 1;
	}

	@Override
	public boolean canCast(Hero hero) {
		if (!super.canCast(hero)) return false;
		HolyTome tome = hero.belongings.getItem(HolyTome.class);
		return tome != null && tome.hasRequiem;
	}

	@Override
	public void onCast(HolyTome tome, Hero hero) {
		// 1. Purify negative debuffs on self
		for (Buff b : hero.buffs()) {
			if (b.type == Buff.buffType.NEGATIVE
					&& !(b instanceof AllyBuff)
					&& !(b instanceof LostInventory)) {
				b.detach();
			}
		}

		// Visual & audio ripple
		Sample.INSTANCE.play(Assets.Sounds.MELD);
		if (hero.sprite != null) {
			new Flare(6, 36).color(0xFFE066, true).show(hero.sprite, 2f);
			hero.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 10);
		}

		// 2. Pacify Wraiths & smite Undead/Demonic foes in FOV
		int pacified = 0;
		for (Mob mob : Dungeon.level.mobs.toArray(new Mob[0])) {
			if (mob.isAlive() && Dungeon.level.heroFOV[mob.pos] && mob.alignment == Char.Alignment.ENEMY) {
				if (mob instanceof Wraith) {
					if (mob.sprite != null) {
						mob.sprite.emitter().burst(Speck.factory(Speck.LIGHT), 8);
					}
					mob.die(hero);
					pacified++;
				} else if (mob.properties().contains(Char.Property.UNDEAD)
						|| mob.properties().contains(Char.Property.DEMONIC)) {
					int dmg = Random.NormalIntRange(12 + hero.lvl, 22 + hero.lvl * 2);
					mob.damage(dmg, this);
					if (mob.sprite != null) {
						mob.sprite.burst(0xFFFFE066, 4);
					}
					if (mob.isAlive()) {
						Buff.prolong(mob, Blindness.class, 3f);
					}
				}
			}
		}

		if (pacified > 0) {
			GLog.p(Messages.get(this, "pacified", pacified));
		}

		hero.sprite.operate(hero.pos);
		hero.spendAndNext(1f);
		onSpellCast(tome, hero);
	}
}
