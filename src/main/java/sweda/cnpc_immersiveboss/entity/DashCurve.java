package sweda.cnpc_immersiveboss.entity;

import java.util.Locale;

/** Normalized cumulative distance curves, independent of entity physics. */
enum DashCurve {
    LINEAR, SINE_IN, SINE_OUT, SINE_IN_OUT, SMOOTHSTEP, CUBIC_IN, CUBIC_OUT;

    static DashCurve parse(Object value) {
        if (value == null) return LINEAR;
        return switch (String.valueOf(value).trim().toLowerCase(Locale.ROOT)) {
            case "linear", "线性" -> LINEAR;
            case "sinein", "sine_in", "正弦缓入" -> SINE_IN;
            case "sineout", "sine_out", "正弦缓出" -> SINE_OUT;
            case "sineinout", "sine_in_out", "正弦缓入缓出" -> SINE_IN_OUT;
            case "smoothstep", "smooth", "平滑" -> SMOOTHSTEP;
            case "cubicin", "cubic_in", "三次缓入" -> CUBIC_IN;
            case "cubicout", "cubic_out", "三次缓出" -> CUBIC_OUT;
            default -> null;
        };
    }

    double progress(double t) {
        t = Math.max(0.0D, Math.min(1.0D, t));
        return switch (this) {
            case LINEAR -> t;
            case SINE_IN -> 1.0D - Math.cos(t * Math.PI * 0.5D);
            case SINE_OUT -> Math.sin(t * Math.PI * 0.5D);
            case SINE_IN_OUT -> (1.0D - Math.cos(Math.PI * t)) * 0.5D;
            case SMOOTHSTEP -> t * t * (3.0D - 2.0D * t);
            case CUBIC_IN -> t * t * t;
            case CUBIC_OUT -> 1.0D - Math.pow(1.0D - t, 3.0D);
        };
    }
}
