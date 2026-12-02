package tn.iset.camping.service3rest;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Path("/service")
public class EquipementService {
    @Autowired
    private EquipementRepository equipementRepository;

    @GET
    @Path("/Equipement/{categorie}")
    @Produces(MediaType.APPLICATION_JSON)
    public List<Equipement> getEquipementsParCategorie(@PathParam("categorie") String categorie) {
        return equipementRepository.findByCategorie(categorie);
    }
}
