package com.devsenior.llavemaestra.config;

import com.devsenior.llavemaestra.model.Alquiler;
import com.devsenior.llavemaestra.model.CategoriaHerramienta;
import com.devsenior.llavemaestra.model.EstadoAlquiler;
import com.devsenior.llavemaestra.model.Herramienta;
import com.devsenior.llavemaestra.model.Rol;
import com.devsenior.llavemaestra.model.Usuario;
import com.devsenior.llavemaestra.repository.AlquilerRepository;
import com.devsenior.llavemaestra.repository.HerramientaRepository;
import com.devsenior.llavemaestra.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final HerramientaRepository herramientaRepository;
    private final AlquilerRepository alquilerRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            UsuarioRepository usuarioRepository,
            HerramientaRepository herramientaRepository,
            AlquilerRepository alquilerRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepository = usuarioRepository;
        this.herramientaRepository = herramientaRepository;
        this.alquilerRepository = alquilerRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() == 0) {
            String clave = passwordEncoder.encode("llave123");
            usuarioRepository.saveAll(List.of(
                    new Usuario("Hernán Rojas", "admin@llavemaestra.co", clave, Rol.ADMIN, true),
                    new Usuario("Pedro Salazar", "pedro@correo.com", clave, Rol.CLIENTE, true),
                    new Usuario("Diana Mejía", "diana@correo.com", clave, Rol.CLIENTE, true),
                    new Usuario("Jorge Pinzón", "jorge@correo.com", clave, Rol.CLIENTE, false)
            ));
        }

        if (herramientaRepository.count() == 0) {
            herramientaRepository.saveAll(List.of(
                    new Herramienta(
                            "Taladro percutor",
                            CategoriaHerramienta.ELECTRICA,
                            "Taladro de 800 W para concreto, madera y metal.",
                            25000,
                            100000,
                            3,
                            "https://loremflickr.com/400/260/drill,tool?lock=1",
                            true
                    ),
                    new Herramienta(
                            "Pulidora angular",
                            CategoriaHerramienta.ELECTRICA,
                            "Pulidora de 4.5 pulgadas para corte y desbaste.",
                            22000,
                            80000,
                            2,
                            "https://loremflickr.com/400/260/grinder,tool?lock=2",
                            true
                    ),
                    new Herramienta(
                            "Mezcladora de concreto",
                            CategoriaHerramienta.CONSTRUCCION,
                            "Mezcladora de bulto completo con motor eléctrico.",
                            60000,
                            300000,
                            1,
                            "https://loremflickr.com/400/260/concrete,mixer?lock=3",
                            true
                    ),
                    new Herramienta(
                            "Andamio tubular",
                            CategoriaHerramienta.CONSTRUCCION,
                            "Cuerpo de andamio certificado de 2 metros con crucetas.",
                            15000,
                            120000,
                            4,
                            "https://loremflickr.com/400/260/scaffolding,construction?lock=4",
                            true
                    ),
                    new Herramienta(
                            "Guadañadora",
                            CategoriaHerramienta.JARDIN,
                            "Guadañadora a gasolina de alto rendimiento para poda.",
                            35000,
                            150000,
                            2,
                            "https://loremflickr.com/400/260/trimmer,garden?lock=5",
                            true
                    ),
                    new Herramienta(
                            "Nivel láser",
                            CategoriaHerramienta.MEDICION,
                            "Nivel láser autonivelante de líneas cruzadas.",
                            30000,
                            200000,
                            1,
                            "https://loremflickr.com/400/260/laser,level?lock=6",
                            false
                    )
            ));
        }

        if (alquilerRepository.count() == 0) {
            LocalDate hoy = LocalDate.now();
            LocalDate hace10Dias = hoy.minusDays(10);
            LocalDate hace3Dias = hoy.minusDays(3);

            Herramienta pulidora = herramientaRepository.findByNombre("Pulidora angular")
                    .orElseThrow(() -> new RuntimeException("Pulidora angular no encontrada"));
            Usuario jorge = usuarioRepository.findByEmail("jorge@correo.com")
                    .orElseThrow(() -> new RuntimeException("Jorge Pinzón no encontrado"));

            int dias = (int) (hace3Dias.until(hace10Dias).getDays() + 1);
            int valorTotal = dias * pulidora.getPrecioDia();

            Alquiler alquilerVencido = new Alquiler(
                    pulidora,
                    jorge,
                    hace10Dias,
                    hace3Dias,
                    dias,
                    valorTotal,
                    pulidora.getDeposito(),
                    EstadoAlquiler.ENTREGADO
            );
            alquilerRepository.save(alquilerVencido);
        }
    }
}
