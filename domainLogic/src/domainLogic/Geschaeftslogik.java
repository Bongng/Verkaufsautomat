package domainLogic;

import kuchen.*;
import verwaltung.Hersteller;
import verwaltung.Verkaufsobjekt;

import java.io.Serializable;
import java.util.*;

public class Geschaeftslogik implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Map<String, Hersteller> allHersteller = new HashMap<>();
    private final Map<Integer, Verkaufsobjekt> allKuchen = new HashMap<>();

    private final int maxCapacity;
    private transient List<Runnable> observers = new ArrayList<>();

    public Geschaeftslogik(int maxCapacity) {
        if (maxCapacity < 0) {
            throw new IllegalArgumentException("Gesamtkapazität darf nicht negativ sein!");
        }
        this.maxCapacity = maxCapacity;
    }

    public synchronized void addObserver(Runnable observer) {
        if (observers == null) {
            observers = new ArrayList<>();
        }
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public synchronized void removeObserver(Runnable observer) {
        if (observers != null) {
            observers.remove(observer);
        }
    }

    private void notifyObservers() {
        if (observers == null) {
            return;
        }
        List<Runnable> copy = new ArrayList<>(observers);
        for (Runnable observer : copy) {
            observer.run();
        }
    }


    public synchronized List<Kuchen> eingelagerteKuchen(String s) {
        List<Kuchen> listeEingelagerteKuchen = new ArrayList<>();
        String sorte = (s != null) ? s.trim() : null;

        for (int i = 1; i <= getMaxCapacity(); i++) {
            if (!(allKuchen.get(i) instanceof Kuchen k)) {
                continue;
            }

            if (sorte == null || sorte.isBlank()) {
                listeEingelagerteKuchen.add(k);
            } else if (matchesSorte(k, sorte)) {
                listeEingelagerteKuchen.add(k);
            }
        }

        return Collections.unmodifiableList(listeEingelagerteKuchen);
    }

    private boolean matchesSorte(Kuchen k, String sorte) {
        String gesuchteSorte = sorte.toLowerCase();

        if (gesuchteSorte.equals("obsttorte")) {
            return k instanceof Obsttorte;
        }
        if (gesuchteSorte.equals("kremkuchen")) {
            return k instanceof Kremkuchen && !(k instanceof Obsttorte);
        }
        if (gesuchteSorte.equals("obstkuchen")) {
            return k instanceof Obstkuchen && !(k instanceof Obsttorte);
        }

        String className = k.getClass().getSimpleName().toLowerCase();
        if (className.equals(gesuchteSorte) || className.equals(gesuchteSorte + "impl")) {
            return true;
        }
        for (Class<?> iface : k.getClass().getInterfaces()) {
            if (iface.getSimpleName().toLowerCase().equals(gesuchteSorte)) {
                return true;
            }
        }
        return false;
    }

    public synchronized void restoreKuchen(KuchenAbstract kuchen, int fachnummer, Date einfuegeDatum, Date inspektionsdatum) {
        if (kuchen == null || kuchen.getHersteller() == null) {
            throw new IllegalArgumentException("Kuchen und Hersteller dürfen nicht null sein!");
        }
        if (!herstellerExists(kuchen.getHersteller().getName())) {
            throw new IllegalArgumentException("Hersteller nicht registriert!");
        }
        if (fachnummer < 1 || fachnummer > getMaxCapacity()) {
            throw new IllegalArgumentException("Fachnummer liegt außerhalb des Bereiches!");
        }
        if (allKuchen.containsKey(fachnummer)) {
            throw new IllegalStateException("Fachnummer ist bereits belegt!");
        }

        kuchen.forceSetFachnummer(fachnummer);
        kuchen.setEinfuegeDatum(einfuegeDatum);
        kuchen.setInspektionsdatum(inspektionsdatum);
        allKuchen.put(fachnummer, kuchen);
    }

    public synchronized void deleteHerstellerRestriktiv(Hersteller hersteller) {
        if (hersteller == null) {
            throw new IllegalArgumentException("Hersteller darf nicht null sein!");
        }
        if (hersteller.getName() == null) {
            throw new IllegalArgumentException("Herstellername darf nicht null sein!");
        }
        if (!allHersteller.containsKey(hersteller.getName())) {
            throw new IllegalArgumentException("Hersteller existiert nicht!");
        }

        for (int i = 1; i <= getMaxCapacity(); i++) {
            if (allKuchen.containsKey(i)) {
                if (allKuchen.get(i) instanceof Kuchen k) {
                    if (k.getHersteller().getName().equals(hersteller.getName())) {
                        throw new IllegalArgumentException("Es existieren noch Kuchen von diesem Hersteller im Automaten!");
                    }
                }
            }
        }

        allHersteller.remove(hersteller.getName());
        notifyObservers();
    }

    public synchronized void deleteHerstellerCascading(Hersteller hersteller) {
        if (hersteller == null) {
            throw new IllegalArgumentException("Hersteller darf nicht null sein!");
        }
        if (hersteller.getName() == null) {
            throw new IllegalArgumentException("Herstellername darf nicht null sein!");
        }
        if (!allHersteller.containsKey(hersteller.getName())) {
            throw new IllegalArgumentException("Hersteller existiert nicht!");
        }

        for (int i = 1; i <= getMaxCapacity(); i++) {
            if (allKuchen.containsKey(i)) {
                if (allKuchen.get(i) instanceof Kuchen k) {
                    if (k.getHersteller().getName().equals(hersteller.getName())) {
                        allKuchen.remove(i);
                    }
                }
            }
        }

        allHersteller.remove(hersteller.getName());
        notifyObservers();
    }

    public synchronized void deleteKuchen(int fachnummer) {
        if (fachnummer < 1 || fachnummer > getMaxCapacity()) {
            throw new IllegalArgumentException("Fachnummer liegt außerhalb des Bereiches!");
        }
        if (allKuchen.get(fachnummer) == null) {
            throw new IllegalArgumentException("Dieses Fach ist bereits leer!");
        }

        allKuchen.remove(fachnummer);
        notifyObservers();
    }

    public synchronized void setInspektionsdatum(int fachnummer) {
        if (fachnummer < 1 || fachnummer > getMaxCapacity()) {
            throw new IllegalArgumentException("Fachnummer liegt außerhalb des Bereiches!");
        }
        if (allKuchen.get(fachnummer) == null) {
            throw new IllegalArgumentException("Dieses Fach ist leer!");
        }

        if (allKuchen.get(fachnummer) instanceof KuchenAbstract k) {
            k.setInspektionsdatum(new Date());
            notifyObservers();
        }
    }

    public synchronized void swapFachnummer(int fach1, int fach2) {
        if (fach1 < 1 || fach1 > getMaxCapacity() || fach2 < 1 || fach2 > getMaxCapacity()) {
            throw new IllegalArgumentException("Fachnummer liegt außerhalb des Bereiches!");
        }
        if (fach1 == fach2) {
            return;
        }

        Verkaufsobjekt k1 = allKuchen.get(fach1);
        Verkaufsobjekt k2 = allKuchen.get(fach2);

        if (k1 == null && k2 == null) {
            return;
        }

        if (k1 instanceof KuchenAbstract ka1) {
            ka1.forceSetFachnummer(fach2);
        }
        if (k2 instanceof KuchenAbstract ka2) {
            ka2.forceSetFachnummer(fach1);
        }

        if (k1 != null) {
            allKuchen.put(fach2, k1);
        } else {
            allKuchen.remove(fach2);
        }

        if (k2 != null) {
            allKuchen.put(fach1, k2);
        } else {
            allKuchen.remove(fach1);
        }

        notifyObservers();
    }

    public synchronized List<String> getAllergene(boolean a) {
        List<String> allAllergene = new ArrayList<>();
        List<String> allAllergene2 = new ArrayList<>();

        for (int i = 1; i <= getMaxCapacity(); i++) {
            if (allKuchen.get(i) instanceof Kuchen k) {
                if (k.getAllergene() != null) {
                    for (Allergen allergen : k.getAllergene()) {
                        allAllergene.add(allergen.toString());
                    }
                }
            }
        }

        if (!a) {
            for (Allergen allergen : Allergen.values()) {
                allAllergene2.add(allergen.toString());
            }
            allAllergene2.removeAll(allAllergene);
        }

        if (a) {
            return new ArrayList<>(new HashSet<>(allAllergene));
        }
        return new ArrayList<>(new HashSet<>(allAllergene2));
    }

    public synchronized Map<Hersteller, Integer> getHerstellerMitKuchenAnzahl() {
        Map<Hersteller, Integer> herstellerMitKuchenAnzahl = new HashMap<>();

        for (Hersteller hersteller : allHersteller.values()) {
            herstellerMitKuchenAnzahl.put(hersteller, 0);
        }

        for (int i = 1; i <= getMaxCapacity(); i++) {
            if (allKuchen.containsKey(i)) {
                if (allKuchen.get(i) instanceof Kuchen k) {
                    if (herstellerMitKuchenAnzahl.containsKey(k.getHersteller())) {
                        herstellerMitKuchenAnzahl.put(k.getHersteller(), herstellerMitKuchenAnzahl.get(k.getHersteller()) + 1);
                    }
                }
            }
        }

        return Collections.unmodifiableMap(herstellerMitKuchenAnzahl);
    }

    public synchronized <T extends Kuchen & Verkaufsobjekt> void addKuchen(T kuchen) {
        if (kuchen == null || kuchen.getHersteller() == null) {
            throw new IllegalArgumentException("Kuchen und Hersteller dürfen nicht null sein!");
        }
        if (!herstellerExists(kuchen.getHersteller().getName())) {
            throw new IllegalArgumentException("Hersteller nicht registriert!");
        }
        if (allKuchen.size() >= getMaxCapacity()) {
            throw new IllegalStateException("Gesamtkapazität erreicht!");
        }
        if (!(kuchen instanceof KuchenAbstract ka)) {
            throw new IllegalArgumentException("Kuchen muss ein KuchenAbstract sein!");
        }

        for (int i = 1; i <= getMaxCapacity(); i++) {
            if (!allKuchen.containsKey(i)) {
                ka.setFachnummer(i);
                ka.setEinfuegeDatum(new Date());
                allKuchen.put(i, kuchen);
                notifyObservers();
                break;
            }
        }
    }

    public synchronized void addHersteller(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Herstellername darf nicht null/leer sein!");
        }

        String nameTrimmed = name.trim();

        if (herstellerExists(nameTrimmed)) {
            throw new IllegalArgumentException("Hersteller existiert bereits!");
        } else {
            allHersteller.put(nameTrimmed, new HerstellerImpl(nameTrimmed));
            notifyObservers();
        }
    }

    public synchronized boolean herstellerExists(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Herstellername darf nicht null/leer sein!");
        }
        return allHersteller.containsKey(name.trim());
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }
}