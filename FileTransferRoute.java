import org.apache.camel.builder.RouteBuilder;
import org.apache.camel.main.Main;

public class FileTransferRoute extends RouteBuilder {

    public static void main(String[] args) throws Exception {
        Main main = new Main();
        main.configure().addRoutesBuilder(new FileTransferRoute());
        main.run();
    }

    @Override
    public void configure() throws Exception {
        final String base = "C:/Cursos/IntegracionSistemas/camel-lab";

        // RUTA 1: Lee desde input, transforma y ESCRIBE en output (se queda en output)
        from("file:" + base + "/input?noop=true&charset=UTF-8&include=.*\\.csv")
            .routeId("file-uppercase")
            .log("(${date:now:yyyy-MM-dd HH:mm:ss}) Procesando: ${file:name}")
            .convertBodyTo(String.class)
            .transform().simple("${body.toUpperCase()}")
            .to("file:" + base + "/output?fileName=${file:name}")
            .log("(${date:now:yyyy-MM-dd HH:mm:ss}) Escrito en output: ${header.CamelFileName}");

        // RUTA 2: COPIA desde output hacia archived (sin mover ni borrar el de output)
        from("file:" + base + "/output?include=.*\\.csv&noop=true&idempotent=true")
            .routeId("copy-to-archive")
            .log("(${date:now:yyyy-MM-dd HH:mm:ss}) Copiando a archive: ${file:name}")
            .to("file:" + base + "/archived?fileName=${file:name}")
            .log("(${date:now:yyyy-MM-dd HH:mm:ss}) Copia creada en archived: ${file:name}");
    }
}
