package com.studio.gpcpro.iptv.utils;

import android.app.Activity;
import android.content.Context;
import android.text.TextUtils;
import android.view.View;
import android.view.Window;
import android.widget.TextView;
import com.studio.gpcpro.iptv.data.FavoritesManager;
import com.studio.gpcpro.iptv.model.Category;
import com.studio.gpcpro.iptv.model.LiveStream;
import com.studio.gpcpro.iptv.model.SeriesItem;
import com.studio.gpcpro.iptv.model.VodStream;
import com.studio.gpcpro.iptv.ui.live.LiveChannelsActivity;
import com.studio.gpcpro.iptv.ui.live.adapter.LiveCategoryAdapter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/* JADX INFO: loaded from: classes3.dex */
public final class CategoryCountHelper {
    private static int lastLiveGrouping = -1;

    public static void applyLiveCounts(Context context, LiveCategoryAdapter liveCategoryAdapter, List list) {
    }

    public static void applyLiveQuickCountsFallback(Context context, LiveCategoryAdapter liveCategoryAdapter) {
    }

    public static void applySeriesCounts(Context context, LiveCategoryAdapter liveCategoryAdapter, List list) {
        if (context == null || liveCategoryAdapter == null || list == null) {
            return;
        }
        liveCategoryAdapter.setCategoryCounts(computeSeriesCounts(context, list));
    }

    public static void applyVodCounts(Context context, LiveCategoryAdapter liveCategoryAdapter, List list) {
        if (context == null || liveCategoryAdapter == null || list == null) {
            return;
        }
        liveCategoryAdapter.setCategoryCounts(computeVodCounts(context, list));
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r2v1, types: [android.widget.TextView] */
    /* JADX WARN: Type inference failed for: r2v4 */
    /* JADX WARN: Type inference failed for: r2v5 */
    /* JADX WARN: Type inference failed for: r2v6 */
    /* JADX WARN: Type inference failed for: r2v7 */
    /* JADX WARN: Type inference failed for: r2v8 */
    public static void bindCategoryCount(View view, Map map, Category category) {
        TextView textView = null;
        int iIntValue;
        View r2 = view;
        if (view != null) {
            if (category != null) {
                View viewFindViewWithTag = view.findViewWithTag("tvCategoryCount");
                if (!(viewFindViewWithTag instanceof TextView)) {
                    return;
                }
                textView = (TextView) viewFindViewWithTag;
                if (map != null && !map.isEmpty()) {
                    String categoryId = category.getCategoryId();
                    if (categoryId == null) {
                        r2 = textView;
                        r2 = textView;
                        categoryId = "__ALL__";
                    }
                    r2 = textView;
                    r2 = textView;
                    Object obj = map.get(categoryId);
                    r2 = textView;
                    if ((obj instanceof Integer) && (iIntValue = ((Integer) obj).intValue()) > 0) {
                        r2 = textView;
                        textView.setText(String.valueOf(iIntValue));
                        textView.setVisibility(0);
                        return;
                    }
                }
            }
            if (textView != null) {
                textView.setVisibility(8);
            }
        }
    }

    public static Map computeLiveCounts(Context context, List list) {
        String categoryId;
        HashMap map = new HashMap();
        if (context != null && list != null) {
            HashMap map2 = new HashMap();
            Iterator it = list.iterator();
            while (it.hasNext()) {
                LiveStream liveStream = (LiveStream) it.next();
                if (liveStream != null && (categoryId = liveStream.getCategoryId()) != null && !categoryId.isEmpty()) {
                    ArrayList arrayList = (ArrayList) map2.get(categoryId);
                    if (arrayList == null) {
                        arrayList = new ArrayList();
                        map2.put(categoryId, arrayList);
                    }
                    arrayList.add(liveStream);
                }
            }
            List listProcessChannels = LiveGroupHelper.processChannels(context, list);
            map.put("__ALL__", Integer.valueOf(listProcessChannels != null ? listProcessChannels.size() : 0));
            FavoritesManager favoritesManager = new FavoritesManager(context);
            List listFilterFavorites = LiveGroupHelper.filterFavorites(context, list, favoritesManager.getFavoriteLiveIds());
            map.put("__favorites_live__", Integer.valueOf(listFilterFavorites != null ? listFilterFavorites.size() : 0));
            List listFilterHistory = LiveGroupHelper.filterHistory(context, list, favoritesManager.getWatchedLiveIds());
            map.put("__history_live__", Integer.valueOf(listFilterHistory != null ? listFilterHistory.size() : 0));
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) map2).entrySet()) {
                String str = (String) entry.getKey();
                List listProcessChannels2 = LiveGroupHelper.processChannels(context, (List) entry.getValue());
                map.put(str, Integer.valueOf(listProcessChannels2 != null ? listProcessChannels2.size() : 0));
            }
        }
        return map;
    }

    public static Map computeSeriesCounts(Context context, List list) {
        HashMap map = new HashMap();
        if (context != null && list != null) {
            FavoritesManager favoritesManager = new FavoritesManager(context);
            Set<Integer> favoriteSeriesIds = favoritesManager.getFavoriteSeriesIds();
            Set<Integer> watchedSeriesIds = favoritesManager.getWatchedSeriesIds();
            int i = 0;
            int i2 = 0;
            Iterator it = list.iterator();
            while (it.hasNext()) {
                SeriesItem seriesItem = (SeriesItem) it.next();
                if (seriesItem != null) {
                    Integer seriesId = seriesItem.getSeriesId();
                    if (seriesId != null) {
                        if (favoriteSeriesIds != null && favoriteSeriesIds.contains(seriesId)) {
                            i++;
                        }
                        if (watchedSeriesIds != null && watchedSeriesIds.contains(seriesId)) {
                            i2++;
                        }
                    }
                    increment(map, seriesItem.getCategoryId());
                }
            }
            map.put("__ALL__", Integer.valueOf(list.size()));
            map.put("__favorites__", Integer.valueOf(i));
            map.put("__history__", Integer.valueOf(i2));
        }
        return map;
    }

    public static Map computeVodCounts(Context context, List list) {
        HashMap map = new HashMap();
        if (context != null && list != null) {
            FavoritesManager favoritesManager = new FavoritesManager(context);
            Set<Integer> favoriteIds = favoritesManager.getFavoriteIds();
            Set<Integer> watchedMovieIds = favoritesManager.getWatchedMovieIds();
            int i = 0;
            int i2 = 0;
            Iterator it = list.iterator();
            while (it.hasNext()) {
                VodStream vodStream = (VodStream) it.next();
                if (vodStream != null) {
                    Integer streamId = vodStream.getStreamId();
                    if (streamId != null) {
                        if (favoriteIds != null && favoriteIds.contains(streamId)) {
                            i++;
                        }
                        if (watchedMovieIds != null && watchedMovieIds.contains(streamId)) {
                            i2++;
                        }
                    }
                    increment(map, vodStream.getCategoryId());
                }
            }
            map.put("__ALL__", Integer.valueOf(list.size()));
            map.put("__favorites__", Integer.valueOf(i));
            map.put("__history__", Integer.valueOf(i2));
        }
        return map;
    }

    public static boolean consumeGroupingChanged(Context context) {
        if (context == null) {
            return false;
        }
        boolean zIsGroupingEnabled = ChannelGroupPrefs.isGroupingEnabled(context);
        int i = lastLiveGrouping;
        lastLiveGrouping = zIsGroupingEnabled ? 1 : 0;
        return i >= 0 && i != (zIsGroupingEnabled ? 1 : 0);
    }

    private static void increment(Map map, String str) {
        if (map == null || str == null || str.isEmpty()) {
            return;
        }
        Integer num = (Integer) map.get(str);
        map.put(str, Integer.valueOf(num != null ? num.intValue() + 1 : 1));
    }

    public static void onLiveCategoryLoaded(LiveChannelsActivity liveChannelsActivity, Category category, List list) {
    }

    public static void onLiveFavoritesLoaded(LiveChannelsActivity liveChannelsActivity, List list) {
        if (liveChannelsActivity == null) {
            return;
        }
        updateLiveCountBadge(liveChannelsActivity, list);
    }

    public static void onLiveHistoryLoaded(LiveChannelsActivity liveChannelsActivity, List list) {
        if (liveChannelsActivity == null) {
            return;
        }
        updateLiveCountBadge(liveChannelsActivity, list);
    }

    public static void recordLiveGrouping(Context context) {
        if (context != null) {
            lastLiveGrouping = ChannelGroupPrefs.isGroupingEnabled(context) ? 1 : 0;
        }
    }

    public static void restoreInitialCategory(LiveChannelsActivity liveChannelsActivity) {
        String str;
        LiveCategoryAdapter liveCategoryAdapter;
        List<Category> categories;
        if (liveChannelsActivity == null || (str = liveChannelsActivity.lastCategoryId) == null || str.trim().isEmpty() || (liveCategoryAdapter = liveChannelsActivity.categoryAdapter) == null || (categories = liveCategoryAdapter.getCategories()) == null) {
            return;
        }
        int i = 0;
        for (Category category : categories) {
            if (category != null && TextUtils.equals(str, category.getCategoryId())) {
                liveCategoryAdapter.selectPosition(i);
                liveChannelsActivity.loadChannelsByCategory(category);
                return;
            }
            i++;
        }
    }

    public static void updateLiveCountBadge(Activity activity, List list) {
        Window window;
        View decorView;
        String str;
        if (activity == null || (window = activity.getWindow()) == null || (decorView = window.getDecorView()) == null) {
            return;
        }
        View viewFindViewWithTag = decorView.findViewWithTag("tvLiveCount");
        if (viewFindViewWithTag instanceof TextView) {
            TextView textView = (TextView) viewFindViewWithTag;
            int size = list != null ? list.size() : 0;
            boolean zIsGroupingEnabled = ChannelGroupPrefs.isGroupingEnabled(activity);
            StringBuilder sb = new StringBuilder();
            sb.append(size);
            if (zIsGroupingEnabled) {
                str = size == 1 ? " Agrupado" : " Agrupados";
            } else {
                str = size == 1 ? " Canal" : " Canais";
            }
            sb.append(str);
            textView.setText(sb.toString());
            textView.setVisibility(0);
        }
    }

    public static void updateQuickCounts(Context context, LiveCategoryAdapter liveCategoryAdapter, boolean z) {
        Map<String, Integer> categoryCounts;
        int size;
        int size2;
        if (context == null || liveCategoryAdapter == null || (categoryCounts = liveCategoryAdapter.getCategoryCounts()) == null || categoryCounts.isEmpty()) {
            return;
        }
        FavoritesManager favoritesManager = new FavoritesManager(context);
        if (z) {
            size = favoritesManager.getFavoriteSeriesIds().size();
            size2 = favoritesManager.getWatchedSeriesIds().size();
        } else {
            size = favoritesManager.getFavoriteIds().size();
            size2 = favoritesManager.getWatchedMovieIds().size();
        }
        HashMap map = new HashMap(categoryCounts);
        map.put("__favorites__", Integer.valueOf(size));
        map.put("__history__", Integer.valueOf(size2));
        liveCategoryAdapter.setCategoryCounts(map);
    }

    public static void updateSingleCount(LiveCategoryAdapter liveCategoryAdapter, String str, int i) {
        if (liveCategoryAdapter == null || str == null) {
            return;
        }
        Map<String, Integer> categoryCounts = liveCategoryAdapter.getCategoryCounts();
        HashMap map = new HashMap();
        if (categoryCounts != null) {
            map.putAll(categoryCounts);
        }
        map.put(str, Integer.valueOf(i));
        liveCategoryAdapter.setCategoryCounts(map);
    }
}
