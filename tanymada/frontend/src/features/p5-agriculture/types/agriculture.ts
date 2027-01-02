// ============================================================
// Types alignés sur l'API backend TanyMada Agriculture
// ============================================================

export interface AnalyseRequest {
    latitude: number;
    longitude: number;
    dateDebut: string;  // format "YYYY-MM-DD"
    dateFin: string;
}

export interface AnalysePersonnelleRequest extends AnalyseRequest {
    mesures: { [key: string]: number };
    textureSol?: 'LEGERE' | 'MOYENNE' | 'LOURDE' | 'ORGANIQUE';
}

export type StatutRecommandation =
    | 'RECOMMANDABLE'
    | 'A_CONFIRMER'
    | 'BLOQUE'
    | 'NON_EVALUE';

export interface CultureResultat {
    codeCulture: string;
    nomFr: string;
    scoreFinal: number;
    scoreConfiance: number;
    classement: number;
    statutRecommandation: StatutRecommandation;
    facteursLimitants: string[];
    criteresNonEvalues: string[];
    criteresBloquants: string[];
    scoresGroupes: { [groupe: string]: number };
}

export interface Classement {
    recommandations: CultureResultat[];
    aConfirmer: CultureResultat[];
    nonEvaluees: CultureResultat[];
    nombreTotalEvaluees: number;
}

export interface AnalyseResponse {
    statut: string;
    mode: 'LOCALISATION' | 'PERSONNELLE';
    latitude: number;
    longitude: number;
    dateDebut: string;
    dateFin: string;
    dateAnalyse: string;
    mesures: { [key: string]: number };
    sources: { [key: string]: string };
    criteresManquants: string[];
    classement: Classement;
}


export interface CultureResultat {
    codeCulture: string;
    nomFr: string;
    description?: string;         // ⬅️ AJOUT
    scoreFinal: number;
    scoreConfiance: number;
    classement: number;
    statutRecommandation: StatutRecommandation;
    facteursLimitants: string[];
    criteresNonEvalues: string[];
    criteresBloquants: string[];
    scoresGroupes: { [groupe: string]: number };
    conseils?: string[];          // ⬅️ AJOUT
}

// Point pour la carte (aligné sur mining)
export type Point = [number, number];  // [lng, lat]