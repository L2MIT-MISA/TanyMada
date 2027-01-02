import maplibregl from "maplibre-gl";

export function configurerCouches(map: maplibregl.Map): void {

    const vide = {
        type: "FeatureCollection",
        features: []
    } as GeoJSON.FeatureCollection;

    // Source pour le point du terrain
    map.addSource("terrain", { type: "geojson", data: vide });

    // Layer pour le point
    map.addLayer({
        id: "terrain-point",
        type: "circle",
        source: "terrain",
        paint: {
            "circle-radius": 10,
            "circle-color": "#16a34a",
            "circle-stroke-color": "#ffffff",
            "circle-stroke-width": 2
        }
    });

}