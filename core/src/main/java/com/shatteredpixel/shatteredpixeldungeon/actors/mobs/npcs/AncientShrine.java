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
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Flare;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.HolyTome;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.AncientShrineSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndQuest;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndTitledMessage;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;

public class AncientShrine extends NPC {

	{
		spriteClass = AncientShrineSprite.class;
		properties.add(Property.IMMOVABLE);
	}

	public boolean lit = false;

	private static final String LIT = "lit";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(LIT, lit);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		lit = bundle.getBoolean(LIT);
	}

	@Override
	protected boolean act() {
		sprite.turnTo(pos, pos + 1);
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
		if (!(c instanceof Hero)) return false;

		Game.runOnRenderThread(new Callback() {
			@Override
			public void call() {
				if (lit) {
					GameScene.show(new WndQuest(AncientShrine.this, Messages.get(AncientShrine.this, "lit_chat")));
				} else {
					GameScene.show(new WndQuest(AncientShrine.this, Messages.get(AncientShrine.this, "unlit_chat")));
				}
			}
		});
		return true;
	}

	public void ignite(Hero hero) {
		if (lit) {
			GLog.i(Messages.get(this, "already_lit"));
			return;
		}
		lit = true;
		if (sprite instanceof AncientShrineSprite) {
			((AncientShrineSprite) sprite).setLit();
		}
		Sample.INSTANCE.play(Assets.Sounds.MELD);
		if (sprite != null) {
			new Flare(6, 32).color(0xFFE066, true).show(sprite, 2f);
			sprite.emitter().burst(Speck.factory(Speck.LIGHT), 12);
		}

		HolyTome tome = hero.belongings.getItem(HolyTome.class);
		if (tome != null && !tome.hasRequiem) {
			tome.unlockRequiem();
			Game.runOnRenderThread(new Callback() {
				@Override
				public void call() {
					GameScene.show(new WndTitledMessage(
							new ItemSprite(tome),
							Messages.titleCase(name()),
							Messages.get(AncientShrine.this, "awakened_lore")
					));
				}
			});
			GLog.p(Messages.get(this, "unlocked"));
		}
	}
}
