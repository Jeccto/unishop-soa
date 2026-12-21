package tn.unishop.soa;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.camunda.bpm.engine.delegate.DelegateExecution;
import org.camunda.bpm.engine.delegate.JavaDelegate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.net.URI;
import java.net.http.*;
import java.util.Map;

/** Appelle POST /commandes. */
@Component("creerCommande")
public class CreerCommande implements JavaDelegate {
    @Value("${unishop.api}") private String api;

    @Override public void execute(DelegateExecution ex) throws Exception {
        var json = new ObjectMapper();
        String corps = json.writeValueAsString(Map.of(
            "nom", ex.getVariable("nom"), "email", ex.getVariable("email"),
            "produitId", ex.getVariable("produitId"), "quantite", ex.getVariable("quantite")));
        var res = HttpClient.newHttpClient().send(
            HttpRequest.newBuilder(URI.create(api + "/commandes"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(corps)).build(),
            HttpResponse.BodyHandlers.ofString());
        if (res.statusCode() != 201) throw new IllegalStateException("Commande refusée : " + res.body());
        ex.setVariable("commandeId", json.readTree(res.body()).get("commandeId").asInt());
    }
}
