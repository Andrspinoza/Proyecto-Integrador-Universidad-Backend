package com.utp.quesale.config;

import com.utp.quesale.dao.HabilidadDao;
import com.utp.quesale.dao.InteresDao;
import com.utp.quesale.dao.UniversidadDao;
import com.utp.quesale.model.Habilidad;
import com.utp.quesale.model.Interes;
import com.utp.quesale.model.Universidad;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Carga las universidades de Lima y los catálogos de intereses y habilidades la primera vez que se inicia la aplicación.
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

    private static final List<String> INTERESES = List.of("Programacion", "Inteligencia artificial",
            "Emprendimiento", "Musica", "Deportes", "Videojuegos", "Arte y diseno", "Lectura", "Voluntariado",
            "Fotografia");

    private static final List<String> HABILIDADES = List.of("Java", "Python", "JavaScript", "Excel", "Liderazgo",
            "Trabajo en equipo", "Comunicacion", "Diseno UX", "Analisis de datos", "Bases de datos");

    private final UniversidadDao universidades;
    private final InteresDao intereses;
    private final HabilidadDao habilidades;

    /**
     * Crea el cargador con el acceso a universidades y catálogos.
     *
     * @param universidades acceso a universidades
     * @param intereses acceso al catálogo de intereses
     * @param habilidades acceso al catálogo de habilidades
     */
    public DatosIniciales(UniversidadDao universidades, InteresDao intereses, HabilidadDao habilidades) {
        this.universidades = universidades;
        this.intereses = intereses;
        this.habilidades = habilidades;
    }

    @Override
    @Transactional
    public void run(String... args) {
        sembrarUniversidades();
        sembrarCatalogos();
    }

    private void sembrarUniversidades() {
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

    private void sembrarCatalogos() {
        if (intereses.listar().isEmpty()) {
            INTERESES.forEach(nombre -> {
                Interes interes = new Interes();
                interes.setNombre(nombre);
                intereses.guardar(interes);
            });
        }
        if (habilidades.listar().isEmpty()) {
            HABILIDADES.forEach(nombre -> {
                Habilidad habilidad = new Habilidad();
                habilidad.setNombre(nombre);
                habilidades.guardar(habilidad);
            });
        }
    }
}
