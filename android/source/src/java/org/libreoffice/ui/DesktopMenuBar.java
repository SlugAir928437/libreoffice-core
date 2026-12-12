/*
 * This file is part of the LibreOffice project.
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */
package org.libreoffice.ui;

import android.app.Activity;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import org.libreoffice.LOEvent;
import org.libreoffice.LOKitShell;
import org.libreoffice.R;

/**
 * Desktop style menu bar (File / Edit / View / Insert / Format / Tools / Help) that is shown
 * above the document canvas when editing is enabled.
 *
 * The entries only map menu labels to the UNO commands the desktop version uses, so the actual
 * work is still done by LibreOfficeKit.
 */
public class DesktopMenuBar {
    private static final class Item {
        final int labelRes;
        final String unoCommand;

        Item(int labelRes, String unoCommand) {
            this.labelRes = labelRes;
            this.unoCommand = unoCommand;
        }
    }

    private static final class MenuDef {
        final int titleRes;
        final Item[] items;

        MenuDef(int titleRes, Item[] items) {
            this.titleRes = titleRes;
            this.items = items;
        }
    }

    private static final MenuDef[] MENUS = new MenuDef[] {
            new MenuDef(R.string.menubar_file, new Item[] {
                    new Item(R.string.menubar_new, ".uno:NewDoc"),
                    new Item(R.string.menubar_open, ".uno:Open"),
                    new Item(R.string.menubar_save, ".uno:Save"),
                    new Item(R.string.menubar_save_as, ".uno:SaveAs"),
                    new Item(R.string.menubar_export_pdf, ".uno:ExportDirectToPDF"),
                    new Item(R.string.menubar_close, ".uno:CloseWin"),
            }),
            new MenuDef(R.string.menubar_edit, new Item[] {
                    new Item(R.string.menubar_undo, ".uno:Undo"),
                    new Item(R.string.menubar_redo, ".uno:Redo"),
                    new Item(R.string.menubar_cut, ".uno:Cut"),
                    new Item(R.string.menubar_copy, ".uno:Copy"),
                    new Item(R.string.menubar_paste, ".uno:Paste"),
                    new Item(R.string.menubar_select_all, ".uno:SelectAll"),
            }),
            new MenuDef(R.string.menubar_view, new Item[] {
                    new Item(R.string.menubar_zoom, ".uno:Zoom"),
                    new Item(R.string.menubar_ruler, ".uno:VRuler"),
                    new Item(R.string.menubar_sidebar, ".uno:Sidebar"),
                    new Item(R.string.menubar_formatting_marks, ".uno:ControlCodes"),
            }),
            new MenuDef(R.string.menubar_insert, new Item[] {
                    new Item(R.string.menubar_insert_table, ".uno:InsertTable"),
                    new Item(R.string.menubar_insert_image, ".uno:InsertGraphic"),
                    new Item(R.string.menubar_insert_symbol, ".uno:InsertSymbol"),
                    new Item(R.string.menubar_insert_hyperlink, ".uno:InsertHyperlink"),
                    new Item(R.string.menubar_insert_page_break, ".uno:InsertPagebreak"),
            }),
            new MenuDef(R.string.menubar_format, new Item[] {
                    new Item(R.string.menubar_bold, ".uno:Bold"),
                    new Item(R.string.menubar_italic, ".uno:Italic"),
                    new Item(R.string.menubar_underline, ".uno:Underline"),
                    new Item(R.string.menubar_strikeout, ".uno:Strikeout"),
                    new Item(R.string.menubar_align_left, ".uno:LeftPara"),
                    new Item(R.string.menubar_align_center, ".uno:CenterPara"),
                    new Item(R.string.menubar_align_right, ".uno:RightPara"),
                    new Item(R.string.menubar_justify, ".uno:JustifyPara"),
                    new Item(R.string.menubar_bullets, ".uno:DefaultBullet"),
                    new Item(R.string.menubar_numbering, ".uno:DefaultNumbering"),
                    new Item(R.string.menubar_character, ".uno:FormatCharacter"),
                    new Item(R.string.menubar_paragraph, ".uno:FormatParagraph"),
            }),
            new MenuDef(R.string.menubar_tools, new Item[] {
                    new Item(R.string.menubar_spelling, ".uno:SpellDialog"),
                    new Item(R.string.menubar_word_count, ".uno:WordCountDialog"),
                    new Item(R.string.menubar_thesaurus, ".uno:ThesaurusDialog"),
            }),
            new MenuDef(R.string.menubar_help, new Item[] {
                    new Item(R.string.menubar_about, ".uno:About"),
            }),
    };

    private final Activity mActivity;
    private final HorizontalScrollView mRoot;
    private final LinearLayout mContainer;

    public DesktopMenuBar(Activity activity, View root) {
        mActivity = activity;
        mRoot = (HorizontalScrollView) root;
        mContainer = root.findViewById(R.id.desktop_menubar_items);
        build();
    }

    public void setVisible(boolean visible) {
        mRoot.setVisibility(visible ? View.VISIBLE : View.GONE);
    }

    private void build() {
        if (mContainer == null) {
            return;
        }
        final int padding = (int) (12 * mActivity.getResources().getDisplayMetrics().density);
        final int textColor = resolveTextColor();
        for (final MenuDef def : MENUS) {
            TextView title = new TextView(mActivity);
            title.setText(def.titleRes);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            title.setTextColor(textColor);
            title.setGravity(Gravity.CENTER_VERTICAL);
            title.setPadding(padding, 0, padding, 0);
            title.setBackgroundResource(resolveSelectableItemBackground());
            title.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    showMenu(view, def);
                }
            });
            mContainer.addView(title, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
    }

    private void showMenu(View anchor, final MenuDef def) {
        PopupMenu popup = new PopupMenu(mActivity, anchor);
        Menu menu = popup.getMenu();
        for (int i = 0; i < def.items.length; ++i) {
            menu.add(Menu.NONE, i, i, def.items[i].labelRes);
        }
        popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                LOKitShell.sendEvent(new LOEvent(LOEvent.UNO_COMMAND, def.items[item.getItemId()].unoCommand));
                return true;
            }
        });
        popup.show();
    }

    private int resolveTextColor() {
        TypedValue value = new TypedValue();
        if (mActivity.getTheme().resolveAttribute(android.R.attr.textColorPrimary, value, true)) {
            if (value.resourceId != 0) {
                return ContextCompat.getColor(mActivity, value.resourceId);
            }
            if (value.data != 0) {
                return value.data;
            }
        }
        return android.graphics.Color.DKGRAY;
    }

    private int resolveSelectableItemBackground() {
        TypedValue value = new TypedValue();
        mActivity.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, value, true);
        return value.resourceId != 0 ? value.resourceId : 0;
    }
}
