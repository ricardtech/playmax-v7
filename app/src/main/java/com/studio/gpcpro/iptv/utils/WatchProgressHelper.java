package com.studio.gpcpro.iptv.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.studio.gpcpro.R;
import com.studio.gpcpro.iptv.model.SeriesEpisodeInfo;
import java.util.List;
import java.util.Map;

/* JADX INFO: loaded from: classes3.dex */
public final class WatchProgressHelper {
    public static void applyMovieContinueButton(TextView textView, Context context, int i) {
        if (textView == null || context == null || moviePercent(context, i) <= 0) {
            return;
        }
        textView.setText("CONTINUAR");
    }

    public static void applySeriesContinueButton(TextView textView, Context context, int i) {
        if (textView == null || context == null || seriesPercent(context, i) <= 0) {
            return;
        }
        textView.setText("CONTINUAR");
    }

    private static String durationKey(String str) {
        return str + "_duration";
    }

    public static SeriesEpisodeInfo findLastSeriesEpisode(Context context, int i, Map map) {
        int i2;
        SeriesEpisodeInfo seriesEpisodeInfo;
        Integer episodeNum;
        if (context != null && map != null) {
            SharedPreferences sharedPreferencesPrefs = prefs(context);
            String strValueOf = String.valueOf(i);
            int i3 = sharedPreferencesPrefs.getInt(seriesMetaKey(strValueOf, "last_season"), -1);
            if (i3 > 0 && (i2 = sharedPreferencesPrefs.getInt(seriesMetaKey(strValueOf, "last_episode"), -1)) > 0) {
                Object obj = map.get(String.valueOf(i3));
                if (obj == null) {
                    obj = map.get(Integer.valueOf(i3));
                }
                if (obj instanceof List) {
                    for (Object obj2 : (List) obj) {
                        if ((obj2 instanceof SeriesEpisodeInfo) && (episodeNum = (seriesEpisodeInfo = (SeriesEpisodeInfo) obj2).getEpisodeNum()) != null && episodeNum.intValue() == i2) {
                            return seriesEpisodeInfo;
                        }
                    }
                }
            }
        }
        return null;
    }

    public static int moviePercent(Context context, int i) {
        return percentForKey(context, String.valueOf(i));
    }

    public static int percentForKey(Context context, String str) {
        if (context == null || str == null) {
            return 0;
        }
        SharedPreferences sharedPreferencesPrefs = prefs(context);
        long j = sharedPreferencesPrefs.getLong(str, 0L);
        if (j < 1000) {
            return 0;
        }
        long j2 = sharedPreferencesPrefs.getLong(durationKey(str), 0L);
        if (j2 <= 0) {
            return 10;
        }
        int i = (int) ((j * 100) / j2);
        if (i >= 95) {
            return 0;
        }
        if (i <= 0) {
            i = 1;
        }
        if (i <= 100) {
            return i;
        }
        return 100;
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences("vod_progress", 0);
    }

    public static void save(Context context, String str, long j, long j2, String str2, int i, int i2, boolean z) {
        if (context == null || str == null || j < 1000) {
            return;
        }
        SharedPreferences.Editor editorPutLong = prefs(context).edit().putLong(str, j);
        if (j2 > 0) {
            editorPutLong = editorPutLong.putLong(durationKey(str), j2);
        }
        if (!z && str2 != null) {
            editorPutLong = editorPutLong.putString(seriesMetaKey(str2, "last_key"), str).putInt(seriesMetaKey(str2, "last_season"), i).putInt(seriesMetaKey(str2, "last_episode"), i2);
        }
        editorPutLong.commit();
        CloudSyncManager.saveProgressCloud(context, str, j, j2, str2, i, i2);
    }

    private static String seriesMetaKey(String str, String str2) {
        return "series_" + str + "_" + str2;
    }

    public static int seriesPercent(Context context, int i) {
        String string;
        if (context == null || (string = prefs(context).getString(seriesMetaKey(String.valueOf(i), "last_key"), null)) == null) {
            return 0;
        }
        return percentForKey(context, string);
    }

    public static void setMovieProgressBar(View view, Integer num) {
        if (view != null) {
            setProgressBar(view, num != null ? moviePercent(view.getContext(), num.intValue()) : 0);
        }
    }

    private static void setProgressBar(View view, int i) {
        if (view != null) {
            View viewFindViewById = view.findViewById(R.id.progress_watched);
            if (viewFindViewById instanceof ProgressBar) {
                ProgressBar progressBar = (ProgressBar) viewFindViewById;
                if (i <= 0) {
                    progressBar.setVisibility(8);
                    return;
                }
                progressBar.setMax(100);
                if (i > 100) {
                    i = 100;
                }
                progressBar.setProgress(i);
                progressBar.setVisibility(0);
            }
        }
    }

    public static void setSeriesProgressBar(View view, Integer num) {
        if (view != null) {
            setProgressBar(view, num != null ? seriesPercent(view.getContext(), num.intValue()) : 0);
        }
    }
}
