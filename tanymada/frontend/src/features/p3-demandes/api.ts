import { api } from "../../common/http";
import { DemandeFonciere, EtapeDemande } from "../../common/types";


//api.ts
export const mesDemandes = () => api<DemandeFonciere[]>("/requests");

export const deposerDemande = (d: { type: string; parcelId: string; message: string }) =>
  api<DemandeFonciere>("/requests", { method: "POST", body: JSON.stringify(d) });

export const demandesAgent = () => api<DemandeFonciere[]>("/agent/requests");


export const traiterDemande = (id: string, etape: EtapeDemande, motif?: string) =>
  api<DemandeFonciere>(`/agent/requests/${id}`, { method: "PATCH", body: JSON.stringify({ etape, motif }) });
