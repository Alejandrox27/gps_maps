package alejandrox27.maps.graph.infrastructure.external.overpass;

import alejandrox27.maps.common.geo.GeoUtils;
import alejandrox27.maps.graph.domain.model.BoundingBox;
import alejandrox27.maps.graph.domain.model.MapEdge;
import alejandrox27.maps.graph.domain.model.MapNode;
import alejandrox27.maps.graph.domain.model.RoadNetwork;
import alejandrox27.maps.graph.domain.port.RoadDataPort;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class OverpassAdapter implements RoadDataPort {

    private static final Pattern SPEED_PATTERN = Pattern.compile("^(\\d+)");
    private static final String DRIVABLE_HIGHWAYS =
            "motorway|trunk|primary|secondary|tertiary|unclassified|residential|"
                    + "motorway_link|trunk_link|primary_link|secondary_link|tertiary_link|living_street";

    private final RestClient restClient;

    public OverpassAdapter(@Qualifier("overpassRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    @Override
    public RoadNetwork fetchRoads(BoundingBox bbox) {
        // Locale.US garantiza punto decimal aunque el sistema operativo esté en español
        String overpassQuery = String.format(
                Locale.US,
                "[out:json][timeout:30];(way[\"highway\"~\"^(%s)$\"](%f,%f,%f,%f););(._;>;);out body;",
                DRIVABLE_HIGHWAYS,
                bbox.minLat(), bbox.minLon(), bbox.maxLat(), bbox.maxLon()
        );

        MultiValueMap<String, String> formData = new LinkedMultiValueMap<>();
        formData.add("data", overpassQuery);

        OverpassResponse response = restClient.post()
                .uri("/api/interpreter")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(formData)
                .retrieve()
                .body(OverpassResponse.class);

        if (response == null || response.elements() == null) {
            return new RoadNetwork(List.of(), List.of());
        }

        return parseNetwork(response.elements());
    }

    private RoadNetwork parseNetwork(List<OverpassResponse.Element> elements) {
        Map<Long, MapNode> nodesById = new HashMap<>();

        for (OverpassResponse.Element el : elements) {
            if ("node".equals(el.type()) && el.id() != null && el.lat() != null && el.lon() != null) {
                nodesById.put(el.id(), new MapNode(el.id(), el.lat(), el.lon()));
            }
        }

        List<MapEdge> edges = new ArrayList<>();
        Set<Long> usedNodeIds = new HashSet<>();

        for (OverpassResponse.Element el : elements) {
            if (!"way".equals(el.type()) || el.id() == null || el.nodes() == null || el.nodes().size() < 2) {
                continue;
            }

            Map<String, String> tags = el.tags() != null ? el.tags() : Map.of();
            String highway = tags.getOrDefault("highway", "unclassified");
            String streetName = tags.get("name");
            double speedKmh = resolveSpeedKmh(tags.get("maxspeed"), highway);

            String oneway = tags.getOrDefault("oneway", "");
            String junction = tags.getOrDefault("junction", "");

            boolean reverseOnly = "-1".equals(oneway) || "reverse".equalsIgnoreCase(oneway);
            boolean forwardOnly = "yes".equalsIgnoreCase(oneway)
                    || "true".equalsIgnoreCase(oneway)
                    || "1".equals(oneway)
                    || "roundabout".equalsIgnoreCase(junction)
                    || ("motorway".equalsIgnoreCase(highway) && !"no".equalsIgnoreCase(oneway));

            List<Long> wayNodes = el.nodes();
            for (int i = 0; i < wayNodes.size() - 1; i++) {
                long fromId = wayNodes.get(i);
                long toId = wayNodes.get(i + 1);

                MapNode from = nodesById.get(fromId);
                MapNode to = nodesById.get(toId);
                if (from == null || to == null || fromId == toId) {
                    continue;
                }

                double distance = GeoUtils.haversineMeters(
                        from.latitude(), from.longitude(),
                        to.latitude(), to.longitude()
                );

                usedNodeIds.add(fromId);
                usedNodeIds.add(toId);

                if (reverseOnly) {
                    edges.add(new MapEdge(el.id(), toId, fromId, distance, speedKmh, streetName, highway));
                } else if (forwardOnly) {
                    edges.add(new MapEdge(el.id(), fromId, toId, distance, speedKmh, streetName, highway));
                } else {
                    edges.add(new MapEdge(el.id(), fromId, toId, distance, speedKmh, streetName, highway));
                    edges.add(new MapEdge(el.id(), toId, fromId, distance, speedKmh, streetName, highway));
                }
            }
        }

        List<MapNode> usedNodes = nodesById.values().stream()
                .filter(node -> usedNodeIds.contains(node.id()))
                .toList();

        return new RoadNetwork(usedNodes, edges);
    }

    private double resolveSpeedKmh(String maxSpeedTag, String highway) {
        if (maxSpeedTag != null) {
            Matcher matcher = SPEED_PATTERN.matcher(maxSpeedTag.trim());
            if (matcher.find()) {
                double parsed = Double.parseDouble(matcher.group(1));
                if (maxSpeedTag.toLowerCase(Locale.ROOT).contains("mph")) {
                    parsed *= 1.60934;
                }
                if (parsed > 0 && parsed <= 150) {
                    return parsed;
                }
            }
        }

        return switch (highway) {
            case "motorway" -> 80.0;
            case "trunk", "primary", "motorway_link", "trunk_link" -> 60.0;
            case "secondary", "primary_link" -> 50.0;
            case "tertiary", "secondary_link" -> 40.0;
            case "living_street" -> 20.0;
            default -> 30.0;
        };
    }
}