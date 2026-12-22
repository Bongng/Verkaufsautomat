package net;

import java.io.Serializable;

public class NetResponse implements Serializable {
    private static final long serialVersionUID = 1L;

    public boolean ok;
    public String nachricht;
    public long seq;

    public NetResponse(boolean ok, String nachricht) {
        this.ok = ok;
        this.nachricht = nachricht;
    }
}