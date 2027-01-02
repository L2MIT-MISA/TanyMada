import type {
    AnalyseRequest,
    AnalysePersonnelleRequest,
    AnalyseResponse
} from "../types/agriculture";

/**
 * Base URL — passe par le proxy Vite.
 *
 * Frontend appelle : /api/analyse/localisation
 * Proxy Vite : /api/* → /tanymada/api/*
 * Tomcat reçoit : http://localhost:8080/tanymada/api/analyse/localisation
 *
 * C'est exactement l'endpoint exposé par le servlet Java
 * AnalyseLocalisationServlet (@WebServlet("/api/analyse/localisation")).
 */
const BASE = "/api";

/**
 * Appel POST générique vers l'API agriculture.
 * On n'utilise PAS api() de http.ts car :
 *  - api() ajoute "/api/v1" (pas notre cas)
 *  - api() envoie Authorization (notre API n'a pas d'auth)
 */
async function post<T>(path: string, body: unknown): Promise<T> {
    const res = await fetch(BASE + path, {
        method: "POST",
        headers: {
            "Content-Type": "application/json",
            "Accept": "application/json",
        },
        body: JSON.stringify(body),
    });

    if (!res.ok) {
        const err = await res.json().catch(() => ({}));
        throw new Error(
            (err as any).message || `Erreur ${res.status} ${res.statusText}`
        );
    }

    return res.json() as Promise<T>;
}

/**
 * Analyse par localisation (sans mesures manuelles).
 * POST /api/analyse/localisation
 */
export function analyserLocalisation(
    requete: AnalyseRequest
): Promise<AnalyseResponse> {
    return post<AnalyseResponse>("/analyse/localisation", requete);
}

/**
 * Analyse personnelle (avec mesures manuelles).
 * POST /api/analyse/personnelle
 */
export function analyserPersonnelle(
    requete: AnalysePersonnelleRequest
): Promise<AnalyseResponse> {
    return post<AnalyseResponse>("/analyse/personnelle", requete);
}