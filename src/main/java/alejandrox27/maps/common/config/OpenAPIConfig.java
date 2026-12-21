package alejandrox27.maps.common.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.servers.Server;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.context.annotation.Configuration;

@OpenAPIDefinition(
        info = @Info(
                title = "Maps & Routing API",
                version = "1.0.0",
                description = "RESTful API with Hexagonal Architecture and CQRS/Mediator for place search, road graph storage, and shortest-path routing with Dijkstra.",
                contact = @Contact(
                        name = "Alejandrox27",
                        email = "didieralejandromejia82@gmail.com"
                ),
                license = @License(
                        name = "Apache 2.0",
                        url = "https://www.apache.org/licenses/LICENSE-2.0"
                )
        ),
        servers = {
                @Server(url = "http://localhost:8080", description = "Local Development Server")
        },
        tags = {
                @Tag(name = "Places", description = "Address and place search using Nominatim (OpenStreetMap)"),
                @Tag(name = "Graph", description = "Import and storage of road network nodes and edges via Overpass API"),
                @Tag(name = "Routes", description = "Shortest and fastest route calculation using Dijkstra")
        }
)
@Configuration
public class OpenAPIConfig {
}