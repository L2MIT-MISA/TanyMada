// ⚠️ COMMUN : même contenu que backend/src/common/types.ts. Modifier = prévenir l'équipe + changer les 2 fichiers.
export type Statut = "titre" | "certifie" | "en_cours" | "non_formalise" | "litige" | "domaine_etat";

export interface Parcel {
  id: string;
  commune: string;
  surfaceHa: number;
  statut: Statut;
  source: string;        // principe : toute info affiche source, date, fiabilité
  dateSource: string;
  fiabilite: "haute" | "moyenne" | "faible";
  approximatif: boolean; // pas de bornage numérisé
  ownerId: string;       // JAMAIS renvoyé en public
  geometry: { type: "Polygon"; coordinates: number[][][] };
}

export interface User {
  id: string;
  nom: string;
  cin: string;
  telephone: string;
  role: "citoyen" | "agent";
}

export type EtapeDemande = "deposee" | "en_instruction" | "complement" | "acceptee" | "rejetee";
export interface DemandeFonciere {
  id: string;
  type: "rattachement" | "regularisation" | "succession" | "mutation";
  demandeurId: string;
  parcelId: string;
  message: string;
  etape: EtapeDemande;
  motif?: string;
}

export interface Annonce {
  id: string;
  parcelId: string;
  prixAriary: number;
  statut: "active" | "reservee" | "retiree";
}
