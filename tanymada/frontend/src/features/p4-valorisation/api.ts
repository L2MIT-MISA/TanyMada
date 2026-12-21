import { api } from "../../common/http";

export interface IndiceMinier {
  id: string;
  nom: string;
  substance: string;
  longitude: number;
  latitude: number;
  statut: string;
  source: string;
}

export interface ReponseZone {
  indices: IndiceMinier[];
  avertissement: string;
}

// GET : pas besoin de "method", fetch fait un GET par défaut
export const tousLesIndices = () =>
  api<IndiceMinier[]>("/mining/indices");

// POST : on précise la méthode et on envoie le polygone en texte JSON
export const chercherDansZone = (polygone: number[][]) =>
  api<ReponseZone>("/mining/zone", {
    method: "POST",
    body: JSON.stringify({ polygone }),
  });