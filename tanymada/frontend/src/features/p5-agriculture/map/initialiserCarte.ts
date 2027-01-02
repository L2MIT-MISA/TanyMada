import maplibregl from "maplibre-gl";

export function initialiserCarte(
    container: HTMLDivElement
): maplibregl.Map {

    const map = new maplibregl.Map({
        container: container,
        center: [47.5, -19.0],
        zoom: 5,
        minZoom: 4,
        maxZoom: 18,              // ⬅️ AJOUT : limite le zoom
        doubleClickZoom: false,
        style: {
            version: 8,
            sources: {
                osm: {
                    type: "raster",
                    tileSize: 256,
                    tiles: [
                        // ⬇️ CHANGÉ : OSM France (CORS OK, jusqu'à zoom 19)
                        "https://a.tile.openstreetmap.fr/hot/{z}/{x}/{y}.png"
                    ],
                    attribution: "© OpenStreetMap France"
                }
            },
            layers: [
                {
                    id: "fond",
                    type: "background",
                    paint: { "background-color": "#e8eef2" }
                },
                {
                    id: "osm",
                    type: "raster",
                    source: "osm"
                }
            ]
        }
    });

    map.getCanvas().style.cursor = "crosshair";
    return map;
}