package tn.unishop.soa;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.net.URI;
import java.net.http.*;

/** Appelle GET /produits/{id} et indique si le stock suffit. */
@Component("verifierProduit")
public class VerifierProduit implements JavaDelegate {
    @Value("${unishop.api}") private String api;

    @Override public void execute(DelegateExecution ex) throws Exception {
        int id = ((Number) ex.getVariable("produitId")).intValue();
        int quantite = ((Number) ex.getVariable("quantite")).intValue();
        var res = HttpClient.newHttpClient().send(
            HttpRequest.newBuilder(URI.create(api + "/produits/" + id)).build(),
            HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 200 && res.statusCode() != 404)
            throw new IllegalStateException("API UniShop : HTTP " + res.statusCode());
        boolean ok = res.statusCode() == 200 && quantite > 0
            && new ObjectMapper().readTree(res.body()).get("stock").asInt() >= quantite;
        ex.setVariable("disponible", ok);
    }
}
