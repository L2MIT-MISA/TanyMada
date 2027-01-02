import type { Point } from "../types/agriculture";

/**
 * Convertit un point en FeatureCollection GeoJSON
 * pour la source "terrain".
 */
export function pointGeoJSON(
    point: Point | null,
    label: string = ""
): GeoJSON.FeatureCollection {
    if (!point) {
        return { type: "FeatureCollection", features: [] };
    }
    return {
        type: "FeatureCollection",
        features: [{
            type: "Feature",
            properties: {},
            geometry: {
                type: "Point",
                coordinates: point
            }
        }]
    };
}