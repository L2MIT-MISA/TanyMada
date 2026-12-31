/* coordonne:long,lat*/
export type Point = [number, number];

/*indice minier */
export interface IndiceMinier {
    id: string;
    nom: string;
    substance: string;
    longitude: number;
    latitude: number;
    statut: string;
    source: string;
}

/*envoie polyg */
export interface ReponseZone {
    indices: IndiceMinier[];
    avertissement: string;
}
