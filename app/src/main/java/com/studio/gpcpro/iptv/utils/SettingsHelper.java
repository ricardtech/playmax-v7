package com.studio.gpcpro.iptv.utils;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.res.Resources;
import android.graphics.Color;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

/* JADX INFO: loaded from: classes3.dex */
public class SettingsHelper {
    public static void setupQualityGrouping(final Activity activity) {
        View viewFindViewById;
        View viewFindViewById2;
        View viewFindViewById3;
        if (activity == null) {
            return;
        }
        try {
            updateQualityGroupingUI(activity);
            Resources resources = activity.getResources();
            String packageName = activity.getPackageName();
            int identifier = resources.getIdentifier("optGroupChannels", "id", packageName);
            if (identifier != 0 && (viewFindViewById3 = activity.findViewById(identifier)) != null) {
                viewFindViewById3.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.utils.SettingsHelper.5
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        ChannelGroupPrefs.toggleGroupingEnabled(activity);
                        SettingsHelper.updateQualityGroupingUI(activity);
                        CloudSyncManager.savePreferencesCloud(activity);
                    }
                });
            }
            int identifier2 = resources.getIdentifier("optPreferredQuality", "id", packageName);
            if (identifier2 != 0 && (viewFindViewById2 = activity.findViewById(identifier2)) != null) {
                viewFindViewById2.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.utils.SettingsHelper.6
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        ChannelGroupPrefs.cyclePreferredQuality(activity);
                        SettingsHelper.updateQualityGroupingUI(activity);
                        CloudSyncManager.savePreferencesCloud(activity);
                    }
                });
            }
            int identifier3 = resources.getIdentifier("optAutoFallback", "id", packageName);
            if (identifier3 != 0 && (viewFindViewById = activity.findViewById(identifier3)) != null) {
                viewFindViewById.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.utils.SettingsHelper.7
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        ChannelGroupPrefs.toggleAutoFallbackEnabled(activity);
                        SettingsHelper.updateQualityGroupingUI(activity);
                        CloudSyncManager.savePreferencesCloud(activity);
                    }
                });
            }
            int identifierEpg = resources.getIdentifier("optEpgEnabled", "id", packageName);
            View viewEpg;
            if (identifierEpg != 0 && (viewEpg = activity.findViewById(identifierEpg)) != null) {
                viewEpg.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (ChannelGroupPrefs.isEpgEnabled(activity)) {
                            ChannelGroupPrefs.setEpgEnabled(activity, false);
                            SettingsHelper.updateQualityGroupingUI(activity);
                            CloudSyncManager.savePreferencesCloud(activity);
                            Toast.makeText(activity, "Guia de Programação (EPG) desativado.", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        new AlertDialog.Builder(activity)
                            .setTitle("Ativar Guia de Programação (EPG)?")
                            .setMessage("Atenção: em TV Box ou SmartTVs mais antigas (com menos de 1 GB de RAM), ativar o EPG pode causar lentidão ou travamentos devido à limitação do aparelho, e não ao aplicativo.\n\nAlém disso, nem todos os servidores disponibilizam EPG.\n\nDeseja ativar mesmo assim?")
                            .setPositiveButton("Ativar", new DialogInterface.OnClickListener() {
                                @Override
                                public void onClick(DialogInterface dialog, int which) {
                                    ChannelGroupPrefs.setEpgEnabled(activity, true);
                                    SettingsHelper.updateQualityGroupingUI(activity);
                                    CloudSyncManager.savePreferencesCloud(activity);
                                }
                            })
                            .setNegativeButton("Cancelar", null)
                            .show();
                    }
                });
            }
        } catch (Exception unused) {
        }
    }

    public static void setupSpeedSection(final Activity activity, final Object obj) {
        View viewFindViewById;
        if (activity == null) {
            return;
        }
        try {
            int identifier = activity.getResources().getIdentifier("optLangPt", "id", activity.getPackageName());
            if (identifier == 0 || (viewFindViewById = activity.findViewById(identifier)) == null) {
                return;
            }
            viewFindViewById.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.utils.SettingsHelper.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    String string = "";
                    if (obj != null) {
                        try {
                            Object objInvoke = obj.getClass().getMethod("getServerUrl", new Class[0]).invoke(obj, new Object[0]);
                            if (objInvoke != null) {
                                string = objInvoke.toString();
                            }
                        } catch (Exception e) {
                        }
                    }
                    try {
                        SpeedTestDialog.show(activity, string);
                    } catch (Exception unused) {
                    }
                }
            });
        } catch (Exception unused) {
        }
    }

    public static void setupStreamAndEpg(final Activity activity) {
        if (activity == null) {
            return;
        }
        try {
            int identifier = activity.getResources().getIdentifier("optFormatHls", "id", activity.getPackageName());
            int identifier2 = activity.getResources().getIdentifier("optFormatTs", "id", activity.getPackageName());
            int identifier3 = activity.getResources().getIdentifier("dotFormatHls", "id", activity.getPackageName());
            int identifier4 = activity.getResources().getIdentifier("dotFormatTs", "id", activity.getPackageName());
            int identifier5 = activity.getResources().getIdentifier("btnForceUpdateEpg", "id", activity.getPackageName());
            View viewFindViewById = activity.findViewById(identifier);
            View viewFindViewById2 = activity.findViewById(identifier2);
            final View viewFindViewById3 = activity.findViewById(identifier3);
            final View viewFindViewById4 = activity.findViewById(identifier4);
            View viewFindViewById5 = activity.findViewById(identifier5);
            if (viewFindViewById3 != null && viewFindViewById4 != null) {
                updateFormatDots(activity, viewFindViewById3, viewFindViewById4);
                if (viewFindViewById != null) {
                    viewFindViewById.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.utils.SettingsHelper.2
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view) {
                            StreamFormatHelper.setStreamFormat(activity, StreamFormatHelper.FORMAT_HLS);
                            SettingsHelper.updateFormatDots(activity, viewFindViewById3, viewFindViewById4);
                            Toast.makeText(activity, "Formato HLS (.m3u8) fixado para este perfil", 0).show();
                        }
                    });
                }
                if (viewFindViewById2 != null) {
                    viewFindViewById2.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.utils.SettingsHelper.3
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view) {
                            StreamFormatHelper.setStreamFormat(activity, StreamFormatHelper.FORMAT_TS);
                            SettingsHelper.updateFormatDots(activity, viewFindViewById3, viewFindViewById4);
                            Toast.makeText(activity, "Formato MPEG-TS (.ts) fixado para este perfil", 0).show();
                        }
                    });
                }
            }
            if (viewFindViewById5 != null) {
                viewFindViewById5.setOnClickListener(new View.OnClickListener() { // from class: com.studio.gpcpro.iptv.utils.SettingsHelper.4
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        if (!ChannelGroupPrefs.isEpgEnabled(activity)) {
                            Toast.makeText(activity, "Ative o Guia de Programação (EPG) acima primeiro.", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        EpgUpdateHelper.forceRefreshEpg(activity);
                    }
                });
            }
        } catch (Exception unused) {
        }
        setupQualityGrouping(activity);
    }

    public static void updateFormatDots(Activity activity, View view, View view2) {
        if (activity == null) {
            return;
        }
        try {
            int identifier = activity.getResources().getIdentifier("bg_icon_circle", "drawable", activity.getPackageName());
            if (StreamFormatHelper.FORMAT_TS.equalsIgnoreCase(StreamFormatHelper.getStreamFormat(activity))) {
                if (view != null) {
                    if (identifier != 0) {
                        view.setBackgroundResource(identifier);
                    } else {
                        view.setBackgroundColor(-7829368);
                    }
                }
                if (view2 != null) {
                    view2.setBackgroundColor(Color.parseColor("#E5A00D"));
                    return;
                }
                return;
            }
            if (view != null) {
                view.setBackgroundColor(Color.parseColor("#E5A00D"));
            }
            if (view2 != null) {
                if (identifier != 0) {
                    view2.setBackgroundResource(identifier);
                } else {
                    view2.setBackgroundColor(-7829368);
                }
            }
        } catch (Exception unused) {
        }
    }

    public static void updateQualityGroupingUI(Activity activity) {
        if (activity == null) {
            return;
        }
        try {
            Resources resources = activity.getResources();
            String packageName = activity.getPackageName();
            int identifier = resources.getIdentifier("bg_icon_circle", "drawable", packageName);
            int color = Color.parseColor("#E5A00D");
            View viewFindViewById = activity.findViewById(resources.getIdentifier("dotGroupChannels", "id", packageName));
            boolean zIsGroupingEnabled = ChannelGroupPrefs.isGroupingEnabled(activity);
            if (viewFindViewById != null) {
                if (zIsGroupingEnabled) {
                    viewFindViewById.setBackgroundColor(color);
                } else if (identifier != 0) {
                    viewFindViewById.setBackgroundResource(identifier);
                }
            }
            TextView textView = (TextView) activity.findViewById(resources.getIdentifier("tvGroupChannelsState", "id", packageName));
            if (textView != null) {
                textView.setText(zIsGroupingEnabled ? "Agrupar qualidades (SD, HD, FHD): Ligado" : "Agrupar qualidades (SD, HD, FHD): Desligado");
            }
            TextView textView2 = (TextView) activity.findViewById(resources.getIdentifier("tvPreferredQualityState", "id", packageName));
            if (textView2 != null) {
                textView2.setText("Qualidade preferida ao abrir: " + ChannelGroupPrefs.getPreferredQuality(activity));
            }
            View viewFindViewById2 = activity.findViewById(resources.getIdentifier("dotAutoFallback", "id", packageName));
            TextView textView3 = (TextView) activity.findViewById(resources.getIdentifier("tvAutoFallbackState", "id", packageName));
            boolean zIsAutoFallbackEnabled = ChannelGroupPrefs.isAutoFallbackEnabled(activity);
            if (viewFindViewById2 != null) {
                if (zIsAutoFallbackEnabled) {
                    viewFindViewById2.setBackgroundColor(color);
                } else if (identifier != 0) {
                    viewFindViewById2.setBackgroundResource(identifier);
                }
            }
            if (textView3 != null) {
                textView3.setText(zIsAutoFallbackEnabled ? "Troca automática na instabilidade: Ligado" : "Troca automática na instabilidade: Desligado");
            }
            View dotEpg = activity.findViewById(resources.getIdentifier("dotEpgEnabled", "id", packageName));
            TextView tvEpg = (TextView) activity.findViewById(resources.getIdentifier("tvEpgEnabledState", "id", packageName));
            boolean isEpgEnabled = ChannelGroupPrefs.isEpgEnabled(activity);
            if (dotEpg != null) {
                if (isEpgEnabled) {
                    dotEpg.setBackgroundColor(color);
                } else if (identifier != 0) {
                    dotEpg.setBackgroundResource(identifier);
                }
            }
            if (tvEpg != null) {
                tvEpg.setText(isEpgEnabled ? "Guia de Programação (EPG): Ligado" : "Guia de Programação (EPG): Desligado");
            }
        } catch (Exception unused) {
        }
    }
}
