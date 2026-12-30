package ma.enset.billing.service;

public class BillNotFoundException extends RuntimeException {

    public BillNotFoundException(Long id) {
        super("Facture introuvable : " + id);
    }
}
