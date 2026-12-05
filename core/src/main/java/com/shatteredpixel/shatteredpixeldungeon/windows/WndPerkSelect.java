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

package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.HeroPerk;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CampScholarSprite;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

/**
 * Dedicated 3-choose-1 roguelike perk selection window at the surface camp.
 */
public class WndPerkSelect extends Window {

	private static final int WIDTH_P = 136;
	private static final int WIDTH_L = 176;
	private static final int MARGIN = 2;
	private static final int BTN_HEIGHT = 18;

	public WndPerkSelect() {
		super();

		int width = PixelScene.landscape() ? WIDTH_L : WIDTH_P;

		IconTitle titlebar = new IconTitle(new CampScholarSprite(), Messages.get(this, "title"));
		titlebar.setRect(0, 0, width, 0);
		add(titlebar);

		RenderedTextBlock intro = PixelScene.renderTextBlock(Messages.get(this, "prompt"), 6);
		intro.maxWidth(width);
		intro.setPos(0, titlebar.bottom() + 4);
		add(intro);

		float pos = intro.bottom() + 4;

		ArrayList<HeroPerk.Perk> choices = HeroPerk.getOfferedPerks();
		for (final HeroPerk.Perk perk : choices) {
			ColorBlock sep = new ColorBlock(width, 1, 0xFF222222);
			sep.x = 0;
			sep.y = pos;
			add(sep);
			pos += 3;

			String cardText = "_" + HeroPerk.perkName(perk) + "_\n" + HeroPerk.perkDesc(perk);
			RenderedTextBlock descBlock = PixelScene.renderTextBlock(cardText, 6);
			descBlock.maxWidth(width);
			descBlock.setPos(0, pos);
			add(descBlock);
			pos = descBlock.bottom() + 3;

			RedButton btn = new RedButton(Messages.get(this, "choose", HeroPerk.perkName(perk))) {
				@Override
				protected void onClick() {
					if (Dungeon.hero != null && Dungeon.LimitedDrops.HERO_PERK_CHOSEN.count == 0) {
						Dungeon.LimitedDrops.HERO_PERK_CHOSEN.count = 1;
						HeroPerk hp = Buff.affect(Dungeon.hero, HeroPerk.class);
						hp.perk = perk;
						Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
						if (Dungeon.hero.sprite != null) {
							Dungeon.hero.sprite.emitter().burst(Speck.factory(Speck.STAR), 10);
						}
						GLog.p(Messages.get(WndPerkSelect.class, "selected", HeroPerk.perkName(perk)));
					}
					hide();
				}
			};
			btn.setRect(0, pos, width, BTN_HEIGHT);
			add(btn);
			pos = btn.bottom() + 4;
		}

		resize(width, (int) pos + MARGIN);
	}
}
