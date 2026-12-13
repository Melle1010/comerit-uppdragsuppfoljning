package se.comerit.uppfoljning.berakning;

/** Hur stor del av en avtalad ram som är förbrukad. */
public enum Forbrukningsstatus {
    /** Under varningsgränsen. */
    OK,
    /** Minst varningsgränsen men ramen är inte slut. */
    VARNING,
    /** Exakt hela ramen är förbrukad. */
    FORBRUKAD,
    /** Mer än ramen är förbrukad. */
    OVERSKRIDEN;

    /** Den allvarligaste av två statusar. */
    public Forbrukningsstatus varsta(Forbrukningsstatus annan) {
        return annan.ordinal() > ordinal() ? annan : this;
    }
}
