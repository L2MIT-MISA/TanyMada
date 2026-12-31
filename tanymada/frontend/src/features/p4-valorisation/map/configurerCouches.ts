import maplibregl from "maplibre-gl";

export function configurerCouches (map: maplibregl.Map): void
{

      const vide = { 
        type: "FeatureCollection", 
        features: []
      } as GeoJSON.FeatureCollection;

      map.addSource("zone", { 
        type: "geojson", 
        data: vide 
      });
      map.addSource("sommets", { 
        type: "geojson",
        data: vide 
      });
      map.addSource("indices", { 
        type: "geojson", 
        data: vide 
      });

      map.addLayer({ 
        id: "zone-fill", 
        type: "fill", 
        source: "zone",
        filter: ["==", ["geometry-type"], "Polygon"],
        paint: 
        { 
          "fill-color": "#2563eb", 
          "fill-opacity": 0.15 
        } 
      });
      map.addLayer({ 
        id: "zone-line", 
        type: "line", 
        source: "zone",
        filter: ["==", ["geometry-type"], "LineString"],
        paint: { 
          "line-color": "#2563eb", 
          "line-width": 2.5 
        } 
      });
      map.addLayer({ 
        id: "sommets", 
        type: "circle", 
        source: "sommets",
        paint: { 
          "circle-radius": 5, "circle-color": "#ffffff",
                 "circle-stroke-color": "#2563eb", "circle-stroke-width": 2 
        } });
      map.addLayer({ 
        id: "indices", 
        type: "circle", 
        source: "indices",
        paint: {
          // dans la zone : rouge et plus gros ; sinon couleur selon le statut
          "circle-radius": ["case", ["get", "dansZone"], 10, 7] as unknown as number,
          "circle-color": ["case", ["get", "dansZone"], "#dc2626",
            ["match", ["get", "statut"],
              "permis_recherche", "#f59e0b",
              "permis_exploitation", "#16a34a",
              "#6b7280"]] as unknown as string,
          "circle-stroke-color": "#ffffff",
          "circle-stroke-width": 1.5,
          }
    });

}