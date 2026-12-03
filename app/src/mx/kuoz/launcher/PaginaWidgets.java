package mx.kuoz.launcher;

import android.appwidget.AppWidgetHost;
import android.appwidget.AppWidgetHostView;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProviderInfo;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Pantalla a la izquierda del inicio (y de cada carpeta) donde viven los widgets de Android.
 * Son vistas nativas del sistema (AppWidgetHost), no se dibujan en el Canvas: por eso van en una
 * capa propia encima de LauncherView. Deslizar ← o «atrás» la cierra.
 */
final class PaginaWidgets extends FrameLayout {

    interface Oyente {
        void cerrarPagina();
        void agregar();                          // el usuario tocó «+ WIDGET»
        void quitar(int id);
        void elegido(AppWidgetProviderInfo p);   // eligió uno del selector
    }

    private final Oyente oyente;
    private final AppWidgetHost host;
    private final AppWidgetManager mgr;
    private final float d;
    private Skin skin;
    private final TextView titulo, pista, mas, cerrar;
    private final LinearLayout lista;
    private final ScrollView sv;
    private final LinearLayout barra;
    private boolean selector;
    private float x0, y0;

    PaginaWidgets(Context c, Skin skin, AppWidgetHost host, AppWidgetManager mgr, Oyente oyente) {
        super(c);
        this.skin = skin; this.host = host; this.mgr = mgr; this.oyente = oyente;
        d = c.getResources().getDisplayMetrics().density;
        setClickable(true);
        setBackgroundColor(skin.abismo);

        titulo = texto(c, 26, skin.blanco);
        pista = texto(c, 12, skin.hielo);
        LinearLayout cab = new LinearLayout(c);
        cab.setOrientation(LinearLayout.VERTICAL);
        cab.setPadding((int) (22 * d), (int) (14 * d), (int) (22 * d), (int) (10 * d));
        cab.addView(titulo);
        cab.addView(pista);
        addView(cab, new LayoutParams(-1, -2, Gravity.TOP));

        sv = new ScrollView(c);
        lista = new LinearLayout(c);
        lista.setOrientation(LinearLayout.VERTICAL);
        lista.setPadding((int) (16 * d), 0, (int) (16 * d), (int) (24 * d));
        sv.addView(lista, new ViewGroup.LayoutParams(-1, -2));
        addView(sv, new LayoutParams(-1, -1));

        barra = new LinearLayout(c);
        barra.setOrientation(LinearLayout.HORIZONTAL);
        barra.setGravity(Gravity.CENTER);
        mas = boton(c, "+ WIDGET", skin.fuerte, skin.blanco);
        mas.setOnClickListener(v -> oyente.agregar());
        cerrar = boton(c, "INICIO ›", skin.marino, skin.blanco);
        cerrar.setOnClickListener(v -> alCerrar());
        barra.addView(mas, new LinearLayout.LayoutParams(0, (int) (48 * d), 1));
        View sep = new View(c);
        barra.addView(sep, new LinearLayout.LayoutParams((int) (12 * d), 1));
        barra.addView(cerrar, new LinearLayout.LayoutParams(0, (int) (48 * d), 1));
        barra.setPadding((int) (16 * d), (int) (8 * d), (int) (16 * d), (int) (8 * d));
        addView(barra, new LayoutParams(-1, -2, Gravity.BOTTOM));
        setVisibility(GONE);
    }

    void setSkin(Skin s) { skin = s; setBackgroundColor(s.abismo); }

    /** Los márgenes de las barras del sistema: la lista no queda debajo. */
    void setInsets(int arriba, int abajo) {
        setPadding(0, arriba, 0, abajo);
        sv.setPadding(0, (int) (74 * d), 0, (int) (64 * d));
        sv.setClipToPadding(true);
    }

    boolean enSelector() { return selector; }

    /** «‹ CANCELAR» en el selector; si no, cierra la página. */
    void alCerrar() {
        if (selector) { oyente.agregar(); selector = false; } else oyente.cerrarPagina();
    }

    /** Muestra los widgets de un destino. */
    void mostrar(String nombre, List<Integer> ids) {
        selector = false;
        titulo.setText("WIDGETS · " + nombre);
        pista.setText(ids.isEmpty() ? "NINGUNO TODAVÍA · TOCA «+ WIDGET»" : "DESLIZA ← PARA REGRESAR");
        mas.setVisibility(VISIBLE);
        cerrar.setText("INICIO ›");
        lista.removeAllViews();
        final int ancho = getResources().getDisplayMetrics().widthPixels - (int) (32 * d);
        for (int id : ids) {
            try {
                final AppWidgetProviderInfo info = mgr.getAppWidgetInfo(id);
                if (info == null) continue;
                final AppWidgetHostView hv = host.createView(getContext(), id, info);
                hv.setAppWidget(id, info);
                int alto = Math.max(info.minHeight, (int) (96 * d));
                FrameLayout caja = new FrameLayout(getContext());
                caja.addView(hv, new LayoutParams(-1, alto));
                TextView x = texto(getContext(), 16, skin.blanco);
                x.setText("✕");
                x.setGravity(Gravity.CENTER);
                x.setBackgroundColor(0xaa000000);
                final int wid = id;
                x.setOnClickListener(v -> oyente.quitar(wid));
                LayoutParams lx = new LayoutParams((int) (36 * d), (int) (36 * d), Gravity.TOP | Gravity.END);
                caja.addView(x, lx);
                LinearLayout.LayoutParams lc = new LinearLayout.LayoutParams(-1, -2);
                lc.topMargin = (int) (12 * d);
                lista.addView(caja, lc);
                final int wDp = (int) (ancho / d), hDp = (int) (alto / d);
                hv.post(() -> { try { hv.updateAppWidgetSize(null, wDp, hDp, wDp, hDp); } catch (Exception ignorado) { } });
            } catch (Exception ignorado) { }
        }
    }

    /** Lista de widgets instalados para elegir uno. */
    void selector(List<AppWidgetProviderInfo> provs) {
        selector = true;
        titulo.setText("ELIGE UN WIDGET");
        pista.setText(provs.size() + " DISPONIBLES");
        mas.setVisibility(GONE);
        cerrar.setText("‹ CANCELAR");
        lista.removeAllViews();
        final PackageManager pm = getContext().getPackageManager();
        List<Object[]> filas = new ArrayList<>();
        for (AppWidgetProviderInfo p : provs) {
            String app = p.provider.getPackageName();
            try { app = pm.getApplicationLabel(pm.getApplicationInfo(app, 0)).toString(); } catch (Exception ignorado) { }
            String nom = app;
            try { nom = p.loadLabel(pm); } catch (Exception ignorado) { }
            filas.add(new Object[]{app.toUpperCase(), nom, p});
        }
        Collections.sort(filas, (a, b) -> ((String) a[0]).compareTo((String) b[0]));
        for (Object[] f : filas) {
            final AppWidgetProviderInfo p = (AppWidgetProviderInfo) f[2];
            TextView v = texto(getContext(), 15, skin.blanco);
            v.setText(f[0] + "\n" + f[1]);
            v.setPadding((int) (12 * d), (int) (12 * d), (int) (12 * d), (int) (12 * d));
            v.setBackgroundColor(skin.marino);
            v.setOnClickListener(x -> oyente.elegido(p));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.topMargin = (int) (8 * d);
            lista.addView(v, lp);
        }
        sv.scrollTo(0, 0);
    }

    /** Entra deslizándose desde la izquierda. */
    void abre() {
        setVisibility(VISIBLE);
        bringToFront();
        setTranslationX(-getResources().getDisplayMetrics().widthPixels);
        animate().translationX(0).setDuration(240).start();
    }

    void cierra() {
        selector = false;
        animate().translationX(-getResources().getDisplayMetrics().widthPixels).setDuration(200)
            .withEndAction(() -> setVisibility(GONE)).start();
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent e) {
        if (e.getActionMasked() == MotionEvent.ACTION_DOWN) { x0 = e.getX(); y0 = e.getY(); }
        else if (e.getActionMasked() == MotionEvent.ACTION_MOVE && !selector) {
            float dx = e.getX() - x0, dy = e.getY() - y0;
            if (-dx > 90 * d && Math.abs(dx) > Math.abs(dy) * 1.5f) { oyente.cerrarPagina(); return true; }
        }
        return false;
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) { return true; }

    private TextView texto(Context c, int sp, int color) {
        TextView t = new TextView(c);
        t.setTypeface(Typeface.create(Typeface.create("sans-serif-black", Typeface.NORMAL), 900, true));
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTextColor(color);
        t.setLetterSpacing(.08f);
        return t;
    }

    private TextView boton(Context c, String s, int fondo, int color) {
        TextView t = texto(c, 15, color);
        t.setText(s);
        t.setGravity(Gravity.CENTER);
        t.setBackgroundColor(fondo);
        return t;
    }
}
