package io;

final class DateiPruefer {
    private DateiPruefer() {
    }

    static void pruefeDateiname(String dateiname) {
        if (dateiname == null || dateiname.isBlank()) {
            throw new IllegalArgumentException("Dateiname darf nicht leer sein.");
        }
        if (dateiname.contains("/") || dateiname.contains("\\") || dateiname.contains("..")) {
            throw new IllegalArgumentException("Dateiname darf keinen Pfad enthalten.");
        }
    }
}