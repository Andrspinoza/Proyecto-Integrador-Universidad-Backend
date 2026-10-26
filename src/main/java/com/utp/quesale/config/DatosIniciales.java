package com.utp.quesale.config;

import com.utp.quesale.dao.UniversidadDao;
import com.utp.quesale.model.Universidad;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Carga las universidades de Lima la primera vez que se inicia la aplicación.
 */
@Component
@ConditionalOnProperty(name = "app.sembrar-datos", havingValue = "true")
public class DatosIniciales implements CommandLineRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DatosIniciales.class);

    private static final List<String[]> UNIVERSIDADES = List.of(
            new String[] {"Universidad Tecnologica del Peru (UTP)", "utp.edu.pe"},
            new String[] {"Universidad Peruana de Ciencias Aplicadas (UPC)", "upc.edu.pe"},
            new String[] {"Pontificia Universidad Catolica del Peru (PUCP)", "pucp.edu.pe"},
            new String[] {"Universidad Nacional Mayor de San Marcos (UNMSM)", "unmsm.edu.pe"},
            new String[] {"Universidad Nacional de Ingenieria (UNI)", "uni.pe"},
            new String[] {"Universidad de Lima (ULima)", "ulima.edu.pe"});

    private final UniversidadDao universidades;

    /**
     * Crea el cargador con el acceso a universidades.
     *
     * @param universidades acceso a universidades
     */
    public DatosIniciales(UniversidadDao universidades) {
        this.universidades = universidades;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!universidades.listar().isEmpty()) {
            return;
        }
        for (String[] datos : UNIVERSIDADES) {
            Universidad universidad = new Universidad();
            universidad.setNombre(datos[0]);
            universidad.setDominioCorreo(datos[1]);
            universidades.guardar(universidad);
        }
        LOG.info("Se cargaron {} universidades iniciales", UNIVERSIDADES.size());
    }
}
