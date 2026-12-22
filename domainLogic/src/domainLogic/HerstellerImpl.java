package domainLogic;

import verwaltung.Hersteller;

import java.io.Serializable;
import java.util.Objects;

public class HerstellerImpl implements Hersteller, Serializable {
    private static final long serialVersionUID = 1L;
    private final String name;

    public HerstellerImpl(String name){

        if(name == null || name.isBlank()){
            throw new IllegalArgumentException("Kein Hersteller Name angegeben!");
        }
        else{
            this.name = name.trim();
        }

    }

    @Override
    public String getName(){
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null) return false;
        if (!(o instanceof Hersteller that)) return false;
        return Objects.equals(this.name, that.getName());
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

}