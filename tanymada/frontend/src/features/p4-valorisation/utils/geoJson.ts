import type {Point,IndiceMinier} from "../types/mining";

// Un point par indice. "dansZone" sert à colorer en rouge ceux qui sont dans la zone.
export function versGeoJSON(
    indices: IndiceMinier[], 
    dansZone: Set<string>): GeoJSON.FeatureCollection 
{
  return {
    type: "FeatureCollection",
    features: 
      indices.map((i) => ({
        type: "Feature",
        properties: { 
            id: i.id, 
            nom: i.nom, 
            statut: i.statut, 
            dansZone: dansZone.has(i.id) 
        },
        geometry: { 
            type: "Point", 
            coordinates: [i.longitude, i.latitude] },
      })),
  };
}


// La zone dessinée : ligne (dès 2 points) + polygone rempli (dès 3 points).
// Un polygone doit être FERMÉ : on répète le premier point à la fin.
export function zoneGeoJSON(points: Point[]): GeoJSON.FeatureCollection 
{

  const features: GeoJSON.Feature[] = [];

  if (points.length >= 2) {

    const contour =
      points.length >= 3
        ? [...points, points[0]]
        : points;

    features.push({
      type: "Feature",
      properties: {},
      geometry: {
        type: "LineString",
        coordinates: contour,
      },
    });
  }

  if (points.length >= 3) {

    features.push({
      type: "Feature",
      properties: {},
      geometry: {
        type: "Polygon",
        coordinates: [[...points, points[0]]],
      },
    });
  }

  return {
    type: "FeatureCollection",
    features,
  };
}


export function sommetsGeoJSON(points: Point[]): GeoJSON.FeatureCollection 
{
  return {
    type: "FeatureCollection",
    features: points.map((p) => ({
      type: "Feature",
      properties: {},
      geometry: { 
        type: "Point", 
        coordinates: p },
    })),
  };
}
