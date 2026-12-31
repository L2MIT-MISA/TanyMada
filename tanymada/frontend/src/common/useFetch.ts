// COMMUN : petit outil pour charger des données dans un composant
import { useEffect, useState } from "react";
import { api } from "./http";

export function useFetch<T>(path: string) 
{
  const [data, setData] = useState<T | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => 
  {
    setLoading(true);
    setError(null);
    api<T>(path)
      .then(setData)
      .catch((e) => setError(e.message))
      .finally(() => setLoading(false));
  }, [path]);

  return { data, error, loading };
}
