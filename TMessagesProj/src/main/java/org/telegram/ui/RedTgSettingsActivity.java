package org.telegram.ui;

import android.content.Context;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.telegram.messenger.ModConfig;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Cells.HeaderCell;
import org.telegram.ui.Cells.TextCheckCell;
import org.telegram.ui.Cells.TextInfoPrivacyCell;
import org.telegram.ui.Components.CubicBezierInterpolator;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.ListView.AdapterWithDiffUtils;
import org.telegram.ui.Components.RecyclerListView;

import java.util.ArrayList;
import java.util.Objects;

/**
 * RedTG Mod Settings screen for toggling privacy and restriction bypasses.
 */
public class RedTgSettingsActivity extends BaseFragment {

    private static final int VIEW_TYPE_HEADER = 0;
    private static final int VIEW_TYPE_CHECK = 1;
    private static final int VIEW_TYPE_SHADOW = 2;

    private static final int ID_HEADER = 0;
    private static final int ID_GHOST_MODE = 1;
    private static final int ID_BYPASS_NO_FORWARDS = 2;
    private static final int ID_INFO = 3;
    private static final int ID_PROFILE_HEADER = 4;
    private static final int ID_SHOW_USER_ID_AND_DC = 5;
    private static final int ID_SHOW_ACCOUNT_DATE = 6;
    private static final int ID_SHOW_MESSAGE_COUNTER = 7;
    private static final int ID_PROFILE_INFO = 8;

    private RecyclerListView listView;
    private ListAdapter adapter;

    private final ArrayList<ItemInner> items = new ArrayList<>();

    @Override
    protected boolean useSimpleActionBar() {
        return true;
    }

    @Override
    public View createView(Context context) {
        setHasOwnBackground(true);

        simpleActionBar.setBackButtonImage(R.drawable.ic_ab_back);
        simpleActionBar.setTitle("RedTG Mod Settings");
        simpleActionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override
            public void onItemClick(int id) {
                if (id == -1) {
                    finishFragment();
                }
            }
        });

        fragmentView = new FrameLayout(context);
        FrameLayout frameLayout = (FrameLayout) fragmentView;

        listView = new RecyclerListView(context);
        listView.setSections();
        listView.setLayoutManager(new LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false) {
            @Override
            public boolean supportsPredictiveItemAnimations() {
                return false;
            }
        });
        listView.setVerticalScrollBarEnabled(false);
        listView.setSectionsDrawBackground(true);
        listView.setLayoutAnimation(null);
        listView.setAdapter(adapter = new ListAdapter());
        DefaultItemAnimator itemAnimator = new DefaultItemAnimator();
        itemAnimator.setDurations(350);
        itemAnimator.setInterpolator(CubicBezierInterpolator.EASE_OUT_QUINT);
        itemAnimator.setDelayAnimations(false);
        itemAnimator.setSupportsChangeAnimations(false);
        listView.setItemAnimator(itemAnimator);
        frameLayout.addView(listView, LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.MATCH_PARENT));

        listView.setOnItemClickListener((view, position) -> {
            if (position < 0 || position >= items.size() || !(view instanceof TextCheckCell)) {
                return;
            }
            ItemInner item = items.get(position);
            TextCheckCell cell = (TextCheckCell) view;
            if (item.id == ID_GHOST_MODE) {
                boolean enabled = !ModConfig.isGhostModeEnabled();
                ModConfig.setGhostModeEnabled(enabled);
                cell.setChecked(enabled);
            } else if (item.id == ID_BYPASS_NO_FORWARDS) {
                boolean enabled = !ModConfig.isBypassNoForwardsEnabled();
                ModConfig.setBypassNoForwardsEnabled(enabled);
                cell.setChecked(enabled);
            } else if (item.id == ID_SHOW_USER_ID_AND_DC) {
                boolean enabled = !ModConfig.isShowUserIdAndDcEnabled();
                ModConfig.setShowUserIdAndDcEnabled(enabled);
                cell.setChecked(enabled);
            } else if (item.id == ID_SHOW_ACCOUNT_DATE) {
                boolean enabled = !ModConfig.isShowAccountDateEnabled();
                ModConfig.setShowAccountDateEnabled(enabled);
                cell.setChecked(enabled);
            } else if (item.id == ID_SHOW_MESSAGE_COUNTER) {
                boolean enabled = !ModConfig.isShowMessageCounterEnabled();
                ModConfig.setShowMessageCounterEnabled(enabled);
                cell.setChecked(enabled);
            }
        });

        updateItems();
        return fragmentView;
    }

    private void updateItems() {
        items.clear();
        items.add(new ItemInner(VIEW_TYPE_HEADER, ID_HEADER, "Privacy & Restrictions", null));
        items.add(new ItemInner(
            VIEW_TYPE_CHECK,
            ID_GHOST_MODE,
            "Ghost Mode",
            "Hide read receipts and typing status"
        ));
        items.add(new ItemInner(
            VIEW_TYPE_CHECK,
            ID_BYPASS_NO_FORWARDS,
            "Bypass Copy & Screenshot Blocks",
            "Allow copying, saving, and screenshots in restricted chats"
        ));
        items.add(new ItemInner(
            VIEW_TYPE_SHADOW,
            ID_INFO,
            "Changes apply immediately across chats and media viewers.",
            null
        ));
        items.add(new ItemInner(VIEW_TYPE_HEADER, ID_PROFILE_HEADER, "Profile & Chat Info", null));
        items.add(new ItemInner(
            VIEW_TYPE_CHECK,
            ID_SHOW_USER_ID_AND_DC,
            "Show User ID & Data Center",
            "Display numeric ID and DC number on profiles"
        ));
        items.add(new ItemInner(
            VIEW_TYPE_CHECK,
            ID_SHOW_ACCOUNT_DATE,
            "Account Creation Date Estimator",
            "Estimate registration month/year from User ID"
        ));
        items.add(new ItemInner(
            VIEW_TYPE_CHECK,
            ID_SHOW_MESSAGE_COUNTER,
            "Chat Message Counter",
            "Show total chat messages and group member counts"
        ));
        items.add(new ItemInner(
            VIEW_TYPE_SHADOW,
            ID_PROFILE_INFO,
            "Profile info rows appear when opening a user, group, or channel profile.",
            null
        ));
        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }
    }

    private static class ItemInner extends AdapterWithDiffUtils.Item {
        public final int id;
        public final String title;
        public final String subtitle;

        public ItemInner(int viewType, int id, String title, String subtitle) {
            super(viewType, false);
            this.id = id;
            this.title = title;
            this.subtitle = subtitle;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            ItemInner item = (ItemInner) o;
            return id == item.id && Objects.equals(title, item.title) && Objects.equals(subtitle, item.subtitle);
        }
    }

    private class ListAdapter extends AdapterWithDiffUtils {
        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view;
            if (viewType == VIEW_TYPE_HEADER) {
                view = new HeaderCell(getContext());
            } else if (viewType == VIEW_TYPE_CHECK) {
                view = new TextCheckCell(getContext());
            } else {
                view = new TextInfoPrivacyCell(getContext());
            }
            return new RecyclerListView.Holder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
            if (position < 0 || position >= items.size()) {
                return;
            }
            ItemInner item = items.get(position);
            boolean divider = position + 1 < items.size() && items.get(position + 1).viewType == item.viewType;
            if (holder.getItemViewType() == VIEW_TYPE_HEADER) {
                ((HeaderCell) holder.itemView).setText(item.title);
            } else if (holder.getItemViewType() == VIEW_TYPE_SHADOW) {
                TextInfoPrivacyCell cell = (TextInfoPrivacyCell) holder.itemView;
                if (TextUtils.isEmpty(item.title)) {
                    cell.setFixedSize(12);
                    cell.setText(null);
                } else {
                    cell.setFixedSize(0);
                    cell.setText(item.title);
                }
            } else if (holder.getItemViewType() == VIEW_TYPE_CHECK) {
                TextCheckCell cell = (TextCheckCell) holder.itemView;
                boolean checked;
                if (item.id == ID_GHOST_MODE) {
                    checked = ModConfig.isGhostModeEnabled();
                } else if (item.id == ID_BYPASS_NO_FORWARDS) {
                    checked = ModConfig.isBypassNoForwardsEnabled();
                } else if (item.id == ID_SHOW_USER_ID_AND_DC) {
                    checked = ModConfig.isShowUserIdAndDcEnabled();
                } else if (item.id == ID_SHOW_ACCOUNT_DATE) {
                    checked = ModConfig.isShowAccountDateEnabled();
                } else if (item.id == ID_SHOW_MESSAGE_COUNTER) {
                    checked = ModConfig.isShowMessageCounterEnabled();
                } else {
                    return;
                }
                cell.setTextAndValueAndCheck(item.title, item.subtitle, checked, true, divider);
            }
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        @Override
        public boolean isEnabled(RecyclerView.ViewHolder holder) {
            return holder.getItemViewType() == VIEW_TYPE_CHECK;
        }

        @Override
        public int getItemViewType(int position) {
            if (position < 0 || position >= items.size()) {
                return 0;
            }
            return items.get(position).viewType;
        }
    }

    @Nullable
    @Override
    protected RecyclerListView getListViewForSimpleGlass() {
        return listView;
    }

    @Override
    public boolean isSupportEdgeToEdge() {
        return true;
    }
}
