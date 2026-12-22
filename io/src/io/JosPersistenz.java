package io;

import domainLogic.Geschaeftslogik;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class JosPersistenz {
    private static final String STANDARD_DATEI = "automat_jos.ser";

    public static void save(Geschaeftslogik gl) throws IOException {
        save(gl, STANDARD_DATEI);
    }

    public static void save(Geschaeftslogik gl, String dateiname) throws IOException {
        DateiPruefer.pruefeDateiname(dateiname);
        if (gl == null) {
            throw new IllegalArgumentException("Geschaeftslogik darf nicht null sein.");
        }
        try (ObjectOutputStream out = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(dateiname)))) {
            out.writeObject(gl);
        }
    }

    public static Geschaeftslogik load() throws IOException, ClassNotFoundException {
        return load(STANDARD_DATEI);
    }

    public static Geschaeftslogik load(String dateiname) throws IOException, ClassNotFoundException {
        DateiPruefer.pruefeDateiname(dateiname);
        try (ObjectInputStream in = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(dateiname)))) {
            return (Geschaeftslogik) in.readObject();
        }
    }
}