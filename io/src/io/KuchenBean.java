package io;

import java.util.ArrayList;
import java.util.List;

public class KuchenBean {
    private String sorte;
    private String herstellerName;
    private List<String> allergene = new ArrayList<>();
    private int naehrwert;
    private long haltbarkeitMillis;
    private String preis;
    private String kremsorte;
    private String obstsorte;
    private int fachnummer;
    private Long einfuegeDatumMillis;
    private Long inspektionsdatumMillis;

    public KuchenBean() {
    }

    public String getSorte() { return sorte; }
    public void setSorte(String sorte) { this.sorte = sorte; }

    public String getHerstellerName() { return herstellerName; }
    public void setHerstellerName(String herstellerName) { this.herstellerName = herstellerName; }

    public List<String> getAllergene() { return allergene; }
    public void setAllergene(List<String> allergene) { this.allergene = allergene; }

    public int getNaehrwert() { return naehrwert; }
    public void setNaehrwert(int naehrwert) { this.naehrwert = naehrwert; }

    public long getHaltbarkeitMillis() { return haltbarkeitMillis; }
    public void setHaltbarkeitMillis(long haltbarkeitMillis) { this.haltbarkeitMillis = haltbarkeitMillis; }

    public String getPreis() { return preis; }
    public void setPreis(String preis) { this.preis = preis; }

    public String getKremsorte() { return kremsorte; }
    public void setKremsorte(String kremsorte) { this.kremsorte = kremsorte; }

    public String getObstsorte() { return obstsorte; }
    public void setObstsorte(String obstsorte) { this.obstsorte = obstsorte; }

    public int getFachnummer() { return fachnummer; }
    public void setFachnummer(int fachnummer) { this.fachnummer = fachnummer; }

    public Long getEinfuegeDatumMillis() { return einfuegeDatumMillis; }
    public void setEinfuegeDatumMillis(Long einfuegeDatumMillis) { this.einfuegeDatumMillis = einfuegeDatumMillis; }

    public Long getInspektionsdatumMillis() { return inspektionsdatumMillis; }
    public void setInspektionsdatumMillis(Long inspektionsdatumMillis) { this.inspektionsdatumMillis = inspektionsdatumMillis; }
}