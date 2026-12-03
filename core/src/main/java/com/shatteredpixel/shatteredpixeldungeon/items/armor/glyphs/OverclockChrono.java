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

package com.shatteredpixel.shatteredpixeldungeon.items.armor.glyphs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.FlavourBuff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Image;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;

public class OverclockChrono extends OverclockGlyph {

	@Override
	public int proc(Armor armor, Char attacker, Char defender, int damage) {
		return damage;
	}

	@Override
	public int onHeroDamage(Armor armor, Hero hero, int dmg, Object src) {
		if (dmg <= 0 || src instanceof ChronoDebt || src instanceof Hunger) {
			return dmg;
		}
		if (hero.buff(ChronoCooldown.class) != null) {
			return dmg;
		}

		boolean isFatal = dmg >= hero.HP + hero.shielding();
		boolean isHeavy = dmg >= Math.max(8, Math.round(hero.HP * 0.35f));
		if (!isFatal && !isHeavy) {
			return dmg;
		}

		int sourceId = (src instanceof Char) ? ((Char) src).id() : -1;
		ChronoDebt debt = Buff.affect(hero, ChronoDebt.class);
		debt.addDebt(dmg, sourceId);
		Buff.prolong(hero, ChronoCooldown.class, 50f);

		Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
		if (hero.sprite != null) {
			new Flare(6, 28).color(0x88CCFF, true).show(hero.sprite, 1.5f);
			hero.sprite.showStatus(CharSprite.NEUTRAL, Messages.get(this, "frozen"));
		}
		GLog.w(Messages.get(this, "deferred", dmg));
		return 0;
	}

	public static class ChronoDebt extends Buff {

		{
			type = buffType.NEUTRAL;
		}

		private int debt = 0;
		private int turnsLeft = 3;
		private int sourceId = -1;

		public void addDebt(int amount, int srcId) {
			debt += amount;
			turnsLeft = 3;
			if (srcId != -1) {
				sourceId = srcId;
			}
		}

		@Override
		public boolean act() {
			if (sourceId != -1) {
				Actor a = Actor.findById(sourceId);
				if (a == null || (a instanceof Char && !((Char) a).isAlive())) {
					GLog.p(Messages.get(this, "cleared"));
					detach();
					return true;
				}
			}

			if (debt <= 0 || turnsLeft <= 0) {
				detach();
				return true;
			}

			int tick = (int) Math.ceil(debt / (float) turnsLeft);
			debt -= tick;
			turnsLeft--;

			target.damage(tick, this);
			if (!target.isAlive()) {
				return true;
			}
			if (debt <= 0 || turnsLeft <= 0) {
				detach();
			} else {
				spend(TICK);
			}
			return true;
		}

		@Override
		public int icon() {
			return BuffIndicator.DEFERRED;
		}

		@Override
		public void tintIcon(Image icon) {
			icon.hardlight(0.55f, 0.85f, 1.0f);
		}

		@Override
		public String name() {
			return Messages.get(this, "name");
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", debt, turnsLeft);
		}

		private static final String DEBT = "debt";
		private static final String TURNS = "turns";
		private static final String SRC_ID = "src_id";

		@Override
		public void storeInBundle(Bundle bundle) {
			super.storeInBundle(bundle);
			bundle.put(DEBT, debt);
			bundle.put(TURNS, turnsLeft);
			bundle.put(SRC_ID, sourceId);
		}

		@Override
		public void restoreFromBundle(Bundle bundle) {
			super.restoreFromBundle(bundle);
			debt = bundle.getInt(DEBT);
			turnsLeft = bundle.getInt(TURNS);
			sourceId = bundle.getInt(SRC_ID);
		}
	}

	public static class ChronoCooldown extends FlavourBuff {
		{
			type = buffType.NEUTRAL;
		}

		@Override
		public int icon() {
			return BuffIndicator.TIME;
		}

		@Override
		public String name() {
			return Messages.get(this, "name");
		}

		@Override
		public String desc() {
			return Messages.get(this, "desc", dispTurns());
		}
	}
}
