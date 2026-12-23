package Data;

import Enums.*;

import java.util.Date;

/**
 * Une date limite (ajout, annulation, abandon) liée à une session.
 */
public class Echeance {
    private TypeEcheance type;
    private Date date;
    private Session session;

    public Echeance(TypeEcheance type, Date date, Session session) {
        this.type = type;
        this.date = date;
        this.session = session;
    }

    public TypeEcheance getType() {
        return type;
    }

    public Date getDate() {
        return date;
    }

    public Session getSession() {
        return session;
    }
}
