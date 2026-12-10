package com.studio.gpcpro.iptv.util;

import android.content.Context;
import android.content.Intent;
import android.widget.Toast;
import com.studio.gpcpro.iptv.data.IptvRepository;
import com.studio.gpcpro.iptv.model.SeriesItem;
import com.studio.gpcpro.iptv.model.VodStream;
import com.studio.gpcpro.iptv.model.tmdb.TmdbPersonCastItem;
import com.studio.gpcpro.iptv.ui.vod.EpisodeActivity;
import com.studio.gpcpro.iptv.ui.vod.VodDetailsActivity;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Busca cruzada inteligente entre filmografia TMDB e catálogo IPTV em cache.
 */
public final class CatalogCrossSearchHelper {
    private static final Pattern DIACRITICS = Pattern.compile("\\p{InCombiningDiacriticalMarks}+");
    private static final Pattern BRACKETS_OR_PARENS = Pattern.compile("\\[[^\\]]*\\]|\\([^)]*\\)");
    private static final Pattern QUALITY_TAGS = Pattern.compile("\\b(4k|uhd|fhd|hd|sd|dublado|legendado|dual|nacional|cam|h265|hevc)\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern NON_ALNUM = Pattern.compile("[^a-z0-9\\s]");
    private static final Pattern MULTI_SPACE = Pattern.compile("\\s+");

    private CatalogCrossSearchHelper() {
    }

    public static String normalizeTitle(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return "";
        }
        String cleaned = BRACKETS_OR_PARENS.matcher(raw).replaceAll(" ");
        cleaned = QUALITY_TAGS.matcher(cleaned).replaceAll(" ");
        cleaned = Normalizer.normalize(cleaned, Normalizer.Form.NFD);
        cleaned = DIACRITICS.matcher(cleaned).replaceAll("");
        cleaned = cleaned.toLowerCase(Locale.ROOT);
        cleaned = NON_ALNUM.matcher(cleaned).replaceAll(" ");
        return MULTI_SPACE.matcher(cleaned).replaceAll(" ").trim();
    }

    public static List<TmdbPersonCastItem> filterAvailableCredits(List<TmdbPersonCastItem> credits, int maxItems) {
        List<TmdbPersonCastItem> result = new ArrayList<>();
        if (credits == null || credits.isEmpty()) {
            return result;
        }
        Map<String, VodStream> movieMap = buildMovieMap();
        Map<String, SeriesItem> seriesMap = buildSeriesMap();
        if (movieMap.isEmpty() && seriesMap.isEmpty()) {
            return result;
        }
        for (TmdbPersonCastItem item : credits) {
            if (item == null) {
                continue;
            }
            if (findMatch(item, movieMap, seriesMap) != null) {
                result.add(item);
                if (maxItems > 0 && result.size() >= maxItems) {
                    break;
                }
            }
        }
        return result;
    }

    public static void openCatalogMatch(Context context, TmdbPersonCastItem item) {
        if (context == null || item == null) {
            return;
        }
        Map<String, VodStream> movieMap = buildMovieMap();
        Map<String, SeriesItem> seriesMap = buildSeriesMap();
        Object match = findMatch(item, movieMap, seriesMap);
        if (match instanceof VodStream) {
            openMovie(context, (VodStream) match);
        } else if (match instanceof SeriesItem) {
            openSeries(context, (SeriesItem) match);
        } else {
            Toast.makeText(context, "Título não encontrado no catálogo atual.", Toast.LENGTH_SHORT).show();
        }
    }

    private static Object findMatch(TmdbPersonCastItem item, Map<String, VodStream> movieMap, Map<String, SeriesItem> seriesMap) {
        String keyDisplay = normalizeTitle(item.getDisplayTitle());
        String keyTitle = normalizeTitle(item.getTitle());
        String keyName = normalizeTitle(item.getName());
        if (item.isMovie()) {
            VodStream m = lookupMovie(movieMap, keyDisplay, keyTitle, keyName);
            if (m != null) {
                return m;
            }
            return lookupSeries(seriesMap, keyDisplay, keyTitle, keyName);
        }
        SeriesItem s = lookupSeries(seriesMap, keyDisplay, keyTitle, keyName);
        if (s != null) {
            return s;
        }
        return lookupMovie(movieMap, keyDisplay, keyTitle, keyName);
    }

    private static VodStream lookupMovie(Map<String, VodStream> map, String... keys) {
        for (String k : keys) {
            if (k != null && !k.isEmpty()) {
                VodStream v = map.get(k);
                if (v != null) {
                    return v;
                }
            }
        }
        return null;
    }

    private static SeriesItem lookupSeries(Map<String, SeriesItem> map, String... keys) {
        for (String k : keys) {
            if (k != null && !k.isEmpty()) {
                SeriesItem s = map.get(k);
                if (s != null) {
                    return s;
                }
            }
        }
        return null;
    }

    private static Map<String, VodStream> buildMovieMap() {
        Map<String, VodStream> map = new HashMap<>();
        List<VodStream> cached = IptvRepository.cachedVodStreams;
        if (cached == null) {
            return map;
        }
        for (VodStream v : cached) {
            if (v != null && v.getName() != null) {
                String key = normalizeTitle(v.getName());
                if (!key.isEmpty() && !map.containsKey(key)) {
                    map.put(key, v);
                }
            }
        }
        return map;
    }

    private static Map<String, SeriesItem> buildSeriesMap() {
        Map<String, SeriesItem> map = new HashMap<>();
        List<SeriesItem> cached = IptvRepository.cachedSeries;
        if (cached == null) {
            return map;
        }
        for (SeriesItem s : cached) {
            if (s != null && s.getName() != null) {
                String key = normalizeTitle(s.getName());
                if (!key.isEmpty() && !map.containsKey(key)) {
                    map.put(key, s);
                }
            }
        }
        return map;
    }

    private static void openMovie(Context context, VodStream movie) {
        Intent intent = new Intent(context, VodDetailsActivity.class);
        Integer streamId = movie.getStreamId();
        intent.putExtra("stream_id", streamId != null ? streamId : 0);
        intent.putExtra("stream_name", movie.getName() != null ? movie.getName() : "");
        intent.putExtra("stream_icon", movie.getStreamIcon() != null ? movie.getStreamIcon() : "");
        intent.putExtra(VodDetailsActivity.EXTRA_STREAM_RATING, movie.getRating() != null ? movie.getRating() : "");
        intent.putExtra(VodDetailsActivity.EXTRA_CONTAINER_EXT, movie.getContainerExtension() != null ? movie.getContainerExtension() : "mp4");
        context.startActivity(intent);
    }

    private static void openSeries(Context context, SeriesItem series) {
        Intent intent = new Intent(context, EpisodeActivity.class);
        Integer seriesId = series.getSeriesId();
        intent.putExtra(EpisodeActivity.EXTRA_SERIES_ID, seriesId != null ? seriesId : 0);
        intent.putExtra(EpisodeActivity.EXTRA_SERIES_NAME, series.getName() != null ? series.getName() : "");
        intent.putExtra(EpisodeActivity.EXTRA_SERIES_COVER, series.getCover() != null ? series.getCover() : "");
        intent.putExtra(EpisodeActivity.EXTRA_SERIES_PLOT, series.getPlot() != null ? series.getPlot() : "");
        context.startActivity(intent);
    }
}
