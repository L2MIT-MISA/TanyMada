import maplibregl from "maplibre-gl";


export function initialiserCarte(
    container: HTMLDivElement
): maplibregl.Map{

        const map = new maplibregl.Map({
        container: container,
        center: [47.5, -19.0],
        zoom: 5,
        doubleClickZoom: false,
        style: {
            version: 8,

            sources: {
                osm: {
                    type: "raster",
                    tileSize: 256,
                    tiles: [
                        "https://tile.openstreetmap.org/{z}/{x}/{y}.png"
                    ],
                    attribution: "© OpenStreetMap"
                }
            },

            layers: [
                {
                    id: "fond",
                    type: "background",
                    paint: {
                        "background-color": "#e8eef2"
                    }
                },
                {
                    id: "osm",
                    type: "raster",
                    source: "osm"
                }
            ]
        }
    });

    // Afficher un curseur en forme de croix
    map.getCanvas().style.cursor = "crosshair";
    return map;
}

/*function initialiser_carte(ref au lieu de mapContainer)
{
   const mapContainer = useRef<HTMLDivElement | null>(null);
    useEffect(() => {

        if (!mapContainer.current) return;

            const map = new maplibregl.Map({
            container: mapContainer.current,
            style: "https://demotiles.maplibre.org/style.json",
            center: [47.52, -18.91],
            zoom: 10
        });

        mapRef.current = map;


        return () => {
            map.remove();
            mapRef.current = null;
        };

    }, []);

    effect changement d'indices 
    useRef avec current
    
     const mapContainer = useRef<HTMLDivElement | null>(null);

    return (
        <div>
            <h1>Carte des mines</h1>

            afficher la carte ici
            <div ref={mapContainer}></div>
        </div>
    
    
    <div id="map"></div> 

}
*/
