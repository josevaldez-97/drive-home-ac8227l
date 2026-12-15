package com.ac8227l.drivehome;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.util.Locale;
import java.util.function.BooleanSupplier;

/** Responsive presentation over MediaPanel and its existing actions. */
final class LabMediaView extends LinearLayout {
    private static final int COMPACT = 1;
    private static final int HORIZONTAL_MODEL = 2;
    private boolean inline;
    private static final int PREMIUM = 3;
    private static final int RADIO = 4;
    // SPORT is also selectable. MINIMAL remains the original automatic view-only variant.
    private static final int SPORT = 5;
    private static final int MINIMAL = 6;
    private static final int TRANSPARENT = 7, VINYL = 8, VERTICAL_MODEL = 9, PREMIUM_MODEL = 10;
    private String fixedType;
    private String fixedLabel;

    private final MediaPanel media;
    private final TextView source, title, artist, times;
    private final LinearLayout information, metadata, transport, playbackProgress;
    private final ImageView artwork;
    private final ProgressBar progress;
    private final TextView[] buttons = new TextView[3];
    private final boolean compact;
    private int style, accent;
    private int controlSize = 26, controlColor, controlBackground;
    private boolean reverseControls;
    private MediaState snapshot;
    private int glyphSize = 26;

    static int automaticStyle(int preset) {
        switch (preset) {
            case 0: return MINIMAL;
            case 2: return SPORT;
            case 3:
            case 4: return PREMIUM;
            default: return 0;
        }
    }

    LabMediaView(Context context, MediaPanel media, Runnable select, BooleanSupplier active, boolean compact) {
        this(context, media, select, active, compact, 0);
    }

    LabMediaView(Context context, MediaPanel media, Runnable select, BooleanSupplier active, boolean compact, int style) {
        super(context);
        this.media = media;
        this.compact = compact;
        this.style = style;
        accent = accentFor(style);
        setOrientation(VERTICAL);
        setPadding(dp(4), dp(4), dp(4), dp(4));

        source = label(14, accent);
        source.setTag("lab-secondary");
        source.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        source.setOnClickListener(v -> { if (active.getAsBoolean()) { if (fixedType==null) select.run(); else openFixed(); } });
        addView(source, new LayoutParams(-1, dp(48)));

        information = new LinearLayout(context);
        information.setGravity(Gravity.CENTER_VERTICAL);
        addView(information, new LayoutParams(-1, 0, 1));

        artwork = new ImageView(context);
        artwork.setTag("lab-media-artwork");
        artwork.setScaleType(ImageView.ScaleType.FIT_CENTER);
        int artworkSize = dp(style == PREMIUM_MODEL ? 84 : style == PREMIUM ? (compact ? 76 : 104) : style==VINYL?74:60);
        LayoutParams artworkParams = new LayoutParams(artworkSize, artworkSize);
        artworkParams.rightMargin = dp(10);
        information.addView(artwork, artworkParams);

        metadata = new LinearLayout(context);
        metadata.setOrientation(VERTICAL);
        metadata.setGravity(Gravity.CENTER_VERTICAL);
        information.addView(metadata, new LayoutParams(0, -1, 1));
        title = label(style == RADIO ? 26 : compact || style == COMPACT ? 20 : 24, 0xfff4f8fc);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        OnClickListener open = v -> {
            if (active.getAsBoolean()) { if (fixedType==null) HomeMedia.open(getContext(),media,snapshot); else openFixed(); }
        };
        information.setOnClickListener(open);
        metadata.setOnClickListener(open);
        artwork.setOnClickListener(open);
        metadata.addView(title, new LayoutParams(-1, -2));

        artist = label(14, 0xffd8e7f2);
        artist.setTag("lab-secondary");
        metadata.addView(artist, new LayoutParams(-1, -2));
        if (style == MINIMAL || style == COMPACT) {
            title.setGravity(Gravity.CENTER);
            artist.setGravity(Gravity.CENTER);
        }

        playbackProgress = new LinearLayout(context);
        playbackProgress.setOrientation(VERTICAL);
        playbackProgress.setGravity(Gravity.CENTER_VERTICAL);
        progress = new ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(1000);
        progress.setProgressTintList(ColorStateList.valueOf(accent));
        progress.setProgressBackgroundTintList(ColorStateList.valueOf(0xff41515a));
        progress.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        playbackProgress.addView(progress, new LayoutParams(-1, dp(4)));
        times = label(12, 0xffd8e7f2);
        times.setTag("lab-media-progress");
        playbackProgress.addView(times, new LayoutParams(-1, dp(20)));
        addView(playbackProgress, new LayoutParams(-1, dp(24)));

        transport = new LinearLayout(context);
        addView(transport, new LayoutParams(-1, dp(48)));
        for (int i = 0; i < buttons.length; i++) {
            final int at = i;
            TextView control = new TextView(context);
            control.setGravity(Gravity.CENTER);
            control.setTag("lab-media:" + i);
            buttons[i] = control;
            transport.addView(control, new LayoutParams(0, -1, 1));
            control.setOnClickListener(v -> {
                if (active.getAsBoolean() && (fixedType==null || snapshot.hasSource())) {
                    if (at == 1) media.center(snapshot);
                    else media.send(at == 0 ? 16 : 32, snapshot);
                    update();
                }
            });
        }
        setOnLongClickListener(v -> {
            if (!active.getAsBoolean()) return false;
            media.open();
            return true;
        });
        appearance(26, 0, 0, false);
    }

    void sourceType(String type) {
        if ("media".equals(type)) return;
        fixedType = type;
        fixedLabel = WidgetRegistry.get(type).title;
        update();
    }

    static boolean matchesSource(String type, MediaState state) {
        if (!state.hasSource()) return false;
        // The Android music package hosts both USB and Bluetooth, so only its OEM route distinguishes them.
        if (WidgetRegistry.USB.equals(type)) return state.oemType == 0;
        if (WidgetRegistry.BLUETOOTH.equals(type)) return state.oemType == 7;
        return WidgetRegistry.RADIO.equals(type) && (state.oemType == 1
                || (state.token != null && "com.jancar.radio".equals(state.source)));
    }

    private void openFixed() {
        if (!(getContext() instanceof NativeDriveActivity)) return;
        String target = WidgetRegistry.USB.equals(fixedType) ? "music"
                : WidgetRegistry.BLUETOOTH.equals(fixedType) ? "bluetooth_audio" : "radio";
        ((NativeDriveActivity)getContext()).openTarget(target);
    }

    boolean isSource(TextView label) { return source == label; }

    void accent(Integer override) {
        int next = override == null ? accentFor(style) : override;
        if (accent == next) return;
        accent = next;
        progress.setProgressTintList(ColorStateList.valueOf(accent));
        if (controlColor == 0) buttons[1].setCompoundDrawableTintList(ColorStateList.valueOf(accent));
    }

    int style() { return style; }

    void style(int next) {
        if (style == next) return;
        style = next;
        accent = accentFor(style);
        information.setOrientation(style==VERTICAL_MODEL ? LinearLayout.VERTICAL : HORIZONTAL);
        metadata.setLayoutParams(style==VERTICAL_MODEL ? new LayoutParams(-1,0,1)
                : new LayoutParams(0,-1,1));
        artwork.setBackground(style==VINYL ? vinylBackground() : null);
        artwork.setClipToOutline(style==VINYL);
        title.setTypeface(style==RADIO ? Typeface.MONOSPACE : Typeface.DEFAULT,Typeface.BOLD);
        source.setTextColor(accent);
        title.setTextSize(style == RADIO ? 26 : compact || style == COMPACT ? 20 : 24);
        int gravity = style == MINIMAL || style == COMPACT ? Gravity.CENTER : Gravity.CENTER_VERTICAL;
        title.setGravity(gravity);
        artist.setGravity(gravity);
        LayoutParams params = (LayoutParams) artwork.getLayoutParams();
        params.width = params.height = dp(style == PREMIUM_MODEL ? 84 : style == PREMIUM ? (compact ? 76 : 104) : style==VINYL?74:60);
        artwork.setLayoutParams(params);
        progress.setProgressTintList(ColorStateList.valueOf(accent));
        appearance(controlSize, controlColor, controlBackground, reverseControls);
        requestLayout();
    }

    private static android.graphics.drawable.GradientDrawable vinylBackground() {
        android.graphics.drawable.GradientDrawable disk = new android.graphics.drawable.GradientDrawable();
        disk.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        disk.setColor(0xff12202b);
        return disk;
    }

    private static int accentFor(int style) {
        return style == PREMIUM_MODEL ? 0xffe7c78d : style == SPORT ? 0xffff784d : style == COMPACT ? 0xff8ab4f8 :
                style == RADIO ? 0xff45aaff : style == MINIMAL ? 0xfff4f8fc : 0xff46d4bd;
    }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        int available = Math.max(0, MeasureSpec.getSize(heightSpec) - getPaddingTop() - getPaddingBottom());
        int controlsHeight = Math.min(available, dp(48));
        int aboveControls = available - controlsHeight;
        // Use one row only when it preserves all three 48 dp targets and no source or timeline is displaced.
        int contentWidth = MeasureSpec.getSize(widthSpec) - getPaddingLeft() - getPaddingRight();
        inline = style == HORIZONTAL_MODEL && contentWidth >= dp(260) && aboveControls < dp(104)
                && available >= dp(48) && MeasureSpec.getMode(heightSpec)==MeasureSpec.EXACTLY;
        if (inline) {
            source.setVisibility(GONE);
            playbackProgress.setVisibility(GONE);
            information.setVisibility(VISIBLE);
            artwork.setVisibility(GONE);
            artist.setVisibility(available>=dp(63) && snapshot.artist!=null && !snapshot.artist.isEmpty()?VISIBLE:GONE);
            int buttonsWidth = Math.min(dp(204), Math.max(dp(144),contentWidth/2));
            information.measure(exact(contentWidth-buttonsWidth),exact(available));
            transport.measure(exact(buttonsWidth),exact(controlsHeight));
            setMeasuredDimension(MeasureSpec.getSize(widthSpec),MeasureSpec.getSize(heightSpec));
            return;
        }
        boolean lean=style==COMPACT || style==MINIMAL;
        source.setVisibility(aboveControls >= dp(104) ? VISIBLE : GONE);
        information.setVisibility(aboveControls >= dp(48) ? VISIBLE : GONE);
        artist.setVisibility(aboveControls >= dp(63) && snapshot.artist != null &&
                !snapshot.artist.isEmpty() ? VISIBLE : GONE);
        int artworkWidth = artwork.getLayoutParams().width + dp(10);
        artwork.setVisibility(style != RADIO && !lean &&
                contentWidth - artworkWidth >= dp(48) &&
                aboveControls >= dp(style == PREMIUM || style==VINYL || style==PREMIUM_MODEL ? 84 : style==VERTICAL_MODEL?140:124) && snapshot.artwork != null ? VISIBLE : GONE);
        playbackProgress.setVisibility(style != COMPACT && style != RADIO &&
                aboveControls >= dp(130) && hasProgress() ? VISIBLE : GONE);
        LayoutParams params = (LayoutParams) transport.getLayoutParams();
        if (params.height != controlsHeight) {
            params.height = controlsHeight;
            transport.setLayoutParams(params);
        }
        super.onMeasure(widthSpec, heightSpec);
    }

    private static int exact(int size) { return MeasureSpec.makeMeasureSpec(size,MeasureSpec.EXACTLY); }

    @Override protected void onLayout(boolean changed,int left,int top,int right,int bottom) {
        if(!inline) {
            super.onLayout(changed,left,top,right,bottom);
            return;
        }
        int split=getPaddingLeft()+information.getMeasuredWidth();
        information.layout(getPaddingLeft(),getPaddingTop(),split,getPaddingTop()+information.getMeasuredHeight());
        int y=(getHeight()-transport.getMeasuredHeight())/2;
        transport.layout(split,y,split+transport.getMeasuredWidth(),y+transport.getMeasuredHeight());
    }

    void update() {
        MediaState previous = snapshot;
        boolean showedProgress = previous != null && hasProgress();
        MediaState live = media.state();
        snapshot = fixedType == null || matchesSource(fixedType,live)
                ? live : MediaState.empty("Fuente inactiva");
        NativeUi.text(source, fixedType != null ? fixedLabel
                : snapshot.hasSource() ? HomeMedia.heading(snapshot.source) : "Elegir fuente ▾");
        if (fixedType != null) setContentDescription(fixedLabel + " · " +
                (snapshot.hasSource() ? snapshot.displayTitle() : "Fuente inactiva"));
        NativeUi.text(title, snapshot.hasSource() ? snapshot.displayTitle() : fixedType==null?"Sin reproducción":fixedLabel+" · inactiva");
        NativeUi.text(artist, snapshot.artist == null ? "" : snapshot.artist);
        NativeUi.image(artwork, snapshot.artwork);
        boolean available = hasProgress();
        NativeUi.text(times, available ? time(snapshot.position) + " / " + time(snapshot.duration) : "");
        progress.setProgress(available ? (int) (1000 * Math.min(
                1d, (double) snapshot.position / snapshot.duration)) : 0);
        if (previous == null || showedProgress != available ||
                (previous.artwork == null) != (snapshot.artwork == null) ||
                TextUtils.isEmpty(previous.artist) != TextUtils.isEmpty(snapshot.artist)) {
            requestLayout();
        }

        for (int i = 0; i < buttons.length; i++) {
            TextView control = buttons[i];
            if (i == 1) {
                MediaControlStyle.bindCenterControl(control, media, snapshot, glyphSize, false, .58f);
                continue;
            }
            MediaControlStyle.bindGlyph(control, i == 0 ? MediaGlyph.PREVIOUS : MediaGlyph.NEXT, glyphSize, false);
            String reason = media.blockedReason(i == 0 ? 16 : 32, snapshot);
            NativeUi.enabled(control, reason == null);
            NativeUi.alpha(control, reason == null ? 1f : .58f);
            NativeUi.description(control, (i == 0 ? "Anterior" : "Siguiente") +
                    (reason == null ? "" : ": " + reason));
        }
    }

    void appearance(int size, int color, int background, boolean reverse) {
        controlSize = size;
        controlColor = color;
        controlBackground = background;
        reverseControls = reverse;
        glyphSize = dp(size);
        if (transport.getChildAt(0) != buttons[reverse ? 2 : 0]) {
            transport.removeAllViews();
            for (int i = 0; i < buttons.length; i++) transport.addView(buttons[reverse ? 2 - i : i]);
        }
        for (int i = 0; i < buttons.length; i++) {
            TextView button = buttons[i];
            if (background == 1 || background == 0 && (i != 1 || style == TRANSPARENT)) {
                button.setBackgroundResource(android.R.drawable.list_selector_background);
            } else if (background == 2) {
                button.setBackground(MediaControlStyle.background());
            } else {
                GradientDrawable surface = new GradientDrawable();
                surface.setColor(0x33000000 | (accent & 0xffffff));
                surface.setCornerRadius(dp(style == SPORT ? 8 : 24));
                button.setBackground(new RippleDrawable(ColorStateList.valueOf(0x26ffffff), surface, null));
            }
            int tint = color != 0 ? color : i == 1 ? accent : 0xfff4f8fc;
            button.setCompoundDrawableTintList(ColorStateList.valueOf(tint));
        }
        update();
    }

    private TextView label(int size, int color) {
        TextView label = new TextView(getContext());
        label.setTextColor(color);
        label.setTextSize(size);
        label.setGravity(Gravity.CENTER_VERTICAL);
        label.setSingleLine(true);
        label.setEllipsize(TextUtils.TruncateAt.END);
        return label;
    }

    private boolean hasProgress() {
        return snapshot.hasSource() && snapshot.position >= 0 && snapshot.duration > 0;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private static String time(long millis) {
        return (millis / 60000) + ":" + String.format(Locale.ROOT, "%02d", millis / 1000 % 60);
    }
}
