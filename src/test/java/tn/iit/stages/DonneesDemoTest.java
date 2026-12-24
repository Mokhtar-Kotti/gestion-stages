package tn.iit.stages;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import tn.iit.stages.config.DonneesDemo;
import tn.iit.stages.model.Stage;
import tn.iit.stages.service.StageService;

/** Vérifie le démarrage avec les données de démo, hors transaction comme dans un contrôleur. */
@SpringBootTest
@ActiveProfiles({"h2", "demo"})
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:demo")
class DonneesDemoTest {

    @Autowired
    private StageService stageService;
    @Autowired
    private DonneesDemo donneesDemo;

    @Test
    void lesRelationsSontLisiblesHorsTransaction() {
        assertThat(stageService.lister())
                .extracting((Stage stage) -> stage.getEtudiant().getNomComplet())
                .containsExactlyInAnyOrder("Amine Trabelsi", "Salma Gharbi");
    }

    @Test
    void lesDonneesNeSontInsereesQuUneFois() {
        donneesDemo.run();

        assertThat(stageService.lister()).hasSize(2);
    }
}
