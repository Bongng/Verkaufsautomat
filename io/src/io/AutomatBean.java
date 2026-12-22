package io;

import java.util.ArrayList;
import java.util.List;

public class AutomatBean {
    private int maxCapacity;
    private List<String> herstellerNamen = new ArrayList<>();
    private List<KuchenBean> kuchen = new ArrayList<>();

    public AutomatBean() {
    }

    public int getMaxCapacity() { return maxCapacity; }
    public void setMaxCapacity(int maxCapacity) { this.maxCapacity = maxCapacity; }

    public List<String> getHerstellerNamen() { return herstellerNamen; }
    public void setHerstellerNamen(List<String> herstellerNamen) { this.herstellerNamen = herstellerNamen; }

    public List<KuchenBean> getKuchen() { return kuchen; }
    public void setKuchen(List<KuchenBean> kuchen) { this.kuchen = kuchen; }
}