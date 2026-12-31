import { api } from "../../../common/http";
import type { IndiceMinier, ReponseZone} from "./types/mining";

export function tousLesIndices(): Promise<IndiceMinier[]> 
{
  return api<IndiceMinier[]>("/mining/indices");
} 
  

export function chercherDansZone(polygone: number[][]): Promise<ReponseZone> 
{
    return api<ReponseZone>("/mining/zone", 
    {
        method: "POST",
        body: JSON.stringify({ polygone }),
    });
}


/*

async function chargerIndices() {
    const indices = await tousLesIndices();

    console.log(indices);
}
*/