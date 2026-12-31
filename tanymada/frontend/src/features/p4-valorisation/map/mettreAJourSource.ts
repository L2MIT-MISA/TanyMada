import maplibregl from "maplibre-gl";

export function majSource(
    map: maplibregl.Map | null,
    nom: string,
    data: GeoJSON.FeatureCollection
): void {
    const source = map?.getSource(nom) as
        maplibregl.GeoJSONSource | undefined;

    if (source) 
    {
        source.setData(data);
    }
}