import { useEffect, useState} from "react";


/*useFetch<IndiceMinier[]>("/mining/indices"); */
export function useFetch<T>(url: string)
{
     const [data, setData] = useState<T | null>(null);
     const [loading, setLoading] = useState<boolean>(true);

      const [error, setError] = useState<string | null>(null);

    useEffect(() => {
        async function chargerDonnees() {
            try{
                setLoading(true);
                setError(null);

                const response = await fetch(url);
                if (!response.ok) {
                    throw new Error("Erreur lors du chargement");
                }

                const resultat: T = await response.json();
                setData(resultat);
            }
            catch(erreur)
            {
                setError("Impossible de récupérer les données");
            }
            finally {
                setLoading(false);
            }
            chargerDonnees();
        }
    }, [url]);

    return {
        data,
        loading,
        error
    };

}