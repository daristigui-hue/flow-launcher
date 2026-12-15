package mx.kuoz.launcher;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.LauncherActivityInfo;
import android.content.pm.LauncherApps;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Process;
import android.os.UserHandle;
import android.os.UserManager;
import android.util.DisplayMetrics;
import android.widget.RemoteViews;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Widget vertical con las favoritas de Flow, para ponerlo en cualquier otro launcher.
 * Lee las mismas preferencias que MainActivity (favs, skin, iconos, carpetas, pausa) y dibuja los
 * renglones en reposo con el mismo estilo que LauncherView.fila(): ladeados, con sangría escalonada,
 * sombra dura y cuadro de ícono. Si cambia el estilo de allá, cambiarlo aquí también.
 * Todo el dibujo va en UN bitmap (los renglones se encimarían al girar) y encima van zonas
 * transparentes, una por renglón, que llevan el toque.
 */
public class WidgetFavoritas extends AppWidgetProvider {
    private static final float[] ROT = {-4f, -2.5f, -5f, -3f};      // = LauncherView.ROT
    private static final float[] SANGRIA = {0f, 14f, 4f, 22f};      // = LauncherView.SANGRIA
    private static final float[] CUADRO = {.1f, 0, 1, .06f, .9f, 1, 0, .92f};
    private static final long MAX_PIXELES = 1_800_000L;             // tope del bitmap (límite de RemoteViews)

    /** Lo que ya se resolvió de una favorita. */
    private static final class Fila {
        String nombre, sub;          // sub: «N APPS» en carpetas
        Bitmap icono;
        char inicial;                // para carpetas
        boolean carpeta;
        PendingIntent toque;
    }

    /** Redibuja todos los widgets puestos. Se llama desde MainActivity al salir de Flow. */
    public static void refresca(Context ctx) {
        try {
            AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
            int[] ids = mgr.getAppWidgetIds(new ComponentName(ctx, WidgetFavoritas.class));
            for (int id : ids) actualiza(ctx, mgr, id);
        } catch (Exception ignorado) { }
    }

    @Override
    public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) actualiza(ctx, mgr, id);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context ctx, AppWidgetManager mgr, int id, Bundle opc) {
        actualiza(ctx, mgr, id);
    }

    private static void actualiza(Context ctx, AppWidgetManager mgr, int id) {
        try {
            mgr.updateAppWidget(id, arma(ctx, mgr, id));
        } catch (Throwable e) {
            // Mejor un widget vacío que uno roto
            mgr.updateAppWidget(id, new RemoteViews(ctx.getPackageName(), R.layout.widget_favoritas));
        }
    }

    private static RemoteViews arma(Context ctx, AppWidgetManager mgr, int id) {
        DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
        float dens = dm.density;
        Bundle o = mgr.getAppWidgetOptions(id);
        boolean vertical = ctx.getResources().getConfiguration().orientation != android.content.res.Configuration.ORIENTATION_LANDSCAPE;
        int anchoDp = o.getInt(vertical ? AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH : AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 220);
        int altoDp = o.getInt(vertical ? AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT : AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 320);
        if (anchoDp < 80) anchoDp = 220;
        if (altoDp < 80) altoDp = 320;

        // Si el widget es enorme, se dibuja a menor densidad y el ImageView lo estira (fitXY)
        float d = dens;
        while ((long) (anchoDp * d) * (long) (altoDp * d) > MAX_PIXELES && d > 1f) d *= .85f;
        int w = Math.max(1, Math.round(anchoDp * d)), h = Math.max(1, Math.round(altoDp * d));

        SharedPreferences prefs = ctx.getSharedPreferences("launcher", Context.MODE_PRIVATE);
        Skin skin = Skin.por(ctx, prefs.getString("skin", "p5"));
        boolean iconos = prefs.getBoolean("iconos", true);

        float minFila = 44 * d, maxFila = 64 * d;
        int caben = Math.max(1, (int) Math.floor(h / minFila));
        List<Fila> filas = filas(ctx, prefs, iconos, Math.round(34 * d), id, caben);
        int n = Math.max(1, filas.size());
        float filaAlto = Math.max(minFila, Math.min(maxFila, (float) h / n));   // misma fórmula que LauncherView

        RemoteViews rv = new RemoteViews(ctx.getPackageName(), R.layout.widget_favoritas);
        rv.removeAllViews(R.id.zonas);
        Bitmap lienzo = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(lienzo);
        Paint t = new Paint(Paint.ANTI_ALIAS_FLAG);
        t.setTypeface(Typeface.create(Typeface.create("sans-serif-black", Typeface.NORMAL), 900, true));
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Path path = new Path();
        RectF rect = new RectF();

        // Zona de toque: transparente, del alto exacto de un renglón (un solo bitmap ALPHA_8 compartido)
        Bitmap zona = Bitmap.createBitmap(w, Math.max(1, Math.round(filaAlto)), Bitmap.Config.ALPHA_8);

        for (int i = 0; i < filas.size(); i++) {
            Fila f = filas.get(i);
            dibuja(c, t, p, path, rect, skin, f, i, i * filaAlto + filaAlto / 2f, filaAlto, d, w, iconos);
            RemoteViews z = new RemoteViews(ctx.getPackageName(), R.layout.widget_zona);
            z.setImageViewBitmap(R.id.zona, zona);
            z.setOnClickPendingIntent(R.id.zona, f.toque);
            rv.addView(R.id.zonas, z);
        }
        rv.setImageViewBitmap(R.id.dibujo, lienzo);
        return rv;
    }

    /** Resuelve las favoritas guardadas en prefs «favs» (una clave por línea) a nombre, ícono y toque. */
    private static List<Fila> filas(Context ctx, SharedPreferences prefs, boolean iconos, int lado, int widgetId, int max) {
        List<Fila> res = new ArrayList<>();
        String guardadas = prefs.getString("favs", null);
        if (guardadas == null || guardadas.isEmpty()) return res;
        LauncherApps la = ctx.getSystemService(LauncherApps.class);
        UserManager um = ctx.getSystemService(UserManager.class);
        List<Carpeta> carpetas = Carpeta.deJson(prefs.getString("carpetas", null));
        Set<String> pausadas = new HashSet<>();
        String pau = prefs.getString("pausa", "");
        if (!pau.isEmpty()) pausadas.addAll(Arrays.asList(pau.split("\n")));
        Set<String> ocultas = new HashSet<>();
        String ocu = prefs.getString("ocultas", "");
        if (!ocu.isEmpty()) ocultas.addAll(Arrays.asList(ocu.split("\n")));
        int dens = ctx.getResources().getDisplayMetrics().densityDpi;

        for (String clave : guardadas.split("\n")) {
            if (res.size() >= max) break;
            Fila f = new Fila();
            if (clave.startsWith(LauncherView.CARPETA)) {
                String cid = clave.substring(LauncherView.CARPETA.length());
                Carpeta cp = null;
                for (Carpeta x : carpetas) if (x.id.equals(cid)) { cp = x; break; }
                if (cp == null) continue;
                f.carpeta = true;
                f.nombre = cp.nombre.toUpperCase();
                f.inicial = cp.inicial();
                f.sub = cp.claves.size() + " APPS";
                f.toque = porFlow(ctx, "w_carpeta", cid, widgetId);
                res.add(f);
                continue;
            }
            if (ocultas.contains(clave)) continue;
            int barra = clave.lastIndexOf('|');
            if (barra <= 0) continue;
            ComponentName comp = ComponentName.unflattenFromString(clave.substring(0, barra));
            if (comp == null) continue;
            UserHandle user;
            try { user = um.getUserForSerialNumber(Long.parseLong(clave.substring(barra + 1))); }
            catch (NumberFormatException e) { continue; }
            if (user == null) continue;
            LauncherActivityInfo info = null;
            for (LauncherActivityInfo x : la.getActivityList(comp.getPackageName(), user)) {
                if (x.getComponentName().equals(comp)) { info = x; break; }
            }
            if (info == null) continue;   // desinstalada
            f.nombre = info.getLabel().toString().toUpperCase();
            if (iconos) {
                try {
                    Drawable dr = info.getBadgedIcon(dens);
                    Bitmap b = Bitmap.createBitmap(lado, lado, Bitmap.Config.ARGB_8888);
                    Canvas cv = new Canvas(b);
                    dr.setBounds(0, 0, lado, lado);
                    dr.draw(cv);
                    f.icono = b;
                } catch (Exception ignorado) { }
            }
            // Directo si no tiene pausa y es del perfil principal; si no, pasa por Flow
            // (la pausa y los perfiles de trabajo solo los maneja él)
            if (!pausadas.contains(clave) && user.equals(Process.myUserHandle())) {
                Intent in = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                        .setComponent(comp).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
                f.toque = PendingIntent.getActivity(ctx, clave.hashCode(), in, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            } else {
                f.toque = porFlow(ctx, "w_clave", clave, widgetId);
            }
            res.add(f);
        }
        return res;
    }

    /** Toque que abre Flow con una orden (abrir esa app con su pausa, o esa carpeta). */
    private static PendingIntent porFlow(Context ctx, String extra, String valor, int widgetId) {
        Intent in = new Intent(ctx, MainActivity.class).setAction(Intent.ACTION_MAIN)
                .setData(Uri.parse("flow://widget/" + extra + "/" + Uri.encode(valor)))   // distingue un PendingIntent de otro
                .putExtra(extra, valor)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return PendingIntent.getActivity(ctx, (extra + valor).hashCode(), in, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    private static void poligono(Canvas c, Path path, Paint p, float x, float y, float w, float h, float[] pts, int color) {
        path.reset();
        path.moveTo(x + pts[0] * w, y + pts[1] * h);
        for (int i = 2; i < pts.length; i += 2) path.lineTo(x + pts[i] * w, y + pts[i + 1] * h);
        path.close();
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        c.drawPath(path, p);
    }

    /** Un renglón en reposo: copia de la rama «ni elegido ni levantado» de LauncherView.fila(). */
    private static void dibuja(Canvas c, Paint t, Paint p, Path path, RectF rect, Skin skin, Fila f, int i,
                               float centro, float filaAlto, float d, int ancho, boolean iconos) {
        c.save();
        c.translate(18 * d + SANGRIA[i % 4] * d, centro);
        c.rotate(ROT[i % 4]);

        t.setTextAlign(Paint.Align.LEFT);
        t.setLetterSpacing(-.01f);
        t.setTextSize(Math.min(30 * d, filaAlto * .47f));

        float tx = 6 * d;
        float lado = Math.min(34 * d, filaAlto * .55f);
        if (f.carpeta) {
            poligono(c, path, p, 6 * d, -lado / 2 - 5 * d, lado * .5f, 7 * d, new float[]{0, .2f, .8f, 0, 1, 1, 0, 1}, skin.hielo);
            poligono(c, path, p, 6 * d, -lado / 2, lado, lado, CUADRO, skin.fuerte);
            Paint.Align al = t.getTextAlign();
            float tam = t.getTextSize();
            t.setTextAlign(Paint.Align.CENTER);
            t.setTextSize(lado * .5f);
            t.setColor(skin.blanco);
            c.drawText(String.valueOf(f.inicial), 6 * d + lado / 2, lado * .18f, t);
            t.setTextSize(tam);
            t.setTextAlign(al);
            tx = 6 * d + lado + 12 * d;
        } else if (iconos) {
            poligono(c, path, p, 6 * d, -lado / 2, lado, lado, CUADRO, skin.hielo);
            if (f.icono != null) {
                float m = lado * .1f;
                rect.set(6 * d + m, -lado / 2 + m, 6 * d + lado - m, lado / 2 - m);
                c.drawBitmap(f.icono, null, rect, null);
            } else {
                float tam = t.getTextSize();
                t.setTextAlign(Paint.Align.CENTER);
                t.setTextSize(lado * .5f);
                t.setColor(Color.BLACK);
                c.drawText(f.nombre.isEmpty() ? "#" : f.nombre.substring(0, 1), 6 * d + lado / 2, lado * .18f, t);
                t.setTextSize(tam);
                t.setTextAlign(Paint.Align.LEFT);
            }
            tx = 6 * d + lado + 12 * d;
        }

        // El nombre debe caber en el ancho del widget (en Flow ocupa toda la pantalla)
        float disponible = ancho - (18 + SANGRIA[i % 4]) * d - tx - 14 * d;
        float medido = t.measureText(f.nombre);
        if (medido > disponible && disponible > 0) {
            t.setTextSize(Math.max(t.getTextSize() * .6f, t.getTextSize() * disponible / medido));
        }

        float ty = t.getTextSize() * .36f;
        t.setColor(Color.BLACK); t.setAlpha(170);
        c.drawText(f.nombre, tx + 3 * d, ty + 3 * d, t);
        t.setAlpha(255);
        t.setColor(skin.blanco);
        c.drawText(f.nombre, tx, ty, t);
        if (f.sub != null) {
            float esp = t.getLetterSpacing();
            t.setTextSize(10 * d); t.setLetterSpacing(.2f);
            t.setColor(skin.cian);
            c.drawText(f.sub, tx + 2 * d, ty + 14 * d, t);
            t.setLetterSpacing(esp);
        }
        c.restore();
    }
}
