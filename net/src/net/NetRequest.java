package net;

import domainLogic.KuchenAbstract;

import java.io.Serializable;

public class NetRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    public String aktion;
    public String text;
    public String text2;
    public int fachnummer;
    public boolean enthalten;
    public KuchenAbstract kuchen;
    public long seq;

    public NetRequest(String aktion) {
        this.aktion = aktion;
    }
}