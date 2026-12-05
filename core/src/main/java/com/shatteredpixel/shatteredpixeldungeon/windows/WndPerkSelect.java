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
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.ScrollPane;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.ColorBlock;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.ui.Component;

import java.util.ArrayList;

/**
 * Dedicated 3-choose-1 roguelike perk selection window at the surface camp.
 */
public class WndPerkSelect extends Window {

	private static final int WIDTH_P = 136;
	private static final int WIDTH_L = 176;
	private static final int MARGIN = 2;
	private static final int BTN_HEIGHT = 18;
	private static final int MAX_LIST_H = 136;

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

		float topY = intro.bottom() + 4;

		ArrayList<HeroPerk.Perk> choices = HeroPerk.getOfferedPerks();
		if (choices.isEmpty()) {
			Dungeon.LimitedDrops.HERO_PERK_OFFERED.count = 0;
			choices = HeroPerk.getOfferedPerks();
		}

		Component content = new Component();
		final ArrayList<RedButton> buttons = new ArrayList<>();
		final ArrayList<HeroPerk.Perk> buttonPerks = new ArrayList<>();
		float pos = 0;

		for (final HeroPerk.Perk perk : choices) {
			ColorBlock sep = new ColorBlock(width, 1, 0xFF222222);
			sep.x = 0;
			sep.y = pos;
			content.add(sep);
			pos += 3;

			String cardText = "_" + HeroPerk.perkName(perk) + "_\n" + HeroPerk.perkDesc(perk);
			RenderedTextBlock descBlock = PixelScene.renderTextBlock(cardText, 6);
			descBlock.maxWidth(width);
			descBlock.setPos(0, pos);
			content.add(descBlock);
			pos = descBlock.bottom() + 3;

			RedButton btn = new RedButton(Messages.get(this, "choose", HeroPerk.perkName(perk)));
			btn.active = false;
			btn.setRect(0, pos, width, BTN_HEIGHT);
			content.add(btn);
			buttons.add(btn);
			buttonPerks.add(perk);
			pos = btn.bottom() + 4;
		}

		content.setSize(width, pos);
		int listHeight = Math.min((int) pos, MAX_LIST_H);
		resize(width, (int) topY + listHeight + MARGIN);

		ScrollPane pane = new ScrollPane(content) {
			@Override
			public void onClick(float x, float y) {
				for (int i = 0; i < buttons.size(); i++) {
					if (buttons.get(i).inside(x, y)) {
						selectPerk(buttonPerks.get(i));
						return;
					}
				}
			}
		};
		add(pane);
		pane.setRect(0, topY, width, listHeight);
	}

	private void selectPerk(HeroPerk.Perk perk) {
		if (Dungeon.hero != null && Dungeon.LimitedDrops.HERO_PERK_CHOSEN.count == 0) {
			Dungeon.LimitedDrops.HERO_PERK_CHOSEN.count = 1;
			HeroPerk hp = Buff.affect(Dungeon.hero, HeroPerk.class);
			hp.perk = perk;
			BuffIndicator.refreshHero();
			Sample.INSTANCE.play(Assets.Sounds.CHALLENGE);
			if (Dungeon.hero.sprite != null) {
				Dungeon.hero.sprite.emitter().burst(Speck.factory(Speck.STAR), 10);
			}
			GLog.p(Messages.get(WndPerkSelect.class, "selected", HeroPerk.perkName(perk)));
		}
		hide();
	}
}
